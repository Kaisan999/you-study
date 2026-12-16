package com.ka17aan.youstudy.data

import android.content.Context
import android.content.SharedPreferences

object StudyPrefs {
    private const val PREFS_NAME = "you_study_prefs_v6"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadIntoRepository(context: Context) {
        val p = prefs(context)
        StudyRepository.isDarkTheme = p.getBoolean("dark_theme", false)
        val loadedClass = p.getString("selected_class", "Class 12") ?: "Class 12"
        StudyRepository.selectedClass = if (loadedClass == "Class 10" || loadedClass == "Class 12") loadedClass else "Class 12"
        StudyRepository.autoArrangeScreenshots = p.getBoolean("auto_arrange_shots", true)
        StudyRepository.activeStudyChapter = p.getString("active_study_chapter", "General Study Notes") ?: "General Study Notes"

        val rawProg = p.getString("video_progress_raw", "") ?: ""
        StudyRepository.videoProgressMap.clear()
        rawProg.split(";").filter { it.contains(":") }.forEach { pair ->
            val kv = pair.split(":")
            if (kv.size == 2) StudyRepository.videoProgressMap[kv[0]] = kv[1].toIntOrNull() ?: 0
        }
        StudyRepository.selectedBoard = p.getString("selected_board", "CBSE") ?: "CBSE"
        StudyRepository.streakDays = p.getInt("streak_days", 0)
        StudyRepository.focusXp = p.getInt("focus_xp", 0)
        StudyRepository.todayMinutesStudied = p.getInt("today_minutes", 0)
        StudyRepository.dailyGoalMinutes = p.getInt("daily_goal", 120)
        StudyRepository.pickupsBlocked = p.getInt("pickups_blocked", 0)
        StudyRepository.isStrictMode = p.getBoolean("strict_mode", false)
        StudyRepository.blockReelsAndShorts = p.getBoolean("block_reels", true)
        StudyRepository.hideShorts = p.getBoolean("hide_shorts", true)
        StudyRepository.showVideoPlaylist = p.getBoolean("show_video_playlist", true)
        StudyRepository.remindersEnabled = p.getBoolean("reminders_enabled", true)
        val savedEnd = p.getLong("session_end_millis", 0L)
        if (p.getBoolean("is_session_active", false) && savedEnd > System.currentTimeMillis()) {
            StudyRepository.isSessionActive = true
            StudyRepository.sessionEndTimeMillis = savedEnd
            StudyRepository.remainingSeconds = ((savedEnd - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(1)
        }
        val blockedCsv = p.getString("blocked_packages_csv", "") ?: ""
        if (blockedCsv.isNotBlank()) {
            val blockedSet = blockedCsv.split(",").filter { it.isNotBlank() }.toSet()
            for (i in StudyRepository.blockedApps.indices) {
                val app = StudyRepository.blockedApps[i]
                StudyRepository.blockedApps[i] = app.copy(isBlocked = blockedSet.contains(app.packageName))
            }
        }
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

        val watchedCsv = p.getString("watched_video_ids", "") ?: ""
        StudyRepository.watchedVideoIds.clear()
        watchedCsv.split(",").filter { it.isNotBlank() }.forEach {
            StudyRepository.watchedVideoIds.add(it)
        }

        val rawVideos = p.getString("playlist_videos_raw", "") ?: ""
        StudyRepository.playlistVideos.clear()
        rawVideos.split(";;").filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split("||")
            if (parts.size >= 4) {
                StudyRepository.playlistVideos.add(
                    PlaylistVideo(parts[0], parts[1], parts[2], parts[3], parts.getOrElse(4) { "" })
                )
            }
        }

        val rawTargets = p.getString("playlist_targets_raw", "") ?: ""
        StudyRepository.playlistTargets.clear()
        rawTargets.split(";;").filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split("||")
            if (parts.size >= 3) {
                StudyRepository.playlistTargets.add(PlaylistTarget(parts[0], parts[1], parts[2]))
            }
        }

        val rawHistory = p.getString("watch_history_raw", "") ?: ""
        StudyRepository.watchHistory.clear()
        rawHistory.split(";;").filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split("||")
            if (parts.size >= 4) {
                StudyRepository.watchHistory.add(
                    WatchHistoryItem(
                        parts[0],
                        parts[1],
                        parts[2],
                        parts[3].toLongOrNull() ?: 0L,
                        parts.getOrElse(4) { "" }
                    )
                )
            }
        }

        val rawNotes = p.getString("video_notes_raw", "") ?: ""
        StudyRepository.videoNotes.clear()
        rawNotes.split(";;").filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split("||")
            if (parts.size >= 5) {
                StudyRepository.videoNotes.add(
                    VideoNoteTag(parts[0], parts[1], parts[2], parts[3], parts[4])
                )
            }
        }

        val rawShots = p.getString("video_screenshots_raw", "") ?: ""
        StudyRepository.videoScreenshots.clear()
        rawShots.split(";;").filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split("||")
            if (parts.size >= 4) {
                StudyRepository.videoScreenshots.add(
                    VideoScreenshot(parts[0], parts[1], parts[2], parts[3])
                )
            }
        }

        val rawTests = p.getString("test_scores_raw", "") ?: ""
        StudyRepository.testResults.clear()
        rawTests.split(";;").filter { it.isNotBlank() }.forEach { row ->
            val parts = row.split("||")
            if (parts.size >= 4) {
                StudyRepository.testResults.add(
                    TestResultRecord(parts[0], parts[1], parts[2].toIntOrNull() ?: 0, parts[3].toIntOrNull() ?: 100)
                )
            }
        }
    }

    fun saveStats(context: Context) {
        val rawVideos = StudyRepository.playlistVideos.joinToString(";;") {
            "${it.videoId}||${clean(it.title)}||${it.publishedAt}||${clean(it.playlistTitle)}||${clean(it.playlistId)}"
        }
        val rawTargets = StudyRepository.playlistTargets.joinToString(";;") {
            "${clean(it.playlistId)}||${clean(it.playlistTitle)}||${clean(it.targetDateIso)}"
        }
        val rawHistory = StudyRepository.watchHistory.take(100).joinToString(";;") {
            "${it.videoId}||${clean(it.title)}||${clean(it.sourceLabel)}||${it.watchedAtMillis}||${clean(it.playlistId)}"
        }
        val rawNotes = StudyRepository.videoNotes.joinToString(";;") {
            "${it.videoId}||${clean(it.videoTitle)}||${clean(it.timestamp)}||${clean(it.tag)}||${clean(it.noteText)}"
        }
        val rawShots = StudyRepository.videoScreenshots.joinToString(";;") {
            "${it.localPath}||${clean(it.videoTitle)}||${clean(it.chapter)}||${clean(it.detectedInfo)}"
        }
        val rawTests = StudyRepository.testResults.joinToString(";;") {
            "${clean(it.chapter)}||${clean(it.subject)}||${it.scoredMarks}||${it.totalMarks}"
        }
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
            putBoolean("hide_shorts", StudyRepository.hideShorts)
            putBoolean("show_video_playlist", StudyRepository.showVideoPlaylist)
            putBoolean("reminders_enabled", StudyRepository.remindersEnabled)
            putBoolean("is_session_active", StudyRepository.isSessionActive)
            putLong("session_end_millis", StudyRepository.sessionEndTimeMillis)
            putString("blocked_packages_csv", StudyRepository.blockedApps.filter { it.isBlocked }.joinToString(",") { it.packageName })
            putBoolean("onboarding_done", StudyRepository.hasCompletedOnboarding)
            putString("completed_chapters", StudyRepository.completedChapterIds.joinToString(","))
            putString("watched_video_ids", StudyRepository.watchedVideoIds.joinToString(","))
            putString("playlist_videos_raw", rawVideos)
            putString("playlist_targets_raw", rawTargets)
            putString("watch_history_raw", rawHistory)
            putBoolean("auto_arrange_shots", StudyRepository.autoArrangeScreenshots)
            putString("active_study_chapter", StudyRepository.activeStudyChapter)
            putString("video_progress_raw", StudyRepository.videoProgressMap.entries.joinToString(";") { "${it.key}:${it.value}" })
            putString("video_notes_raw", rawNotes)
            putString("video_screenshots_raw", rawShots)
            putString("test_scores_raw", rawTests)
            StudyRepository.weeklyMinutes.forEach { (day, mins) ->
                putInt("week_$day", mins)
            }
            apply()
        }
    }

    private fun clean(s: String): String = s.replace("||", " ").replace(";;", " ")

    fun isTargetPending(context: Context): Boolean {
        val p = prefs(context)
        return p.getInt("today_minutes", 0) < p.getInt("daily_goal", 120)
    }

    fun getTodayStudied(context: Context): Int = prefs(context).getInt("today_minutes", 0)
    fun getDailyGoal(context: Context): Int = prefs(context).getInt("daily_goal", 120)

    fun getPlaylistTargetSummary(context: Context): String {
        val p = prefs(context)
        val rawTargets = p.getString("playlist_targets_raw", "") ?: ""
        if (rawTargets.isBlank()) return ""
        val watched = (p.getString("watched_video_ids", "") ?: "").split(",").filter { it.isNotBlank() }.toSet()
        val rawVideos = p.getString("playlist_videos_raw", "") ?: ""
        val videos = rawVideos.split(";;").filter { it.isNotBlank() }.mapNotNull { row ->
            val parts = row.split("||")
            if (parts.size >= 4) Triple(parts[0], parts[3], parts.getOrElse(4) { "" }) else null
        }
        val firstTarget = rawTargets.split(";;").firstOrNull { it.isNotBlank() }?.split("||") ?: return ""
        if (firstTarget.size < 3) return ""
        val pid = firstTarget[0]
        val pTitle = firstTarget[1]
        val targetDate = firstTarget[2]
        val remaining = videos.count { (vidId, title, listId) ->
            !watched.contains(vidId) && (listId == pid || title == pTitle)
        }
        return if (remaining > 0) "$pTitle: $remaining lectures left (Target: $targetDate)" else ""
    }
}
