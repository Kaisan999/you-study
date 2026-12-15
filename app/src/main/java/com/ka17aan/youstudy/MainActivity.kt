package com.ka17aan.youstudy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.screens.*
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import com.ka17aan.youstudy.ui.theme.YouStudyTheme

enum class NavTab(val label: String, val icon: ImageVector) {
    FOCUS("Focus", Icons.Rounded.Timer),
    PLANNER("Syllabus", Icons.Rounded.BarChart),
    BLOCKER("Blocker", Icons.Rounded.Shield),
    RECALL("Recall", Icons.Rounded.Psychology),
    ABOUT("About", Icons.Rounded.Info)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        StudyPrefs.loadIntoRepository(this)
        if (StudyRepository.remindersEnabled) {
            StudyReminderReceiver.scheduleDailyReminders(this)
        }

        setContent {
            YouStudyTheme(darkTheme = StudyRepository.isDarkTheme) {
                val colors = LocalStudyColors.current
                var showSplash by remember { mutableStateOf(true) }
                var showSetupDialog by remember { mutableStateOf(!StudyRepository.hasCompletedOnboarding) }
                var currentTab by remember { mutableStateOf(NavTab.FOCUS) }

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
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                                        label = { Text(tab.label) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = colors.accent,
                                            selectedTextColor = colors.accent,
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
                            AnimatedContent(
                                targetState = currentTab,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "screen_transition"
                            ) { tab ->
                                when (tab) {
                                    NavTab.FOCUS -> FocusTimerScreen(onOpenSetup = { showSetupDialog = true })
                                    NavTab.PLANNER -> PlannerAnalyticsScreen()
                                    NavTab.BLOCKER -> BlockerScreen(onOpenSetup = { showSetupDialog = true })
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
