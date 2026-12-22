package com.vknxworks.printctrl.data.servers

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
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
}
