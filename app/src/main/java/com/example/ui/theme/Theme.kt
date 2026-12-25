package com.example.ui.theme

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

val LocalQuranPalette = staticCompositionLocalOf { SapphirePalette }

val QuranShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

private fun QuranThemePalette.toColorScheme(): ColorScheme {
    return if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            surfaceContainerLowest = background,
            surfaceContainerLow = surface,
            surfaceContainer = cardElevated,
            surfaceContainerHigh = surfaceVariant,
            surfaceContainerHighest = surfaceVariant,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            background = background,
            onBackground = onBackground,
            surface = surface,
            onSurface = onSurface,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = onSurfaceVariant,
            outline = outline,
            surfaceContainerLowest = cardElevated,
            surfaceContainerLow = surface,
            surfaceContainer = cardElevated,
            surfaceContainerHigh = surfaceVariant,
            surfaceContainerHighest = surfaceVariant,
        )
    }
}

@Composable
private fun animatedPalette(target: QuranThemePalette): QuranThemePalette {
    val animSpec = tween<Color>(durationMillis = 300)
    return QuranThemePalette(
        theme = target.theme,
        isDark = target.isDark,
        primary = animateColorAsState(target.primary, animSpec, label = "primary").value,
        onPrimary = animateColorAsState(target.onPrimary, animSpec, label = "onPrimary").value,
        primaryContainer = animateColorAsState(target.primaryContainer, animSpec, label = "primaryContainer").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, animSpec, label = "onPrimaryContainer").value,
        secondary = animateColorAsState(target.secondary, animSpec, label = "secondary").value,
        onSecondary = animateColorAsState(target.onSecondary, animSpec, label = "onSecondary").value,
        secondaryContainer = animateColorAsState(target.secondaryContainer, animSpec, label = "secondaryContainer").value,
        onSecondaryContainer = animateColorAsState(target.onSecondaryContainer, animSpec, label = "onSecondaryContainer").value,
        background = animateColorAsState(target.background, animSpec, label = "background").value,
        onBackground = animateColorAsState(target.onBackground, animSpec, label = "onBackground").value,
        surface = animateColorAsState(target.surface, animSpec, label = "surface").value,
        onSurface = animateColorAsState(target.onSurface, animSpec, label = "onSurface").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, animSpec, label = "surfaceVariant").value,
        onSurfaceVariant = animateColorAsState(target.onSurfaceVariant, animSpec, label = "onSurfaceVariant").value,
        cardElevated = animateColorAsState(target.cardElevated, animSpec, label = "cardElevated").value,
        outline = animateColorAsState(target.outline, animSpec, label = "outline").value,
        pageBackground = animateColorAsState(target.pageBackground, animSpec, label = "pageBackground").value,
        pageBorderOuter = animateColorAsState(target.pageBorderOuter, animSpec, label = "pageBorderOuter").value,
        pageBorderInner = animateColorAsState(target.pageBorderInner, animSpec, label = "pageBorderInner").value,
        ayahMedalColor = animateColorAsState(target.ayahMedalColor, animSpec, label = "ayahMedalColor").value,
        bannerTintStart = animateColorAsState(target.bannerTintStart, animSpec, label = "bannerTintStart").value,
        bannerTintEnd = animateColorAsState(target.bannerTintEnd, animSpec, label = "bannerTintEnd").value,
        heroTextColor = animateColorAsState(target.heroTextColor, animSpec, label = "heroTextColor").value,
        heroAccentColor = animateColorAsState(target.heroAccentColor, animSpec, label = "heroAccentColor").value,
    )
}

@Composable
fun QuranKareemTheme(
    colorTheme: AppColorTheme = AppColorTheme.SAPPHIRE,
    content: @Composable () -> Unit,
) {
    val targetPalette = paletteFor(colorTheme)
    val palette = animatedPalette(targetPalette)
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightNavigationBars = !targetPalette.isDark
            insetsController.isAppearanceLightStatusBars = false
        }
    }

    CompositionLocalProvider(
        LocalQuranPalette provides palette,
        LocalLayoutDirection provides LayoutDirection.Rtl,
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            typography = QuranTypography,
            shapes = QuranShapes,
            content = content,
        )
    }
}

object QuranTheme {
    val palette: QuranThemePalette
        @Composable
        @ReadOnlyComposable
        get() = LocalQuranPalette.current
}
