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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SetupOnboardingDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current

    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            } else true
        )
    }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.card,
        title = {
            Text("Setup You Study", color = colors.textPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Apna Board Chunein", fontWeight = FontWeight.Bold, color = colors.accent, fontSize = 13.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyRepository.availableBoards.forEach { board ->
                        val selected = StudyRepository.selectedBoard == board
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) colors.primary else colors.elevated,
                            border = BorderStroke(1.dp, if (selected) colors.accent else colors.border),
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
                                color = if (selected) colors.bg else colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Text("2. Apni Class Chunein", fontWeight = FontWeight.Bold, color = colors.accent, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyRepository.availableClasses.forEach { cls ->
                        val selected = StudyRepository.selectedClass == cls
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) colors.primary else colors.elevated,
                            border = BorderStroke(1.dp, if (selected) colors.accent else colors.border),
                            modifier = Modifier.clickable {
                                StudyRepository.selectedClass = cls
                                StudyPrefs.saveStats(context)
                            }
                        ) {
                            Text(
                                text = cls,
                                fontSize = 12.sp,
                                color = if (selected) colors.bg else colors.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text("3. Zaroori Permissions Allow Karein", fontWeight = FontWeight.Bold, color = colors.accent, fontSize = 13.sp)

                PermissionActionRow(
                    title = "Notifications (Timer & 4x Reminders)",
                    isGranted = notifGranted,
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
                PermissionActionRow(
                    title = "Accessibility (Reels/App Blocker)",
                    isGranted = isAccessibilityEnabled(context),
                    onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
                )
                PermissionActionRow(
                    title = "Usage Access (Screen Time)",
                    isGranted = hasUsageStatsPermission(context),
                    onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }
                )
                PermissionActionRow(
                    title = "Display Over Other Apps",
                    isGranted = Settings.canDrawOverlays(context),
                    onClick = {
                        context.startActivity(
                            Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                        )
                    }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    StudyRepository.hasCompletedOnboarding = true
                    StudyPrefs.saveStats(context)
                    if (StudyRepository.remindersEnabled) {
                        StudyReminderReceiver.scheduleDailyReminders(context)
                    }
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.primary)
            ) {
                Text("Save & Continue", color = colors.bg, fontWeight = FontWeight.Bold)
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
        border = BorderStroke(1.dp, if (isGranted) colors.success else colors.border),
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
                text = if (isGranted) "Allowed ✓" else "Allow ->",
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
