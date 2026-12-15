package com.ka17aan.youstudy.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.SyllabusCatalog
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun QuizUnlockScreen() {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Formulas, 1 = Quiz, 2 = Flashcards
    var selectedChapterFilter by remember { mutableStateOf("All") }

    var cardIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }

    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var feedbackText by remember { mutableStateOf("") }

    val classFormulas = remember(StudyRepository.selectedClass) {
        SyllabusCatalog.formulas.filter { it.className == StudyRepository.selectedClass }
    }
    val formulaChapters = remember(classFormulas) { listOf("All") + classFormulas.map { it.chapter }.distinct() }
    val filteredFormulas = remember(classFormulas, selectedChapterFilter) {
        if (selectedChapterFilter == "All") classFormulas else classFormulas.filter { it.chapter == selectedChapterFilter }
    }

    val classQuizzes = remember(StudyRepository.selectedClass, selectedChapterFilter) {
        val base = SyllabusCatalog.quizzes.filter { it.targetClass == StudyRepository.selectedClass }
        if (selectedChapterFilter == "All") base else base.filter { it.chapter == selectedChapterFilter }.ifEmpty { base }
    }
    val quizChapters = remember(StudyRepository.selectedClass) {
        listOf("All") + SyllabusCatalog.quizzes.filter { it.targetClass == StudyRepository.selectedClass }.map { it.chapter }.distinct()
    }

    val classFlashcards = remember(StudyRepository.selectedClass) {
        StudyRepository.flashcards.filter { it.targetClass == StudyRepository.selectedClass }.ifEmpty { StudyRepository.flashcards }
    }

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
                Text("Recall & Formula Vault", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text("${StudyRepository.selectedClass} • Chapter-wise Formulas & Quiz", fontSize = 12.sp, color = colors.accent)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Formulas", "Quiz", "Flashcards").forEachIndexed { idx, title ->
                val active = activeSubTab == idx
                Button(
                    onClick = {
                        activeSubTab = idx
                        selectedChapterFilter = "All"
                        quizIndex = 0
                        selectedOption = -1
                        feedbackText = ""
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (active) colors.primary else colors.card),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(title, color = if (active) colors.bg else colors.textSecondary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (activeSubTab) {
            0 -> {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    formulaChapters.forEach { ch ->
                        FilterChip(
                            selected = selectedChapterFilter == ch,
                            onClick = { selectedChapterFilter = ch },
                            label = { Text(ch, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                filteredFormulas.forEach { item ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colors.card),
                        border = BorderStroke(1.dp, colors.border),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${item.subject} • ${item.chapter}", fontSize = 11.sp, color = colors.accent, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                color = colors.elevated,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = item.formula,
                                    color = colors.success,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.explanation, fontSize = 12.sp, color = colors.textSecondary)
                        }
                    }
                }
            }

            1 -> {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quizChapters.forEach { ch ->
                        FilterChip(
                            selected = selectedChapterFilter == ch,
                            onClick = {
                                selectedChapterFilter = ch
                                quizIndex = 0
                                selectedOption = -1
                                feedbackText = ""
                            },
                            label = { Text(ch, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                val question = classQuizzes[quizIndex % classQuizzes.size]
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.card),
                    border = BorderStroke(1.dp, colors.border),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("${question.targetClass} • ${question.chapter}", color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(question.question, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(14.dp))

                        question.options.forEachIndexed { idx, option ->
                            val isSelected = selectedOption == idx
                            val borderColor = when {
                                isSelected && idx == question.correctIndex -> colors.success
                                isSelected && idx != question.correctIndex -> colors.danger
                                else -> colors.border
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = colors.bg,
                                border = BorderStroke(1.5.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        selectedOption = idx
                                        if (idx == question.correctIndex) {
                                            feedbackText = "Sahi jawab! +25 Focus XP earned."
                                            StudyRepository.focusXp += 25
                                            StudyPrefs.saveStats(context)
                                        } else {
                                            feedbackText = "Galat jawab — dobara try karein!"
                                        }
                                    }
                            ) {
                                Text(option, color = colors.textPrimary, modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                            }
                        }

                        if (feedbackText.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = feedbackText,
                                color = if (selectedOption == question.correctIndex) colors.success else colors.danger,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                quizIndex = (quizIndex + 1) % classQuizzes.size
                                selectedOption = -1
                                feedbackText = ""
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Next Question", fontWeight = FontWeight.Bold, color = colors.bg)
                        }
                    }
                }
            }

            else -> {
                val card = classFlashcards[cardIndex % classFlashcards.size]
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.card),
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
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
                                text = if (rotation <= 90f) "${card.subject} (${card.targetClass}) • Tap to Flip" else "ANSWER",
                                fontSize = 11.sp,
                                color = colors.accent,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = if (rotation <= 90f) card.front else card.back,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = colors.textPrimary,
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
                            cardIndex = (cardIndex + 1) % classFlashcards.size
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Repeat Soon", color = colors.danger, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            isFlipped = false
                            StudyRepository.focusXp += 15
                            StudyPrefs.saveStats(context)
                            cardIndex = (cardIndex + 1) % classFlashcards.size
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Got It (+15 XP)", color = colors.bg, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
