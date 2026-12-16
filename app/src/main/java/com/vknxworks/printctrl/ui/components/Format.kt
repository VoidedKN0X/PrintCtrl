package com.vknxworks.printctrl.ui.components

import android.content.Context
import android.text.format.DateFormat
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import com.vknxworks.printctrl.R
import com.vknxworks.printctrl.data.bambuddy.PrintPhase
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/** "2 h 05 min", "45 min", "< 1 min". */
fun formatMinutes(context: Context, minutes: Int): String = when {
    minutes <= 0 -> context.getString(R.string.duration_under_minute)
    minutes < 60 -> context.getString(R.string.duration_minutes, minutes)
    else -> context.getString(R.string.duration_hours_minutes, minutes / 60, minutes % 60)
}

/** Clock time of [epochMs] in the phone's 12/24-hour format, with the day when it isn't today. */
fun formatClock(context: Context, epochMs: Long): String {
    val zone = ZoneId.systemDefault()
    val time = Instant.ofEpochMilli(epochMs).atZone(zone)
    val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
    val clock = time.format(DateTimeFormatter.ofPattern(pattern))
    val today = Instant.now().atZone(zone).truncatedTo(ChronoUnit.DAYS)
    val days = ChronoUnit.DAYS.between(today.toLocalDate(), time.toLocalDate())
    return when (days) {
        0L -> clock
        1L -> context.getString(R.string.tomorrow_at, clock)
        else -> context.getString(R.string.day_at, time.format(DateTimeFormatter.ofPattern("EEE d MMM")), clock)
    }
}

/**
 * [formatClock] with the words that go before a time in a sentence: "at 14:05", "tomorrow at 14:05",
 * "on Mon 3 Nov at 14:05" (each language has its own preposition and order). Use this inside sentences
 * like "Done %1$s" so the preposition always fits the day.
 */
fun formatAt(context: Context, epochMs: Long): String {
    val zone = ZoneId.systemDefault()
    val time = Instant.ofEpochMilli(epochMs).atZone(zone)
    val pattern = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm a"
    val clock = time.format(DateTimeFormatter.ofPattern(pattern))
    val today = Instant.now().atZone(zone).truncatedTo(ChronoUnit.DAYS)
    val days = ChronoUnit.DAYS.between(today.toLocalDate(), time.toLocalDate())
    return when (days) {
        0L -> context.getString(R.string.at_time, clock)
        1L -> context.getString(R.string.tomorrow_at_time, clock)
        else -> context.getString(R.string.day_at_time, time.format(DateTimeFormatter.ofPattern("EEE d MMM")), clock)
    }
}

/** An amount in [currency] (ISO code) the way the phone writes money: "€ 12,50", "$12.50". */
fun formatMoney(amount: Double, currency: String?): String = formatMoney(amount, currency, java.util.Locale.getDefault())

/**
 * [formatMoney] for [locale]. Money takes the decimal and grouping marks of the locale's plain numbers: Android's
 * English (Belgium) data, for one, formats money as "€1,649.80" while its numbers read "1.649,8".
 */
fun formatMoney(amount: Double, currency: String?, locale: java.util.Locale): String {
    val fmt = java.text.NumberFormat.getCurrencyInstance(locale)
    val plain = (java.text.NumberFormat.getNumberInstance(locale) as? java.text.DecimalFormat)?.decimalFormatSymbols
    if (fmt is java.text.DecimalFormat && plain != null) {
        fmt.decimalFormatSymbols = fmt.decimalFormatSymbols.apply {
            monetaryDecimalSeparator = plain.decimalSeparator
            decimalSeparator = plain.decimalSeparator
            groupingSeparator = plain.groupingSeparator
            monetaryGroupingSeparator = plain.groupingSeparator
        }
    }
    val cur = currency?.let { runCatching { java.util.Currency.getInstance(it.uppercase()) }.getOrNull() }
    if (cur == null) return "%.2f".format(amount)
    fmt.currency = cur
    val digits = cur.defaultFractionDigits.coerceAtLeast(0)
    fmt.maximumFractionDigits = digits
    fmt.minimumFractionDigits = digits
    return fmt.format(amount)
}

/**
 * An AMS unit's name the way Bambuddy writes it: "AMS-A", "AMS-B", "HT-A" for an AMS HT (ids from 128),
 * "AMS Lite" for the A2L's unit (id 6).
 */
fun amsUnitName(amsId: Int): String = when {
    amsId == 6 -> "AMS Lite"
    amsId >= 128 -> "HT-${'A' + (amsId - 128).coerceIn(0, 25)}"
    else -> "AMS-${'A' + amsId.coerceIn(0, 25)}"
}

/** A slot's name the way Bambuddy writes it: "A1" … "D4", or "HT-A" for an AMS HT's single slot. */
fun amsSlotName(amsId: Int, trayId: Int): String =
    if (amsId >= 128) "HT-${'A' + (amsId - 128).coerceIn(0, 25)}" else "${'A' + amsId.coerceIn(0, 25)}${trayId + 1}"

/** "214°" or "214° / 220°" with the target. */
fun formatTemp(current: Double?, target: Double? = null): String {
    if (current == null) return "–"
    val c = "${current.roundToInt()}°"
    return if (target != null && target > 0) "$c / ${target.roundToInt()}°" else c
}

/** Bambu and Spoolman colours: "RRGGBB" or "RRGGBBAA", with or without '#'. */
fun parseHexColor(hex: String?): Color? {
    val h = hex?.trim()?.removePrefix("#") ?: return null
    return runCatching {
        when (h.length) {
            6 -> Color(("FF$h").toLong(16))
            8 -> {
                val rgb = h.substring(0, 6)
                val alpha = h.substring(6, 8).toInt(16)
                // A fully transparent colour from the AMS means "unknown", not invisible.
                if (alpha == 0) null else Color(("FF$rgb").toLong(16))
            }
            else -> null
        }
    }.getOrNull()
}

/**
 * The 1 dp outline around a filament swatch. Light filament (white, natural, pastel) gets a darker edge
 * so it stays visible on white cards; everything else gets the normal control outline.
 */
@Composable
@ReadOnlyComposable
fun swatchOutline(fill: Color?): Color {
    val p = com.vknxworks.printctrl.ui.theme.LocalCtrlColors.current
    return if (fill != null && fill.luminance() > 0.6f) p.lightSwatchEdge else p.controlOutline
}

/** Text that stays readable on top of [background]. */
fun contentOn(background: Color): Color = if (background.luminance() > 0.5f) Color(0xFF08080A) else Color(0xFFF4F4F2)

fun phaseLabel(phase: PrintPhase): Int = when (phase) {
    PrintPhase.OFFLINE -> R.string.phase_offline
    PrintPhase.IDLE -> R.string.phase_idle
    PrintPhase.PREPARING -> R.string.phase_preparing
    PrintPhase.PRINTING -> R.string.phase_printing
    PrintPhase.PAUSED -> R.string.phase_paused
    PrintPhase.FINISHED -> R.string.phase_finished
    PrintPhase.FAILED -> R.string.phase_failed
    PrintPhase.UNKNOWN -> R.string.phase_unknown
}

@Composable
@ReadOnlyComposable
fun phaseColor(phase: PrintPhase): Color = when (phase) {
    PrintPhase.PRINTING, PrintPhase.PREPARING -> MaterialTheme.colorScheme.primary
    PrintPhase.PAUSED -> Warning
    PrintPhase.FINISHED -> MaterialTheme.colorScheme.onSurface
    PrintPhase.FAILED -> MaterialTheme.colorScheme.error
    PrintPhase.IDLE, PrintPhase.OFFLINE, PrintPhase.UNKNOWN -> com.vknxworks.printctrl.ui.theme.CtrlColors.Stopped
}

/** Amber for warnings, pauses and low stock, from the current palette (deeper on the light theme). */
val Warning: Color @Composable @ReadOnlyComposable get() = com.vknxworks.printctrl.ui.theme.LocalCtrlColors.current.warning

fun speedLabel(level: Int): Int = when (level) {
    1 -> R.string.speed_silent
    3 -> R.string.speed_sport
    4 -> R.string.speed_ludicrous
    else -> R.string.speed_standard
}
