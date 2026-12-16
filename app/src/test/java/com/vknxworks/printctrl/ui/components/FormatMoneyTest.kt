package com.vknxworks.printctrl.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import java.text.DecimalFormat
import java.text.NumberFormat
import java.util.Locale

/** Money uses the same decimal and grouping marks as the locale's plain numbers (Android's en-BE didn't). */
class FormatMoneyTest {
    @Test fun marksFollowPlainNumbers() {
        for (tag in listOf("en-BE", "nl-BE", "fr-BE", "de-DE", "en-US", "en-GB")) {
            val l = Locale.forLanguageTag(tag)
            val plain = (NumberFormat.getNumberInstance(l) as DecimalFormat).decimalFormatSymbols
            val digits = formatMoney(1649.8, "EUR", l).filter { it.isDigit() || it == plain.decimalSeparator || it == plain.groupingSeparator }
            assertEquals(tag, "1${plain.groupingSeparator}649${plain.decimalSeparator}80", digits)
        }
    }

    @Test fun yenHasNoDecimals() {
        assertEquals("1,650", formatMoney(1649.8, "JPY", Locale.US).filter { it.isDigit() || it == ',' || it == '.' })
    }
}
