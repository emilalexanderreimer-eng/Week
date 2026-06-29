package com.weekplanner.app.print

import android.content.Context
import android.graphics.*
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.pdf.PrintedPdfDocument
import com.weekplanner.app.data.model.Event
import com.weekplanner.app.utils.WeekUtils
import java.io.FileOutputStream

class WeekPrintAdapter(
    private val context: Context,
    private val events: List<Event>,
    private val weekYear: Int,
    private val weekNumber: Int,
) : PrintDocumentAdapter() {

    private var pdfDocument: PrintedPdfDocument? = null

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }
        pdfDocument = PrintedPdfDocument(context, newAttributes)
        callback.onLayoutFinished(
            PrintDocumentInfo.Builder("Wochenplan_KW${weekNumber}.pdf")
                .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                .setPageCount(1)
                .build(),
            newAttributes != oldAttributes
        )
    }

    override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        val doc = pdfDocument ?: run {
            callback.onWriteFailed("PDF document not initialized")
            return
        }
        val page = doc.startPage(0)
        drawWeek(page.canvas)
        doc.finishPage(page)

        try {
            doc.writeTo(FileOutputStream(destination.fileDescriptor))
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            callback.onWriteFailed(e.message)
        } finally {
            doc.close()
        }
    }

    private fun drawWeek(canvas: Canvas) {
        val width = canvas.width.toFloat()
        val height = canvas.height.toFloat()
        val margin = 36f
        val headerH = 60f
        val colW = (width - 2 * margin) / 7f

        val paintBg = Paint().apply { color = Color.WHITE }
        val paintHeader = Paint().apply { color = Color.rgb(101, 80, 164) }
        val paintHeaderText = Paint().apply {
            color = Color.WHITE
            textSize = 14f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintTitle = Paint().apply {
            color = Color.BLACK
            textSize = 16f
            isFakeBoldText = true
            textAlign = Paint.Align.CENTER
        }
        val paintLine = Paint().apply {
            color = Color.rgb(200, 200, 200)
            strokeWidth = 0.5f
        }
        val paintEvent = Paint().apply { color = Color.rgb(101, 80, 164) }
        val paintEventText = Paint().apply {
            color = Color.WHITE
            textSize = 9f
        }
        val paintTimeText = Paint().apply {
            color = Color.rgb(120, 120, 120)
            textSize = 9f
        }

        canvas.drawRect(0f, 0f, width, height, paintBg)

        // Title
        val monday = WeekUtils.mondayOfWeek(weekYear, weekNumber)
        val sunday = monday.plusDays(6)
        canvas.drawText(
            "Wochenplan  KW$weekNumber  |  ${monday.dayOfMonth}.${monday.monthValue}. – ${sunday.dayOfMonth}.${sunday.monthValue}.${sunday.year}",
            width / 2, margin + 18f, paintTitle
        )

        val tableTop = margin + headerH
        val tableBottom = height - margin
        val tableLeft = margin
        val tableRight = width - margin

        // Day column headers
        for (i in 0 until 7) {
            val x = tableLeft + i * colW
            canvas.drawRect(x, tableTop, x + colW, tableTop + 30f, paintHeader)
            canvas.drawText(
                WeekUtils.DAY_NAMES_FULL[i],
                x + colW / 2, tableTop + 21f, paintHeaderText
            )
        }

        // Vertical lines
        for (i in 0..7) {
            val x = tableLeft + i * colW
            canvas.drawLine(x, tableTop, x, tableBottom, paintLine)
        }

        // Events grouped by day
        val byDay = events.groupBy { it.dayOfWeek }
        val totalMinutes = 14 * 60  // 06:00 – 20:00 displayed range
        val bodyTop = tableTop + 30f
        val bodyH = tableBottom - bodyTop

        for (dayIndex in 1..7) {
            val dayEvents = byDay[dayIndex] ?: continue
            val colLeft = tableLeft + (dayIndex - 1) * colW + 2f

            for (event in dayEvents) {
                val startMin = (event.hourOfDay - 6) * 60 + event.minuteOfHour
                val top = bodyTop + (startMin.toFloat() / totalMinutes) * bodyH
                val bottom = (top + (event.durationMinutes.toFloat() / totalMinutes) * bodyH)
                    .coerceAtMost(tableBottom - 2f)

                val eventPaint = Paint().apply { color = event.color.toInt() or (0xFF shl 24).toInt() }
                canvas.drawRect(colLeft, top, colLeft + colW - 4f, bottom, eventPaint)

                val time = WeekUtils.formatTime(event.hourOfDay, event.minuteOfHour)
                canvas.drawText("$time ${event.title}", colLeft + 2f, top + 10f, paintEventText)
                if (event.description.isNotBlank() && (bottom - top) > 22f) {
                    canvas.drawText(event.description, colLeft + 2f, top + 20f, paintEventText)
                }
            }
        }

        // Hour guides (every 2 h)
        for (h in 6..20 step 2) {
            val y = bodyTop + ((h - 6) * 60f / totalMinutes) * bodyH
            canvas.drawLine(tableLeft, y, tableRight, y, paintLine)
            canvas.drawText("$h:00", tableLeft - margin + 2f, y + 4f, paintTimeText)
        }
    }
}
