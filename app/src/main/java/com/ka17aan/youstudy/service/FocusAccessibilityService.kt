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
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import com.ka17aan.youstudy.MainActivity
import com.ka17aan.youstudy.R
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.view.accessibility.AccessibilityWindowInfo
import com.ka17aan.youstudy.BlockedShieldActivity
import com.ka17aan.youstudy.data.StudyPrefs
import com.ka17aan.youstudy.data.StudyRepository

class FocusAccessibilityService : AccessibilityService() {

    private var lastRedirectTime = 0L
    private var lastBlockedPkg = ""
    private var lastWasShortsOnly = false
    private var lastWasPip = false
    private var lastPrefsSaveTime = 0L
    private val mainHandler = Handler(Looper.getMainLooper())
    private var overlayCoverView: View? = null
    private var fullScreenOverlayShield: View? = null
    private var overlayTimerPill: TextView? = null
    private var activePauseFocusRequest: AudioFocusRequest? = null

    private val overlayTimerTickRunnable = object : Runnable {
        override fun run() {
            val pill = overlayTimerPill ?: return
            if (fullScreenOverlayShield == null) return
            val remSec = StudyRepository.remainingSeconds
            val hrs = remSec / 3600
            val mins = (remSec % 3600) / 60
            val secs = remSec % 60
            val timeStr = if (hrs > 0) {
                String.format(java.util.Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
            } else {
                String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
            }
            pill.text = "${StudyRepository.activeFocusSubject} • $timeStr remaining"
            mainHandler.postDelayed(this, 1000L)
        }
    }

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
        dismissFullScreenOverlayShield()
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
        // Strictly respect the user's Uninstall Protection toggle
        if (StudyRepository.uninstallProtectionEnabled && isUninstallAttempt(pkg)) {
            val now = System.currentTimeMillis()
            if (now - lastRedirectTime > 900L) {
                lastRedirectTime = now
                lastBlockedPkg = packageName
                lastWasShortsOnly = false
                lastWasPip = false
                performGlobalAction(GLOBAL_ACTION_HOME)
                val shieldIntent = Intent(this, BlockedShieldActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
                    putExtra("blocked_pkg", packageName)
                    putExtra("blocked_app_name", "ApexStudy")
                    putExtra("is_shorts_only", false)
                    putExtra("was_pip", false)
                    putExtra("reason_type", "uninstall")
                }
                startActivity(shieldIntent)
            }
            return
        }

        if (!StudyRepository.isSessionActive) return
        // Ignore our own app, system UI, settings, and input methods
        if (pkg == packageName || pkg == "com.android.systemui" || pkg == "com.android.settings") return

        val displayMetrics = resources.displayMetrics
        val fullArea = displayMetrics.widthPixels.toLong() * displayMetrics.heightPixels.toLong()
        val fullHeight = displayMetrics.heightPixels

        val appWindows = windows.filter { it.type == AccessibilityWindowInfo.TYPE_APPLICATION }
        val splitWindowCount = appWindows.count { win ->
            val r = Rect()
            win.getBoundsInScreen(r)
            fullHeight > 0 && r.height() >= (fullHeight * 0.25f) && r.height() < (fullHeight * 0.88f)
        }
        val isSplitScreenMode = splitWindowCount >= 2

        val blockedSnapshot = StudyRepository.blockedApps.toList()
        var blockedPkg: String? = null
        var isShortsOnly = false
        var customReasonLabel: String? = null
        var isFloatingOrPip = false
        var reasonType = "app"

        // Global Split Screen blocker during focus when toggle is ON
        if (StudyRepository.blockSplitScreen && isSplitScreenMode) {
            val offendingSplitWin = appWindows.firstOrNull { win ->
                val wp = win.root?.packageName?.toString() ?: return@firstOrNull false
                wp != packageName && wp != "com.android.systemui" && wp != "com.android.settings"
            }
            if (offendingSplitWin != null) {
                blockedPkg = offendingSplitWin.root?.packageName?.toString()
                isFloatingOrPip = false
                reasonType = "split_screen"
            }
        }

        // Inspect every application window for Floating/Popup/PiP, blocked apps, and Shorts/Reels
        if (blockedPkg == null) {
            for (win in appWindows) {
                val root = win.root ?: continue
                val winPkg = root.packageName?.toString() ?: continue
                if (winPkg == packageName || winPkg == "com.android.systemui") continue

                val rect = Rect()
                win.getBoundsInScreen(rect)
                val winArea = rect.width().toLong() * rect.height().toLong()
                // Vivo/OEM Smart Sidebar popup windows can be up to ~68% of screen area
                val isFloatingSize = !isSplitScreenMode && (
                    win.isInPictureInPictureMode ||
                        (fullArea > 0L && winArea > (fullArea * 0.03) && winArea < (fullArea * 0.68))
                    )

                // If Block Floating Window is ON during focus, block ANY floating/popup/PiP window
                if (isFloatingSize && StudyRepository.blockFloatingWindows) {
                    if (winPkg != "com.android.settings") {
                        blockedPkg = winPkg
                        isFloatingOrPip = true
                        reasonType = "floating"
                        break
                    }
                }

                // If user explicitly turned Floating or Split Screen OFF, skip those window types
                if (isFloatingSize && !StudyRepository.blockFloatingWindows) continue
                if (isSplitScreenMode && !StudyRepository.blockSplitScreen) continue

                val winYtAllowed = StudyRepository.youtubeStudyMode && winPkg == "com.google.android.youtube"
                val match = if (winYtAllowed) null else blockedSnapshot.firstOrNull { it.packageName == winPkg && it.isBlocked }
                if (match != null) {
                    blockedPkg = match.packageName
                    reasonType = "app"
                    break
                }

                // Only check Shorts/Reels on full-screen app windows
                if (!isFloatingSize && !isSplitScreenMode && winPkg == pkg) {
                    val shortLabel = detectBlockedShortFeed(winPkg, root, rect)
                    if (shortLabel != null) {
                        blockedPkg = winPkg
                        isShortsOnly = true
                        customReasonLabel = shortLabel
                        reasonType = "shorts"
                        break
                    }
                }
            }
        }

        // Website & Adult Content Blocker check inside browsers (respects split/floating toggles too)
        if (blockedPkg == null && isBrowserPackage(pkg) && (StudyRepository.blockedWebsites.isNotEmpty() || StudyRepository.blockAdultContent)) {
            val allowBrowserCheck = (!isSplitScreenMode || StudyRepository.blockSplitScreen)
            if (allowBrowserCheck) {
                val root = rootInActiveWindow
                if (root != null) {
                    val blockedSite = findBlockedWebsiteInBrowser(root)
                    if (blockedSite != null) {
                        blockedPkg = pkg
                        isShortsOnly = false
                        customReasonLabel = blockedSite
                        reasonType = if (blockedSite == "Adult content (18+)") "adult" else "website"
                    }
                }
            }
        }

        if (blockedPkg == null) {
            val root = rootInActiveWindow
            if (root != null) {
                val rootRect = Rect()
                root.getBoundsInScreen(rootRect)
                val shortLabel = detectBlockedShortFeed(pkg, root, rootRect)
                if (shortLabel != null) {
                    blockedPkg = pkg
                    isShortsOnly = true
                    customReasonLabel = shortLabel
                    reasonType = "shorts"
                } else if (StudyRepository.youtubeStudyMode && pkg == "com.google.android.youtube") {
                    val title = extractYouTubeTitle(root)?.lowercase().orEmpty()
                    val badKeywords = listOf(
                        "prank", "roast", "bgmi", "pubg", "free fire", "gaming", "vlog",
                        "reaction", "memes", "comedy", "tiktok", "reels", "trailer",
                        "music video", "official video", "status video"
                    )
                    if (title.isNotBlank() && badKeywords.any { title.contains(it) }) {
                        blockedPkg = pkg
                        isShortsOnly = false
                        customReasonLabel = "YouTube Study Mode"
                        reasonType = "yt_study"
                    }
                }
            }
        }

        if (blockedPkg != null) {
            val now = System.currentTimeMillis()
            val isWindowSwitch = event.eventType == AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            val isSameTrigger = blockedPkg == lastBlockedPkg &&
                isShortsOnly == lastWasShortsOnly &&
                isFloatingOrPip == lastWasPip

            val minCooldown = when {
                isFloatingOrPip && isSameTrigger -> 1500L
                isShortsOnly -> 900L
                !isShortsOnly && isWindowSwitch && !isSameTrigger -> 80L
                !isShortsOnly && isWindowSwitch -> 220L
                else -> 400L
            }
            if (now - lastRedirectTime <= minCooldown) return

            lastRedirectTime = now
            lastBlockedPkg = blockedPkg
            lastWasShortsOnly = isShortsOnly
            lastWasPip = isFloatingOrPip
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

            // 1. Always stop media immediately so no video/audio continues playing
            pauseActiveMedia()

            if (isShortsOnly && !isFloatingOrPip) {
                // Shorts/Reels only: back out of player and show translucent Bottom Sheet directly over parent app
                performGlobalAction(GLOBAL_ACTION_BACK)
                val shieldIntent = Intent(this, BlockedShieldActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
                    putExtra("blocked_pkg", blockedPkg)
                    putExtra("blocked_app_name", displayLabel)
                    putExtra("is_shorts_only", true)
                    putExtra("was_pip", false)
                    putExtra("reason_type", reasonType)
                }
                startActivity(shieldIntent)
            } else if ((reasonType == "floating" || reasonType == "split_screen") && Settings.canDrawOverlays(this)) {
                // TRUE SYSTEM-LEVEL SHIELD: sits ABOVE all floating/popup windows AND covers 100% of Split Screen!
                if (reasonType == "split_screen") {
                    try { performGlobalAction(GLOBAL_ACTION_TOGGLE_SPLIT_SCREEN) } catch (_: Exception) {}
                }
                showFullScreenOverlayShield(blockedPkg, displayLabel, reasonType)
            } else {
                // Full-app / website block: brief anti-flicker cover, then launch Shield DIRECTLY
                if (!isFloatingOrPip) {
                    showAntiFlickerOverlay()
                }
                val shieldIntent = Intent(this, BlockedShieldActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_NO_ANIMATION or
                            Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS
                    )
                    putExtra("blocked_pkg", blockedPkg)
                    putExtra("blocked_app_name", displayLabel)
                    putExtra("is_shorts_only", false)
                    putExtra("was_pip", isFloatingOrPip)
                    putExtra("reason_type", reasonType)
                }
                startActivity(shieldIntent)
            }
        }
    }

    private fun pauseActiveMedia() {
        try {
            val audioManager = getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return

            val eventTime = SystemClock.uptimeMillis()
            audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))
            audioManager.dispatchMediaKeyEvent(KeyEvent(eventTime, eventTime, KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PAUSE, 0))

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

    private fun hasVisibleNodeWithId(root: AccessibilityNodeInfo, id: String, minScreenHeightPx: Int): Boolean {
        val nodes = root.findAccessibilityNodeInfosByViewId(id) ?: return false
        for (node in nodes) {
            if (!node.isVisibleToUser) continue
            val r = Rect()
            node.getBoundsInScreen(r)
            if (r.height() >= minScreenHeightPx && r.width() > 0) {
                return true
            }
        }
        return false
    }

    private fun detectBlockedShortFeed(pkg: String, root: AccessibilityNodeInfo, windowRect: Rect): String? {
        if (!StudyRepository.blockReelsAndShorts) return null
        val minHeight = (windowRect.height() * 0.50f).toInt().coerceAtLeast(300)

        if (pkg == "com.google.android.youtube" && StudyRepository.blockYouTubeShorts) {
            // Only match the actual full-screen Shorts player — NOT the small Home feed Shorts shelf
            val playerIds = listOf(
                "com.google.android.youtube:id/reel_watch_fragment_root",
                "com.google.android.youtube:id/reel_player_page_container",
                "com.google.android.youtube:id/reel_player_overlay_actions_container"
            )
            if (playerIds.any { hasVisibleNodeWithId(root, it, minHeight) }) {
                return "YouTube Shorts"
            }
        }
        if (pkg == "com.instagram.android" && StudyRepository.blockInstagramReels) {
            if (hasVisibleNodeWithId(root, "com.instagram.android:id/clips_viewer_view_pager", minHeight)) {
                return "Instagram Reels"
            }
        }
        if (pkg == "com.snapchat.android" && StudyRepository.blockSnapchatSpotlight) {
            if (hasVisibleNodeWithId(root, "com.snapchat.android:id/spotlight_feed_container", minHeight)) {
                return "Snapchat Spotlight"
            }
        }
        if (pkg == "com.facebook.katana" && StudyRepository.blockFacebookReels) {
            if (hasVisibleNodeWithId(root, "com.facebook.katana:id/reels_viewer_container", minHeight)) {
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
            if (StudyRepository.blockAdultContent && isAdultUrl(urlText)) {
                return "Adult content (18+)"
            }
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
            mainHandler.postDelayed(hideOverlayRunnable, 260L)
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

    private fun isAdultUrl(url: String): Boolean {
        val keywords = listOf(
            "pornhub", "xvideos", "xnxx", "xhamster", "redtube", "youporn",
            "onlyfans", "chaturbate", "stripchat", "spankbang", "brazzers",
            "rule34", "hentai", "nsfw", "xxx", "erotica"
        )
        return keywords.any { url.contains(it) }
    }

    private fun isUninstallAttempt(pkg: String): Boolean {
        val checkPackages = listOf(
            "com.android.packageinstaller",
            "com.google.android.packageinstaller",
            "com.android.settings",
            "com.android.vending",
            "com.vivo.appstore",
            "com.bbk.launcher2",
            "com.android.launcher",
            "com.android.launcher3",
            "com.miui.home",
            "com.sec.android.app.launcher",
            "com.oneplus.launcher",
            "com.oppo.launcher",
            "com.coloros.launcher"
        )
        val isSensitivePkg = checkPackages.any { pkg.contains(it, ignoreCase = true) || pkg == it }
        if (!isSensitivePkg) return false

        val roots = mutableListOf<AccessibilityNodeInfo>()
        rootInActiveWindow?.let { roots.add(it) }
        for (win in windows) {
            win.root?.let { roots.add(it) }
        }

        for (root in roots) {
            val text = collectSmallText(root, StringBuilder(), 0).lowercase()
            // CRITICAL: Never block Android's own "Activate device administrator?" prompt!
            val isDeviceAdminActivation = text.contains("activate device admin") ||
                text.contains("activate this device admin") ||
                text.contains("allow this administrator") ||
                text.contains("activating device manager") ||
                text.contains("lock the screen")
            if (isDeviceAdminActivation) continue

            val mentionsOurApp = text.contains("apexstudy") || text.contains("you study") || text.contains("ka17aan")
            if (!mentionsOurApp) continue
            val mentionsDanger = text.contains("uninstall") ||
                text.contains("remove app") ||
                text.contains("deactivate") ||
                text.contains("delete app") ||
                (StudyRepository.isStrictMode && StudyRepository.isSessionActive && text.contains("force stop"))
            if (mentionsDanger) return true
        }
        return false
    }

    private fun collectSmallText(node: AccessibilityNodeInfo?, sb: StringBuilder, depth: Int): String {
        if (node == null || depth > 4 || sb.length > 600) return sb.toString()
        node.text?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
        node.contentDescription?.let { if (it.isNotBlank()) sb.append(it).append(' ') }
        for (i in 0 until node.childCount) {
            collectSmallText(node.getChild(i), sb, depth + 1)
        }
        return sb.toString()
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun showFullScreenOverlayShield(blockedPkg: String, appLabel: String, reasonType: String) {
        if (!Settings.canDrawOverlays(this)) return
        if (fullScreenOverlayShield != null) return
        try {
            val wm = getSystemService(WINDOW_SERVICE) as WindowManager

            val root = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setBackgroundColor(Color.parseColor("#0B0B0C"))
                setPadding(dp(24), dp(48), dp(24), dp(36))
                isClickable = true
                isFocusable = true
            }

            // Header
            val header = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, 0, 0, dp(24))
            }
            val logo = ImageView(this).apply {
                setImageResource(R.drawable.ic_you_study_logo)
                layoutParams = LinearLayout.LayoutParams(dp(24), dp(24)).apply {
                    marginEnd = dp(8)
                }
            }
            val brand = TextView(this).apply {
                text = "ApexStudy Shield"
                setTextColor(Color.parseColor("#F5F5F7"))
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
            }
            header.addView(logo)
            header.addView(brand)
            root.addView(header)

            // Center card
            val cardBg = GradientDrawable().apply {
                setColor(Color.parseColor("#141416"))
                cornerRadius = dp(22).toFloat()
                setStroke(dp(1), Color.parseColor("#2B2B30"))
            }
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                background = cardBg
                setPadding(dp(24), dp(28), dp(24), dp(28))
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
            }

            // App icon
            val appIconView = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(dp(64), dp(64)).apply {
                    bottomMargin = dp(16)
                }
                try {
                    setImageDrawable(packageManager.getApplicationIcon(blockedPkg))
                } catch (_: Exception) {
                    setImageResource(R.drawable.ic_you_study_logo)
                }
            }
            card.addView(appIconView)

            val title = TextView(this).apply {
                text = if (reasonType == "split_screen") {
                    "Split screen blocked\nfor $appLabel"
                } else {
                    "Popup window blocked\nfor $appLabel"
                }
                setTextColor(Color.parseColor("#F5F5F7"))
                textSize = 20f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
            }
            card.addView(title)

            val subtitle = TextView(this).apply {
                text = if (reasonType == "split_screen") {
                    "Full-screen overlay active. Close split screen to continue your focus session."
                } else {
                    "Full-screen overlay active. Floating and PiP windows are blocked during focus."
                }
                setTextColor(Color.parseColor("#9898A0"))
                textSize = 13f
                gravity = Gravity.CENTER
                setPadding(0, dp(10), 0, dp(18))
            }
            card.addView(subtitle)

            val remSec = StudyRepository.remainingSeconds
            val hrs = remSec / 3600
            val mins = (remSec % 3600) / 60
            val secs = remSec % 60
            val timeStr = if (hrs > 0) {
                String.format(java.util.Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
            } else {
                String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
            }
            val timerBg = GradientDrawable().apply {
                setColor(Color.parseColor("#1D1D21"))
                cornerRadius = dp(10).toFloat()
                setStroke(dp(1), Color.parseColor("#2B2B30"))
            }
            val timerPill = TextView(this).apply {
                text = "${StudyRepository.activeFocusSubject} • $timeStr remaining"
                setTextColor(Color.parseColor("#E07A2F"))
                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                background = timerBg
                setPadding(dp(14), dp(8), dp(14), dp(8))
            }
            overlayTimerPill = timerPill
            card.addView(timerPill)
            mainHandler.removeCallbacks(overlayTimerTickRunnable)
            mainHandler.postDelayed(overlayTimerTickRunnable, 1000L)

            val stats = TextView(this).apply {
                text = "${StudyRepository.pickupsBlocked} distractions blocked total"
                setTextColor(Color.parseColor("#5E9E5E"))
                textSize = 11f
                setPadding(0, dp(14), 0, 0)
            }
            card.addView(stats)

            root.addView(card)

            // Primary Return Button
            val btnBg = GradientDrawable().apply {
                setColor(Color.parseColor("#F5F5F7"))
                cornerRadius = dp(14).toFloat()
            }
            val returnBtn = Button(this).apply {
                text = "Return to Focus Session"
                setTextColor(Color.parseColor("#0B0B0C"))
                textSize = 14f
                isAllCaps = false
                typeface = Typeface.DEFAULT_BOLD
                background = btnBg
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    dp(50)
                ).apply {
                    topMargin = dp(24)
                }
                setOnClickListener {
                    // Launch MainActivity DIRECTLY first (no GLOBAL_ACTION_HOME, so Vivo/Funtouch OS never suppresses it!)
                    val mainIntent = Intent(this@FocusAccessibilityService, MainActivity::class.java).apply {
                        addFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                                Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or
                                Intent.FLAG_ACTIVITY_NO_ANIMATION
                        )
                        putExtra("blocked_redirect", true)
                    }
                    try {
                        startActivity(mainIntent)
                    } catch (_: Exception) {}
                    mainHandler.postDelayed({
                        dismissFullScreenOverlayShield()
                    }, 180L)
                }
            }
            root.addView(returnBtn)

            val credit = TextView(this).apply {
                text = "Developed by Ka17aan Apps"
                setTextColor(Color.parseColor("#6E7681"))
                textSize = 11f
                gravity = Gravity.CENTER
                setPadding(0, dp(14), 0, 0)
            }
            root.addView(credit)

            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON,
                PixelFormat.OPAQUE
            )
            wm.addView(root, params)
            fullScreenOverlayShield = root
        } catch (_: Exception) {}
    }

    private fun dismissFullScreenOverlayShield() {
        mainHandler.removeCallbacks(overlayTimerTickRunnable)
        overlayTimerPill = null
        try {
            fullScreenOverlayShield?.let { v ->
                val wm = getSystemService(WINDOW_SERVICE) as WindowManager
                wm.removeView(v)
            }
        } catch (_: Exception) {}
        fullScreenOverlayShield = null
    }

    override fun onInterrupt() {}
}
