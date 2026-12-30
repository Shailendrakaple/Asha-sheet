package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.local.DefaultReportSeed
import com.example.data.local.IncentiveReportEntity
import com.example.pdf.PdfDownloadResult
import com.example.ui.PdfPreviewState
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

@Composable
fun PdfExportScreen(
    report: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    previewState: PdfPreviewState,
    lastDownload: PdfDownloadResult?,
    isExporting: Boolean,
    onRefreshPreview: () -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onOpenPdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onSaveHeader: (IncentiveReportEntity, Boolean) -> Unit,
    onDismissDownloadBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPageIndex by remember { mutableIntStateOf(0) }
    var zoomBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var showHeaderEditor by remember { mutableStateOf(false) }

    LaunchedEffect(report?.id, workerCount, grandTotal) {
        if (report != null && previewState is PdfPreviewState.Idle) {
            onRefreshPreview()
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // High-Contrast Interactive Viewer Card
        item(key = "interactive_pdf_viewer") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Title Bar with Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = report?.displayTitle ?: "ASHA Incentive Report",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = DevanagariFontFamily,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$workerCount Workers  •  Total ${formatRupees(grandTotal)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = MonoNumeralFontFamily,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = onRefreshPreview) {
                            Icon(
                                Icons.Filled.Refresh,
                                contentDescription = "Refresh PDF",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }

                    // Main PDF Render Stage
                    when (previewState) {
                        is PdfPreviewState.Idle,
                        is PdfPreviewState.Generating -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(842f / 595f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                    Text(
                                        text = "Rendering high-res A4 Landscape preview…",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }

                        is PdfPreviewState.Error -> {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(MaterialTheme.colorScheme.errorContainer),
                            ) {
                                Text(
                                    text = previewState.message,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(16.dp),
                                )
                            }
                        }

                        is PdfPreviewState.Ready -> {
                            val activePageBitmap = previewState.pages.getOrNull(selectedPageIndex)
                                ?: previewState.pages.firstOrNull()

                            if (activePageBitmap != null) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .aspectRatio(842f / 595f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                        .border(BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)), RoundedCornerShape(12.dp))
                                        .clickable { zoomBitmap = activePageBitmap }
                                        .testTag("pdf_main_preview_canvas"),
                                ) {
                                    Image(
                                        bitmap = activePageBitmap.asImageBitmap(),
                                        contentDescription = stringResource(R.string.cd_pdf_preview),
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.fillMaxSize(),
                                    )

                                    // Tap to zoom overlay badge
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color.Black.copy(alpha = 0.72f),
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(10.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(
                                                Icons.Filled.Fullscreen,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = "Tap for Fullscreen Zoom",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                            )
                                        }
                                    }
                                }

                                // Page Thumbnail Carousel Strip (when multi-page)
                                if (previewState.pages.size > 1) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        previewState.pages.forEachIndexed { pIdx, bmp ->
                                            val isCurrentPage = pIdx == selectedPageIndex
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isCurrentPage) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                                border = BorderStroke(
                                                    width = if (isCurrentPage) 2.dp else 1.dp,
                                                    color = if (isCurrentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                                ),
                                                modifier = Modifier
                                                    .width(100.dp)
                                                    .clickable { selectedPageIndex = pIdx }
                                                    .testTag("pdf_thumbnail_$pIdx"),
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(4.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                ) {
                                                    Image(
                                                        bitmap = bmp.asImageBitmap(),
                                                        contentDescription = "Page ${pIdx + 1}",
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .aspectRatio(842f / 595f)
                                                            .clip(RoundedCornerShape(4.dp)),
                                                    )
                                                    Spacer(Modifier.height(4.dp))
                                                    Text(
                                                        text = "Page ${pIdx + 1}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontFamily = MonoNumeralFontFamily,
                                                        color = if (isCurrentPage) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // High-Visibility 1-Tap Download Button
                    Button(
                        onClick = onDownloadPdf,
                        enabled = !isExporting && report != null,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("download_pdf_button"),
                    ) {
                        if (isExporting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = stringResource(R.string.cd_download_pdf),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Download PDF (A4 Landscape)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onOpenPdf,
                            enabled = !isExporting && report != null,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("open_pdf_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Open", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onSharePdf,
                            enabled = !isExporting && report != null,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("share_pdf_button"),
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share", maxLines = 1)
                        }
                        FilledTonalButton(
                            onClick = onPrintPdf,
                            enabled = !isExporting && report != null,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("print_pdf_button"),
                        ) {
                            Icon(Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Print", maxLines = 1)
                        }
                    }
                }
            }
        }

        // Download Success Banner
        item(key = "download_banner") {
            AnimatedVisibility(visible = lastDownload != null) {
                lastDownload?.let { result ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MedicalEmeraldSuccess.copy(alpha = 0.16f),
                        border = BorderStroke(1.5.dp, MedicalEmeraldSuccess),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("download_success_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MedicalEmeraldSuccess,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Saved Successfully to Device",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MedicalEmeraldSuccess,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = result.savedLocationLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            IconButton(onClick = onDismissDownloadBanner) {
                                Icon(
                                    Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.action_close),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Header & Signatory Details Toggle
        if (report != null) {
            item(key = "header_editor_section") {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clickable { showHeaderEditor = !showHeaderEditor },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Edit Header & Signatures",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            Text(
                                text = if (showHeaderEditor) "Hide" else "Show Details",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }

                        if (showHeaderEditor) {
                            Spacer(Modifier.height(12.dp))
                            ReportHeaderForm(
                                report = report,
                                onSave = { updated, syncAll ->
                                    onSaveHeader(updated, syncAll)
                                    showHeaderEditor = false
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    zoomBitmap?.let { bmp ->
        PdfInteractiveLightbox(
            bitmap = bmp,
            onDismiss = { zoomBitmap = null },
        )
    }
}

@Composable
private fun ReportHeaderForm(
    report: IncentiveReportEntity,
    onSave: (IncentiveReportEntity, Boolean) -> Unit,
) {
    var orgTitle by remember(report.id, report.organizationTitle) { mutableStateOf(report.organizationTitle) }
    var schemeTitle by remember(report.id, report.schemeTitle) { mutableStateOf(report.schemeTitle) }
    var phcName by remember(report.id, report.phcName) { mutableStateOf(report.phcName) }
    var monthName by remember(report.id, report.monthName) { mutableStateOf(report.monthName) }
    var year by remember(report.id, report.year) { mutableStateOf(report.year) }
    var leftTitle by remember(report.id, report.leftSignatoryTitle) { mutableStateOf(report.leftSignatoryTitle) }
    var leftPlace by remember(report.id, report.leftSignatoryPlace) { mutableStateOf(report.leftSignatoryPlace) }
    var rightTitle by remember(report.id, report.rightSignatoryTitle) { mutableStateOf(report.rightSignatoryTitle) }
    var rightPlace by remember(report.id, report.rightSignatoryPlace) { mutableStateOf(report.rightSignatoryPlace) }
    var syncMonthToAll by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Quick Select Month:",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            DefaultReportSeed.months.forEach { m ->
                FilterChip(
                    selected = monthName.equals(m, ignoreCase = true),
                    onClick = { monthName = m },
                    label = { Text(text = m, fontFamily = DevanagariFontFamily) },
                )
            }
        }

        OutlinedTextField(
            value = orgTitle,
            onValueChange = { orgTitle = it },
            label = { Text(stringResource(R.string.org_title_label)) },
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier.fillMaxWidth().testTag("header_org_input"),
        )

        OutlinedTextField(
            value = schemeTitle,
            onValueChange = { schemeTitle = it },
            label = { Text(stringResource(R.string.scheme_title_label)) },
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = phcName,
                onValueChange = { phcName = it },
                label = { Text("PHC Name") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.weight(1f).testTag("header_phc_input"),
            )
            OutlinedTextField(
                value = monthName,
                onValueChange = { monthName = it },
                label = { Text("Month") },
                textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.weight(0.9f).testTag("header_month_input"),
            )
            OutlinedTextField(
                value = year,
                onValueChange = { year = it.filter { ch -> ch.isDigit() }.take(4) },
                label = { Text("Year") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.weight(0.7f).testTag("header_year_input"),
            )
        }

        Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { syncMonthToAll = !syncMonthToAll },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Apply month & year to all 3 reports",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = syncMonthToAll,
                    onCheckedChange = { syncMonthToAll = it },
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outline)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = leftTitle,
                onValueChange = { leftTitle = it },
                label = { Text(stringResource(R.string.left_signatory_label)) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = rightTitle,
                onValueChange = { rightTitle = it },
                label = { Text(stringResource(R.string.right_signatory_label)) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                ),
                modifier = Modifier.weight(1f),
            )
        }

        Button(
            onClick = {
                onSave(
                    report.copy(
                        organizationTitle = orgTitle.trim(),
                        schemeTitle = schemeTitle.trim(),
                        phcName = phcName.trim(),
                        monthName = monthName.trim(),
                        year = year.trim(),
                        leftSignatoryTitle = leftTitle.trim(),
                        leftSignatoryPlace = leftPlace.trim(),
                        rightSignatoryTitle = rightTitle.trim(),
                        rightSignatoryPlace = rightPlace.trim(),
                    ),
                    syncMonthToAll,
                )
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("save_header_button"),
        ) {
            Text("Update Header & Refresh PDF")
        }
    }
}

@Composable
private fun PdfInteractiveLightbox(
    bitmap: Bitmap,
    onDismiss: () -> Unit,
) {
    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BackHandler(onBack = onDismiss)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xF0070D1E)),
        ) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = stringResource(R.string.cd_pdf_preview),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 5f)
                            scale = newScale
                            offset = if (newScale <= 1.02f) {
                                Offset.Zero
                            } else {
                                offset + pan
                            }
                        }
                    }
                    .graphicsLayer(
                        scaleX = scale,
                        scaleY = scale,
                        translationX = offset.x,
                        translationY = offset.y,
                    ),
            )

            // Top action bar in lightbox
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 40.dp, end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (scale > 1.05f) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable {
                                scale = 1f
                                offset = Offset.Zero
                            },
                    ) {
                        Text(
                            text = "Reset ${(scale * 100).toInt()}%",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.75f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = Color.White,
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.75f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp),
            ) {
                Text(
                    text = "Pinch to zoom • Drag to examine 30 activity columns",
                    color = Color.White,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
    }
}
