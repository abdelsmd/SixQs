package com.barakah354.sixqs.utils.system

import android.content.ClipData
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.toClipEntry

actual fun String.toClipEntry(): ClipEntry {
    return ClipData.newPlainText("text", this).toClipEntry()
}

actual suspend fun ClipEntry.readPlainText(): String? {
    if (clipData.itemCount <= 0) return null
    return clipData.getItemAt(0)?.text?.toString()
}
