package com.vknxworks.printctrl.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.view.View
import android.widget.RemoteViews
import com.vknxworks.printctrl.MainActivity
import com.vknxworks.printctrl.R
import com.vknxworks.printctrl.data.bambuddy.LivePrinter
import com.vknxworks.printctrl.data.bambuddy.PrintPhase
import kotlin.math.roundToInt

/** What the home-screen widget shows about the print it follows. Nothing else of a printer ever reaches the widget. */
data class WidgetPrint(val printer: String, val file: String, val percent: Int, val minutesLeft: Int?, val paused: Boolean)

/**
 * The "Print progress" home-screen widget: printer, file, percent and time left of the print that is running.
 *
 * It never asks a server anything itself. It is redrawn from what PrintCtrl already has: the printers the app and
 * the progress notification follow live, and the background check the app does anyway. With no print running it
 * says so and costs nothing. Plain RemoteViews: no widget library in the APK.
 */
object ProgressWidget {
    private const val PREFS = "progress_widget"
    private const val KEY_STATE = "state"
    private const val SEP = "\u001F"

    /** What was drawn last, so an unchanged reading (they arrive every second while printing) draws nothing. */
    @Volatile private var drawn: String? = null

    /** The print to show: one that is printing before one that is paused before one that is getting ready. */
    internal fun pick(printers: List<LivePrinter>): WidgetPrint? {
        fun rank(p: PrintPhase) = when (p) { PrintPhase.PRINTING -> 0; PrintPhase.PAUSED -> 1; PrintPhase.PREPARING -> 2; else -> 9 }
        val p = printers.filter { it.status?.phase?.isActive == true }.minWithOrNull(compareBy({ rank(it.status!!.phase) }, { it.id })) ?: return null
        val s = p.status ?: return null
        return WidgetPrint(
            printer = p.name.take(60),
            file = s.jobName.orEmpty().take(120),
            percent = (s.progress ?: 0.0).roundToInt().coerceIn(0, 100),
            minutesLeft = s.remainingTime?.takeIf { it >= 0 },
            paused = s.phase == PrintPhase.PAUSED,
        )
    }

    internal fun encode(w: WidgetPrint?, hidden: Boolean): String = when {
        hidden -> "hidden"
        w == null -> "idle"
        else -> listOf("print", w.printer, w.file, w.percent, w.minutesLeft ?: -1, w.paused).joinToString(SEP)
    }

    internal fun decode(s: String?): WidgetPrint? {
        val f = s?.split(SEP) ?: return null
        if (f.size != 6 || f[0] != "print") return null
        return WidgetPrint(f[1], f[2], f[3].toIntOrNull() ?: return null, f[4].toIntOrNull()?.takeIf { it >= 0 }, f[5] == "true")
    }

    private fun ids(context: Context): IntArray =
        AppWidgetManager.getInstance(context).getAppWidgetIds(ComponentName(context, ProgressWidgetProvider::class.java))

    /**
     * Called whenever PrintCtrl has fresh printer states. Does nothing while no widget is on the home screen, and
     * nothing when what would be shown hasn't changed. With [hidden] ("Hide in widgets") only "Locked" is kept and shown.
     */
    fun update(context: Context, printers: List<LivePrinter>, hidden: Boolean) {
        val state = encode(if (hidden) null else pick(printers), hidden)
        if (state == drawn) return
        val widgets = ids(context)
        if (widgets.isEmpty()) {
            // No widget placed: nothing is kept on the phone for one.
            if (drawn != null) context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
            drawn = null
            return
        }
        drawn = state
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_STATE, state).apply()
        AppWidgetManager.getInstance(context).updateAppWidget(widgets, views(context, state))
    }

    /** Draws the last known state again (a new widget, the launcher restarting, the phone starting). */
    fun redraw(context: Context, widgets: IntArray = ids(context)) {
        if (widgets.isEmpty()) return
        val state = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_STATE, null) ?: "idle"
        AppWidgetManager.getInstance(context).updateAppWidget(widgets, views(context, state))
    }

    fun forget(context: Context) {
        drawn = null
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    /** "1 h 30 min left", "12 min left"; null when the printer doesn't say. */
    internal fun timeLeft(context: Context, minutes: Int?): String? = when {
        minutes == null -> null
        minutes >= 60 -> context.getString(R.string.widget_left_hours, minutes / 60, minutes % 60)
        else -> context.getString(R.string.widget_left_minutes, minutes)
    }

    private fun views(context: Context, state: String): RemoteViews {
        val v = RemoteViews(context.packageName, R.layout.widget_progress)
        val open = PendingIntent.getActivity(
            context, 41_000,
            Intent(context, MainActivity::class.java).setAction(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        v.setOnClickPendingIntent(R.id.widget_root, open)
        val print = decode(state)
        when {
            state == "hidden" -> {
                v.setTextViewText(R.id.widget_title, context.getString(R.string.app_name))
                v.setTextViewText(R.id.widget_line, context.getString(R.string.widget_locked))
                v.setViewVisibility(R.id.widget_file, View.GONE)
                v.setViewVisibility(R.id.widget_bar, View.GONE)
            }
            print == null -> {
                v.setTextViewText(R.id.widget_title, context.getString(R.string.app_name))
                v.setTextViewText(R.id.widget_line, context.getString(R.string.widget_idle))
                v.setViewVisibility(R.id.widget_file, View.GONE)
                v.setViewVisibility(R.id.widget_bar, View.GONE)
            }
            else -> {
                v.setTextViewText(R.id.widget_title, print.printer)
                v.setTextViewText(R.id.widget_file, print.file)
                v.setViewVisibility(R.id.widget_file, if (print.file.isBlank()) View.GONE else View.VISIBLE)
                v.setViewVisibility(R.id.widget_bar, View.VISIBLE)
                v.setProgressBar(R.id.widget_bar, 100, print.percent, false)
                val percent = context.getString(R.string.widget_percent, print.percent)
                val rest = if (print.paused) context.getString(R.string.widget_paused) else timeLeft(context, print.minutesLeft)
                v.setTextViewText(R.id.widget_line, listOfNotNull(percent, rest).joinToString(" · "))
            }
        }
        return v
    }
}

/** The widget's receiver: only Android itself talks to it (not exported). */
class ProgressWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        runCatching { ProgressWidget.redraw(context, ids) }
        // Also after an app update or a restart of the phone (UPDATE: an existing schedule keeps its times).
        runCatching { WidgetRefreshWorker.schedule(context) }
    }

    override fun onEnabled(context: Context) {
        // The first widget was placed: look at the printers every half hour from now on.
        runCatching { WidgetRefreshWorker.schedule(context) }
    }

    override fun onDisabled(context: Context) {
        // The last widget was removed: nothing is kept for it any more, and nothing runs for it.
        runCatching { WidgetRefreshWorker.cancel(context) }
        runCatching { ProgressWidget.forget(context) }
    }
}
