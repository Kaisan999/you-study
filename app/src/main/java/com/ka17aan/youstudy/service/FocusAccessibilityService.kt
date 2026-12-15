package com.ka17aan.youstudy.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.ka17aan.youstudy.MainActivity
import com.ka17aan.youstudy.data.StudyRepository

class FocusAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!StudyRepository.isSessionActive) return
        val pkg = event?.packageName?.toString() ?: return

        if (pkg == packageName || pkg == "com.android.systemui" || pkg == "com.android.settings") {
            return
        }

        val isBlockedPackage = StudyRepository.blockedApps.any { it.packageName == pkg && it.isBlocked }

        var isReelsOrShorts = false
        if (StudyRepository.blockReelsAndShorts) {
            val root = rootInActiveWindow
            if (root != null) {
                val ytShortsNodes = root.findAccessibilityNodeInfosByViewId("com.google.android.youtube:id/reel_recycler")
                val igReelsNodes = root.findAccessibilityNodeInfosByViewId("com.instagram.android:id/clips_viewer_view_pager")
                if (!ytShortsNodes.isNullOrEmpty() || !igReelsNodes.isNullOrEmpty()) {
                    isReelsOrShorts = true
                }
            }
        }

        if (isBlockedPackage || isReelsOrShorts) {
            StudyRepository.pickupsBlocked++
            val redirectIntent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                putExtra("blocked_redirect", true)
            }
            startActivity(redirectIntent)
        }
    }

    override fun onInterrupt() {
        // Service interrupted
    }
}
