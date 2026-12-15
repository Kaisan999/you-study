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
    val subtleDivider: Color,
    val primary: Color,
    val accent: Color,
    val success: Color,
    val danger: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

val LightStudyColors = StudyColors(
    bg = Color(0xFFF7F5F1),
    card = Color(0xFFFFFFFF),
    elevated = Color(0xFFEEEAE1),
    subtleDivider = Color(0xFFE3DFD5),
    primary = Color(0xFF2B4560),
    accent = Color(0xFFA87648),
    success = Color(0xFF3A7559),
    danger = Color(0xFFB35358),
    textPrimary = Color(0xFF181C24),
    textSecondary = Color(0xFF5D6575)
)

val DarkStudyColors = StudyColors(
    bg = Color(0xFF13161C),
    card = Color(0xFF1C2029),
    elevated = Color(0xFF252B37),
    subtleDivider = Color(0xFF2E3544),
    primary = Color(0xFF5B779C),
    accent = Color(0xFFC99A6B),
    success = Color(0xFF639A7E),
    danger = Color(0xFFC47276),
    textPrimary = Color(0xFFF2EFE9),
    textSecondary = Color(0xFF9BA3B4)
)

val LocalStudyColors = staticCompositionLocalOf { LightStudyColors }

@Composable
fun YouStudyTheme(
    darkTheme: Boolean = false,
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
