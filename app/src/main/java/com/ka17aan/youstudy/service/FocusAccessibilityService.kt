package com.ka17aan.youstudy.service

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.graphics.Rect
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.Settings
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.ka17aan.youstudy.BlockedShieldActivity
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository

class FocusAccessibilityService : AccessibilityService() {

    private var lastRedirectTime = 0L
    private var lastBlockedPkg = ""
    private var lastWasShortsOnly = false
    private var lastPrefsSaveTime = 0L
    private val mainHandler = Handler(Looper.getMainLooper())
    private var overlayCoverView: View? = null
    private var activePauseFocusRequest: AudioFocusRequest? = null

    private val hideOverlayRunnable = Runnable {
        try {
            overlayCoverView?.let { v ->
                val wm = getSystemService(WINDOW_SERVICE) as WindowManager
                wm.removeView(v)
            }
        } catch (_: Exception) {}
        overlayCoverView = null
    }

    private val releaseFocusRunnable = Runnable {
        releaseTempAudioFocus()
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        StudyPrefs.loadIntoRepository(applicationContext)
    }

    override fun onDestroy() {
        mainHandler.removeCallbacks(hideOverlayRunnable)
        mainHandler.removeCallbacks(releaseFocusRunnable)
        hideOverlayRunnable.run()
        releaseTempAudioFocus()
        super.onDestroy()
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
        var isShortsOnly = false
        var customReasonLabel: String? = null
        var isFloatingOrPip = false

        // Website Blocker check inside browsers
        if (blockedPkg == null && isBrowserPackage(pkg) && StudyRepository.blockedWebsites.isNotEmpty()) {
            val root = rootInActiveWindow
            if (root != null) {
                val blockedSite = findBlockedWebsiteInBrowser(root)
                if (blockedSite != null) {
                    blockedPkg = pkg
                    isShortsOnly = false
                    customReasonLabel = blockedSite
                }
            }
        }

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
                val shortLabel = detectBlockedShortFeed(winPkg, root)
                if (shortLabel != null) {
                    blockedPkg = winPkg
                    isShortsOnly = true
                    customReasonLabel = shortLabel
                    isFloatingOrPip = isSmallFloating
                    break
                }
            } else if (winPkg == blockedPkg && isSmallFloating) {
                isFloatingOrPip = true
                break
            }
        }

        if (blockedPkg == null) {
            val root = rootInActiveWindow
            if (root != null) {
                val shortLabel = detectBlockedShortFeed(pkg, root)
                if (shortLabel != null) {
                    blockedPkg = pkg
                    isShortsOnly = true
                    customReasonLabel = shortLabel
                }
            }
        }

        if (blockedPkg != null) {
            val now = System.currentTimeMillis()
            val isWindowSwitch = event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            val isSameTrigger = blockedPkg == lastBlockedPkg && isShortsOnly == lastWasShortsOnly
            val minCooldown = when {
                !isShortsOnly && isWindowSwitch && !isSameTrigger -> 80L
                !isShortsOnly && isWindowSwitch -> 160L
                isShortsOnly -> 500L
                else -> 320L
            }
            if (now - lastRedirectTime <= minCooldown) return

            lastRedirectTime = now
            lastBlockedPkg = blockedPkg
            lastWasShortsOnly = isShortsOnly
            StudyRepository.pickupsBlocked++
            if (now - lastPrefsSaveTime > 2000L) {
                lastPrefsSaveTime = now
                StudyPrefs.saveStats(applicationContext)
            }

            val appLabel = try {
                val info = packageManager.getApplicationInfo(blockedPkg, 0)
                packageManager.getApplicationLabel(info).toString()
            } catch (_: Exception) {
                blockedSnapshot.firstOrNull { it.packageName == blockedPkg }?.name?.substringBefore(" (") ?: "This app"
            }

            val displayLabel = customReasonLabel ?: appLabel

            if (isShortsOnly && !isFloatingOrPip) {
                // Immediately stop Shorts/Reels playback so no video/audio continues playing
                pauseActiveMedia()
                // Back out of the Shorts/Reels player so parent app lectures stay accessible
                performGlobalAction(GLOBAL_ACTION_BACK)
            } else {
                // Full-app / Website / PiP block: cover screen instantly with zero peek/flash
                showAntiFlickerOverlay()
                pauseActiveMedia()
                performGlobalAction(GLOBAL_ACTION_HOME)
            }

            val shieldIntent = Intent(this, BlockedShieldActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                        Intent.FLAG_ACTIVITY_NO_ANIMATION or
                        Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                )
                putExtra("blocked_pkg", blockedPkg)
                putExtra("blocked_app_name", displayLabel)
                putExtra("is_shorts_only", isShortsOnly && !isFloatingOrPip)
                putExtra("was_pip", isFloatingOrPip)
            }
            startActivity(shieldIntent)
        }
    }

    private fun pauseActiveMedia() {
        try {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return

            // 1. Dispatch explicit PAUSE media key event to active media session
            val eventTime = SystemClock.uptimeMillis()
            audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))

            // 2. Request transient audio focus so YouTube / IG / Snapchat / FB immediately pause playback
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
            val req = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT)
                .setAudioAttributes(attrs)
                .setAcceptsDelayedFocusGain(false)
                .setOnAudioFocusChangeListener {}
                .build()
            releaseTempAudioFocus()
            val result = audioManager.requestAudioFocus(req)
            if (result == AudioManager.AUDIOFOCUS_REQUEST_GRANTED) {
                activePauseFocusRequest = req
                mainHandler.removeCallbacks(releaseFocusRunnable)
                mainHandler.postDelayed(releaseFocusRunnable, 1200L)
            }
        } catch (_: Exception) {}
    }

    private fun releaseTempAudioFocus() {
        try {
            val req = activePauseFocusRequest ?: return
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.abandonAudioFocusRequest(req)
        } catch (_: Exception) {}
        activePauseFocusRequest = null
    }

    private fun detectBlockedShortFeed(pkg: String, root: AccessibilityNodeInfo): String? {
        if (!StudyRepository.blockReelsAndShorts) return null
        if (pkg == "com.google.android.youtube" && StudyRepository.blockYouTubeShorts) {
            val ids = listOf(
                "com.google.android.youtube:id/reel_recycler",
                "com.google.android.youtube:id/reel_watch_fragment_root",
                "com.google.android.youtube:id/reel_player_page_container"
            )
            if (ids.any { !root.findAccessibilityNodeInfosByViewId(it).isNullOrEmpty() }) return "YouTube Shorts"
        }
        if (pkg == "com.instagram.android" && StudyRepository.blockInstagramReels) {
            if (!root.findAccessibilityNodeInfosByViewId("com.instagram.android:id/clips_viewer_view_pager").isNullOrEmpty()) {
                return "Instagram Reels"
            }
        }
        if (pkg == "com.snapchat.android" && StudyRepository.blockSnapchatSpotlight) {
            if (!root.findAccessibilityNodeInfosByViewId("com.snapchat.android:id/spotlight_feed_container").isNullOrEmpty()) {
                return "Snapchat Spotlight"
            }
        }
        if (pkg == "com.facebook.katana" && StudyRepository.blockFacebookReels) {
            if (!root.findAccessibilityNodeInfosByViewId("com.facebook.katana:id/reels_viewer_container").isNullOrEmpty()) {
                return "Facebook Reels"
            }
        }
        return null
    }

    private fun isBrowserPackage(pkg: String): Boolean {
        return pkg == "com.android.chrome" || pkg == "org.mozilla.firefox" ||
            pkg == "com.brave.browser" || pkg == "com.microsoft.emmx" || pkg == "com.opera.browser"
    }

    private fun findBlockedWebsiteInBrowser(root: AccessibilityNodeInfo): String? {
        val urlBarIds = listOf(
            "com.android.chrome:id/url_bar",
            "org.mozilla.firefox:id/mozac_browser_toolbar_url_view",
            "com.brave.browser:id/url_bar",
            "com.microsoft.emmx:id/url_bar"
        )
        for (id in urlBarIds) {
            val nodes = root.findAccessibilityNodeInfosByViewId(id) ?: continue
            val urlText = nodes.firstOrNull()?.text?.toString()?.lowercase() ?: continue
            val match = StudyRepository.blockedWebsites.firstOrNull { site ->
                site.isNotBlank() && urlText.contains(site.lowercase())
            }
            if (match != null) return match
        }
        return null
    }

    private fun showAntiFlickerOverlay() {
        if (!Settings.canDrawOverlays(this)) return
        try {
            val wm = getSystemService(WINDOW_SERVICE) as WindowManager
            mainHandler.removeCallbacks(hideOverlayRunnable)
            if (overlayCoverView == null) {
                val cover = View(this).apply { setBackgroundColor(android.graphics.Color.parseColor("#0B0B0C")) }
                val params = WindowManager.LayoutParams(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                    WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                    PixelFormat.OPAQUE
                )
                wm.addView(cover, params)
                overlayCoverView = cover
            }
            mainHandler.postDelayed(hideOverlayRunnable, 380L)
        } catch (_: Exception) {}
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
