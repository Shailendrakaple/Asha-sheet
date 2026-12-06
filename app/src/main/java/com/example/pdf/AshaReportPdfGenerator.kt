package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.ActivityGroup
import com.example.data.model.IncentiveField
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object AshaReportPdfGenerator {
    // A4 Landscape at 72 PostScript points per inch
    const val PAGE_WIDTH = 842
    const val PAGE_HEIGHT = 595

    private const val MARGIN_LEFT = 22f
    private const val MARGIN_RIGHT = 22f
    private const val TABLE_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT // 798f

    private const val COL_SR_WIDTH = 22f
    private const val COL_NAME_WIDTH = 106f
    private const val COL_TOTAL_WIDTH = 47.6f
    private const val COL_FIRST_ACTIVITY_WIDTH = 27f // Record keeping (1500)
    private const val COL_OTHER_ACTIVITY_WIDTH = 22.9f // 26 columns * 22.9 = 595.4f; total = 798.0f

    private const val GROUP_HEADER_HEIGHT = 18f
    private const val FIELD_HEADER_HEIGHT = 100f
    private const val HEADER_TOTAL_HEIGHT = GROUP_HEADER_HEIGHT + FIELD_HEADER_HEIGHT
    private const val TOTAL_ROW_HEIGHT = 17f

    fun generateToFile(
        context: Context,
        report: IncentiveReportEntity,
        workers: List<AshaWorkerEntity>,
        outputFile: File,
    ): File {
        outputFile.parentFile?.mkdirs()
        FileOutputStream(outputFile).use { stream ->
            generateToStream(context, report, workers, stream)
        }
        return outputFile
    }

    fun generateToStream(
        context: Context,
        report: IncentiveReportEntity,
        workers: List<AshaWorkerEntity>,
        outputStream: OutputStream,
    ) {
        val devanagariRegular = ResourcesCompat.getFont(context, R.font.noto_sans_devanagari)
            ?: Typeface.SANS_SERIF
        val devanagariBold = Typeface.create(devanagariRegular, Typeface.BOLD)
        val serifBold = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        val serifRegular = Typeface.create(Typeface.SERIF, Typeface.NORMAL)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 0.75f
        }
        val thickBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1.1f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 13.5f
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 10.2f
            textAlign = Paint.Align.CENTER
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 9.2f
            textAlign = Paint.Align.CENTER
        }
        val groupHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifBold
            textSize = 6.6f
        }
        val verticalHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifBold
            textSize = 6.3f
        }
        val nameHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifBold
            textSize = 8.2f
        }
        val srPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifRegular
            textSize = 7.4f
            textAlign = Paint.Align.CENTER
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 7.8f
            textAlign = Paint.Align.LEFT
        }
        val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifRegular
            textSize = 8.6f
            textAlign = Paint.Align.CENTER
        }
        val totalNumberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifBold
            textSize = 8.8f
            textAlign = Paint.Align.CENTER
        }
        val signaturePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 8.6f
            textAlign = Paint.Align.CENTER
        }
        val zebraPaint = Paint().apply {
            color = Color.rgb(249, 250, 249)
            style = Paint.Style.FILL
        }
        val headerBgPaint = Paint().apply {
            color = Color.rgb(245, 247, 246)
            style = Paint.Style.FILL
        }

        // Compute exact column x-positions
        val fields = IncentiveField.entries
        val colWidths = FloatArray(fields.size + 3)
        colWidths[0] = COL_SR_WIDTH
        colWidths[1] = COL_NAME_WIDTH
        for (i in fields.indices) {
            colWidths[i + 2] = if (i == 0) COL_FIRST_ACTIVITY_WIDTH else COL_OTHER_ACTIVITY_WIDTH
        }
        colWidths[colWidths.lastIndex] = COL_TOTAL_WIDTH

        val colStarts = FloatArray(colWidths.size + 1)
        colStarts[0] = MARGIN_LEFT
        for (i in colWidths.indices) {
            colStarts[i + 1] = colStarts[i] + colWidths[i]
        }

        val maxRowsPerPage = if (workers.size <= 24) 24 else 22
        val chunks: List<List<AshaWorkerEntity>> = if (workers.isEmpty()) {
            listOf(emptyList())
        } else {
            workers.chunked(maxRowsPerPage)
        }
        val grandTotal = workers.sumOf { it.totalIncentive }

        val pdfDocument = PdfDocument()
        try {
            chunks.forEachIndexed { pageIndex, pageWorkers ->
                val isLastPage = pageIndex == chunks.lastIndex
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                // 1. Top Report Header
                val centerX = PAGE_WIDTH / 2f
                canvas.drawText(report.organizationTitle, centerX, 34f, titlePaint)
                canvas.drawText(report.schemeTitle, centerX, 49f, subtitlePaint)
                val metaLine = "प्राथमिक आरोग्य केंद्र ......${report.phcName}   महिना ----${report.monthName} ------${report.year}"
                canvas.drawText(metaLine, centerX, 63f, metaPaint)

                // 2. Table Header
                val tableTop = 70f
                val groupBottom = tableTop + GROUP_HEADER_HEIGHT
                val headerBottom = tableTop + HEADER_TOTAL_HEIGHT

                // Subtle header tint
                canvas.drawRect(MARGIN_LEFT, tableTop, MARGIN_LEFT + TABLE_WIDTH, headerBottom, headerBgPaint)

                // Draw merged Sr. No. header
                drawCenteredWrappedText(
                    canvas = canvas,
                    text = "Sr.No.",
                    left = colStarts[0] + 1f,
                    top = tableTop,
                    width = colWidths[0] - 2f,
                    height = HEADER_TOTAL_HEIGHT,
                    paint = nameHeaderPaint.apply { textSize = 7.0f },
                )
                // Draw merged Asha Name header
                drawCenteredWrappedText(
                    canvas = canvas,
                    text = "Asha Name",
                    left = colStarts[1] + 2f,
                    top = tableTop,
                    width = colWidths[1] - 4f,
                    height = HEADER_TOTAL_HEIGHT,
                    paint = nameHeaderPaint.apply { textSize = 8.4f },
                )
                // Draw merged TOTAL Incentive (Rs.) header
                drawCenteredWrappedText(
                    canvas = canvas,
                    text = "TOTAL\nIncentive\n(Rs.)",
                    left = colStarts[colWidths.lastIndex] + 2f,
                    top = tableTop,
                    width = colWidths.last() - 4f,
                    height = HEADER_TOTAL_HEIGHT,
                    paint = nameHeaderPaint.apply { textSize = 7.4f },
                )

                // Draw Activity Group Spans (Row A)
                var fieldColIdx = 2
                for (group in ActivityGroup.entries) {
                    val count = group.fields.size
                    val gxStart = colStarts[fieldColIdx]
                    val gxEnd = colStarts[fieldColIdx + count]
                    canvas.drawRect(gxStart, tableTop, gxEnd, groupBottom, borderPaint)
                    val gPaint = TextPaint(groupHeaderPaint).apply {
                        textSize = if (count == 1) 5.8f else 6.6f
                    }
                    drawCenteredWrappedText(
                        canvas = canvas,
                        text = group.pdfHeader,
                        left = gxStart + 1f,
                        top = tableTop + 1f,
                        width = (gxEnd - gxStart) - 2f,
                        height = GROUP_HEADER_HEIGHT - 2f,
                        paint = gPaint,
                    )
                    fieldColIdx += count
                }

                // Draw Vertical Field Headers (Row B)
                for (i in fields.indices) {
                    val cIdx = i + 2
                    val fxStart = colStarts[cIdx]
                    val fxWidth = colWidths[cIdx]
                    canvas.drawRect(fxStart, groupBottom, fxStart + fxWidth, headerBottom, borderPaint)
                    drawRotatedHeaderText(
                        canvas = canvas,
                        text = fields[i].pdfHeader,
                        cellLeft = fxStart,
                        cellTop = groupBottom,
                        cellWidth = fxWidth,
                        cellHeight = FIELD_HEADER_HEIGHT,
                        paint = verticalHeaderPaint,
                    )
                }

                // Outer borders for Sr. No., Asha Name, Total header cells
                canvas.drawRect(colStarts[0], tableTop, colStarts[1], headerBottom, borderPaint)
                canvas.drawRect(colStarts[1], tableTop, colStarts[2], headerBottom, borderPaint)
                canvas.drawRect(
                    colStarts[colWidths.lastIndex],
                    tableTop,
                    colStarts[colWidths.size],
                    headerBottom,
                    borderPaint,
                )

                // 3. Data Rows
                val availableRowsHeight = if (isLastPage) {
                    (PAGE_HEIGHT - 86f) - headerBottom - TOTAL_ROW_HEIGHT
                } else {
                    (PAGE_HEIGHT - 36f) - headerBottom
                }
                val rowHeight = if (pageWorkers.isEmpty()) {
                    15f
                } else {
                    (availableRowsHeight / pageWorkers.size.coerceAtLeast(1)).coerceIn(12.2f, 15.2f)
                }

                var currentY = headerBottom
                pageWorkers.forEachIndexed { rIdx, worker ->
                    val rowBottom = currentY + rowHeight
                    if (rIdx % 2 == 1) {
                        canvas.drawRect(MARGIN_LEFT, currentY, MARGIN_LEFT + TABLE_WIDTH, rowBottom, zebraPaint)
                    }
                    val textBaseline = currentY + (rowHeight / 2f) - ((numberPaint.descent() + numberPaint.ascent()) / 2f)
                    val nameBaseline = currentY + (rowHeight / 2f) - ((namePaint.descent() + namePaint.ascent()) / 2f)

                    // Sr. No.
                    canvas.drawText(
                        worker.serialNo.toString(),
                        colStarts[0] + colWidths[0] / 2f,
                        textBaseline,
                        srPaint,
                    )

                    // Asha Name (auto-fit width if long)
                    val maxNameWidth = colWidths[1] - 6f
                    val fittedNamePaint = Paint(namePaint)
                    while (fittedNamePaint.measureText(worker.ashaName) > maxNameWidth && fittedNamePaint.textSize > 5.5f) {
                        fittedNamePaint.textSize -= 0.3f
                    }
                    canvas.drawText(worker.ashaName, colStarts[1] + 3f, nameBaseline, fittedNamePaint)

                    // 27 activity values
                    for (i in fields.indices) {
                        val cIdx = i + 2
                        val valueText = worker.getValue(fields[i]).toString()
                        val cellCenterX = colStarts[cIdx] + colWidths[cIdx] / 2f
                        val cellPaint = if (valueText.length >= 4) {
                            Paint(numberPaint).apply { textSize = 7.7f }
                        } else {
                            numberPaint
                        }
                        canvas.drawText(valueText, cellCenterX, textBaseline, cellPaint)
                    }

                    // Row Total
                    val totalCenterX = colStarts[colWidths.lastIndex] + colWidths.last() / 2f
                    canvas.drawText(worker.totalIncentive.toString(), totalCenterX, textBaseline, totalNumberPaint)

                    // Horizontal line at row bottom
                    canvas.drawLine(MARGIN_LEFT, rowBottom, MARGIN_LEFT + TABLE_WIDTH, rowBottom, borderPaint)
                    currentY = rowBottom
                }

                // Vertical lines for data rows
                for (x in colStarts) {
                    canvas.drawLine(x, headerBottom, x, currentY, borderPaint)
                }

                // 4. Grand Total Row & Signatures on Last Page
                if (isLastPage) {
                    val totalBottom = currentY + TOTAL_ROW_HEIGHT
                    canvas.drawRect(MARGIN_LEFT, currentY, MARGIN_LEFT + TABLE_WIDTH, totalBottom, headerBgPaint)
                    val totalBaseline = currentY + (TOTAL_ROW_HEIGHT / 2f) -
                        ((totalNumberPaint.descent() + totalNumberPaint.ascent()) / 2f)

                    val totalLabelPaint = Paint(totalNumberPaint).apply {
                        textAlign = Paint.Align.LEFT
                        textSize = 8.4f
                    }
                    canvas.drawText("TOTAL", colStarts[1] + 4f, totalBaseline, totalLabelPaint)

                    val grandTotalCenterX = colStarts[colWidths.lastIndex] + colWidths.last() / 2f
                    canvas.drawText(grandTotal.toString(), grandTotalCenterX, totalBaseline, totalNumberPaint)

                    // Draw outer border of total row + divider before grand total cell
                    canvas.drawRect(MARGIN_LEFT, currentY, MARGIN_LEFT + TABLE_WIDTH, totalBottom, thickBorderPaint)
                    canvas.drawLine(
                        colStarts[colWidths.lastIndex],
                        currentY,
                        colStarts[colWidths.lastIndex],
                        totalBottom,
                        thickBorderPaint,
                    )
                    currentY = totalBottom

                    // Outer crisp table border
                    canvas.drawRect(MARGIN_LEFT, tableTop, MARGIN_LEFT + TABLE_WIDTH, currentY, thickBorderPaint)

                    // Signature block at bottom
                    val sigY = (currentY + 34f).coerceAtMost(PAGE_HEIGHT - 34f)
                    val leftSigX = MARGIN_LEFT + TABLE_WIDTH * 0.21f
                    val rightSigX = MARGIN_LEFT + TABLE_WIDTH * 0.80f

                    canvas.drawText(report.leftSignatoryTitle, leftSigX, sigY, signaturePaint)
                    canvas.drawText(report.leftSignatoryPlace, leftSigX, sigY + 12.5f, signaturePaint)

                    canvas.drawText(report.rightSignatoryTitle, rightSigX, sigY, signaturePaint)
                    canvas.drawText(report.rightSignatoryPlace, rightSigX, sigY + 12.5f, signaturePaint)
                } else {
                    canvas.drawRect(MARGIN_LEFT, tableTop, MARGIN_LEFT + TABLE_WIDTH, currentY, thickBorderPaint)
                    val pageNumPaint = Paint(srPaint).apply { textAlign = Paint.Align.RIGHT }
                    canvas.drawText(
                        "Page ${pageIndex + 1} / ${chunks.size}",
                        MARGIN_LEFT + TABLE_WIDTH,
                        PAGE_HEIGHT - 14f,
                        pageNumPaint,
                    )
                }

                pdfDocument.finishPage(page)
            }
            pdfDocument.writeTo(outputStream)
        } finally {
            pdfDocument.close()
        }
    }

    private fun drawCenteredWrappedText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        paint: TextPaint,
    ) {
        val safeWidth = width.toInt().coerceAtLeast(8)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .setLineSpacing(0f, 0.95f)
            .build()
        canvas.save()
        canvas.clipRect(left, top, left + width, top + height)
        val dy = top + ((height - layout.height) / 2f).coerceAtLeast(0f)
        canvas.translate(left, dy)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawRotatedHeaderText(
        canvas: Canvas,
        text: String,
        cellLeft: Float,
        cellTop: Float,
        cellWidth: Float,
        cellHeight: Float,
        paint: TextPaint,
    ) {
        val textWidth = (cellHeight - 6f).toInt().coerceAtLeast(16)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .setLineSpacing(0f, 0.92f)
            .build()

        canvas.save()
        canvas.clipRect(cellLeft, cellTop, cellLeft + cellWidth, cellTop + cellHeight)
        val cx = cellLeft + cellWidth / 2f
        val cy = cellTop + cellHeight / 2f
        canvas.translate(cx, cy)
        canvas.rotate(-90f)
        canvas.translate(-textWidth / 2f, -layout.height / 2f)
        layout.draw(canvas)
        canvas.restore()
    }
}
