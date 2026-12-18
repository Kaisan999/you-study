package com.ka17aan.youstudy.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.*
import com.ka17aan.youstudy.audio.FeedbackHelper
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.components.MetricPill
import com.ka17aan.youstudy.ui.components.SaasCard
import com.ka17aan.youstudy.ui.components.SectionLabel
import com.ka17aan.youstudy.ui.components.SegmentedTabBar
import com.ka17aan.youstudy.ui.components.YouTubeThumbnailBanner
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun PlannerAnalyticsScreen() {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var activeSubTab by remember { mutableIntStateOf(0) }
    val expandedSubjects = remember { mutableStateMapOf<String, Boolean>() }
    var syllabusQuery by remember { mutableStateOf("") }

    var newTaskTitle by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var showExamDateDialog by remember { mutableStateOf(false) }
    var examDateInput by remember { mutableStateOf(StudyRepository.examDateIso) }
    var videoSearchChapter by remember { mutableStateOf<SyllabusChapter?>(null) }
    var suggestedVideos by remember { mutableStateOf<List<YouTubeSearchResult>>(emptyList()) }
    var isFetchingSuggestions by remember { mutableStateOf(false) }

    val classChapters = remember(StudyRepository.selectedClass, StudyRepository.selectedBoard, syllabusQuery) {
        SyllabusCatalog.chapters.filter {
            it.className == StudyRepository.selectedClass &&
                (it.board == "BOTH" || it.board == StudyRepository.selectedBoard) &&
                (syllabusQuery.isBlank() ||
                    it.chapterName.contains(syllabusQuery, ignoreCase = true) ||
                    it.subject.contains(syllabusQuery, ignoreCase = true) ||
                    it.weightageNote.contains(syllabusQuery, ignoreCase = true))
        }
    }
    val groupedChapters = remember(classChapters) { classChapters.groupBy { it.subject } }

    if (videoSearchChapter != null) {
        val ch = videoSearchChapter!!
        val cleanName = ch.chapterName.replace(Regex("^\\d+\\.\\s*"), "")
        val boardTag = StudyRepository.selectedBoard
        val smartQuery = "$boardTag ${StudyRepository.selectedClass} ${ch.subject} $cleanName one shot full chapter"

        LaunchedEffect(ch.id, boardTag) {
            isFetchingSuggestions = true
            suggestedVideos = searchYouTubeVideos(smartQuery, StudyRepository.hideShorts)
            isFetchingSuggestions = false
        }

        AlertDialog(
            onDismissRequest = { videoSearchChapter = null },
            containerColor = colors.card,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_video_search),
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(cleanName, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text("$boardTag • ${StudyRepository.selectedClass} Video Suggestions", fontSize = 11.sp, color = colors.accent, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isFetchingSuggestions) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = colors.primary, strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Finding best $boardTag lectures...", fontSize = 12.sp, color = colors.textSecondary)
                        }
                    } else if (suggestedVideos.isEmpty()) {
                        Text(
                            "Abhi video suggestions load nahi hue. Internet connection check karein ya Watch tab me manually search karein.",
                            fontSize = 12.sp,
                            color = colors.textSecondary
                        )
                    } else {
                        suggestedVideos.take(10).forEach { vid ->
                            SaasCard(
                                cornerRadius = 12.dp,
                                modifier = Modifier.fillMaxWidth().clickable {
                                    StudyRepository.sharedVideoRequest = PlaylistVideo(
                                        videoId = vid.videoId,
                                        title = vid.title,
                                        publishedAt = "",
                                        playlistTitle = "$boardTag • ${ch.subject}",
                                        playlistId = ""
                                    )
                                    StudyRepository.activeStudyChapter = ch.chapterName
                                    FeedbackHelper.tick(context)
                                    videoSearchChapter = null
                                    StudyRepository.openWatchTabTrigger++
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    YouTubeThumbnailBanner(
                                        videoId = vid.videoId,
                                        duration = vid.duration,
                                        modifier = Modifier.width(92.dp).height(54.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            vid.title,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = colors.textPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${vid.channel} • ${vid.duration}",
                                            fontSize = 10.sp,
                                            color = colors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { videoSearchChapter = null }) {
                    Text("Close", color = colors.textSecondary, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showExamDateDialog) {
        AlertDialog(
            onDismissRequest = { showExamDateDialog = false },
            containerColor = colors.card,
            title = { Text("Set Board Exam Date", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = examDateInput,
                    onValueChange = { examDateInput = it },
                    label = { Text("YYYY-MM-DD (e.g. 2027-02-15)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val trimmed = examDateInput.trim()
                    if (Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(trimmed)) {
                        StudyRepository.examDateIso = trimmed
                        StudyPrefs.saveStats(context)
                        FeedbackHelper.tick(context)
                        showExamDateDialog = false
                    }
                }) { Text("Save Date", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showExamDateDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = colors.card,
            title = { Text("Add Daily Study Target", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newTaskTitle,
                    onValueChange = { newTaskTitle = it },
                    label = { Text("Chapter / Topic") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTaskTitle.isNotBlank()) {
                        val nextId = (StudyRepository.studyTasks.maxOfOrNull { it.id } ?: 0) + 1
                        StudyRepository.studyTasks.add(StudyTask(nextId, newTaskTitle.trim(), StudyRepository.activeFocusSubject, 45))
                        StudyPrefs.saveStats(context)
                        newTaskTitle = ""
                        showAddDialog = false
                    }
                }) { Text("Add", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Syllabus & Analytics", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
        Text("${StudyRepository.selectedClass} • ${StudyRepository.selectedBoard} Curriculum", fontSize = 12.sp, color = colors.accent, fontWeight = FontWeight.SemiBold)

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StudyRepository.availableClasses.forEach { cls ->
                val active = StudyRepository.selectedClass == cls
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) colors.primary else colors.card,
                    shadowElevation = if (active) 2.dp else 0.dp,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            StudyRepository.selectedClass = cls
                            StudyRepository.activeFocusSubject = StudyRepository.availableSubjectsForClass().first()
                            StudyPrefs.saveStats(context)
                        }
                ) {
                    Text(
                        text = cls,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color.White else colors.textPrimary,
                        modifier = Modifier.padding(vertical = 9.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StudyRepository.availableBoards.forEach { brd ->
                val active = StudyRepository.selectedBoard == brd
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) colors.elevated else colors.card,
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            StudyRepository.selectedBoard = brd
                            StudyPrefs.saveStats(context)
                        }
                ) {
                    Text(
                        text = brd,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) colors.primary else colors.textSecondary,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SegmentedTabBar(
            tabs = listOf("Syllabus", "Roadmap", "Target", "Analytics"),
            selectedIndex = activeSubTab,
            onSelect = { activeSubTab = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (activeSubTab) {
            0 -> {
                val allForClass = remember(StudyRepository.selectedClass, StudyRepository.selectedBoard) {
                    SyllabusCatalog.chapters.filter {
                        it.className == StudyRepository.selectedClass &&
                            (it.board == "BOTH" || it.board == StudyRepository.selectedBoard)
                    }
                }
                val doneCount = allForClass.count { StudyRepository.completedChapterIds.contains(it.id) }
                val pct = if (allForClass.isNotEmpty()) (doneCount * 100) / allForClass.size else 0

                SaasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Overall Syllabus Mastery", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                            Text("$doneCount / ${allForClass.size} ($pct%)", color = colors.success, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { if (allForClass.isNotEmpty()) doneCount.toFloat() / allForClass.size else 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = colors.success,
                            trackColor = colors.elevated
                        )
                    }
                }

                val daysLeft = StudyRepository.getDaysUntilExam()
                val remainingChapters = (allForClass.size - doneCount).coerceAtLeast(0)
                Spacer(modifier = Modifier.height(10.dp))
                SaasCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (daysLeft != null) "Board Exam in $daysLeft Days" else "Set Board Exam Date",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = colors.primary
                            )
                            Text(
                                text = if (daysLeft != null && daysLeft > 0 && remainingChapters > 0) {
                                    val perDay = kotlin.math.ceil(remainingChapters.toDouble() / daysLeft.toDouble()).toInt().coerceAtLeast(1)
                                    val paceText = if (remainingChapters <= daysLeft) {
                                        "1 chapter every ${(daysLeft / remainingChapters).coerceAtLeast(1)} day(s)"
                                    } else {
                                        "$perDay chapters/day"
                                    }
                                    "Smart Pace: $paceText • $remainingChapters chapters left"
                                } else {
                                    "Target Date: ${StudyRepository.examDateIso}"
                                },
                                fontSize = 11.sp,
                                color = colors.textSecondary
                            )
                        }
                        TextButton(onClick = {
                            examDateInput = StudyRepository.examDateIso
                            showExamDateDialog = true
                        }) {
                            Text("Edit", color = colors.accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = syllabusQuery,
                    onValueChange = { syllabusQuery = it },
                    placeholder = { Text("Search chapter, topic, or subject...", fontSize = 12.sp) },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                groupedChapters.forEach { (subject, chList) ->
                    val subjDone = chList.count { StudyRepository.completedChapterIds.contains(it.id) }
                    val isExpanded = expandedSubjects[subject] ?: false

                    SaasCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedSubjects[subject] = !isExpanded },
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(subject, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = colors.primary)
                                    Text("$subjDone of ${chList.size} chapters completed", fontSize = 11.sp, color = colors.textSecondary)
                                }
                                Icon(
                                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "Expand",
                                    tint = colors.textSecondary
                                )
                            }

                            AnimatedVisibility(visible = isExpanded) {
                                Column(modifier = Modifier.padding(top = 10.dp)) {
                                    chList.forEach { ch ->
                                        val isDone = StudyRepository.completedChapterIds.contains(ch.id)
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (isDone) colors.success.copy(alpha = 0.08f) else colors.bg,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                IconButton(onClick = {
                                                    StudyRepository.activeStudyChapter = ch.chapterName
                                                    if (isDone) StudyRepository.completedChapterIds.remove(ch.id)
                                                    else {
                                                        StudyRepository.completedChapterIds.add(ch.id)
                                                        StudyRepository.focusXp += 30
                                                        FeedbackHelper.success(context, playChime = false)
                                                    }
                                                    StudyPrefs.saveStats(context)
                                                }) {
                                                    Icon(
                                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                                        contentDescription = null,
                                                        tint = if (isDone) colors.success else colors.textSecondary
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(ch.chapterName, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 13.sp)
                                                    Text(ch.weightageNote, fontSize = 11.sp, color = colors.textSecondary)
                                                }
                                                IconButton(
                                                    onClick = {
                                                        FeedbackHelper.tick(context)
                                                        videoSearchChapter = ch
                                                    },
                                                    modifier = Modifier.size(34.dp)
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = R.drawable.ic_video_search),
                                                        contentDescription = "Search Videos",
                                                        tint = colors.primary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                TextButton(
                                                    onClick = {
                                                        val nextId = (StudyRepository.studyTasks.maxOfOrNull { it.id } ?: 0) + 1
                                                        StudyRepository.studyTasks.add(StudyTask(nextId, ch.chapterName, ch.subject, 45))
                                                        StudyPrefs.saveStats(context)
                                                        activeSubTab = 2
                                                    },
                                                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                                ) {
                                                    Text("+Target", color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                val allClassChapters = remember(StudyRepository.selectedClass, StudyRepository.selectedBoard) {
                    SyllabusCatalog.chapters.filter {
                        it.className == StudyRepository.selectedClass &&
                            (it.board == "BOTH" || it.board == StudyRepository.selectedBoard)
                    }
                }
                val subjectOptions = remember(allClassChapters) {
                    allClassChapters.map { it.subject }.distinct()
                }
                val activeSubject = if (subjectOptions.contains(StudyRepository.focusTargetSubject)) {
                    StudyRepository.focusTargetSubject
                } else {
                    subjectOptions.firstOrNull() ?: StudyRepository.focusTargetSubject
                }
                val roadmapChapters = remember(allClassChapters, StudyRepository.isSingleSubjectMode, activeSubject) {
                    if (StudyRepository.isSingleSubjectMode) allClassChapters.filter { it.subject == activeSubject }
                    else allClassChapters
                }
                val daysLeft = (StudyRepository.getDaysUntilExam() ?: 30).coerceAtLeast(1)
                val roadmapItems = remember(
                    roadmapChapters,
                    StudyRepository.completedChapterIds.size,
                    daysLeft
                ) {
                    RoadmapPlanner.buildRoadmap(
                        chapters = roadmapChapters,
                        completedIds = StudyRepository.completedChapterIds.toSet(),
                        totalDaysLeft = daysLeft
                    )
                }

                SaasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Exam Preparation Mode", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = colors.textPrimary)
                                Text(
                                    if (StudyRepository.isSingleSubjectMode) "Compartment / Improvement focus on 1 subject"
                                    else "Full board syllabus roadmap",
                                    fontSize = 11.sp,
                                    color = colors.textSecondary
                                )
                            }
                            TextButton(onClick = {
                                examDateInput = StudyRepository.examDateIso
                                showExamDateDialog = true
                            }) {
                                Text("$daysLeft days • Edit", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (!StudyRepository.isSingleSubjectMode) colors.primary else colors.elevated,
                                modifier = Modifier.weight(1f).clickable {
                                    StudyRepository.isSingleSubjectMode = false
                                    StudyPrefs.saveStats(context)
                                    FeedbackHelper.tick(context)
                                }
                            ) {
                                Text(
                                    "All Subjects",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!StudyRepository.isSingleSubjectMode) Color.White else colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (StudyRepository.isSingleSubjectMode) colors.primary else colors.elevated,
                                modifier = Modifier.weight(1f).clickable {
                                    StudyRepository.isSingleSubjectMode = true
                                    StudyRepository.focusTargetSubject = activeSubject
                                    StudyRepository.activeFocusSubject = activeSubject
                                    StudyPrefs.saveStats(context)
                                    FeedbackHelper.tick(context)
                                }
                            ) {
                                Text(
                                    "Single Subject",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (StudyRepository.isSingleSubjectMode) Color.White else colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }

                        if (StudyRepository.isSingleSubjectMode) {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                subjectOptions.forEach { subj ->
                                    FilterChip(
                                        selected = activeSubject == subj,
                                        onClick = {
                                            StudyRepository.focusTargetSubject = subj
                                            StudyRepository.activeFocusSubject = subj
                                            StudyPrefs.saveStats(context)
                                            FeedbackHelper.tick(context)
                                        },
                                        label = { Text(subj, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                SectionLabel(
                    if (StudyRepository.isSingleSubjectMode) "$activeSubject Smart Roadmap"
                    else "Complete Smart Roadmap"
                )
                Spacer(modifier = Modifier.height(8.dp))

                roadmapItems.forEach { item ->
                    val ch = item.chapter
                    val badgeColor = when {
                        item.isDone -> colors.success
                        item.isRevisionBlock -> colors.warning
                        item.isCurrent -> colors.primary
                        else -> colors.elevated
                    }
                    val badgeTextColor = if (item.isDone || item.isRevisionBlock || item.isCurrent) Color.White else colors.textPrimary

                    SaasCard(
                        cornerRadius = 14.dp,
                        containerColor = if (item.isCurrent) colors.primary.copy(alpha = 0.06f) else colors.card,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Surface(shape = RoundedCornerShape(8.dp), color = badgeColor) {
                                        Text(
                                            text = if (item.isDone) "✓" else if (item.isRevisionBlock) "REV" else "#${item.order}",
                                            color = badgeTextColor,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = ch.chapterName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary
                                    )
                                }
                                if (!item.isDone) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.elevated
                                    ) {
                                        Text(
                                            text = "${item.startDateLabel} – ${item.endDateLabel}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.accent,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(item.phaseLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.primary)
                            if (!item.isDone && !item.isRevisionBlock) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${item.allocatedDays} day(s) • ${ch.subject}",
                                        fontSize = 10.sp,
                                        color = colors.textSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                FeedbackHelper.tick(context)
                                                videoSearchChapter = ch
                                            },
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_video_search),
                                                contentDescription = "Find Lecture",
                                                tint = colors.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                StudyRepository.completedChapterIds.add(ch.id)
                                                StudyRepository.focusXp += 30
                                                StudyPrefs.saveStats(context)
                                                FeedbackHelper.success(context, playChime = false)
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("Mark Done", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.success)
                                        }
                                        TextButton(
                                            onClick = {
                                                val nextId = (StudyRepository.studyTasks.maxOfOrNull { it.id } ?: 0) + 1
                                                StudyRepository.studyTasks.add(StudyTask(nextId, ch.chapterName, ch.subject, 60))
                                                StudyPrefs.saveStats(context)
                                                FeedbackHelper.tick(context)
                                                activeSubTab = 2
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text("+Today", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                SaasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Daily Study Target", fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(60, 120, 180, 240).forEach { goal ->
                                val active = StudyRepository.dailyGoalMinutes == goal
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (active) colors.primary else colors.elevated,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable {
                                            StudyRepository.dailyGoalMinutes = goal
                                            StudyPrefs.saveStats(context)
                                        }
                                ) {
                                    Text(
                                        text = "${goal / 60}h",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (active) Color.White else colors.textPrimary,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.subtleDivider)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("4x Daily Smart Reminders", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                                Text("9:00 AM, 1:30 PM, 5:30 PM, 9:00 PM when goal is pending", fontSize = 11.sp, color = colors.textSecondary)
                            }
                            Switch(
                                checked = StudyRepository.remindersEnabled,
                                onCheckedChange = { enabled ->
                                    StudyRepository.remindersEnabled = enabled
                                    StudyPrefs.saveStats(context)
                                    if (enabled) StudyReminderReceiver.scheduleDailyReminders(context)
                                    else StudyReminderReceiver.cancelDailyReminders(context)
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        FilledTonalButton(
                            onClick = { StudyReminderReceiver.sendTestReminder(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Send Test Reminder", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SectionLabel("Today's Checklist")
                    FilledTonalButton(onClick = { showAddDialog = true }, shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = colors.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Task", color = colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (StudyRepository.studyTasks.isEmpty()) {
                    SaasCard(cornerRadius = 14.dp, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Tap '+Target' on any chapter in Syllabus or '+ Add Task' to plan today's study checklist.",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    StudyRepository.studyTasks.forEachIndexed { index, task ->
                        SaasCard(
                            cornerRadius = 14.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    val nowDone = !task.isDone
                                    StudyRepository.studyTasks[index] = task.copy(isDone = nowDone)
                                    if (nowDone) StudyRepository.focusXp += 20
                                    StudyPrefs.saveStats(context)
                                }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = null,
                                    tint = if (task.isDone) colors.success else colors.textSecondary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = task.title,
                                        color = if (task.isDone) colors.textSecondary else colors.textPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    Text("${task.subject} • ${task.targetMinutes} min", fontSize = 11.sp, color = colors.accent)
                                }
                                IconButton(onClick = {
                                    StudyRepository.studyTasks.removeAt(index)
                                    StudyPrefs.saveStats(context)
                                }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val rankInfo = StudyRepository.getXpRankInfo()
                SaasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Level ${rankInfo.level} • ${rankInfo.rankTitle}", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
                            Text("${StudyRepository.focusXp} / ${rankInfo.nextLevelXp} XP", color = colors.primary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { rankInfo.progressToNext },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = colors.primary,
                            trackColor = colors.elevated
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricPill(
                        icon = Icons.Rounded.Timer,
                        value = "${StudyRepository.todayMinutesStudied}m",
                        label = "Studied Today",
                        tint = colors.success,
                        modifier = Modifier.weight(1f)
                    )
                    MetricPill(
                        icon = Icons.Rounded.Security,
                        value = "${StudyRepository.pickupsBlocked}",
                        label = "Shield Blocks",
                        tint = colors.danger,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                SaasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Weekly Focus Minutes", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        val maxMins = StudyRepository.weeklyMinutes.maxOf { it.second }.coerceAtLeast(30)
                        Canvas(modifier = Modifier.fillMaxWidth().height(100.dp)) {
                            val barCount = StudyRepository.weeklyMinutes.size
                            val space = size.width / barCount
                            val barWidth = space * 0.48f
                            StudyRepository.weeklyMinutes.forEachIndexed { idx, (_, mins) ->
                                val ratio = mins.toFloat() / maxMins.toFloat()
                                val barH = (size.height * ratio).coerceAtLeast(6f)
                                val x = idx * space + (space - barWidth) / 2f
                                drawRoundRect(
                                    color = if (mins > 0) colors.primary else colors.elevated,
                                    topLeft = Offset(x, size.height - barH),
                                    size = Size(barWidth, barH),
                                    cornerRadius = CornerRadius(10f, 10f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            StudyRepository.weeklyMinutes.forEach { (day, mins) ->
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("${mins}m", fontSize = 10.sp, color = colors.accent, fontWeight = FontWeight.SemiBold)
                                    Text(day, fontSize = 11.sp, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }

                if (StudyRepository.subjectMinutes.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    SaasCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Focus Time by Subject", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
                            Spacer(modifier = Modifier.height(10.dp))
                            val totalSubjMins = StudyRepository.subjectMinutes.values.sum().coerceAtLeast(1)
                            StudyRepository.subjectMinutes.entries.sortedByDescending { it.value }.forEach { (subj, mins) ->
                                val ratio = (mins.toFloat() / totalSubjMins.toFloat()).coerceIn(0f, 1f)
                                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(subj, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                        Text("${mins}m", fontSize = 12.sp, color = colors.accent, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                                        color = colors.accent,
                                        trackColor = colors.elevated
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
                FilledTonalButton(
                    onClick = {
                        val summary = buildString {
                            appendLine("ApexStudy Progress Report (${StudyRepository.selectedClass} • ${StudyRepository.selectedBoard})")
                            appendLine("Streak: ${StudyRepository.streakDays} days | Level ${rankInfo.level} (${rankInfo.rankTitle})")
                            appendLine("Today: ${StudyRepository.todayMinutesStudied} / ${StudyRepository.dailyGoalMinutes} min")
                            appendLine("Focus XP: ${StudyRepository.focusXp} | Distractions Blocked: ${StudyRepository.pickupsBlocked}")
                            appendLine("Chapters Completed: ${StudyRepository.completedChapterIds.size}")
                            append("Powered by ApexStudy — Ka17aan Apps")
                        }
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share Study Report"))
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Study Report", color = colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
