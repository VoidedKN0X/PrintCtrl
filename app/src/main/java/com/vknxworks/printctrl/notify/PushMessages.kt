package com.vknxworks.printctrl.notify

import android.content.Context
import com.vknxworks.printctrl.container
import com.vknxworks.printctrl.data.net.ApiJson
import com.vknxworks.printctrl.data.settings.NotifyMode
import com.vknxworks.printctrl.data.settings.PrintEvent
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/**
 * Messages from Bambuddy's generic webhook notification provider, delivered through UnifiedPush. The
 * body is Bambuddy's JSON: title, message, the event name and its variables, with the printer by name.
 * Anything else (a plain-text ntfy message, say) is still shown, with its text as it came.
 */
object PushMessages {
    suspend fun handle(context: Context, bytes: ByteArray) {
        val c = context.container
        // The stored settings: a push often starts PrintCtrl, before the settings have been read.
        val settings = c.settings.current()
        // While the settings can't be read, a message that arrives is shown: it only comes when that was set up.
        if (settings.notifyMode != NotifyMode.PUSH && !c.settings.safe.unreadable.value) return
        val push = parse(bytes)
        val eventName = push.event
        val title = push.title
        val message = push.message
        val printerName = push.printer
        val printerId = printerName?.let { name ->
            c.printers.state.value.printers.firstOrNull { it.name.equals(name, ignoreCase = true) }?.id
                ?: KnownPrinters.read(context).firstOrNull { it.name.equals(name, ignoreCase = true) }?.id
        }

        // Every message is also a hint to look at the printers now (progress notification).
        PollWorker.now(context)
        if (eventName == "print_start") {
            PrintMonitorService.start(context, settings.progressNotification)
            return
        }
        val event = eventName?.let { eventFor(it) }
        when {
            event != null -> if (event in settings.events) {
                Notifier.event(context, printerId ?: -1, printerName ?: title.orEmpty(), event, message ?: push.filename)
            }
            // Bambuddy's test message, or any other event: show it as it came, so a setup can be checked.
            title != null || message != null -> Notifier.plain(context, printerId ?: -1, title ?: "Bambuddy", message.orEmpty())
        }
    }

    private const val MAX_TEXT = 500

    /** What a push says. Every text is at most [MAX_TEXT] characters; blank ones are null. */
    data class Push(val event: String?, val title: String?, val message: String?, val printer: String?, val filename: String?)

    /**
     * Reads a push body: Bambuddy's JSON, or any other text (then the text itself is the message). Anyone who
     * knows the push address can post to it, so what gets shown is kept short.
     */
    internal fun parse(bytes: ByteArray): Push {
        val text = bytes.toString(Charsets.UTF_8)
        val obj = runCatching { ApiJson.parseToJsonElement(text) as? JsonObject }.getOrNull()
        fun str(key: String) = (obj?.get(key) as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }?.take(MAX_TEXT)
        return Push(
            event = str("event"),
            title = str("title"),
            message = str("message") ?: if (obj == null) text.take(MAX_TEXT).takeIf { it.isNotBlank() } else null,
            printer = str("printer"),
            filename = str("filename"),
        )
    }

    /** Bambuddy's event names and the toggle each falls under. */
    fun eventFor(name: String): PrintEvent? = when (name) {
        "print_complete" -> PrintEvent.FINISHED
        "print_failed", "print_stopped" -> PrintEvent.FAILED
        "printer_error" -> PrintEvent.HMS
        "ai_failure_detection" -> PrintEvent.AI
        "ams_humidity_high", "ams_temperature_high", "ams_drying_suspended", "ams_ht_humidity_high", "ams_ht_temperature_high",
        "print_missing_spool_assignment" -> PrintEvent.AMS
        "filament_low" -> PrintEvent.RUNOUT
        else -> null
    }
}
