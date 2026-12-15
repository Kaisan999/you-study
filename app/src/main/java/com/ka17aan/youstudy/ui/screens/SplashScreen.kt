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
    val bookScale = remember { Animatable(0.76f) }
    val bookTilt = remember { Animatable(-10f) }

    LaunchedEffect(Unit) {
        bookScale.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        bookTilt.animateTo(0f, animationSpec = tween(320, easing = FastOutSlowInEasing))
        delay(350L)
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
            modifier = Modifier.align(Alignment.Center)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_you_study_logo),
                contentDescription = "You Study Book Logo",
                modifier = Modifier
                    .size(112.dp)
                    .scale(bookScale.value)
                    .graphicsLayer { rotationX = bookTilt.value }
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "You Study",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary
            )
        }

        Text(
            text = "Developed by Ka17aan Apps",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = colors.textSecondary,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 20.dp)
        )
    }
}
