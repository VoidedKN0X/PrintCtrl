package com.vknxworks.printctrl.data.bambuddy

import android.content.Context
import java.io.File

/**
 * Photos of a result, taken in PrintCtrl, that Bambuddy hasn't confirmed yet. They are in no gallery, so this is the only
 * copy: it goes when Bambuddy has the photo or you delete it, and with the server or "Forgot PIN?".
 */
object UnsentPhotos {
    private fun dir(context: Context) = File(context.filesDir, "unsent-photos")

    /** Those of print [archiveId], oldest first. */
    fun of(context: Context, archiveId: Int): List<File> =
        dir(context).listFiles()?.filter { it.name.startsWith("$archiveId-") }?.sortedBy { it.name }.orEmpty()

    /** Takes [file] over for print [archiveId]. */
    fun keep(context: Context, archiveId: Int, file: File): File {
        val kept = File(dir(context).also { it.mkdirs() }, "$archiveId-${System.currentTimeMillis()}.jpg")
        if (!file.renameTo(kept)) {
            file.copyTo(kept, overwrite = true)
            file.delete()
        }
        return kept
    }

    fun clear(context: Context) {
        dir(context).deleteRecursively()
    }
}
