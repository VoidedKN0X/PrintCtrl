package com.vknxworks.printctrl.data.servers

import org.junit.Assert.assertEquals
import com.vknxworks.printctrl.data.auth.LockedException
import com.vknxworks.printctrl.data.auth.SavedTexts
import com.vknxworks.printctrl.data.auth.Sealer
import com.vknxworks.printctrl.data.auth.Secret
import com.vknxworks.printctrl.data.auth.SecretBox
import com.vknxworks.printctrl.data.auth.StorageBusyException
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

/** Which saved address is in use: only ever the one the user picked. */
class ServerConfigTest {
    private val two = ServerConfig(addresses = listOf("http://192.168.0.10:8000", "https://bambuddy.example.org"))

    @Test fun theFirstAddressUntilAnotherIsPicked() {
        assertEquals("http://192.168.0.10:8000", two.activeAddress())
        assertEquals(0, two.activeIndex)
    }

    @Test fun thePickedAddressIsUsed() {
        val picked = two.copy(active = 1)
        assertEquals("https://bambuddy.example.org", picked.activeAddress())
        assertEquals(1, picked.activeIndex)
    }

    @Test fun aPickThatIsGoneFallsBackToTheFirst() {
        val stale = two.copy(active = 5)
        assertEquals("http://192.168.0.10:8000", stale.activeAddress())
        assertEquals(0, stale.activeIndex)
        assertEquals(0, two.copy(active = -1).activeIndex)
    }

    @Test fun noAddressesNoConnection() {
        assertNull(ServerConfig().activeAddress())
        assertEquals(0, ServerConfig().activeIndex)
    }

    private class Box : SecretBox {
        var failing = 0
        var dead = setOf<String>()
        override fun encrypt(plain: String) = "new:$plain"
        override fun decrypt(encoded: String): Secret = when {
            encoded.isEmpty() -> Secret.Text("")
            failing > 0 -> { failing--; Secret.Unreadable(busy = true) }
            encoded.substringBefore(':') in dead -> Secret.Unreadable(busy = false)
            else -> Secret.Text(encoded.substringAfter(':'))
        }
        override fun isOld(encoded: String) = encoded.startsWith("old:")
        override fun pause() = Unit
    }

    private class Lock(override var isOpen: Boolean = true, override var isOn: Boolean = true) : Sealer {
        override fun isSealed(plain: String) = plain.startsWith("<")
        override fun seal(plain: String) = if (isOpen) "<$plain" else null
        override fun open(sealed: String) = if (isOpen) sealed.removePrefix("<") else null
    }

    private val box = Box()
    private val lock = Lock()
    private val texts = SavedTexts(box, lock)
    private val saved = two.copy(apiKey = "old:k1", username = "alice", password = "old:p1")

    @Test fun theLoginEachServerTakes() {
        assertEquals("k1", saved.login(ServerKind.BAMBUDDY, texts = texts).apiKey)
        assertEquals("p1", saved.login(ServerKind.SPOOLMAN, texts = texts).password)
        assertEquals(SavedLogin(), saved.copy(username = null).login(ServerKind.SPOOLMAN, texts = texts))
        assertEquals(SavedLogin(), two.login(ServerKind.BAMBUDDY, texts = texts))
    }

    @Test fun aServerSavedWhileTheLockGoesOff() {
        val sealed = two.copy(apiKey = "new:<k1", username = "alice", password = "new:<p1")
        // The lock stays on: as it was written.
        assertEquals(sealed, sealed.toSave(seal = true, texts))
        // Going off, its key still there: saved without the seal.
        assertEquals(sealed.copy(apiKey = "new:k1", password = "new:p1"), sealed.toSave(seal = false, texts))
        // Locked at that moment: sealed, for the next unlock.
        lock.isOpen = false
        assertEquals(sealed, sealed.toSave(seal = false, texts))
        // Off, and the key gone: not saved, and said.
        lock.isOn = false
        assertThrows(SecretNotReadable::class.java) { sealed.toSave(seal = false, texts) }
        assertThrows(SecretNotReadable::class.java) { sealed.copy(apiKey = null).toSave(seal = false, texts) }
        // Nothing sealed in it: saved as always.
        assertEquals(two.copy(apiKey = "new:k1"), two.copy(apiKey = "new:k1").toSave(seal = false, texts))
        assertEquals(two, two.toSave(seal = false, texts))
    }

    @Test fun aLoginThatCantBeOpenedIsNotNoLogin() {
        box.failing = 1
        assertEquals(SavedLogin(lost = true, busy = true), saved.login(ServerKind.BAMBUDDY, texts = texts))
        box.failing = 1
        assertEquals("k1", saved.login(ServerKind.BAMBUDDY, wait = true, texts = texts).apiKey)
        box.dead = setOf("old")
        assertEquals(SavedLogin(lost = true), saved.login(ServerKind.SPOOLMAN, texts = texts))
    }

    @Test fun sealingIsAllOrNothingAndKeepsWhatCantBeOpened() {
        assertEquals(saved.copy(apiKey = "new:<k1", password = "new:<p1"), saved.resealed(true, texts))
        // With a newer key, also without the lock.
        assertEquals(saved.copy(apiKey = "new:k1", password = "new:p1"), saved.resealed(false, texts))
        box.failing = 1
        assertThrows(StorageBusyException::class.java) { saved.resealed(true, texts) }
        box.dead = setOf("old")
        assertEquals(saved, saved.resealed(true, texts))
        val sealed = two.copy(apiKey = "new:<k1")
        assertEquals(sealed, sealed.resealed(true, texts))
        lock.isOpen = false
        assertEquals(SavedLogin(lost = true, busy = true), sealed.login(ServerKind.BAMBUDDY, texts = texts))
        assertThrows(LockedException::class.java) { sealed.resealed(false, texts) }
    }

    private val home = saved.copy(addresses = listOf("https://print.example.org", "http://192.168.0.10:8000"))
    private fun ServerConfig.keepFor(vararg now: String) = keep(apiKey, now.map { it.toHttpUrl() }, texts)

    @Test fun anEmptyFieldKeepsTheSavedSecretOrStops() {
        assertEquals("k1", home.keepFor("https://print.example.org"))
        assertEquals(null, home.copy(apiKey = null).keepFor("https://print.example.org"))
        // Never "no key" for one that is there but can't be read: that would be saved over it.
        box.failing = 2
        assertEquals(true, assertThrows(SecretNotReadable::class.java) { home.keepFor("https://print.example.org") }.busy)
        box.failing = 0
        box.dead = setOf("old")
        assertEquals(false, assertThrows(SecretNotReadable::class.java) { home.keepFor("https://print.example.org") }.busy)
        lock.isOpen = false
        assertThrows(SecretNotReadable::class.java) { home.copy(apiKey = "new:<k1").keepFor("https://print.example.org") }
    }

    @Test fun aSavedSecretIsNotForAnotherServer() {
        assertEquals("k1", home.keepFor("http://192.168.0.10:8000"))
        assertEquals("k1", home.keepFor("https://192.168.0.10:8000"))
        for (other in listOf("https://other.example.org", "https://print.example.org:8443", "http://print.example.org", "http://192.168.0.11:8000")) {
            assertThrows(other, SecretNeededAgain::class.java) { home.keepFor(other) }
            // Nor when only the second address is new.
            val e = assertThrows(other, SecretNeededAgain::class.java) { home.keepFor("https://print.example.org", other) }
            assertEquals(other.toHttpUrl().host, e.host)
        }
        // The same servers in another order, or with another path.
        assertEquals("k1", home.keepFor("http://192.168.0.10:8000/print", "https://print.example.org/bambuddy"))
    }
}
