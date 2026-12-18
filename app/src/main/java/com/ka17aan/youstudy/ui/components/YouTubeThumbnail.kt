package com.ka17aan.youstudy.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL

object ThumbnailCache {
    private val cache = object : LruCache<String, Bitmap>(64) {}

    fun get(videoId: String): Bitmap? = cache.get(videoId)

    fun put(videoId: String, bmp: Bitmap) {
        cache.put(videoId, bmp)
    }
}

@Composable
fun YouTubeThumbnailBanner(
    videoId: String,
    duration: String = "",
    modifier: Modifier = Modifier
) {
    val colors = LocalStudyColors.current
    var bitmap by remember(videoId) { mutableStateOf(ThumbnailCache.get(videoId)) }

    LaunchedEffect(videoId) {
        if (bitmap == null && Regex("^[A-Za-z0-9_-]{11}$").matches(videoId)) {
            val loaded = withContext(Dispatchers.IO) {
                fetchThumbnail(videoId)
            }
            if (loaded != null) {
                ThumbnailCache.put(videoId, loaded)
                bitmap = loaded
            }
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(colors.elevated),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Video Thumbnail",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.16f))
            )
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.62f),
                modifier = Modifier.size(28.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = "Play",
                tint = colors.primary,
                modifier = Modifier.size(24.dp)
            )
        }

        if (duration.isNotBlank() && duration != "Video") {
            Surface(
                shape = RoundedCornerShape(5.dp),
                color = Color.Black.copy(alpha = 0.78f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(4.dp)
            ) {
                Text(
                    text = duration,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                )
            }
        }
    }
}

private fun fetchThumbnail(videoId: String): Bitmap? {
    val urls = listOf(
        "https://i.ytimg.com/vi/$videoId/mqdefault.jpg",
        "https://i.ytimg.com/vi/$videoId/hqdefault.jpg"
    )
    for (u in urls) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(u).openConnection() as HttpURLConnection).apply {
                connectTimeout = 5000
                readTimeout = 5000
                instanceFollowRedirects = true
            }
            if (conn.responseCode == 200) {
                val bmp = conn.inputStream.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) return bmp
            }
        } catch (_: Exception) {
        } finally {
            try { conn?.disconnect() } catch (_: Exception) {}
        }
    }
    return null
}
