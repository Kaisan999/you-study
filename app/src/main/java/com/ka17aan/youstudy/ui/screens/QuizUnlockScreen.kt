package com.ka17aan.youstudy.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.ui.theme.*

@Composable
fun QuizUnlockScreen() {
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Flashcards, 1 = Quiz Unlock
    var cardIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var feedbackText by remember { mutableStateOf("") }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 450),
        label = "card_flip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_brain_spark),
                contentDescription = "Active Recall",
                modifier = Modifier.size(46.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Active Recall & Unlock", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
                Text("Spaced Repetition Flashcards & Proof-of-Study", fontSize = 12.sp, color = WarmGoldAccent)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Mode Switch
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Flashcards", "Quiz Unlock").forEachIndexed { idx, title ->
                val active = activeSubTab == idx
                Button(
                    onClick = { activeSubTab = idx },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (active) SlateBluePrimary else CardSurface
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(title, color = if (active) IvoryTextPrimary else MutedTextSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (activeSubTab == 0) {
            val card = StudyRepository.flashcards[cardIndex]
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, WarmGoldAccent.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 12f * density
                    }
                    .clickable { isFlipped = !isFlipped }
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(22.dp)
                        .graphicsLayer {
                            if (rotation > 90f) rotationY = 180f
                        }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (rotation <= 90f) "${card.subject} • Tap to Flip" else "ANSWER",
                            fontSize = 11.sp,
                            color = WarmGoldAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (rotation <= 90f) card.front else card.back,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = IvoryTextPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        isFlipped = false
                        cardIndex = (cardIndex + 1) % StudyRepository.flashcards.size
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Hard (Repeat Soon)", color = SoftTerracotta, fontSize = 12.sp)
                }
                Button(
                    onClick = {
                        isFlipped = false
                        StudyRepository.focusXp += 15
                        cardIndex = (cardIndex + 1) % StudyRepository.flashcards.size
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MutedSageSuccess),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Got It (+15 XP)", color = CharcoalBg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        } else {
            val question = StudyRepository.quizQuestions[quizIndex]
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(question.subject, color = WarmGoldAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(question.question, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
                    Spacer(modifier = Modifier.height(14.dp))

                    question.options.forEachIndexed { idx, option ->
                        val isSelected = selectedOption == idx
                        val borderColor = when {
                            isSelected && idx == question.correctIndex -> MutedSageSuccess
                            isSelected && idx != question.correctIndex -> SoftTerracotta
                            else -> SubtleBorder
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CharcoalBg,
                            border = BorderStroke(1.5.dp, borderColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    selectedOption = idx
                                    if (idx == question.correctIndex) {
                                        feedbackText = "Sahi jawab! +25 Focus XP earned."
                                        StudyRepository.focusXp += 25
                                    } else {
                                        feedbackText = "Galat jawab — dobara try karein!"
                                    }
                                }
                        ) {
                            Text(option, color = IvoryTextPrimary, modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                        }
                    }

                    if (feedbackText.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = feedbackText,
                            color = if (selectedOption == question.correctIndex) MutedSageSuccess else SoftTerracotta,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            quizIndex = (quizIndex + 1) % StudyRepository.quizQuestions.size
                            selectedOption = -1
                            feedbackText = ""
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SlateBluePrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Next Question", fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
                    }
                }
            }
        }
    }
}
