package com.vknxworks.printctrl.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.vknxworks.printctrl.container
import com.vknxworks.printctrl.data.bambuddy.LivePrinter
import com.vknxworks.printctrl.notify.CheckNetwork
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.TimeUnit

/**
 * Keeps the home-screen widget from going stale while PrintCtrl is closed: one look at the printers every half
 * hour, only while a widget is on the home screen and the phone is online. While a print runs with the progress
 * notification on, the widget follows that live instead and this adds nothing.
 */
class WidgetRefreshWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        // Before you signed in there nothing can be reached: the widget keeps what it shows.
        if (CheckNetwork.asksToSignIn(applicationContext)) return Result.success()
        val c = applicationContext.container
        val settings = c.settings.current()
        if (c.settings.safe.unreadable.value) return Result.success()
        // Sealed with the app lock and PrintCtrl is locked: nothing can sign in until it's unlocked.
        if (c.backgroundBlocked()) return Result.success()
        val api = withTimeoutOrNull(20_000) { c.bambuddy.filterNotNull().first() } ?: return Result.success()
        return try {
            val printers = api.printers().filter { it.isActive }
            val live = coroutineScope {
                printers.map { p -> async { runCatching { api.status(p.id) }.getOrNull()?.let { LivePrinter(p, it) } } }.awaitAll()
            }.filterNotNull()
            ProgressWidget.update(applicationContext, live, settings.hideInWidgets)
            Result.success()
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            // The next half hour tries again; no retry storm for a widget.
            Result.success()
        }
    }

    companion object {
        private const val NAME = "widget-refresh"

        fun schedule(context: Context) {
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                PeriodicWorkRequestBuilder<WidgetRefreshWorker>(30, TimeUnit.MINUTES)
                    .setConstraints(CheckNetwork.constraints)
                    .build(),
            )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(NAME)
        }
    }
}
