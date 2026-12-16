package com.ka17aan.youstudy.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.File
import java.io.FileOutputStream

data class SavedPdfResult(
    val displayPath: String,
    val contentUri: Uri?,
    val absoluteFilePath: String?
)

data class GeneratedBoardPaper(
    val className: String,
    val board: String,
    val subject: String,
    val chapter: String,
    val fullMarks: Int,
    val sectionA: List<String>,
    val sectionB: List<String>,
    val sectionC: List<String>,
    val answerKey: List<String> = emptyList()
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

        val chapterKey = chapter.substringAfter(". ").trim()
        val realQuizzes = SyllabusCatalog.quizzes.filter {
            it.targetClass == className &&
                (it.chapter.contains(chapterKey, ignoreCase = true) || chapterKey.contains(it.chapter, ignoreCase = true))
        }
        val realFormulas = SyllabusCatalog.formulas.filter {
            it.className == className &&
                (it.chapter.contains(chapterKey, ignoreCase = true) || it.subject.equals(subject, ignoreCase = true))
        }

        val answerKeyList = mutableListOf<String>()
        val secA = (1..mcqCount).map { idx ->
            val qItem = realQuizzes.getOrNull(idx - 1)
            if (qItem != null) {
                val opts = qItem.options.mapIndexed { i, opt -> "${'A' + i}) $opt" }.joinToString("   ")
                val ansChar = 'A' + qItem.correctIndex
                answerKeyList.add("Q$idx: $ansChar (${qItem.options.getOrElse(qItem.correctIndex) { "" }})")
                "Q$idx. ${qItem.question} [1 Mark]\n   $opts"
            } else {
                val fItem = realFormulas.getOrNull((idx - 1) % realFormulas.size.coerceAtLeast(1))
                if (fItem != null) {
                    answerKeyList.add("Q$idx: Formula -> ${fItem.formula}")
                    "Q$idx. [${chapterKey}] Identify the correct expression/law for ${fItem.title}. [1 Mark]"
                } else {
                    answerKeyList.add("Q$idx: Refer NCERT / $board textbook summary for $chapterKey")
                    "Q$idx. [${chapterKey}] Choose the correct statement related to core concept #$idx. [1 Mark]"
                }
            }
        }

        val secB = (1..shortCount).map { idx ->
            val fItem = realFormulas.getOrNull(idx - 1)
            if (fItem != null) {
                "Q${mcqCount + idx}. State ${fItem.title} (${fItem.formula}) and explain its physical/mathematical significance. [2 Marks]"
            } else {
                "Q${mcqCount + idx}. Define & derive principle #$idx from $chapterKey with a neat labelled diagram/example. [2 Marks]"
            }
        }

        val secC = (1..longCount).map { idx ->
            "Q${mcqCount + shortCount + idx}. Explain in detail with complete derivation and a numerical application from $chapterKey ($board Board Pattern #${idx}). [5 Marks]"
        }

        return GeneratedBoardPaper(className, board, subject, chapter, fullMarks, secA, secB, secC, answerKeyList)
    }

    fun savePaperAsPdf(context: Context, paper: GeneratedBoardPaper): String? =
        savePaperWithResult(context, paper)?.displayPath

    fun savePaperWithResult(context: Context, paper: GeneratedBoardPaper): SavedPdfResult? {
        return try {
            val doc = PdfDocument()
            var pageNum = 1
            val pageWidth = 595
            val pageHeight = 842
            val marginX = 40f
            val maxTextWidth = pageWidth - (marginX * 2)

            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
            var page = doc.startPage(pageInfo)
            var canvas: Canvas = page.canvas

            val titlePaint = Paint().apply { color = Color.rgb(15, 23, 42); textSize = 15f; isFakeBoldText = true; isAntiAlias = true }
            val subPaint = Paint().apply { color = Color.rgb(79, 70, 229); textSize = 11f; isFakeBoldText = true; isAntiAlias = true }
            val bodyPaint = Paint().apply { color = Color.rgb(30, 41, 59); textSize = 10.5f; isAntiAlias = true }
            val footerPaint = Paint().apply { color = Color.rgb(100, 116, 139); textSize = 8.5f; isAntiAlias = true }
            val linePaint = Paint().apply { color = Color.rgb(203, 213, 225); strokeWidth = 1f }

            fun drawFooter() {
                canvas.drawLine(marginX, 812f, pageWidth - marginX, 812f, linePaint)
                canvas.drawText("ApexStudy • Ka17aan Apps (Developed by Kaishan Khan) | Page $pageNum", marginX, 826f, footerPaint)
            }

            var y = 46f
            canvas.drawText("APEXSTUDY • BOARD PRACTICE PAPER", marginX, y, titlePaint)
            y += 18f
            canvas.drawText("${paper.className} | ${paper.board} | ${paper.subject} | Max Marks: ${paper.fullMarks}", marginX, y, subPaint)
            y += 15f
            canvas.drawText("Chapter: ${paper.chapter}", marginX, y, subPaint)
            y += 10f
            canvas.drawLine(marginX, y, pageWidth - marginX, y, linePaint)
            y += 18f

            fun ensureSpace(needed: Float) {
                if (y + needed > 795f) {
                    drawFooter()
                    doc.finishPage(page)
                    pageNum++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create()
                    page = doc.startPage(pageInfo)
                    canvas = page.canvas
                    y = 46f
                }
            }

            fun drawWrappedText(text: String, paint: Paint, lineHeight: Float = 14f) {
                text.split("\n").forEach { paragraph ->
                    val words = paragraph.split(" ")
                    var line = ""
                    words.forEach { w ->
                        val candidate = if (line.isEmpty()) w else "$line $w"
                        if (paint.measureText(candidate) > maxTextWidth && line.isNotEmpty()) {
                            ensureSpace(lineHeight)
                            canvas.drawText(line, marginX, y, paint)
                            y += lineHeight
                            line = w
                        } else {
                            line = candidate
                        }
                    }
                    if (line.isNotEmpty()) {
                        ensureSpace(lineHeight)
                        canvas.drawText(line, marginX, y, paint)
                        y += lineHeight
                    }
                }
                y += 4f
            }

            fun drawSection(header: String, items: List<String>) {
                ensureSpace(32f)
                canvas.drawText(header, marginX, y, subPaint)
                y += 16f
                items.forEach { q -> drawWrappedText(q, bodyPaint) }
                y += 8f
            }

            drawSection("SECTION A — Objective / Multiple Choice (1 Mark Each)", paper.sectionA)
            drawSection("SECTION B — Short Answer Questions (2 Marks Each)", paper.sectionB)
            drawSection("SECTION C — Long Answer / Numericals (5 Marks Each)", paper.sectionC)

            if (paper.answerKey.isNotEmpty()) {
                drawSection("ANSWER KEY & QUICK REFERENCE", paper.answerKey)
            }

            drawFooter()
            doc.finishPage(page)

            val fileName = "ApexStudy_${paper.className.replace(" ", "")}_${System.currentTimeMillis()}.pdf"
            var savedUri: Uri? = null
            var savedAbsPath: String? = null
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/ApexStudy")
                }
                val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    context.contentResolver.openOutputStream(uri)?.use { doc.writeTo(it) }
                    savedUri = uri
                }
            } else {
                val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), "ApexStudy")
                dir.mkdirs()
                val outFile = File(dir, fileName)
                FileOutputStream(outFile).use { doc.writeTo(it) }
                savedAbsPath = outFile.absolutePath
            }
            doc.close()
            SavedPdfResult("Downloads/ApexStudy/$fileName", savedUri, savedAbsPath)
        } catch (_: Exception) {
            null
        }
    }
}
