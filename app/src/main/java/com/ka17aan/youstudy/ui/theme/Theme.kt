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

// Executive SaaS Light Palette (calm, zero neon)
val LightStudyColors = StudyColors(
    bg = Color(0xFFF6F7F9),
    card = Color(0xFFFFFFFF),
    elevated = Color(0xFFEDEFF3),
    border = Color(0xFFDCDFE5),
    subtleDivider = Color(0xFFE3E6EC),
    primary = Color(0xFF3F51B5),
    accent = Color(0xFF3B6E8C),
    success = Color(0xFF2E7D65),
    warning = Color(0xFFB37D2E),
    danger = Color(0xFFB44C47),
    textPrimary = Color(0xFF14181F),
    textSecondary = Color(0xFF5C6573)
)

// Executive SaaS Dark Palette (muted charcoal & slate, zero neon)
val DarkStudyColors = StudyColors(
    bg = Color(0xFF0D1117),
    card = Color(0xFF161B22),
    elevated = Color(0xFF21262D),
    border = Color(0xFF30363D),
    subtleDivider = Color(0xFF2A3038),
    primary = Color(0xFF5B6CC9),
    accent = Color(0xFF6B9BB8),
    success = Color(0xFF4A9E7E),
    warning = Color(0xFFC4944A),
    danger = Color(0xFFC76661),
    textPrimary = Color(0xFFE6EDF3),
    textSecondary = Color(0xFF8B949E)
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
