package com.ka17aan.youstudy.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.ka17aan.youstudy.MainActivity
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository
import com.ka17aan.youstudy.data.UsageStatsHelper

class ApexStudyWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        updateAllWidgets(context)
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            try {
                StudyPrefs.loadIntoRepository(context)
                val manager = AppWidgetManager.getInstance(context)
                val ids = manager.getAppWidgetIds(
                    ComponentName(context, ApexStudyWidgetProvider::class.java)
                )
                if (ids.isEmpty()) return

                val studied = StudyPrefs.getTodayStudied(context)
                val goal = StudyPrefs.getDailyGoal(context)
                val streak = StudyRepository.streakDays
                val topDist = UsageStatsHelper.getTopDistraction(context)
                val totalDist = UsageStatsHelper.getTotalDistractionMinutes(context)

                val distLine = when {
                    !UsageStatsHelper.hasPermission(context) -> "Enable Usage Access for alerts"
                    topDist != null -> "Distraction: ${topDist.appName} (${topDist.minutesToday}m) • Total ${totalDist}m"
                    else -> "Clean focus today • 0m wasted"
                }

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                }
                val pending = PendingIntent.getActivity(
                    context,
                    0,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                for (id in ids) {
                    val views = RemoteViews(context.packageName, R.layout.widget_apex_study)
                    views.setTextViewText(R.id.widget_study_time, "${studied}m / ${goal}m")
                    views.setTextViewText(R.id.widget_streak, "${streak}d Streak")
                    views.setTextViewText(R.id.widget_distraction, distLine)
                    views.setTextViewText(R.id.widget_status, if (StudyRepository.isSessionActive) "FOCUS ACTIVE" else "READY")
                    views.setOnClickPendingIntent(R.id.widget_root, pending)
                    manager.updateAppWidget(id, views)
                }
            } catch (_: Exception) {}
        }
    }
}
