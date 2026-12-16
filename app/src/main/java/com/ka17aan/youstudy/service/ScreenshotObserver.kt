package com.ka17aan.youstudy.service

import android.content.Context
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.SyllabusCatalog
import com.ka17aan.youstudy.data.VideoScreenshot

class ScreenshotObserver(private val context: Context) : ContentObserver(Handler(Looper.getMainLooper())) {
    private var lastProcessedUri = ""

    override fun onChange(selfChange: Boolean, uri: Uri?) {
        super.onChange(selfChange, uri)
        if (!StudyRepository.autoArrangeScreenshots) return
        if (!StudyRepository.isSessionActive && StudyRepository.lastWatchedVideoTitle.isBlank() && StudyRepository.lastYouTubeAppVideoTitle.isBlank()) return

        val targetUri = uri ?: MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        try {
            val pathCol = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.RELATIVE_PATH
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.DATA
            }
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DISPLAY_NAME,
                pathCol
            )
            context.contentResolver.query(
                targetUri,
                projection,
                null,
                null,
                "${MediaStore.Images.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(MediaStore.Images.Media.DISPLAY_NAME)
                    val dataIdx = cursor.getColumnIndex(pathCol)
                    val idIdx = cursor.getColumnIndex(MediaStore.Images.Media._ID)
                    val fileName = if (nameIdx >= 0) cursor.getString(nameIdx) ?: "" else ""
                    val path = if (dataIdx >= 0) cursor.getString(dataIdx) ?: "" else ""
                    val id = if (idIdx >= 0) cursor.getLong(idIdx) else 0L
                    val contentUri = Uri.withAppendedPath(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, id.toString()).toString()

                    val isScreenshot = fileName.contains("screenshot", ignoreCase = true) ||
                        path.contains("Screenshots", ignoreCase = true)

                    if (isScreenshot && contentUri != lastProcessedUri &&
                        StudyRepository.videoScreenshots.none { it.localPath == contentUri }
                    ) {
                        lastProcessedUri = contentUri
                        val videoTitle = StudyRepository.lastWatchedVideoTitle.ifBlank {
                            StudyRepository.lastYouTubeAppVideoTitle.ifBlank { "Focus Session Study" }
                        }
                        val titleMatchedChapter = SyllabusCatalog.chapters
                            .map { ch ->
                                val words = (ch.chapterName + " " + ch.subject + " " + ch.weightageNote)
                                    .split(Regex("[^A-Za-z0-9]+"))
                                    .filter { it.length > 3 }
                                val score = words.count { w -> videoTitle.contains(w, ignoreCase = true) }
                                ch to score
                            }
                            .filter { it.second > 0 }
                            .maxByOrNull { it.second }
                            ?.first?.chapterName

                        val chapter = titleMatchedChapter
                            ?: StudyRepository.activeStudyChapter.takeIf { it.isNotBlank() && it != "General Study Notes" }
                            ?: "${StudyRepository.selectedClass} Study Notes"

                        StudyRepository.videoScreenshots.add(
                            0,
                            VideoScreenshot(contentUri, videoTitle, chapter, fileName.ifBlank { "Auto Screenshot" })
                        )
                        StudyPrefs.saveStats(context)
                    }
                }
            }
        } catch (_: Exception) {}
    }
}
