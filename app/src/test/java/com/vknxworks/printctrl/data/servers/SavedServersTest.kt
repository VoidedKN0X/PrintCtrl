package com.vknxworks.printctrl.data.servers

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.vknxworks.printctrl.data.settings.SafePrefs
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.File
import java.nio.file.Files

/** What a settings file gets: the saved servers, or word that they can't be read. Never "no servers" for that. */
class SavedServersTest {
    private val dir: File = Files.createTempDirectory("servers").toFile()
    private val file = File(dir, "app.preferences_pb")

    @After fun clean() { dir.deleteRecursively() }

    private fun start(block: suspend (SafePrefs, ServerStore) -> Unit) = runBlocking {
        val job = Job()
        val scope = CoroutineScope(Dispatchers.IO + job)
        try {
            val safe = SafePrefs(PreferenceDataStoreFactory.create(scope = scope) { file }, file) {}
            withTimeout(20_000) { block(safe, ServerStore(safe, scope)) }
        } finally {
            job.cancelAndJoin()
        }
    }

    @Test fun theFirstReadIsWaitedFor() {
        start { _, s -> assertEquals(ServerSetup(), s.saved()) }
        start { _, s -> s.save(ServerKind.SPOOLMAN, ServerConfig(addresses = listOf("https://spool.example.org"))) }
        start { _, s -> assertEquals(listOf("https://spool.example.org"), s.saved()!!.spoolman!!.addresses) }
    }

    @Test fun aDamagedFileOrListIsNotNoServers() {
        start { _, s -> s.save(ServerKind.SPOOLMAN, ServerConfig(addresses = listOf("https://spool.example.org"))) }
        val whole = file.readBytes()
        file.writeBytes(whole.copyOf(whole.size - 3))
        start { _, s -> assertNull(s.saved()) }
        file.writeBytes(whole)
        start { safe, _ -> safe.edit { it[SERVERS] = "{ not a list" } }
        start { _, s -> assertNull(s.saved()) }
    }
}
