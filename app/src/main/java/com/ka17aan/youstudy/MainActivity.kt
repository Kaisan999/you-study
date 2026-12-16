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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import java.util.Locale
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.PlaylistVideo
import com.ka17aan.youstudy.service.ScreenshotObserver
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.screens.*
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import com.ka17aan.youstudy.ui.theme.YouStudyTheme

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

                    Scaffold(
                        containerColor = colors.bg,
                        bottomBar = {
                            NavigationBar(containerColor = colors.card) {
                                NavTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentTab == tab && !showBlockerPage,
                                        onClick = {
                                            showBlockerPage = false
                                            currentTab = tab
                                        },
                                        icon = {
                                            Icon(
                                                painter = painterResource(id = tab.iconRes),
                                                contentDescription = tab.label,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.primary,
                                            selectedTextColor = colors.primary,
                                            unselectedIconColor = colors.textSecondary,
                                            unselectedTextColor = colors.textSecondary,
                                            indicatorColor = colors.elevated
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        var showPromoBanner by remember { mutableStateOf(true) }
                        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                            if (StudyRepository.isSessionActive && currentTab != NavTab.FOCUS) {
                                val rem = StudyRepository.remainingSeconds
                                val bannerTime = if (StudyRepository.timerMode == com.ka17aan.youstudy.data.TimerMode.STOPWATCH) {
                                    String.format(Locale.US, "%02d:%02d", StudyRepository.elapsedSeconds / 60, StudyRepository.elapsedSeconds % 60)
                                } else {
                                    String.format(Locale.US, "%02d:%02d left", rem / 60, rem % 60)
                                }
                                Surface(
                                    color = colors.primary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showBlockerPage = false
                                            currentTab = NavTab.FOCUS
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Focus Active • ${StudyRepository.activeFocusSubject} • $bannerTime",
                                                color = Color.White,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text("Open", color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            } else if (showPromoBanner && !StudyRepository.isSessionActive) {
                                val remGoal = (StudyRepository.dailyGoalMinutes - StudyRepository.todayMinutesStudied).coerceAtLeast(0)
                                Surface(
                                    color = colors.elevated,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Icon(Icons.Rounded.TipsAndUpdates, contentDescription = null, tint = colors.primary, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = if (remGoal > 0) "Daily Goal: $remGoal min left • ${StudyRepository.selectedClass} (${StudyRepository.selectedBoard})"
                                                else "Daily Goal Complete! ${StudyRepository.streakDays}d Streak active",
                                                color = colors.textPrimary,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss Banner",
                                            tint = colors.textSecondary,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { showPromoBanner = false }
                                        )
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
                                    transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(150)) },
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
