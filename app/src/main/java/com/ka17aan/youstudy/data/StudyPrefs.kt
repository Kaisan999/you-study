package com.ka17aan.youstudy.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object StudyPrefs {
    private const val PREFS_NAME = "you_study_prefs_v6"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun todayIso(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayIso(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    @Synchronized
    fun loadIntoRepository(context: Context) {
        val p = prefs(context)
        StudyRepository.isDarkTheme = p.getBoolean("dark_theme", false)
        val loadedClass = p.getString("selected_class", "Class 12") ?: "Class 12"
        StudyRepository.selectedClass = if (loadedClass == "Class 10" || loadedClass == "Class 12") loadedClass else "Class 12"
        StudyRepository.autoArrangeScreenshots = p.getBoolean("auto_arrange_shots", true)
        StudyRepository.activeStudyChapter = p.getString("active_study_chapter", "General Study Notes") ?: "General Study Notes"
        StudyRepository.activeFocusSubject = p.getString("active_focus_subject", "Physics") ?: "Physics"
        StudyRepository.audioVolume = p.getFloat("audio_volume", 0.7f).coerceIn(0f, 1f)
        StudyRepository.syncAudioWithTimer = p.getBoolean("sync_audio_timer", true)

        // Video progress map (JSON or legacy)
        val rawProg = p.getString("video_progress_raw", "") ?: ""
        StudyRepository.videoProgressMap.clear()
        if (rawProg.trimStart().startsWith("{")) {
            try {
                val obj = JSONObject(rawProg)
                obj.keys().forEach { k -> StudyRepository.videoProgressMap[k] = obj.optInt(k, 0) }
            } catch (_: Exception) {}
        } else {
            rawProg.split(";").filter { it.contains(":") }.forEach { pair ->
                val kv = pair.split(":")
                if (kv.size == 2) StudyRepository.videoProgressMap[kv[0]] = kv[1].toIntOrNull() ?: 0
            }
        }

        // Video resume positions map
        val rawPos = p.getString("video_positions_json", "") ?: ""
        StudyRepository.videoPositionSecondsMap.clear()
        if (rawPos.trimStart().startsWith("{")) {
            try {
                val obj = JSONObject(rawPos)
                obj.keys().forEach { k -> StudyRepository.videoPositionSecondsMap[k] = obj.optInt(k, 0) }
            } catch (_: Exception) {}
        }

        // Subject minutes map
        val rawSubj = p.getString("subject_minutes_json", "") ?: ""
        StudyRepository.subjectMinutes.clear()
        if (rawSubj.trimStart().startsWith("{")) {
            try {
                val obj = JSONObject(rawSubj)
                obj.keys().forEach { k -> StudyRepository.subjectMinutes[k] = obj.optInt(k, 0) }
            } catch (_: Exception) {}
        }

        StudyRepository.selectedBoard = p.getString("selected_board", "CBSE") ?: "CBSE"
        StudyRepository.streakDays = p.getInt("streak_days", 0)
        StudyRepository.lastStudyDateIso = p.getString("last_study_date_iso", "") ?: ""
        StudyRepository.streakFreezesLeft = p.getInt("streak_freezes_left", 2).coerceIn(0, 5)
        StudyRepository.blockYouTubeShorts = p.getBoolean("block_yt_shorts", true)
        StudyRepository.blockInstagramReels = p.getBoolean("block_ig_reels", true)
        StudyRepository.blockSnapchatSpotlight = p.getBoolean("block_snap_spotlight", true)
        StudyRepository.blockFacebookReels = p.getBoolean("block_fb_reels", true)
        StudyRepository.blockSplitScreen = p.getBoolean("block_split_screen", true)
        StudyRepository.blockFloatingWindows = p.getBoolean("block_floating_windows", true)
        StudyRepository.uninstallProtectionEnabled = p.getBoolean("uninstall_protection_enabled", false)
        StudyRepository.blockAdultContent = p.getBoolean("block_adult_content", true)
        StudyRepository.focusBreakCount = p.getInt("focus_break_count", 1).coerceIn(0, 5)
        StudyRepository.focusBreakMinutes = p.getInt("focus_break_minutes", 5).coerceIn(1, 30)
        StudyRepository.youtubeStudyMode = p.getBoolean("youtube_study_mode", false)
        StudyRepository.blockHomeScreenDuringFocus = p.getBoolean("block_home_screen_focus", false)
        val rawLimits = p.getString("app_daily_limits_json", "") ?: ""
        StudyRepository.appDailyLimitsMinutes.clear()
        if (rawLimits.trimStart().startsWith("{")) {
            try {
                val obj = JSONObject(rawLimits)
                obj.keys().forEach { k -> StudyRepository.appDailyLimitsMinutes[k] = obj.optInt(k, 0) }
            } catch (_: Exception) {}
        }
        val rawSites = p.getString("blocked_websites_csv", "") ?: ""
        if (rawSites.isNotBlank()) {
            StudyRepository.blockedWebsites.clear()
            rawSites.split(",").map { it.trim() }.filter { it.isNotBlank() }.forEach {
                StudyRepository.blockedWebsites.add(it)
            }
        }
        StudyRepository.focusXp = p.getInt("focus_xp", 0)
        StudyRepository.todayMinutesStudied = p.getInt("today_minutes", 0)
        StudyRepository.dailyGoalMinutes = p.getInt("daily_goal", 120)
        StudyRepository.pickupsBlocked = p.getInt("pickups_blocked", 0)
        StudyRepository.isStrictMode = p.getBoolean("strict_mode", false)
        StudyRepository.strictPinHash = p.getString("strict_pin_hash", "") ?: ""
        StudyRepository.strictPinSalt = p.getString("strict_pin_salt", "") ?: ""
        StudyRepository.hapticsEnabled = p.getBoolean("haptics_enabled", true)
        StudyRepository.examDateIso = p.getString("exam_date_iso", "2027-02-15") ?: "2027-02-15"
        StudyRepository.isSingleSubjectMode = p.getBoolean("single_subject_mode", false)
        StudyRepository.focusTargetSubject = p.getString("focus_target_subject", "Mathematics") ?: "Mathematics"
        StudyRepository.blockReelsAndShorts = p.getBoolean("block_reels", true)
        StudyRepository.hideShorts = p.getBoolean("hide_shorts", true)
        StudyRepository.showVideoPlaylist = p.getBoolean("show_video_playlist", true)
        StudyRepository.remindersEnabled = p.getBoolean("reminders_enabled", true)

        rolloverDayIfNeeded(context, saveAfter = false)

        val savedEnd = p.getLong("session_end_millis", 0L)
        if (p.getBoolean("is_session_active", false) && savedEnd > System.currentTimeMillis()) {
            StudyRepository.isSessionActive = true
            StudyRepository.sessionEndTimeMillis = savedEnd
            StudyRepository.remainingSeconds = ((savedEnd - System.currentTimeMillis()) / 1000L).toInt().coerceAtLeast(1)
        }

        // Blocked apps (JSON preferred, legacy fallback)
        val blockedJson = p.getString("blocked_apps_json", "") ?: ""
        if (blockedJson.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(blockedJson)
                StudyRepository.blockedApps.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.blockedApps.add(
                        BlockedAppItem(
                            name = o.optString("name"),
                            packageName = o.optString("pkg"),
                            isBlocked = o.optBoolean("blocked", false)
                        )
                    )
                }
            } catch (_: Exception) {}
        } else {
            val blockedCsv = p.getString("blocked_packages_csv", "") ?: ""
            if (blockedCsv.isNotBlank()) {
                val blockedSet = blockedCsv.split(",").filter { it.isNotBlank() }.toSet()
                for (i in StudyRepository.blockedApps.indices) {
                    val app = StudyRepository.blockedApps[i]
                    StudyRepository.blockedApps[i] = app.copy(isBlocked = blockedSet.contains(app.packageName))
                }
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

        // Playlist videos
        val rawVideos = p.getString("playlist_videos_raw", "") ?: ""
        StudyRepository.playlistVideos.clear()
        if (rawVideos.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawVideos)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.playlistVideos.add(
                        PlaylistVideo(
                            o.optString("videoId"),
                            o.optString("title"),
                            o.optString("publishedAt"),
                            o.optString("playlistTitle"),
                            o.optString("playlistId")
                        )
                    )
                }
            } catch (_: Exception) {}
        } else {
            rawVideos.split(";;").filter { it.isNotBlank() }.forEach { row ->
                val parts = row.split("||")
                if (parts.size >= 4) {
                    StudyRepository.playlistVideos.add(
                        PlaylistVideo(parts[0], parts[1], parts[2], parts[3], parts.getOrElse(4) { "" })
                    )
                }
            }
        }

        // Playlist targets
        val rawTargets = p.getString("playlist_targets_raw", "") ?: ""
        StudyRepository.playlistTargets.clear()
        if (rawTargets.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawTargets)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.playlistTargets.add(
                        PlaylistTarget(o.optString("playlistId"), o.optString("playlistTitle"), o.optString("targetDateIso"))
                    )
                }
            } catch (_: Exception) {}
        } else {
            rawTargets.split(";;").filter { it.isNotBlank() }.forEach { row ->
                val parts = row.split("||")
                if (parts.size >= 3) {
                    StudyRepository.playlistTargets.add(PlaylistTarget(parts[0], parts[1], parts[2]))
                }
            }
        }

        // Watch history
        val rawHistory = p.getString("watch_history_raw", "") ?: ""
        StudyRepository.watchHistory.clear()
        if (rawHistory.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawHistory)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.watchHistory.add(
                        WatchHistoryItem(
                            o.optString("videoId"),
                            o.optString("title"),
                            o.optString("sourceLabel"),
                            o.optLong("watchedAtMillis", 0L),
                            o.optString("playlistId")
                        )
                    )
                }
            } catch (_: Exception) {}
        } else {
            rawHistory.split(";;").filter { it.isNotBlank() }.forEach { row ->
                val parts = row.split("||")
                if (parts.size >= 4) {
                    StudyRepository.watchHistory.add(
                        WatchHistoryItem(parts[0], parts[1], parts[2], parts[3].toLongOrNull() ?: 0L, parts.getOrElse(4) { "" })
                    )
                }
            }
        }

        // Video notes
        val rawNotes = p.getString("video_notes_raw", "") ?: ""
        StudyRepository.videoNotes.clear()
        if (rawNotes.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawNotes)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.videoNotes.add(
                        VideoNoteTag(o.optString("videoId"), o.optString("videoTitle"), o.optString("timestamp"), o.optString("tag"), o.optString("noteText"))
                    )
                }
            } catch (_: Exception) {}
        } else {
            rawNotes.split(";;").filter { it.isNotBlank() }.forEach { row ->
                val parts = row.split("||")
                if (parts.size >= 5) {
                    StudyRepository.videoNotes.add(VideoNoteTag(parts[0], parts[1], parts[2], parts[3], parts[4]))
                }
            }
        }

        // Video screenshots
        val rawShots = p.getString("video_screenshots_raw", "") ?: ""
        StudyRepository.videoScreenshots.clear()
        if (rawShots.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawShots)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.videoScreenshots.add(
                        VideoScreenshot(o.optString("localPath"), o.optString("videoTitle"), o.optString("chapter"), o.optString("detectedInfo"))
                    )
                }
            } catch (_: Exception) {}
        } else {
            rawShots.split(";;").filter { it.isNotBlank() }.forEach { row ->
                val parts = row.split("||")
                if (parts.size >= 4) {
                    StudyRepository.videoScreenshots.add(VideoScreenshot(parts[0], parts[1], parts[2], parts[3]))
                }
            }
        }

        // Test results
        val rawTests = p.getString("test_scores_raw", "") ?: ""
        StudyRepository.testResults.clear()
        if (rawTests.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawTests)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.testResults.add(
                        TestResultRecord(o.optString("chapter"), o.optString("subject"), o.optInt("scoredMarks", 0), o.optInt("totalMarks", 100))
                    )
                }
            } catch (_: Exception) {}
        } else {
            rawTests.split(";;").filter { it.isNotBlank() }.forEach { row ->
                val parts = row.split("||")
                if (parts.size >= 4) {
                    StudyRepository.testResults.add(
                        TestResultRecord(parts[0], parts[1], parts[2].toIntOrNull() ?: 0, parts[3].toIntOrNull() ?: 100)
                    )
                }
            }
        }

        // Study tasks
        val rawTasks = p.getString("study_tasks_json", "") ?: ""
        if (rawTasks.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawTasks)
                StudyRepository.studyTasks.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.studyTasks.add(
                        StudyTask(o.optInt("id"), o.optString("title"), o.optString("subject"), o.optInt("targetMinutes", 45), o.optBoolean("isDone", false))
                    )
                }
            } catch (_: Exception) {}
        }

        // Custom flashcards
        val rawCards = p.getString("flashcards_json", "") ?: ""
        if (rawCards.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawCards)
                StudyRepository.flashcards.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.flashcards.add(
                        FlashcardItem(o.optString("front"), o.optString("back"), o.optString("subject"), o.optString("targetClass"), o.optInt("mastery", 0), o.optInt("intervalDays", 0), o.optDouble("easeFactor", 2.5).toFloat(), o.optInt("repetitions", 0), o.optLong("nextReviewEpochDay", 0L))
                    )
                }
            } catch (_: Exception) {}
        }
    }

    fun rolloverDayIfNeeded(context: Context, saveAfter: Boolean = true) {
        val today = todayIso()
        val last = StudyRepository.lastStudyDateIso
        if (last.isNotBlank() && last != today) {
            if (last != yesterdayIso()) {
                // Missed a day: auto-consume a Streak Freeze if available
                if (StudyRepository.streakDays > 0 && StudyRepository.streakFreezesLeft > 0) {
                    StudyRepository.streakFreezesLeft--
                    StudyRepository.lastFreezeUsedMsg = "1 freeze used. Your ${StudyRepository.streakDays} day streak is safe"
                } else {
                    StudyRepository.streakDays = 0
                }
            }
            StudyRepository.todayMinutesStudied = 0
            StudyRepository.lastStudyDateIso = today
            if (saveAfter) saveStats(context)
        }
    }

    fun recordStudyCompletion(context: Context, minutes: Int, subject: String) {
        rolloverDayIfNeeded(context, saveAfter = false)
        val today = todayIso()
        val last = StudyRepository.lastStudyDateIso
        if (last != today) {
            StudyRepository.streakDays = if (last == yesterdayIso()) StudyRepository.streakDays + 1 else 1
            StudyRepository.lastStudyDateIso = today
        } else if (StudyRepository.streakDays == 0) {
            StudyRepository.streakDays = 1
        }
        StudyRepository.todayMinutesStudied += minutes
        StudyRepository.focusXp += minutes * 2
        StudyRepository.subjectMinutes[subject] = (StudyRepository.subjectMinutes[subject] ?: 0) + minutes
        saveStats(context)
    }

    @Synchronized
    fun saveStats(context: Context) {
        val videosJson = JSONArray().apply {
            StudyRepository.playlistVideos.forEach {
                put(JSONObject().apply {
                    put("videoId", it.videoId)
                    put("title", it.title)
                    put("publishedAt", it.publishedAt)
                    put("playlistTitle", it.playlistTitle)
                    put("playlistId", it.playlistId)
                })
            }
        }
        val targetsJson = JSONArray().apply {
            StudyRepository.playlistTargets.forEach {
                put(JSONObject().apply {
                    put("playlistId", it.playlistId)
                    put("playlistTitle", it.playlistTitle)
                    put("targetDateIso", it.targetDateIso)
                })
            }
        }
        val historyJson = JSONArray().apply {
            StudyRepository.watchHistory.take(100).forEach {
                put(JSONObject().apply {
                    put("videoId", it.videoId)
                    put("title", it.title)
                    put("sourceLabel", it.sourceLabel)
                    put("watchedAtMillis", it.watchedAtMillis)
                    put("playlistId", it.playlistId)
                })
            }
        }
        val notesJson = JSONArray().apply {
            StudyRepository.videoNotes.forEach {
                put(JSONObject().apply {
                    put("videoId", it.videoId)
                    put("videoTitle", it.videoTitle)
                    put("timestamp", it.timestamp)
                    put("tag", it.tag)
                    put("noteText", it.noteText)
                })
            }
        }
        val shotsJson = JSONArray().apply {
            StudyRepository.videoScreenshots.forEach {
                put(JSONObject().apply {
                    put("localPath", it.localPath)
                    put("videoTitle", it.videoTitle)
                    put("chapter", it.chapter)
                    put("detectedInfo", it.detectedInfo)
                })
            }
        }
        val testsJson = JSONArray().apply {
            StudyRepository.testResults.forEach {
                put(JSONObject().apply {
                    put("chapter", it.chapter)
                    put("subject", it.subject)
                    put("scoredMarks", it.scoredMarks)
                    put("totalMarks", it.totalMarks)
                })
            }
        }
        val blockedJson = JSONArray().apply {
            StudyRepository.blockedApps.forEach {
                put(JSONObject().apply {
                    put("name", it.name)
                    put("pkg", it.packageName)
                    put("blocked", it.isBlocked)
                })
            }
        }
        val tasksJson = JSONArray().apply {
            StudyRepository.studyTasks.forEach {
                put(JSONObject().apply {
                    put("id", it.id)
                    put("title", it.title)
                    put("subject", it.subject)
                    put("targetMinutes", it.targetMinutes)
                    put("isDone", it.isDone)
                })
            }
        }
        val cardsJson = JSONArray().apply {
            StudyRepository.flashcards.forEach {
                put(JSONObject().apply {
                    put("front", it.front)
                    put("back", it.back)
                    put("subject", it.subject)
                    put("targetClass", it.targetClass)
                    put("mastery", it.masteryLevel)
                    put("intervalDays", it.intervalDays)
                    put("easeFactor", it.easeFactor.toDouble())
                    put("repetitions", it.repetitions)
                    put("nextReviewEpochDay", it.nextReviewEpochDay)
                })
            }
        }
        val progJson = JSONObject().apply {
            StudyRepository.videoProgressMap.forEach { (k, v) -> put(k, v) }
        }
        val posJson = JSONObject().apply {
            StudyRepository.videoPositionSecondsMap.forEach { (k, v) -> put(k, v) }
        }
        val subjJson = JSONObject().apply {
            StudyRepository.subjectMinutes.forEach { (k, v) -> put(k, v) }
        }
        val limitsJson = JSONObject().apply {
            StudyRepository.appDailyLimitsMinutes.forEach { (k, v) -> put(k, v) }
        }

        prefs(context).edit().apply {
            putBoolean("dark_theme", StudyRepository.isDarkTheme)
            putString("selected_class", StudyRepository.selectedClass)
            putString("selected_board", StudyRepository.selectedBoard)
            putInt("streak_days", StudyRepository.streakDays)
            putString("last_study_date_iso", StudyRepository.lastStudyDateIso)
            putInt("streak_freezes_left", StudyRepository.streakFreezesLeft)
            putBoolean("block_yt_shorts", StudyRepository.blockYouTubeShorts)
            putBoolean("block_ig_reels", StudyRepository.blockInstagramReels)
            putBoolean("block_snap_spotlight", StudyRepository.blockSnapchatSpotlight)
            putBoolean("block_fb_reels", StudyRepository.blockFacebookReels)
            putBoolean("block_split_screen", StudyRepository.blockSplitScreen)
            putBoolean("block_floating_windows", StudyRepository.blockFloatingWindows)
            putBoolean("uninstall_protection_enabled", StudyRepository.uninstallProtectionEnabled)
            putBoolean("block_adult_content", StudyRepository.blockAdultContent)
            putInt("focus_break_count", StudyRepository.focusBreakCount)
            putInt("focus_break_minutes", StudyRepository.focusBreakMinutes)
            putBoolean("youtube_study_mode", StudyRepository.youtubeStudyMode)
            putBoolean("block_home_screen_focus", StudyRepository.blockHomeScreenDuringFocus)
            putString("app_daily_limits_json", limitsJson.toString())
            putString("blocked_websites_csv", StudyRepository.blockedWebsites.joinToString(","))
            putInt("focus_xp", StudyRepository.focusXp)
            putInt("today_minutes", StudyRepository.todayMinutesStudied)
            putInt("daily_goal", StudyRepository.dailyGoalMinutes)
            putInt("pickups_blocked", StudyRepository.pickupsBlocked)
            putString("active_focus_subject", StudyRepository.activeFocusSubject)
            putFloat("audio_volume", StudyRepository.audioVolume)
            putBoolean("sync_audio_timer", StudyRepository.syncAudioWithTimer)
            putBoolean("strict_mode", StudyRepository.isStrictMode)
            putString("strict_pin_hash", StudyRepository.strictPinHash)
            putString("strict_pin_salt", StudyRepository.strictPinSalt)
            putBoolean("haptics_enabled", StudyRepository.hapticsEnabled)
            putString("exam_date_iso", StudyRepository.examDateIso)
            putBoolean("single_subject_mode", StudyRepository.isSingleSubjectMode)
            putString("focus_target_subject", StudyRepository.focusTargetSubject)
            putString("video_positions_json", posJson.toString())
            putBoolean("block_reels", StudyRepository.blockReelsAndShorts)
            putBoolean("hide_shorts", StudyRepository.hideShorts)
            putBoolean("show_video_playlist", StudyRepository.showVideoPlaylist)
            putBoolean("reminders_enabled", StudyRepository.remindersEnabled)
            putBoolean("is_session_active", StudyRepository.isSessionActive)
            putLong("session_end_millis", StudyRepository.sessionEndTimeMillis)
            putString("blocked_apps_json", blockedJson.toString())
            putString("blocked_packages_csv", StudyRepository.blockedApps.filter { it.isBlocked }.joinToString(",") { it.packageName })
            putBoolean("onboarding_done", StudyRepository.hasCompletedOnboarding)
            putString("completed_chapters", StudyRepository.completedChapterIds.joinToString(","))
            putString("watched_video_ids", StudyRepository.watchedVideoIds.joinToString(","))
            putString("playlist_videos_raw", videosJson.toString())
            putString("playlist_targets_raw", targetsJson.toString())
            putString("watch_history_raw", historyJson.toString())
            putBoolean("auto_arrange_shots", StudyRepository.autoArrangeScreenshots)
            putString("active_study_chapter", StudyRepository.activeStudyChapter)
            putString("video_progress_raw", progJson.toString())
            putString("subject_minutes_json", subjJson.toString())
            putString("video_notes_raw", notesJson.toString())
            putString("video_screenshots_raw", shotsJson.toString())
            putString("test_scores_raw", testsJson.toString())
            putString("study_tasks_json", tasksJson.toString())
            putString("flashcards_json", cardsJson.toString())
            StudyRepository.weeklyMinutes.forEach { (day, mins) ->
                putInt("week_$day", mins)
            }
            apply()
        }
    }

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

        val videos = mutableListOf<Triple<String, String, String>>()
        if (rawVideos.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawVideos)
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    videos.add(Triple(o.optString("videoId"), o.optString("playlistTitle"), o.optString("playlistId")))
                }
            } catch (_: Exception) {}
        } else {
            rawVideos.split(";;").filter { it.isNotBlank() }.forEach { row ->
                val parts = row.split("||")
                if (parts.size >= 4) videos.add(Triple(parts[0], parts[3], parts.getOrElse(4) { "" }))
            }
        }

        var pid = ""
        var pTitle = ""
        var targetDate = ""
        if (rawTargets.trimStart().startsWith("[")) {
            try {
                val arr = JSONArray(rawTargets)
                if (arr.length() > 0) {
                    val o = arr.getJSONObject(0)
                    pid = o.optString("playlistId")
                    pTitle = o.optString("playlistTitle")
                    targetDate = o.optString("targetDateIso")
                }
            } catch (_: Exception) {}
        } else {
            val firstTarget = rawTargets.split(";;").firstOrNull { it.isNotBlank() }?.split("||") ?: return ""
            if (firstTarget.size >= 3) {
                pid = firstTarget[0]
                pTitle = firstTarget[1]
                targetDate = firstTarget[2]
            }
        }
        if (pTitle.isBlank()) return ""
        val remaining = videos.count { (vidId, title, listId) ->
            !watched.contains(vidId) && (listId == pid || title == pTitle)
        }
        return if (remaining > 0) "$pTitle: $remaining lectures left (Target: $targetDate)" else ""
    }
}
