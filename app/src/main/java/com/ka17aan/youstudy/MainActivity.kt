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
import com.ka17aan.youstudy.ui.screens.AboutScreen
import com.ka17aan.youstudy.ui.screens.BlockerScreen
import com.ka17aan.youstudy.ui.screens.FocusTimerScreen
import com.ka17aan.youstudy.ui.screens.PlannerAnalyticsScreen
import com.ka17aan.youstudy.ui.screens.QuizUnlockScreen
import com.ka17aan.youstudy.ui.theme.*

enum class NavTab(val label: String, val icon: ImageVector) {
    FOCUS("Focus", Icons.Rounded.Timer),
    PLANNER("Planner", Icons.Rounded.BarChart),
    BLOCKER("Blocker", Icons.Rounded.Shield),
    RECALL("Recall", Icons.Rounded.Psychology),
    ABOUT("About", Icons.Rounded.Info)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            YouStudyTheme {
                var currentTab by remember { mutableStateOf(NavTab.FOCUS) }

                Scaffold(
                    containerColor = CharcoalBg,
                    bottomBar = {
                        NavigationBar(containerColor = CardSurface) {
                            NavTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = WarmGoldAccent,
                                        selectedTextColor = WarmGoldAccent,
                                        unselectedIconColor = MutedTextSecondary,
                                        unselectedTextColor = MutedTextSecondary,
                                        indicatorColor = ElevatedSurface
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
                                NavTab.FOCUS -> FocusTimerScreen()
                                NavTab.PLANNER -> PlannerAnalyticsScreen()
                                NavTab.BLOCKER -> BlockerScreen()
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
