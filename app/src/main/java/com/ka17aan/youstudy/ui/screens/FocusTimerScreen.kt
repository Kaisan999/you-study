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
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.audio.AmbientAudioEngine
import com.ka17aan.youstudy.audio.FeedbackHelper
import com.ka17aan.youstudy.data.SecurityUtils
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.TimerMode
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.ka17aan.youstudy.service.ApexDeviceAdminReceiver
import com.ka17aan.youstudy.service.FocusTimerService
import com.ka17aan.youstudy.ui.components.MetricPill
import com.ka17aan.youstudy.ui.components.SaasCard
import com.ka17aan.youstudy.ui.components.SegmentedTabBar
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FocusTimerScreen(onOpenSetup: () -> Unit, onOpenBlocker: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var showMindfulPauseDialog by remember { mutableStateOf(false) }
    var showFocusSetupSheet by remember { mutableStateOf(false) }
    var showCustomDurationDialog by remember { mutableStateOf(false) }
    var showUltraFocusExpanded by remember { mutableStateOf(false) }
    var customHours by remember { mutableIntStateOf((StudyRepository.selectedMinutes / 60).coerceIn(0, 6)) }
    var customMins by remember { mutableIntStateOf((StudyRepository.selectedMinutes % 60).coerceIn(0, 55)) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showPinUnlockDialog by remember { mutableStateOf(false) }
    var pinEntry by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf("") }
    var goalInput by remember { mutableStateOf(StudyRepository.dailyGoalMinutes.toString()) }

    val isRunning = StudyRepository.isSessionActive
    val mode = StudyRepository.timerMode
    val rankInfo = StudyRepository.getXpRankInfo()
    val subjects = remember(StudyRepository.selectedClass) { StudyRepository.availableSubjectsForClass() }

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

    val hrs = displaySeconds / 3600
    val mins = (displaySeconds % 3600) / 60
    val secs = displaySeconds % 60
    val timeText = if (hrs > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format(Locale.US, "%02d:%02d", mins, secs)
    }

    if (showCustomDurationDialog) {
        AlertDialog(
            onDismissRequest = { showCustomDurationDialog = false },
            containerColor = colors.card,
            title = { Text("Set Custom Duration", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Hours", fontSize = 11.sp, color = colors.textSecondary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalIconButton(onClick = { if (customHours > 0) customHours-- }, modifier = Modifier.size(34.dp)) {
                                    Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Text("${customHours}h", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                FilledTonalIconButton(onClick = { if (customHours < 6) customHours++ }, modifier = Modifier.size(34.dp)) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Minutes", fontSize = 11.sp, color = colors.textSecondary)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalIconButton(onClick = { customMins = if (customMins >= 5) customMins - 5 else 55 }, modifier = Modifier.size(34.dp)) {
                                    Text("-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Text("${customMins}m", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                                FilledTonalIconButton(onClick = { customMins = if (customMins <= 50) customMins + 5 else 0 }, modifier = Modifier.size(34.dp)) {
                                    Text("+", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                    val total = (customHours * 60 + customMins).coerceAtLeast(5)
                    Text("Selected: ${total / 60}h ${total % 60}m", fontSize = 12.sp, color = colors.success, fontWeight = FontWeight.SemiBold)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val total = (customHours * 60 + customMins).coerceAtLeast(5)
                    StudyRepository.resetTimerDuration(total)
                    StudyPrefs.saveStats(context)
                    showCustomDurationDialog = false
                }) { Text("Confirm", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showCustomDurationDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    if (showFocusSetupSheet && !isRunning) {
        val blockedCount = StudyRepository.blockedApps.count { it.isBlocked }
        val breakOptions = listOf(0 to 0, 1 to 5, 2 to 5, 2 to 10, 3 to 5)
        ModalBottomSheet(
            onDismissRequest = { showFocusSetupSheet = false },
            containerColor = colors.card
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                SegmentedTabBar(
                    tabs = listOf("Pomodoro", "Deep Flow", "Stopwatch"),
                    selectedIndex = when (StudyRepository.timerMode) {
                        TimerMode.POMODORO -> 0
                        TimerMode.DEEP_FLOW -> 1
                        TimerMode.STOPWATCH -> 2
                    },
                    onSelect = { idx ->
                        StudyRepository.timerMode = when (idx) {
                            0 -> TimerMode.POMODORO
                            1 -> TimerMode.DEEP_FLOW
                            else -> TimerMode.STOPWATCH
                        }
                    }
                )

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.elevated,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    customHours = (StudyRepository.selectedMinutes / 60).coerceIn(0, 6)
                                    customMins = (StudyRepository.selectedMinutes % 60).coerceIn(0, 55)
                                    showCustomDurationDialog = true
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Focus time", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val h = StudyRepository.selectedMinutes / 60
                                val m = StudyRepository.selectedMinutes % 60
                                Text(
                                    text = if (h > 0) "${h}h ${m}m" else "$m mins",
                                    fontSize = 13.sp,
                                    color = colors.textSecondary
                                )
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                        HorizontalDivider(color = colors.border, thickness = 0.8.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val curIdx = breakOptions.indexOfFirst { it.first == StudyRepository.focusBreakCount && it.second == StudyRepository.focusBreakMinutes }
                                    val next = breakOptions[(curIdx + 1) % breakOptions.size]
                                    StudyRepository.focusBreakCount = next.first
                                    StudyRepository.focusBreakMinutes = next.second
                                    StudyPrefs.saveStats(context)
                                }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Break", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val brLabel = if (StudyRepository.focusBreakCount == 0) "No break"
                                else "${StudyRepository.focusBreakCount} break${if (StudyRepository.focusBreakCount > 1) "s" else ""} (${StudyRepository.focusBreakMinutes}m)"
                                Text(brLabel, fontSize = 13.sp, color = colors.textSecondary)
                                Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.elevated,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.weight(1f).clickable {
                            showFocusSetupSheet = false
                            onOpenBlocker()
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.success, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("$blockedCount apps", fontSize = 11.sp, color = colors.textSecondary)
                            Text("Blocked apps", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (showUltraFocusExpanded || StudyRepository.youtubeStudyMode || StudyRepository.isStrictMode) colors.warning.copy(alpha = 0.16f) else colors.elevated,
                        border = BorderStroke(1.dp, if (showUltraFocusExpanded || StudyRepository.youtubeStudyMode || StudyRepository.isStrictMode) colors.warning else colors.border),
                        modifier = Modifier.weight(1f).clickable {
                            showUltraFocusExpanded = !showUltraFocusExpanded
                        }
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = colors.warning, modifier = Modifier.size(20.dp))
                                Text("FREE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = colors.success)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Ultra focus", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                            Text(if (showUltraFocusExpanded) "Hide settings" else "Tap to configure", fontSize = 10.sp, color = colors.textSecondary)
                        }
                    }
                }

                AnimatedVisibility(visible = showUltraFocusExpanded) {
                    Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ultra Focus Settings", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)

                        Surface(shape = RoundedCornerShape(16.dp), color = colors.elevated, border = BorderStroke(1.dp, colors.border)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = if (StudyRepository.isStrictMode) colors.textPrimary else colors.textSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Strict mode", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                    Text("You cannot quit till timer ends", fontSize = 11.sp, color = colors.textSecondary)
                                }
                                Switch(checked = StudyRepository.isStrictMode, onCheckedChange = {
                                    StudyRepository.isStrictMode = it
                                    StudyPrefs.saveStats(context)
                                })
                            }
                        }

                        Surface(shape = RoundedCornerShape(16.dp), color = colors.elevated, border = BorderStroke(1.dp, colors.border)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    tint = if (StudyRepository.youtubeStudyMode) colors.textPrimary else colors.textSecondary,
                                    modifier = Modifier.size(26.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("YouTube Study Mode", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = colors.card,
                                        border = BorderStroke(1.dp, colors.border)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Favorite,
                                                contentDescription = null,
                                                tint = Color(0xFFD95B7A),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Students' favorite feature",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }
                                }
                                Switch(checked = StudyRepository.youtubeStudyMode, onCheckedChange = {
                                    StudyRepository.youtubeStudyMode = it
                                    StudyPrefs.saveStats(context)
                                })
                            }
                        }

                        Surface(shape = RoundedCornerShape(16.dp), color = colors.elevated, border = BorderStroke(1.dp, colors.border)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    tint = if (StudyRepository.uninstallProtectionEnabled) colors.textPrimary else colors.textSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Uninstall Protection", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                    Text("Cannot uninstall ApexStudy app", fontSize = 11.sp, color = colors.textSecondary)
                                }
                                Switch(checked = StudyRepository.uninstallProtectionEnabled, onCheckedChange = { enable ->
                                    val dpm = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
                                    val adminComponent = ComponentName(context, ApexDeviceAdminReceiver::class.java)
                                    if (enable) {
                                        try {
                                            val adminIntent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                                                putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                                                putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Blocks uninstalling ApexStudy during Strict Mode and active focus sessions.")
                                            }
                                            context.startActivity(adminIntent)
                                        } catch (_: Exception) {}
                                        StudyRepository.uninstallProtectionEnabled = true
                                    } else {
                                        try { dpm?.removeActiveAdmin(adminComponent) } catch (_: Exception) {}
                                        StudyRepository.uninstallProtectionEnabled = false
                                    }
                                    StudyPrefs.saveStats(context)
                                })
                            }
                        }

                        Surface(shape = RoundedCornerShape(16.dp), color = colors.elevated, border = BorderStroke(1.dp, colors.border)) {
                            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Home,
                                    contentDescription = null,
                                    tint = if (StudyRepository.blockHomeScreenDuringFocus) colors.textPrimary else colors.textSecondary,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Block home screen", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                    Text("Keep focus screen locked in view", fontSize = 11.sp, color = colors.textSecondary)
                                }
                                Switch(checked = StudyRepository.blockHomeScreenDuringFocus, onCheckedChange = {
                                    StudyRepository.blockHomeScreenDuringFocus = it
                                    StudyPrefs.saveStats(context)
                                })
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        showFocusSetupSheet = false
                        FeedbackHelper.success(context, playChime = false)
                        FocusTimerService.start(context)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.textPrimary, contentColor = colors.card),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Text("Start Focus Now", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showMindfulPauseDialog) {
        AlertDialog(
            onDismissRequest = { showMindfulPauseDialog = false },
            containerColor = colors.card,
            title = { Text("Mindful Pause", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to pause your active focus session?", color = colors.textSecondary, fontSize = 14.sp) },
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
                    Text("Pause Session", color = colors.danger)
                }
            }
        )
    }

    if (showPinUnlockDialog) {
        AlertDialog(
            onDismissRequest = { showPinUnlockDialog = false; pinEntry = ""; pinError = "" },
            containerColor = colors.card,
            title = { Text("Enter Focus PIN to Pause", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Strict Lock is protected by your offline 4-digit PIN.", color = colors.textSecondary, fontSize = 12.sp)
                    OutlinedTextField(
                        value = pinEntry,
                        onValueChange = { v -> if (v.length <= 4) pinEntry = v.filter { it.isDigit() } },
                        label = { Text("4-Digit PIN") },
                        singleLine = true
                    )
                    if (pinError.isNotEmpty()) {
                        Text(pinError, color = colors.danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (SecurityUtils.verifyPin(pinEntry, StudyRepository.strictPinSalt, StudyRepository.strictPinHash)) {
                        FocusTimerService.stop(context)
                        StudyRepository.sessionEndTimeMillis = 0L
                        FeedbackHelper.tick(context)
                        pinEntry = ""
                        pinError = ""
                        showPinUnlockDialog = false
                    } else {
                        FeedbackHelper.warning(context)
                        pinError = "Incorrect PIN. Stay focused!"
                    }
                }) { Text("Unlock & Pause", color = colors.danger, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showPinUnlockDialog = false; pinEntry = ""; pinError = "" }) {
                    Text("Keep Studying", color = colors.success, fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    if (showGoalDialog) {
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            containerColor = colors.card,
            title = { Text("Daily Study Goal (Minutes)", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = goalInput,
                    onValueChange = { v -> goalInput = v.filter { it.isDigit() } },
                    label = { Text("Target Minutes (e.g. 120)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = goalInput.toIntOrNull()?.coerceIn(15, 720)
                    if (parsed != null) {
                        StudyRepository.dailyGoalMinutes = parsed
                        StudyPrefs.saveStats(context)
                    }
                    showGoalDialog = false
                }) { Text("Save", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text("Cancel", color = colors.textSecondary) }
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
        // Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.ic_you_study_logo),
                    contentDescription = "ApexStudy Logo",
                    modifier = Modifier.size(40.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("ApexStudy", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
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
                FilledTonalIconButton(
                    onClick = onOpenBlocker,
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = colors.elevated),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Rounded.Shield, contentDescription = "Focus Shield", tint = colors.primary, modifier = Modifier.size(18.dp))
                }
                FilledTonalIconButton(
                    onClick = {
                        StudyRepository.isDarkTheme = !StudyRepository.isDarkTheme
                        StudyPrefs.saveStats(context)
                    },
                    colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = colors.elevated),
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_theme_minimal),
                        contentDescription = "Toggle Theme",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // SaaS KPI Strip
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            MetricPill(
                icon = Icons.Rounded.LocalFireDepartment,
                value = "${StudyRepository.streakDays}d",
                label = "Streak",
                tint = colors.warning,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                icon = Icons.Rounded.Timer,
                value = "${StudyRepository.todayMinutesStudied}m",
                label = "Today",
                tint = colors.success,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                icon = Icons.Rounded.AutoAwesome,
                value = "Lv ${rankInfo.level}",
                label = "${StudyRepository.focusXp} XP",
                tint = colors.primary,
                modifier = Modifier.weight(1f)
            )
        }

        val daysToExam = StudyRepository.getDaysUntilExam()
        if (daysToExam != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = colors.primary.copy(alpha = 0.08f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Event, contentDescription = null, tint = colors.primary, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (StudyRepository.isSingleSubjectMode) "${StudyRepository.focusTargetSubject} (${StudyRepository.selectedClass} Target)" else "${StudyRepository.selectedBoard} ${StudyRepository.selectedClass} Board Exam",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.textPrimary
                        )
                    }
                    Text(
                        text = if (daysToExam == 0) "Exam Day!" else "$daysToExam days left",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colors.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SegmentedTabBar(
            tabs = TimerMode.entries.map { it.label },
            selectedIndex = TimerMode.entries.indexOf(mode),
            onSelect = { idx ->
                if (!isRunning) {
                    val item = TimerMode.entries[idx]
                    StudyRepository.timerMode = item
                    if (item == TimerMode.DEEP_FLOW) StudyRepository.resetTimerDuration(50)
                    if (item == TimerMode.POMODORO) StudyRepository.resetTimerDuration(25)
                }
            }
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Subject Tag Selector
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjects.forEach { subj ->
                val selected = StudyRepository.activeFocusSubject == subj
                FilterChip(
                    selected = selected,
                    onClick = {
                        if (!isRunning) {
                            StudyRepository.activeFocusSubject = subj
                            StudyPrefs.saveStats(context)
                        }
                    },
                    label = { Text(subj, fontSize = 11.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Timer Ring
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
                    brush = Brush.sweepGradient(colors = listOf(colors.primary, colors.accent, colors.success, colors.primary)),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = if (isRunning) "FOCUSING • ${StudyRepository.activeFocusSubject.uppercase()}" else mode.label.uppercase(),
                    fontSize = 10.sp,
                    letterSpacing = 1.2.sp,
                    color = if (isRunning) colors.success else colors.textSecondary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = timeText, fontSize = if (hrs > 0) 34.sp else 44.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                AnimatedVisibility(visible = StudyRepository.isStrictMode) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.warning, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Strict Lock", fontSize = 12.sp, color = colors.warning, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (mode != TimerMode.STOPWATCH) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(5, 15, 25, 50, 90).forEach { minutes ->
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
                            text = if (minutes == 5) "5m Break" else "${minutes}m",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            color = if (selected) Color.White else colors.textSecondary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = {
                    if (!isRunning) {
                        showFocusSetupSheet = true
                    } else if (!StudyRepository.isStrictMode) {
                        showMindfulPauseDialog = true
                    } else if (StudyRepository.hasStrictPin()) {
                        showPinUnlockDialog = true
                    }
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
                        isRunning && StudyRepository.isStrictMode && StudyRepository.hasStrictPin() -> "PIN Locked (Tap to Unlock)"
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

        SaasCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 20.dp) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Daily Study Goal", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    Text(
                        text = "${StudyRepository.todayMinutesStudied} / ${StudyRepository.dailyGoalMinutes} min (Edit)",
                        color = colors.success,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        modifier = Modifier.clickable {
                            goalInput = StudyRepository.dailyGoalMinutes.toString()
                            showGoalDialog = true
                        }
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
                        Text("Prevent pausing until focus timer ends", fontSize = 12.sp, color = colors.textSecondary)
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
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.subtleDivider)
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

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = colors.subtleDivider)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Haptics & Chime Feedback", fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 14.sp)
                        Text("Tactile cues for sessions, quizzes & ticks", fontSize = 11.sp, color = colors.textSecondary)
                    }
                    Switch(
                        checked = StudyRepository.hapticsEnabled,
                        onCheckedChange = {
                            StudyRepository.hapticsEnabled = it
                            if (it) FeedbackHelper.tick(context)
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
                            tint = colors.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Studio Audio: ${StudyRepository.selectedSound}", color = colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            val sounds = listOf("Silent", "Soft Rain", "Warm Fireplace", "40Hz Focus Pad", "Alpha Binaural", "Brown Noise")
                            val next = (sounds.indexOf(StudyRepository.selectedSound) + 1) % sounds.size
                            val picked = sounds[next]
                            StudyRepository.selectedSound = picked
                            if (picked == "Silent") {
                                AmbientAudioEngine.stop()
                                StudyRepository.isAudioPlaying = false
                            } else {
                                AmbientAudioEngine.start(picked, StudyRepository.audioVolume)
                                StudyRepository.isAudioPlaying = true
                            }
                            StudyPrefs.saveStats(context)
                        }) {
                            Text("Switch", color = colors.primary, fontWeight = FontWeight.Bold)
                        }
                        if (StudyRepository.selectedSound != "Silent") {
                            TextButton(onClick = {
                                if (StudyRepository.isAudioPlaying) {
                                    AmbientAudioEngine.stop()
                                    StudyRepository.isAudioPlaying = false
                                } else {
                                    AmbientAudioEngine.start(StudyRepository.selectedSound, StudyRepository.audioVolume)
                                    StudyRepository.isAudioPlaying = true
                                }
                            }) {
                                Text(if (StudyRepository.isAudioPlaying) "Mute" else "Play", color = colors.success, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                if (StudyRepository.selectedSound != "Silent") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                    ) {
                        Text("Vol", fontSize = 11.sp, color = colors.textSecondary)
                        Slider(
                            value = StudyRepository.audioVolume,
                            onValueChange = { vol ->
                                StudyRepository.audioVolume = vol
                                AmbientAudioEngine.volume = vol
                            },
                            onValueChangeFinished = { StudyPrefs.saveStats(context) },
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                        )
                        Text("${(StudyRepository.audioVolume * 100).toInt()}%", fontSize = 11.sp, color = colors.textSecondary)
                    }
                }
            }
        }
    }
}
