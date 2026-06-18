package com.example.appbanco_s8.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val CajaColorScheme = lightColorScheme(
    primary = BrandNavy,
    onPrimary = PageBackground,
    secondary = BrandTeal,
    onSecondary = PageBackground,
    tertiary = BrandLime,
    background = PageBackground,
    onBackground = Ink,
    surface = PageBackground,
    onSurface = Ink,
    surfaceVariant = FieldBackground,
    onSurfaceVariant = SecondaryInk,
    outline = Divider,
    error = Error,
    onError = PageBackground
)

@Composable
fun Appbanco_s8Theme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BrandNavy.toArgb()
            window.navigationBarColor = PageBackground.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = false
                isAppearanceLightNavigationBars = true
            }
        }
    }

    MaterialTheme(
        colorScheme = CajaColorScheme,
        typography = Typography,
        content = content
    )
}
