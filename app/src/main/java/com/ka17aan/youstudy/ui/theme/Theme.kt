package com.ka17aan.youstudy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class StudyColors(
    val bg: Color,
    val card: Color,
    val elevated: Color,
    val border: Color,
    val primary: Color,
    val accent: Color,
    val success: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val DarkStudyColors = StudyColors(
    bg = Color(0xFF12151C),
    card = Color(0xFF1B202B),
    elevated = Color(0xFF232936),
    border = Color(0xFF2E3545),
    primary = Color(0xFF5D769E),
    accent = Color(0xFFC99A6B),
    success = Color(0xFF669980),
    danger = Color(0xFFC47478),
    textPrimary = Color(0xFFF2EFE9),
    textSecondary = Color(0xFF9BA3B4)
)

val LightStudyColors = StudyColors(
    bg = Color(0xFFF5F2EB),
    card = Color(0xFFFFFFFF),
    elevated = Color(0xFFEBE6DC),
    border = Color(0xFFDAD4C8),
    primary = Color(0xFF445D84),
    accent = Color(0xFFB37D4A),
    success = Color(0xFF477D63),
    danger = Color(0xFFB55A5F),
    textPrimary = Color(0xFF191D26),
    textSecondary = Color(0xFF5E6675)
)

val LocalStudyColors = staticCompositionLocalOf { DarkStudyColors }

@Composable
fun YouStudyTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkStudyColors else LightStudyColors
    val m3Scheme = if (darkTheme) {
        darkColorScheme(
            primary = colors.primary,
            secondary = colors.accent,
            tertiary = colors.success,
            background = colors.bg,
            surface = colors.card,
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
