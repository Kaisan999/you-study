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

val LightStudyColors = StudyColors(
    bg = Color(0xFFF8FAFC),
    card = Color(0xFFFFFFFF),
    elevated = Color(0xFFF1F5F9),
    border = Color(0xFFE2E8F0),
    subtleDivider = Color(0xFFE2E8F0),
    primary = Color(0xFF4F46E5),
    accent = Color(0xFF0EA5E9),
    success = Color(0xFF10B981),
    warning = Color(0xFFF59E0B),
    danger = Color(0xFFEF4444),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF64748B)
)

val DarkStudyColors = StudyColors(
    bg = Color(0xFF0B0F19),
    card = Color(0xFF131A2A),
    elevated = Color(0xFF1B2438),
    border = Color(0xFF25314B),
    subtleDivider = Color(0xFF25314B),
    primary = Color(0xFF818CF8),
    accent = Color(0xFF38BDF8),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFF94A3B8)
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
