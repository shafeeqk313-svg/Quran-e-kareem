package com.example.ui.theme

import androidx.compose.ui.graphics.Color

enum class AppColorTheme(val id: String) {
    EMERALD("emerald"),
    PARCHMENT("parchment"),
    NIGHT("night"),
    SAPPHIRE("sapphire");

    companion object {
        fun fromId(id: String?): AppColorTheme =
            entries.find { it.id == id } ?: SAPPHIRE
    }
}

data class QuranThemePalette(
    val theme: AppColorTheme,
    val isDark: Boolean,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val cardElevated: Color,
    val outline: Color,
    val pageBackground: Color,
    val pageBorderOuter: Color,
    val pageBorderInner: Color,
    val ayahMedalColor: Color,
    val bannerTintStart: Color,
    val bannerTintEnd: Color,
    val heroTextColor: Color,
    val heroAccentColor: Color,
)

val EmeraldPalette = QuranThemePalette(
    theme = AppColorTheme.EMERALD,
    isDark = false,
    primary = Color(0xFF0E5A47),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD5ECE5),
    onPrimaryContainer = Color(0xFF07362A),
    secondary = Color(0xFFC59B38),
    onSecondary = Color(0xFF1F1600),
    secondaryContainer = Color(0xFFF6EBD0),
    onSecondaryContainer = Color(0xFF4A3708),
    background = Color(0xFFF7F4EC),
    onBackground = Color(0xFF1B2420),
    surface = Color(0xFFFDFBF6),
    onSurface = Color(0xFF1B2420),
    surfaceVariant = Color(0xFFECE7DA),
    onSurfaceVariant = Color(0xFF4C5953),
    cardElevated = Color(0xFFFFFFFF),
    outline = Color(0xFFCBC4B2),
    pageBackground = Color(0xFFFFFCF3),
    pageBorderOuter = Color(0xFF0E5A47),
    pageBorderInner = Color(0xFFC59B38),
    ayahMedalColor = Color(0xFF0E5A47),
    bannerTintStart = Color(0xD90A3E31),
    bannerTintEnd = Color(0xF2062A21),
    heroTextColor = Color(0xFFFAF6EB),
    heroAccentColor = Color(0xFFE0BD62),
)

val ParchmentPalette = QuranThemePalette(
    theme = AppColorTheme.PARCHMENT,
    isDark = false,
    primary = Color(0xFF6B4423),
    onPrimary = Color(0xFFFFF8F0),
    primaryContainer = Color(0xFFEEDCC8),
    onPrimaryContainer = Color(0xFF3E240E),
    secondary = Color(0xFFB38333),
    onSecondary = Color(0xFF261800),
    secondaryContainer = Color(0xFFF3E4C6),
    onSecondaryContainer = Color(0xFF4C3309),
    background = Color(0xFFF3E8D2),
    onBackground = Color(0xFF2B1E12),
    surface = Color(0xFFF8EFE0),
    onSurface = Color(0xFF2B1E12),
    surfaceVariant = Color(0xFFE8DAC0),
    onSurfaceVariant = Color(0xFF5D4B38),
    cardElevated = Color(0xFFFBF5E8),
    outline = Color(0xFFC5B191),
    pageBackground = Color(0xFFF6EBD4),
    pageBorderOuter = Color(0xFF6B4423),
    pageBorderInner = Color(0xFFB38333),
    ayahMedalColor = Color(0xFF7B4F27),
    bannerTintStart = Color(0xDF4F3118),
    bannerTintEnd = Color(0xF2341F0E),
    heroTextColor = Color(0xFFFFF6E5),
    heroAccentColor = Color(0xFFE0BA6E),
)

val NightPalette = QuranThemePalette(
    theme = AppColorTheme.NIGHT,
    isDark = true,
    primary = Color(0xFFD4AF5A),
    onPrimary = Color(0xFF1A1405),
    primaryContainer = Color(0xFF263547),
    onPrimaryContainer = Color(0xFFF0D999),
    secondary = Color(0xFF5CC6B5),
    onSecondary = Color(0xFF042620),
    secondaryContainer = Color(0xFF1C353C),
    onSecondaryContainer = Color(0xFFA9EBE0),
    background = Color(0xFF0E1621),
    onBackground = Color(0xFFEDE6D6),
    surface = Color(0xFF152030),
    onSurface = Color(0xFFEDE6D6),
    surfaceVariant = Color(0xFF1F2D40),
    onSurfaceVariant = Color(0xFFAEBCCF),
    cardElevated = Color(0xFF192638),
    outline = Color(0xFF33465E),
    pageBackground = Color(0xFF111B28),
    pageBorderOuter = Color(0xFFD4AF5A),
    pageBorderInner = Color(0xFF47627D),
    ayahMedalColor = Color(0xFFD4AF5A),
    bannerTintStart = Color(0xE00A1320),
    bannerTintEnd = Color(0xF5070D17),
    heroTextColor = Color(0xFFF8F2E4),
    heroAccentColor = Color(0xFFE2BE6B),
)

val SapphirePalette = QuranThemePalette(
    theme = AppColorTheme.SAPPHIRE,
    isDark = false,
    primary = Color(0xFF0E2447),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD2E0F7),
    onPrimaryContainer = Color(0xFF081833),
    secondary = Color(0xFFC8A03F),
    onSecondary = Color(0xFF211800),
    secondaryContainer = Color(0xFFF5EBD0),
    onSecondaryContainer = Color(0xFF473306),
    background = Color(0xFFEEF2F8),
    onBackground = Color(0xFF0E1B33),
    surface = Color(0xFFF7F9FD),
    onSurface = Color(0xFF0E1B33),
    surfaceVariant = Color(0xFFDFE6F2),
    onSurfaceVariant = Color(0xFF3E4E6B),
    cardElevated = Color(0xFFFFFFFF),
    outline = Color(0xFFB3C0D6),
    pageBackground = Color(0xFFF8FAFE),
    pageBorderOuter = Color(0xFF0E2447),
    pageBorderInner = Color(0xFFC8A03F),
    ayahMedalColor = Color(0xFF0E2447),
    bannerTintStart = Color(0xFF0B1E3D),
    bannerTintEnd = Color(0xFF061329),
    heroTextColor = Color(0xFFF8FAFF),
    heroAccentColor = Color(0xFFE7C76F),
)

fun paletteFor(theme: AppColorTheme): QuranThemePalette = when (theme) {
    AppColorTheme.EMERALD -> EmeraldPalette
    AppColorTheme.PARCHMENT -> ParchmentPalette
    AppColorTheme.NIGHT -> NightPalette
    AppColorTheme.SAPPHIRE -> SapphirePalette
}
