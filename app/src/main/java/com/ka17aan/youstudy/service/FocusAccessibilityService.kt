package com.ka17aan.youstudy.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.ka17aan.youstudy.MainActivity
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository

class FocusAccessibilityService : AccessibilityService() {

    private var lastRedirectTime = 0L

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!StudyRepository.isSessionActive) return
        val pkg = event?.packageName?.toString() ?: return

        if (pkg == packageName || pkg == "com.android.systemui" || pkg == "com.android.settings") {
            return
        }

        var shouldBlock = StudyRepository.blockedApps.any { it.packageName == pkg && it.isBlocked }

        if (!shouldBlock) {
            for (win in windows) {
                val root = win.root ?: continue
                val winPkg = root.packageName?.toString() ?: continue
                if (StudyRepository.blockedApps.any { it.packageName == winPkg && it.isBlocked }) {
                    shouldBlock = true
                    break
                }
                if (StudyRepository.blockReelsAndShorts && containsShortsOrReels(root)) {
                    shouldBlock = true
                    break
                }
            }
        }

        if (!shouldBlock && StudyRepository.blockReelsAndShorts) {
            val root = rootInActiveWindow
            if (root != null && containsShortsOrReels(root)) {
                shouldBlock = true
            }
        }

        if (shouldBlock) {
            val now = System.currentTimeMillis()
            if (now - lastRedirectTime > 900L) {
                lastRedirectTime = now
                StudyRepository.pickupsBlocked++
                StudyPrefs.saveStats(applicationContext)

                performGlobalAction(GLOBAL_ACTION_BACK)
                performGlobalAction(GLOBAL_ACTION_HOME)

                val redirectIntent = Intent(this, MainActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP or
                            Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
                    )
                    putExtra("blocked_redirect", true)
                }
                startActivity(redirectIntent)
            }
        }
    }

    private fun containsShortsOrReels(root: AccessibilityNodeInfo): Boolean {
        val ids = listOf(
            "com.google.android.youtube:id/reel_recycler",
            "com.google.android.youtube:id/reel_watch_fragment_root",
            "com.google.android.youtube:id/reel_player_page_container",
            "com.instagram.android:id/clips_viewer_view_pager"
        )
        return ids.any { id -> !root.findAccessibilityNodeInfosByViewId(id).isNullOrEmpty() }
    }

    override fun onInterrupt() {}
}
