package com.example.page2voice.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.unit.Density
import com.example.page2voice.repository.SettingsRepoImpl

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFF818CF8),
    onPrimary = Color(0xFF0F172A),
    secondary = Color(0xFF2DD4BF),
    onSecondary = Color(0xFF0F172A),
    background = Color(0xFF0F172A),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF1E293B),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF283558),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155),
    error = Color(0xFFF87171),
    onError = Color(0xFF0F172A)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    secondary = Color(0xFF14B8A6),
    onSecondary = Color.White,
    background = Color(0xFFF1F5F9),
    onBackground = Color(0xFF1E293B),
    surface = Color.White,
    onSurface = Color(0xFF1E293B),
    surfaceVariant = Color(0xFFEEF2FF),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF4F46E5),
    onPrimary = Color.White,
    secondary = Color(0xFF0D9488),
    onSecondary = Color.White,
    background = Color(0xFFF5EFE0),
    onBackground = Color(0xFF2C2217),
    surface = Color(0xFFFBF7EC),
    onSurface = Color(0xFF2C2217),
    surfaceVariant = Color(0xFFEBE1CC),
    onSurfaceVariant = Color(0xFF6B5B47),
    outline = Color(0xFFE0D3B8),
    error = Color(0xFFDC2626),
    onError = Color.White
)

@Composable
fun Page2VoiceTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val isPreview = LocalInspectionMode.current
    val context = LocalContext.current

    val resolvedTheme = if (isPreview) {
        if (darkTheme) AppReadingTheme.DARK else AppReadingTheme.LIGHT
    } else {
        SettingsRepoImpl.load(context)
        when (SettingsRepoImpl.state.readingTheme) {
            "Dark" -> AppReadingTheme.DARK
            "Sepia" -> AppReadingTheme.SEPIA
            "System" -> if (darkTheme) AppReadingTheme.DARK else AppReadingTheme.LIGHT
            else -> AppReadingTheme.LIGHT
        }
    }

    if (activeReadingTheme != resolvedTheme) {
        activeReadingTheme = resolvedTheme
    }

    val fontMultiplier = if (isPreview) {
        1.0f
    } else {
        when {
            SettingsRepoImpl.state.readingFontSize.contains("14") -> 0.90f
            SettingsRepoImpl.state.readingFontSize.contains("18") -> 1.12f
            SettingsRepoImpl.state.readingFontSize.contains("20") -> 1.24f
            else -> 1.0f
        }
    }

    val colorScheme = when (resolvedTheme) {
        AppReadingTheme.DARK -> DarkColorScheme
        AppReadingTheme.SEPIA -> SepiaColorScheme
        AppReadingTheme.LIGHT -> LightColorScheme
    }

    val currentDensity = LocalDensity.current
    val scaledDensity = Density(
        density = currentDensity.density,
        fontScale = currentDensity.fontScale * fontMultiplier
    )

    CompositionLocalProvider(LocalDensity provides scaledDensity) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
