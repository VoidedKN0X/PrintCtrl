package com.vknxworks.printctrl.data.settings

import android.content.Context
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import com.vknxworks.printctrl.R
import com.vknxworks.printctrl.data.net.UserMessageException
import java.io.IOException

/** Changes what PrintCtrl has saved: all of [change] or nothing. Says so when the phone can't, usually because its storage is full. */
suspend fun Context.savePrefs(change: suspend (MutablePreferences) -> Unit) {
    try {
        appDataStore.edit { change(it) }
    } catch (e: UserMessageException) {
        throw e
    } catch (e: IOException) {
        throw UserMessageException(R.string.err_not_saved)
    }
}
