package com.ka17aan.youstudy.data

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Process
import java.util.Calendar

data class AppUsageEntry(
    val packageName: String,
    val appName: String,
    val minutesToday: Int,
    val isDistraction: Boolean
)

object UsageStatsHelper {

    private val knownDistractionPackages = setOf(
        "com.instagram.android",
        "com.google.android.youtube",
        "com.snapchat.android",
        "com.twitter.android",
        "com.facebook.katana",
        "com.zhiliaoapp.musically",
        "com.netflix.mediaclient",
        "com.reddit.frontpage",
        "com.whatsapp",
        "org.telegram.messenger",
        "in.mohalla.sharechat",
        "in.mohalla.video"
    )

    fun hasPermission(context: Context): Boolean {
        return try {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
            mode == AppOpsManager.MODE_ALLOWED
        } catch (_: Exception) {
            false
        }
    }

    fun getTodayUsage(context: Context, maxItems: Int = 8): List<AppUsageEntry> {
        if (!hasPermission(context)) return emptyList()
        return try {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val start = cal.timeInMillis
            val end = System.currentTimeMillis()
            val stats = usm.queryUsageStats(UsageStatsManager.INTERVAL_DAILY, start, end)
                ?: return emptyList()

            val pm = context.packageManager
            val blockedPkgs = StudyRepository.blockedApps.filter { it.isBlocked }.map { it.packageName }.toSet()

            val merged = mutableMapOf<String, Long>()
            for (s in stats) {
                val pkg = s.packageName ?: continue
                if (pkg == context.packageName) continue
                val fg = s.totalTimeInForeground
                if (fg > 60_000L) {
                    merged[pkg] = (merged[pkg] ?: 0L) + fg
                }
            }

            merged.entries
                .sortedByDescending { it.value }
                .take(maxItems)
                .map { (pkg, ms) ->
                    val mins = (ms / 60_000L).toInt().coerceAtLeast(1)
                    val label = try {
                        val info = pm.getApplicationInfo(pkg, 0)
                        pm.getApplicationLabel(info).toString()
                    } catch (_: Exception) {
                        pkg.substringAfterLast(".")
                            .replaceFirstChar { it.uppercaseChar() }
                    }
                    val isDist = blockedPkgs.contains(pkg) || knownDistractionPackages.contains(pkg)
                    AppUsageEntry(pkg, label, mins, isDist)
                }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun getTopDistraction(context: Context): AppUsageEntry? {
        return getTodayUsage(context, maxItems = 20).firstOrNull { it.isDistraction }
    }

    fun getTotalDistractionMinutes(context: Context): Int {
        return getTodayUsage(context, maxItems = 25).filter { it.isDistraction }.sumOf { it.minutesToday }
    }
}
