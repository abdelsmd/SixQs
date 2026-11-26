package com.barakah354.sixqs.utils.languages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import platform.Foundation.NSLocale
import platform.Foundation.NSUserDefaults
import platform.Foundation.preferredLanguages

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual object LanguageManager {
    private const val LANG_KEY = "AppleLanguages"
    private val default = NSLocale.preferredLanguages.first() as String
    private val LocalAppLocale = staticCompositionLocalOf { AppLanguage.fromCode(default) }

    actual val currentLanguage: AppLanguage
        @Composable get() = AppLanguage.fromCode(LocalAppLocale.current.code)

    @Composable
    actual infix fun provides(value: AppLanguage): ProvidedValue<*> {
        val languages = arrayListOf(value.code)
        NSUserDefaults.standardUserDefaults.setObject(languages, LANG_KEY)
        NSUserDefaults.standardUserDefaults.synchronize()

        return LocalAppLocale.provides(value)
    }
}