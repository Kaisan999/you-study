package com.ka17aan.youstudy.ui.screens

import android.content.Intent
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.BlockedAppItem
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.UsageStatsHelper
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.components.MetricPill
import com.ka17aan.youstudy.ui.components.SaasCard
import com.ka17aan.youstudy.ui.components.SectionLabel
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import com.ka17aan.youstudy.widget.ApexStudyWidgetProvider

@Composable
fun BlockerScreen(onOpenSetup: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var showAppPicker by remember { mutableStateOf(false) }
    var searchAppQuery by remember { mutableStateOf("") }
    var refreshTick by remember { mutableIntStateOf(0) }

    val hasUsagePerm = remember(refreshTick) { UsageStatsHelper.hasPermission(context) }
    val todayUsage = remember(hasUsagePerm, refreshTick, StudyRepository.blockedApps.size) {
        if (hasUsagePerm) UsageStatsHelper.getTodayUsage(context, maxItems = 6) else emptyList()
    }
    val totalDistractionMins = remember(todayUsage) {
        todayUsage.filter { it.isDistraction }.sumOf { it.minutesToday }
    }

    val installedApps = remember(showAppPicker) {
        if (!showAppPicker) emptyList()
        else {
            try {
                val pm = context.packageManager
                val mainIntent = Intent(Intent.ACTION_MAIN, null).apply { addCategory(Intent.CATEGORY_LAUNCHER) }
                pm.queryIntentActivities(mainIntent, 0)
                    .mapNotNull { info ->
                        val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                        if (pkg == context.packageName) return@mapNotNull null
                        val label = info.loadLabel(pm).toString()
                        label to pkg
                    }
                    .distinctBy { it.second }
                    .sortedBy { it.first.lowercase() }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    if (showAppPicker) {
        val filtered = installedApps.filter {
            searchAppQuery.isBlank() ||
                it.first.contains(searchAppQuery, ignoreCase = true) ||
                it.second.contains(searchAppQuery, ignoreCase = true)
        }
        AlertDialog(
            onDismissRequest = { showAppPicker = false },
            containerColor = colors.card,
            title = { Text("Add App to Focus Shield", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = {
                Column(modifier = Modifier.heightIn(max = 380.dp)) {
                    OutlinedTextField(
                        value = searchAppQuery,
                        onValueChange = { searchAppQuery = it },
                        placeholder = { Text("Filter installed apps...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        if (filtered.isEmpty()) {
                            Text("No matching apps found.", fontSize = 12.sp, color = colors.textSecondary)
                        } else {
                            filtered.take(40).forEach { (label, pkg) ->
                                val alreadyAdded = StudyRepository.blockedApps.any { it.packageName == pkg }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = colors.elevated,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp)
                                        .clickable(enabled = !alreadyAdded) {
                                            StudyRepository.blockedApps.add(BlockedAppItem(label, pkg, true))
                                            StudyPrefs.saveStats(context)
                                            ApexStudyWidgetProvider.updateAllWidgets(context)
                                            showAppPicker = false
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(label, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(pkg, fontSize = 10.sp, color = colors.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Text(
                                            text = if (alreadyAdded) "Added" else "+ Block",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (alreadyAdded) colors.textSecondary else colors.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppPicker = false }) {
                    Text("Close", color = colors.textSecondary)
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
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painter = painterResource(id = R.drawable.ic_focus_shield), contentDescription = "Focus Shield", modifier = Modifier.size(42.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text("Focus Shield & Blocker", fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                    Text("Apps, Reels, Shorts & PiP Lock", fontSize = 12.sp, color = colors.textSecondary)
                }
            }
            TextButton(onClick = onBack) { Text("Back", color = colors.primary, fontWeight = FontWeight.Bold) }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            MetricPill(
                icon = Icons.Rounded.Security,
                value = "${StudyRepository.pickupsBlocked}",
                label = "Shield Blocks",
                tint = colors.primary,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                icon = Icons.Rounded.WarningAmber,
                value = "${totalDistractionMins}m",
                label = "Distraction Today",
                tint = if (totalDistractionMins > 20) colors.danger else colors.success,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        SaasCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("System Shield Permissions", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 14.sp)
                    Text("Verify Accessibility, Usage Access, Overlay & Notifications", fontSize = 12.sp, color = colors.textSecondary)
                }
                Button(onClick = onOpenSetup, colors = ButtonDefaults.buttonColors(containerColor = colors.primary), shape = RoundedCornerShape(12.dp)) {
                    Text("Check", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        SaasCard(modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Block Reels, Shorts & PiP", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    Text("Blocks short feeds & floating PiP windows when Strict Mode is ON", fontSize = 12.sp, color = colors.textSecondary)
                }
                Switch(
                    checked = StudyRepository.blockReelsAndShorts,
                    onCheckedChange = {
                        StudyRepository.blockReelsAndShorts = it
                        StudyRepository.hideShorts = it
                        StudyPrefs.saveStats(context)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("Today's App Screen Time")
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(
                    onClick = { refreshTick++ },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Refresh", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.accent)
                }
                FilledTonalButton(
                    onClick = {
                        StudyReminderReceiver.sendDistractionAlertNow(context)
                        ApexStudyWidgetProvider.updateAllWidgets(context)
                    },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(14.dp), tint = colors.primary)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Alert", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))

        SaasCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!hasUsagePerm) {
                    Text(
                        "Enable Usage Access permission to track exactly which apps consume your time & get distraction alerts on your widget.",
                        fontSize = 12.sp,
                        color = colors.textSecondary
                    )
                    Button(
                        onClick = onOpenSetup,
                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Enable Usage Access", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (todayUsage.isEmpty()) {
                    Text("No significant app usage recorded yet today.", fontSize = 12.sp, color = colors.textSecondary)
                } else {
                    todayUsage.forEach { entry ->
                        val isAlreadyBlocked = StudyRepository.blockedApps.any { it.packageName == entry.packageName && it.isBlocked }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.appName, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = if (entry.isDistraction) "${entry.minutesToday} min • Distraction" else "${entry.minutesToday} min • Other",
                                    fontSize = 11.sp,
                                    color = if (entry.isDistraction) colors.danger else colors.textSecondary,
                                    fontWeight = if (entry.isDistraction) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                            if (!isAlreadyBlocked && entry.isDistraction) {
                                TextButton(onClick = {
                                    val idx = StudyRepository.blockedApps.indexOfFirst { it.packageName == entry.packageName }
                                    if (idx >= 0) {
                                        StudyRepository.blockedApps[idx] = StudyRepository.blockedApps[idx].copy(isBlocked = true)
                                    } else {
                                        StudyRepository.blockedApps.add(BlockedAppItem(entry.appName, entry.packageName, true))
                                    }
                                    StudyPrefs.saveStats(context)
                                    ApexStudyWidgetProvider.updateAllWidgets(context)
                                    refreshTick++
                                }) {
                                    Text("+ Block", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.danger)
                                }
                            } else if (isAlreadyBlocked) {
                                Surface(shape = RoundedCornerShape(8.dp), color = colors.success.copy(alpha = 0.14f)) {
                                    Text("Shielded", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = colors.success, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SectionLabel("Blocked Apps List")
            FilledTonalButton(
                onClick = { showAppPicker = true },
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Add App", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        StudyRepository.blockedApps.forEachIndexed { index, app ->
            SaasCard(
                cornerRadius = 14.dp,
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.name, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 14.sp)
                        Text(app.packageName, fontSize = 11.sp, color = colors.textSecondary)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Switch(
                            checked = app.isBlocked,
                            onCheckedChange = { checked ->
                                StudyRepository.blockedApps[index] = app.copy(isBlocked = checked)
                                StudyPrefs.saveStats(context)
                                ApexStudyWidgetProvider.updateAllWidgets(context)
                            }
                        )
                        if (index >= 5) {
                            IconButton(onClick = {
                                StudyRepository.blockedApps.removeAt(index)
                                StudyPrefs.saveStats(context)
                                ApexStudyWidgetProvider.updateAllWidgets(context)
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = colors.danger, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Developed by Ka17aan Apps • Focus Shield & Widget",
            fontSize = 11.sp,
            color = colors.textSecondary,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
