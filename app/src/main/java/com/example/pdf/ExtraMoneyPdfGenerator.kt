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
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.ExtraMoneyReportEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object ExtraMoneyPdfGenerator {
    // A4 Portrait dimensions at 72 points per inch
    const val PAGE_WIDTH = 595
    const val PAGE_HEIGHT = 842

    private const val MARGIN_LEFT = 34f
    private const val MARGIN_RIGHT = 34f
    private const val TABLE_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT // 527f

    // 5 Columns: Sr, Name, Govt Allowance Breakdown, Extra Honorarium, Total
    private const val COL_SR_WIDTH = 26f
    private const val COL_NAME_WIDTH = 135f
    private const val COL_BASE_BREAKDOWN_WIDTH = 186f
    private const val COL_EXTRA_WIDTH = 95f
    private const val COL_TOTAL_WIDTH = 85f // Sum = 527f

    private const val ROW_GUIDELINE_HEIGHT = 22f
    private const val ROW_MONTH_HEIGHT = 18f
    private const val ROW_FIELD_HEADER_HEIGHT = 68f
    private const val WORKER_ROW_HEIGHT = 20.5f
    private const val TOTAL_ROW_HEIGHT = 22f

    fun generateToFile(
        context: Context,
        report: ExtraMoneyReportEntity,
        records: List<ExtraMoneyRecordEntity>,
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
        report: ExtraMoneyReportEntity,
        records: List<ExtraMoneyRecordEntity>,
        outputStream: OutputStream,
    ) {
        val devanagariRegular = ResourcesCompat.getFont(context, R.font.noto_sans_devanagari)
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
        val pageTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 10.8f
            textAlign = Paint.Align.CENTER
        }
        val guidelinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 10.2f
            textAlign = Paint.Align.CENTER
        }
        val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
        }
        val cellBoldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 8.6f
        }
        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariRegular
            textSize = 8.4f
        }
        val multiLineHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 7.6f
        }
        val signaturePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariRegular
            textSize = 9.0f
        }

        val pdfDoc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = pdfDoc.startPage(pageInfo)
        val canvas = page.canvas

        // 1. Page Title
        val titleText = "आशा स्वंयसेवीकाना राज्यशासनाचा वाढीव मोबदला देण्याकरिता अहवाल प्रा. आ. केंद्र.... ${report.phcName}.."
        canvas.drawText(titleText, PAGE_WIDTH / 2f, 52f, pageTitlePaint)

        // Table coordinates
        val tableLeft = MARGIN_LEFT
        val tableRight = tableLeft + TABLE_WIDTH
        var currentY = 70f

        // Table Header: Row 1 - Guideline Banner across all 5 columns
        val guidelineBottom = currentY + ROW_GUIDELINE_HEIGHT
        canvas.drawRect(tableLeft, currentY, tableRight, guidelineBottom, borderPaint)
        canvas.drawText(
            report.guidelineSubtitle,
            tableLeft + TABLE_WIDTH / 2f,
            currentY + 15f,
            guidelinePaint,
        )
        currentY = guidelineBottom

        // Table Header: Row 2 - Month bar across cols 3, 4, 5
        val monthBottom = currentY + ROW_MONTH_HEIGHT
        val col3Left = tableLeft + COL_SR_WIDTH + COL_NAME_WIDTH
        canvas.drawRect(col3Left, currentY, tableRight, monthBottom, borderPaint)
        canvas.drawText(
            "${report.monthName} ${report.year}",
            col3Left + (COL_BASE_BREAKDOWN_WIDTH + COL_EXTRA_WIDTH + COL_TOTAL_WIDTH) / 2f,
            currentY + 13f,
            monthPaint,
        )

        // Vertical split for month bar from cols 1 & 2
        val col1Right = tableLeft + COL_SR_WIDTH
        val col2Right = col1Right + COL_NAME_WIDTH
        val headerBottom = monthBottom + ROW_FIELD_HEADER_HEIGHT

        // Outer borders for Header
        canvas.drawRect(tableLeft, currentY, col1Right, headerBottom, borderPaint)
        canvas.drawRect(col1Right, currentY, col2Right, headerBottom, borderPaint)

        // Draw "अ.क्र." in Col 1
        canvas.drawText("अ.क्र.", tableLeft + 4f, currentY + (ROW_MONTH_HEIGHT + ROW_FIELD_HEADER_HEIGHT) / 2f + 4f, cellBoldPaint)

        // Draw "आशा स्वंयसेविकेचे नाव" in Col 2
        canvas.drawText("आशा स्वंयसेविकेचे नाव", col1Right + 10f, currentY + (ROW_MONTH_HEIGHT + ROW_FIELD_HEADER_HEIGHT) / 2f + 4f, cellBoldPaint)

        // Header Row 3 for Col 3, Col 4, Col 5
        val col4Left = col3Left + COL_BASE_BREAKDOWN_WIDTH
        val col5Left = col4Left + COL_EXTRA_WIDTH
        canvas.drawRect(col3Left, monthBottom, col4Left, headerBottom, borderPaint)
        canvas.drawRect(col4Left, monthBottom, col5Left, headerBottom, borderPaint)
        canvas.drawRect(col5Left, monthBottom, tableRight, headerBottom, borderPaint)

        // Col 3 multi-line header
        val col3Text = "1) माहिती व अहवालाचे अचूक\nसंकलन व सादरीकरण -3050, 2)\nव्हिएचएनसीची बैठक-525, 3)\nव्हिएचएनडी-600, 4) पिएचसी\nमासिक बैठक-325, 5)कोविड\nकामकाज -500 एकूण 5000/-"
        drawMultiLineInBox(
            canvas = canvas,
            text = col3Text,
            paint = multiLineHeaderPaint,
            left = col3Left + 4f,
            top = monthBottom + 4f,
            width = COL_BASE_BREAKDOWN_WIDTH - 8f,
            align = Layout.Alignment.ALIGN_NORMAL,
        )

        // Col 4 header: "अतिरिक्त वाढीव मानधन\n५०००/-"
        val col4Text = "अतिरिक्त वाढीव मानधन\n५०००/-"
        drawMultiLineInBox(
            canvas = canvas,
            text = col4Text,
            paint = multiLineHeaderPaint,
            left = col4Left + 4f,
            top = monthBottom + 20f,
            width = COL_EXTRA_WIDTH - 8f,
            align = Layout.Alignment.ALIGN_CENTER,
        )

        // Col 5 header: "एकूण वाढीव मोबदला\n(Rs.)"
        val col5Text = "एकूण वाढीव मोबदला\n(Rs.)"
        drawMultiLineInBox(
            canvas = canvas,
            text = col5Text,
            paint = multiLineHeaderPaint,
            left = col5Left + 4f,
            top = monthBottom + 20f,
            width = COL_TOTAL_WIDTH - 8f,
            align = Layout.Alignment.ALIGN_CENTER,
        )

        currentY = headerBottom

        // Worker Rows
        var sumBase = 0
        var sumExtra = 0
        var sumTotal = 0

        records.forEachIndexed { index, worker ->
            val rowTop = currentY
            val rowBottom = rowTop + WORKER_ROW_HEIGHT

            // Row outer bounds
            canvas.drawRect(tableLeft, rowTop, tableRight, rowBottom, borderPaint)

            // Col 1: Serial No
            canvas.drawLine(col1Right, rowTop, col1Right, rowBottom, borderPaint)
            val srStr = (index + 1).toString()
            canvas.drawText(srStr, tableLeft + (COL_SR_WIDTH / 2f) - (cellTextPaint.measureText(srStr) / 2f), rowTop + 14f, cellTextPaint)

            // Col 2: ASHA Name
            canvas.drawLine(col2Right, rowTop, col2Right, rowBottom, borderPaint)
            canvas.drawText(worker.ashaName, col1Right + 6f, rowTop + 14f, cellTextPaint)

            // Col 3: Base Breakdown Allowance (5000 / 4400)
            canvas.drawLine(col4Left, rowTop, col4Left, rowBottom, borderPaint)
            val baseVal = worker.baseGovtAllowance
            sumBase += baseVal
            val baseStr = baseVal.toString()
            canvas.drawText(baseStr, col3Left + (COL_BASE_BREAKDOWN_WIDTH / 2f) - (cellTextPaint.measureText(baseStr) / 2f), rowTop + 14f, cellTextPaint)

            // Col 4: Additional Honorarium (5000)
            canvas.drawLine(col5Left, rowTop, col5Left, rowBottom, borderPaint)
            val extraVal = worker.additionalHonorarium
            sumExtra += extraVal
            val extraStr = extraVal.toString()
            canvas.drawText(extraStr, col4Left + (COL_EXTRA_WIDTH / 2f) - (cellTextPaint.measureText(extraStr) / 2f), rowTop + 14f, cellTextPaint)

            // Col 5: Total Allowance (10000 / 9400)
            val totalVal = worker.totalAllowance
            sumTotal += totalVal
            val totalStr = totalVal.toString()
            canvas.drawText(totalStr, col5Left + (COL_TOTAL_WIDTH / 2f) - (cellTextPaint.measureText(totalStr) / 2f), rowTop + 14f, cellTextPaint)

            currentY = rowBottom
        }

        // Total Row (एकूण)
        val totalTop = currentY
        val totalBottom = totalTop + TOTAL_ROW_HEIGHT

        canvas.drawRect(tableLeft, totalTop, tableRight, totalBottom, thickBorderPaint)
        canvas.drawLine(col1Right, totalTop, col1Right, totalBottom, borderPaint)
        canvas.drawLine(col2Right, totalTop, col2Right, totalBottom, borderPaint)
        canvas.drawLine(col4Left, totalTop, col4Left, totalBottom, borderPaint)
        canvas.drawLine(col5Left, totalTop, col5Left, totalBottom, borderPaint)

        // "22" in Col 1, or Sr count
        val srCountStr = records.size.toString()
        canvas.drawText(srCountStr, tableLeft + (COL_SR_WIDTH / 2f) - (cellBoldPaint.measureText(srCountStr) / 2f), totalTop + 15f, cellBoldPaint)

        // "एकूण" in Col 2
        canvas.drawText("एकूण", col1Right + 12f, totalTop + 15f, cellBoldPaint)

        // Col 3 Total
        val sumBaseStr = sumBase.toString()
        canvas.drawText(sumBaseStr, col3Left + (COL_BASE_BREAKDOWN_WIDTH / 2f) - (cellBoldPaint.measureText(sumBaseStr) / 2f), totalTop + 15f, cellBoldPaint)

        // Col 4 Total
        val sumExtraStr = sumExtra.toString()
        canvas.drawText(sumExtraStr, col4Left + (COL_EXTRA_WIDTH / 2f) - (cellBoldPaint.measureText(sumExtraStr) / 2f), totalTop + 15f, cellBoldPaint)

        // Col 5 Total
        val sumTotalStr = sumTotal.toString()
        canvas.drawText(sumTotalStr, col5Left + (COL_TOTAL_WIDTH / 2f) - (cellBoldPaint.measureText(sumTotalStr) / 2f), totalTop + 15f, cellBoldPaint)

        // Signatures Section at bottom
        val sigY = totalBottom + 38f
        canvas.drawText(report.leftSignatoryTitle, tableLeft + 12f, sigY, cellBoldPaint)
        canvas.drawText(report.leftSignatoryPlace, tableLeft + 12f, sigY + 16f, signaturePaint)

        val rightSigX = col4Left - 10f
        canvas.drawText(report.rightSignatoryTitle, rightSigX, sigY, cellBoldPaint)
        canvas.drawText(report.rightSignatoryPlace, rightSigX, sigY + 16f, signaturePaint)

        pdfDoc.finishPage(page)
        pdfDoc.writeTo(outputStream)
        pdfDoc.close()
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
            .setLineSpacing(1.1f, 1.0f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(left, top)
        layout.draw(canvas)
        canvas.restore()
    }
}
