package com.ka17aan.youstudy.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.TimerMode
import com.ka17aan.youstudy.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun FocusTimerScreen() {
    var totalSeconds by remember { mutableIntStateOf(StudyRepository.selectedMinutes * 60) }
    var remainingSeconds by remember { mutableIntStateOf(totalSeconds) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var showMindfulPauseDialog by remember { mutableStateOf(false) }

    val isRunning = StudyRepository.isSessionActive
    val mode = StudyRepository.timerMode

    LaunchedEffect(StudyRepository.selectedMinutes, mode) {
        if (!isRunning) {
            totalSeconds = StudyRepository.selectedMinutes * 60
            remainingSeconds = totalSeconds
            elapsedSeconds = 0
        }
    }

    LaunchedEffect(isRunning, mode) {
        while (isRunning) {
            delay(1000L)
            if (mode == TimerMode.STOPWATCH) {
                elapsedSeconds++
            } else if (remainingSeconds > 0) {
                remainingSeconds--
            } else {
                StudyRepository.isSessionActive = false
                StudyRepository.focusXp += 50
                StudyRepository.todayMinutesStudied += StudyRepository.selectedMinutes
            }
        }
    }

    val displaySeconds = if (mode == TimerMode.STOPWATCH) elapsedSeconds else remainingSeconds
    val progress = when (mode) {
        TimerMode.STOPWATCH -> ((elapsedSeconds % 3600) / 3600f)
        else -> if (totalSeconds > 0) remainingSeconds.toFloat() / totalSeconds.toFloat() else 0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "timer_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning) 1.03f else 1.005f,
        animationSpec = infiniteRepeatable(
            animation = tween(2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    val mins = displaySeconds / 60
    val secs = displaySeconds % 60
    val timeText = String.format("%02d:%02d", mins, secs)

    if (showMindfulPauseDialog) {
        AlertDialog(
            onDismissRequest = { showMindfulPauseDialog = false },
            containerColor = CardSurface,
            title = { Text("Mindful Pause", color = IvoryTextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Ek gehri saans lein. Kya aap sach me apna focus session beech me rokna chahte hain?",
                    color = MutedTextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showMindfulPauseDialog = false }) {
                    Text("Keep Studying", color = MutedSageSuccess, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    StudyRepository.isSessionActive = false
                    showMindfulPauseDialog = false
                }) {
                    Text("Pause Anyway", color = SoftTerracotta)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_you_study_logo),
                    contentDescription = "You Study Logo",
                    modifier = Modifier.size(44.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("You Study", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
                    Text("Ka17aan Apps", fontSize = 11.sp, color = WarmGoldAccent, fontWeight = FontWeight.Medium)
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardSurface,
                border = BorderStroke(1.dp, SubtleBorder)
            ) {
                Text(
                    text = "${StudyRepository.streakDays}d Streak • ${StudyRepository.focusXp} XP",
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    fontSize = 12.sp,
                    color = WarmGoldAccent,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Mode Switcher (Pomodoro / Deep Flow / Stopwatch)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(CardSurface)
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            TimerMode.entries.forEach { item ->
                val active = mode == item
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) ElevatedSurface else CharcoalBg.copy(alpha = 0f),
                    modifier = Modifier
                        .weight(1f)
                        .clickable(enabled = !isRunning) {
                            StudyRepository.timerMode = item
                            if (item == TimerMode.DEEP_FLOW) StudyRepository.selectedMinutes = 50
                            if (item == TimerMode.POMODORO) StudyRepository.selectedMinutes = 25
                        }
                ) {
                    Text(
                        text = item.label,
                        fontSize = 12.sp,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) WarmGoldAccent else MutedTextSecondary,
                        modifier = Modifier.padding(vertical = 8.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Calm Circular Progress Timer
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(236.dp)
                .scale(breathScale)
        ) {
            Canvas(modifier = Modifier.size(216.dp)) {
                drawArc(
                    color = SubtleBorder,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(SlateBluePrimary, MutedSageSuccess, WarmGoldAccent, SlateBluePrimary)
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isRunning) "SESSION ACTIVE" else mode.label.uppercase(),
                    fontSize = 11.sp,
                    letterSpacing = 1.4.sp,
                    color = if (isRunning) MutedSageSuccess else MutedTextSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = timeText,
                    fontSize = 46.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = IvoryTextPrimary
                )
                AnimatedVisibility(visible = StudyRepository.isStrictMode) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Strict Mode",
                            tint = WarmGoldAccent,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Strict Lock", fontSize = 12.sp, color = WarmGoldAccent)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        if (mode != TimerMode.STOPWATCH) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(15, 25, 50, 90).forEach { minutes ->
                    val selected = StudyRepository.selectedMinutes == minutes
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) SlateBluePrimary else CardSurface,
                        border = BorderStroke(1.dp, if (selected) WarmGoldAccent else SubtleBorder),
                        modifier = Modifier.clickable(enabled = !isRunning) {
                            StudyRepository.selectedMinutes = minutes
                        }
                    ) {
                        Text(
                            text = "${minutes}m",
                            modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                            color = if (selected) IvoryTextPrimary else MutedTextSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }

        // Controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (!isRunning) {
                        StudyRepository.isSessionActive = true
                    } else if (!StudyRepository.isStrictMode) {
                        showMindfulPauseDialog = true
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isRunning) SoftTerracotta else SlateBluePrimary
                ),
                modifier = Modifier
                    .height(52.dp)
                    .weight(1f)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = IvoryTextPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = when {
                        isRunning && StudyRepository.isStrictMode -> "Strict Locked"
                        isRunning -> "Mindful Pause"
                        else -> "Start Focus Session"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = IvoryTextPrimary
                )
            }

            if (!isRunning) {
                FilledTonalIconButton(
                    onClick = {
                        remainingSeconds = StudyRepository.selectedMinutes * 60
                        elapsedSeconds = 0
                    },
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardSurface)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = IvoryTextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Daily Goal + Ambient Sound + Strict Mode Card
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Today's Study Goal", fontWeight = FontWeight.Bold, color = IvoryTextPrimary, fontSize = 14.sp)
                    Text(
                        "${StudyRepository.todayMinutesStudied} / ${StudyRepository.dailyGoalMinutes} min",
                        color = MutedSageSuccess,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = {
                        (StudyRepository.todayMinutesStudied.toFloat() / StudyRepository.dailyGoalMinutes.toFloat()).coerceIn(0f, 1f)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MutedSageSuccess,
                    trackColor = ElevatedSurface
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = SubtleBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Strict Mode Lock", fontWeight = FontWeight.SemiBold, color = IvoryTextPrimary, fontSize = 14.sp)
                        Text("Exit block during active session", fontSize = 12.sp, color = MutedTextSecondary)
                    }
                    Switch(
                        checked = StudyRepository.isStrictMode,
                        onCheckedChange = { if (!isRunning) StudyRepository.isStrictMode = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = SlateBluePrimary)
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = SubtleBorder)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = WarmGoldAccent)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Ambient: ${StudyRepository.selectedSound}", color = IvoryTextPrimary, fontSize = 14.sp)
                    }
                    TextButton(onClick = {
                        val sounds = listOf("Soft Rain", "Forest Breeze", "Warm Fireplace", "Lo-Fi Study", "Silent")
                        val next = (sounds.indexOf(StudyRepository.selectedSound) + 1) % sounds.size
                        StudyRepository.selectedSound = sounds[next]
                    }) {
                        Text("Switch", color = WarmGoldAccent)
                    }
                }
            }
        }
    }
}
