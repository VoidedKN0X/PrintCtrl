package com.vknxworks.printctrl.data.servers

import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.vknxworks.printctrl.data.auth.LockedException
import com.vknxworks.printctrl.data.auth.SavedSecrets
import com.vknxworks.printctrl.data.auth.SavedTexts
import com.vknxworks.printctrl.data.auth.Secret
import com.vknxworks.printctrl.data.net.CleartextPolicy
import com.vknxworks.printctrl.data.settings.SafePrefs
import com.vknxworks.printctrl.data.settings.save
import com.vknxworks.printctrl.data.settings.SettingsRepository.Companion.toSettings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.IOException
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

enum class ServerKind { BAMBUDDY, SPOOLMAN }

/** What a server is signed in to with, decrypted. */
data class SavedLogin(
    val apiKey: String? = null,
    val password: String? = null,
    /** There is a saved one, but it can't be opened on this phone now: nothing may be sent without it. */
    val lost: Boolean = false,
    /** That is only because the phone's secure storage didn't answer, or PrintCtrl is locked, so it may open soon. */
    val busy: Boolean = false,
) {
    /** Never the secrets themselves, so they can't end up in a log, an error or a crash report. */
    override fun toString(): String = "SavedLogin(lost=$lost, busy=$busy)"
}

/**
 * One server as the user set it up: one or two [addresses] (for example a home and a remote one), of
 * which the user picks the one in use ([active]). PrintCtrl never switches between them by itself.
 * Secrets are stored encrypted with a key held in the Android Keystore.
 */
@Serializable
data class ServerConfig(
    val addresses: List<String> = emptyList(),
    /**
     * Index in [addresses] of the address the user picked. Setups saved by older versions don't have
     * it and use their first address.
     */
    val active: Int = 0,
    /** Bambuddy API key, encrypted. */
    val apiKey: String? = null,
    /** Login asked for by a reverse proxy in front of the server (Basic auth), if any. */
    val username: String? = null,
    /** Encrypted. */
    val password: String? = null,
    /** SHA-256 fingerprints of self-signed certificates the user trusted, by "host:port". */
    val pins: Map<String, String> = emptyMap(),
) {
    /** The address in use: the one the user picked, or the first one if that's gone. */
    fun activeAddress(): String? = addresses.getOrNull(active) ?: addresses.firstOrNull()

    /** Index of [activeAddress] in [addresses]. */
    val activeIndex: Int get() = if (active in addresses.indices) active else 0

    /** What to sign in to a [kind] server with. [wait]: when it can't be opened, once more a moment later; off the main thread. */
    fun login(kind: ServerKind, wait: Boolean = false, texts: SavedTexts = SavedSecrets.texts): SavedLogin {
        // Bambuddy only takes the API key, and Spoolman only the login of a proxy in front of it.
        val saved = if (kind == ServerKind.BAMBUDDY) apiKey else password.takeIf { !username.isNullOrBlank() }
        return when (val read = texts.read(saved, wait)) {
            is Secret.Text -> read.value.ifEmpty { null }.let { if (kind == ServerKind.BAMBUDDY) SavedLogin(apiKey = it) else SavedLogin(password = it) }
            // Nothing goes out without it, and it's asked again at the next request: it opens with the unlock.
            Secret.Locked -> SavedLogin(lost = true, busy = true)
            is Secret.Unreadable -> SavedLogin(lost = true, busy = read.busy)
        }
    }

    /**
     * The saved [secret] in plain text, for a field left empty while changing this server, whose addresses are now
     * [now]. Null only when none was saved. One that can't be read throws, so that nothing is saved over it, and so does
     * one that would go to a server it was not saved for: a wrong or mistyped address must not get it. Off the main thread.
     */
    fun keep(secret: String?, now: List<HttpUrl>, texts: SavedTexts = SavedSecrets.texts): String? {
        if (secret == null) return null
        now.firstOrNull { url -> addresses.none { sameServer(it, url) } }?.let { throw SecretNeededAgain(it.host) }
        return when (val read = texts.read(secret, wait = true)) {
            is Secret.Text -> read.value.ifEmpty { null }
            Secret.Locked -> throw SecretNotReadable(busy = true)
            is Secret.Unreadable -> throw SecretNotReadable(read.busy)
        }
    }

    /** Whether a secret is (or, when it can't be read now, could be) sealed with the app lock. */
    val anySealed: Boolean get() = listOfNotNull(apiKey, password).any(SavedSecrets::maybeSealed)

    /**
     * The same secrets, sealed with the app lock or not as [seal] says, with a newer Keystore key if they have an old one.
     * One that is already so, or can't be opened any more, stays as it is. Throws when one can't be written the other way now.
     */
    fun resealed(seal: Boolean, texts: SavedTexts = SavedSecrets.texts): ServerConfig =
        copy(apiKey = texts.again(apiKey, seal), password = texts.again(password, seal))

    /**
     * This server as it is saved now. Its secrets were written a moment ago, sealed as things were then. With the lock off
     * or going off since ([seal] is false) its key goes, so they are saved without it; when the key is gone already they
     * can't be opened any more, and this throws, so that what was saved before stays. Locked just now: sealed, as they are.
     */
    fun toSave(seal: Boolean, texts: SavedTexts = SavedSecrets.texts): ServerConfig {
        if (seal) return this
        val now = try {
            resealed(false, texts)
        } catch (e: LockedException) {
            return this
        }
        listOfNotNull(now.apiKey, now.password).forEach { (texts.read(it) as? Secret.Unreadable)?.let { r -> throw SecretNotReadable(r.busy) } }
        return now
    }
}

class SecretNeededAgain(val host: String) : IOException()
class SecretNotReadable(val busy: Boolean) : IOException()

/** The same host and port, and not from HTTPS to plain HTTP. */
private fun sameServer(saved: String, now: HttpUrl): Boolean {
    val before = saved.toHttpUrlOrNull() ?: return false
    fun HttpUrl.isDefaultPort() = port == HttpUrl.defaultPort(scheme)
    return before.host == now.host && (now.isHttps || !before.isHttps) &&
        (before.port == now.port || (before.isDefaultPort() && now.isDefaultPort()))
}

/** Both servers are optional, but the app needs at least one. */
@Serializable
data class ServerSetup(
    val bambuddy: ServerConfig? = null,
    val spoolman: ServerConfig? = null,
) {
    operator fun get(kind: ServerKind): ServerConfig? = when (kind) {
        ServerKind.BAMBUDDY -> bambuddy
        ServerKind.SPOOLMAN -> spoolman
    }

    val isEmpty: Boolean get() = bambuddy == null && spoolman == null
}

private val StoreJson = Json { ignoreUnknownKeys = true; explicitNulls = false }

internal val SERVERS = stringPreferencesKey("servers")

private fun decode(saved: String?): ServerSetup? =
    saved?.let { runCatching { StoreJson.decodeFromString(ServerSetup.serializer(), it) }.getOrNull() }

/** Saves [config] as the [kind] server. A list that can't be read stays, under a name of its own. */
internal fun MutablePreferences.putServer(kind: ServerKind, config: ServerConfig?, now: Long) {
    val read = decode(this[SERVERS])
    if (read == null) this[SERVERS]?.let { this[stringPreferencesKey("servers_unreadable_$now")] = it }
    val current = read ?: ServerSetup()
    val next = when (kind) {
        ServerKind.BAMBUDDY -> current.copy(bambuddy = config)
        ServerKind.SPOOLMAN -> current.copy(spoolman = config)
    }
    this[SERVERS] = StoreJson.encodeToString(ServerSetup.serializer(), next)
}

class ServerStore(private val safe: SafePrefs, scope: CoroutineScope) {
    private val key = SERVERS

    /** Null until loaded from disk, also while that isn't possible. */
    val setup: StateFlow<ServerSetup?> = safe.data
        .map { prefs ->
            val read = decode(prefs[key])
            damaged = prefs[key] != null && read == null
            val s = read ?: ServerSetup()
            // Plain HTTP stays allowed for addresses the user chose before.
            listOfNotNull(s.bambuddy, s.spoolman).flatMap { it.addresses }.forEach(CleartextPolicy::allowServer)
            s
        }
        .stateIn(scope, SharingStarted.Eagerly, null)

    /** There are saved servers, but the list can't be read. It is put aside, never written over. */
    @Volatile
    var damaged: Boolean = false
        private set

    /** The saved servers, read now; null while they can't be read. Never "no servers" for that. */
    suspend fun saved(): ServerSetup? {
        val p = safe.dataOrCautious.first()
        return if (p === safe.cautious) null else if (p[key] == null) ServerSetup() else decode(p[key])
    }

    suspend fun save(kind: ServerKind, config: ServerConfig?) {
        safe.save { it.putServer(kind, config?.toSave(sealed(it)), System.currentTimeMillis()) }
    }

    /**
     * Whether secrets saved now are sealed with the app lock: it is on and stays on, and nothing in the background
     * (notifications, the progress notification) has to talk to the servers while PrintCtrl is locked. The settings are
     * read from the same [prefs] that are being changed.
     */
    private fun sealed(prefs: Preferences): Boolean =
        SavedSecrets.sealNow { SavedSecrets.vault?.enabled == true && !prefs.toSettings().backgroundUse }

    /** Whether any saved secret is sealed with the app lock, so it can't be read while locked. */
    fun anySealed(): Boolean = setup.value?.let { s -> listOfNotNull(s.bambuddy, s.spoolman).any { it.anySealed } } == true

    /**
     * Seals or unseals every saved secret as [sealed] says once it is this one's turn. All or nothing: throws, with nothing changed, when one can't be
     * written the other way now. One that can't be opened any more stays as it is.
     */
    suspend fun applySealing() {
        safe.edit { prefs ->
            val seal = sealed(prefs)
            val current = decode(prefs[key]) ?: return@edit
            val next = ServerSetup(bambuddy = current.bambuddy?.resealed(seal), spoolman = current.spoolman?.resealed(seal))
            if (next != current) prefs[key] = StoreJson.encodeToString(ServerSetup.serializer(), next)
        }
    }

    /** Makes saved address [index] the one used for [kind], until the user picks another one. */
    suspend fun setActive(kind: ServerKind, index: Int) {
        safe.edit { prefs ->
            val current = decode(prefs[key]) ?: return@edit
            val cfg = current[kind] ?: return@edit
            if (index !in cfg.addresses.indices || cfg.active == index) return@edit
            val updated = cfg.copy(active = index)
            val next = when (kind) {
                ServerKind.BAMBUDDY -> current.copy(bambuddy = updated)
                ServerKind.SPOOLMAN -> current.copy(spoolman = updated)
            }
            prefs[key] = StoreJson.encodeToString(ServerSetup.serializer(), next)
        }
    }
}
