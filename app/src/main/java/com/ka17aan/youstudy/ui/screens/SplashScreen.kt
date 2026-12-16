package com.ka17aan.youstudy.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val colors = LocalStudyColors.current
    val logoScale = remember { Animatable(0.76f) }
    val logoAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, animationSpec = tween(260))
        logoScale.animateTo(1f, animationSpec = tween(380, easing = FastOutSlowInEasing))
        delay(300L)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.bg)
            .padding(24.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(logoAlpha.value)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_you_study_logo),
                contentDescription = "ApexStudy Logo",
                modifier = Modifier
                    .size(108.dp)
                    .scale(logoScale.value)
                    .graphicsLayer { shadowElevation = 12f }
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ApexStudy",
                fontSize = 28.sp,
                fontWeight = FontWeight.ExtraBold,
                color = colors.textPrimary,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Deep Focus & Board Mastery",
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = colors.accent
            )
        }

        Text(
            text = "Developed by Ka17aan Apps",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.textSecondary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
        )
    }
}
