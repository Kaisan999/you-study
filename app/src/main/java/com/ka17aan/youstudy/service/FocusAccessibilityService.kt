package com.ka17aan.youstudy.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.ka17aan.youstudy.BlockedShieldActivity
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository

class FocusAccessibilityService : AccessibilityService() {

    private var lastRedirectTime = 0L
    private var lastPrefsSaveTime = 0L
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        StudyPrefs.loadIntoRepository(applicationContext)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (pkg == "com.google.android.youtube" && StudyRepository.autoArrangeScreenshots) {
            rootInActiveWindow?.let { root ->
                extractYouTubeTitle(root)?.let { title ->
                    if (title.length > 5) {
                        StudyRepository.lastYouTubeAppVideoTitle = title
                    }
                }
            }
        }
        if (!StudyRepository.isSessionActive) return
        if (pkg == packageName || pkg == "com.android.systemui" || pkg == "com.android.settings") return

        val blockedSnapshot = StudyRepository.blockedApps.toList()
        var blockedPkg: String? = blockedSnapshot.firstOrNull { it.packageName == pkg && it.isBlocked }?.packageName
        var isFloatingOrPip = false

        val displayMetrics = resources.displayMetrics
        val fullArea = displayMetrics.widthPixels.toLong() * displayMetrics.heightPixels.toLong()

        for (win in windows) {
            val root = win.root ?: continue
            val winPkg = root.packageName?.toString() ?: continue
            if (winPkg == packageName) continue

            val rect = Rect()
            win.getBoundsInScreen(rect)
            val winArea = rect.width().toLong() * rect.height().toLong()
            val isSmallFloating = fullArea > 0L && winArea > 0L && winArea < (fullArea * 0.65)

            if (blockedPkg == null) {
                val match = blockedSnapshot.firstOrNull { it.packageName == winPkg && it.isBlocked }
                if (match != null) {
                    blockedPkg = match.packageName
                    isFloatingOrPip = isSmallFloating
                    break
                }
                if (StudyRepository.blockReelsAndShorts && containsShortsOrReels(root)) {
                    blockedPkg = winPkg
                    isFloatingOrPip = isSmallFloating
                    break
                }
            } else if (winPkg == blockedPkg && isSmallFloating) {
                isFloatingOrPip = true
                break
            }
        }

        if (blockedPkg == null && StudyRepository.blockReelsAndShorts) {
            val root = rootInActiveWindow
            if (root != null && containsShortsOrReels(root)) blockedPkg = pkg
        }

        if (blockedPkg != null) {
            val now = System.currentTimeMillis()
            if (now - lastRedirectTime > 350L) {
                lastRedirectTime = now
                StudyRepository.pickupsBlocked++
                if (now - lastPrefsSaveTime > 2000L) {
                    lastPrefsSaveTime = now
                    StudyPrefs.saveStats(applicationContext)
                }

                flashInstantOverlayCover()

                val appLabel = try {
                    val info = packageManager.getApplicationInfo(blockedPkg, 0)
                    packageManager.getApplicationLabel(info).toString()
                } catch (_: Exception) {
                    blockedSnapshot.firstOrNull { it.packageName == blockedPkg }?.name?.substringBefore(" (") ?: "This app"
                }

                // In Strict Mode or floating PiP windows, force HOME to dismiss PiP cleanly
                if (StudyRepository.isStrictMode || isFloatingOrPip) {
                    performGlobalAction(GLOBAL_ACTION_HOME)
                } else {
                    performGlobalAction(GLOBAL_ACTION_BACK)
                }

                val shieldIntent = Intent(this, BlockedShieldActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP
                    )
                    putExtra("blocked_pkg", blockedPkg)
                    putExtra("blocked_app_name", appLabel)
                    putExtra("was_pip", isFloatingOrPip)
                }
                startActivity(shieldIntent)
            }
        }
    }

    private fun flashInstantOverlayCover() {
        if (!Settings.canDrawOverlays(this)) return
        try {
            val wm = getSystemService(WINDOW_SERVICE) as WindowManager
            val blackView = View(this).apply { setBackgroundColor(android.graphics.Color.parseColor("#0B0F19")) }
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.OPAQUE
            )
            wm.addView(blackView, params)
            mainHandler.postDelayed({
                try { wm.removeView(blackView) } catch (_: Exception) {}
            }, 320L)
        } catch (_: Exception) {}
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

    private fun extractYouTubeTitle(root: AccessibilityNodeInfo): String? {
        val titleIds = listOf(
            "com.google.android.youtube:id/title",
            "com.google.android.youtube:id/watch_title",
            "com.google.android.youtube:id/video_title"
        )
        for (id in titleIds) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id)
            val txt = nodes?.firstOrNull()?.text?.toString()?.trim()
            if (!txt.isNullOrBlank() && txt.length > 5) return txt
        }
        return null
    }

    override fun onInterrupt() {}
}
