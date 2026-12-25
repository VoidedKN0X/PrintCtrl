package com.vknxworks.printctrl.notify

import android.content.Context
import com.vknxworks.printctrl.data.crypto.DataAtRest
import com.vknxworks.printctrl.data.crypto.SealedText
import com.vknxworks.printctrl.data.bambuddy.LivePrinter
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

/** A printer's id and name, nothing else. */
@Serializable
data class KnownPrinter(val id: Int, val name: String)

/**
 * Remembers which printer id belongs to which printer name. A push message from Bambuddy names the
 * printer; when it arrives while PrintCtrl isn't running, the printers haven't been loaded yet, and this
 * list lets the notification still open the right printer page. Only ids and names are kept: no job
 * names, progress or pictures. The saved list is encrypted at rest with the app's data key ([SealedText]);
 * a list that can't be opened counts as empty until the printers load again. Reading and saving ask for
 * that key, which can be slow the first time: never on the main thread.
 */
object KnownPrinters {
    private val json = Json { ignoreUnknownKeys = true }
    private val serializer = ListSerializer(KnownPrinter.serializer())
    private const val PREFS = "known_printers"
    private const val KEY = "printers"

    /** Where the removed home-screen widget kept its copy of the printers (with job names and progress). */
    private const val OLD_PREFS = "widget"
    private const val OLD_COVER_PREFIX = "widget-cover-"

    @Volatile
    private var last: List<KnownPrinter>? = null

    /** [last] couldn't be encrypted yet, so what is saved is older. */
    @Volatile
    private var unsaved = false

    fun read(context: Context): List<KnownPrinter> {
        last?.let { return it }
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            // Until the first printer update after updating the app: the names the widget had saved.
            ?: context.getSharedPreferences(OLD_PREFS, Context.MODE_PRIVATE).getString(KEY, null)
            ?: return emptyList()
        // The key is only asked for when the saved list is encrypted.
        val plain = (if (SealedText.isSealed(raw)) SealedText.open(DataAtRest.key(context), raw) else raw)
            ?: return emptyList()
        return runCatching { json.decodeFromString(serializer, plain) }.getOrDefault(emptyList())
    }

    /**
     * Encrypts a list from before encryption now, not only when the printers have loaded again, and drops the one the
     * widget had, with its job names. Without a data key everything stays as it is until the next start.
     */
    @Synchronized
    fun sealOld(context: Context) {
        val mine = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saved = mine.getString(KEY, null)
        val raw = saved ?: context.getSharedPreferences(OLD_PREFS, Context.MODE_PRIVATE).getString(KEY, null) ?: return
        if (!SealedText.isSealed(raw)) {
            val sealed = sealedFrom(raw) { DataAtRest.key(context) } ?: return
            if (!mine.edit().putString(KEY, sealed).commit()) return
        }
        dropWidgetLeftovers(context)
    }

    /** The ids and names in [raw], encrypted; null when it can't be read or there is no key. */
    internal fun sealedFrom(raw: String, key: () -> ByteArray?): String? {
        val list = runCatching { json.decodeFromString(serializer, raw) }.getOrNull() ?: return null
        return SealedText.seal(key(), json.encodeToString(serializer, list))
    }

    /** Saves the ids and names of [printers]; writes only when they changed. */
    @Synchronized
    fun save(context: Context, printers: List<LivePrinter>) {
        val now = printers.map { KnownPrinter(it.id, it.name) }
        if (now == last && !unsaved) return
        last = now
        // Without a data key they are only remembered while the app runs, and saved at the first chance.
        unsaved = true
        val sealed = SealedText.seal(DataAtRest.key(context), json.encodeToString(serializer, now)) ?: return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, sealed).apply()
        unsaved = false
        dropWidgetLeftovers(context)
    }

    /** Forgets every printer (the Bambuddy server was removed). */
    @Synchronized
    fun clear(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        last = null
        unsaved = false
        dropWidgetLeftovers(context)
    }

    /** What the removed widget left on the phone: its saved printer states and the job pictures it cached. */
    private fun dropWidgetLeftovers(context: Context) {
        runCatching {
            val old = context.getSharedPreferences(OLD_PREFS, Context.MODE_PRIVATE)
            if (old.contains(KEY)) old.edit().clear().apply()
            context.cacheDir.listFiles()?.filter { it.name.startsWith(OLD_COVER_PREFIX) }?.forEach { it.delete() }
        }
    }
}
