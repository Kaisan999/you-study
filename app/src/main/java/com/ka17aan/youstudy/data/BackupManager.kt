package com.ka17aan.youstudy.data

import android.content.Context
import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

object BackupManager {

    fun buildBackupJson(): String {
        val payload = JSONObject().apply {
            put("app", "ApexStudy")
            put("developer", "Ka17aan Apps")
            put("schemaVersion", 2)
            put("exportedAtMillis", System.currentTimeMillis())
            put("isDarkTheme", StudyRepository.isDarkTheme)
            put("selectedClass", StudyRepository.selectedClass)
            put("selectedBoard", StudyRepository.selectedBoard)
            put("examDateIso", StudyRepository.examDateIso)
            put("isSingleSubjectMode", StudyRepository.isSingleSubjectMode)
            put("focusTargetSubject", StudyRepository.focusTargetSubject)
            put("streakDays", StudyRepository.streakDays)
            put("lastStudyDateIso", StudyRepository.lastStudyDateIso)
            put("focusXp", StudyRepository.focusXp)
            put("todayMinutesStudied", StudyRepository.todayMinutesStudied)
            put("dailyGoalMinutes", StudyRepository.dailyGoalMinutes)
            put("pickupsBlocked", StudyRepository.pickupsBlocked)
            put("activeFocusSubject", StudyRepository.activeFocusSubject)
            put("hapticsEnabled", StudyRepository.hapticsEnabled)
            put("audioVolume", StudyRepository.audioVolume.toDouble())
            put("completedChapters", JSONArray(StudyRepository.completedChapterIds.toList()))
            put("watchedVideoIds", JSONArray(StudyRepository.watchedVideoIds.toList()))
            put("weeklyMinutes", JSONArray().apply {
                StudyRepository.weeklyMinutes.forEach { (d, m) ->
                    put(JSONObject().put("day", d).put("mins", m))
                }
            })
            put("subjectMinutes", JSONObject().apply {
                StudyRepository.subjectMinutes.forEach { (k, v) -> put(k, v) }
            })
            put("videoProgress", JSONObject().apply {
                StudyRepository.videoProgressMap.forEach { (k, v) -> put(k, v) }
            })
            put("videoPositions", JSONObject().apply {
                StudyRepository.videoPositionSecondsMap.forEach { (k, v) -> put(k, v) }
            })
            put("studyTasks", JSONArray().apply {
                StudyRepository.studyTasks.forEach { t ->
                    put(JSONObject().apply {
                        put("id", t.id)
                        put("title", t.title)
                        put("subject", t.subject)
                        put("targetMinutes", t.targetMinutes)
                        put("isDone", t.isDone)
                    })
                }
            })
            put("videoNotes", JSONArray().apply {
                StudyRepository.videoNotes.forEach { n ->
                    put(JSONObject().apply {
                        put("videoId", n.videoId)
                        put("videoTitle", n.videoTitle)
                        put("timestamp", n.timestamp)
                        put("tag", n.tag)
                        put("noteText", n.noteText)
                    })
                }
            })
            put("testResults", JSONArray().apply {
                StudyRepository.testResults.forEach { r ->
                    put(JSONObject().apply {
                        put("chapter", r.chapter)
                        put("subject", r.subject)
                        put("scoredMarks", r.scoredMarks)
                        put("totalMarks", r.totalMarks)
                    })
                }
            })
            put("flashcards", JSONArray().apply {
                StudyRepository.flashcards.forEach { c ->
                    put(JSONObject().apply {
                        put("front", c.front)
                        put("back", c.back)
                        put("subject", c.subject)
                        put("targetClass", c.targetClass)
                        put("mastery", c.masteryLevel)
                        put("intervalDays", c.intervalDays)
                        put("easeFactor", c.easeFactor.toDouble())
                        put("repetitions", c.repetitions)
                        put("nextReviewEpochDay", c.nextReviewEpochDay)
                    })
                }
            })
            put("blockedApps", JSONArray().apply {
                StudyRepository.blockedApps.forEach { a ->
                    put(JSONObject().put("name", a.name).put("pkg", a.packageName).put("blocked", a.isBlocked))
                }
            })
        }
        val payloadStr = payload.toString()
        val wrapper = JSONObject().apply {
            put("checksum", SecurityUtils.sha256(payloadStr))
            put("payload", payloadStr)
        }
        return wrapper.toString(2)
    }

    fun exportToUri(context: Context, uri: Uri): Boolean {
        return try {
            val json = buildBackupJson()
            context.contentResolver.openOutputStream(uri)?.use { out ->
                out.write(json.toByteArray(Charsets.UTF_8))
                out.flush()
            } ?: return false
            true
        } catch (_: Exception) {
            false
        }
    }

    fun importFromUri(context: Context, uri: Uri): String {
        return try {
            val raw = context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                ?: return "Could not read backup file."
            val wrapper = JSONObject(raw)
            val payloadStr = wrapper.optString("payload", "")
            val checksum = wrapper.optString("checksum", "")
            if (payloadStr.isBlank() || checksum.isBlank()) {
                return "Invalid backup format."
            }
            if (SecurityUtils.sha256(payloadStr) != checksum) {
                return "Backup integrity check failed (file modified or corrupted)."
            }
            val p = JSONObject(payloadStr)
            if (p.optString("app") != "ApexStudy") {
                return "Not an ApexStudy backup file."
            }

            StudyRepository.isDarkTheme = p.optBoolean("isDarkTheme", StudyRepository.isDarkTheme)
            StudyRepository.selectedClass = p.optString("selectedClass", StudyRepository.selectedClass)
            StudyRepository.selectedBoard = p.optString("selectedBoard", StudyRepository.selectedBoard)
            StudyRepository.examDateIso = p.optString("examDateIso", StudyRepository.examDateIso)
            StudyRepository.isSingleSubjectMode = p.optBoolean("isSingleSubjectMode", false)
            StudyRepository.focusTargetSubject = p.optString("focusTargetSubject", "Mathematics")
            StudyRepository.streakDays = p.optInt("streakDays", 0)
            StudyRepository.lastStudyDateIso = p.optString("lastStudyDateIso", "")
            StudyRepository.focusXp = p.optInt("focusXp", 0)
            StudyRepository.todayMinutesStudied = p.optInt("todayMinutesStudied", 0)
            StudyRepository.dailyGoalMinutes = p.optInt("dailyGoalMinutes", 120)
            StudyRepository.pickupsBlocked = p.optInt("pickupsBlocked", 0)
            StudyRepository.activeFocusSubject = p.optString("activeFocusSubject", "Physics")
            StudyRepository.hapticsEnabled = p.optBoolean("hapticsEnabled", true)
            StudyRepository.audioVolume = p.optDouble("audioVolume", 0.7).toFloat().coerceIn(0f, 1f)

            p.optJSONArray("completedChapters")?.let { arr ->
                StudyRepository.completedChapterIds.clear()
                for (i in 0 until arr.length()) StudyRepository.completedChapterIds.add(arr.getString(i))
            }
            p.optJSONArray("watchedVideoIds")?.let { arr ->
                StudyRepository.watchedVideoIds.clear()
                for (i in 0 until arr.length()) StudyRepository.watchedVideoIds.add(arr.getString(i))
            }
            p.optJSONArray("weeklyMinutes")?.let { arr ->
                StudyRepository.weeklyMinutes.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.weeklyMinutes.add(o.optString("day") to o.optInt("mins", 0))
                }
            }
            p.optJSONObject("subjectMinutes")?.let { obj ->
                StudyRepository.subjectMinutes.clear()
                obj.keys().forEach { k -> StudyRepository.subjectMinutes[k] = obj.optInt(k, 0) }
            }
            p.optJSONObject("videoProgress")?.let { obj ->
                StudyRepository.videoProgressMap.clear()
                obj.keys().forEach { k -> StudyRepository.videoProgressMap[k] = obj.optInt(k, 0) }
            }
            p.optJSONObject("videoPositions")?.let { obj ->
                StudyRepository.videoPositionSecondsMap.clear()
                obj.keys().forEach { k -> StudyRepository.videoPositionSecondsMap[k] = obj.optInt(k, 0) }
            }
            p.optJSONArray("studyTasks")?.let { arr ->
                StudyRepository.studyTasks.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.studyTasks.add(
                        StudyTask(o.optInt("id"), o.optString("title"), o.optString("subject"), o.optInt("targetMinutes", 45), o.optBoolean("isDone", false))
                    )
                }
            }
            p.optJSONArray("videoNotes")?.let { arr ->
                StudyRepository.videoNotes.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.videoNotes.add(
                        VideoNoteTag(o.optString("videoId"), o.optString("videoTitle"), o.optString("timestamp"), o.optString("tag"), o.optString("noteText"))
                    )
                }
            }
            p.optJSONArray("testResults")?.let { arr ->
                StudyRepository.testResults.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.testResults.add(
                        TestResultRecord(o.optString("chapter"), o.optString("subject"), o.optInt("scoredMarks", 0), o.optInt("totalMarks", 100))
                    )
                }
            }
            p.optJSONArray("flashcards")?.let { arr ->
                StudyRepository.flashcards.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.flashcards.add(
                        FlashcardItem(
                            front = o.optString("front"),
                            back = o.optString("back"),
                            subject = o.optString("subject"),
                            targetClass = o.optString("targetClass"),
                            masteryLevel = o.optInt("mastery", 0),
                            intervalDays = o.optInt("intervalDays", 0),
                            easeFactor = o.optDouble("easeFactor", 2.5).toFloat(),
                            repetitions = o.optInt("repetitions", 0),
                            nextReviewEpochDay = o.optLong("nextReviewEpochDay", 0L)
                        )
                    )
                }
            }
            p.optJSONArray("blockedApps")?.let { arr ->
                StudyRepository.blockedApps.clear()
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    StudyRepository.blockedApps.add(
                        BlockedAppItem(o.optString("name"), o.optString("pkg"), o.optBoolean("blocked", false))
                    )
                }
            }
            StudyPrefs.saveStats(context)
            "Backup restored successfully!"
        } catch (_: Exception) {
            "Failed to restore backup. Please choose a valid ApexStudy JSON file."
        }
    }
}
