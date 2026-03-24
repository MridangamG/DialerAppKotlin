package com.example.dialerapp.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// ── Color Palette ───────────────────────────────────────────────────
val DarkBackground   = Color(0xFF0D0D0D)
val DarkSurface      = Color(0xFF1A1A2E)
val DarkSurfaceVar   = Color(0xFF16213E)
val AccentGreen      = Color(0xFF00E676)
val AccentRed        = Color(0xFFFF1744)
val AccentBlue       = Color(0xFF448AFF)
val TextPrimary      = Color(0xFFE0E0E0)
val TextSecondary    = Color(0xFF9E9E9E)
val DialPadButton    = Color(0xFF2A2A3E)
val DialPadRipple    = Color(0xFF3D3D5C)

private val DarkColorScheme = darkColorScheme(
    primary            = AccentGreen,
    secondary          = AccentBlue,
    tertiary           = AccentRed,
    background         = DarkBackground,
    surface            = DarkSurface,
    surfaceVariant     = DarkSurfaceVar,
    onPrimary          = Color.Black,
    onSecondary        = Color.White,
    onTertiary         = Color.White,
    onBackground       = TextPrimary,
    onSurface          = TextPrimary,
    onSurfaceVariant   = TextSecondary,
    error              = AccentRed,
)

@Composable
fun DialerAppTheme(content: @Composable () -> Unit) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = DarkBackground.toArgb()
            window.navigationBarColor = DarkBackground.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
