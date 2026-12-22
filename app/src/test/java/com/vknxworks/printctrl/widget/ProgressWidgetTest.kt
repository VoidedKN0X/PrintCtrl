package com.vknxworks.printctrl.widget

import com.vknxworks.printctrl.data.bambuddy.LivePrinter
import com.vknxworks.printctrl.data.bambuddy.Printer
import com.vknxworks.printctrl.data.bambuddy.PrinterStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProgressWidgetTest {
    private fun printer(id: Int, name: String, state: String?, connected: Boolean = true, progress: Double? = null, left: Int? = null, job: String? = null) =
        LivePrinter(Printer(id = id, name = name), PrinterStatus(id = id, name = name, connected = connected, state = state, progress = progress, remainingTime = left, subtaskName = job))

    @Test fun nothingToShowWithoutAPrint() {
        assertNull(ProgressWidget.pick(emptyList()))
        assertNull(ProgressWidget.pick(listOf(printer(1, "A1", "IDLE"), printer(2, "X1", "FINISH"), printer(3, "P1", "RUNNING", connected = false))))
    }

    @Test fun theRunningPrintWithItsNumbers() {
        val w = ProgressWidget.pick(listOf(printer(1, "A1 mini", "IDLE"), printer(2, "X1C", "RUNNING", progress = 41.6, left = 95, job = "Benchy")))
        assertEquals(WidgetPrint("X1C", "Benchy", 42, 95, paused = false), w)
    }

    @Test fun printingComesBeforePausedAndPreparing() {
        val all = listOf(printer(1, "One", "PREPARE"), printer(2, "Two", "PAUSE", progress = 10.0), printer(3, "Three", "RUNNING", progress = 5.0), printer(4, "Four", "RUNNING", progress = 80.0))
        assertEquals("Three", ProgressWidget.pick(all)!!.printer)
        assertEquals(WidgetPrint("Two", "", 10, null, paused = true), ProgressWidget.pick(all.take(2)))
        assertEquals("One", ProgressWidget.pick(all.take(1))!!.printer)
    }

    @Test fun oddNumbersStayInRange() {
        assertEquals(100, ProgressWidget.pick(listOf(printer(1, "A", "RUNNING", progress = 250.0)))!!.percent)
        assertEquals(0, ProgressWidget.pick(listOf(printer(1, "A", "RUNNING", progress = -3.0)))!!.percent)
        assertNull(ProgressWidget.pick(listOf(printer(1, "A", "RUNNING", left = -1)))!!.minutesLeft)
        assertEquals(60, ProgressWidget.pick(listOf(printer(1, "x".repeat(200), "RUNNING")))!!.printer.length)
    }

    @Test fun whatIsKeptForTheWidgetReadsBackTheSame() {
        val w = WidgetPrint("X1C · workshop", "Gearbox housing v3", 99, 1, paused = false)
        assertEquals(w, ProgressWidget.decode(ProgressWidget.encode(w, hidden = false)))
        val paused = WidgetPrint("A1", "", 7, null, paused = true)
        assertEquals(paused, ProgressWidget.decode(ProgressWidget.encode(paused, hidden = false)))
    }

    @Test fun hiddenKeepsNothingOfThePrint() {
        val w = WidgetPrint("X1C", "Secret part", 50, 10, paused = false)
        assertEquals("hidden", ProgressWidget.encode(w, hidden = true))
        assertNull(ProgressWidget.decode("hidden"))
        assertEquals("idle", ProgressWidget.encode(null, hidden = false))
        assertNull(ProgressWidget.decode("idle"))
        assertNull(ProgressWidget.decode(null))
        assertNull(ProgressWidget.decode("print\u001Fonly two"))
    }
}
