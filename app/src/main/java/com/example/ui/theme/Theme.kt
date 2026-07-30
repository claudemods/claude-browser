package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

enum class AppThemeMode(val displayName: String) {
    SLATE_DARK("Slate Dark"),
    MIDNIGHT_OLED("Midnight OLED"),
    CYBER_PURPLE("Cyber Purple"),
    DAYLIGHT("Daylight")
}

private val SlateDarkColorScheme = darkColorScheme(
    primary = SkyAccent,
    onPrimary = NavyDarkBg,
    primaryContainer = NavyPrimary,
    onPrimaryContainer = TextPrimaryDark,
    secondary = SkyAccentVariant,
    onSecondary = NavyDarkBg,
    secondaryContainer = SlateCard,
    onSecondaryContainer = TextPrimaryDark,
    background = NavyDarkBg,
    onBackground = TextPrimaryDark,
    surface = SlateSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = SlateCard,
    onSurfaceVariant = TextSecondaryDark,
    outline = SlateBorder
)

private val MidnightOledColorScheme = darkColorScheme(
    primary = Color(0xFF00E5FF),
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF004D40),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFF1DE9B6),
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF121212),
    onSecondaryContainer = Color.White,
    background = Color(0xFF000000),
    onBackground = Color.White,
    surface = Color(0xFF121212),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1E1E1E),
    onSurfaceVariant = Color(0xFFB0BEC5),
    outline = Color(0xFF424242)
)

private val CyberPurpleColorScheme = darkColorScheme(
    primary = Color(0xFFC084FC),
    onPrimary = Color(0xFF1A102F),
    primaryContainer = Color(0xFF581C87),
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF1A102F),
    secondaryContainer = Color(0xFF291B47),
    onSecondaryContainer = Color.White,
    background = Color(0xFF0F0A1C),
    onBackground = Color.White,
    surface = Color(0xFF1A102F),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF291B47),
    onSurfaceVariant = Color(0xFFC084FC),
    outline = Color(0xFF6B21A8)
)

private val DaylightColorScheme = lightColorScheme(
    primary = Color(0xFF0284C7),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = Color(0xFF0369A1),
    secondary = Color(0xFF475569),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF1F5F9),
    onSecondaryContainer = Color(0xFF0F172A),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFFCBD5E1)
)

@Composable
fun ClaudeBrowserTheme(
    themeMode: AppThemeMode = AppThemeMode.SLATE_DARK,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        AppThemeMode.SLATE_DARK -> SlateDarkColorScheme
        AppThemeMode.MIDNIGHT_OLED -> MidnightOledColorScheme
        AppThemeMode.CYBER_PURPLE -> CyberPurpleColorScheme
        AppThemeMode.DAYLIGHT -> DaylightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}


