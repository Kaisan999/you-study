package com.ka17aan.youstudy.ui.screens

import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.ka17aan.youstudy.service.ApexDeviceAdminReceiver
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.data.BlockedAppItem
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.UsageStatsHelper
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.components.SaasCard
import com.ka17aan.youstudy.ui.components.SegmentedTabBar
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import com.ka17aan.youstudy.widget.ApexStudyWidgetProvider

@Composable
fun BlockerScreen(onOpenSetup: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Blocks, 1 = Usage Stats
    var usageFilter by remember { mutableStateOf("All") } // All, Distracting, Productive, Others
    var usageSearch by remember { mutableStateOf("") }
    var showAppPicker by remember { mutableStateOf(false) }
    var searchAppQuery by remember { mutableStateOf("") }
    var showAddSiteDialog by remember { mutableStateOf(false) }
    var newSiteInput by remember { mutableStateOf("") }
    var refreshTick by remember { mutableIntStateOf(0) }
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val dpmCheck = context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager
                val adminCheck = ComponentName(context, ApexDeviceAdminReceiver::class.java)
                val activeNow = try { dpmCheck?.isAdminActive(adminCheck) == true } catch (_: Exception) { false }
                StudyRepository.uninstallProtectionEnabled = activeNow
                StudyPrefs.saveStats(context)
                refreshTick++
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasUsagePerm = remember(refreshTick) { UsageStatsHelper.hasPermission(context) }
    val allUsage = remember(hasUsagePerm, refreshTick, StudyRepository.blockedApps.size) {
        if (hasUsagePerm) UsageStatsHelper.getTodayUsage(context, maxItems = 25) else emptyList()
    }
    val totalMins = remember(allUsage) { allUsage.sumOf { it.minutesToday } }
    val distMins = remember(allUsage) { allUsage.filter { it.isDistraction }.sumOf { it.minutesToday } }
    val prodMins = remember(StudyRepository.todayMinutesStudied) { StudyRepository.todayMinutesStudied }
    val otherMins = (totalMins - distMins).coerceAtLeast(0)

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
                        info.loadLabel(pm).toString() to pkg
                    }
                    .distinctBy { it.second }
                    .sortedBy { it.first.lowercase() }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }

    if (showAddSiteDialog) {
        AlertDialog(
            onDismissRequest = { showAddSiteDialog = false; newSiteInput = "" },
            containerColor = colors.card,
            title = { Text("Block Website", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = newSiteInput,
                    onValueChange = { newSiteInput = it },
                    label = { Text("Domain (e.g. twitter.com)") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val clean = newSiteInput.trim().lowercase().removePrefix("https://").removePrefix("http://").removePrefix("www.").substringBefore("/")
                    if (clean.contains(".") && StudyRepository.blockedWebsites.none { it.equals(clean, true) }) {
                        StudyRepository.blockedWebsites.add(clean)
                        StudyPrefs.saveStats(context)
                    }
                    newSiteInput = ""
                    showAddSiteDialog = false
                }) { Text("Block Site", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showAddSiteDialog = false; newSiteInput = "" }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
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
            title = { Text("Add App to Blocklist", fontWeight = FontWeight.Bold, color = colors.textPrimary) },
            text = {
                Column(modifier = Modifier.heightIn(max = 380.dp)) {
                    OutlinedTextField(
                        value = searchAppQuery,
                        onValueChange = { searchAppQuery = it },
                        placeholder = { Text("Search installed apps...", fontSize = 12.sp) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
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
                                        text = if (alreadyAdded) "Added" else "+ Add",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (alreadyAdded) colors.textSecondary else colors.success
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAppPicker = false }) { Text("Close", color = colors.textSecondary) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = colors.textPrimary)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (activeTab == 0) "Blocks" else "Usage Stats",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            }
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.elevated,
                border = BorderStroke(1.dp, colors.border),
                modifier = Modifier.clickable { onOpenSetup() }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Security, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Shield", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SegmentedTabBar(
            tabs = listOf("Blocks", "Usage Stats"),
            selectedIndex = activeTab,
            onSelect = { activeTab = it }
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (activeTab == 0) {
            // App Limits Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("App Limits", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text(
                    text = "+ Add App",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.success,
                    modifier = Modifier.clickable { showAppPicker = true }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            StudyRepository.blockedApps.forEachIndexed { index, app ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(app.name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (app.isBlocked) "Blocked during focus • PiP locked" else "Allowed",
                                fontSize = 11.sp,
                                color = if (app.isBlocked) colors.warning else colors.textSecondary
                            )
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

            Spacer(modifier = Modifier.height(18.dp))

            // Individual Shorts & Reels Blocker (Free, no paywall!)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Block Shorts & Reels", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Surface(shape = RoundedCornerShape(6.dp), color = colors.success.copy(alpha = 0.16f)) {
                    Text("FREE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = colors.success, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            ShortFeedToggleRow("YouTube Shorts", "Allow full lectures, block Shorts feed", StudyRepository.blockYouTubeShorts, Icons.Rounded.OndemandVideo) {
                StudyRepository.blockYouTubeShorts = it
                StudyRepository.hideShorts = it
                StudyPrefs.saveStats(context)
            }
            ShortFeedToggleRow("IG Reels", "Block Instagram Reels endless scroll", StudyRepository.blockInstagramReels, Icons.Rounded.MovieFilter) {
                StudyRepository.blockInstagramReels = it
                StudyPrefs.saveStats(context)
            }
            ShortFeedToggleRow("Snapchat Spotlight", "Block Spotlight short videos", StudyRepository.blockSnapchatSpotlight, Icons.Rounded.AutoAwesomeMotion) {
                StudyRepository.blockSnapchatSpotlight = it
                StudyPrefs.saveStats(context)
            }
            ShortFeedToggleRow("Facebook Reels", "Block Facebook Reels feed", StudyRepository.blockFacebookReels, Icons.Rounded.VideoLibrary) {
                StudyRepository.blockFacebookReels = it
                StudyPrefs.saveStats(context)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Advanced Shield Protections (Uninstall, Split Screen, Floating Window, Adult Content)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Shield Protections", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Surface(shape = RoundedCornerShape(6.dp), color = colors.success.copy(alpha = 0.16f)) {
                    Text("FREE", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = colors.success, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            val dpm = remember { context.getSystemService(Context.DEVICE_POLICY_SERVICE) as? DevicePolicyManager }
            val adminComponent = remember { ComponentName(context, ApexDeviceAdminReceiver::class.java) }
            val isAdminActive = remember(refreshTick, StudyRepository.uninstallProtectionEnabled) {
                try { dpm?.isAdminActive(adminComponent) == true } catch (_: Exception) { false }
            }

            ShortFeedToggleRow(
                "Uninstall Protection",
                if (isAdminActive) "Active • Device Admin ON" else "Tap to activate Device Admin protection",
                isAdminActive,
                Icons.Rounded.DeleteOutline
            ) { enable ->
                if (enable) {
                    try {
                        val intent = Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                            putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, adminComponent)
                            putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION, "Keeps ApexStudy protected from accidental uninstall during study sessions.")
                        }
                        context.startActivity(intent)
                    } catch (_: Exception) {}
                } else {
                    try { dpm?.removeActiveAdmin(adminComponent) } catch (_: Exception) {}
                    StudyRepository.uninstallProtectionEnabled = false
                    StudyPrefs.saveStats(context)
                }
                refreshTick++
            }
            ShortFeedToggleRow(
                "Block Split Screen",
                "Cannot use blocked apps in split view",
                StudyRepository.blockSplitScreen,
                Icons.Rounded.Splitscreen
            ) {
                StudyRepository.blockSplitScreen = it
                StudyPrefs.saveStats(context)
            }
            ShortFeedToggleRow(
                "Block Floating Window",
                "Block popup & PiP windows of distractions",
                StudyRepository.blockFloatingWindows,
                Icons.Rounded.PictureInPictureAlt
            ) {
                StudyRepository.blockFloatingWindows = it
                StudyPrefs.saveStats(context)
            }
            ShortFeedToggleRow(
                "Block Adult Content (18+)",
                "Offline browser filter for adult sites",
                StudyRepository.blockAdultContent,
                Icons.Rounded.NoAdultContent
            ) {
                StudyRepository.blockAdultContent = it
                StudyPrefs.saveStats(context)
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Website Blocker Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Block Websites", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                Text(
                    text = "+ Add Site",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.success,
                    modifier = Modifier.clickable { showAddSiteDialog = true }
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            StudyRepository.blockedWebsites.forEachIndexed { idx, site ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.card,
                    border = BorderStroke(1.dp, colors.border),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(site, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = colors.textPrimary)
                        }
                        IconButton(onClick = {
                            StudyRepository.blockedWebsites.removeAt(idx)
                            StudyPrefs.saveStats(context)
                        }, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        } else {
            // ================= USAGE STATS TAB (Regain-style minimal dark analytics) =================
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Distracting", "Productive", "Others").forEach { tag ->
                    val selected = usageFilter == tag
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) colors.elevated else colors.card,
                        border = BorderStroke(1.dp, if (selected) colors.textSecondary else colors.border),
                        modifier = Modifier.clickable { usageFilter = tag }
                    ) {
                        Text(
                            text = tag,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = if (selected) colors.textPrimary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            val totalDisplay = formatMinsToHrMin(totalMins + prodMins)
            Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(totalDisplay, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, color = colors.textPrimary)
                Text("Today • Focus + Screen Time", fontSize = 12.sp, color = colors.textSecondary)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Weekly Bar Chart Card
            SaasCard(modifier = Modifier.fillMaxWidth(), cornerRadius = 16.dp) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val maxBar = (StudyRepository.weeklyMinutes.maxOf { it.second }.coerceAtLeast(60)).coerceAtLeast(distMins + 30)
                    Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
                        val count = StudyRepository.weeklyMinutes.size
                        val space = size.width / count
                        val barW = space * 0.44f
                        StudyRepository.weeklyMinutes.forEachIndexed { idx, (_, mins) ->
                            val isToday = idx == 5
                            val ratio = if (isToday && distMins > 0) (distMins.toFloat() / maxBar.toFloat()).coerceIn(0.1f, 1f)
                            else (mins.toFloat() / maxBar.toFloat()).coerceIn(0.06f, 1f)
                            val barH = size.height * ratio
                            val x = idx * space + (space - barW) / 2f
                            drawRoundRect(
                                color = if (isToday) Color(0xFFE07A2F) else Color(0xFF2B2B30),
                                topLeft = Offset(x, size.height - barH),
                                size = Size(barW, barH),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        StudyRepository.weeklyMinutes.forEach { (d, _) ->
                            Text(d.take(1), fontSize = 11.sp, color = colors.textSecondary, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3-Column Category Dots
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                CategoryStatDot(Color(0xFFE07A2F), formatMinsToHrMin(distMins), "Distracting")
                CategoryStatDot(Color(0xFF5E9E5E), formatMinsToHrMin(prodMins), "Productive")
                CategoryStatDot(Color(0xFF71717A), formatMinsToHrMin(otherMins), "Others")
            }

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = usageSearch,
                onValueChange = { usageSearch = it },
                placeholder = { Text("Search apps...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (!hasUsagePerm) {
                SaasCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Enable Usage Access", fontWeight = FontWeight.Bold, color = colors.textPrimary)
                        Text("Grant Usage Access to view exact per-app minutes, distraction categories, and live home screen widget stats.", fontSize = 12.sp, color = colors.textSecondary)
                        Button(
                            onClick = onOpenSetup,
                            colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Grant Permission", color = Color.White, fontWeight = FontWeight.Bold) }
                    }
                }
            } else {
                val filteredUsage = allUsage.filter { entry ->
                    val matchesSearch = usageSearch.isBlank() || entry.appName.contains(usageSearch, ignoreCase = true)
                    val matchesFilter = when (usageFilter) {
                        "Distracting" -> entry.isDistraction
                        "Others" -> !entry.isDistraction
                        "Productive" -> false
                        else -> true
                    }
                    matchesSearch && matchesFilter
                }

                filteredUsage.forEach { entry ->
                    val isBlocked = StudyRepository.blockedApps.any { it.packageName == entry.packageName && it.isBlocked }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = colors.card,
                        border = BorderStroke(1.dp, colors.border),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.appName, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(if (entry.isDistraction) Color(0xFFE07A2F) else Color(0xFF71717A))
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (entry.isDistraction) "Distracting" else "Others",
                                        fontSize = 11.sp,
                                        color = if (entry.isDistraction) Color(0xFFE07A2F) else colors.textSecondary
                                    )
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(formatMinsToHrMin(entry.minutesToday), fontSize = 13.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                                if (!isBlocked && entry.isDistraction) {
                                    Text(
                                        text = "+Block",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.danger,
                                        modifier = Modifier.clickable {
                                            val idx = StudyRepository.blockedApps.indexOfFirst { it.packageName == entry.packageName }
                                            if (idx >= 0) StudyRepository.blockedApps[idx] = StudyRepository.blockedApps[idx].copy(isBlocked = true)
                                            else StudyRepository.blockedApps.add(BlockedAppItem(entry.appName, entry.packageName, true))
                                            StudyPrefs.saveStats(context)
                                            ApexStudyWidgetProvider.updateAllWidgets(context)
                                            refreshTick++
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Widget & Alert Promo Bar (matching 5488.jpg bottom bar)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFFF5F5F7),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Track your usage on home screen",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF141416),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            StudyReminderReceiver.sendDistractionAlertNow(context)
                            ApexStudyWidgetProvider.updateAllWidgets(context)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D1D20)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Send Alert", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))
        Text(
            text = "Developed by Ka17aan Apps • Focus Shield & Analytics",
            fontSize = 11.sp,
            color = colors.textSecondary,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ShortFeedToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = LocalStudyColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.card,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) colors.textPrimary else colors.textSecondary,
                    modifier = Modifier.size(23.dp)
                )
                Spacer(modifier = Modifier.width(13.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                Text(subtitle, fontSize = 11.sp, color = colors.textSecondary)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun CategoryStatDot(dotColor: Color, value: String, label: String) {
    val colors = LocalStudyColors.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(dotColor))
        Spacer(modifier = Modifier.width(6.dp))
        Column {
            Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
            Text(label, fontSize = 10.sp, color = colors.textSecondary)
        }
    }
}

private fun formatMinsToHrMin(mins: Int): String {
    val safe = mins.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
