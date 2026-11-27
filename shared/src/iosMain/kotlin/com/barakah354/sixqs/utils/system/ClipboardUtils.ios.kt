package com.barakah354.sixqs.utils.system

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import platform.UIKit.UIPasteboard

@OptIn(ExperimentalComposeUiApi::class)
actual fun String.toClipEntry(): ClipEntry {
    return ClipEntry.withPlainText(this)
}

@OptIn(ExperimentalComposeUiApi::class)
actual suspend fun ClipEntry.readPlainText(): String? {
    return getPlainText() ?: UIPasteboard.generalPasteboard.string
}
