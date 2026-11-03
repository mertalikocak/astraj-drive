package com.astraj.launcher.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val AstraJColorScheme = darkColorScheme(
    primary = OpelPrimaryRed,
    onPrimary = OpelPureBlack,
    primaryContainer = OpelSecondaryRed,
    onPrimaryContainer = OpelTextPrimary,
    secondary = OpelMetallicSilver,
    onSecondary = OpelPureBlack,
    secondaryContainer = OpelMetallicDark,
    onSecondaryContainer = OpelTextPrimary,
    background = OpelPureBlack,
    onBackground = OpelTextPrimary,
    surface = OpelCockpitSurface,
    onSurface = OpelTextPrimary,
    surfaceVariant = OpelCockpitCard,
    onSurfaceVariant = OpelTextSecondary,
    outline = OpelMetallicBorder,
    outlineVariant = OpelSeparator
)

@Composable
fun AstraJLauncherTheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            @Suppress("DEPRECATION")
            window.statusBarColor = OpelPureBlack.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = OpelPureBlack.toArgb()
            val windowInsetsController = WindowCompat.getInsetsController(window, view)
            windowInsetsController.isAppearanceLightStatusBars = false
            windowInsetsController.isAppearanceLightNavigationBars = false
        }
    }

    MaterialTheme(
        colorScheme = AstraJColorScheme,
        typography = AstraJTypography,
        content = content
    )
}
