package com.ka17aan.youstudy

import android.content.Intent
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.data.PlaylistVideo
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.TimerMode
import com.ka17aan.youstudy.service.ScreenshotObserver
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.screens.*
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import com.ka17aan.youstudy.ui.theme.YouStudyTheme
import java.util.Locale

enum class NavTab(val label: String, val iconRes: Int) {
    FOCUS("Focus", R.drawable.ic_nav_focus),
    PLANNER("Syllabus", R.drawable.ic_nav_syllabus),
    WATCH("Watch", R.drawable.ic_nav_watch),
    RECALL("Recall", R.drawable.ic_nav_recall),
    ABOUT("About", R.drawable.ic_nav_about)
}

class MainActivity : ComponentActivity() {
    private var screenshotObserver: ScreenshotObserver? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StudyPrefs.loadIntoRepository(this)
        if (StudyRepository.remindersEnabled) {
            StudyReminderReceiver.scheduleDailyReminders(this)
        }
        handleIncomingYouTubeIntent(intent)

        screenshotObserver = ScreenshotObserver(this).also { obs ->
            try {
                contentResolver.registerContentObserver(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    true,
                    obs
                )
            } catch (_: Exception) {}
        }

        setContent {
            YouStudyTheme(darkTheme = StudyRepository.isDarkTheme) {
                val colors = LocalStudyColors.current
                var showSplash by remember { mutableStateOf(true) }
                var showSetupDialog by remember { mutableStateOf(!StudyRepository.hasCompletedOnboarding) }
                var showBlockerPage by remember { mutableStateOf(false) }
                var currentTab by remember {
                    mutableStateOf(if (StudyRepository.sharedVideoRequest != null) NavTab.WATCH else NavTab.FOCUS)
                }
                val watchTrigger = StudyRepository.openWatchTabTrigger
                LaunchedEffect(watchTrigger) {
                    if (watchTrigger > 0) {
                        showSplash = false
                        showBlockerPage = false
                        currentTab = NavTab.WATCH
                    }
                }

                if (showSplash) {
                    SplashScreen(onFinished = { showSplash = false })
                } else {
                    if (showSetupDialog) {
                        SetupOnboardingDialog(onDismiss = { showSetupDialog = false })
                    }

                    if (StudyRepository.lastFreezeUsedMsg.isNotEmpty()) {
                        androidx.compose.ui.window.Dialog(
                            onDismissRequest = { StudyRepository.lastFreezeUsedMsg = "" }
                        ) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xFF0B0B0C),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFE07A2F).copy(alpha = 0.16f),
                                        modifier = Modifier.size(72.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.TipsAndUpdates,
                                                contentDescription = null,
                                                tint = Color(0xFFE07A2F),
                                                modifier = Modifier.size(36.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = StudyRepository.lastFreezeUsedMsg,
                                        color = Color(0xFFF5F5F7),
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "${StudyRepository.streakFreezesLeft} freeze(s) remaining",
                                        color = Color(0xFF8A8A92),
                                        fontSize = 12.sp
                                    )
                                    Spacer(modifier = Modifier.height(22.dp))
                                    Button(
                                        onClick = { StudyRepository.lastFreezeUsedMsg = "" },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F7)),
                                        shape = RoundedCornerShape(28.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp)
                                    ) {
                                        Text("Continue", color = Color(0xFF0B0B0C), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    }
                                }
                            }
                        }
                    }

                    Scaffold(
                        containerColor = colors.bg,
                        bottomBar = {
                            Surface(
                                color = colors.card,
                                shadowElevation = 6.dp,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    HorizontalDivider(color = colors.border, thickness = 1.dp)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .navigationBarsPadding()
                                            .height(64.dp)
                                            .padding(horizontal = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        NavTab.entries.forEach { tab ->
                                            val selected = currentTab == tab && !showBlockerPage
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.Center,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .fillMaxHeight()
                                                    .clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null
                                                    ) {
                                                        showBlockerPage = false
                                                        currentTab = tab
                                                    }
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(
                                                            if (selected) colors.primary.copy(alpha = 0.14f)
                                                            else Color.Transparent
                                                        )
                                                        .padding(horizontal = 14.dp, vertical = 5.dp)
                                                ) {
                                                    Icon(
                                                        painter = painterResource(id = tab.iconRes),
                                                        contentDescription = tab.label,
                                                        tint = if (selected) colors.primary else colors.textSecondary,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = tab.label,
                                                    fontSize = 10.sp,
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (selected) colors.primary else colors.textSecondary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        var showPromoBanner by remember { mutableStateOf(true) }
                        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            if (StudyRepository.isSessionActive && currentTab != NavTab.FOCUS) {
                                val rem = StudyRepository.remainingSeconds
                                val bannerTime = if (StudyRepository.timerMode == TimerMode.STOPWATCH) {
                                    String.format(Locale.US, "%02d:%02d", StudyRepository.elapsedSeconds / 60, StudyRepository.elapsedSeconds % 60)
                                } else {
                                    String.format(Locale.US, "%02d:%02d left", rem / 60, rem % 60)
                                }
                                Surface(
                                    color = colors.primary,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .clickable {
                                            showBlockerPage = false
                                            currentTab = NavTab.FOCUS
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(8.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF34D399))
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Focus Active • ${StudyRepository.activeFocusSubject} • $bannerTime",
                                                color = Color.White,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text("Open", color = Color.White.copy(alpha = 0.92f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else if (showPromoBanner && !StudyRepository.isSessionActive) {
                                val remGoal = (StudyRepository.dailyGoalMinutes - StudyRepository.todayMinutesStudied).coerceAtLeast(0)
                                Surface(
                                    color = colors.card,
                                    shape = RoundedCornerShape(12.dp),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = colors.primary.copy(alpha = 0.12f),
                                                modifier = Modifier.size(26.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = colors.primary, modifier = Modifier.size(14.dp))
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(10.dp))
                                            Text(
                                                text = if (remGoal > 0) "Daily Goal: $remGoal min left • ${StudyRepository.selectedClass} (${StudyRepository.selectedBoard})"
                                                else "Goal Complete! ${StudyRepository.streakDays}d Streak active",
                                                color = colors.textPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1
                                            )
                                        }
                                        IconButton(
                                            onClick = { showPromoBanner = false },
                                            modifier = Modifier.size(22.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Dismiss Banner",
                                                tint = colors.textSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                if (showBlockerPage) {
                                    BlockerScreen(
                                        onOpenSetup = { showSetupDialog = true },
                                        onBack = { showBlockerPage = false }
                                    )
                                } else {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = { fadeIn(tween(80)) togetherWith fadeOut(tween(60)) },
                                        label = "screen_transition"
                                    ) { tab ->
                                        when (tab) {
                                            NavTab.FOCUS -> FocusTimerScreen(
                                                onOpenSetup = { showSetupDialog = true },
                                                onOpenBlocker = { showBlockerPage = true }
                                            )
                                            NavTab.PLANNER -> PlannerAnalyticsScreen()
                                            NavTab.WATCH -> YouTubePlaylistScreen()
                                            NavTab.RECALL -> QuizUnlockScreen()
                                            NavTab.ABOUT -> AboutScreen()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingYouTubeIntent(intent)
    }

    override fun onDestroy() {
        screenshotObserver?.let {
            try { contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
        }
        super.onDestroy()
    }

    private fun handleIncomingYouTubeIntent(intent: Intent?) {
        if (intent == null) return
        val rawText = when (intent.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
            Intent.ACTION_VIEW -> intent.dataString ?: ""
            else -> ""
        }
        if (rawText.isBlank()) return
        val videoId = extractYouTubeVideoId(rawText)
        if (videoId.isNotBlank()) {
            val playlistId = Regex("[?&]list=([A-Za-z0-9_-]+)").find(rawText)?.groupValues?.getOrNull(1) ?: ""
            val sharedTitle = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.takeIf { it.isNotBlank() }
                ?: "Shared YouTube Lecture ($videoId)"
            StudyRepository.sharedVideoRequest = PlaylistVideo(
                videoId = videoId,
                title = sharedTitle,
                publishedAt = "",
                playlistTitle = if (playlistId.isNotBlank()) "Shared Playlist" else "Shared from YouTube",
                playlistId = playlistId
            )
            StudyRepository.openWatchTabTrigger++
        }
    }

    private fun extractYouTubeVideoId(text: String): String {
        val patterns = listOf(
            Regex("youtu[.]be/([A-Za-z0-9_-]{11})"),
            Regex("[?&]v=([A-Za-z0-9_-]{11})"),
            Regex("youtube[.]com/shorts/([A-Za-z0-9_-]{11})"),
            Regex("youtube[.]com/live/([A-Za-z0-9_-]{11})"),
            Regex("youtube[.]com/embed/([A-Za-z0-9_-]{11})")
        )
        for (p in patterns) {
            val m = p.find(text)
            if (m != null) return m.groupValues[1]
        }
        return ""
    }
}
