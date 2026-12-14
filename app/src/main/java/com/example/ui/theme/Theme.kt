package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.model.TextScaleOption
import com.example.data.model.ThemeMode

@Immutable
data class NoirExtendedPalette(
    val isDark: Boolean,
    val deepBackdrop: Color,
    val glassSurface: Color,
    val cardElevated: Color,
    val hairlineBorder: Color,
    val mutedText: Color,
    val emeraldGlow: Color,
    val darkEmeraldAccent: Color,
    val warning: Color,
    val warningContainer: Color
)

val LocalNoirPalette = staticCompositionLocalOf {
    NoirExtendedPalette(
        isDark = true,
        deepBackdrop = DeepBlack,
        glassSurface = ObsidianGlass,
        cardElevated = ObsidianSurfaceElevated,
        hairlineBorder = ObsidianBorder,
        mutedText = MutedSilver,
        emeraldGlow = EmeraldGreen,
        darkEmeraldAccent = DarkEmerald,
        warning = StatusWarning,
        warningContainer = StatusWarningContainer
    )
}

private val NoirDarkColorScheme = darkColorScheme(
    primary = EmeraldGreen,
    onPrimary = DeepBlack,
    primaryContainer = DarkEmerald,
    onPrimaryContainer = SoftWhite,
    secondary = Silver,
    onSecondary = DeepBlack,
    secondaryContainer = Graphite,
    onSecondaryContainer = SoftWhite,
    tertiary = EmeraldGreen,
    onTertiary = DeepBlack,
    background = ObsidianBlack,
    onBackground = SoftWhite,
    surface = ObsidianSurface,
    onSurface = SoftWhite,
    surfaceVariant = Graphite,
    onSurfaceVariant = Silver,
    outline = ObsidianBorder,
    outlineVariant = Graphite,
    error = StatusError,
    onError = DeepBlack,
    errorContainer = StatusErrorContainer,
    onErrorContainer = SoftWhite
)

private val NoirLightColorScheme = lightColorScheme(
    primary = DarkEmerald,
    onPrimary = Color.White,
    primaryContainer = EmeraldGreen.copy(alpha = 0.16f),
    onPrimaryContainer = ObsidianBlack,
    secondary = Graphite,
    onSecondary = SoftWhite,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightOnBackground,
    tertiary = EmeraldGreen,
    onTertiary = DeepBlack,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnBackground,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceMuted,
    outline = LightBorder,
    outlineVariant = LightSurfaceVariant,
    error = Color(0xFFC62828),
    onError = Color.White,
    errorContainer = Color(0xFFFFEBEE),
    onErrorContainer = Color(0xFF410002)
)

val NoirShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoirAppStoreTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    textScale: TextScaleOption = TextScaleOption.STANDARD,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (useDark) NoirDarkColorScheme else NoirLightColorScheme
    val extendedPalette = if (useDark) {
        NoirExtendedPalette(
            isDark = true,
            deepBackdrop = DeepBlack,
            glassSurface = ObsidianGlass,
            cardElevated = ObsidianSurfaceElevated,
            hairlineBorder = ObsidianBorder,
            mutedText = MutedSilver,
            emeraldGlow = EmeraldGreen,
            darkEmeraldAccent = DarkEmerald,
            warning = StatusWarning,
            warningContainer = StatusWarningContainer
        )
    } else {
        NoirExtendedPalette(
            isDark = false,
            deepBackdrop = LightBackground,
            glassSurface = Color(0xEBFFFFFF),
            cardElevated = LightSurface,
            hairlineBorder = LightBorder,
            mutedText = LightOnSurfaceMuted,
            emeraldGlow = DarkEmerald,
            darkEmeraldAccent = EmeraldGreen,
            warning = Color(0xFFB26A00),
            warningContainer = Color(0xFFFFF3E0)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !useDark
                    isAppearanceLightNavigationBars = !useDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalNoirPalette provides extendedPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = noirTypography(textScale.multiplier),
            shapes = NoirShapes,
            content = content
        )
    }
}
