package com.ka17aan.youstudy.ui.screens

import android.annotation.SuppressLint
import android.net.Uri
import android.provider.OpenableColumns
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.ka17aan.youstudy.R
import com.ka17aan.youstudy.data.*
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubePlaylistScreen() {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    val scope = rememberCoroutineScope()

    var playlistInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var statusMsg by remember { mutableStateOf("") }
    var activeSubTab by remember { mutableIntStateOf(0) } // 0=Unwatched, 1=Watched, 2=Notes & Shots
    var playingVideo by remember { mutableStateOf<PlaylistVideo?>(null) }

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

    val screenshotPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            var fileName = "screenshot.png"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) fileName = cursor.getString(idx)
            }
            // Analyze filename & active/last-watched video context to auto-match video & chapter
            val autoVid = playingVideo?.title
                ?: StudyRepository.lastWatchedVideoTitle.ifBlank {
                    StudyRepository.playlistVideos.firstOrNull()?.title ?: "General Study Video"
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

    val unwatchedVideos = remember(StudyRepository.playlistVideos.size, StudyRepository.watchedVideoIds.size) {
        StudyRepository.playlistVideos.filter { !StudyRepository.watchedVideoIds.contains(it.videoId) }.sortedBy { it.publishedAt }
    }
    val watchedVideos = remember(StudyRepository.playlistVideos.size, StudyRepository.watchedVideoIds.size) {
        StudyRepository.playlistVideos.filter { StudyRepository.watchedVideoIds.contains(it.videoId) }.sortedBy { it.publishedAt }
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
                    activeSubTab = 2
                }) { Text("Save & Arrange", color = colors.success, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showShotConfirmDialog = false }) { Text("Cancel", color = colors.textSecondary) }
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
                    Text("Study Playlists", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = colors.textPrimary)
                    Text("Oldest first • Notes, Tags & Screenshots", fontSize = 12.sp, color = colors.textSecondary)
                }
            }
            FilledTonalIconButton(onClick = { screenshotPicker.launch("image/*") }) {
                Icon(painter = painterResource(id = R.drawable.ic_screenshot_scan), contentDescription = "Analyze Screenshot", tint = colors.accent, modifier = Modifier.size(18.dp))
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (playingVideo != null) {
            val vid = playingVideo!!
            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(vid.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = colors.textPrimary, modifier = Modifier.weight(1f))
                        IconButton(onClick = { playingVideo = null }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textSecondary)
                        }
                    }

                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                webChromeClient = WebChromeClient()
                                webViewClient = WebViewClient()
                                val html = "<html><body style='margin:0;padding:0;background:#000;'><iframe width='100%' height='100%' src='https://www.youtube.com/embed/${vid.videoId}?rel=0&modestbranding=1' frameborder='0' allowfullscreen></iframe></body></html>"
                                loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                            }
                        },
                        update = { webView ->
                            val html = "<html><body style='margin:0;padding:0;background:#000;'><iframe width='100%' height='100%' src='https://www.youtube.com/embed/${vid.videoId}?rel=0&modestbranding=1' frameborder='0' allowfullscreen></iframe></body></html>"
                            webView.loadDataWithBaseURL("https://www.youtube.com", html, "text/html", "UTF-8", null)
                        },
                        modifier = Modifier.fillMaxWidth().height(210.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilledTonalButton(
                            onClick = {
                                noteTargetVideo = vid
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
                                if (!StudyRepository.watchedVideoIds.contains(vid.videoId)) {
                                    StudyRepository.watchedVideoIds.add(vid.videoId)
                                    StudyRepository.focusXp += 25
                                    StudyPrefs.saveStats(context)
                                }
                                playingVideo = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.success),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Mark Watched", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }

        ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("Add YouTube Playlist", fontWeight = FontWeight.Bold, color = colors.textPrimary, fontSize = 14.sp)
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
                        enabled = !isLoading,
                        onClick = {
                            val pid = extractPlaylistId(playlistInput)
                            if (pid.isBlank()) statusMsg = "Valid YouTube playlist link ya ID paste karein."
                            else {
                                isLoading = true
                                statusMsg = "Fetching playlist..."
                                scope.launch {
                                    val fetched = fetchYouTubePlaylistFeed(pid)
                                    isLoading = false
                                    if (fetched.isEmpty()) statusMsg = "Playlist load nahi ho saki. Link check karein."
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
                                        statusMsg = "$added lectures added (oldest first)!"
                                    }
                                }
                            }
                        }
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add", tint = colors.primary)
                    }
                }
                if (statusMsg.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(statusMsg, fontSize = 11.sp, color = colors.accent)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(shape = RoundedCornerShape(14.dp), color = colors.elevated, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(4.dp)) {
                listOf("Unwatched (${unwatchedVideos.size})", "Watched (${watchedVideos.size})", "Notes & Shots").forEachIndexed { idx, title ->
                    val active = activeSubTab == idx
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) colors.card else colors.elevated,
                        shadowElevation = if (active) 2.dp else 0.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { activeSubTab = idx }
                    ) {
                        Text(
                            text = title,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                            color = if (active) colors.primary else colors.textSecondary,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (activeSubTab == 2) {
            if (StudyRepository.videoNotes.isEmpty() && StudyRepository.videoScreenshots.isEmpty()) {
                ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text("Koi video note ya screenshot nahi hai. Video chalate waqt 'Add Note/Tag' ya upar Screenshot Scanner button use karein.", color = colors.textSecondary, fontSize = 13.sp, modifier = Modifier.padding(16.dp))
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
        } else {
            val listToShow = if (activeSubTab == 0) unwatchedVideos else watchedVideos
            if (listToShow.isEmpty()) {
                ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = colors.card), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = if (activeSubTab == 0) "Koi unwatched lecture nahi hai. Upar YouTube playlist link paste karein." else "Abhi koi watched lecture nahi hai.",
                        color = colors.textSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                listToShow.forEachIndexed { idx, video ->
                    ElevatedCard(
                        colors = CardDefaults.elevatedCardColors(containerColor = colors.card),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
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
                                Text(video.playlistTitle, fontSize = 11.sp, color = colors.textSecondary)
                            }
                            IconButton(onClick = {
                                StudyRepository.lastWatchedVideoTitle = video.title
                                playingVideo = video
                            }) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = "Watch", tint = colors.primary)
                            }
                            IconButton(onClick = {
                                noteTargetVideo = video
                                showNoteDialog = true
                            }) {
                                Icon(painter = painterResource(id = R.drawable.ic_note_tag), contentDescription = "Note", tint = colors.accent, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                if (StudyRepository.watchedVideoIds.contains(video.videoId)) StudyRepository.watchedVideoIds.remove(video.videoId)
                                else {
                                    StudyRepository.watchedVideoIds.add(video.videoId)
                                    StudyRepository.focusXp += 25
                                }
                                StudyPrefs.saveStats(context)
                            }) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Watched",
                                    tint = if (activeSubTab == 1) colors.success else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun extractPlaylistId(input: String): String {
    val trimmed = input.trim()
    val listParam = Regex("[?&]list=([A-Za-z0-9_-]+)").find(trimmed)
    if (listParam != null) return listParam.groupValues[1]
    if (trimmed.startsWith("PL") || trimmed.startsWith("UU") || trimmed.startsWith("OL")) return trimmed
    return ""
}

private suspend fun fetchYouTubePlaylistFeed(playlistId: String): List<PlaylistVideo> = withContext(Dispatchers.IO) {
    val result = mutableListOf<PlaylistVideo>()
    try {
        val url = URL("https://www.youtube.com/feeds/videos.xml?playlist_id=$playlistId")
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 8000
        conn.readTimeout = 8000
        val xml = conn.inputStream.bufferedReader().readText()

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
                        if (videoId.isNotBlank() && title.isNotBlank()) result.add(PlaylistVideo(videoId, title, published, feedTitle))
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
