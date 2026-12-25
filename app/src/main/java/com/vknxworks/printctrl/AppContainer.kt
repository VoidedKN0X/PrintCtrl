package com.vknxworks.printctrl

import kotlinx.coroutines.NonCancellable
import android.content.Context
import java.io.File
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.vknxworks.printctrl.data.auth.SavedSecrets
import com.vknxworks.printctrl.data.bambuddy.BambuddyClient
import com.vknxworks.printctrl.data.lock.LockReset
import com.vknxworks.printctrl.data.lock.LockVault
import com.vknxworks.printctrl.ui.lock.AppLock
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import com.vknxworks.printctrl.data.bambuddy.PrintersRepository
import com.vknxworks.printctrl.data.net.CleartextPolicy
import com.vknxworks.printctrl.data.net.RedirectGuard
import com.vknxworks.printctrl.data.net.origin
import com.vknxworks.printctrl.data.servers.ConnState
import com.vknxworks.printctrl.data.servers.Connections
import com.vknxworks.printctrl.data.servers.ServerKind
import com.vknxworks.printctrl.data.servers.ServerStore
import com.vknxworks.printctrl.data.settings.SettingsRepository
import com.vknxworks.printctrl.data.spoolman.SpoolmanClient
import com.vknxworks.printctrl.notify.EventDetector
import com.vknxworks.printctrl.notify.KnownPrinters
import com.vknxworks.printctrl.notify.Notifier
import com.vknxworks.printctrl.notify.PollWorker
import com.vknxworks.printctrl.notify.PrintMonitorService
import com.vknxworks.printctrl.notify.UnifiedPush
import kotlinx.coroutines.CancellationException
import android.widget.Toast
import com.vknxworks.printctrl.ui.components.friendlyMessage
import com.vknxworks.printctrl.data.bambuddy.UnsentPhotos
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

/** Manual dependency container; one per process. */
class AppContainer(val context: Context) {
    /**
     * Background work for the whole process. A failure in one job (a server that answers nonsense, a
     * notification Android refuses) ends only that job; it never takes the app down, which matters most
     * while PrintCtrl is closed and only notifications are running.
     */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default + CoroutineExceptionHandler { _, _ -> })

    /** Base client. Each server gets a copy with its credentials and pinned certificate added. */
    val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .addInterceptor { chain ->
            chain.proceed(
                chain.request().newBuilder()
                    .header("User-Agent", "PrintCtrl/${BuildConfig.VERSION_NAME} (Android)")
                    .build(),
            )
        }
        // Plain HTTP only to a server address the user chose, and never via a redirect from HTTPS.
        .addNetworkInterceptor(CleartextPolicy.interceptor)
        // The API key and proxy login never follow a redirect to another server.
        .addNetworkInterceptor(RedirectGuard.interceptor)
        .build()

    /**
     * The app lock's PIN, fingerprint key and the key that seals the API key and proxy login while locked.
     * Handed to SavedSecrets before anything reads a saved secret.
     */
    val vault = LockVault(context, "printctrl").also { SavedSecrets.vault = it }

    val settings = SettingsRepository(context, appScope)
    val servers = ServerStore(settings.safe, appScope)
    val connections = Connections(http, servers, appScope)

    val bambuddy: StateFlow<BambuddyClient?> = connections.bambuddy
        .map { (it as? ConnState.Ready)?.let { r -> BambuddyClient(r.conn) } }
        .stateIn(appScope, SharingStarted.Eagerly, null)

    val spoolman: StateFlow<SpoolmanClient?> = connections.spoolman
        .map { (it as? ConnState.Ready)?.let { r -> SpoolmanClient(r.conn) } }
        .stateIn(appScope, SharingStarted.Eagerly, null)

    val printers = PrintersRepository(connections.bambuddy, bambuddy, appScope)

    /** Live camera streams, shared between screens and kept warm for a little while after leaving. */
    val cameras = com.vknxworks.printctrl.data.bambuddy.CameraStreams(appScope, bambuddy, settings.settings.map { it.cameraFps })

    /**
     * Images (job covers) are loaded through the client of the server they come from, so they carry
     * its API key and pinned certificate. Anything else goes through the plain client.
     */
    val imageCalls: Call.Factory = object : Call.Factory {
        override fun newCall(request: Request): Call {
            val origin = request.url.origin()
            val client = listOfNotNull(bambuddy.value?.conn, spoolman.value?.conn)
                .firstOrNull { it.baseUrl.origin() == origin }?.client ?: http
            return client.newCall(request)
        }
    }

    val events = EventDetector(context)
    val firstLayer = com.vknxworks.printctrl.notify.FirstLayerCheck(context, appScope)
    val drying = com.vknxworks.printctrl.notify.DryingWatch(context)

    /** A printer page to open, from a notification: id and whether to ask about stopping. */
    val openRequest = kotlinx.coroutines.flow.MutableStateFlow<Pair<Int, Boolean>?>(null)

    /** A spool to open from a low-stock notification; -1 opens the Spools tab. */
    val openSpoolRequest = kotlinx.coroutines.flow.MutableStateFlow<Int?>(null)

    /** A file another app shared to PrintCtrl, waiting to be uploaded to Bambuddy's library. */
    val sharedFile = kotlinx.coroutines.flow.MutableStateFlow<android.net.Uri?>(null)

    /**
     * After a server is removed: drops what the app kept from it on the phone, so no printer or job
     * names, pictures, timelapses or notifications from it stay behind.
     */
    suspend fun forgetServerData(kind: ServerKind): Unit = withContext(Dispatchers.IO) {
        runCatching {
            val images = coil3.SingletonImageLoader.get(context)
            images.memoryCache?.clear()
            images.diskCache?.clear()
        }
        when (kind) {
            ServerKind.BAMBUDDY -> {
                runCatching { KnownPrinters.clear(context) }
                events.clear()
                firstLayer.clear()
                context.getSharedPreferences(com.vknxworks.printctrl.notify.DryingWatch.PREFS, Context.MODE_PRIVATE).edit().clear().apply()
                context.cacheDir.listFiles()?.filter { it.name.startsWith("timelapse-") }?.forEach { it.delete() }
                clearPhotoCache(0L)
                UnsentPhotos.clear(context)
                runCatching {
                    val nm = context.getSystemService(android.app.NotificationManager::class.java)
                    if (nm != null) {
                        nm.activeNotifications.filter { it.notification.channelId != Notifier.CHANNEL_STOCK }.forEach { nm.cancel(it.tag, it.id) }
                    }
                }
            }
            ServerKind.SPOOLMAN -> context.getSharedPreferences("low_stock", Context.MODE_PRIVATE).edit().clear().apply()
        }
    }

    /**
     * Result photos waiting to be uploaded (`cache/photos`: the camera's original, which can carry the
     * place it was taken, and the prepared copy). An upload deletes both when it ends; this clears what an
     * app that was closed mid-upload left behind. Files younger than [minAgeMillis] are kept, so a photo
     * the camera app is still writing (PrintCtrl is in the background while it does) isn't pulled away.
     */
    fun clearPhotoCache(minAgeMillis: Long) {
        runCatching {
            val now = System.currentTimeMillis()
            File(context.cacheDir, "photos").listFiles()?.forEach { f ->
                if (f.isFile && now - f.lastModified() >= minAgeMillis) f.delete()
            }
        }
    }

    /**
     * Whether the secrets should be sealed with the app PIN: the lock is on and nothing in the background
     * (notifications, the progress notification) has to talk to the servers while PrintCtrl is locked.
     */
    private suspend fun shouldSeal(): Boolean = vault.enabled && !settings.current().backgroundUse

    /** Background work can't read the API key or proxy login right now: they're sealed and PrintCtrl is locked. */
    suspend fun backgroundBlocked(): Boolean {
        if (!vault.enabled || vault.isOpen) return false
        val setup = withTimeoutOrNull(10_000) { servers.setup.filterNotNull().first() } ?: return false
        return listOfNotNull(setup.bambuddy, setup.spoolman).any { it.anySealed }
    }

    /** Runs [change] to its end, also when its screen is left; a change that can't be saved is said. */
    fun change(change: suspend () -> Unit) {
        appScope.launch {
            try {
                change()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { Toast.makeText(context, e.friendlyMessage(context), Toast.LENGTH_LONG).show() }
            }
        }
    }

    /** Turns the app lock on with [pin]. */
    suspend fun enableLock(pin: String) {
        // Unlocked first, so the lock screen doesn't flash up while the PIN is being saved.
        AppLock.markUnlocked()
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        // The PIN counts from here on; what fails now is done at the next unlock.
        runCatching { servers.applySealing(shouldSeal()) }
    }

    /**
     * The PIN chosen after resetting a lock whose key was lost. It takes the place of the old one in one step. Servers and
     * settings stay; an API key or password sealed with the lost lock can't be opened any more, and PrintCtrl asks for it again.
     */
    suspend fun resetLostLock(pin: String) {
        withContext(Dispatchers.Default) { vault.setUp(pin) }
        // Locked while the PIN was being saved: the new PIN counts, and it is asked for now.
        if (vault.isOpen) onUnlocked() else AppLock.lock()
    }

    /** Turns the app lock off (after the PIN was confirmed): secrets go back to Keystore-only encryption. Throws, still on, when they can't. */
    suspend fun disableLock() {
        try {
            servers.applySealing(false)
            vault.disable()
        } catch (e: Exception) {
            // Still on: sealed again at once. What can't be saved now either is sealed at the next unlock.
            withContext(NonCancellable) { runCatching { servers.applySealing(shouldSeal()) } }
            throw e
        }
    }

    /**
     * "Forgot PIN?": the sealed secrets can't be read any more, so everything PrintCtrl keeps goes and it starts over.
     * Started here, finished by the next start of the app ([LockReset]).
     */
    fun forgetEverything() = LockReset.start(appScope, context, vault) {
        // The push app forgets PrintCtrl too.
        com.vknxworks.printctrl.notify.UnifiedPush.unregister(context)
        true
    }

    /** The app lock is on and PrintCtrl is locked right now. */
    val lockedNow: Boolean get() = vault.enabled && !AppLock.unlocked

    /** Locks when PrintCtrl has been away longer than the lock timeout. Main thread. */
    fun lockIfExpired() {
        AppLock.lockIfExpired(vault.enabled, settings.settings.value.lockTimeout.millis)
    }

    private var backgroundLockJob: Job? = null

    /**
     * With a lock timeout ("after 1 minute" and so on) PrintCtrl only counts as locked once that time has
     * passed. Lock then (and check once more after the 5 minutes a trip to a file picker or the browser
     * may take), so the key is wiped from memory without waiting for the app to be opened again.
     */
    private fun scheduleBackgroundLock(timeoutMillis: Long) {
        backgroundLockJob?.cancel()
        if (!vault.enabled || !AppLock.unlocked || timeoutMillis <= 0) return
        backgroundLockJob = appScope.launch(Dispatchers.Main) {
            delay(timeoutMillis + 1_000)
            runCatching { lockIfExpired() }
            val exemptMax = 5 * 60_000L
            if (timeoutMillis < exemptMax) {
                delay(exemptMax - timeoutMillis)
                runCatching { lockIfExpired() }
            }
        }
    }

    /** Locked: wipe the key from memory; with sealed secrets, the clients drop them too. */
    fun onLocked() {
        vault.close()
        if (servers.anySealed()) connections.rebuild()
        // Job pictures saved by the image loader don't stay on disk while PrintCtrl is locked. The copies in
        // memory stay, so pictures already on screen don't have to be loaded again after unlocking.
        appScope.launch(Dispatchers.IO) {
            runCatching { coil3.SingletonImageLoader.get(context).diskCache?.clear() }
            clearPhotoCache(PHOTO_CACHE_GRACE_MS)
        }
    }

    fun onUnlocked() {
        AppLock.markUnlocked()
        if (servers.anySealed()) connections.rebuild()
        // Notifications may have been turned on or off since the secrets were last sealed.
        appScope.launch { runCatching { servers.applySealing(shouldSeal()) } }
    }

    /** Every printer update feeds the notifications. */
    private suspend fun onPrinters(s: com.vknxworks.printctrl.data.bambuddy.PrintersState, activeBefore: Set<Int>) {
        // The stored settings, not the flow's placeholder: printer updates can arrive before it has loaded.
        val st = settings.current()
        // A print just ended: check the spools for low stock straight away.
        val activeNow = s.printers.filter { it.status?.phase?.isActive == true }.map { it.id }.toSet()
        if ((activeBefore - activeNow).isNotEmpty() && st.notifyMode != com.vknxworks.printctrl.data.settings.NotifyMode.OFF) {
            PollWorker.now(context)
        }
        s.printers.forEach { p ->
            p.status?.let {
                events.observe(p.id, p.name, it, st)
                firstLayer.observe(p.id, p.name, it, st)
                drying.observe(p.id, p.name, it, st)
            }
        }
        // Printer names for push messages that arrive while PrintCtrl isn't running.
        if (s.loaded && s.error == null) runCatching { KnownPrinters.save(context, s.printers) }
        // The home-screen widget is redrawn from these same states: it never asks the server itself.
        if (s.loaded && s.error == null) runCatching { com.vknxworks.printctrl.widget.ProgressWidget.update(context, s.printers, st.hideInWidgets) }
        if (activeNow.isNotEmpty()) PrintMonitorService.start(context, st.progressNotification)
    }

    init {
        SavedSecrets.sealing = { vault.enabled && !settings.settings.value.backgroundUse }
        AppLock.onLocked = { onLocked() }
        appScope.launch(Dispatchers.IO) { runCatching { KnownPrinters.sealOld(context) } }
        // Without the lock's seal nothing else moves the secrets to a new Keystore key, while the old one still works.
        if (!vault.enabled) appScope.launch(Dispatchers.IO) { runCatching { servers.applySealing(false) } }
        // Turning notifications or the progress notification on unseals the secrets (they sign in while
        // PrintCtrl is locked), and turning both off seals them again. Only possible while unlocked.
        appScope.launch {
            settings.settings.map { it.backgroundUse }.distinctUntilChanged().drop(1).collect {
                if (vault.isOpen) runCatching { servers.applySealing(shouldSeal()) }
            }
        }
        Notifier.createChannels(context)
        UnifiedPush.load(context)
        appScope.launch(Dispatchers.IO) { clearPhotoCache(PHOTO_CACHE_GRACE_MS) }
        // Every printer update feeds the notifications.
        appScope.launch {
            var activeBefore = emptySet<Int>()
            printers.state.collect { s ->
                try {
                    onPrinters(s, activeBefore)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // One bad update (a notification Android refused, say) mustn't stop the next ones.
                }
                activeBefore = s.printers.filter { it.status?.phase?.isActive == true }.map { it.id }.toSet()
            }
        }
        // Get a camera token as soon as Bambuddy is reachable, so the camera opens without waiting for one.
        appScope.launch {
            bambuddy.collect { if (it != null) cameras.warmUp() }
        }
        // Background checks follow the chosen notification mode.
        // Not from the placeholder: that says "off", and at every start the check would stop itself.
        appScope.launch {
            settings.stored.map { it.notifyMode }.distinctUntilChanged().collect { PollWorker.schedule(context, it) }
        }
        // Live printer updates run only while the app is on screen.
        appScope.launch(Dispatchers.Main) {
            ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    backgroundLockJob?.cancel()
                    AppLock.onForeground(vault.enabled, settings.settings.value.lockTimeout.millis)
                    printers.acquire(PrintersRepository.UI)
                }

                override fun onStop(owner: LifecycleOwner) {
                    printers.release(PrintersRepository.UI)
                    AppLock.onBackground(vault.enabled, settings.settings.value.lockTimeout.millis)
                    scheduleBackgroundLock(settings.settings.value.lockTimeout.millis)
                }
            })
        }
    }

    private companion object {
        /** Photos younger than this survive a lock or a restart (the camera may still be writing one). */
        const val PHOTO_CACHE_GRACE_MS = 15 * 60_000L
    }
}

val Context.container: AppContainer
    get() = (applicationContext as PrintCtrlApp).container
