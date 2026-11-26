package com.barakah354.sixqs.utils.languages

import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.getSystemResourceEnvironment
import java.util.Locale

actual suspend fun getLocalizedString(
    languageCode: String,
    resource: StringResource,
    args: List<Any>
): String {
    val previous = Locale.getDefault()
    Locale.setDefault(Locale.forLanguageTag(languageCode))
    val env = getSystemResourceEnvironment()
    Locale.setDefault(previous)

    val resolvedArgs = args.map { arg ->
        if (arg is StringResource) {
            getLocalizedString(languageCode, arg)
        } else {
            arg
        }
    }

    return if (resolvedArgs.isEmpty()) {
        getString(env, resource)
    } else {
        getString(env, resource, *resolvedArgs.toTypedArray())
    }
}