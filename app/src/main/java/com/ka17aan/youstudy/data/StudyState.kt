package com.ka17aan.youstudy.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
    val subject: String
)

data class StudyQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val subject: String
)

data class FocusSchedule(
    val title: String,
    val timeWindow: String,
    val isEnabled: Boolean
)

object StudyRepository {
    var isSessionActive by mutableStateOf(false)
    var isStrictMode by mutableStateOf(true)
    var blockReelsAndShorts by mutableStateOf(true)
    var timerMode by mutableStateOf(TimerMode.POMODORO)
    var selectedMinutes by mutableIntStateOf(25)

    var focusQualityScore by mutableIntStateOf(95)
    var streakDays by mutableIntStateOf(12)
    var focusXp by mutableIntStateOf(680)
    var todayMinutesStudied by mutableIntStateOf(145)
    var dailyGoalMinutes by mutableIntStateOf(240)
    var pickupsBlocked by mutableIntStateOf(18)
    var selectedSound by mutableStateOf("Soft Rain")

    val weeklyHours = listOf(
        "Mon" to 3.2f,
        "Tue" to 4.5f,
        "Wed" to 2.8f,
        "Thu" to 5.1f,
        "Fri" to 4.0f,
        "Sat" to 5.8f,
        "Sun" to 2.4f
    )

    val studyTasks = mutableStateListOf(
        StudyTask(1, "Electrostatics & Gauss Law PYQs", "Physics", 60, false),
        StudyTask(2, "Organic Chemistry Mechanisms", "Chemistry", 45, true),
        StudyTask(3, "Definite Integration Practice", "Maths", 50, false)
    )

    val blockedApps = mutableStateListOf(
        BlockedAppItem("Instagram (Reels & Feed)", "com.instagram.android", true),
        BlockedAppItem("YouTube (Shorts)", "com.google.android.youtube", true),
        BlockedAppItem("Snapchat", "com.snapchat.android", true),
        BlockedAppItem("X (Twitter)", "com.twitter.android", false),
        BlockedAppItem("Facebook", "com.facebook.katana", false)
    )

    val whitelistedChannels = mutableStateListOf(
        "Physics Wallah",
        "Khan Academy",
        "MIT OpenCourseWare",
        "Unacademy JEE/NEET"
    )

    val schedules = mutableStateListOf(
        FocusSchedule("Morning Deep Study", "06:00 AM - 09:00 AM", true),
        FocusSchedule("Night Revision Lock", "09:30 PM - 11:30 PM", false)
    )

    val flashcards = mutableStateListOf(
        FlashcardItem(
            "What is the SI unit of Electric Flux?",
            "N·m²/C (Newton meter squared per Coulomb) or Volt-meter (V·m)",
            "Physics"
        ),
        FlashcardItem(
            "What does FSRS stand for in Spaced Repetition?",
            "Free Spaced Repetition Scheduler — adapts intervals based on your memory stability.",
            "Study Science"
        ),
        FlashcardItem(
            "Derivative of ln(x) with respect to x?",
            "1 / x  (for x > 0)",
            "Mathematics"
        )
    )

    val quizQuestions = listOf(
        StudyQuestion(
            question = "Active Recall aur Spaced Repetition se memory retention kitna improve hota hai?",
            options = listOf("Koi farq nahi", "2x se 3x zyada", "Sirf 5%", "Kam ho jata hai"),
            correctIndex = 1,
            subject = "Study Science"
        ),
        StudyQuestion(
            question = "Newton's Second Law of Motion ka formula kya hai?",
            options = listOf("F = m / a", "E = mc²", "F = m × a", "P = V × I"),
            correctIndex = 2,
            subject = "Physics"
        ),
        StudyQuestion(
            question = "Pomodoro technique me ek standard deep-focus block kitne minute ka hota hai?",
            options = listOf("5 minutes", "25 minutes", "120 minutes", "2 minutes"),
            correctIndex = 1,
            subject = "Productivity"
        )
    )
}
