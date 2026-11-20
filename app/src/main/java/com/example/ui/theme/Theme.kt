package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.model.ThemeMode

@Immutable
data class SmartLifeSemanticColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val highlightAccent: Color,
    val highlightContainer: Color,
    val onHighlightContainer: Color
)

val LocalSmartLifeColors = staticCompositionLocalOf {
    SmartLifeSemanticColors(
        success = LightSuccess,
        successContainer = LightSuccessContainer,
        onSuccessContainer = LightOnSuccessContainer,
        highlightAccent = SaffronSecondary,
        highlightContainer = SaffronContainer,
        onHighlightContainer = SaffronOnContainer
    )
}

private val LightColorScheme = lightColorScheme(
    primary = JadeTealPrimary,
    onPrimary = JadeTealOnPrimary,
    primaryContainer = JadeTealContainer,
    onPrimaryContainer = JadeTealOnContainer,
    secondary = SaffronSecondary,
    onSecondary = SaffronOnSecondary,
    secondaryContainer = SaffronContainer,
    onSecondaryContainer = SaffronOnContainer,
    tertiary = IndigoTertiary,
    onTertiary = IndigoOnTertiary,
    tertiaryContainer = IndigoContainer,
    onTertiaryContainer = IndigoOnContainer,
    background = WarmIvoryBackground,
    onBackground = WarmIvoryOnBackground,
    surface = WarmSurface,
    onSurface = WarmIvoryOnBackground,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = WarmOnSurfaceVariant,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = LightError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkTealPrimary,
    onPrimary = DarkTealOnPrimary,
    primaryContainer = DarkTealContainer,
    onPrimaryContainer = DarkTealOnContainer,
    secondary = DarkAmberSecondary,
    onSecondary = DarkAmberOnSecondary,
    secondaryContainer = DarkAmberContainer,
    onSecondaryContainer = DarkAmberOnContainer,
    tertiary = DarkIndigoTertiary,
    onTertiary = DarkIndigoOnTertiary,
    tertiaryContainer = DarkIndigoContainer,
    onTertiaryContainer = DarkIndigoOnContainer,
    background = DeepSlateBackground,
    onBackground = DeepSlateOnBackground,
    surface = DeepSlateSurface,
    onSurface = DeepSlateOnBackground,
    surfaceVariant = DeepSlateSurfaceVariant,
    onSurfaceVariant = DeepSlateOnSurfaceVariant,
    outline = DeepSlateOutline,
    outlineVariant = DeepSlateOutlineVariant,
    error = DarkError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer
)

private val SmartLifeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SmartLifeTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    largeTextEnabled: Boolean = false,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val semanticColors = remember(isDark) {
        if (isDark) {
            SmartLifeSemanticColors(
                success = DarkSuccess,
                successContainer = DarkSuccessContainer,
                onSuccessContainer = DarkOnSuccessContainer,
                highlightAccent = DarkAmberSecondary,
                highlightContainer = DarkAmberContainer,
                onHighlightContainer = DarkAmberOnContainer
            )
        } else {
            SmartLifeSemanticColors(
                success = LightSuccess,
                successContainer = LightSuccessContainer,
                onSuccessContainer = LightOnSuccessContainer,
                highlightAccent = SaffronSecondary,
                highlightContainer = SaffronContainer,
                onHighlightContainer = SaffronOnContainer
            )
        }
    }

    val scaleMultiplier = if (largeTextEnabled) 1.15f else 1.0f
    val typography = remember(scaleMultiplier) {
        createSmartLifeTypography(scaleMultiplier)
    }

    CompositionLocalProvider(LocalSmartLifeColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = SmartLifeShapes,
            content = content
        )
    }
}
