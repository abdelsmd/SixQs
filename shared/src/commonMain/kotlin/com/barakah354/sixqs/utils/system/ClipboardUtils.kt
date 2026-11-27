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
 * Extracts plain text from a [ClipEntry], or returns null if unavailable.
 */
expect suspend fun ClipEntry.readPlainText(): String?

/**
 * Copies the given [text] to the system clipboard using [Clipboard].
 */
suspend fun Clipboard.copyText(text: String) {
    setClipEntry(text.toClipEntry())
}

/**
 * Reads plain text from the system clipboard using [Clipboard], or returns null if empty.
 */
suspend fun Clipboard.pasteText(): String? {
    return getClipEntry()?.readPlainText()
}

/**
 * Returns a remembered helper function `(String) -> Unit` that copies text to the system clipboard.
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

/**
 * Returns a remembered helper function `() -> Unit` that reads plain text from the system clipboard
 * and invokes [onPaste] when non-empty text is found.
 */
@Composable
fun rememberPasteFromClipboard(onPaste: (String) -> Unit): () -> Unit {
    val clipboardManager = LocalClipboard.current
    val coroutineScope = rememberCoroutineScope()
    return remember(clipboardManager, coroutineScope, onPaste) {
        {
            coroutineScope.launch {
                clipboardManager.pasteText()?.takeIf { it.isNotBlank() }?.let(onPaste)
            }
        }
    }
}
