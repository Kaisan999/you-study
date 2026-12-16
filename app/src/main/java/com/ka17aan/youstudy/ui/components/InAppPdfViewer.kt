package com.ka17aan.youstudy.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ka17aan.youstudy.ui.theme.LocalStudyColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun InAppPdfViewerDialog(
    title: String,
    pdfUri: Uri?,
    pdfFilePath: String?,
    onShare: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val colors = LocalStudyColors.current
    var pages by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf("") }

    LaunchedEffect(pdfUri, pdfFilePath) {
        isLoading = true
        errorMsg = ""
        val rendered = withContext(Dispatchers.IO) {
            renderPdfPages(context, pdfUri, pdfFilePath)
        }
        if (rendered.isEmpty()) {
            errorMsg = "Could not render PDF preview. Check Downloads/ApexStudy."
        } else {
            pages = rendered
        }
        isLoading = false
    }

    DisposableEffect(Unit) {
        onDispose {
            pages.forEach { bmp ->
                try { if (!bmp.isRecycled) bmp.recycle() } catch (_: Exception) {}
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.bg
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Surface(color = colors.card, shadowElevation = 2.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = colors.textPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = if (pages.isNotEmpty()) "${pages.size} Pages • In-App PDF Reader" else "PDF Reader",
                                fontSize = 11.sp,
                                color = colors.accent
                            )
                        }
                        Row {
                            if (onShare != null) {
                                IconButton(onClick = onShare) {
                                    Icon(Icons.Rounded.Share, contentDescription = "Share PDF", tint = colors.primary)
                                }
                            }
                            IconButton(onClick = onDismiss) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", tint = colors.textPrimary)
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        isLoading -> CircularProgressIndicator(color = colors.primary)
                        errorMsg.isNotEmpty() -> Text(errorMsg, color = colors.danger, fontSize = 13.sp, modifier = Modifier.padding(20.dp))
                        else -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pages.forEachIndexed { idx, bmp ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color.White,
                                        shadowElevation = 3.dp,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Image(
                                                bitmap = bmp.asImageBitmap(),
                                                contentDescription = "Page ${idx + 1}",
                                                contentScale = ContentScale.FillWidth,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(Color.White)
                                            )
                                            Text(
                                                text = "Page ${idx + 1} of ${pages.size}",
                                                fontSize = 10.sp,
                                                color = Color.Gray,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun renderPdfPages(context: Context, uri: Uri?, filePath: String?): List<Bitmap> {
    val result = mutableListOf<Bitmap>()
    var pfd: ParcelFileDescriptor? = null
    try {
        pfd = when {
            uri != null -> context.contentResolver.openFileDescriptor(uri, "r")
            !filePath.isNullOrBlank() -> ParcelFileDescriptor.open(File(filePath), ParcelFileDescriptor.MODE_READ_ONLY)
            else -> null
        }
        if (pfd == null) return result
        PdfRenderer(pfd).use { renderer ->
            val maxPages = renderer.pageCount.coerceAtMost(20)
            for (i in 0 until maxPages) {
                renderer.openPage(i).use { page ->
                    val scale = 2
                    val bmp = Bitmap.createBitmap(
                        (page.width * scale).coerceAtLeast(1),
                        (page.height * scale).coerceAtLeast(1),
                        Bitmap.Config.ARGB_8888
                    )
                    bmp.eraseColor(android.graphics.Color.WHITE)
                    page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                    result.add(bmp)
                }
            }
        }
    } catch (_: Exception) {
    } finally {
        try { pfd?.close() } catch (_: Exception) {}
    }
    return result
}
