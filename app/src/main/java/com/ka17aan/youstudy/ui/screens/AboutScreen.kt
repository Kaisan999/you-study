package com.ka17aan.youstudy.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.ui.theme.*

@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val infiniteTransition = rememberInfiniteTransition(label = "logo_breath")
    val logoScale by infiniteTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logo_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Image(
            painter = painterResource(id = R.drawable.ic_you_study_logo),
            contentDescription = "You Study Custom Vector Logo",
            modifier = Modifier
                .size(108.dp)
                .scale(logoScale)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text("You Study", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = IvoryTextPrimary)

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = ElevatedSurface,
            border = BorderStroke(1.dp, WarmGoldAccent.copy(alpha = 0.6f)),
            modifier = Modifier.padding(top = 6.dp)
        ) {
            Text(
                text = "Powered by Ka17aan Apps  •  v2.0.0",
                color = WarmGoldAccent,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Text("About You Study", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = IvoryTextPrimary)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "You Study ek calm, eye-friendly aur advanced deep-study companion app hai. Isme Pomodoro, Deep Flow, Stopwatch, Syllabus Planner, Weekly Analytics, Reels/Shorts Blocker, YouTube Study Whitelist, aur Active Recall Flashcards ek saath milte hain.",
                    fontSize = 13.sp,
                    color = MutedTextSecondary,
                    lineHeight = 20.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Developer Credit & Instagram Follow Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, WarmGoldAccent.copy(alpha = 0.45f)),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(SlateBluePrimary, WarmGoldAccent)
                            )
                        )
                ) {
                    Text("KK", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = IvoryTextPrimary)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("Developed by", fontSize = 11.sp, color = MutedTextSecondary)
                Text("Kaishan Khan", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
                Text(
                    text = "@ka17aan  •  Founder, Ka17aan Apps",
                    fontSize = 13.sp,
                    color = WarmGoldAccent,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/ka17aan"))
                        context.startActivity(intent)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB84A62)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_instagram_brand),
                        contentDescription = "Instagram",
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Follow @ka17aan on Instagram", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "© 2026 Ka17aan Apps • Crafted by Kaishan Khan",
            fontSize = 11.sp,
            color = MutedTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}
