package com.vknxworks.printctrl.data.servers

import androidx.datastore.preferences.core.mutablePreferencesOf
import org.junit.Assert.assertEquals
import org.junit.Test

class DamagedServersTest {
    @Test fun aListThatCantBeReadIsKeptOnceUnderItsOwnName() {
        val prefs = mutablePreferencesOf(SERVERS to "{half a li")
        prefs.putServer(ServerKind.BAMBUDDY, ServerConfig(listOf("http://192.168.0.10:8000/")), 1)
        prefs.putServer(ServerKind.SPOOLMAN, ServerConfig(listOf("http://192.168.0.10:7912/")), 2)
        val aside = prefs.asMap().filterKeys { it.name.startsWith("servers_unreadable_") }
        assertEquals(listOf<Any>("{half a li"), aside.values.toList())
    }

    @Test fun aGoodListIsNotPutAside() {
        val prefs = mutablePreferencesOf()
        prefs.putServer(ServerKind.BAMBUDDY, ServerConfig(listOf("http://192.168.0.10:8000/")), 1)
        prefs.putServer(ServerKind.BAMBUDDY, null, 2)
        assertEquals(setOf("servers"), prefs.asMap().keys.map { it.name }.toSet())
    }
}
