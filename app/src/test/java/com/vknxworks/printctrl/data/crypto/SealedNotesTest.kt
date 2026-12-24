package com.vknxworks.printctrl.data.crypto

import com.vknxworks.printctrl.data.FakePrefs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** What the notification checks remember is never saved unencrypted, also not while there is no key. */
class SealedNotesTest {
    private val map = mutableMapOf<String, Any?>()
    private var key: ByteArray? = ByteArray(32) { 3 }
    private fun notes() = SealedNotes(FakePrefs(map)) { key }

    @Test fun savedEncryptedAndOnlyWhenChanged() {
        val n = notes()
        n["p1"] = "PRINTING|vase"
        val stored = map["p1"] as String
        assertTrue(SealedText.isSealed(stored))
        n["p1"] = "PRINTING|vase"
        assertEquals(stored, map["p1"])
        assertEquals("PRINTING|vase", notes()["p1"])
    }

    @Test fun withoutAKeyNothingIsWritten() {
        val n = notes()
        n["p1"] = "a"
        val before = map.toMap()
        key = null
        val m = notes()
        assertNull(m["p1"])
        m["p1"] = "b"
        m["p2"] = "c"
        assertEquals("b", m["p1"])
        assertTrue("p2" in m)
        assertEquals(before, map)
        // The key is back: the next change is saved again.
        key = ByteArray(32) { 3 }
        assertEquals("a", notes()["p1"])
        m["p1"] = "b"
        assertEquals("b", notes()["p1"])
        m.clear()
        assertFalse("p2" in m)
        assertTrue(map.isEmpty())
    }

    @Test fun anOrdinaryNoteFromBeforeIsReadAndEncrypted() {
        map["p1"] = "a"
        val working = key
        key = null
        assertEquals("a", notes()["p1"])
        assertEquals("a", map["p1"])
        // The first time it's read with a key.
        key = working
        val n = notes()
        assertEquals("a", n["p1"])
        assertTrue(SealedText.isSealed(map["p1"] as String))
        assertEquals("a", n["p1"])
    }
}
