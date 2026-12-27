package com.vknxworks.printctrl.notify

import android.content.Context
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.vknxworks.printctrl.container
import com.vknxworks.printctrl.data.settings.NotifyMode
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

/**
 * Checks the printers in the background: posts notifications for what changed since the last check
 * (in "check every 15 minutes" mode) and starts the progress notification when a print is running.
 * Also run once right away when a push from Bambuddy arrives.
 */
class PollWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Before you signed in there nothing can be reached. A check that was planned once comes again after that.
        if (CheckNetwork.asksToSignIn(applicationContext)) {
            inputData.getString(KEY_ONCE)?.let { afterSignIn(applicationContext, it) }
            return Result.success()
        }
        val c = applicationContext.container
        // The stored settings: a background check often starts PrintCtrl, before the settings have been read.
        val settings = c.settings.current()
        // Neither the servers nor what to tell about can be read: PrintCtrl says so when it is opened.
        if (c.settings.safe.unreadable.value) return Result.success()
        val setup = withTimeoutOrNull(10_000) { c.servers.setup.filterNotNull().first() }
        // Sealed with the app lock and PrintCtrl is locked: nothing can sign in until it's unlocked.
        if (c.backgroundBlocked()) return Result.success()
        var failed = false

        // Printers: notifications for what changed, and the progress notification for a running print.
        if (setup?.bambuddy != null) {
            val api = withTimeoutOrNull(20_000) { c.bambuddy.filterNotNull().first() }
            if (api == null) {
                failed = true
            } else {
                try {
                    val printers = api.printers().filter { it.isActive }
                    val statuses = coroutineScope {
                        printers.map { p -> async { p to runCatching { api.status(p.id) }.getOrNull() } }.awaitAll()
                    }
                    var anyActive = false
                    statuses.forEach { (p, s) ->
                        if (s == null) return@forEach
                        c.events.observe(p.id, p.name.ifBlank { s.name }, s, settings)
                        c.firstLayer.observe(p.id, p.name.ifBlank { s.name }, s, settings)
                        c.drying.observe(p.id, p.name.ifBlank { s.name }, s, settings)
                        if (s.phase.isActive) anyActive = true
                    }
                    if (anyActive) PrintMonitorService.start(applicationContext, settings.progressNotification)
                    // The home-screen widget shows what this check just read.
                    runCatching {
                        com.vknxworks.printctrl.widget.ProgressWidget.update(
                            applicationContext,
                            statuses.mapNotNull { (p, s) -> s?.let { com.vknxworks.printctrl.data.bambuddy.LivePrinter(p, it) } },
                            settings.hideInWidgets,
                        )
                    }
                } catch (e: kotlinx.coroutines.CancellationException) {
                    throw e
                } catch (e: Exception) {
                    failed = true
                }
            }
        }

        // Spools: tell about any that dropped below the low-stock threshold.
        if (setup?.spoolman != null) {
            val sm = withTimeoutOrNull(20_000) { c.spoolman.filterNotNull().first() }
            if (sm != null) runCatching { LowStock(applicationContext).check(sm, settings) }
        } else if (setup?.bambuddy != null) {
            // No Spoolman in the app: Bambuddy's own spool inventory.
            val api = c.bambuddy.value
            if (api != null) runCatching { LowStock(applicationContext).checkInventory(api, settings) }
        }
        return if (failed) Result.retry() else Result.success()
    }

    companion object {
        private const val PERIODIC = "poll"
        private const val NOW = "poll-now"

        /** The name of a check that runs once, so that it can plan itself again. */
        private const val KEY_ONCE = "once"

        /** Matches the background checks to the chosen notification mode. */
        fun schedule(context: Context, mode: NotifyMode) {
            val wm = WorkManager.getInstance(context)
            if (mode == NotifyMode.OFF) {
                wm.cancelUniqueWork(PERIODIC)
                return
            }
            // Push mode still checks now and then, so the progress notification starts even if a push was missed.
            val every = if (mode == NotifyMode.POLL) 15L else 60L
            wm.enqueueUniquePeriodicWork(
                PERIODIC,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<PollWorker>(every, TimeUnit.MINUTES).setConstraints(CheckNetwork.constraints).build(),
            )
        }

        /** One check as soon as possible (after a push from Bambuddy). */
        fun now(context: Context) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                NOW,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<PollWorker>()
                    .setConstraints(CheckNetwork.constraints)
                    .setInputData(workDataOf(KEY_ONCE to NOW))
                    .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                    .build(),
            )
        }

        /** One check in [minutes], under its own [name]; a new one takes the place of the one planned before. */
        fun later(context: Context, name: String, minutes: Long) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                name,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<PollWorker>()
                    .setInitialDelay(minutes, TimeUnit.MINUTES)
                    .setConstraints(CheckNetwork.constraints)
                    .setInputData(workDataOf(KEY_ONCE to name))
                    .build(),
            )
        }

        /** The check [name] once more, after the one that runs now, when the phone has a network that reaches the internet. */
        private fun afterSignIn(context: Context, name: String) {
            WorkManager.getInstance(context).enqueueUniqueWork(
                name,
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                OneTimeWorkRequestBuilder<PollWorker>()
                    .setInitialDelay(1, TimeUnit.MINUTES)
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setInputData(workDataOf(KEY_ONCE to name))
                    .build(),
            )
        }
    }
}
