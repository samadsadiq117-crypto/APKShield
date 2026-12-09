package com.example.apkshield.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Immutable
class ShieldSemanticColors(
    val criticalBg: Color,
    val criticalFg: Color,
    val highBg: Color,
    val highFg: Color,
    val moderateBg: Color,
    val moderateFg: Color,
    val safeBg: Color,
    val safeFg: Color,
    val warningBannerBg: Color,
    val scoreCircleBg: Color,
    val damageBoxBg: Color,
    val cardBorder: Color,
)

private val LightShieldSemanticColors = ShieldSemanticColors(
    criticalBg = Color(0xFFFFEBEE),
    criticalFg = Color(0xFFB71C1C),
    highBg = Color(0xFFFFF3E0),
    highFg = Color(0xFFD84315),
    moderateBg = Color(0xFFFFFDE7),
    moderateFg = Color(0xFFE65100),
    safeBg = Color(0xFFE8F5E9),
    safeFg = Color(0xFF1B5E20),
    warningBannerBg = Color(0xFFFFF1F2),
    scoreCircleBg = Color(0xFFFFFFFF),
    damageBoxBg = Color(0xFFFFF5F5),
    cardBorder = Color(0xFFE2E8F0),
)

private val DarkShieldSemanticColors = ShieldSemanticColors(
    criticalBg = Color(0xFF3B1219),
    criticalFg = Color(0xFFFF8A80),
    highBg = Color(0xFF3A220F),
    highFg = Color(0xFFFFB74D),
    moderateBg = Color(0xFF332B0E),
    moderateFg = Color(0xFFFFD54F),
    safeBg = Color(0xFF0F2E1A),
    safeFg = Color(0xFF81C784),
    warningBannerBg = Color(0xFF2B1218),
    scoreCircleBg = Color(0xFF0F172A),
    damageBoxBg = Color(0xFF291419),
    cardBorder = Color(0xFF2A364F),
)

val LocalShieldColors = staticCompositionLocalOf { LightShieldSemanticColors }

private val DarkColorScheme = darkColorScheme(
    primary = ShieldPrimaryDark,
    onPrimary = ShieldOnPrimaryDark,
    primaryContainer = ShieldPrimaryContainerDark,
    onPrimaryContainer = ShieldOnPrimaryContainerDark,
    background = ShieldBackgroundDark,
    onBackground = ShieldOnSurfaceDark,
    surface = ShieldSurfaceDark,
    onSurface = ShieldOnSurfaceDark,
    surfaceVariant = ShieldSurfaceVariantDark,
    onSurfaceVariant = ShieldOnSurfaceVariantDark,
    error = ShieldErrorDark,
    errorContainer = ShieldErrorContainerDark,
    onErrorContainer = ShieldOnErrorContainerDark,
)

private val LightColorScheme = lightColorScheme(
    primary = ShieldPrimaryLight,
    onPrimary = ShieldOnPrimaryLight,
    primaryContainer = ShieldPrimaryContainerLight,
    onPrimaryContainer = ShieldOnPrimaryContainerLight,
    background = ShieldBackgroundLight,
    onBackground = ShieldOnSurfaceLight,
    surface = ShieldSurfaceLight,
    onSurface = ShieldOnSurfaceLight,
    surfaceVariant = ShieldSurfaceVariantLight,
    onSurfaceVariant = ShieldOnSurfaceVariantLight,
    error = ShieldErrorLight,
    errorContainer = ShieldErrorContainerLight,
    onErrorContainer = ShieldOnErrorContainerLight,
)

@Composable
fun APKShieldTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkShieldSemanticColors else LightShieldSemanticColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            (view.context as? Activity)?.window?.let { window ->
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalShieldColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content,
        )
    }
}
