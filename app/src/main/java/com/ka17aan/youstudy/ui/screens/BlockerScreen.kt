package com.ka17aan.youstudy.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlockerScreen() {
    val context = LocalContext.current
    var newChannel by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.ic_focus_shield),
                contentDescription = "Focus Shield",
                modifier = Modifier.size(48.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Focus Shield & Blocker", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
                Text("Reels, Shorts, Schedules & YouTube Study Mode", fontSize = 12.sp, color = MutedTextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // System Permissions
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SlateBluePrimary.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("System Permissions", fontWeight = FontWeight.Bold, color = WarmGoldAccent)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Real App Blocking aur Reels/Shorts detection ke liye Accessibility aur Usage Access enable karein.",
                    fontSize = 12.sp,
                    color = MutedTextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedButton(
                        onClick = { context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Accessibility", fontSize = 12.sp, color = IvoryTextPrimary)
                    }
                    OutlinedButton(
                        onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Usage Access", fontSize = 12.sp, color = IvoryTextPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Reels & Shorts Blocker
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Block Reels & YouTube Shorts", fontWeight = FontWeight.Bold, color = IvoryTextPrimary)
                    Text("Lectures chalne dein, infinite feeds block karein", fontSize = 12.sp, color = MutedTextSecondary)
                }
                Switch(
                    checked = StudyRepository.blockReelsAndShorts,
                    onCheckedChange = { StudyRepository.blockReelsAndShorts = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = MutedSageSuccess)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // YouTube Study Mode Whitelist
        Text("YouTube Study Whitelist", fontWeight = FontWeight.Bold, color = IvoryTextPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, SubtleBorder),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyRepository.whitelistedChannels.forEach { ch ->
                        AssistChip(
                            onClick = {},
                            label = { Text(ch, fontSize = 12.sp, color = IvoryTextPrimary) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = newChannel,
                        onValueChange = { newChannel = it },
                        placeholder = { Text("Add study channel...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = {
                        if (newChannel.isNotBlank()) {
                            StudyRepository.whitelistedChannels.add(newChannel.trim())
                            newChannel = ""
                        }
                    }) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add channel", tint = WarmGoldAccent)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Auto-Lock Schedules
        Text("Auto-Lock Schedules", fontWeight = FontWeight.Bold, color = IvoryTextPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        StudyRepository.schedules.forEachIndexed { idx, sch ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = WarmGoldAccent)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(sch.title, fontWeight = FontWeight.SemiBold, color = IvoryTextPrimary)
                        Text(sch.timeWindow, fontSize = 12.sp, color = MutedTextSecondary)
                    }
                    Switch(
                        checked = sch.isEnabled,
                        onCheckedChange = { StudyRepository.schedules[idx] = sch.copy(isEnabled = it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = SlateBluePrimary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Blocked Apps List", fontWeight = FontWeight.Bold, color = IvoryTextPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        StudyRepository.blockedApps.forEachIndexed { index, app ->
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(1.dp, SubtleBorder),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(app.name, fontWeight = FontWeight.SemiBold, color = IvoryTextPrimary)
                        Text(app.packageName, fontSize = 11.sp, color = MutedTextSecondary)
                    }
                    Switch(
                        checked = app.isBlocked,
                        onCheckedChange = { checked ->
                            StudyRepository.blockedApps[index] = app.copy(isBlocked = checked)
                        },
                        colors = SwitchDefaults.colors(checkedTrackColor = SlateBluePrimary)
                    )
                }
            }
        }
    }
}
