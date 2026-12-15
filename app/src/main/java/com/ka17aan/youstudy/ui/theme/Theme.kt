package com.ka17aan.youstudy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val CharcoalBg = Color(0xFF12151C)
val CardSurface = Color(0xFF1B202B)
val ElevatedSurface = Color(0xFF232936)
val SubtleBorder = Color(0xFF2E3545)

val SlateBluePrimary = Color(0xFF6B82A8)
val WarmGoldAccent = Color(0xFFD4A373)
val MutedSageSuccess = Color(0xFF6E9F87)
val SoftTerracotta = Color(0xFFC97A7E)

val IvoryTextPrimary = Color(0xFFF2EFE9)
val MutedTextSecondary = Color(0xFF9BA3B4)

private val YouStudyColorScheme = darkColorScheme(
    primary = SlateBluePrimary,
    secondary = WarmGoldAccent,
    tertiary = MutedSageSuccess,
    background = CharcoalBg,
    surface = CardSurface,
    onPrimary = IvoryTextPrimary,
    onSecondary = CharcoalBg,
    onBackground = IvoryTextPrimary,
    onSurface = IvoryTextPrimary,
    error = SoftTerracotta
)

@Composable
fun YouStudyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YouStudyColorScheme,
        content = content
    )
}
