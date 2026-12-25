package com.vknxworks.printctrl.notify

import com.vknxworks.printctrl.data.crypto.SealedText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class KnownPrintersTest {
    private val key = ByteArray(32) { it.toByte() }

    @Test fun anOldListIsEncryptedWithNothingButIdsAndNames() {
        val sealed = KnownPrinters.sealedFrom("""[{"id":3,"name":"Workshop","job":"secret-part","progress":40}]""") { key }!!
        assertFalse("Workshop" in sealed)
        assertEquals("""[{"id":3,"name":"Workshop"}]""", SealedText.open(key, sealed))
    }

    @Test fun withoutAKeyOrAListNothingChanges() {
        assertNull(KnownPrinters.sealedFrom("""[{"id":3,"name":"Workshop"}]""") { null })
        assertNull(KnownPrinters.sealedFrom("not a list") { key })
    }
}
