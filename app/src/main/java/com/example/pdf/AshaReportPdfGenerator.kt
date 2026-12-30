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

    private const val MARGIN_LEFT = 12.5f
    private const val MARGIN_RIGHT = 12.5f
    private const val TABLE_WIDTH = PAGE_WIDTH - MARGIN_LEFT - MARGIN_RIGHT // 817f

    private const val COL_SR_WIDTH = 17f
    private const val COL_NAME_WIDTH = 103f
    private const val COL_TOTAL_WIDTH = 36f
    // 30 activity columns summing to 661f; total table width = 17 + 103 + 661 + 36 = 817f

    private const val GROUP_HEADER_HEIGHT = 22f
    private const val FIELD_HEADER_HEIGHT = 82f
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
            strokeWidth = 0.7f
        }
        val thickBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            style = Paint.Style.STROKE
            strokeWidth = 1.0f
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 13.0f
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 11.2f
            textAlign = Paint.Align.CENTER
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariBold
            textSize = 10.2f
            textAlign = Paint.Align.CENTER
        }
        val groupHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifBold
            textSize = 6.2f
        }
        val verticalHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifRegular
            textSize = 5.3f
        }
        val nameHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifBold
            textSize = 7.4f
        }
        val srPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifRegular
            textSize = 6.2f
            textAlign = Paint.Align.RIGHT
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifRegular
            textSize = 7.6f
            textAlign = Paint.Align.LEFT
        }
        val numberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifRegular
            textSize = 7.8f
            textAlign = Paint.Align.CENTER
        }
        val totalNumberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = serifBold
            textSize = 7.8f
            textAlign = Paint.Align.CENTER
        }
        val signaturePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            typeface = devanagariRegular
            textSize = 8.4f
            textAlign = Paint.Align.LEFT
        }

        val fields = IncentiveField.entries
        val colWidths = FloatArray(fields.size + 3)
        colWidths[0] = COL_SR_WIDTH
        colWidths[1] = COL_NAME_WIDTH
        for (i in fields.indices) {
            colWidths[i + 2] = activityColWidth(fields[i])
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
        val columnTotals = IntArray(fields.size) { idx ->
            val field = fields[idx]
            workers.sumOf { it.getValue(field) }
        }

        val orgLine = resolveOrgHeader(report.organizationTitle)
        val schemeLine = resolveSchemeHeader(report.schemeTitle)
        val phcDisplay = resolveMarathiPhc(report.phcName)
        val monthDisplay = resolveMarathiMonth(report.monthName)
        val leftSigTitle = resolveLeftSignatoryTitle(report.leftSignatoryTitle)
        val leftSigPlace = resolveSignatoryPlace(report.leftSignatoryPlace, phcDisplay)
        val rightSigTitle = resolveRightSignatoryTitle(report.rightSignatoryTitle)
        val rightSigPlace = resolveSignatoryPlace(report.rightSignatoryPlace, phcDisplay)

        val pdfDocument = PdfDocument()
        try {
            chunks.forEachIndexed { pageIndex, pageWorkers ->
                val isLastPage = pageIndex == chunks.lastIndex
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageIndex + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                val canvas = page.canvas
                canvas.drawColor(Color.WHITE)

                // 1. Top Report Header (exact Marathi format from official PDF)
                val centerX = PAGE_WIDTH / 2f
                canvas.drawText(orgLine, centerX, 28f, titlePaint)
                canvas.drawText(schemeLine, centerX, 43f, subtitlePaint)
                val metaLine = "प्राथमिक आरोग्य केंद्र ......$phcDisplay   महिना -----$monthDisplay---${report.year}"
                canvas.drawText(metaLine, centerX, 58f, metaPaint)

                // 2. Table Header (Plain white background, black borders, horizontal wrapped labels)
                val tableTop = 64f
                val groupBottom = tableTop + GROUP_HEADER_HEIGHT
                val headerBottom = tableTop + HEADER_TOTAL_HEIGHT

                // Merged Sr. No. header
                drawCenteredWrappedText(
                    canvas = canvas,
                    text = "Sr.No.",
                    left = colStarts[0] + 0.5f,
                    top = tableTop,
                    width = colWidths[0] - 1f,
                    height = HEADER_TOTAL_HEIGHT,
                    paint = TextPaint(nameHeaderPaint).apply { textSize = 5.4f },
                )
                // Merged Asha Name header
                drawCenteredWrappedText(
                    canvas = canvas,
                    text = "Asha Name",
                    left = colStarts[1] + 2f,
                    top = tableTop,
                    width = colWidths[1] - 4f,
                    height = HEADER_TOTAL_HEIGHT,
                    paint = TextPaint(nameHeaderPaint).apply { textSize = 8.0f },
                )
                // Merged TOTAL Incentive (Rs.) header
                drawCenteredWrappedText(
                    canvas = canvas,
                    text = "TOTAL\nIncentive\n(Rs.)",
                    left = colStarts[colWidths.lastIndex] + 1f,
                    top = tableTop,
                    width = colWidths.last() - 2f,
                    height = HEADER_TOTAL_HEIGHT,
                    paint = TextPaint(nameHeaderPaint).apply { textSize = 6.8f },
                )

                // Row 1: Activity Group Spans (word-fitted so 1-col headers never split mid-word)
                var fieldColIdx = 2
                for (group in ActivityGroup.entries) {
                    val count = group.fields.size
                    val gxStart = colStarts[fieldColIdx]
                    val gxEnd = colStarts[fieldColIdx + count]
                    canvas.drawRect(gxStart, tableTop, gxEnd, groupBottom, borderPaint)
                    val gPaint = TextPaint(groupHeaderPaint).apply {
                        textSize = if (count == 1) 5.6f else 6.4f
                    }
                    drawFittedWrappedHeaderText(
                        canvas = canvas,
                        text = group.pdfHeader,
                        left = gxStart + 1f,
                        top = tableTop + 1f,
                        width = (gxEnd - gxStart) - 2f,
                        height = GROUP_HEADER_HEIGHT - 2f,
                        basePaint = gPaint,
                    )
                    fieldColIdx += count
                }

                // Row 2: Horizontal Wrapped Field Headers (matching reference PDF)
                for (i in fields.indices) {
                    val cIdx = i + 2
                    val fxStart = colStarts[cIdx]
                    val fxWidth = colWidths[cIdx]
                    canvas.drawRect(fxStart, groupBottom, fxStart + fxWidth, headerBottom, borderPaint)
                    drawFittedWrappedHeaderText(
                        canvas = canvas,
                        text = fields[i].pdfHeader,
                        left = fxStart + 1f,
                        top = groupBottom + 1.5f,
                        width = fxWidth - 2f,
                        height = FIELD_HEADER_HEIGHT - 3f,
                        basePaint = verticalHeaderPaint,
                    )
                }

                // Borders for Sr. No., Asha Name, Total header cells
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
                    (PAGE_HEIGHT - 98f) - headerBottom - TOTAL_ROW_HEIGHT
                } else {
                    (PAGE_HEIGHT - 36f) - headerBottom
                }
                val rowHeight = if (pageWorkers.isEmpty()) {
                    15f
                } else {
                    (availableRowsHeight / pageWorkers.size.coerceAtLeast(1)).coerceIn(12.0f, 15.2f)
                }

                var currentY = headerBottom
                pageWorkers.forEach { worker ->
                    val rowBottom = currentY + rowHeight
                    val textBaseline = currentY + (rowHeight / 2f) - ((numberPaint.descent() + numberPaint.ascent()) / 2f)
                    val nameBaseline = currentY + (rowHeight / 2f) - ((namePaint.descent() + namePaint.ascent()) / 2f)
                    val srBaseline = rowBottom - 2.2f

                    // Sr. No.
                    canvas.drawText(
                        worker.serialNo.toString(),
                        colStarts[0] + colWidths[0] - 2.5f,
                        srBaseline,
                        srPaint,
                    )

                    // Asha Name (auto-fit width if long)
                    val maxNameWidth = colWidths[1] - 4.5f
                    val fittedNamePaint = Paint(namePaint)
                    while (fittedNamePaint.measureText(worker.ashaName) > maxNameWidth && fittedNamePaint.textSize > 5.0f) {
                        fittedNamePaint.textSize -= 0.25f
                    }
                    canvas.drawText(worker.ashaName, colStarts[1] + 2.5f, nameBaseline, fittedNamePaint)

                    // 30 activity values
                    for (i in fields.indices) {
                        val cIdx = i + 2
                        val valueText = worker.getValue(fields[i]).toString()
                        val cellCenterX = colStarts[cIdx] + colWidths[cIdx] / 2f
                        val fittedNumPaint = fitTextPaint(numberPaint, valueText, colWidths[cIdx] - 2f, 5.5f)
                        canvas.drawText(valueText, cellCenterX, textBaseline, fittedNumPaint)
                    }

                    // Row Total (Bold)
                    val totalText = worker.totalIncentive.toString()
                    val totalCenterX = colStarts[colWidths.lastIndex] + colWidths.last() / 2f
                    val fittedTotalPaint = fitTextPaint(totalNumberPaint, totalText, colWidths.last() - 2f, 5.8f)
                    canvas.drawText(totalText, totalCenterX, textBaseline, fittedTotalPaint)

                    // Horizontal gridline at row bottom
                    canvas.drawLine(MARGIN_LEFT, rowBottom, MARGIN_LEFT + TABLE_WIDTH, rowBottom, borderPaint)
                    currentY = rowBottom
                }

                // Vertical lines for data rows
                for (x in colStarts) {
                    canvas.drawLine(x, headerBottom, x, currentY, borderPaint)
                }

                // 4. Grand TOTAL Row (every column summed in bold) & Signatures on Last Page
                if (isLastPage) {
                    val totalBottom = currentY + TOTAL_ROW_HEIGHT
                    val totalBaseline = currentY + (TOTAL_ROW_HEIGHT / 2f) -
                        ((totalNumberPaint.descent() + totalNumberPaint.ascent()) / 2f)

                    // "TOTAL" label centered in Asha Name column
                    val totalLabelPaint = Paint(totalNumberPaint).apply {
                        textAlign = Paint.Align.CENTER
                        textSize = 8.0f
                    }
                    canvas.drawText("TOTAL", colStarts[1] + colWidths[1] / 2f, totalBaseline, totalLabelPaint)

                    // Sum for EVERY ONE of the 30 activity columns
                    for (i in fields.indices) {
                        val cIdx = i + 2
                        val sumText = columnTotals[i].toString()
                        val cellCenterX = colStarts[cIdx] + colWidths[cIdx] / 2f
                        val fittedColSumPaint = fitTextPaint(totalNumberPaint, sumText, colWidths[cIdx] - 1.5f, 5.0f)
                        canvas.drawText(sumText, cellCenterX, totalBaseline, fittedColSumPaint)
                    }

                    // Grand Total in last column
                    val grandTotalText = grandTotal.toString()
                    val grandTotalCenterX = colStarts[colWidths.lastIndex] + colWidths.last() / 2f
                    val fittedGrandPaint = fitTextPaint(totalNumberPaint, grandTotalText, colWidths.last() - 2f, 5.6f)
                    canvas.drawText(grandTotalText, grandTotalCenterX, totalBaseline, fittedGrandPaint)

                    // Gridlines for TOTAL row
                    canvas.drawLine(MARGIN_LEFT, totalBottom, MARGIN_LEFT + TABLE_WIDTH, totalBottom, borderPaint)
                    for (x in colStarts) {
                        canvas.drawLine(x, currentY, x, totalBottom, borderPaint)
                    }
                    currentY = totalBottom

                    // Outer crisp table border
                    canvas.drawRect(MARGIN_LEFT, tableTop, MARGIN_LEFT + TABLE_WIDTH, currentY, thickBorderPaint)

                    // Marathi Signature block at bottom (left-aligned blocks matching reference PDF)
                    val sigY = (currentY + 32f).coerceAtMost(PAGE_HEIGHT - 28f)
                    val leftSigX = colStarts[2] - 8f
                    val rightSigX = MARGIN_LEFT + TABLE_WIDTH * 0.77f

                    canvas.drawText(leftSigTitle, leftSigX, sigY, signaturePaint)
                    canvas.drawText(leftSigPlace, leftSigX, sigY + 12.5f, signaturePaint)

                    canvas.drawText(rightSigTitle, rightSigX, sigY, signaturePaint)
                    canvas.drawText(rightSigPlace, rightSigX, sigY + 12.5f, signaturePaint)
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

    private fun activityColWidth(field: IncentiveField): Float = when (field) {
        IncentiveField.RECORD_KEEPING -> 26f
        IncentiveField.MONTHLY_PHC_MEETING -> 24f
        IncentiveField.VHND, IncentiveField.VHNC -> 22f
        IncentiveField.RI_1_YEAR, IncentiveField.RI_1_5_YEAR, IncentiveField.RI_5_YEAR_DPT -> 23f
        IncentiveField.HBNC, IncentiveField.HBYC, IncentiveField.IFA_SYRUP, IncentiveField.LBW_CHILD_VISIT -> 20.5f
        IncentiveField.JSY_ANC,
        IncentiveField.JSY_DELIVERY,
        IncentiveField.WOMAN_IFA_TABLET,
        IncentiveField.MAA_MEETING,
        IncentiveField.AAYUSHMAN_CARD -> 21.3f
        IncentiveField.NCD_FOLLOWUP -> 24f
        IncentiveField.MENSTRUAL_HYGIENE, IncentiveField.KISHOR_BAITHAK -> 25f
        IncentiveField.ANTARA,
        IncentiveField.PPICUD_PAIUCD,
        IncentiveField.ESB_2_YEAR_GAP,
        IncentiveField.ESB_3_YEAR_GAP -> 20.5f
        IncentiveField.TB_SPUTUM, IncentiveField.NEW_TB_PATIENT -> 22f
        IncentiveField.NEW_LEPROSY_SEARCH -> 23.5f
        IncentiveField.MALARIA_BS -> 19.5f
        IncentiveField.AROGYA_VARDHINI -> 24.5f
        IncentiveField.ABHA_CARD -> 19f
        IncentiveField.NRHM_FLEXIPOOL -> 22.5f
    }

    private fun fitTextPaint(base: Paint, text: String, maxWidth: Float, minSize: Float): Paint {
        if (base.measureText(text) <= maxWidth) return base
        val copy = Paint(base)
        while (copy.measureText(text) > maxWidth && copy.textSize > minSize) {
            copy.textSize -= 0.3f
        }
        return copy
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
            .setLineSpacing(0f, 0.94f)
            .build()
        canvas.save()
        canvas.clipRect(left, top, left + width, top + height)
        val dy = top + ((height - layout.height) / 2f).coerceAtLeast(0f)
        canvas.translate(left, dy)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawFittedWrappedHeaderText(
        canvas: Canvas,
        text: String,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        basePaint: TextPaint,
    ) {
        val safeWidth = width.toInt().coerceAtLeast(8)
        val words = text.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val fittedPaint = TextPaint(basePaint)
        var layout = buildHeaderLayout(text, fittedPaint, safeWidth)
        while (
            fittedPaint.textSize > 3.6f &&
            (layout.height > height || hasLineOverflow(layout, width) || hasWordOverflow(words, fittedPaint, width))
        ) {
            fittedPaint.textSize -= 0.25f
            layout = buildHeaderLayout(text, fittedPaint, safeWidth)
        }
        canvas.save()
        canvas.clipRect(left, top, left + width, top + height)
        val dy = top + ((height - layout.height) / 2f).coerceAtLeast(0f)
        canvas.translate(left, dy)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun buildHeaderLayout(text: String, paint: TextPaint, widthPx: Int): StaticLayout =
        StaticLayout.Builder.obtain(text, 0, text.length, paint, widthPx)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .setLineSpacing(0f, 0.92f)
            .build()

    private fun hasLineOverflow(layout: StaticLayout, maxWidth: Float): Boolean {
        for (i in 0 until layout.lineCount) {
            if (layout.getLineWidth(i) > maxWidth + 0.3f) return true
        }
        return false
    }

    private fun hasWordOverflow(words: List<String>, paint: TextPaint, maxWidth: Float): Boolean {
        return words.any { paint.measureText(it) > maxWidth - 0.5f }
    }

    private fun resolveOrgHeader(raw: String): String {
        val clean = raw.trim()
        return if (clean.isEmpty() || clean.equals("National Health Mission, Zilla Parishad Chh. Sambhajinagar", ignoreCase = true)) {
            "राष्ट्रीय आरोग्य अभियान जिल्हा परिषद छ.संभाजीनगर"
        } else {
            clean
        }
    }

    private fun resolveSchemeHeader(raw: String): String {
        val clean = raw.trim()
        return if (clean.isEmpty() || clean.equals("ASHA Volunteer Scheme 2025-26", ignoreCase = true)) {
            "आशा स्वंयसेविका योजना २०२५-२६"
        } else {
            clean
        }
    }

    private fun resolveMarathiPhc(raw: String): String {
        val clean = raw.trim()
        return if (clean.isEmpty() || clean.equals("Shendurwada", ignoreCase = true)) {
            "शेंदूरवादा"
        } else {
            clean
        }
    }

    private fun resolveMarathiMonth(raw: String): String {
        return when (raw.trim().lowercase()) {
            "january" -> "जानेवारी"
            "february" -> "फेब्रुवारी"
            "march" -> "मार्च"
            "april" -> "एप्रिल"
            "may" -> "मे"
            "june" -> "जून"
            "july" -> "जुलै"
            "august" -> "ऑगस्ट"
            "september" -> "सप्टेंबर"
            "october" -> "ऑक्टोबर"
            "november" -> "नोव्हेंबर"
            "december" -> "डिसेंबर"
            else -> raw.trim()
        }
    }

    private fun resolveLeftSignatoryTitle(raw: String): String {
        val clean = raw.trim()
        return if (clean.isEmpty() || clean.equals("Block Facilitator", ignoreCase = true)) {
            "गटप्रवर्तक"
        } else {
            clean
        }
    }

    private fun resolveRightSignatoryTitle(raw: String): String {
        val clean = raw.trim()
        return if (clean.isEmpty() || clean.equals("Medical Officer", ignoreCase = true)) {
            "वैद्यकीय अधिकारी"
        } else {
            clean
        }
    }

    private fun resolveSignatoryPlace(raw: String, marathiPhc: String): String {
        val clean = raw.trim()
        return if (clean.isEmpty() || clean.equals("PHC Shendurwada", ignoreCase = true)) {
            "प्रा. आ .केंद $marathiPhc"
        } else {
            clean
        }
    }
}
