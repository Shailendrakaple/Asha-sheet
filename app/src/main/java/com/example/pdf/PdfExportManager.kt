package com.example.pdf

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.IncentiveReportEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

data class PdfDownloadResult(
    val fileName: String,
    val savedLocationLabel: String,
    val shareFile: File,
    val contentUri: Uri?,
)

object PdfExportManager {

    fun buildFileName(report: IncentiveReportEntity): String {
        val safeYear = report.year.replace(Regex("[^0-9A-Za-z]"), "").ifEmpty { "2026" }
        val safeMonth = sanitizeSlug(report.monthName).ifEmpty { "Month" }
        val safePhc = sanitizeSlug(report.phcName).ifEmpty { "PHC" }
        return "ASHA_Incentive_${safePhc}_${safeMonth}_${safeYear}.pdf"
    }

    private fun sanitizeSlug(input: String): String {
        return input.trim()
            .replace(Regex("[/\\\\:*?\"<>|\\s]+"), "_")
            .take(28)
    }

    suspend fun generatePreviewPdf(
        context: Context,
        report: IncentiveReportEntity,
        workers: List<AshaWorkerEntity>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val outFile = File(dir, buildFileName(report))
        AshaReportPdfGenerator.generateToFile(context, report, workers, outFile)
    }

    suspend fun renderPdfPreviewBitmaps(pdfFile: File): List<Bitmap> = withContext(Dispatchers.IO) {
        if (!pdfFile.exists()) return@withContext emptyList()
        val bitmaps = mutableListOf<Bitmap>()
        ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
            PdfRenderer(pfd).use { renderer ->
                for (i in 0 until renderer.pageCount) {
                    renderer.openPage(i).use { page ->
                        val width = (page.width * 2).coerceAtLeast(1200)
                        val height = (page.height * 2).coerceAtLeast(848)
                        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bitmaps.add(bmp)
                    }
                }
            }
        }
        bitmaps
    }

    suspend fun downloadPdf(
        context: Context,
        report: IncentiveReportEntity,
        workers: List<AshaWorkerEntity>,
    ): PdfDownloadResult = withContext(Dispatchers.IO) {
        val fileName = buildFileName(report)
        val cacheCopy = generatePreviewPdf(context, report, workers)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AshaSheet")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(cacheCopy).use { input ->
                        input.copyTo(out)
                    }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return@withContext PdfDownloadResult(
                    fileName = fileName,
                    savedLocationLabel = "Downloads/AshaSheet/$fileName",
                    shareFile = cacheCopy,
                    contentUri = uri,
                )
            }
        }

        // API 24-28 fallback (zero storage permissions needed)
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            ?: File(context.filesDir, "pdfs")
        docsDir.mkdirs()
        val destFile = File(docsDir, fileName)
        cacheCopy.copyTo(destFile, overwrite = true)
        PdfDownloadResult(
            fileName = fileName,
            savedLocationLabel = "Documents/$fileName",
            shareFile = destFile,
            contentUri = getShareUri(context, destFile),
        )
    }

    fun getShareUri(context: Context, file: File): Uri {
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file,
        )
    }

    fun createShareIntent(context: Context, file: File, subject: String): Intent {
        val uri = getShareUri(context, file)
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(sendIntent, "Share PDF Report")
    }

    fun createOpenIntent(context: Context, file: File): Intent {
        val uri = getShareUri(context, file)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun printPdf(context: Context, pdfFile: File, jobName: String, isLandscape: Boolean = true) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(pdfFile.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                try {
                    FileInputStream(pdfFile).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    callback.onWriteFailed(e.message)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(if (isLandscape) PrintAttributes.MediaSize.ISO_A4.asLandscape() else PrintAttributes.MediaSize.ISO_A4.asPortrait())
            .build()
        printManager.print(jobName, adapter, attrs)
    }

    // --- Extra Money PDF Export ---
    fun buildExtraMoneyFileName(report: com.example.data.local.ExtraMoneyReportEntity): String {
        val safeYear = report.year.replace(Regex("[^0-9A-Za-z]"), "").ifEmpty { "2026" }
        val safeMonth = sanitizeSlug(report.monthName).ifEmpty { "Month" }
        val safePhc = sanitizeSlug(report.phcName).ifEmpty { "PHC" }
        return "ASHA_Extra_Money_${safePhc}_${safeMonth}_${safeYear}.pdf"
    }

    suspend fun generateExtraMoneyPreviewPdf(
        context: Context,
        report: com.example.data.local.ExtraMoneyReportEntity,
        records: List<com.example.data.local.ExtraMoneyRecordEntity>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val outFile = File(dir, buildExtraMoneyFileName(report))
        ExtraMoneyPdfGenerator.generateToFile(context, report, records, outFile)
    }

    suspend fun downloadExtraMoneyPdf(
        context: Context,
        report: com.example.data.local.ExtraMoneyReportEntity,
        records: List<com.example.data.local.ExtraMoneyRecordEntity>,
    ): PdfDownloadResult = withContext(Dispatchers.IO) {
        val fileName = buildExtraMoneyFileName(report)
        val cacheCopy = generateExtraMoneyPreviewPdf(context, report, records)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AshaSheet")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(cacheCopy).use { input ->
                        input.copyTo(out)
                    }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return@withContext PdfDownloadResult(
                    fileName = fileName,
                    savedLocationLabel = "Downloads/AshaSheet/$fileName",
                    shareFile = cacheCopy,
                    contentUri = uri,
                )
            }
        }

        // API 24-28 fallback
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            ?: File(context.filesDir, "pdfs")
        docsDir.mkdirs()
        val destFile = File(docsDir, fileName)
        cacheCopy.copyTo(destFile, overwrite = true)
        PdfDownloadResult(
            fileName = fileName,
            savedLocationLabel = "Documents/$fileName",
            shareFile = destFile,
            contentUri = getShareUri(context, destFile),
        )
    }

    // --- Report 3: Headwise Report (ASHA State Govt Fund Headwise Report) ---
    fun buildHeadwiseFileName(report: com.example.data.local.HeadwiseReportEntity): String {
        val safeYear = report.year.replace(Regex("[^0-9A-Za-z]"), "").ifEmpty { "2026" }
        val safeMonth = sanitizeSlug(report.monthName).ifEmpty { "Month" }
        val safePhc = sanitizeSlug(report.phcName).ifEmpty { "PHC" }
        return "ASHA_Headwise_Mandhan_${safePhc}_${safeMonth}_${safeYear}.pdf"
    }

    suspend fun generateHeadwisePreviewPdf(
        context: Context,
        report: com.example.data.local.HeadwiseReportEntity,
        records: List<com.example.data.local.HeadwiseRecordEntity>,
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val outFile = File(dir, buildHeadwiseFileName(report))
        HeadwiseReportPdfGenerator.generateToFile(context, report, records, outFile)
    }

    suspend fun downloadHeadwisePdf(
        context: Context,
        report: com.example.data.local.HeadwiseReportEntity,
        records: List<com.example.data.local.HeadwiseRecordEntity>,
    ): PdfDownloadResult = withContext(Dispatchers.IO) {
        val fileName = buildHeadwiseFileName(report)
        val cacheCopy = generateHeadwisePreviewPdf(context, report, records)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/AshaSheet")
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    FileInputStream(cacheCopy).use { input ->
                        input.copyTo(out)
                    }
                }
                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return@withContext PdfDownloadResult(
                    fileName = fileName,
                    savedLocationLabel = "Downloads/AshaSheet/$fileName",
                    shareFile = cacheCopy,
                    contentUri = uri,
                )
            }
        }

        // API 24-28 fallback
        val docsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
            ?: File(context.filesDir, "pdfs")
        docsDir.mkdirs()
        val destFile = File(docsDir, fileName)
        cacheCopy.copyTo(destFile, overwrite = true)
        PdfDownloadResult(
            fileName = fileName,
            savedLocationLabel = "Documents/$fileName",
            shareFile = destFile,
            contentUri = getShareUri(context, destFile),
        )
    }
}

