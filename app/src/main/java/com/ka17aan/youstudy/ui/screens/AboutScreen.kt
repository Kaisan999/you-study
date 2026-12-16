package com.ka17aan.youstudy.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.ui.components.SaasCard
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun AboutScreen() {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    val rankInfo = StudyRepository.getXpRankInfo()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SaasCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 24.dp) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_you_study_logo),
                    contentDescription = "ApexStudy Logo",
                    modifier = Modifier.size(88.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text("ApexStudy", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = colors.elevated) {
                    Text(
                        "Ka17aan Apps  •  v7.0 Pro",
                        color = colors.primary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Next-generation CBSE & Bihar Board study workspace: deep focus shield, studio DSP audio, distraction-free YouTube lectures, spaced-repetition flashcards, and board PDF test engine.",
                    fontSize = 12.sp,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    lineHeight = 18.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SaasCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SCHOLAR PROFILE", fontSize = 10.sp, letterSpacing = 1.sp, color = colors.textSecondary, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("Level ${rankInfo.level} • ${rankInfo.rankTitle}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                }
                Surface(shape = RoundedCornerShape(12.dp), color = colors.primary.copy(alpha = 0.12f)) {
                    Text(
                        "${StudyRepository.focusXp} XP",
                        color = colors.primary,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FeatureTile(R.drawable.ic_nav_syllabus, "CBSE & BSEB", "Class 10 & 12", Modifier.weight(1f))
            FeatureTile(R.drawable.ic_pdf_doc, "Board Tests", "PDF + Answer Key", Modifier.weight(1f))
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            FeatureTile(R.drawable.ic_nav_watch, "Study Player", "Speed & Notes", Modifier.weight(1f))
            FeatureTile(R.drawable.ic_nav_recall, "Recall Suite", "Formulas & Cards", Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        SaasCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 22.dp) {
            Column(modifier = Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(colors = listOf(colors.primary, colors.accent)))
                ) {
                    Text("KK", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("CREATED & DEVELOPED BY", fontSize = 10.sp, letterSpacing = 1.2.sp, color = colors.textSecondary, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Kaishan Khan", fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                Text("@ka17aan  •  Founder, Ka17aan Apps", fontSize = 13.sp, color = colors.accent, fontWeight = FontWeight.SemiBold)

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/ka17aan")))
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB84A62)),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Image(painter = painterResource(id = R.drawable.ic_instagram_brand), contentDescription = "Instagram", modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Follow @ka17aan on Instagram", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text("© 2026 Ka17aan Apps • Developed by Kaishan Khan", fontSize = 11.sp, color = colors.textSecondary, textAlign = TextAlign.Center)
    }
}

@Composable
private fun FeatureTile(iconRes: Int, title: String, sub: String, modifier: Modifier = Modifier) {
    val colors = LocalStudyColors.current
    SaasCard(modifier = modifier, cornerRadius = 16.dp) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(painter = painterResource(id = iconRes), contentDescription = null, tint = colors.primary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary)
            Text(sub, fontSize = 11.sp, color = colors.textSecondary)
        }
    }
}
