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
import com.example.data.local.HeadwiseRecordEntity
import com.example.data.local.HeadwiseReportEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object HeadwiseReportPdfGenerator {
    // Landscape dimensions: 792 x 612 pt (matches ASHA_Vadiv_Mandhan_2026-11_e917effe.pdf)
    const val PAGE_WIDTH = 792
    const val PAGE_HEIGHT = 612

    private const val MARGIN_LEFT = 24f
    private const val MARGIN_RIGHT = 24f
    private const val TABLE_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT // 744f

    // 10 Column Widths totaling 744f:
    private const val COL_SR_WIDTH = 26f
    private const val COL_NAME_WIDTH = 144f
    private const val COL_VILLAGE_WIDTH = 94f
    private const val COL_INFO_WIDTH = 72f
    private const val COL_VHNC_WIDTH = 70f
    private const val COL_VHND_WIDTH = 64f
    private const val COL_PHC_WIDTH = 64f
    private const val COL_COVID_WIDTH = 64f
    private const val COL_BASE_TOTAL_WIDTH = 68f
    private const val COL_GRAND_TOTAL_WIDTH = 78f

    private const val HEADER_ROW_HEIGHT = 56f
    private const val WORKER_ROW_HEIGHT = 18.5f
    private const val SUMMARY_ROW_HEIGHT = 22f

    fun generateToFile(
        context: Context,
        report: HeadwiseReportEntity,
        records: List<HeadwiseRecordEntity>,
        outputFile: File,
    ): File {
        outputFile.parentFile?.mkdirs()
        FileOutputStream(outputFile).use { stream ->
            generateToStream(context, report, records, stream)
        }
        return outputFile
    }

    fun generateToStream(
        context: Context,
        report: HeadwiseReportEntity,
        records: List<HeadwiseRecordEntity>,
        outputStream: OutputStream,
    ) {
        val devanagariRegular = ResourcesCompat.getFont(context, R.font.inter)
            ?: Typeface.SANS_SERIF
        val devanagariBold = Typeface.create(devanagariRegular, Typeface.BOLD)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val thickBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1.3f
        }
        val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFD1D5DB.toInt() // Soft grey header fill matching the PDF
            style = Paint.Style.FILL
        }
        val pageTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 13.5f
            textAlign = Paint.Align.CENTER
        }
        val subHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 11.5f
        }
        val cellBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 8.5f
        }
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariRegular
            textSize = 8.2f
        }
        val headerTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 7.4f
        }
        val signaturePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 10.5f
            textAlign = Paint.Align.CENTER
        }

        val pdfDoc = PdfDocument()

        // Split records across 2 pages: rows 0..21 on Page 1, rows 22..end on Page 2
        val rowsPerPage = 22
        val totalPages = (records.size + rowsPerPage - 1) / rowsPerPage
        val pagesCount = totalPages.coerceAtLeast(1)

        val colX = FloatArray(11)
        colX[0] = MARGIN_LEFT
        colX[1] = colX[0] + COL_SR_WIDTH
        colX[2] = colX[1] + COL_NAME_WIDTH
        colX[3] = colX[2] + COL_VILLAGE_WIDTH
        colX[4] = colX[3] + COL_INFO_WIDTH
        colX[5] = colX[4] + COL_VHNC_WIDTH
        colX[6] = colX[5] + COL_VHND_WIDTH
        colX[7] = colX[6] + COL_PHC_WIDTH
        colX[8] = colX[7] + COL_COVID_WIDTH
        colX[9] = colX[8] + COL_BASE_TOTAL_WIDTH
        colX[10] = colX[9] + COL_GRAND_TOTAL_WIDTH // 768f (MARGIN_LEFT + TABLE_WIDTH)

        val grandSumCol10 = records.sumOf { it.totalAllowance }

        for (pageIdx in 0 until pagesCount) {
            val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIdx + 1).create()
            val page = pdfDoc.startPage(pageInfo)
            val canvas = page.canvas

            val startRowIdx = pageIdx * rowsPerPage
            val endRowIdx = (startRowIdx + rowsPerPage).coerceAtMost(records.size)
            val pageRecords = records.subList(startRowIdx, endRowIdx)

            var currentY = 32f

            // 1. Title
            if (pageIdx == 0) {
                val fullTitle = "ASHA State Govt Fund Headwise Report - ${report.monthName} ${report.year}"
                canvas.drawText(fullTitle, PAGE_WIDTH / 2f, currentY, pageTitlePaint)
                currentY += 24f

                // 2. Sub-header: PHC Name (left) and Taluka Name (right)
                val phcText = "Primary Health Centre: ${report.phcName}"
                val talukaText = "Taluka: ${report.talukaName}"
                canvas.drawText(phcText, MARGIN_LEFT + 140f, currentY, subHeaderPaint)
                canvas.drawText(talukaText, PAGE_WIDTH - MARGIN_RIGHT - 240f, currentY, subHeaderPaint)
                currentY += 18f
            } else {
                currentY += 10f
            }

            // 3. Draw Table Header
            val headerTop = currentY
            val headerBottom = headerTop + HEADER_ROW_HEIGHT

            // Background fill for header
            canvas.drawRect(MARGIN_LEFT, headerTop, colX[10], headerBottom, headerBgPaint)
            canvas.drawRect(MARGIN_LEFT, headerTop, colX[10], headerBottom, borderPaint)

            // Vertical column dividers in header
            for (i in 1..9) {
                canvas.drawLine(colX[i], headerTop, colX[i], headerBottom, borderPaint)
            }

            // Headers text
            drawCenteredTextInBox(canvas, "Sr.No.", headerTextPaint, colX[0], headerTop + 20f, COL_SR_WIDTH)
            drawCenteredTextInBox(canvas, "ASHA Name", headerTextPaint, colX[1], headerTop + 20f, COL_NAME_WIDTH)
            drawCenteredTextInBox(canvas, "Village Name", headerTextPaint, colX[2], headerTop + 20f, COL_VILLAGE_WIDTH)

            drawMultiLineInBox(
                canvas = canvas,
                text = "Info & Report\nCompilation &\nSubmission\n(Rs.3050/-)",
                paint = headerTextPaint,
                left = colX[3] + 2f,
                top = headerTop + 6f,
                width = COL_INFO_WIDTH - 4f,
                align = Layout.Alignment.ALIGN_CENTER,
            )

            drawMultiLineInBox(
                canvas = canvas,
                text = "VHNC\nMeeting /\nHealth Comm.\n(Rs.525/-)",
                paint = headerTextPaint,
                left = colX[4] + 2f,
                top = headerTop + 6f,
                width = COL_VHNC_WIDTH - 4f,
                align = Layout.Alignment.ALIGN_CENTER,
            )

            drawMultiLineInBox(
                canvas = canvas,
                text = "VHND /\nUHND\n(Rs.600/-)",
                paint = headerTextPaint,
                left = colX[5] + 2f,
                top = headerTop + 10f,
                width = COL_VHND_WIDTH - 4f,
                align = Layout.Alignment.ALIGN_CENTER,
            )

            drawMultiLineInBox(
                canvas = canvas,
                text = "PHC /\nUPHC\nMonthly Meet\n(Rs.325/-)",
                paint = headerTextPaint,
                left = colX[6] + 2f,
                top = headerTop + 6f,
                width = COL_PHC_WIDTH - 4f,
                align = Layout.Alignment.ALIGN_CENTER,
            )

            drawMultiLineInBox(
                canvas = canvas,
                text = "COVID /\nField Duty\n(Rs.500/-)",
                paint = headerTextPaint,
                left = colX[7] + 2f,
                top = headerTop + 10f,
                width = COL_COVID_WIDTH - 4f,
                align = Layout.Alignment.ALIGN_CENTER,
            )

            drawMultiLineInBox(
                canvas = canvas,
                text = "Total\n(Rs.5000/-)",
                paint = headerTextPaint,
                left = colX[8] + 2f,
                top = headerTop + 14f,
                width = COL_BASE_TOTAL_WIDTH - 4f,
                align = Layout.Alignment.ALIGN_CENTER,
            )

            drawMultiLineInBox(
                canvas = canvas,
                text = "Grand Total\nAllowance\n(Rs.10,000/-)",
                paint = headerTextPaint,
                left = colX[9] + 2f,
                top = headerTop + 8f,
                width = COL_GRAND_TOTAL_WIDTH - 4f,
                align = Layout.Alignment.ALIGN_CENTER,
            )

            currentY = headerBottom

            // 4. Data Rows for this Page
            pageRecords.forEach { worker ->
                val rowTop = currentY
                val rowBottom = rowTop + WORKER_ROW_HEIGHT

                canvas.drawRect(MARGIN_LEFT, rowTop, colX[10], rowBottom, borderPaint)

                // Vertical column borders
                for (i in 1..9) {
                    canvas.drawLine(colX[i], rowTop, colX[i], rowBottom, borderPaint)
                }

                // Col 1: Serial No
                val srStr = worker.serialNo.toString()
                canvas.drawText(srStr, colX[0] + (COL_SR_WIDTH / 2f) - (cellTextPaint.measureText(srStr) / 2f), rowTop + 13f, cellTextPaint)

                // Col 2: ASHA Name
                canvas.drawText(worker.ashaName, colX[1] + 5f, rowTop + 13f, cellTextPaint)

                // Col 3: Village Name
                canvas.drawText(worker.villageName, colX[2] + 5f, rowTop + 13f, cellTextPaint)

                // Col 4: Info (3050)
                val infoStr = worker.infoReportAmount.toString()
                canvas.drawText(infoStr, colX[3] + (COL_INFO_WIDTH / 2f) - (cellTextPaint.measureText(infoStr) / 2f), rowTop + 13f, cellTextPaint)

                // Col 5: VHNC (525)
                val vhncStr = worker.vhncMeetingAmount.toString()
                canvas.drawText(vhncStr, colX[4] + (COL_VHNC_WIDTH / 2f) - (cellTextPaint.measureText(vhncStr) / 2f), rowTop + 13f, cellTextPaint)

                // Col 6: VHND (600 or 0)
                val vhndStr = worker.vhndAmount.toString()
                canvas.drawText(vhndStr, colX[5] + (COL_VHND_WIDTH / 2f) - (cellTextPaint.measureText(vhndStr) / 2f), rowTop + 13f, cellTextPaint)

                // Col 7: PHC (325)
                val phcStr = worker.phcMeetingAmount.toString()
                canvas.drawText(phcStr, colX[6] + (COL_PHC_WIDTH / 2f) - (cellTextPaint.measureText(phcStr) / 2f), rowTop + 13f, cellTextPaint)

                // Col 8: Covid (500)
                val covidStr = worker.covidDutyAmount.toString()
                canvas.drawText(covidStr, colX[7] + (COL_COVID_WIDTH / 2f) - (cellTextPaint.measureText(covidStr) / 2f), rowTop + 13f, cellTextPaint)

                // Col 9: Base Total (5000 / 4400)
                val baseStr = "5000" // Form printed as 5000 standard
                canvas.drawText(baseStr, colX[8] + (COL_BASE_TOTAL_WIDTH / 2f) - (cellTextPaint.measureText(baseStr) / 2f), rowTop + 13f, cellTextPaint)

                // Col 10: Grand Total (10000 or 9400)
                val totalStr = worker.totalAllowance.toString()
                canvas.drawText(totalStr, colX[9] + (COL_GRAND_TOTAL_WIDTH / 2f) - (cellTextPaint.measureText(totalStr) / 2f), rowTop + 13f, cellTextPaint)

                currentY = rowBottom
            }

            // 5. Total Row and Signatures on the Last Page
            if (pageIdx == pagesCount - 1) {
                val totalTop = currentY
                val totalBottom = totalTop + SUMMARY_ROW_HEIGHT

                canvas.drawRect(MARGIN_LEFT, totalTop, colX[10], totalBottom, thickBorderPaint)

                for (i in 1..9) {
                    canvas.drawLine(colX[i], totalTop, colX[i], totalBottom, borderPaint)
                }

                // "Total" in Col 2
                canvas.drawText("Total", colX[1] + 12f, totalTop + 15f, cellBoldPaint)

                // Grand Total in Col 10: "434000"
                val sumStr = grandSumCol10.toString()
                canvas.drawText(sumStr, colX[9] + (COL_GRAND_TOTAL_WIDTH / 2f) - (cellBoldPaint.measureText(sumStr) / 2f), totalTop + 15f, cellBoldPaint)

                currentY = totalBottom + 45f

                // 3 Signatures: Left, Center, Right
                val leftX = MARGIN_LEFT + 120f
                val centerX = PAGE_WIDTH / 2f
                val rightX = PAGE_WIDTH - MARGIN_RIGHT - 130f

                canvas.drawText(report.leftSignatoryTitle, leftX, currentY, signaturePaint)
                canvas.drawText(report.centerSignatoryTitle, centerX, currentY, signaturePaint)
                canvas.drawText(report.rightSignatoryTitle, rightX, currentY, signaturePaint)
            }

            pdfDoc.finishPage(page)
        }

        pdfDoc.writeTo(outputStream)
        pdfDoc.close()
    }

    private fun drawCenteredTextInBox(
        canvas: Canvas,
        text: String,
        paint: Paint,
        left: Float,
        y: Float,
        boxWidth: Float,
    ) {
        val textWidth = paint.measureText(text)
        val x = left + (boxWidth - textWidth) / 2f
        canvas.drawText(text, x, y, paint)
    }

    private fun drawMultiLineInBox(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        left: Float,
        top: Float,
        width: Float,
        align: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
    ) {
        val safeWidth = width.toInt().coerceAtLeast(10)
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, safeWidth)
            .setAlignment(align)
            .setLineSpacing(1.05f, 1.0f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(left, top)
        layout.draw(canvas)
        canvas.restore()
    }
}
