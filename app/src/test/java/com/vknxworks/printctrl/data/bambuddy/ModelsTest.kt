package com.vknxworks.printctrl.data.bambuddy

import com.vknxworks.printctrl.data.net.ApiJson
import kotlinx.serialization.builtins.ListSerializer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsTest {
    private val full = """{"id":3,"name":"X1C","connected":true,"state":"RUNNING","subtask_name":"Benchy","current_print":"benchy.gcode","progress":41.5,
        "remaining_time":37,"layer_num":12,"total_layers":120,"temperatures":{"nozzle":219.6,"nozzle_target":220,"bed":60,"chamber":38.5},
        "cover_url":"/cover/3","tray_now":5,"current_archive_id":77,"something_new":{"a":1},
        "ams":[{"id":0,"humidity":21,"temp":28.4,"module_type":"n3f","dry_time":0,"tray":[{"id":0,"tray_color":"FF8800FF","tray_type":"PLA","remain":80,"state":11},{"id":1,"remain":-1,"state":9}]},
               {"id":1,"module_type":"n3s","dry_status":2,"dry_time":95,"is_ams_ht":true,"tray":[{"id":0,"tray_type":"PA-CF"}]},
               {"id":2,"module_type":"ams","tray":[]}]}"""

    @Test fun readsAFullStatusAndIgnoresWhatItDoesNotKnow() {
        val s = ApiJson.decodeFromString(PrinterStatus.serializer(), full)
        assertEquals(3, s.id)
        assertEquals(PrintPhase.PRINTING, s.phase)
        assertEquals("Benchy", s.jobName)
        assertEquals(219.6, s.nozzle!!, 1e-9)
        assertEquals(220.0, s.nozzleTarget!!, 1e-9)
        assertNull(s.bedTarget)
        assertEquals(5, s.trayNow)
        assertEquals(3, s.ams!!.size)
        assertEquals("FF8800FF", s.ams!![0].tray[0].trayColor)
        assertEquals(-1, s.ams!![0].tray[1].remain)
    }

    @Test fun whichAmsCanDryAndHowHot() {
        val ams = ApiJson.decodeFromString(PrinterStatus.serializer(), full).ams!!
        assertTrue(ams[0].canDry); assertEquals(65, ams[0].maxDryTemp); assertFalse(ams[0].drying)
        assertTrue(ams[1].canDry); assertEquals(85, ams[1].maxDryTemp); assertTrue(ams[1].drying)
        assertFalse(ams[2].canDry)
        // Cooling down still counts as a running cycle; stopping and errors don't.
        assertTrue(AmsUnit(dryStatus = 3).drying)
        assertFalse(AmsUnit(dryStatus = 4).drying)
        assertFalse(AmsUnit(dryStatus = 5).drying)
    }

    @Test fun aLiveUpdateKeepsWhatItLeavesOut() {
        val before = ApiJson.decodeFromString(PrinterStatus.serializer(), full)
        val update = ApiJson.decodeFromString(PrinterStatus.serializer(), """{"connected":true,"state":"PAUSE","progress":42.0}""")
        val merged = update.merge(before)
        assertEquals(3, merged.id)
        assertEquals("X1C", merged.name)
        assertEquals("/cover/3", merged.coverUrl)
        assertEquals(77, merged.currentArchiveId)
        assertEquals(3, merged.ams!!.size)
        assertEquals(PrintPhase.PAUSED, merged.phase)
        assertEquals(42.0, merged.progress!!, 1e-9)
        // An update that does carry AMS data replaces it, also when it is empty.
        assertEquals(0, update.copy(ams = emptyList()).merge(before).ams!!.size)
        assertEquals(update, update.merge(null))
    }

    @Test fun phases() {
        assertEquals(PrintPhase.OFFLINE, PrintPhase.of(false, "RUNNING"))
        assertEquals(PrintPhase.PREPARING, PrintPhase.of(true, "slicing"))
        assertEquals(PrintPhase.PREPARING, PrintPhase.of(true, "PREPARE"))
        assertEquals(PrintPhase.FINISHED, PrintPhase.of(true, "FINISH"))
        assertEquals(PrintPhase.FAILED, PrintPhase.of(true, "FAILED"))
        assertEquals(PrintPhase.UNKNOWN, PrintPhase.of(true, null))
        assertEquals(PrintPhase.UNKNOWN, PrintPhase.of(true, "unknown"))
        assertTrue(PrintPhase.PAUSED.isActive)
        assertFalse(PrintPhase.FINISHED.isActive)
    }

    @Test fun jobNameFallsBack() {
        assertEquals("file.gcode", PrinterStatus(subtaskName = " ", currentPrint = "file.gcode").jobName)
        assertNull(PrinterStatus(subtaskName = "", currentPrint = "").jobName)
    }

    private fun queue(json: String) = ApiJson.decodeFromString(ListSerializer(QueueItem.serializer()), json)

    @Test fun aJobInBothQueueAnswersShowsOnce() {
        val printing = queue("""[{"id":7,"status":"printing","archive_name":"Benchy"}]""")
        val pending = queue("""[{"id":7,"status":"pending","archive_name":"Benchy"},{"id":8,"library_file_name":"Vase"},{"id":9}]""")
        val merged = mergeQueue(printing, pending)
        assertEquals(listOf(7, 8, 9), merged.map { it.id })
        assertEquals(listOf("Benchy", "Vase", "#9"), merged.map { it.name })
        assertEquals(emptyList<QueueItem>(), mergeQueue(emptyList(), emptyList()))
    }
}
