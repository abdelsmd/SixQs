package com.barakah354.sixqs.utils.system

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Holds a URL shared into the app (e.g. via Android's ACTION_SEND share sheet)
 * until [HomeScreen] consumes and places it in the URL input field.
 */
class SharedUrlHolder {

    private val _pendingUrl = MutableStateFlow<String?>(null)
    val pendingUrl: StateFlow<String?> = _pendingUrl.asStateFlow()

    fun setSharedText(rawText: String?) {
        val extracted = extractUrl(rawText) ?: return
        _pendingUrl.value = extracted
    }

    fun consume() {
        _pendingUrl.value = null
    }

    private fun extractUrl(rawText: String?): String? {
        val text = rawText?.trim().orEmpty()
        if (text.isEmpty()) return null
        val match = URL_REGEX.find(text)?.value
        return (match ?: text).trimEnd('.', ',', ')', ']', '"', '\'')
    }

    private companion object {
        val URL_REGEX = Regex("https?://\\S+", RegexOption.IGNORE_CASE)
    }
}
