package com.barakah354.sixqs.utils.languages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import org.jetbrains.compose.resources.StringResource

expect suspend fun getLocalizedString(
    languageCode: String,
    resource: StringResource,
    args: List<Any> = emptyList()
): String

@Composable
fun rememberLocalizedString(
    languageCode: String,
    resource: StringResource,
    vararg args: Any
): String {
    val argsList = args.toList()
    var result by remember(languageCode, resource, argsList) { mutableStateOf("") }
    LaunchedEffect(languageCode, resource, argsList) {
        result = getLocalizedString(languageCode, resource, argsList)
    }
    return result
}

fun Map<String, String?>?.getLocalizedValue(lang: String = "en", default: String? = null): String {
    if (this == null) return ""
    return get(lang) ?: get("en") ?: get("fr") ?: get("ar") ?: values.firstOrNull { !it.isNullOrBlank() } ?: default ?: ""
}