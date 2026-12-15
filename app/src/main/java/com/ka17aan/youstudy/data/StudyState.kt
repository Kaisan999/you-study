package com.ka17aan.youstudy.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class TimerMode(val label: String) {
    POMODORO("Pomodoro"),
    DEEP_FLOW("Deep Flow"),
    STOPWATCH("Stopwatch")
}

data class BlockedAppItem(
    val name: String,
    val packageName: String,
    val isBlocked: Boolean = true
)

data class StudyTask(
    val id: Int,
    val title: String,
    val subject: String,
    val targetMinutes: Int,
    val isDone: Boolean = false
)

data class FlashcardItem(
    val front: String,
    val back: String,
    val subject: String,
    val targetClass: String
)

data class StudyQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val chapter: String,
    val targetClass: String
)

object StudyRepository {
    var isDarkTheme by mutableStateOf(true)
    var hasCompletedOnboarding by mutableStateOf(false)

    var selectedClass by mutableStateOf("Class 10")
    val availableClasses = listOf("Class 10", "Class 11", "Class 12")

    var selectedBoard by mutableStateOf("CBSE")
    val availableBoards = listOf("CBSE", "Bihar Board")

    // Persistent Timer State
    var isSessionActive by mutableStateOf(false)
    var isStrictMode by mutableStateOf(false)
    var blockReelsAndShorts by mutableStateOf(true)
    var remindersEnabled by mutableStateOf(true)
    var timerMode by mutableStateOf(TimerMode.POMODORO)
    var selectedMinutes by mutableIntStateOf(25)
    var totalSeconds by mutableIntStateOf(25 * 60)
    var remainingSeconds by mutableIntStateOf(25 * 60)
    var elapsedSeconds by mutableIntStateOf(0)
    var sessionEndTimeMillis by mutableLongStateOf(0L)

    // Real Stats Only
    var streakDays by mutableIntStateOf(0)
    var focusXp by mutableIntStateOf(0)
    var todayMinutesStudied by mutableIntStateOf(0)
    var dailyGoalMinutes by mutableIntStateOf(120)
    var pickupsBlocked by mutableIntStateOf(0)

    var selectedSound by mutableStateOf("Silent")
    var isAudioPlaying by mutableStateOf(false)

    val completedChapterIds = mutableStateListOf<String>()

    val weeklyMinutes = mutableStateListOf(
        "Mon" to 0, "Tue" to 0, "Wed" to 0, "Thu" to 0, "Fri" to 0, "Sat" to 0, "Sun" to 0
    )

    val studyTasks = mutableStateListOf<StudyTask>()

    val blockedApps = mutableStateListOf(
        BlockedAppItem("Instagram (Reels & Feed)", "com.instagram.android", true),
        BlockedAppItem("YouTube (Full & Shorts)", "com.google.android.youtube", true),
        BlockedAppItem("Snapchat", "com.snapchat.android", true),
        BlockedAppItem("X (Twitter)", "com.twitter.android", false),
        BlockedAppItem("Facebook", "com.facebook.katana", false)
    )

    val whitelistedChannels = mutableStateListOf(
        "Physics Wallah",
        "Khan Academy",
        "Bihar Board Study"
    )

    val flashcards = mutableStateListOf(
        FlashcardItem("Light: Power of Lens SI unit?", "Dioptre (D) = 1 / f(in meters)", "Science", "Class 10"),
        FlashcardItem("Sum of zeroes of ax² + bx + c?", "-b / a  |  Product = c / a", "Maths", "Class 10"),
        FlashcardItem("Work-Energy Theorem statement?", "Work done by net force = Change in Kinetic Energy (ΔK)", "Physics", "Class 11"),
        FlashcardItem("pH + pOH at 298K?", "14", "Chemistry", "Class 11"),
        FlashcardItem("SI unit of Electric Flux?", "N·m²/C or Volt-meter (V·m)", "Physics", "Class 12"),
        FlashcardItem("Kohlrausch's Law use?", "Limiting molar conductivity of weak electrolytes nikalne me", "Chemistry", "Class 12")
    )

    fun resetTimerDuration(minutes: Int) {
        selectedMinutes = minutes
        totalSeconds = minutes * 60
        remainingSeconds = minutes * 60
        elapsedSeconds = 0
        sessionEndTimeMillis = 0L
    }
}
