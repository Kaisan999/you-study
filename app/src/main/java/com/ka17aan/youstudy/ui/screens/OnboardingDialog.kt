package com.ka17aan.youstudy.ui.screens

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupOnboardingDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val colors = LocalStudyColors.current

    fun checkNotifPermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        } else true

    var notifGranted by remember { mutableStateOf(checkNotifPermission()) }
    var accessibilityGranted by remember { mutableStateOf(isAccessibilityEnabled(context)) }
    var usageGranted by remember { mutableStateOf(hasUsageStatsPermission(context)) }
    var overlayGranted by remember { mutableStateOf(Settings.canDrawOverlays(context)) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifGranted = checkNotifPermission()
                accessibilityGranted = isAccessibilityEnabled(context)
                usageGranted = hasUsageStatsPermission(context)
                overlayGranted = Settings.canDrawOverlays(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notifGranted = granted }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Column {
                Text("Configure ApexStudy", color = colors.textPrimary, fontWeight = FontWeight.ExtraBold, fontSize = 19.sp)
                Text("Personalize your curriculum & focus shield", color = colors.textSecondary, fontSize = 12.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Select Education Board", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyRepository.availableBoards.forEach { board ->
                        val selected = StudyRepository.selectedBoard == board
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.primary else colors.elevated,
                            modifier = Modifier
                                .weight(1f)
                                .clickable {
                                    StudyRepository.selectedBoard = board
                                    StudyPrefs.saveStats(context)
                                }
                        ) {
                            Text(
                                text = board,
                                fontSize = 12.sp,
                                color = if (selected) Color.White else colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
                            )
                        }
                    }
                }

                Text("2. Select Class", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 12.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyRepository.availableClasses.forEach { cls ->
                        val selected = StudyRepository.selectedClass == cls
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) colors.primary else colors.elevated,
                            modifier = Modifier.clickable {
                                StudyRepository.selectedClass = cls
                                StudyRepository.activeFocusSubject = StudyRepository.availableSubjectsForClass().first()
                                StudyPrefs.saveStats(context)
                            }
                        ) {
                            Text(
                                text = cls,
                                fontSize = 12.sp,
                                color = if (selected) Color.White else colors.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("3. System Permissions", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 12.sp)
                    Text(
                        text = "Refresh",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.accent,
                        modifier = Modifier.clickable {
                            notifGranted = checkNotifPermission()
                            accessibilityGranted = isAccessibilityEnabled(context)
                            usageGranted = hasUsageStatsPermission(context)
                            overlayGranted = Settings.canDrawOverlays(context)
                        }
                    )
                }

                PermissionActionRow("Notifications (Timer & Reminders)", notifGranted) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                PermissionActionRow("Accessibility (App & Reels Shield)", accessibilityGranted) {
                    context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                PermissionActionRow("Usage Access (Screen Analytics)", usageGranted) {
                    context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                }
                PermissionActionRow("Display Over Other Apps", overlayGranted) {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}")))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    StudyRepository.hasCompletedOnboarding = true
                    StudyPrefs.saveStats(context)
                    if (StudyRepository.remindersEnabled) StudyReminderReceiver.scheduleDailyReminders(context)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Save & Launch", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun PermissionActionRow(title: String, isGranted: Boolean, onClick: () -> Unit) {
    val colors = LocalStudyColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = colors.elevated,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 12.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
            Text(
                text = if (isGranted) "Active ✓" else "Enable ->",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isGranted) colors.success else colors.accent
            )
        }
    }
}

fun hasUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    return mode == AppOpsManager.MODE_ALLOWED
}

fun isAccessibilityEnabled(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
    return enabled.contains(context.packageName)
}
