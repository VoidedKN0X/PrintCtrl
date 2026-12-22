package com.vknxworks.printctrl.data

import com.vknxworks.printctrl.data.bambuddy.PrintersRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StatusMessageTest {
    private val status = """{"type": "printer_status", "printer_id": 12, "data": {"connected": true, "ams": [{"tray": [{"state": 11}]}], "state": "RUNNING", "progress": 41.5}}"""

    @Test fun aStatusMessageIsRecognisedWithoutReadingItAll() {
        assertTrue(PrintersRepository.isStatusMessage(status))
        assertEquals(12, PrintersRepository.messagePrinterId(status))
        assertEquals("RUNNING", PrintersRepository.messageState(status))
    }

    @Test fun theStateOfAnAmsTrayIsNotThePrinters() = assertNull(PrintersRepository.messageState("""{"tray": [{"state": 11}]}"""))

    @Test fun otherMessagesAreReadAtOnce() {
        assertFalse(PrintersRepository.isStatusMessage("""{"type": "print_complete", "printer_id": 12}"""))
        assertFalse(PrintersRepository.isStatusMessage("not json"))
    }
}
