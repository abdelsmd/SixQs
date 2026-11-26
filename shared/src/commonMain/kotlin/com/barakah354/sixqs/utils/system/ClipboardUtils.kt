package com.barakah354.sixqs.utils.system

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.LocalClipboard
import kotlinx.coroutines.launch

/**
 * Converts a [String] into a [ClipEntry] for clipboard operations.
 */
expect fun String.toClipEntry(): ClipEntry

/**
 * Copies the given [text] to the system clipboard using [Clipboard].
 */
suspend fun Clipboard.copyText(text: String) {
    setClipEntry(text.toClipEntry())
}

/**
 * Returns a remembered helper function `(String) -> Unit` that copies text to the system clipboard.
 * Useful for event callbacks in Composable UI components.
 *
 * Example:
 * ```
 * val copyToClipboard = rememberCopyToClipboard()
 * AppButton(text = "Copy Link", onClick = { copyToClipboard(url) })
 * ```
 */
@Composable
fun rememberCopyToClipboard(): (String) -> Unit {
    val clipboardManager = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    return remember(clipboardManager, coroutineScope) {
        { text ->
            coroutineScope.launch {
                clipboardManager.copyText(text)
            }
        }
    }
}