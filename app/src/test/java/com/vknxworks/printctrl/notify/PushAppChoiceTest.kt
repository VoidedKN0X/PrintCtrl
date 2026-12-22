package com.vknxworks.printctrl.notify

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushAppChoiceTest {
    private val ntfy = UnifiedPush.NTFY

    @Test fun ntfyIsListedFirst() {
        assertEquals(listOf(ntfy, "org.example.a", "org.example.z"), UnifiedPush.ntfyFirst(listOf("org.example.z", ntfy, "org.example.a")))
        assertEquals(listOf("org.example.a", "org.example.z"), UnifiedPush.ntfyFirst(listOf("org.example.z", "org.example.a")))
    }

    @Test fun theSavedPushAppIsKeptWhileItIsInstalled() {
        assertEquals("org.example.a", UnifiedPush.preferred("org.example.a", listOf(ntfy, "org.example.a")))
    }

    @Test fun withoutAChoiceTheFirstInstalledOneIsUsed() {
        assertEquals(ntfy, UnifiedPush.preferred(null, listOf(ntfy, "org.example.a")))
        assertEquals("org.example.a", UnifiedPush.preferred(null, listOf("org.example.a")))
    }

    @Test fun aSavedPushAppThatIsGoneGivesWayToAnInstalledOne() {
        assertEquals(ntfy, UnifiedPush.preferred("org.example.gone", listOf(ntfy)))
        assertNull(UnifiedPush.preferred("org.example.gone", emptyList()))
        assertNull(UnifiedPush.preferred(null, emptyList()))
    }
}
