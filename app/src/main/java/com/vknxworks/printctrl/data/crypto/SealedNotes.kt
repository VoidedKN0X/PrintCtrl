package com.vknxworks.printctrl.data.crypto

import android.content.SharedPreferences
import java.util.concurrent.ConcurrentHashMap

/**
 * Short notes kept in [prefs], encrypted ([SealedText]) with the data key that [key] gives. While there is no key, a note
 * is only remembered as long as the app runs: it is never saved unencrypted. One that can't be opened counts as absent.
 *
 * A note from before encryption was saved as ordinary text. It stays that way for as long as there is no key, and is
 * encrypted the first time it's read or changed with one.
 */
class SealedNotes(private val prefs: SharedPreferences, private val key: () -> ByteArray?) {
    private val unsaved = ConcurrentHashMap<String, String>()

    operator fun get(name: String): String? {
        unsaved[name]?.let { return it }
        val stored = prefs.getString(name, null) ?: return null
        if (SealedText.isSealed(stored)) return SealedText.open(key(), stored)
        SealedText.seal(key(), stored)?.let { prefs.edit().putString(name, it).apply() }
        return stored
    }

    /**
     * An encrypted copy looks different every time it's made, so it's only written when [text] changed, or to encrypt a
     * copy that was saved the ordinary way.
     */
    operator fun set(name: String, text: String) {
        val stored = prefs.getString(name, null)
        if (!unsaved.containsKey(name) && stored != null && SealedText.isSealed(stored) && get(name) == text) return
        val sealed = SealedText.seal(key(), text)
        if (sealed == null) {
            unsaved[name] = text
        } else {
            prefs.edit().putString(name, sealed).apply()
            unsaved.remove(name)
        }
    }

    operator fun contains(name: String) = unsaved.containsKey(name) || prefs.contains(name)

    fun remove(name: String) {
        unsaved.remove(name)
        prefs.edit().remove(name).apply()
    }

    fun clear() {
        unsaved.clear()
        prefs.edit().clear().apply()
    }
}
