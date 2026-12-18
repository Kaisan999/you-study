package com.ka17aan.youstudy.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.audio.FeedbackHelper
import com.ka17aan.youstudy.data.*
import android.content.Intent
import com.ka17aan.youstudy.ui.components.InAppPdfViewerDialog
import com.ka17aan.youstudy.ui.components.SaasCard
import com.ka17aan.youstudy.ui.components.SegmentedTabBar
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun QuizUnlockScreen() {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0=Formulas, 1=Board Test PDF, 2=Quiz, 3=Cards
    var selectedChapterFilter by remember { mutableStateOf("All") }
    var formulaQuery by remember { mutableStateOf("") }

    var cardIndex by remember { mutableIntStateOf(0) }
    var isFlipped by remember { mutableStateOf(false) }
    var showDueOnly by remember { mutableStateOf(false) }
    var showAddCardDialog by remember { mutableStateOf(false) }
    var newCardFront by remember { mutableStateOf("") }
    var newCardBack by remember { mutableStateOf("") }
    var newCardSubject by remember { mutableStateOf(StudyRepository.activeFocusSubject) }

    var quizIndex by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableIntStateOf(-1) }
    var feedbackText by remember { mutableStateOf("") }
    var quizAttempted by remember { mutableIntStateOf(0) }
    var quizCorrect by remember { mutableIntStateOf(0) }

    val classChapters = remember(StudyRepository.selectedClass) {
        SyllabusCatalog.chapters.filter { it.className == StudyRepository.selectedClass }
    }
    var selectedTestChapter by remember(StudyRepository.selectedClass) {
        mutableStateOf(classChapters.firstOrNull())
    }
    var selectedFullMarks by remember { mutableIntStateOf(80) }
    var generatedPaper by remember { mutableStateOf<GeneratedBoardPaper?>(null) }
    var pdfStatusMsg by remember { mutableStateOf("") }
    var savedPdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }
    var showPdfViewer by remember { mutableStateOf(false) }
    var scoredMarksInput by remember { mutableStateOf("") }

    val classFormulas = remember(StudyRepository.selectedClass) {
        SyllabusCatalog.formulas.filter { it.className == StudyRepository.selectedClass }
    }
    val formulaChapters = remember(classFormulas) { listOf("All") + classFormulas.map { it.chapter }.distinct() }
    val filteredFormulas = remember(classFormulas, selectedChapterFilter, formulaQuery) {
        classFormulas.filter {
            (selectedChapterFilter == "All" || it.chapter == selectedChapterFilter) &&
                (formulaQuery.isBlank() ||
                    it.title.contains(formulaQuery, ignoreCase = true) ||
                    it.formula.contains(formulaQuery, ignoreCase = true) ||
                    it.explanation.contains(formulaQuery, ignoreCase = true))
        }
    }

    val classQuizzes = remember(StudyRepository.selectedClass, selectedChapterFilter) {
        val base = SyllabusCatalog.quizzes.filter { it.targetClass == StudyRepository.selectedClass }
        if (selectedChapterFilter == "All") base else base.filter { it.chapter == selectedChapterFilter }.ifEmpty { base }
    }
    val quizChapters = remember(StudyRepository.selectedClass) {
        listOf("All") + SyllabusCatalog.quizzes.filter { it.targetClass == StudyRepository.selectedClass }.map { it.chapter }.distinct()
    }
    val classFlashcards = remember(StudyRepository.selectedClass, StudyRepository.flashcards.size) {
        StudyRepository.flashcards.filter { it.targetClass == StudyRepository.selectedClass }.ifEmpty { StudyRepository.flashcards }
    }

    val rotation by animateFloatAsState(
        targetValue = if (isFlipped) 180f else 0f,
        animationSpec = tween(durationMillis = 280),
        label = "card_flip"
    )

    if (showPdfViewer && savedPdfResult != null) {
        val pdfRes = savedPdfResult!!
        InAppPdfViewerDialog(
            title = generatedPaper?.chapter ?: "Board Practice Paper",
            pdfUri = pdfRes.contentUri,
            pdfFilePath = pdfRes.absoluteFilePath,
            onShare = pdfRes.contentUri?.let { uri ->
                {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "application/pdf"
                        putExtra(Intent.EXTRA_STREAM, uri)
                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "Share Board Paper PDF"))
                }
            },
            onDismiss = { showPdfViewer = false }
        )
    }

    if (showAddCardDialog) {
        AlertDialog(
            onDismissRequest = { showAddCardDialog = false },
            containerColor = colors.card,
            title = { Text("Create Flashcard", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newCardSubject,
                        onValueChange = { newCardSubject = it },
                        label = { Text("Subject") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newCardFront,
                        onValueChange = { newCardFront = it },
                        label = { Text("Question / Prompt") }
                    )
                    OutlinedTextField(
                        value = newCardBack,
                        onValueChange = { newCardBack = it },
                        label = { Text("Answer / Formula") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newCardFront.isNotBlank() && newCardBack.isNotBlank()) {
                        StudyRepository.flashcards.add(
                            0,
                            FlashcardItem(
                                front = newCardFront.trim(),
                                back = newCardBack.trim(),
                                subject = newCardSubject.ifBlank { "General" },
                                targetClass = StudyRepository.selectedClass,
                                masteryLevel = 0
                            )
                        )
                        StudyPrefs.saveStats(context)
                        newCardFront = ""
                        newCardBack = ""
                        cardIndex = 0
                        isFlipped = false
                        showAddCardDialog = false
                    }
                }) { Text("Save Card", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddCardDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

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
                Text("Recall, Formulas & Board Test", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                Text("${StudyRepository.selectedClass} • ${StudyRepository.selectedBoard}", fontSize = 12.sp, color = colors.accent, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SegmentedTabBar(
            tabs = listOf("Formulas", "Board Test", "Quiz", "Cards"),
            selectedIndex = activeSubTab,
            onSelect = { idx ->
                activeSubTab = idx
                selectedChapterFilter = "All"
                quizIndex = 0
                selectedOption = -1
                feedbackText = ""
            }
        )

        Spacer(modifier = Modifier.height(14.dp))

        when (activeSubTab) {
            0 -> {
                OutlinedTextField(
                    value = formulaQuery,
                    onValueChange = { formulaQuery = it },
                    placeholder = { Text("Search formulas, laws, theorems...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    formulaChapters.forEach { ch ->
                        FilterChip(selected = selectedChapterFilter == ch, onClick = { selectedChapterFilter = ch }, label = { Text(ch, fontSize = 11.sp) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                filteredFormulas.forEach { item ->
                    SaasCard(cornerRadius = 16.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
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
                SaasCard(modifier = Modifier.fillMaxWidth()) {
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
                            Text("Generate Board Paper + Answer Key", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                if (generatedPaper != null) {
                    val paper = generatedPaper!!
                    Spacer(modifier = Modifier.height(14.dp))
                    SaasCard(modifier = Modifier.fillMaxWidth()) {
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                FilledTonalButton(
                                    onClick = {
                                        val res = TestPdfGenerator.savePaperWithResult(context, paper)
                                        if (res != null) {
                                            savedPdfResult = res
                                            pdfStatusMsg = "PDF Saved: ${res.displayPath}"
                                            showPdfViewer = true
                                        } else {
                                            pdfStatusMsg = "PDF save failed."
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(painter = painterResource(id = R.drawable.ic_pdf_doc), contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save & Open PDF", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                if (savedPdfResult != null) {
                                    Button(
                                        onClick = { showPdfViewer = true },
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("View", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                }
                            }
                            if (pdfStatusMsg.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(pdfStatusMsg, fontSize = 11.sp, color = colors.success, fontWeight = FontWeight.SemiBold)
                            }

                            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.subtleDivider)
                            Text("Log Your Self-Test Score:", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = scoredMarksInput,
                                    onValueChange = { v -> scoredMarksInput = v.filter { it.isDigit() } },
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
                        SaasCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Active Recall Quiz", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    if (quizAttempted > 0) {
                        val acc = (quizCorrect * 100) / quizAttempted
                        Text("Accuracy: $quizCorrect/$quizAttempted ($acc%)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colors.success)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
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
                SaasCard(cornerRadius = 20.dp, modifier = Modifier.fillMaxWidth()) {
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
                                    .clickable(enabled = selectedOption == -1) {
                                        selectedOption = idx
                                        quizAttempted++
                                        if (idx == question.correctIndex) {
                                            quizCorrect++
                                            FeedbackHelper.success(context, playChime = false)
                                            feedbackText = "Correct! +25 Focus XP earned."
                                            StudyRepository.focusXp += 25
                                            StudyPrefs.saveStats(context)
                                        } else {
                                            FeedbackHelper.warning(context)
                                            feedbackText = "Incorrect — correct answer: ${question.options[question.correctIndex]}"
                                        }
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
                val todayDay = StudyRepository.currentEpochDay()
                val dueCards = classFlashcards.filter { it.nextReviewEpochDay <= todayDay }
                val activeCards = if (showDueOnly && dueCards.isNotEmpty()) dueCards else classFlashcards
                val mastered = classFlashcards.count { it.masteryLevel >= 2 }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("SM-2 Spaced Repetition", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Due Today: ${dueCards.size}  •  Mastered: $mastered/${classFlashcards.size}", fontSize = 11.sp, color = colors.success, fontWeight = FontWeight.SemiBold)
                    }
                    FilledTonalButton(onClick = { showAddCardDialog = true }, shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New Card", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !showDueOnly,
                        onClick = { showDueOnly = false; cardIndex = 0; isFlipped = false },
                        label = { Text("All (${classFlashcards.size})", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = showDueOnly,
                        onClick = { showDueOnly = true; cardIndex = 0; isFlipped = false },
                        label = { Text("Due Today (${dueCards.size})", fontSize = 11.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                val card = activeCards[cardIndex % activeCards.size]
                val nextLabel = if (card.intervalDays > 0) "Next: ${card.intervalDays}d" else "New"
                SaasCard(
                    cornerRadius = 22.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .graphicsLayer { rotationY = rotation; cameraDistance = 12f * density }
                        .clickable {
                            FeedbackHelper.tick(context)
                            isFlipped = !isFlipped
                        }
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(22.dp)
                            .graphicsLayer { if (rotation > 90f) rotationY = 180f }
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (rotation <= 90f) "${card.subject} • $nextLabel • Tap to Flip" else "ANSWER",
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
                Spacer(modifier = Modifier.height(14.dp))
                Text("Rate recall quality (SM-2 schedules next review):", fontSize = 11.sp, color = colors.textSecondary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(
                        Triple("Again", 1, colors.danger),
                        Triple("Hard", 3, colors.warning),
                        Triple("Good", 4, colors.accent),
                        Triple("Master", 5, colors.success)
                    ).forEach { (label, quality, tint) ->
                        Button(
                            onClick = {
                                val globalIdx = StudyRepository.flashcards.indexOf(card)
                                if (globalIdx >= 0) {
                                    StudyRepository.flashcards[globalIdx] = StudyRepository.applySm2Review(card, quality)
                                }
                                if (quality >= 4) {
                                    StudyRepository.focusXp += if (quality == 5) 20 else 10
                                    FeedbackHelper.success(context, playChime = false)
                                } else {
                                    FeedbackHelper.tick(context)
                                }
                                StudyPrefs.saveStats(context)
                                isFlipped = false
                                cardIndex = (cardIndex + 1) % activeCards.size
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = tint),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
