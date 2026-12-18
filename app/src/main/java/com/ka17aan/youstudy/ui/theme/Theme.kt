package com.ka17aan.youstudy.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

data class StudyColors(
    val bg: Color,
    val card: Color,
    val elevated: Color,
    val border: Color,
    val subtleDivider: Color,
    val primary: Color,
    val accent: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

// Clean Paper Light Palette
val LightStudyColors = StudyColors(
    bg = Color(0xFFF6F6F7),
    card = Color(0xFFFFFFFF),
    elevated = Color(0xFFEEEEF0),
    border = Color(0xFFE0E0E4),
    subtleDivider = Color(0xFFE6E6EA),
    primary = Color(0xFF2B2D42),
    accent = Color(0xFF4F6272),
    success = Color(0xFF3E7B5A),
    warning = Color(0xFFC27A2E),
    danger = Color(0xFFBA4B46),
    textPrimary = Color(0xFF141416),
    textSecondary = Color(0xFF636369)
)

// Matte Obsidian Dark Palette (minimal, calm, Regain-inspired, zero neon)
val DarkStudyColors = StudyColors(
    bg = Color(0xFF0B0B0C),
    card = Color(0xFF141416),
    elevated = Color(0xFF1D1D20),
    border = Color(0xFF2B2B30),
    subtleDivider = Color(0xFF242428),
    primary = Color(0xFFE07A2F),
    accent = Color(0xFF8E9AAF),
    success = Color(0xFF5E9E5E),
    warning = Color(0xFFD69A3F),
    danger = Color(0xFFC85B55),
    textPrimary = Color(0xFFF5F5F7),
    textSecondary = Color(0xFF8A8A92)
)

val LocalStudyColors = staticCompositionLocalOf { LightStudyColors }

@Suppress("DEPRECATION")
@Composable
fun YouStudyTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkStudyColors else LightStudyColors
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colors.bg.toArgb()
            window.navigationBarColor = colors.card.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            secondary = colors.accent,
            tertiary = colors.success,
            background = colors.bg,
            surface = colors.card,
            surfaceVariant = colors.elevated,
            onPrimary = Color.White,
            onBackground = colors.textPrimary,
            onSurface = colors.textPrimary,
            error = colors.danger
        )
    } else {
        lightColorScheme(
            primary = colors.primary,
            secondary = colors.accent,
            tertiary = colors.success,
            background = colors.bg,
            surface = colors.card,
            surfaceVariant = colors.elevated,
            onPrimary = Color.White,
            onBackground = colors.textPrimary,
            onSurface = colors.textPrimary,
            error = colors.danger
        )
    }

    CompositionLocalProvider(LocalStudyColors provides colors) {
        MaterialTheme(
            colorScheme = m3Scheme,
            content = content
        )
    }
}
