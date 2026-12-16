package com.ka17aan.youstudy.ui.screens
import java.util.Locale

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.audio.AmbientAudioEngine
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.TimerMode
import com.ka17aan.youstudy.service.FocusTimerService
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun FocusTimerScreen(onOpenSetup: () -> Unit, onOpenBlocker: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var showMindfulPauseDialog by remember { mutableStateOf(false) }

    val isRunning = StudyRepository.isSessionActive
    val mode = StudyRepository.timerMode

    val displaySeconds = if (mode == TimerMode.STOPWATCH) StudyRepository.elapsedSeconds else StudyRepository.remainingSeconds
    val progress = when (mode) {
        TimerMode.STOPWATCH -> ((StudyRepository.elapsedSeconds % 3600) / 3600f)
        else -> if (StudyRepository.totalSeconds > 0) StudyRepository.remainingSeconds.toFloat() / StudyRepository.totalSeconds.toFloat() else 0f
    }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 300, easing = FastOutSlowInEasing),
        label = "timer_progress"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "breathing")
    val breathScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRunning) 1.02f else 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breath_scale"
    )

    val mins = displaySeconds / 60
    val secs = displaySeconds % 60
    val timeText = String.format(Locale.US, "%02d:%02d", mins, secs)

    if (showMindfulPauseDialog) {
        AlertDialog(
            onDismissRequest = { showMindfulPauseDialog = false },
            containerColor = colors.card,
            title = { Text("Mindful Pause", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Kya aap apna focus session beech me rokna chahte hain?", color = colors.textSecondary, fontSize = 14.sp) },
            confirmButton = {
                TextButton(onClick = { showMindfulPauseDialog = false }) {
                    Text("Keep Studying", color = colors.success, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    FocusTimerService.stop(context)
                    StudyRepository.sessionEndTimeMillis = 0L
                    showMindfulPauseDialog = false
                }) {
                    Text("Pause Anyway", color = colors.danger)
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_you_study_logo),
                    contentDescription = "You Study Logo",
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("You Study", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text(
                        text = "${StudyRepository.selectedClass} • ${StudyRepository.selectedBoard}",
                        fontSize = 11.sp,
                        color = colors.accent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { onOpenSetup() }
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = onOpenBlocker, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Shield, contentDescription = "Blocker", tint = colors.primary, modifier = Modifier.size(18.dp))
                }
                // Minimal Small Custom Theme Icon Button
                IconButton(
                    onClick = {
                        StudyRepository.isDarkTheme = !StudyRepository.isDarkTheme
                        StudyPrefs.saveStats(context)
                    },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_theme_minimal),
                        contentDescription = "Theme",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(shape = RoundedCornerShape(16.dp), color = colors.elevated, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(4.dp)) {
                TimerMode.entries.forEach { item ->
                    val active = mode == item
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (active) colors.card else colors.elevated,
                        shadowElevation = if (active) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable(enabled = !isRunning) {
                                StudyRepository.timerMode = item
                                if (item == TimerMode.DEEP_FLOW) StudyRepository.resetTimerDuration(50)
                                if (item == TimerMode.POMODORO) StudyRepository.resetTimerDuration(25)
                            }
                    ) {
                        Text(
                            text = item.label,
                            fontSize = 12.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) colors.primary else colors.textSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(220.dp)
                .scale(breathScale)
        ) {
            Canvas(modifier = Modifier.size(200.dp)) {
                drawArc(
                    color = colors.elevated,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
                drawArc(
                    brush = Brush.sweepGradient(colors = listOf(colors.primary, colors.success, colors.accent, colors.primary)),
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
                    color = if (isRunning) colors.success else colors.textSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = timeText, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                AnimatedVisibility(visible = StudyRepository.isStrictMode) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.accent, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Strict Lock", fontSize = 12.sp, color = colors.accent)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (mode != TimerMode.STOPWATCH) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(15, 25, 50, 90).forEach { minutes ->
                    val selected = StudyRepository.selectedMinutes == minutes
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.primary else colors.card,
                        shadowElevation = if (selected) 2.dp else 0.dp,
                        modifier = Modifier.clickable(enabled = !isRunning) {
                            StudyRepository.resetTimerDuration(minutes)
                        }
                    ) {
                        Text(
                            text = "${minutes}m",
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                            color = if (selected) Color.White else colors.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    if (!isRunning) FocusTimerService.start(context)
                    else if (!StudyRepository.isStrictMode) showMindfulPauseDialog = true
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (isRunning) colors.danger else colors.primary),
                modifier = Modifier
                    .height(50.dp)
                    .weight(1f)
            ) {
                Icon(
                    imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    tint = Color.White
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
                    color = Color.White
                )
            }

            if (!isRunning) {
                FilledTonalIconButton(
                    onClick = { StudyRepository.resetTimerDuration(StudyRepository.selectedMinutes) },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = colors.card),
                    modifier = Modifier.size(50.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Reset", tint = colors.textPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = colors.card),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Today's Study Goal", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    Text(
                        "${StudyRepository.todayMinutesStudied} / ${StudyRepository.dailyGoalMinutes} min • ${StudyRepository.focusXp} XP",
                        color = colors.success,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { (StudyRepository.todayMinutesStudied.toFloat() / StudyRepository.dailyGoalMinutes.toFloat()).coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = colors.success,
                    trackColor = colors.elevated
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = colors.subtleDivider)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Strict Mode Lock", fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 14.sp)
                        Text("Exit block during active session", fontSize = 12.sp, color = colors.textSecondary)
                    }
                    Switch(
                        checked = StudyRepository.isStrictMode,
                        onCheckedChange = {
                            if (!isRunning) {
                                StudyRepository.isStrictMode = it
                                StudyPrefs.saveStats(context)
                            }
                        }
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.elevated)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Auto-Arrange Screenshots", fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 14.sp)
                        Text("Chapter: ${StudyRepository.activeStudyChapter}", fontSize = 11.sp, color = colors.accent)
                    }
                    Switch(
                        checked = StudyRepository.autoArrangeScreenshots,
                        onCheckedChange = {
                            StudyRepository.autoArrangeScreenshots = it
                            StudyPrefs.saveStats(context)
                        }
                    )
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = colors.subtleDivider)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (StudyRepository.isAudioPlaying) Icons.Rounded.VolumeUp else Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = colors.accent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Studio Audio: ${StudyRepository.selectedSound}", color = colors.textPrimary, fontSize = 13.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            val sounds = listOf("Silent", "Soft Rain", "Warm Fireplace", "40Hz Focus Pad", "Brown Noise")
                            val next = (sounds.indexOf(StudyRepository.selectedSound) + 1) % sounds.size
                            val picked = sounds[next]
                            StudyRepository.selectedSound = picked
                            if (picked == "Silent") {
                                AmbientAudioEngine.stop()
                                StudyRepository.isAudioPlaying = false
                            } else {
                                AmbientAudioEngine.start(picked)
                                StudyRepository.isAudioPlaying = true
                            }
                        }) {
                            Text("Switch", color = colors.accent)
                        }
                        if (StudyRepository.selectedSound != "Silent") {
                            TextButton(onClick = {
                                if (StudyRepository.isAudioPlaying) {
                                    AmbientAudioEngine.stop()
                                    StudyRepository.isAudioPlaying = false
                                } else {
                                    AmbientAudioEngine.start(StudyRepository.selectedSound)
                                    StudyRepository.isAudioPlaying = true
                                }
                            }) {
                                Text(if (StudyRepository.isAudioPlaying) "Mute" else "Play", color = colors.success)
                            }
                        }
                    }
                }
            }
        }
    }
}
