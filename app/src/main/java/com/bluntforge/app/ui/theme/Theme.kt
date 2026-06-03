package com.bluntforge.app.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.bluntforge.app.manager.LocalizationManager

@Composable
fun BluntForgeTheme(
    content: @Composable () -> Unit
) {
    val lm = LocalizationManager
    val isDark = lm.isDarkTheme

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = lm.primaryColor,
            onPrimary = Color.White,
            secondary = lm.primaryColor,
            onSecondary = Color.White,
            background = lm.backgroundColor,
            onBackground = lm.textColor,
            surface = lm.cardBackgroundColor,
            onSurface = lm.textColor,
            surfaceVariant = lm.cardBackgroundColor,
            onSurfaceVariant = lm.secondaryTextColor,
            outline = lm.primaryColor.copy(alpha = 0.3f),
        )
    } else {
        lightColorScheme(
            primary = lm.primaryColor,
            onPrimary = Color.White,
            secondary = lm.primaryColor,
            onSecondary = Color.White,
            background = lm.backgroundColor,
            onBackground = lm.textColor,
            surface = lm.cardBackgroundColor,
            onSurface = lm.textColor,
            surfaceVariant = lm.cardBackgroundColor,
            onSurfaceVariant = lm.secondaryTextColor,
            outline = lm.primaryColor.copy(alpha = 0.3f),
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = lm.backgroundColor.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        content = content
    )
}
