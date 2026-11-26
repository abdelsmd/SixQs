package com.barakah354.sixqs.utils.languages

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidedValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.LayoutDirection

enum class AppLanguage(
    val code: String,
    val flag: String,
    val label: String,
    val direction: LayoutDirection
) {
    ENGLISH("en", "\uD83C\uDDEC\uD83C\uDDE7", "English", LayoutDirection.Ltr),
    FRENCH("fr", "\uD83C\uDDEB\uD83C\uDDF7", "Français", LayoutDirection.Ltr),
    ARABIC("ar", "\uD83C\uDDE9\uD83C\uDDFF", "العربية", LayoutDirection.Rtl);

    companion object {
        fun fromCode(code: String): AppLanguage {
            return entries.find { it.code == code } ?: ENGLISH
        }
    }
}

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
expect object LanguageManager {
    val currentLanguage: AppLanguage @Composable get

    @Composable
    infix fun provides(value: AppLanguage): ProvidedValue<*>
}

data class AppLanguageState(
    val current: AppLanguage,
    val update: (AppLanguage) -> Unit
)


// Provider
val LocalAppLanguageState = staticCompositionLocalOf<AppLanguageState> {
    error("AppLanguageState not provided! Make sure CompositionLocalProvider is set up.")
}