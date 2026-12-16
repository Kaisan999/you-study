package com.ka17aan.youstudy.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
    val isBlocked: Boolean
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
    val targetClass: String,
    val masteryLevel: Int = 0 // 0=New, 1=Learning, 2=Mastered
)

data class PlaylistVideo(
    val videoId: String,
    val title: String,
    val publishedAt: String,
    val playlistTitle: String,
    val playlistId: String = ""
)

data class YouTubeSearchResult(
    val videoId: String,
    val title: String,
    val channel: String,
    val duration: String,
    val isShort: Boolean = false
)

data class WatchHistoryItem(
    val videoId: String,
    val title: String,
    val sourceLabel: String,
    val watchedAtMillis: Long,
    val playlistId: String = ""
)

data class PlaylistTarget(
    val playlistId: String,
    val playlistTitle: String,
    val targetDateIso: String
)

data class VideoNoteTag(
    val videoId: String,
    val videoTitle: String,
    val timestamp: String,
    val tag: String,
    val noteText: String
)

data class VideoScreenshot(
    val localPath: String,
    val videoTitle: String,
    val chapter: String,
    val detectedInfo: String
)

data class TestResultRecord(
    val chapter: String,
    val subject: String,
    val scoredMarks: Int,
    val totalMarks: Int
)

data class XpRankInfo(
    val rankTitle: String,
    val level: Int,
    val progressToNext: Float,
    val nextLevelXp: Int
)

object StudyRepository {
    var isDarkTheme by mutableStateOf(false)
    var hasCompletedOnboarding by mutableStateOf(false)

    var selectedClass by mutableStateOf("Class 12")
    val availableClasses = listOf("Class 10", "Class 12")

    var selectedBoard by mutableStateOf("CBSE")
    val availableBoards = listOf("CBSE", "Bihar Board")

    var isSessionActive by mutableStateOf(false)
    var isStrictMode by mutableStateOf(false)
    var blockReelsAndShorts by mutableStateOf(true)
    var hideShorts by mutableStateOf(true)
    var showVideoPlaylist by mutableStateOf(true)
    var remindersEnabled by mutableStateOf(true)
    var timerMode by mutableStateOf(TimerMode.POMODORO)
    var selectedMinutes by mutableIntStateOf(25)
    var totalSeconds by mutableIntStateOf(25 * 60)
    var remainingSeconds by mutableIntStateOf(25 * 60)
    var elapsedSeconds by mutableIntStateOf(0)
    var sessionEndTimeMillis by mutableLongStateOf(0L)

    var streakDays by mutableIntStateOf(0)
    var lastStudyDateIso by mutableStateOf("")
    var focusXp by mutableIntStateOf(0)
    var todayMinutesStudied by mutableIntStateOf(0)
    var dailyGoalMinutes by mutableIntStateOf(120)
    var pickupsBlocked by mutableIntStateOf(0)
    var activeFocusSubject by mutableStateOf("Physics")

    var selectedSound by mutableStateOf("Silent")
    var isAudioPlaying by mutableStateOf(false)
    var audioVolume by mutableFloatStateOf(0.7f)
    var syncAudioWithTimer by mutableStateOf(true)

    var lastWatchedVideoTitle by mutableStateOf("")
    var lastYouTubeAppVideoTitle by mutableStateOf("")
    var activeStudyChapter by mutableStateOf("General Study Notes")
    var autoArrangeScreenshots by mutableStateOf(true)
    var sharedVideoRequest by mutableStateOf<PlaylistVideo?>(null)
    var openWatchTabTrigger by mutableIntStateOf(0)

    val completedChapterIds = mutableStateListOf<String>()
    val playlistVideos = mutableStateListOf<PlaylistVideo>()
    val watchedVideoIds = mutableStateListOf<String>()
    val watchHistory = mutableStateListOf<WatchHistoryItem>()
    val playlistTargets = mutableStateListOf<PlaylistTarget>()
    val videoProgressMap = mutableStateMapOf<String, Int>()
    val subjectMinutes = mutableStateMapOf<String, Int>()
    val videoNotes = mutableStateListOf<VideoNoteTag>()
    val videoScreenshots = mutableStateListOf<VideoScreenshot>()
    val testResults = mutableStateListOf<TestResultRecord>()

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

    val flashcards = mutableStateListOf(
        FlashcardItem("Light: Power of Lens SI unit?", "Dioptre (D) = 1 / f(in meters)", "Science", "Class 10"),
        FlashcardItem("Quadratic Formula for ax²+bx+c=0?", "x = [-b ± √(b² - 4ac)] / 2a", "Mathematics", "Class 10"),
        FlashcardItem("SI unit of Electric Flux?", "N·m²/C or Volt-meter (V·m)", "Physics", "Class 12"),
        FlashcardItem("First Order Half-Life formula?", "t₁/₂ = 0.693 / k", "Chemistry", "Class 12"),
        FlashcardItem("∫ dx / (1 + x²) equals?", "tan⁻¹(x) + C", "Mathematics", "Class 12")
    )

    fun resetTimerDuration(minutes: Int) {
        selectedMinutes = minutes
        totalSeconds = minutes * 60
        remainingSeconds = minutes * 60
        elapsedSeconds = 0
        sessionEndTimeMillis = 0L
    }

    fun getXpRankInfo(): XpRankInfo {
        val xp = focusXp.coerceAtLeast(0)
        val level = (xp / 150) + 1
        val currentLevelBase = (level - 1) * 150
        val nextLevelXp = level * 150
        val progress = ((xp - currentLevelBase).toFloat() / 150f).coerceIn(0f, 1f)
        val rank = when {
            level >= 20 -> "Grandmaster Scholar"
            level >= 12 -> "Board Topper"
            level >= 7 -> "Deep Thinker"
            level >= 3 -> "Focused Learner"
            else -> "Apprentice"
        }
        return XpRankInfo(rank, level, progress, nextLevelXp)
    }

    fun availableSubjectsForClass(): List<String> =
        if (selectedClass == "Class 10") {
            listOf("Mathematics", "Science", "Social Science", "English", "Hindi")
        } else {
            listOf("Physics", "Chemistry", "Mathematics", "Biology", "English")
        }
}
