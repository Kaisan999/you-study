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
import androidx.compose.foundation.layout.Box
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
                        Box(modifier = Modifier.padding(innerPadding)) {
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
