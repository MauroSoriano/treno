package com.treno.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val TrenoColorScheme = darkColorScheme(
    primary = BrandGreen,
    onPrimary = Color(0xFF182108),
    primaryContainer = Color(0xFF2C3A18),
    onPrimaryContainer = BrandGreenSoft,
    secondary = CardioEnd,
    onSecondary = Color(0xFF00201A),
    secondaryContainer = Color(0xFF0D3A32),
    onSecondaryContainer = CardioStart,
    tertiary = FocusEnd,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF2E2352),
    onTertiaryContainer = FocusStart,
    background = TrenoBg,
    onBackground = TrenoText,
    surface = TrenoSurface,
    onSurface = TrenoText,
    surfaceVariant = TrenoSurface2,
    onSurfaceVariant = TrenoMuted,
    outline = TrenoBorderStrong,
    outlineVariant = TrenoBorder,
    error = Danger,
    onError = Color.White,
)

@Composable
fun TrenoTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = TrenoColorScheme,
        typography = TrenoTypography,
        content = content
    )
}
