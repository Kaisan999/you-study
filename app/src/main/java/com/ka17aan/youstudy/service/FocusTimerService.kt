package com.ka17aan.youstudy.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.ka17aan.youstudy.MainActivity
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.audio.AmbientAudioEngine
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.TimerMode
import kotlinx.coroutines.*
import java.util.Calendar

class FocusTimerService : Service() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var timerJob: Job? = null

    companion object {
        const val CHANNEL_ID = "you_study_focus_channel"
        const val NOTIF_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"

        fun start(context: Context) {
            try {
                val intent = Intent(context, FocusTimerService::class.java).apply { action = ACTION_START }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (_: Exception) {
                StudyRepository.isSessionActive = true
            }
        }

        fun stop(context: Context) {
            try {
                val intent = Intent(context, FocusTimerService::class.java).apply { action = ACTION_STOP }
                context.startService(intent)
            } catch (_: Exception) {
                StudyRepository.isSessionActive = false
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                timerJob?.cancel()
                StudyRepository.isSessionActive = false
                AmbientAudioEngine.stop()
                StudyRepository.isAudioPlaying = false
                try { stopForeground(STOP_FOREGROUND_REMOVE) } catch (_: Exception) {}
                stopSelf()
            }
            ACTION_START -> {
                StudyRepository.isSessionActive = true
                if (StudyRepository.timerMode != TimerMode.STOPWATCH && StudyRepository.sessionEndTimeMillis == 0L) {
                    StudyRepository.sessionEndTimeMillis =
                        System.currentTimeMillis() + (StudyRepository.remainingSeconds * 1000L)
                }
                try {
                    val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                        ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                    } else 0
                    ServiceCompat.startForeground(this, NOTIF_ID, buildNotification("Focus Session Active"), fgsType)
                } catch (_: Exception) {}
                startTicking()
            }
        }
        return START_STICKY
    }

    private fun startTicking() {
        timerJob?.cancel()
        timerJob = scope.launch {
            while (isActive && StudyRepository.isSessionActive) {
                delay(1000L)
                if (StudyRepository.timerMode == TimerMode.STOPWATCH) {
                    StudyRepository.elapsedSeconds++
                    if (StudyRepository.elapsedSeconds % 60 == 0) addStudiedMinute()
                    val m = StudyRepository.elapsedSeconds / 60
                    val s = StudyRepository.elapsedSeconds % 60
                    updateNotification(String.format("Stopwatch: %02d:%02d", m, s))
                } else {
                    val leftMs = (StudyRepository.sessionEndTimeMillis - System.currentTimeMillis()).coerceAtLeast(0L)
                    val leftSec = (leftMs / 1000L).toInt()
                    StudyRepository.remainingSeconds = leftSec
                    val m = leftSec / 60
                    val s = leftSec % 60
                    updateNotification(String.format("Deep Focus: %02d:%02d left", m, s))

                    if (leftSec <= 0) {
                        StudyRepository.isSessionActive = false
                        StudyRepository.sessionEndTimeMillis = 0L
                        val completedMins = StudyRepository.selectedMinutes
                        StudyRepository.todayMinutesStudied += completedMins
                        StudyRepository.focusXp += completedMins * 2
                        if (StudyRepository.streakDays == 0) StudyRepository.streakDays = 1
                        updateTodayWeeklyChart(completedMins)
                        StudyPrefs.saveStats(applicationContext)
                        AmbientAudioEngine.stop()
                        StudyRepository.isAudioPlaying = false
                        updateNotification("Session Complete! +${completedMins * 2} XP earned")
                        try { stopForeground(STOP_FOREGROUND_DETACH) } catch (_: Exception) {}
                        stopSelf()
                        break
                    }
                }
            }
        }
    }

    private fun addStudiedMinute() {
        StudyRepository.todayMinutesStudied += 1
        StudyRepository.focusXp += 2
        if (StudyRepository.streakDays == 0) StudyRepository.streakDays = 1
        updateTodayWeeklyChart(1)
        StudyPrefs.saveStats(applicationContext)
    }

    private fun updateTodayWeeklyChart(minsToAdd: Int) {
        val dayIndex = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0; Calendar.TUESDAY -> 1; Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3; Calendar.FRIDAY -> 4; Calendar.SATURDAY -> 5
            else -> 6
        }
        val current = StudyRepository.weeklyMinutes[dayIndex]
        StudyRepository.weeklyMinutes[dayIndex] = current.first to (current.second + minsToAdd)
    }

    private fun buildNotification(content: String): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("You Study • ${StudyRepository.selectedClass} (${StudyRepository.selectedBoard})")
            .setContentText(content)
            .setSmallIcon(R.drawable.ic_you_study_logo)
            .setOngoing(StudyRepository.isSessionActive)
            .setOnlyAlertOnce(true)
            .setContentIntent(pending)
            .build()
    }

    private fun updateNotification(content: String) {
        try {
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(NOTIF_ID, buildNotification(content))
        } catch (_: Exception) {}
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "You Study Focus Timer", NotificationManager.IMPORTANCE_LOW)
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        timerJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingYouTubeIntent(intent)
    }

    override fun onDestroy() {
        screenshotObserver?.let {
            try { contentResolver.unregisterContentObserver(it) } catch (_: Exception) {}
        }
        super.onDestroy()
    }

    private fun handleIncomingYouTubeIntent(intent: Intent?) {
        if (intent == null) return
        val rawText = when (intent.action) {
            Intent.ACTION_SEND -> intent.getStringExtra(Intent.EXTRA_TEXT) ?: ""
            Intent.ACTION_VIEW -> intent.dataString ?: ""
            else -> ""
        }
        if (rawText.isBlank()) return
        val videoId = extractYouTubeVideoId(rawText)
        if (videoId.isNotBlank()) {
            val playlistId = Regex("[?&]list=([A-Za-z0-9_-]+)").find(rawText)?.groupValues?.getOrNull(1) ?: ""
            val sharedTitle = intent.getStringExtra(Intent.EXTRA_SUBJECT)?.takeIf { it.isNotBlank() }
                ?: "Shared YouTube Lecture ($videoId)"
            StudyRepository.sharedVideoRequest = PlaylistVideo(
                videoId = videoId,
                title = sharedTitle,
                publishedAt = "",
                playlistTitle = if (playlistId.isNotBlank()) "Shared Playlist" else "Shared from YouTube",
                playlistId = playlistId
            )
            StudyRepository.openWatchTabTrigger++
        }
    }

    private fun extractYouTubeVideoId(text: String): String {
        val patterns = listOf(
            Regex("youtu\.be/([A-Za-z0-9_-]{11})"),
            Regex("[?&]v=([A-Za-z0-9_-]{11})"),
            Regex("youtube\.com/shorts/([A-Za-z0-9_-]{11})"),
            Regex("youtube\.com/live/([A-Za-z0-9_-]{11})"),
            Regex("youtube\.com/embed/([A-Za-z0-9_-]{11})")
        )
        for (p in patterns) {
            val m = p.find(text)
            if (m != null) return m.groupValues[1]
        }
        return ""
    }
}
