package com.vknxworks.printctrl.notify

import com.vknxworks.printctrl.data.settings.PrintEvent
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PushMessagesTest {
    private fun parse(s: String) = PushMessages.parse(s.toByteArray())

    @Test fun bambuddyWebhookBody() {
        val p = parse("""{"title":"Print finished","message":"Benchy took 42 minutes","event":"print_complete","printer":"X1C","filename":"benchy.3mf","timestamp":"2026-01-01T10:00:00"}""")
        assert(p == PushMessages.Push("print_complete", "Print finished", "Benchy took 42 minutes", "X1C", "benchy.3mf"))
    }

    @Test fun plainTextIsShownAsItCame() {
        val p = parse("Hello from ntfy")
        assertEquals("Hello from ntfy", p.message)
        assertNull(p.event)
        assertNull(p.title)
    }

    @Test fun blankAndMissingValuesAreNull() {
        val p = parse("""{"title":"  ","message":null,"event":"print_failed","printer":7}""")
        assertNull(p.title)
        assertNull(p.message)
        assertEquals("print_failed", p.event)
        assertEquals("7", p.printer)
        assertNull(parse("").message)
    }

    @Test fun jsonThatIsNotAnObjectIsText() {
        assertEquals("[1,2,3]", parse("[1,2,3]").message)
        assertEquals("{not json", parse("{not json").message)
    }

    @Test fun longTextsAreCut() {
        val p = parse("""{"title":"${"t".repeat(900)}","message":"${"m".repeat(900)}"}""")
        assertEquals(500, p.title!!.length)
        assertEquals(500, p.message!!.length)
        assertEquals(500, parse("x".repeat(5000)).message!!.length)
    }

    @Test fun eventsFallUnderTheirSwitch() {
        assertEquals(PrintEvent.FINISHED, PushMessages.eventFor("print_complete"))
        assertEquals(PrintEvent.FAILED, PushMessages.eventFor("print_failed"))
        assertEquals(PrintEvent.FAILED, PushMessages.eventFor("print_stopped"))
        assertEquals(PrintEvent.HMS, PushMessages.eventFor("printer_error"))
        assertEquals(PrintEvent.AI, PushMessages.eventFor("ai_failure_detection"))
        assertEquals(PrintEvent.AMS, PushMessages.eventFor("ams_humidity_high"))
        assertEquals(PrintEvent.AMS, PushMessages.eventFor("print_missing_spool_assignment"))
        assertEquals(PrintEvent.RUNOUT, PushMessages.eventFor("filament_low"))
        assertNull(PushMessages.eventFor("print_start"))
        assertNull(PushMessages.eventFor("test"))
    }
}
