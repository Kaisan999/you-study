package com.ka17aan.youstudy.data

import android.content.Context
import android.content.SharedPreferences

object StudyPrefs {
    private const val PREFS_NAME = "you_study_prefs"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadIntoRepository(context: Context) {
        val p = prefs(context)
        StudyRepository.isDarkTheme = p.getBoolean("dark_theme", true)
        StudyRepository.selectedClass = p.getString("selected_class", "Class 10") ?: "Class 10"
        StudyRepository.selectedBoard = p.getString("selected_board", "CBSE") ?: "CBSE"
        StudyRepository.streakDays = p.getInt("streak_days", 0)
        StudyRepository.focusXp = p.getInt("focus_xp", 0)
        StudyRepository.todayMinutesStudied = p.getInt("today_minutes", 0)
        StudyRepository.dailyGoalMinutes = p.getInt("daily_goal", 120)
        StudyRepository.pickupsBlocked = p.getInt("pickups_blocked", 0)
        StudyRepository.isStrictMode = p.getBoolean("strict_mode", false)
        StudyRepository.blockReelsAndShorts = p.getBoolean("block_reels", true)
        StudyRepository.remindersEnabled = p.getBoolean("reminders_enabled", true)
        StudyRepository.hasCompletedOnboarding = p.getBoolean("onboarding_done", false)

        val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
        StudyRepository.weeklyMinutes.clear()
        days.forEach { d ->
            StudyRepository.weeklyMinutes.add(d to p.getInt("week_$d", 0))
        }

        val completedCsv = p.getString("completed_chapters", "") ?: ""
        StudyRepository.completedChapterIds.clear()
        completedCsv.split(",").filter { it.isNotBlank() }.forEach {
            StudyRepository.completedChapterIds.add(it)
        }
    }

    fun saveStats(context: Context) {
        prefs(context).edit().apply {
            putBoolean("dark_theme", StudyRepository.isDarkTheme)
            putString("selected_class", StudyRepository.selectedClass)
            putString("selected_board", StudyRepository.selectedBoard)
            putInt("streak_days", StudyRepository.streakDays)
            putInt("focus_xp", StudyRepository.focusXp)
            putInt("today_minutes", StudyRepository.todayMinutesStudied)
            putInt("daily_goal", StudyRepository.dailyGoalMinutes)
            putInt("pickups_blocked", StudyRepository.pickupsBlocked)
            putBoolean("strict_mode", StudyRepository.isStrictMode)
            putBoolean("block_reels", StudyRepository.blockReelsAndShorts)
            putBoolean("reminders_enabled", StudyRepository.remindersEnabled)
            putBoolean("onboarding_done", StudyRepository.hasCompletedOnboarding)
            putString("completed_chapters", StudyRepository.completedChapterIds.joinToString(","))
            StudyRepository.weeklyMinutes.forEach { (day, mins) ->
                putInt("week_$day", mins)
            }
            apply()
        }
    }

    fun isTargetPending(context: Context): Boolean {
        val p = prefs(context)
        val studied = p.getInt("today_minutes", 0)
        val goal = p.getInt("daily_goal", 120)
        return studied < goal
    }

    fun getTodayStudied(context: Context): Int = prefs(context).getInt("today_minutes", 0)
    fun getDailyGoal(context: Context): Int = prefs(context).getInt("daily_goal", 120)
}
