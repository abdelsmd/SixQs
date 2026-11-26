package com.barakah354.sixqs.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Brand Accent (Warm Amber / Gold from screenshots)
val AmberPrimary = Color(0xFFDF8B26)
val AmberGlowDark = Color(0x33DF8B26)
val AmberGlowLight = Color(0x22DF8B26)

val AmberContainerLight = Color(0xFFFDF0DF)
val AmberOnContainerLight = Color(0xFF7A4407)
val AmberContainerDark = Color(0xFF33220D)
val AmberOnContainerDark = Color(0xFFF5BA6E)

// Light Surfaces & Text (Warm Cream)
val LightBackground = Color(0xFFFAF7F2)
val LightSurface = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFF3EFE8)
val LightOnBackground = Color(0xFF1A1714)
val LightOnSurface = Color(0xFF1A1714)
val LightOnSurfaceVariant = Color(0xFF6E675F)
val LightOutline = Color(0xFFD9D1C7)
val LightOutlineVariant = Color(0xFFE8E2D9)

// Dark Surfaces & Text (Deep Warm Charcoal)
val DarkBackground = Color(0xFF110E0B)
val DarkSurface = Color(0xFF1A1612)
val DarkSurfaceVariant = Color(0xFF25201B)
val DarkOnBackground = Color(0xFFF5F2EE)
val DarkOnSurface = Color(0xFFF5F2EE)
val DarkOnSurfaceVariant = Color(0xFF9E968C)
val DarkOutline = Color(0xFF3A332C)
val DarkOutlineVariant = Color(0xFF2A241E)

val ErrorLight = Color(0xFFDC2626)
val ErrorContainerLight = Color(0xFFFEE2E2)
val OnErrorContainerLight = Color(0xFF7F1D1D)

val ErrorDark = Color(0xFFF87171)
val ErrorContainerDark = Color(0xFF7F1D1D)
val OnErrorContainerDark = Color(0xFFFEE2E2)

val LightColorScheme = lightColorScheme(
    primary = AmberPrimary,
    onPrimary = Color.White,
    primaryContainer = AmberContainerLight,
    onPrimaryContainer = AmberOnContainerLight,
    secondary = AmberPrimary,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightOnSurface,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFDFBF7),
    surfaceContainer = LightSurfaceVariant,
    surfaceContainerHigh = Color(0xFFEBE5DC),
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    error = ErrorLight,
    onError = Color.White,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight
)

val DarkColorScheme = darkColorScheme(
    primary = AmberPrimary,
    onPrimary = Color(0xFF14100B),
    primaryContainer = AmberContainerDark,
    onPrimaryContainer = AmberOnContainerDark,
    secondary = AmberPrimary,
    onSecondary = Color(0xFF14100B),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF0C0A08),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceVariant,
    surfaceContainerHigh = Color(0xFF302922),
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = ErrorDark,
    onError = Color(0xFF450A0A),
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark
)

@Immutable
data class QuestionCardPalette(
    val what: Color,
    val whatHeaderBg: Color,
    val who: Color,
    val whoHeaderBg: Color,
    val whenColor: Color,
    val whenHeaderBg: Color,
    val where: Color,
    val whereHeaderBg: Color,
    val why: Color,
    val whyHeaderBg: Color,
    val how: Color,
    val howHeaderBg: Color,
)

val LightQuestionCardPalette = QuestionCardPalette(
    what = Color(0xFF2563EB),
    whatHeaderBg = Color(0xFFCBD8F6),
    who = Color(0xFFBE2E76),
    whoHeaderBg = Color(0xFFF3D1E2),
    whenColor = Color(0xFF9A5B1A),
    whenHeaderBg = Color(0xFFEDE0D1),
    where = Color(0xFF158062),
    whereHeaderBg = Color(0xFFCDE9DF),
    why = Color(0xFF7C3AED),
    whyHeaderBg = Color(0xFFE5DAF9),
    how = Color(0xFF0E7490),
    howHeaderBg = Color(0xFFCDE5ED),
)

val DarkQuestionCardPalette = QuestionCardPalette(
    what = Color(0xFF6B9EFF),
    whatHeaderBg = Color(0xFF1D2940),
    who = Color(0xFFE066A2),
    whoHeaderBg = Color(0xFF361C29),
    whenColor = Color(0xFFE0974F),
    whenHeaderBg = Color(0xFF362514),
    where = Color(0xFF4AC29E),
    whereHeaderBg = Color(0xFF132D25),
    why = Color(0xFFA782F2),
    whyHeaderBg = Color(0xFF271D3B),
    how = Color(0xFF4BB8D9),
    howHeaderBg = Color(0xFF142A33),
)
