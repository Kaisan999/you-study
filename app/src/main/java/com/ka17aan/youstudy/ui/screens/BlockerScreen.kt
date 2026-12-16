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
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.BlockedAppItem
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.ui.components.MetricPill
import com.ka17aan.youstudy.ui.components.SaasCard
import com.ka17aan.youstudy.ui.components.SectionLabel
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@Composable
fun BlockerScreen(onOpenSetup: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var showAppPicker by remember { mutableStateOf(false) }
    var searchAppQuery by remember { mutableStateOf("") }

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
                label = "Distractions Blocked",
                tint = colors.primary,
                modifier = Modifier.weight(1f)
            )
            MetricPill(
                icon = Icons.Rounded.Security,
                value = "${StudyRepository.blockedApps.count { it.isBlocked }}",
                label = "Active App Rules",
                tint = colors.success,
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
                    Text("Auto-close infinite short-form feeds during active sessions", fontSize = 12.sp, color = colors.textSecondary)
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
                            }
                        )
                        if (index >= 5) {
                            IconButton(onClick = {
                                StudyRepository.blockedApps.removeAt(index)
                                StudyPrefs.saveStats(context)
                            }) {
                                Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove", tint = colors.danger, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
