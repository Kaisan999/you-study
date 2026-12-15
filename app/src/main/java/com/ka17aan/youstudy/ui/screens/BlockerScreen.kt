package com.ka17aan.youstudy.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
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
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.ui.theme.LocalStudyColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BlockerScreen(onOpenSetup: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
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
                Text("Focus Shield & Blocker", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text("Blocks Apps, Reels, Shorts & PiP Mini-Players", fontSize = 12.sp, color = colors.textSecondary)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = colors.card),
            border = BorderStroke(1.dp, colors.accent.copy(alpha = 0.6f)),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Permissions & Class Setup", fontWeight = FontWeight.Bold, color = colors.accent)
                    Text("Accessibility, Usage, Overlay & Notification check karein", fontSize = 12.sp, color = colors.textSecondary)
                }
                Button(
                    onClick = onOpenSetup,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Check", color = colors.bg, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = colors.card),
            border = BorderStroke(1.dp, colors.border),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Block Reels, Shorts & PiP", fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text("Floating mini-window aur infinite scroll auto-close karein", fontSize = 12.sp, color = colors.textSecondary)
                }
                Switch(
                    checked = StudyRepository.blockReelsAndShorts,
                    onCheckedChange = {
                        StudyRepository.blockReelsAndShorts = it
                        StudyPrefs.saveStats(context)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("YouTube Study Whitelist", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = colors.card),
            border = BorderStroke(1.dp, colors.border),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    StudyRepository.whitelistedChannels.forEach { ch ->
                        AssistChip(onClick = {}, label = { Text(ch, fontSize = 12.sp, color = colors.textPrimary) })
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
                        Icon(Icons.Rounded.Add, contentDescription = "Add channel", tint = colors.accent)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Blocked Apps List", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 15.sp)
        Spacer(modifier = Modifier.height(8.dp))

        StudyRepository.blockedApps.forEachIndexed { index, app ->
            Card(
                colors = CardDefaults.cardColors(containerColor = colors.card),
                border = BorderStroke(1.dp, colors.border),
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
                        Text(app.name, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                        Text(app.packageName, fontSize = 11.sp, color = colors.textSecondary)
                    }
                    Switch(
                        checked = app.isBlocked,
                        onCheckedChange = { checked ->
                            StudyRepository.blockedApps[index] = app.copy(isBlocked = checked)
                        }
                    )
                }
            }
        }
    }
}
