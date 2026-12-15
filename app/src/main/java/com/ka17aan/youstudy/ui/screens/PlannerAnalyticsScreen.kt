package com.ka17aan.youstudy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.StudyTask
import com.ka17aan.youstudy.ui.theme.*

@Composable
fun PlannerAnalyticsScreen() {
    var newTaskTitle by remember { mutableStateOf("") }
    var newTaskSubject by remember { mutableStateOf("General") }
    var showAddDialog by remember { mutableStateOf(false) }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = CardSurface,
            title = { Text("Add Study Target", color = IvoryTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTaskTitle,
                        onValueChange = { newTaskTitle = it },
                        label = { Text("Topic / Chapter") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newTaskSubject,
                        onValueChange = { newTaskSubject = it },
                        label = { Text("Subject") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (newTaskTitle.isNotBlank()) {
                        val nextId = (StudyRepository.studyTasks.maxOfOrNull { it.id } ?: 0) + 1
                        StudyRepository.studyTasks.add(
                            StudyTask(nextId, newTaskTitle.trim(), newTaskSubject.trim().ifBlank { "Study" }, 45)
                        )
                        newTaskTitle = ""
                        showAddDialog = false
                    }
                }) {
                    Text("Add Task", color = WarmGoldAccent, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel", color = MutedTextSecondary)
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
        Text("Planner & Analytics", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
        Text("Syllabus targets aur weekly focus insights", fontSize = 12.sp, color = MutedTextSecondary)

        Spacer(modifier = Modifier.height(16.dp))

        // KPI Row
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Focus Score", fontSize = 11.sp, color = MutedTextSecondary)
                    Text("${StudyRepository.focusQualityScore}%", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MutedSageSuccess)
                }
            }
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Pickups Blocked", fontSize = 11.sp, color = MutedTextSecondary)
                    Text("${StudyRepository.pickupsBlocked}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = WarmGoldAccent)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Weekly Focus Bar Chart
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Weekly Focus Hours", fontWeight = FontWeight.Bold, color = IvoryTextPrimary, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(14.dp))
                val maxHours = StudyRepository.weeklyHours.maxOf { it.second }.coerceAtLeast(1f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val barCount = StudyRepository.weeklyHours.size
                    val space = size.width / barCount
                    val barWidth = space * 0.48f
                    StudyRepository.weeklyHours.forEachIndexed { idx, (_, hrs) ->
                        val ratio = hrs / maxHours
                        val barH = size.height * ratio
                        val x = idx * space + (space - barWidth) / 2f
                        drawRoundRect(
                            color = if (hrs >= 4f) MutedSageSuccess else SlateBluePrimary,
                            topLeft = Offset(x, size.height - barH),
                            size = Size(barWidth, barH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    StudyRepository.weeklyHours.forEach { (day, hrs) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${hrs}h", fontSize = 10.sp, color = WarmGoldAccent)
                            Text(day, fontSize = 11.sp, color = MutedTextSecondary)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Daily Study Tasks Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Daily Syllabus Targets", fontWeight = FontWeight.Bold, color = IvoryTextPrimary, fontSize = 16.sp)
            FilledTonalButton(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(containerColor = ElevatedSurface)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add", tint = WarmGoldAccent, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add", color = IvoryTextPrimary, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        StudyRepository.studyTasks.forEachIndexed { index, task ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable {
                        StudyRepository.studyTasks[index] = task.copy(isDone = !task.isDone)
                        if (!task.isDone) StudyRepository.focusXp += 20
                    }
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (task.isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (task.isDone) MutedSageSuccess else MutedTextSecondary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = task.title,
                            color = if (task.isDone) MutedTextSecondary else IvoryTextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (task.isDone) TextDecoration.LineThrough else TextDecoration.None
                        )
                        Text("${task.subject} • ${task.targetMinutes} min", fontSize = 11.sp, color = WarmGoldAccent)
                    }
                }
            }
        }
    }
}
