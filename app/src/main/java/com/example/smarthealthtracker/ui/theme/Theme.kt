package com.example.smarthealthtracker.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Colors ──────────────────────────────────────────────────────────────────
val Blue80       = Color(0xFF9ECAFF)
val BlueDark     = Color(0xFF0D47A1)
val BlueMain     = Color(0xFF1565C0)
val BlueLight    = Color(0xFF42A5F5)
val GreenMain    = Color(0xFF2E7D32)
val GreenLight   = Color(0xFFA5D6A7)
val RedAlert     = Color(0xFFD32F2F)
val OrangeWarn   = Color(0xFFF57C00)
val SurfaceLight = Color(0xFFF4F8FF)
val CardLight    = Color(0xFFFFFFFF)
val CardDark     = Color(0xFF1E2A3A)
val BackgroundDark = Color(0xFF0F1923)

private val DarkColorScheme = darkColorScheme(
    primary          = BlueLight,
    onPrimary        = Color.Black,
    primaryContainer = Color(0xFF003272),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary        = GreenLight,
    onSecondary      = Color.Black,
    background       = BackgroundDark,
    surface          = Color(0xFF151F2E),
    onBackground     = Color.White,
    onSurface        = Color(0xFFE2E8F0),
    error            = Color(0xFFFF6B6B),
    surfaceVariant   = Color(0xFF1A2740),
    outline          = Color(0xFF3A4D66)
)

private val LightColorScheme = lightColorScheme(
    primary          = BlueMain,
    onPrimary        = Color.White,
    primaryContainer = Color(0xFFD6E3FF),
    onPrimaryContainer = BlueDark,
    secondary        = GreenMain,
    onSecondary      = Color.White,
    background       = SurfaceLight,
    surface          = CardLight,
    onBackground     = Color(0xFF1A1C1E),
    onSurface        = Color(0xFF1A1C1E),
    error            = RedAlert,
    surfaceVariant   = Color(0xFFE8F0FE),
    outline          = Color(0xFFBBCCDD)
)

@Composable
fun SmartHealthTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}