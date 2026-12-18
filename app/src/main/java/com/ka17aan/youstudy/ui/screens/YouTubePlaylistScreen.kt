package com.ka17aan.youstudy.ui.screens

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.*
import com.ka17aan.youstudy.service.StudyReminderReceiver
import com.ka17aan.youstudy.ui.components.YouTubeThumbnailBanner
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PlayerBridge(
    private val onProgressUpdate: (Int, Int) -> Unit,
    private val onPlayerError: (Int) -> Unit = {}
) {
    private val mainHandler = Handler(Looper.getMainLooper())

    @JavascriptInterface
    fun onProgress(percent: Int, currentSec: Int) {
        mainHandler.post {
            onProgressUpdate(percent.coerceIn(0, 100), currentSec.coerceAtLeast(0))
        }
    }

    @JavascriptInterface
    fun onError(code: Int) {
        mainHandler.post {
            onPlayerError(code)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlaylistScreen() {
    val context = LocalContext.current
    val activity = context as? Activity
    val colors = LocalStudyColors.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var isSearching by remember { mutableStateOf(false) }
    var searchStatus by remember { mutableStateOf("") }
    val searchResults = remember { mutableStateListOf<YouTubeSearchResult>() }

    var playlistInput by remember { mutableStateOf("") }
    var isLoadingPlaylist by remember { mutableStateOf(false) }
    var playlistStatus by remember { mutableStateOf("") }
    var showPlaylistImporter by remember { mutableStateOf(false) }

    var activeSubTab by remember { mutableIntStateOf(0) } // 0=Search, 1=Incomplete/Unwatched, 2=Watched, 3=History, 4=Notes
    var playingVideo by remember { mutableStateOf<PlaylistVideo?>(null) }
    val currentPlayingVideo by rememberUpdatedState(playingVideo)
    var isLandscapeMode by remember { mutableStateOf(false) }
    var isFullscreenDialog by remember { mutableStateOf(false) }
    var lastLoadedVideoId by remember { mutableStateOf("") }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var currentVideoSeconds by remember { mutableIntStateOf(0) }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var embedErrorCode by remember { mutableIntStateOf(0) }
    var useDirectFallback by remember { mutableStateOf(false) }
    var quickNoteText by remember { mutableStateOf("") }
    var showQuickNoteDrawer by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        onDispose {
            try { webViewRef?.destroy() } catch (_: Exception) {}
            webViewRef = null
        }
    }

    var showNoteDialog by remember { mutableStateOf(false) }
    var noteTargetVideo by remember { mutableStateOf<PlaylistVideo?>(null) }
    var noteTimestamp by remember { mutableStateOf("00:00") }
    var noteTag by remember { mutableStateOf("Important") }
    var noteText by remember { mutableStateOf("") }

    var pendingScreenshotName by remember { mutableStateOf("") }
    var pendingScreenshotPath by remember { mutableStateOf("") }
    var matchedVideoTitle by remember { mutableStateOf("") }
    var matchedChapter by remember { mutableStateOf("") }
    var showShotConfirmDialog by remember { mutableStateOf(false) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var targetPlaylistId by remember { mutableStateOf("") }
    var targetPlaylistTitle by remember { mutableStateOf("") }
    var targetDateInput by remember { mutableStateOf("") }

    fun openVideoAndRecordHistory(video: PlaylistVideo) {
        embedErrorCode = 0
        useDirectFallback = false
        playingVideo = video
        StudyRepository.lastWatchedVideoTitle = video.title
        if (!StudyRepository.videoProgressMap.containsKey(video.videoId)) {
            StudyRepository.videoProgressMap[video.videoId] = 0
        }
        // If not already in playlistVideos and not a duplicate, keep in Incomplete queue if < 80%
        if (StudyRepository.playlistVideos.none { it.videoId == video.videoId }) {
            StudyRepository.playlistVideos.add(video)
        }
        recordWatchHistory(context, video.videoId, video.title, video.playlistTitle, video.playlistId)
    }

    // Auto-open video shared from YouTube app
    val sharedReq = StudyRepository.sharedVideoRequest
    LaunchedEffect(sharedReq) {
        if (sharedReq != null) {
            openVideoAndRecordHistory(sharedReq)
            if (sharedReq.playlistId.isNotBlank()) {
                val fetched = fetchYouTubePlaylistFeed(sharedReq.playlistId)
                fetched.forEach { v ->
                    if (StudyRepository.playlistVideos.none { it.videoId == v.videoId }) {
                        StudyRepository.playlistVideos.add(v)
                    }
                }
            }
            StudyRepository.sharedVideoRequest = null
        }
    }

    val screenshotPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            var fileName = "screenshot.png"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) fileName = cursor.getString(idx)
            }
            val autoVid = playingVideo?.title
                ?: StudyRepository.lastWatchedVideoTitle.ifBlank {
                    StudyRepository.watchHistory.firstOrNull()?.title
                        ?: StudyRepository.playlistVideos.firstOrNull()?.title
                        ?: "General Study Video"
                }
            val matchingChapter = SyllabusCatalog.chapters.firstOrNull { ch ->
                autoVid.contains(ch.subject, ignoreCase = true) ||
                    ch.chapterName.split(" ").any { w -> w.length > 4 && autoVid.contains(w, ignoreCase = true) }
            }?.chapterName ?: "${StudyRepository.selectedClass} Notes"

            pendingScreenshotName = fileName
            pendingScreenshotPath = uri.toString()
            matchedVideoTitle = autoVid
            matchedChapter = matchingChapter
            showShotConfirmDialog = true
        }
    }

    val visiblePlaylistVideos = remember(
        StudyRepository.playlistVideos.size,
        StudyRepository.hideShorts
    ) {
        StudyRepository.playlistVideos.filter { v ->
            if (!StudyRepository.hideShorts) true
            else !v.title.contains("#shorts", ignoreCase = true) && !v.title.contains("/shorts/", ignoreCase = true)
        }
    }

    val unwatchedVideos = remember(visiblePlaylistVideos.size, StudyRepository.watchedVideoIds.size) {
        visiblePlaylistVideos.filter { !StudyRepository.watchedVideoIds.contains(it.videoId) }.sortedBy { it.publishedAt }
    }
    val watchedVideos = remember(visiblePlaylistVideos.size, StudyRepository.watchedVideoIds.size) {
        visiblePlaylistVideos.filter { StudyRepository.watchedVideoIds.contains(it.videoId) }.sortedBy { it.publishedAt }
    }

    if (showNoteDialog && noteTargetVideo != null) {
        AlertDialog(
            onDismissRequest = { showNoteDialog = false },
            containerColor = colors.card,
            title = { Text("Add Video Note & Tag", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(noteTargetVideo!!.title, fontSize = 11.sp, color = colors.accent)
                    OutlinedTextField(value = noteTimestamp, onValueChange = { noteTimestamp = it }, label = { Text("Timestamp (e.g. 14:20)") }, singleLine = true)
                    OutlinedTextField(value = noteTag, onValueChange = { noteTag = it }, label = { Text("Tag (e.g. Formula, PYQ, Doubt)") }, singleLine = true)
                    OutlinedTextField(value = noteText, onValueChange = { noteText = it }, label = { Text("Write Note") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (noteText.isNotBlank()) {
                        StudyRepository.videoNotes.add(
                            VideoNoteTag(noteTargetVideo!!.videoId, noteTargetVideo!!.title, noteTimestamp.trim(), noteTag.trim(), noteText.trim())
                        )
                        StudyPrefs.saveStats(context)
                        noteText = ""
                        showNoteDialog = false
                    }
                }) { Text("Save Note", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showNoteDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    if (showShotConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showShotConfirmDialog = false },
            containerColor = colors.card,
            title = { Text("Screenshot Analyzed", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("File: $pendingScreenshotName", fontSize = 11.sp, color = colors.textSecondary)
                    OutlinedTextField(value = matchedVideoTitle, onValueChange = { matchedVideoTitle = it }, label = { Text("Detected Video") }, singleLine = true)
                    OutlinedTextField(value = matchedChapter, onValueChange = { matchedChapter = it }, label = { Text("Arrange in Chapter") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    StudyRepository.videoScreenshots.add(
                        VideoScreenshot(pendingScreenshotPath, matchedVideoTitle, matchedChapter, pendingScreenshotName)
                    )
                    StudyPrefs.saveStats(context)
                    showShotConfirmDialog = false
                    activeSubTab = 4
                }) { Text("Save & Arrange", color = colors.success, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showShotConfirmDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    if (showTargetDialog) {
        AlertDialog(
            onDismissRequest = { showTargetDialog = false },
            containerColor = colors.card,
            title = { Text("Playlist Target Date", color = colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(targetPlaylistTitle, fontSize = 12.sp, color = colors.accent, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(7, 15, 30).forEach { days ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, days) }
                                    targetDateInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                                },
                                label = { Text("+${days}d", fontSize = 11.sp) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = targetDateInput,
                        onValueChange = { targetDateInput = it },
                        label = { Text("Target Date (YYYY-MM-DD)") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (targetDateInput.isNotBlank()) {
                        StudyRepository.playlistTargets.removeAll { it.playlistTitle == targetPlaylistTitle || (targetPlaylistId.isNotBlank() && it.playlistId == targetPlaylistId) }
                        StudyRepository.playlistTargets.add(PlaylistTarget(targetPlaylistId, targetPlaylistTitle, targetDateInput.trim()))
                        StudyPrefs.saveStats(context)
                        StudyReminderReceiver.scheduleDailyReminders(context)
                        showTargetDialog = false
                    }
                }) { Text("Save Target", color = colors.primary, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showTargetDialog = false }) { Text("Cancel", color = colors.textSecondary) }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(painter = painterResource(id = R.drawable.ic_nav_watch), contentDescription = null, tint = colors.primary, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Distraction-Free Watch", fontSize = 19.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text("Fullscreen + Rotate • 80% Auto-Complete", fontSize = 11.sp, color = colors.textSecondary)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                FilledTonalIconButton(onClick = { showPlaylistImporter = !showPlaylistImporter }) {
                    Icon(Icons.Rounded.PlaylistAdd, contentDescription = "Import Playlist", tint = colors.primary, modifier = Modifier.size(19.dp))
                }
                FilledTonalIconButton(onClick = { screenshotPicker.launch("image/*") }) {
                    Icon(painter = painterResource(id = R.drawable.ic_screenshot_scan), contentDescription = "Analyze Screenshot", tint = colors.accent, modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Hide Shorts Control Card
        ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hide YouTube Shorts", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 13.sp)
                    Text("Shorts & <60s clips search aur feed se hide rahenge", fontSize = 11.sp, color = colors.textSecondary)
                }
                Switch(
                    checked = StudyRepository.hideShorts,
                    onCheckedChange = {
                        StudyRepository.hideShorts = it
                        StudyRepository.blockReelsAndShorts = it
                        StudyPrefs.saveStats(context)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Active Distraction-Free Video Player with Fullscreen + Rotation + 80% Progress Tracking
        if (playingVideo != null) {
            val vid = playingVideo!!
            val currentProgress = StudyRepository.videoProgressMap[vid.videoId] ?: 0
            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(vid.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(
                                text = if (currentProgress >= 80) "Watched ($currentProgress%)" else "Incomplete ($currentProgress% • 80% for Complete)",
                                fontSize = 11.sp,
                                color = if (currentProgress >= 80) colors.success else colors.accent
                            )
                        }
                        IconButton(onClick = {
                            isFullscreenDialog = true
                        }) {
                            Icon(Icons.Rounded.Fullscreen, contentDescription = "Fullscreen", tint = colors.primary)
                        }
                        IconButton(onClick = {
                            isLandscapeMode = !isLandscapeMode
                            activity?.requestedOrientation = if (isLandscapeMode) {
                                ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                            } else {
                                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            }
                        }) {
                            Icon(Icons.Rounded.ScreenRotation, contentDescription = "Rotate", tint = colors.primary)
                        }
                        IconButton(onClick = {
                            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            isLandscapeMode = false
                            StudyPrefs.saveStats(context)
                            try { webViewRef?.destroy() } catch (_: Exception) {}
                            webViewRef = null
                            playingVideo = null
                        }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textSecondary)
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (currentProgress / 100f).coerceIn(0f, 1f) },
                        color = if (currentProgress >= 80) colors.success else colors.primary,
                        trackColor = colors.elevated,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)
                    )

                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.allowFileAccess = false
                                settings.allowContentAccess = false
                                settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.loadWithOverviewMode = true
                                settings.useWideViewPort = true
                                settings.builtInZoomControls = false
                                settings.displayZoomControls = false
                                setBackgroundColor(android.graphics.Color.BLACK)
                                setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                onResume()
                                resumeTimers()
                                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                                    settings.safeBrowsingEnabled = true
                                }
                                settings.userAgentString = settings.userAgentString.replace("; wv", "").replace("Version/4.0 ", "")
                                webViewRef = this
                                addJavascriptInterface(PlayerBridge(
                                    onProgressUpdate = { pct, sec ->
                                        currentVideoSeconds = sec
                                        val activeId = currentPlayingVideo?.videoId ?: return@PlayerBridge
                                        val prev = StudyRepository.videoProgressMap[activeId] ?: 0
                                        if (pct > prev) {
                                            StudyRepository.videoProgressMap[activeId] = pct
                                        }
                                        if (sec > 3) {
                                            StudyRepository.videoPositionSecondsMap[activeId] = sec
                                        }
                                        if (pct >= 80 && !StudyRepository.watchedVideoIds.contains(activeId)) {
                                            StudyRepository.watchedVideoIds.add(activeId)
                                            StudyRepository.focusXp += 25
                                            StudyPrefs.saveStats(ctx)
                                        }
                                    },
                                    onPlayerError = { code ->
                                        embedErrorCode = code
                                    }
                                ), "AndroidBridge")

                                var customViewDialog: Dialog? = null
                                var customViewCallback: WebChromeClient.CustomViewCallback? = null

                                webChromeClient = object : WebChromeClient() {
                                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                        if (view == null) return
                                        customViewCallback = callback
                                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        val container = FrameLayout(ctx).apply {
                                            setBackgroundColor(android.graphics.Color.BLACK)
                                            addView(view, FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
                                        }
                                        customViewDialog = Dialog(ctx, android.R.style.Theme_Black_NoTitleBar_Fullscreen).apply {
                                            setContentView(container)
                                            setOnDismissListener {
                                                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                                customViewCallback?.onCustomViewHidden()
                                            }
                                            show()
                                        }
                                    }

                                    override fun onHideCustomView() {
                                        customViewDialog?.dismiss()
                                        customViewDialog = null
                                        activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                        customViewCallback?.onCustomViewHidden()
                                        customViewCallback = null
                                    }
                                }
                                webViewClient = object : WebViewClient() {
                                    override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                                        val host = request?.url?.host?.lowercase() ?: return true
                                        val allowed = host.endsWith("youtube.com") || host.endsWith("youtube-nocookie.com") || host.endsWith("youtu.be") || host.endsWith("googlevideo.com") || host.endsWith("ytimg.com") || host.endsWith("gstatic.com")
                                        return !allowed
                                    }
                                }
                                lastLoadedVideoId = vid.videoId
                                loadDataWithBaseURL("https://www.youtube-nocookie.com/", buildCleanEmbedHtml(vid.videoId, StudyRepository.videoPositionSecondsMap[vid.videoId] ?: 0), "text/html", "UTF-8", null)
                            }
                        },
                        update = { webView ->
                            if (lastLoadedVideoId != vid.videoId) {
                                lastLoadedVideoId = vid.videoId
                                webView.loadDataWithBaseURL("https://www.youtube-nocookie.com/", buildCleanEmbedHtml(vid.videoId, StudyRepository.videoPositionSecondsMap[vid.videoId] ?: 0), "text/html", "UTF-8", null)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(220.dp)
                    )

                    if (isFullscreenDialog) {
                        androidx.compose.ui.window.Dialog(
                            onDismissRequest = {
                                isFullscreenDialog = false
                                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            },
                            properties = androidx.compose.ui.window.DialogProperties(
                                usePlatformDefaultWidth = false,
                                decorFitsSystemWindows = false
                            )
                        ) {
                            DisposableEffect(Unit) {
                                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                activity?.window?.let { win ->
                                    WindowCompat.getInsetsController(win, win.decorView).apply {
                                        hide(WindowInsetsCompat.Type.systemBars())
                                        systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                                    }
                                }
                                onDispose {
                                    activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                    activity?.window?.let { win ->
                                        WindowCompat.getInsetsController(win, win.decorView).show(WindowInsetsCompat.Type.systemBars())
                                    }
                                }
                            }
                            Box(modifier = Modifier.fillMaxSize()) {
                                AndroidView(
                                    factory = { fCtx ->
                                        WebView(fCtx).apply {
                                            settings.javaScriptEnabled = true
                                            settings.domStorageEnabled = true
                                            settings.allowFileAccess = false
                                            settings.allowContentAccess = false
                                            settings.mixedContentMode = android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW
                                            settings.mediaPlaybackRequiresUserGesture = false
                                            settings.loadWithOverviewMode = true
                                            settings.useWideViewPort = true
                                            setBackgroundColor(android.graphics.Color.BLACK)
                                            setLayerType(View.LAYER_TYPE_HARDWARE, null)
                                            settings.userAgentString = settings.userAgentString.replace("; wv", "").replace("Version/4.0 ", "")
                                            webViewClient = WebViewClient()
                                            webChromeClient = WebChromeClient()
                                            loadDataWithBaseURL(
                                                "https://www.youtube-nocookie.com/",
                                                buildCleanEmbedHtml(vid.videoId, currentVideoSeconds),
                                                "text/html",
                                                "UTF-8",
                                                null
                                            )
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                                IconButton(
                                    onClick = { isFullscreenDialog = false },
                                    modifier = Modifier.align(Alignment.TopEnd).padding(16.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(20.dp), color = Color.Black.copy(alpha = 0.65f)) {
                                        Icon(
                                            Icons.Rounded.FullscreenExit,
                                            contentDescription = "Exit Fullscreen",
                                            tint = Color.White,
                                            modifier = Modifier.padding(8.dp).size(24.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    if (embedErrorCode != 0 && !useDirectFallback) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = colors.danger.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Embed restricted (Error $embedErrorCode). Play via Direct In-App Mode or YouTube:",
                                    color = colors.danger,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            useDirectFallback = true
                                            webViewRef?.loadUrl(
                                                "https://m.youtube.com/watch?v=${vid.videoId}",
                                                mapOf("Referer" to "https://www.apexstudy.ka17aan.app/")
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Play In-App", fontSize = 10.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val url = "https://www.youtube.com/watch?v=${vid.videoId}"
                                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.height(30.dp)
                                    ) {
                                        Text("Open YouTube", fontSize = 10.sp, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Speed:", fontSize = 11.sp, color = colors.textSecondary, fontWeight = FontWeight.SemiBold)
                        listOf(1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                            val activeSpd = playbackSpeed == spd
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (activeSpd) colors.primary else colors.elevated,
                                modifier = Modifier.clickable {
                                    playbackSpeed = spd
                                    webViewRef?.evaluateJavascript(
                                        "if(player&&player.setPlaybackRate){player.setPlaybackRate($spd);}",
                                        null
                                    )
                                }
                            ) {
                                Text(
                                    text = "${spd}x",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (activeSpd) Color.White else colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = colors.elevated,
                            modifier = Modifier.clickable { isFullscreenDialog = true }
                        ) {
                            Icon(
                                Icons.Rounded.Fullscreen,
                                contentDescription = "Fullscreen",
                                tint = colors.primary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp).size(18.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (showQuickNoteDrawer) colors.accent else colors.elevated,
                            modifier = Modifier.clickable { showQuickNoteDrawer = !showQuickNoteDrawer }
                        ) {
                            Text(
                                text = "Note Pad",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (showQuickNoteDrawer) Color.White else colors.primary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Inline Mini Quick Notes Drawer (write notes while watching!)
                    if (showQuickNoteDrawer) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(shape = RoundedCornerShape(12.dp), color = colors.elevated, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                val mm = currentVideoSeconds / 60
                                val ss = currentVideoSeconds % 60
                                val tsStr = String.format(Locale.US, "%02d:%02d", mm, ss)
                                Text("Quick Note @ $tsStr", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.primary)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(
                                        value = quickNoteText,
                                        onValueChange = { quickNoteText = it },
                                        placeholder = { Text("Write formula / key point...", fontSize = 11.sp) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(
                                        enabled = quickNoteText.isNotBlank(),
                                        onClick = {
                                            StudyRepository.videoNotes.add(
                                                0,
                                                VideoNoteTag(vid.videoId, vid.title, tsStr, "Quick Note", quickNoteText.trim())
                                            )
                                            StudyRepository.focusXp += 5
                                            StudyPrefs.saveStats(context)
                                            quickNoteText = ""
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                                    ) {
                                        Text("Save", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    val matchingPlaylist = remember(vid.videoId, vid.playlistId, vid.playlistTitle, visiblePlaylistVideos.size) {
                        if (vid.playlistId.isNotBlank()) {
                            visiblePlaylistVideos.filter { it.playlistId == vid.playlistId }
                        } else if (vid.playlistTitle.isNotBlank() && vid.playlistTitle != "Search Result" && vid.playlistTitle != "Shared from YouTube") {
                            visiblePlaylistVideos.filter { it.playlistTitle == vid.playlistTitle }
                        } else {
                            emptyList()
                        }
                    }

                    if (matchingPlaylist.isNotEmpty()) {
                        Surface(shape = RoundedCornerShape(12.dp), color = colors.elevated, modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Show this video's playlist (${matchingPlaylist.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = colors.textPrimary)
                                Switch(
                                    checked = StudyRepository.showVideoPlaylist,
                                    onCheckedChange = {
                                        StudyRepository.showVideoPlaylist = it
                                        StudyPrefs.saveStats(context)
                                    }
                                )
                            }
                        }

                        if (StudyRepository.showVideoPlaylist) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                matchingPlaylist.forEachIndexed { pIdx, pVid ->
                                    val isCurrent = pVid.videoId == vid.videoId
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (isCurrent) colors.primary.copy(alpha = 0.14f) else colors.elevated,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { openVideoAndRecordHistory(pVid) }
                                    ) {
                                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text("${pIdx + 1}.", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isCurrent) colors.primary else colors.textSecondary)
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                pVid.title,
                                                fontSize = 12.sp,
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isCurrent) colors.primary else colors.textPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = {
                                noteTargetVideo = vid
                                val m = currentVideoSeconds / 60
                                val s = currentVideoSeconds % 60
                                noteTimestamp = String.format(Locale.US, "%02d:%02d", m, s)
                                showNoteDialog = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(painter = painterResource(id = R.drawable.ic_note_tag), contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Note/Tag", fontSize = 12.sp, color = colors.textPrimary)
                        }
                        Button(
                            onClick = {
                                StudyRepository.videoProgressMap[vid.videoId] = 100
                                if (!StudyRepository.watchedVideoIds.contains(vid.videoId)) {
                                    StudyRepository.watchedVideoIds.add(vid.videoId)
                                    StudyRepository.focusXp += 25
                                }
                                StudyPrefs.saveStats(context)
                                activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                isLandscapeMode = false
                                playingVideo = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Mark Complete", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Optional Playlist Importer Card
        if (showPlaylistImporter) {
            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Add YouTube Playlist (Oldest First)", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = playlistInput,
                            onValueChange = { playlistInput = it },
                            placeholder = { Text("Paste playlist link or ID (PL...)", fontSize = 12.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        FilledTonalIconButton(
                            enabled = !isLoadingPlaylist,
                            onClick = {
                                val pid = extractPlaylistId(playlistInput)
                                if (pid.isBlank()) playlistStatus = "Valid YouTube playlist link ya ID paste karein."
                                else {
                                    isLoadingPlaylist = true
                                    playlistStatus = "Fetching playlist..."
                                    scope.launch {
                                        val fetched = fetchYouTubePlaylistFeed(pid)
                                        isLoadingPlaylist = false
                                        if (fetched.isEmpty()) playlistStatus = "Playlist load nahi ho saki. Link check karein."
                                        else {
                                            var added = 0
                                            fetched.forEach { v ->
                                                if (StudyRepository.playlistVideos.none { it.videoId == v.videoId }) {
                                                    StudyRepository.playlistVideos.add(v)
                                                    added++
                                                }
                                            }
                                            StudyPrefs.saveStats(context)
                                            playlistInput = ""
                                            playlistStatus = "$added lectures added!"
                                            activeSubTab = 1
                                        }
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "Add", tint = colors.primary)
                        }
                    }
                    if (playlistStatus.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(playlistStatus, fontSize = 11.sp, color = colors.accent)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Sub-tabs: Search | Incomplete | Watched | History | Notes
        Surface(shape = RoundedCornerShape(14.dp), color = colors.elevated, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(4.dp).horizontalScroll(rememberScrollState())) {
                val tabs = listOf(
                    "Search",
                    "Incomplete (${unwatchedVideos.size})",
                    "Watched (${watchedVideos.size})",
                    "History (${StudyRepository.watchHistory.size})",
                    "Notes"
                )
                tabs.forEachIndexed { idx, title ->
                    val active = activeSubTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) colors.card else colors.elevated,
                        shadowElevation = if (active) 2.dp else 0.dp,
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .clickable { activeSubTab = idx }
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) colors.primary else colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (activeSubTab) {
            0 -> {
                ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Search Study Videos Only", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search chapter or topic...", fontSize = 12.sp) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                enabled = !isSearching && searchQuery.isNotBlank(),
                                onClick = {
                                    isSearching = true
                                    searchStatus = "Searching..."
                                    scope.launch {
                                        val res = searchYouTubeVideos(searchQuery.trim(), StudyRepository.hideShorts)
                                        searchResults.clear()
                                        searchResults.addAll(res)
                                        isSearching = false
                                        searchStatus = if (res.isEmpty()) "Koi result nahi mila. Dusra keyword try karein." else "${res.size} videos found (no suggestions)"
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.primary),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        if (searchStatus.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(searchStatus, fontSize = 11.sp, color = colors.accent)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (searchResults.isEmpty() && !isSearching) {
                    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "Home feed aur random suggestions off hain. Upar search karein ya YouTube app se koi bhi video 'Share -> You Study' karein — seedha yahan full screen me play hoga!",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    searchResults.forEach { item ->
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(containerColor = colors.card),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    openVideoAndRecordHistory(
                                        PlaylistVideo(item.videoId, item.title, "", item.channel, "")
                                    )
                                }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                YouTubeThumbnailBanner(
                                    videoId = item.videoId,
                                    duration = item.duration,
                                    modifier = Modifier.width(104.dp).height(60.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.title, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${item.channel} • ${item.duration}", fontSize = 11.sp, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
            1, 2 -> {
                val listToShow = if (activeSubTab == 1) unwatchedVideos else watchedVideos
                if (activeSubTab == 1 && unwatchedVideos.isNotEmpty()) {
                    val playlistGroups = unwatchedVideos.groupBy { it.playlistTitle }.filterKeys { it.isNotBlank() && it != "Shared from YouTube" }
                    playlistGroups.forEach { (pTitle, vids) ->
                        val pid = vids.firstOrNull()?.playlistId ?: ""
                        val existingTarget = StudyRepository.playlistTargets.firstOrNull { it.playlistTitle == pTitle || (pid.isNotBlank() && it.playlistId == pid) }
                        ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = if (existingTarget != null) "${vids.size} left • Target: ${existingTarget.targetDateIso}" else "${vids.size} lectures remaining • No target date",
                                        fontSize = 11.sp,
                                        color = if (existingTarget != null) colors.accent else colors.textSecondary
                                    )
                                }
                                TextButton(onClick = {
                                    targetPlaylistId = pid
                                    targetPlaylistTitle = pTitle
                                    val cal = java.util.Calendar.getInstance().apply { add(java.util.Calendar.DAY_OF_YEAR, 14) }
                                    targetDateInput = existingTarget?.targetDateIso ?: SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                                    showTargetDialog = true
                                }) {
                                    Text(if (existingTarget != null) "Edit Date" else "Set Target", color = colors.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                if (listToShow.isEmpty()) {
                    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = if (activeSubTab == 1) "Koi incomplete lecture nahi hai. Jo video 80% se kam dekha jayega wo yahan rahega." else "Abhi koi 80%+ complete lecture nahi hai.",
                            color = colors.textSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                } else {
                    listToShow.forEachIndexed { idx, video ->
                        val pct = StudyRepository.videoProgressMap[video.videoId] ?: 0
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(containerColor = colors.card),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { openVideoAndRecordHistory(video) }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(10.dp), color = colors.elevated, modifier = Modifier.size(34.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text("${idx + 1}", fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 12.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(video.title, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 13.sp)
                                    Text("${video.playlistTitle} • $pct% watched", fontSize = 11.sp, color = if (pct in 1..79) colors.accent else colors.textSecondary)
                                }
                                IconButton(onClick = { openVideoAndRecordHistory(video) }) {
                                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Watch", tint = colors.primary)
                                }
                                IconButton(onClick = {
                                    noteTargetVideo = video
                                    showNoteDialog = true
                                }) {
                                    Icon(painter = painterResource(id = R.drawable.ic_note_tag), contentDescription = "Note", tint = colors.accent, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = {
                                    if (StudyRepository.watchedVideoIds.contains(video.videoId)) {
                                        StudyRepository.watchedVideoIds.remove(video.videoId)
                                    } else {
                                        StudyRepository.watchedVideoIds.add(video.videoId)
                                        StudyRepository.videoProgressMap[video.videoId] = 100
                                        StudyRepository.focusXp += 25
                                    }
                                    StudyPrefs.saveStats(context)
                                }) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Watched",
                                        tint = if (activeSubTab == 2) colors.success else colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                if (StudyRepository.watchHistory.isEmpty()) {
                    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("Abhi watch history khali hai. Jis bhi video par click karke dekhenge ya YouTube se share karenge wo yahan auto-save ho jayega.", color = colors.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                    }
                } else {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Recent Watch History", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                        TextButton(onClick = {
                            StudyRepository.watchHistory.clear()
                            StudyPrefs.saveStats(context)
                        }) { Text("Clear", color = colors.danger, fontSize = 12.sp) }
                    }
                    StudyRepository.watchHistory.forEach { h ->
                        val dateText = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(h.watchedAtMillis))
                        val pct = StudyRepository.videoProgressMap[h.videoId] ?: 0
                        ElevatedCard(
                            colors = CardDefaults.elevatedCardColors(containerColor = colors.card),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    openVideoAndRecordHistory(PlaylistVideo(h.videoId, h.title, "", h.sourceLabel, h.playlistId))
                                }
                        ) {
                            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.History, contentDescription = null, tint = colors.accent, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(h.title, fontWeight = FontWeight.SemiBold, color = colors.textPrimary, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                    Text("${h.sourceLabel} • $dateText • $pct%", fontSize = 11.sp, color = colors.textSecondary)
                                }
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Replay", tint = colors.primary)
                            }
                        }
                    }
                }
            }
            else -> {
                if (StudyRepository.videoNotes.isEmpty() && StudyRepository.videoScreenshots.isEmpty()) {
                    ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Text("Koi video note ya screenshot nahi hai. Focus Timer ON hone par screenshots auto chapter-wise arrange honge!", color = colors.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
                    }
                } else {
                    if (StudyRepository.videoScreenshots.isNotEmpty()) {
                        Text("Chapter-Arranged Screenshots", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        StudyRepository.videoScreenshots.groupBy { it.chapter }.forEach { (chap, shots) ->
                            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(chap, fontWeight = FontWeight.Bold, color = colors.primary, fontSize = 13.sp)
                                    shots.forEach { s ->
                                        Text("• ${s.detectedInfo} (from: ${s.videoTitle})", fontSize = 12.sp, color = colors.textSecondary, modifier = Modifier.padding(top = 4.dp))
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    if (StudyRepository.videoNotes.isNotEmpty()) {
                        Text("Video Notes & Tags", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        StudyRepository.videoNotes.forEach { n ->
                            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("${n.timestamp} • #${n.tag}", fontWeight = FontWeight.Bold, color = colors.accent, fontSize = 11.sp)
                                    Text(n.noteText, fontSize = 13.sp, color = colors.textPrimary, modifier = Modifier.padding(vertical = 4.dp))
                                    Text(n.videoTitle, fontSize = 11.sp, color = colors.textSecondary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildCleanEmbedHtml(rawVideoId: String, startSeconds: Int = 0): String {
    val safeStart = startSeconds.coerceAtLeast(0)
    val videoId = if (Regex("^[A-Za-z0-9_-]{11}$").matches(rawVideoId)) rawVideoId else ""
    return "<!DOCTYPE html><html><head>" +
        "<meta name='viewport' content='width=device-width, initial-scale=1.0, maximum-scale=1.0'>" +
        "<meta name='referrer' content='strict-origin-when-cross-origin'>" +
        "<style>html,body{margin:0;padding:0;width:100%;height:100%;background:#000;}iframe,#player{position:fixed;top:0;left:0;width:100%;height:100%;border:0;background:#000;}</style>" +
        "</head><body>" +
        "<iframe id='player' src='https://www.youtube-nocookie.com/embed/" + videoId +
        "?autoplay=1&rel=0&modestbranding=1&iv_load_policy=3&playsinline=1&enablejsapi=1&start=" + safeStart + "' " +
        "referrerpolicy='strict-origin-when-cross-origin' " +
        "allow='accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; fullscreen' allowfullscreen></iframe>" +
        "<script src='https://www.youtube.com/iframe_api'></script>" +
        "<script>var player;function onYouTubeIframeAPIReady(){try{player=new YT.Player('player',{events:{'onReady':function(){setInterval(function(){if(player&&player.getDuration){var dur=player.getDuration();var cur=player.getCurrentTime();if(dur>0){var pct=Math.round((cur/dur)*100);if(window.AndroidBridge){window.AndroidBridge.onProgress(pct,Math.floor(cur));}}}},2000);},'onError':function(e){if(window.AndroidBridge&&window.AndroidBridge.onError){window.AndroidBridge.onError(e.data||152);}}}});}catch(err){}}</script>" +
        "</body></html>"
}

private fun recordWatchHistory(
    context: Context,
    videoId: String,
    title: String,
    sourceLabel: String,
    playlistId: String
) {
    StudyRepository.watchHistory.removeAll { it.videoId == videoId }
    StudyRepository.watchHistory.add(
        0,
        WatchHistoryItem(
            videoId = videoId,
            title = title,
            sourceLabel = sourceLabel.ifBlank { "YouTube Study" },
            watchedAtMillis = System.currentTimeMillis(),
            playlistId = playlistId
        )
    )
    StudyPrefs.saveStats(context)
}

private fun extractPlaylistId(input: String): String {
    val trimmed = input.trim()
    val listParam = Regex("[?&]list=([A-Za-z0-9_-]+)").find(trimmed)
    if (listParam != null) return listParam.groupValues[1]
    if (trimmed.startsWith("PL") || trimmed.startsWith("UU") || trimmed.startsWith("OL")) return trimmed
    return ""
}

private fun isShortDuration(durationText: String): Boolean {
    val parts = durationText.trim().split(":")
    return when (parts.size) {
        1 -> (parts[0].toIntOrNull() ?: 999) <= 60
        2 -> (parts[0].toIntOrNull() ?: 99) == 0 && (parts[1].toIntOrNull() ?: 99) <= 60
        else -> false
    }
}

suspend fun searchYouTubeVideos(query: String, hideShorts: Boolean): List<YouTubeSearchResult> = withContext(Dispatchers.IO) {
    val results = mutableListOf<YouTubeSearchResult>()
    try {
        val encoded = URLEncoder.encode(query, "UTF-8")
        val spParam = if (hideShorts) "&sp=EgIQAQ%3D%3D" else ""
        val url = URL("https://www.youtube.com/results?search_query=$encoded$spParam")
        val conn = (url.openConnection() as HttpURLConnection).apply {
            connectTimeout = 9000
            readTimeout = 9000
            setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36")
            setRequestProperty("Accept-Language", "en-US,en;q=0.9")
        }
        val html = try {
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }
        val marker = "var ytInitialData = "
        val start = html.indexOf(marker)
        if (start >= 0) {
            val jsonStart = start + marker.length
            val end = html.indexOf(";</script>", jsonStart)
            if (end > jsonStart) {
                val root = JSONObject(html.substring(jsonStart, end))
                val sections = root.optJSONObject("contents")
                    ?.optJSONObject("twoColumnSearchResultsRenderer")
                    ?.optJSONObject("primaryContents")
                    ?.optJSONObject("sectionListRenderer")
                    ?.optJSONArray("contents")

                if (sections != null) {
                    for (i in 0 until sections.length()) {
                        val items = sections.optJSONObject(i)
                            ?.optJSONObject("itemSectionRenderer")
                            ?.optJSONArray("contents") ?: continue
                        for (j in 0 until items.length()) {
                            val vr = items.optJSONObject(j)?.optJSONObject("videoRenderer") ?: continue
                            val vidId = vr.optString("videoId", "")
                            if (vidId.isBlank()) continue
                            val titleRuns = vr.optJSONObject("title")?.optJSONArray("runs")
                            val title = if (titleRuns != null && titleRuns.length() > 0) {
                                titleRuns.optJSONObject(0)?.optString("text", "") ?: ""
                            } else ""
                            val channelRuns = vr.optJSONObject("ownerText")?.optJSONArray("runs")
                            val channel = if (channelRuns != null && channelRuns.length() > 0) {
                                channelRuns.optJSONObject(0)?.optString("text", "YouTube") ?: "YouTube"
                            } else "YouTube"
                            val duration = vr.optJSONObject("lengthText")?.optString("simpleText", "Video") ?: "Video"
                            val navUrl = vr.optJSONObject("navigationEndpoint")
                                ?.optJSONObject("commandMetadata")
                                ?.optJSONObject("webCommandMetadata")
                                ?.optString("url", "") ?: ""
                            val isShort = navUrl.contains("/shorts/", ignoreCase = true) ||
                                title.contains("#shorts", ignoreCase = true) ||
                                isShortDuration(duration)

                            if (hideShorts && isShort) continue
                            if (title.isNotBlank() && results.none { it.videoId == vidId }) {
                                results.add(YouTubeSearchResult(vidId, title, channel, duration, isShort))
                            }
                            if (results.size >= 20) break
                        }
                    }
                }
            }
        }
    } catch (_: Exception) {}
    results
}

private suspend fun fetchYouTubePlaylistFeed(playlistId: String): List<PlaylistVideo> = withContext(Dispatchers.IO) {
    val result = mutableListOf<PlaylistVideo>()
    if (!Regex("^[A-Za-z0-9_-]+$").matches(playlistId)) return@withContext result
    try {
        val url = URL("https://www.youtube.com/feeds/videos.xml?playlist_id=$playlistId")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        val xml = try {
            conn.inputStream.bufferedReader().use { it.readText() }
        } finally {
            conn.disconnect()
        }

        val factory = XmlPullParserFactory.newInstance()
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var inEntry = false
        var currentTag = ""
        var feedTitle = "YouTube Playlist"
        var videoId = ""
        var title = ""
        var published = ""

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    currentTag = parser.name
                    if (currentTag == "entry") {
                        inEntry = true; videoId = ""; title = ""; published = ""
                    }
                }
                XmlPullParser.TEXT -> {
                    val text = parser.text?.trim() ?: ""
                    if (text.isNotEmpty()) {
                        if (!inEntry && currentTag == "title") feedTitle = text
                        else if (inEntry) {
                            when (currentTag) {
                                "yt:videoId", "videoId" -> videoId = text
                                "title" -> title = text
                                "published" -> published = text
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (parser.name == "entry" && inEntry) {
                        if (videoId.isNotBlank() && title.isNotBlank()) {
                            result.add(PlaylistVideo(videoId, title, published, feedTitle, playlistId))
                        }
                        inEntry = false
                    }
                    currentTag = ""
                }
            }
            eventType = parser.next()
        }
    } catch (_: Exception) {}
    result.sortedBy { it.publishedAt }
}
