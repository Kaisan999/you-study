package com.ka17aan.youstudy.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.*
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun QuizUnlockScreen() {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0=Formulas, 1=Board Test PDF, 2=Quiz, 3=Flashcards
    var selectedChapterFilter by remember { mutableStateOf("All") }

    var cardIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var feedbackText by remember { mutableStateOf("") }

    // Board Test Creator State
    val classChapters = remember(StudyRepository.selectedClass) {
        SyllabusCatalog.chapters.filter { it.className == StudyRepository.selectedClass }
    }
    var selectedTestChapter by remember(StudyRepository.selectedClass) {
        mutableStateOf(classChapters.firstOrNull())
    }
    var selectedFullMarks by remember { mutableIntStateOf(80) }
    var generatedPaper by remember { mutableStateOf<GeneratedBoardPaper?>(null) }
    var pdfStatusMsg by remember { mutableStateOf("") }
    var scoredMarksInput by remember { mutableStateOf("") }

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
        animationSpec = tween(durationMillis = 280),
        label = "card_flip"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(painter = painterResource(id = R.drawable.ic_brain_spark), contentDescription = "Recall", modifier = Modifier.size(44.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Recall, Formulas & Board Test", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text("${StudyRepository.selectedClass} • ${StudyRepository.selectedBoard}", fontSize = 12.sp, color = colors.accent)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(shape = RoundedCornerShape(14.dp), color = colors.elevated, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("Formulas", "Board Test", "Quiz", "Cards").forEachIndexed { idx, title ->
                    val active = activeSubTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) colors.card else colors.elevated,
                        shadowElevation = if (active) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                activeSubTab = idx
                                selectedChapterFilter = "All"
                                quizIndex = 0
                                selectedOption = -1
                                feedbackText = ""
                            }
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) colors.primary else colors.textSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (activeSubTab) {
            0 -> {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    formulaChapters.forEach { ch ->
                        FilterChip(selected = selectedChapterFilter == ch, onClick = { selectedChapterFilter = ch }, label = { Text(ch, fontSize = 11.sp) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                filteredFormulas.forEach { item ->
                    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${item.subject} • ${item.chapter}", fontSize = 11.sp, color = colors.accent, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(item.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(color = colors.elevated, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(item.formula, color = colors.success, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(10.dp))
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.explanation, fontSize = 12.sp, color = colors.textSecondary)
                        }
                    }
                }
            }

            1 -> {
                ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Create Board-Format Chapter Test", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text("Select Chapter:", fontSize = 12.sp, color = colors.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            classChapters.forEach { ch ->
                                FilterChip(
                                    selected = selectedTestChapter?.id == ch.id,
                                    onClick = { selectedTestChapter = ch },
                                    label = { Text("${ch.subject}: ${ch.chapterName}", fontSize = 11.sp) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Full Marks:", fontSize = 12.sp, color = colors.textSecondary)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(20, 40, 70, 80, 100).forEach { m ->
                                val active = selectedFullMarks == m
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) colors.primary else colors.elevated,
                                    modifier = Modifier.weight(1f).clickable { selectedFullMarks = m }
                                ) {
                                    Text("$m", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (active) Color.White else colors.textPrimary, modifier = Modifier.padding(vertical = 8.dp), textAlign = TextAlign.Center)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                val ch = selectedTestChapter
                                if (ch != null) {
                                    generatedPaper = TestPdfGenerator.buildBoardPaper(
                                        StudyRepository.selectedClass,
                                        StudyRepository.selectedBoard,
                                        ch.subject,
                                        ch.chapterName,
                                        selectedFullMarks
                                    )
                                    pdfStatusMsg = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Generate Board Paper", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (generatedPaper != null) {
                    val paper = generatedPaper!!
                    Spacer(modifier = Modifier.height(14.dp))
                    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("${paper.board} Board Paper • ${paper.fullMarks} Marks", fontWeight = FontWeight.Bold, color = colors.accent, fontSize = 13.sp)
                            Text("${paper.subject} — ${paper.chapter}", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(10.dp))

                            Text("Section A (1 Mark MCQs)", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 12.sp)
                            paper.sectionA.take(3).forEach { Text(it, fontSize = 11.sp, color = colors.textSecondary, modifier = Modifier.padding(vertical = 2.dp)) }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Section B (2 Marks Short)", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 12.sp)
                            paper.sectionB.take(2).forEach { Text(it, fontSize = 11.sp, color = colors.textSecondary, modifier = Modifier.padding(vertical = 2.dp)) }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Section C (5 Marks Long)", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 12.sp)
                            paper.sectionC.take(2).forEach { Text(it, fontSize = 11.sp, color = colors.textSecondary, modifier = Modifier.padding(vertical = 2.dp)) }

                            Spacer(modifier = Modifier.height(12.dp))
                            FilledTonalButton(
                                onClick = {
                                    val savedPath = TestPdfGenerator.savePaperAsPdf(context, paper)
                                    pdfStatusMsg = if (savedPath != null) "PDF Saved: $savedPath" else "PDF save failed."
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(painter = painterResource(id = R.drawable.ic_pdf_doc), contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Save Full Paper as PDF", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                            if (pdfStatusMsg.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(pdfStatusMsg, fontSize = 11.sp, color = colors.success, fontWeight = FontWeight.SemiBold)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.subtleDivider)
                            Text("Apna Score Daalein (Kitna Correct Tha):", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = scoredMarksInput,
                                    onValueChange = { scoredMarksInput = it },
                                    placeholder = { Text("Marks out of ${paper.fullMarks}", fontSize = 12.sp) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(
                                    onClick = {
                                        val sc = scoredMarksInput.toIntOrNull()
                                        if (sc != null && sc in 0..paper.fullMarks) {
                                            StudyRepository.testResults.add(0, TestResultRecord(paper.chapter, paper.subject, sc, paper.fullMarks))
                                            StudyRepository.focusXp += 40
                                            StudyPrefs.saveStats(context)
                                            scoredMarksInput = ""
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Save", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                if (StudyRepository.testResults.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Saved Test Scores", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    StudyRepository.testResults.forEach { res ->
                        ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                            Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(res.chapter, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 13.sp)
                                    Text(res.subject, fontSize = 11.sp, color = colors.textSecondary)
                                }
                                Text("${res.scoredMarks} / ${res.totalMarks}", fontWeight = FontWeight.ExtraBold, color = colors.success, fontSize = 15.sp)
                            }
                        }
                    }
                }
            }

            2 -> {
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    quizChapters.forEach { ch ->
                        FilterChip(
                            selected = selectedChapterFilter == ch,
                            onClick = { selectedChapterFilter = ch; quizIndex = 0; selectedOption = -1; feedbackText = "" },
                            label = { Text(ch, fontSize = 11.sp) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val question = classQuizzes[quizIndex % classQuizzes.size]
                ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("${question.targetClass} • ${question.chapter}", color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(question.question, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(14.dp))
                        question.options.forEachIndexed { idx, option ->
                            val isSelected = selectedOption == idx
                            val bgColor = when {
                                isSelected && idx == question.correctIndex -> colors.success.copy(alpha = 0.16f)
                                isSelected && idx != question.correctIndex -> colors.danger.copy(alpha = 0.16f)
                                else -> colors.elevated
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = bgColor,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .clickable {
                                        selectedOption = idx
                                        if (idx == question.correctIndex) {
                                            feedbackText = "Sahi jawab! +25 Focus XP earned."
                                            StudyRepository.focusXp += 25
                                            StudyPrefs.saveStats(context)
                                        } else feedbackText = "Galat jawab — dobara try karein!"
                                    }
                            ) {
                                Text(option, color = colors.textPrimary, modifier = Modifier.padding(14.dp), fontSize = 14.sp)
                            }
                        }
                        if (feedbackText.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(feedbackText, color = if (selectedOption == question.correctIndex) colors.success else colors.danger, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = { quizIndex = (quizIndex + 1) % classQuizzes.size; selectedOption = -1; feedbackText = "" },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Next Question", fontWeight = FontWeight.Bold, color = Color.White) }
                    }
                }
            }

            else -> {
                val card = classFlashcards[cardIndex % classFlashcards.size]
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(containerColor = colors.card),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                        .clickable { isFlipped = !isFlipped }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize().padding(22.dp).graphicsLayer { if (rotation > 90f) rotationY = 180f }) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (rotation <= 90f) "${card.subject} (${card.targetClass}) • Tap to Flip" else "ANSWER", fontSize = 11.sp, color = colors.accent, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(if (rotation <= 90f) card.front else card.back, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, textAlign = TextAlign.Center)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    FilledTonalButton(onClick = { isFlipped = false; cardIndex = (cardIndex + 1) % classFlashcards.size }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(14.dp)) {
                        Text("Repeat Soon", color = colors.danger, fontSize = 12.sp)
                    }
                    Button(
                        onClick = {
                            isFlipped = false; StudyRepository.focusXp += 15; StudyPrefs.saveStats(context)
                            cardIndex = (cardIndex + 1) % classFlashcards.size
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) { Text("Got It (+15 XP)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
                }
            }
        }
    }
}
