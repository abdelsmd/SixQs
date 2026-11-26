package com.barakah354.sixqs.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

@Immutable
data class ThemeState(
    val isDark: Boolean,
    val toggle: () -> Unit = {}
)

val LocalThemeState = staticCompositionLocalOf {
    ThemeState(isDark = false)
}

val LocalQuestionCardPalette = staticCompositionLocalOf {
    LightQuestionCardPalette
}

@Composable
fun SixQsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    onToggleTheme: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val cardPalette = if (darkTheme) DarkQuestionCardPalette else LightQuestionCardPalette

    CompositionLocalProvider(
        LocalThemeState provides ThemeState(
            isDark = darkTheme,
            toggle = { onToggleTheme?.invoke() }
        ),
        LocalQuestionCardPalette provides cardPalette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SixQsTypography,
            content = content
        )
    }
}
