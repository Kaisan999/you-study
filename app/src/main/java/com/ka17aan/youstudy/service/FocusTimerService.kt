package com.ka17aan.youstudy.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.ka17aan.youstudy.MainActivity
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.audio.AmbientAudioEngine
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.TimerMode
import kotlinx.coroutines.*
import java.util.Calendar

class FocusTimerService : Service() {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null

    companion object {
        const val CHANNEL_ID = "you_study_focus_channel"
        const val NOTIF_ID = 1001
        const val ACTION_START = "ACTION_START"
        const val ACTION_STOP = "ACTION_STOP"

        fun start(context: Context) {
            val intent = Intent(context, FocusTimerService::class.java).apply { action = ACTION_START }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            val intent = Intent(context, FocusTimerService::class.java).apply { action = ACTION_STOP }
            context.startService(intent)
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
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
            ACTION_START -> {
                StudyRepository.isSessionActive = true
                if (StudyRepository.timerMode != TimerMode.STOPWATCH && StudyRepository.sessionEndTimeMillis == 0L) {
                    StudyRepository.sessionEndTimeMillis =
                        System.currentTimeMillis() + (StudyRepository.remainingSeconds * 1000L)
                }
                startForeground(NOTIF_ID, buildNotification("Session Active"))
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
                    if (StudyRepository.elapsedSeconds % 60 == 0) {
                        addStudiedMinute()
                    }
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
                        stopForeground(STOP_FOREGROUND_DETACH)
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
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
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
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIF_ID, buildNotification(content))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "You Study Focus Timer",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        timerJob?.cancel()
        scope.cancel()
        super.onDestroy()
    }
}
