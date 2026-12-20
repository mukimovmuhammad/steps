package com.steps.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

enum class ThemeMode { SYSTEM, LIGHT, DARK }

private val LightColors = lightColorScheme(
    primary = LimeDark,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    primaryContainer = LimeContainer,
    onPrimaryContainer = LimeOnContainerDark,
    secondary = Color(0xFF5A6148),
    onSecondary = androidx.compose.ui.graphics.Color.White,
    secondaryContainer = Color(0xFFDFE6C7),
    onSecondaryContainer = Color(0xFF171E0B),
    tertiary = Color(0xFF386666),
    onTertiary = androidx.compose.ui.graphics.Color.White,
    background = BackgroundLight,
    surface = SurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,
    outline = Color(0xFF78796A)
)

private val DarkColors = darkColorScheme(
    primary = LimePrimary,
    onPrimary = Color(0xFF253900),
    primaryContainer = Color(0xFF385400),
    onPrimaryContainer = LimeContainer,
    secondary = Color(0xFFC3C9AB),
    onSecondary = Color(0xFF2C331B),
    secondaryContainer = Color(0xFF424A31),
    onSecondaryContainer = Color(0xFFDFE6C7),
    tertiary = Color(0xFF8FCCCC),
    onTertiary = Color(0xFF003737),
    background = BackgroundDark,
    surface = BackgroundDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,
    outline = Color(0xFF939387)
)

@Composable
fun StepsTheme(
    mode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val dark = when (mode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (dark) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}
