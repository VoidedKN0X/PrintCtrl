package com.vknxworks.printctrl.data.settings

import androidx.datastore.preferences.core.mutablePreferencesOf
import com.vknxworks.printctrl.data.settings.SettingsRepository.Companion.toSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

/** A setting that is shown but never saved goes unnoticed until it matters ("Hide in widgets" nearly did). */
class SettingsRoundTripTest {
    private val changed = AppSettings(
        theme = ThemeChoice.entries.last(), dynamicColor = true, cameraFps = 9, keepScreenOnCamera = false,
        notifyMode = NotifyMode.PUSH, progressNotification = false, events = setOf(PrintEvent.entries.first()),
        lowStockGrams = 77, lowStockAlerts = false, firstLayerCheck = false, dryingDone = false, currency = "CHF",
        lockTimeout = LockTimeout.entries.last(), hideScreenshots = true, hideRecents = true, hideInWidgets = true,
    )

    @Test fun everySettingIsKept() {
        val p = mutablePreferencesOf()
        SettingsRepository.write(p, changed)
        assertEquals(changed, p.toSettings())
    }

    @Test fun nothingSavedMeansTheDefaults() = assertEquals(AppSettings(), mutablePreferencesOf().toSettings())

    /** Every field above differs from its default, so a forgotten one can't pass; a new field must be added there. */
    @Test fun theTestCoversEveryField() {
        val fields = AppSettings::class.java.declaredFields.filter { !it.isSynthetic && !java.lang.reflect.Modifier.isStatic(it.modifiers) }
        for (f in fields) {
            f.isAccessible = true
            assertNotEquals(f.name, f.get(AppSettings()), f.get(changed))
        }
    }
}
