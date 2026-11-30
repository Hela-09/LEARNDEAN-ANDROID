package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode(val label: String) {
    SYSTEM("System Default"),
    LIGHT("Light Mode"),
    DARK("Dark Mode");

    companion object {
        fun fromRaw(raw: String?): AppThemeMode =
            entries.firstOrNull { it.name == raw } ?: SYSTEM
    }
}

private val LearnDeanLightColorScheme = lightColorScheme(
    primary = LearnDeanEmerald,
    onPrimary = Color.White,
    primaryContainer = LearnDeanEmeraldContainer,
    onPrimaryContainer = LearnDeanOnEmeraldContainer,
    secondary = LearnDeanGold,
    onSecondary = Color(0xFF1F1600),
    secondaryContainer = LearnDeanGoldContainer,
    onSecondaryContainer = LearnDeanOnGoldContainer,
    tertiary = LearnDeanTeal,
    onTertiary = Color.White,
    tertiaryContainer = LearnDeanTealContainer,
    onTertiaryContainer = LearnDeanOnTealContainer,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedContainer
)

private val LearnDeanDarkColorScheme = darkColorScheme(
    primary = Color(0xFF6DD5A5),
    onPrimary = Color(0xFF003826),
    primaryContainer = Color(0xFF0A4D38),
    onPrimaryContainer = Color(0xFFCFF2E3),
    secondary = LearnDeanGoldLight,
    onSecondary = Color(0xFF3E2900),
    secondaryContainer = Color(0xFF5B3F00),
    onSecondaryContainer = Color(0xFFFFE096),
    tertiary = Color(0xFF7AD7D0),
    onTertiary = Color(0xFF003734),
    tertiaryContainer = Color(0xFF0E4F4B),
    onTertiaryContainer = Color(0xFFCBECE9),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A)
)

private val LearnDeanShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LearnDeanTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    fontChoice: AppFontChoice = AppFontChoice.ROBOTO,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) LearnDeanDarkColorScheme else LearnDeanLightColorScheme
    val typography = buildLearnDeanTypography(fontChoice)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = LearnDeanShapes,
        content = content
    )
}
