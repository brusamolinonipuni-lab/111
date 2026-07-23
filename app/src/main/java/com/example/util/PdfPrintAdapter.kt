package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import com.example.data.model.MistakeEntity
import com.example.data.model.VariantQuestion
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class PrintMode {
    STUDENT_PRACTICE, // 学生练习卷 (预留作答留白)
    TEACHER_ANSWER   // 教师/答案卷 (附完整解析与易错点警示)
}

class PdfPrintAdapter(
    private val context: Context,
    private val mistakes: List<MistakeEntity>,
    private val printMode: PrintMode = PrintMode.STUDENT_PRACTICE,
    private val paperTitle: String = "【错题举一反三特训卷】",
    private val studentName: String = "姓名：______  班级：______"
) : PrintDocumentAdapter() {

    private var pageHeight = 842 // Standard A4 height in points (72 dpi approx or standard print points)
    private var pageWidth = 595  // Standard A4 width in points
    private var pdfDocument: PdfDocument? = null

    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val listType = Types.newParameterizedType(List::class.java, VariantQuestion::class.java)
    private val jsonAdapter = moshi.adapter<List<VariantQuestion>>(listType)

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?
    ) {
        pdfDocument = PdfDocument()

        pageWidth = newAttributes?.mediaSize?.widthMils?.let { (it * 72 / 1000) } ?: 595
        pageHeight = newAttributes?.mediaSize?.heightMils?.let { (it * 72 / 1000) } ?: 842

        if (cancellationSignal?.isCanceled == true) {
            callback?.onLayoutCancelled()
            return
        }

        val totalPages = calculateTotalPages()
        val info = PrintDocumentInfo.Builder("错题举一反三特训卷_${System.currentTimeMillis()}.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(totalPages)
            .build()

        callback?.onLayoutFinished(info, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?
    ) {
        val totalPages = calculateTotalPages()

        for (i in 0 until totalPages) {
            if (cancellationSignal?.isCanceled == true) {
                callback?.onWriteCancelled()
                return
            }

            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, i + 1).create()
            val page = pdfDocument?.startPage(pageInfo)
            page?.let {
                drawPageContent(it.canvas, i + 1, totalPages)
                pdfDocument?.finishPage(it)
            }
        }

        try {
            destination?.fileDescriptor?.let { fd ->
                pdfDocument?.writeTo(FileOutputStream(fd))
            }
            callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback?.onWriteFailed(e.message)
        } finally {
            pdfDocument?.close()
            pdfDocument = null
        }
    }

    private fun calculateTotalPages(): Int {
        // Simple heuristic: 1-2 mistakes per page depending on mode
        return if (printMode == PrintMode.STUDENT_PRACTICE) {
            (mistakes.size + 1) / 2.coerceAtLeast(1)
        } else {
            mistakes.size.coerceAtLeast(1)
        }
    }

    private fun drawPageContent(canvas: Canvas, currentPage: Int, totalPages: Int) {
        val paintText = Paint().apply {
            isAntiAlias = true
            color = Color.BLACK
            textSize = 12f
        }

        val paintTitle = Paint().apply {
            isAntiAlias = true
            color = Color.rgb(30, 64, 175) // Primary Dark Blue
            textSize = 18f
            isFakeBoldText = true
        }

        val paintSub = Paint().apply {
            isAntiAlias = true
            color = Color.DKGRAY
            textSize = 10f
        }

        val paintLine = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val paintDashed = Paint().apply {
            color = Color.GRAY
            strokeWidth = 0.8f
            pathEffect = DashPathEffect(floatArrayOf(4f, 4f), 0f)
            style = Paint.Style.STROKE
        }

        val margin = 36f
        var currentY = margin + 20f

        // Header on Page 1
        if (currentPage == 1) {
            canvas.drawText(paperTitle, margin, currentY, paintTitle)
            currentY += 20f

            val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            canvas.drawText("$studentName  |  打印日期：$dateStr", margin, currentY, paintSub)
            currentY += 12f

            canvas.drawLine(margin, currentY, pageWidth - margin, currentY, paintLine)
            currentY += 20f
        }

        // Draw mistakes for this page
        val startIndex = if (printMode == PrintMode.STUDENT_PRACTICE) (currentPage - 1) * 2 else currentPage - 1
        val endIndex = if (printMode == PrintMode.STUDENT_PRACTICE) {
            (startIndex + 2).coerceAtMost(mistakes.size)
        } else {
            (startIndex + 1).coerceAtMost(mistakes.size)
        }

        for (mIdx in startIndex until endIndex) {
            if (mIdx >= mistakes.size) break
            val mistake = mistakes[mIdx]
            val variants = try {
                jsonAdapter.fromJson(mistake.variantQuestionsJson) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }

            // Draw Section Box / Subject Tag
            val paintTagBg = Paint().apply {
                color = Color.rgb(238, 242, 255)
                style = Paint.Style.FILL
            }
            val paintTagText = Paint().apply {
                color = Color.rgb(29, 78, 216)
                textSize = 11f
                isFakeBoldText = true
            }

            val tagText = "【错题 #${mIdx + 1} · ${mistake.subject}】考点：${mistake.knowledgePoint}"
            val rect = RectF(margin, currentY, pageWidth - margin, currentY + 22f)
            canvas.drawRoundRect(rect, 4f, 4f, paintTagBg)
            canvas.drawText(tagText, margin + 8f, currentY + 15f, paintTagText)
            currentY += 30f

            // Original Question Title
            paintText.isFakeBoldText = true
            paintText.textSize = 11f
            currentY = drawWrappedText(canvas, "【原错题回顾】${mistake.originalQuestion}", margin, currentY, pageWidth - (margin * 2), paintText)
            currentY += 10f

            if (printMode == PrintMode.TEACHER_ANSWER && mistake.originalAnswer.isNotBlank()) {
                val paintAns = Paint().apply {
                    color = Color.rgb(22, 101, 52)
                    textSize = 10f
                }
                currentY = drawWrappedText(canvas, "【原题答案与解析】${mistake.originalAnswer} ${mistake.originalAnalysis}", margin, currentY, pageWidth - (margin * 2), paintAns)
                currentY += 10f
            }

            // Draw Variant Questions (举一反三)
            paintText.isFakeBoldText = true
            paintText.textSize = 11f
            canvas.drawText("⚡【举一反三变式训练】", margin, currentY, paintText)
            currentY += 16f

            paintText.isFakeBoldText = false
            paintText.textSize = 10f

            for ((vIdx, variant) in variants.withIndex()) {
                val varTitle = "（${vIdx + 1}）${variant.title.ifBlank { "变式训练 " + (vIdx + 1) }}"
                canvas.drawText(varTitle, margin + 8f, currentY, paintText)
                currentY += 14f

                currentY = drawWrappedText(canvas, variant.question, margin + 12f, currentY, pageWidth - (margin * 2) - 12f, paintText)
                currentY += 8f

                if (printMode == PrintMode.STUDENT_PRACTICE) {
                    // Draw answer writing dashed lines for student mode
                    canvas.drawLine(margin + 12f, currentY + 12f, pageWidth - margin, currentY + 12f, paintDashed)
                    canvas.drawLine(margin + 12f, currentY + 28f, pageWidth - margin, currentY + 28f, paintDashed)
                    currentY += 38f
                } else {
                    // Teacher Mode: Draw Answers & Analysis & Error Points
                    val paintAns = Paint().apply {
                        color = Color.rgb(22, 101, 52)
                        textSize = 9.5f
                    }
                    val paintErr = Paint().apply {
                        color = Color.rgb(185, 28, 28) // Red warning
                        textSize = 9.5f
                    }

                    if (variant.answer.isNotBlank()) {
                        currentY = drawWrappedText(canvas, "  参考答案：${variant.answer}", margin + 12f, currentY, pageWidth - (margin * 2) - 12f, paintAns)
                        currentY += 4f
                    }
                    if (variant.analysis.isNotBlank()) {
                        currentY = drawWrappedText(canvas, "  详细解析：${variant.analysis}", margin + 12f, currentY, pageWidth - (margin * 2) - 12f, paintAns)
                        currentY += 4f
                    }
                    if (variant.errorPoints.isNotBlank()) {
                        currentY = drawWrappedText(canvas, "  易错点提示：${variant.errorPoints}", margin + 12f, currentY, pageWidth - (margin * 2) - 12f, paintErr)
                        currentY += 8f
                    }
                }
            }

            currentY += 15f
            canvas.drawLine(margin, currentY, pageWidth - margin, currentY, paintLine)
            currentY += 15f
        }

        // Footer: Page Number
        paintSub.textSize = 9f
        canvas.drawText("第 $currentPage 页 / 共 $totalPages 页", pageWidth / 2f - 30f, pageHeight - margin / 2f, paintSub)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        val words = text.split("\n")
        val lineHeight = paint.textSize * 1.35f

        for (paragraph in words) {
            var line = ""
            for (char in paragraph) {
                val testLine = line + char
                val testWidth = paint.measureText(testLine)
                if (testWidth > maxWidth) {
                    canvas.drawText(line, x, y, paint)
                    line = "" + char
                    y += lineHeight
                } else {
                    line = testLine
                }
            }
            if (line.isNotEmpty()) {
                canvas.drawText(line, x, y, paint)
                y += lineHeight
            }
        }
        return y
    }

    companion object {
        fun doPrint(
            context: Context,
            mistakes: List<MistakeEntity>,
            printMode: PrintMode = PrintMode.STUDENT_PRACTICE,
            paperTitle: String = "【错题举一反三特训卷】",
            studentName: String = "姓名：______  班级：______"
        ) {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            val jobName = "错题打印_${System.currentTimeMillis()}"
            val adapter = PdfPrintAdapter(context, mistakes, printMode, paperTitle, studentName)
            printManager?.print(jobName, adapter, null)
        }
    }
}
