package com.ka17aan.youstudy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.data.*
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun PlannerAnalyticsScreen() {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var activeSubTab by remember { mutableIntStateOf(0) } // 0 = Syllabus, 1 = Daily Target, 2 = Analytics
    var selectedSubject by remember { mutableStateOf("All") }

    var newTaskTitle by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }

    val classChapters = remember(StudyRepository.selectedClass, StudyRepository.selectedBoard) {
        SyllabusCatalog.chapters.filter {
            it.className == StudyRepository.selectedClass &&
                (it.board == "BOTH" || it.board == StudyRepository.selectedBoard)
        }
    }
    val subjects = remember(classChapters) { listOf("All") + classChapters.map { it.subject }.distinct() }
    val filteredChapters = remember(classChapters, selectedSubject) {
        if (selectedSubject == "All") classChapters else classChapters.filter { it.subject == selectedSubject }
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
                        StudyRepository.studyTasks.add(
                            StudyTask(nextId, newTaskTitle.trim(), StudyRepository.selectedClass, 45)
                        )
                        newTaskTitle = ""
                        showAddDialog = false
                    }
                }) {
                    Text("Add", color = colors.accent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Syllabus & Planner", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
        Text("${StudyRepository.selectedClass} • ${StudyRepository.selectedBoard} Latest Pattern", fontSize = 12.sp, color = colors.accent)

        Spacer(modifier = Modifier.height(14.dp))

        // Class & Board Quick Switcher
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StudyRepository.availableClasses.forEach { cls ->
                val active = StudyRepository.selectedClass == cls
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) colors.primary else colors.card,
                    border = BorderStroke(1.dp, if (active) colors.accent else colors.border),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            StudyRepository.selectedClass = cls
                            selectedSubject = "All"
                            StudyPrefs.saveStats(context)
                        }
                ) {
                    Text(
                        text = cls,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) colors.bg else colors.textPrimary,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            StudyRepository.availableBoards.forEach { brd ->
                val active = StudyRepository.selectedBoard == brd
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) colors.elevated else colors.card,
                    border = BorderStroke(1.dp, if (active) colors.accent else colors.border),
                    modifier = Modifier
                        .weight(1f)
                        .clickable {
                            StudyRepository.selectedBoard = brd
                            selectedSubject = "All"
                            StudyPrefs.saveStats(context)
                        }
                ) {
                    Text(
                        text = brd,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (active) colors.accent else colors.textSecondary,
                        modifier = Modifier.padding(vertical = 7.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 3 Sub-tabs
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("Syllabus", "Daily Target", "Analytics").forEachIndexed { idx, title ->
                val active = activeSubTab == idx
                Button(
                    onClick = { activeSubTab = idx },
                    colors = ButtonDefaults.buttonColors(containerColor = if (active) colors.primary else colors.card),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(title, color = if (active) colors.bg else colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (activeSubTab) {
            0 -> {
                val doneCount = classChapters.count { StudyRepository.completedChapterIds.contains(it.id) }
                val pct = if (classChapters.isNotEmpty()) (doneCount * 100) / classChapters.size else 0

                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.card),
                    border = BorderStroke(1.dp, colors.border),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Syllabus Progress", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 13.sp)
                            Text("$doneCount / ${classChapters.size} Chapters ($pct%)", color = colors.success, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { if (classChapters.isNotEmpty()) doneCount.toFloat() / classChapters.size else 0f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = colors.success,
                            trackColor = colors.elevated
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    subjects.forEach { subj ->
                        val active = selectedSubject == subj
                        FilterChip(
                            selected = active,
                            onClick = { selectedSubject = subj },
                            label = { Text(subj, fontSize = 12.sp) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                filteredChapters.forEach { ch ->
                    val isDone = StudyRepository.completedChapterIds.contains(ch.id)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colors.card),
                        border = BorderStroke(1.dp, if (isDone) colors.success else colors.border),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = {
                                if (isDone) {
                                    StudyRepository.completedChapterIds.remove(ch.id)
                                } else {
                                    StudyRepository.completedChapterIds.add(ch.id)
                                    StudyRepository.focusXp += 30
                                }
                                StudyPrefs.saveStats(context)
                            }) {
                                Icon(
                                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                                    contentDescription = "Complete Chapter",
                                    tint = if (isDone) colors.success else colors.textSecondary
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ch.chapterName, fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                                Text("${ch.subject} • ${ch.weightageNote}", fontSize = 11.sp, color = colors.textSecondary)
                            }
                            TextButton(onClick = {
                                val nextId = (StudyRepository.studyTasks.maxOfOrNull { it.id } ?: 0) + 1
                                StudyRepository.studyTasks.add(StudyTask(nextId, ch.chapterName, ch.subject, 45))
                                activeSubTab = 1
                            }) {
                                Text("+Target", color = colors.accent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            1 -> {
                // Daily Goal + 4x Daily Reminders Card
                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.card),
                    border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Daily Study Target (Minutes)", fontWeight = FontWeight.Bold, color = colors.textPrimary)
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
                                        color = if (active) colors.bg else colors.textPrimary,
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                }
                            }
                        }

                        HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.border)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("4x Daily Smart Reminders", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                                Text("9:00 AM, 1:30 PM, 5:30 PM, 9:00 PM (jab tak target poora na ho)", fontSize = 11.sp, color = colors.textSecondary)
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
                        OutlinedButton(
                            onClick = { StudyReminderReceiver.sendTestReminder(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Test Reminder Notification Now", color = colors.textPrimary, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Today's Checklist", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 16.sp)
                    FilledTonalButton(
                        onClick = { showAddDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = colors.elevated)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = colors.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", color = colors.textPrimary, fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (StudyRepository.studyTasks.isEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colors.card),
                        border = BorderStroke(1.dp, colors.border),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Syllabus tab se '+Target' dabayein ya '+ Add' se aaj ka task banayein.",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    StudyRepository.studyTasks.forEachIndexed { index, task ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = colors.card),
                            border = BorderStroke(1.dp, colors.border),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    StudyRepository.studyTasks[index] = task.copy(isDone = !task.isDone)
                                    if (!task.isDone) {
                                        StudyRepository.focusXp += 20
                                        StudyPrefs.saveStats(context)
                                    }
                                }
                        ) {
                            Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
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
                            }
                        }
                    }
                }
            }

            else -> {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colors.card),
                        border = BorderStroke(1.dp, colors.border),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Minutes Today", fontSize = 11.sp, color = colors.textSecondary)
                            Text("${StudyRepository.todayMinutesStudied}m", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = colors.success)
                        }
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = colors.card),
                        border = BorderStroke(1.dp, colors.border),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Distractions Blocked", fontSize = 11.sp, color = colors.textSecondary)
                            Text("${StudyRepository.pickupsBlocked}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = colors.accent)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(containerColor = colors.card),
                    border = BorderStroke(1.dp, colors.border),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Weekly Focus Minutes (Real Data)", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
                        Spacer(modifier = Modifier.height(14.dp))
                        val maxMins = StudyRepository.weeklyMinutes.maxOf { it.second }.coerceAtLeast(30)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                        ) {
                            val barCount = StudyRepository.weeklyMinutes.size
                            val space = size.width / barCount
                            val barWidth = space * 0.48f
                            StudyRepository.weeklyMinutes.forEachIndexed { idx, (_, mins) ->
                                val ratio = mins.toFloat() / maxMins.toFloat()
                                val barH = (size.height * ratio).coerceAtLeast(6f)
                                val x = idx * space + (space - barWidth) / 2f
                                drawRoundRect(
                                    color = if (mins > 0) colors.success else colors.border,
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
                                    Text("${mins}m", fontSize = 10.sp, color = colors.accent)
                                    Text(day, fontSize = 11.sp, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
