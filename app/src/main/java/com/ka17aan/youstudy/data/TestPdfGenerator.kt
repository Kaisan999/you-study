package com.ka17aan.youstudy.data

import android.content.ContentValues
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

data class GeneratedBoardPaper(
    val className: String,
    val board: String,
    val subject: String,
    val chapter: String,
    val fullMarks: Int,
    val sectionA: List<String>,
    val sectionB: List<String>,
    val sectionC: List<String>
)

object TestPdfGenerator {

    fun buildBoardPaper(
        className: String,
        board: String,
        subject: String,
        chapter: String,
        fullMarks: Int
    ): GeneratedBoardPaper {
        val mcqCount = (fullMarks * 0.25).toInt().coerceIn(4, 20)
        val shortCount = (fullMarks * 0.35 / 2).toInt().coerceIn(3, 10)
        val longCount = ((fullMarks - mcqCount - (shortCount * 2)) / 5).coerceIn(2, 6)

        val secA = (1..mcqCount).map { idx ->
            "Q$idx. [$chapter] Choose the correct statement / formula related to key concept #$idx (1 Mark)"
        }
        val secB = (1..shortCount).map { idx ->
            "Q${mcqCount + idx}. Define & derive the principle/application #$idx from $chapter with neat diagram/example. (2 Marks)"
        }
        val secC = (1..longCount).map { idx ->
            "Q${mcqCount + shortCount + idx}. Explain in detail with derivation & numerical from $chapter ($board Board Pattern #${idx}). (5 Marks)"
        }
        return GeneratedBoardPaper(className, board, subject, chapter, fullMarks, secA, secB, secC)
    }

    fun savePaperAsPdf(context: Context, paper: GeneratedBoardPaper): String? {
        return try {
            val doc = PdfDocument()
            var pageNum = 1
            var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
            var page = doc.startPage(pageInfo)
            var canvas: Canvas = page.canvas

            val titlePaint = Paint().apply { color = Color.BLACK; textSize = 16f; isFakeBoldText = true }
            val subPaint = Paint().apply { color = Color.DKGRAY; textSize = 11f; isFakeBoldText = true }
            val bodyPaint = Paint().apply { color = Color.BLACK; textSize = 10.5f }

            var y = 46f
            canvas.drawText("YOU STUDY • BOARD PRACTICE PAPER (Ka17aan Apps)", 40f, y, titlePaint)
            y += 20f
            canvas.drawText("${paper.className} | ${paper.board} | ${paper.subject} | Max Marks: ${paper.fullMarks}", 40f, y, subPaint)
            y += 16f
            canvas.drawText("Chapter: ${paper.chapter}", 40f, y, subPaint)
            y += 22f

            fun ensureSpace(needed: Float) {
                if (y + needed > 800f) {
                    doc.finishPage(page)
                    pageNum++
                    pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNum).create()
                    page = doc.startPage(pageInfo)
                    canvas = page.canvas
                    y = 46f
                }
            }

            fun drawSection(header: String, items: List<String>) {
                ensureSpace(30f)
                canvas.drawText(header, 40f, y, subPaint)
                y += 16f
                items.forEach { q ->
                    val words = q.split(" ")
                    var line = ""
                    words.forEach { w ->
                        if ((line + w).length > 82) {
                            ensureSpace(15f)
                            canvas.drawText(line.trim(), 40f, y, bodyPaint)
                            y += 14f
                            line = "$w "
                        } else {
                            line += "$w "
                        }
                    }
                    if (line.isNotBlank()) {
                        ensureSpace(15f)
                        canvas.drawText(line.trim(), 40f, y, bodyPaint)
                        y += 16f
                    }
                }
                y += 10f
            }

            drawSection("SECTION A — Objective / Multiple Choice (1 Mark Each)", paper.sectionA)
            drawSection("SECTION B — Short Answer Questions (2 Marks Each)", paper.sectionB)
            drawSection("SECTION C — Long Answer / Numericals (5 Marks Each)", paper.sectionC)

            doc.finishPage(page)

            val fileName = "YouStudy_${paper.className.replace(" ", "")}_${System.currentTimeMillis()}.pdf"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/YouStudy")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { doc.writeTo(it) }
                }
            } else {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "YouStudy")
                dir.mkdirs()
                FileOutputStream(File(dir, fileName)).use { doc.writeTo(it) }
            }
            doc.close()
            "Downloads/YouStudy/$fileName"
        } catch (_: Exception) {
            null
        }
    }
}
