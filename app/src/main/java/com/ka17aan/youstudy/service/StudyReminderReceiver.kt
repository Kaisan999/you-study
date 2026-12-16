package com.ka17aan.youstudy.service

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.ka17aan.youstudy.MainActivity
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import java.util.Calendar

class StudyReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action == Intent.ACTION_BOOT_COMPLETED) {
            StudyPrefs.loadIntoRepository(context)
            if (StudyRepository.remindersEnabled) {
                scheduleDailyReminders(context)
            }
            return
        }
        val isTest = intent?.getBooleanExtra("is_test", false) ?: false
        if (!isTest && !StudyPrefs.isTargetPending(context)) {
            return
        }

        val studied = StudyPrefs.getTodayStudied(context)
        val goal = StudyPrefs.getDailyGoal(context)
        val remaining = (goal - studied).coerceAtLeast(0)

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "apex_study_reminder_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val ch = NotificationChannel(channelId, "Daily Target Reminders", NotificationManager.IMPORTANCE_HIGH)
            nm.createNotificationChannel(ch)
        }

        val openIntent = Intent(context, MainActivity::class.java)
        val pi = PendingIntent.getActivity(
            context, 200, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notif = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_you_study_logo)
            .setContentTitle("ApexStudy • Daily Focus Target Pending")
            .setContentText(
                buildString {
                    append("$remaining min remaining to complete today's study goal.")
                    val pSummary = StudyPrefs.getPlaylistTargetSummary(context)
                    if (pSummary.isNotBlank()) append(" • $pSummary")
                }
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pi)
            .build()

        nm.notify((System.currentTimeMillis() % 10000).toInt(), notif)
    }

    companion object {
        private val REMINDER_HOURS = listOf(9 to 0, 13 to 30, 17 to 30, 21 to 0)

        fun scheduleDailyReminders(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            REMINDER_HOURS.forEachIndexed { idx, (hour, minute) ->
                val intent = Intent(context, StudyReminderReceiver::class.java)
                val pi = PendingIntent.getBroadcast(
                    context, 300 + idx, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                val cal = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, hour)
                    set(Calendar.MINUTE, minute)
                    set(Calendar.SECOND, 0)
                    if (timeInMillis <= System.currentTimeMillis()) add(Calendar.DAY_OF_YEAR, 1)
                }
                try {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && am.canScheduleExactAlarms()) {
                        am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, cal.timeInMillis, pi)
                    } else {
                        am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi)
                    }
                } catch (_: Exception) {
                    am.setInexactRepeating(AlarmManager.RTC_WAKEUP, cal.timeInMillis, AlarmManager.INTERVAL_DAY, pi)
                }
            }
        }

        fun cancelDailyReminders(context: Context) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            REMINDER_HOURS.indices.forEach { idx ->
                val intent = Intent(context, StudyReminderReceiver::class.java)
                val pi = PendingIntent.getBroadcast(
                    context, 300 + idx, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                am.cancel(pi)
            }
        }

        fun sendTestReminder(context: Context) {
            val intent = Intent(context, StudyReminderReceiver::class.java).apply { putExtra("is_test", true) }
            context.sendBroadcast(intent)
        }
    }
}
