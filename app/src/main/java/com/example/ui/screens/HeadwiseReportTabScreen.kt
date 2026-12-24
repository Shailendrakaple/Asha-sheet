package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.HeadwiseRecordEntity
import com.example.data.local.HeadwiseReportEntity
import com.example.pdf.PdfDownloadResult
import com.example.ui.PdfPreviewState
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

private enum class HeadwiseSubTab(val label: String) {
    REFILL("Refill & Edit"),
    PDF_PREVIEW("PDF Preview & Export"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HeadwiseReportTabScreen(
    report: HeadwiseReportEntity?,
    records: List<HeadwiseRecordEntity>,
    pdfPreviewState: PdfPreviewState,
    lastDownload: PdfDownloadResult?,
    isExporting: Boolean,
    onSelectRecord: (Long) -> Unit,
    onStartSpeedyEntry: () -> Unit,
    onUpdateHeader: (HeadwiseReportEntity) -> Unit,
    onApplyPresetAll: (Boolean) -> Unit,
    onResetToPdfBaseline: () -> Unit,
    onAddWorker: (name: String, village: String, isFull: Boolean) -> Unit,
    onRefreshPreview: () -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onOpenPdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onDismissDownloadBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableStateOf(HeadwiseSubTab.REFILL) }
    var searchQuery by remember { mutableStateOf("") }
    var showEditHeaderDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var showAutoSumBreakdown by remember { mutableStateOf(false) }

    val filteredRecords = remember(records, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) records
        else records.filter {
            it.ashaName.contains(q, ignoreCase = true) ||
                it.villageName.contains(q, ignoreCase = true) ||
                it.serialNo.toString() == q
        }
    }

    val grandTotal = remember(records) { records.sumOf { it.totalAllowance } }
    val totalBase = remember(records) { records.sumOf { it.baseGovtAllowance } }
    val totalExtra = remember(records) { records.sumOf { it.additionalHonorarium } }
    val infoSum = remember(records) { records.sumOf { it.infoReportAmount } }
    val vhncSum = remember(records) { records.sumOf { it.vhncMeetingAmount } }
    val vhndSum = remember(records) { records.sumOf { it.vhndAmount } }
    val phcSum = remember(records) { records.sumOf { it.phcMeetingAmount } }
    val covidSum = remember(records) { records.sumOf { it.covidDutyAmount } }
    val fullCount = remember(records) { records.count { it.isFullAllowance } }
    val noVhndCount = remember(records) { records.count { it.isNoVhndAllowance } }
    val villageCount = remember(records) { records.map { it.villageName }.distinct().size }

    LaunchedEffect(selectedSubTab) {
        if (selectedSubTab == HeadwiseSubTab.PDF_PREVIEW && pdfPreviewState is PdfPreviewState.Idle) {
            onRefreshPreview()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Download Banner if available
        lastDownload?.let { download ->
            Surface(
                color = MedicalEmeraldSuccess.copy(alpha = 0.15f),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MedicalEmeraldSuccess,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PDF Saved Successfully",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MedicalEmeraldSuccess,
                        )
                        Text(
                            text = download.savedLocationLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    IconButton(
                        onClick = onDismissDownloadBanner,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }

        // Header & KPI Stats Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "ASHA State Govt Fund Headwise Report",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        report?.let { rep ->
                            Text(
                                text = "${rep.monthName} ${rep.year} • PHC ${rep.phcName} • Taluka ${rep.talukaName}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = DevanagariFontFamily,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showEditHeaderDialog = true },
                            modifier = Modifier.testTag("btn_edit_headwise_header"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Header",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { showResetConfirmDialog = true },
                            modifier = Modifier.testTag("btn_reset_headwise_baseline"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = "Reset to Baseline",
                                tint = MedicalAmberTertiary,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // KPI Metric Pills
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    HeadwiseKpiBadge(
                        label = "Total Disbursed",
                        value = formatRupees(grandTotal),
                        color = MedicalEmeraldSuccess,
                    )
                    HeadwiseKpiBadge(
                        label = "ASHA Workers",
                        value = "${records.size}",
                        subtext = "$villageCount Villages",
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    HeadwiseKpiBadge(
                        label = "Full (Col 10 = ₹10k)",
                        value = "$fullCount",
                        subtext = "VHND ₹600",
                        color = MaterialTheme.colorScheme.primary,
                    )
                    HeadwiseKpiBadge(
                        label = "No-VHND (Col 10 = ₹9.4k)",
                        value = "$noVhndCount",
                        subtext = "VHND ₹0",
                        color = MedicalAmberTertiary,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sub-Tab Switcher: Refill & Edit vs PDF Preview & Export
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    HeadwiseSubTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = HeadwiseSubTab.entries.size),
                            onClick = { selectedSubTab = tab },
                            selected = selectedSubTab == tab,
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = MaterialTheme.colorScheme.primary,
                                activeContentColor = MaterialTheme.colorScheme.onPrimary,
                                inactiveContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selectedSubTab == tab) FontWeight.Bold else FontWeight.Medium,
                            )
                        }
                    }
                }
            }
        }

        when (selectedSubTab) {
            HeadwiseSubTab.REFILL -> {
                Column(modifier = Modifier.weight(1f).fillMaxWidth()) {
                    // Quick Bulk Presets & Add worker row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = onStartSpeedyEntry,
                            enabled = records.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_speedy_entry_headwise"),
                        ) {
                            Icon(imageVector = Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Speedy Entry", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onApplyPresetAll(true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("All Full (₹10k)", style = MaterialTheme.typography.labelMedium)
                        }
                        Button(
                            onClick = { onApplyPresetAll(false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedicalAmberTertiary.copy(alpha = 0.2f),
                                contentColor = MedicalAmberTertiary,
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Text("All No-VHND (₹9.4k)", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { showAddWorkerDialog = true },
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.heightIn(min = 48.dp),
                        ) {
                            Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add ASHA", style = MaterialTheme.typography.labelMedium)
                        }
                    }

                    // Search text field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("search_headwise_workers"),
                        placeholder = { Text("Search ASHA by name, village, or Sr...", style = MaterialTheme.typography.bodySmall) },
                        leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(imageVector = Icons.Filled.Close, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surface,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                        shape = RoundedCornerShape(12.dp),
                    )

                    // Worker list
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        item(key = "headwise_auto_sum_card") {
                            HeadwiseAutoSumCard(
                                grandTotal = grandTotal,
                                totalBase = totalBase,
                                totalExtra = totalExtra,
                                filledCount = records.count { it.totalAllowance > 0 },
                                totalCount = records.size,
                                onOpenBreakdown = { showAutoSumBreakdown = true },
                            )
                        }

                        items(filteredRecords, key = { it.id }) { record ->
                            HeadwiseWorkerCard(
                                record = record,
                                onClick = { onSelectRecord(record.id) },
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(60.dp))
                        }
                    }
                }
            }

            HeadwiseSubTab.PDF_PREVIEW -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(12.dp),
                ) {
                    // Action Buttons Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onDownloadPdf,
                            enabled = !isExporting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.3f).heightIn(min = 48.dp).testTag("btn_download_headwise_pdf"),
                        ) {
                            if (isExporting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Saving...")
                            } else {
                                Icon(imageVector = Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Download PDF", fontWeight = FontWeight.Bold)
                            }
                        }

                        OutlinedButton(
                            onClick = onSharePdf,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(imageVector = Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share")
                        }

                        OutlinedButton(
                            onClick = onPrintPdf,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                        ) {
                            Icon(imageVector = Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print")
                        }

                        IconButton(
                            onClick = onRefreshPreview,
                            modifier = Modifier.size(48.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
                        ) {
                            Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Refresh", tint = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Rendered PDF Page View (Landscape 2 Pages)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            when (val state = pdfPreviewState) {
                                is PdfPreviewState.Idle,
                                is PdfPreviewState.Generating -> {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "Rendering official Landscape 2-Page PDF...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                is PdfPreviewState.Error -> {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(20.dp),
                                    ) {
                                        Icon(imageVector = Icons.Filled.PictureAsPdf, contentDescription = null, tint = MedicalAmberTertiary, modifier = Modifier.size(48.dp))
                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text("Preview Rendering Error", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                        Text(state.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Button(onClick = onRefreshPreview) {
                                            Text("Retry Rendering")
                                        }
                                    }
                                }

                                is PdfPreviewState.Ready -> {
                                    LazyColumn(
                                        modifier = Modifier.fillMaxSize().padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        items(state.pages.size) { pageIdx ->
                                            val bmp = state.pages[pageIdx]
                                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                Text(
                                                    text = "Page ${pageIdx + 1} of ${state.pages.size}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.padding(bottom = 4.dp),
                                                )
                                                Image(
                                                    bitmap = bmp.asImageBitmap(),
                                                    contentDescription = "Page ${pageIdx + 1}",
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)),
                                                )
                                            }
                                        }
                                        item {
                                            Text(
                                                text = "Landscape Format • 44 ASHA Workers • Total: ${formatRupees(grandTotal)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(vertical = 8.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Header Dialog
    if (showEditHeaderDialog && report != null) {
        EditHeadwiseHeaderDialog(
            report = report,
            onDismiss = { showEditHeaderDialog = false },
            onConfirm = { updated ->
                showEditHeaderDialog = false
                onUpdateHeader(updated)
            },
        )
    }

    // Add Worker Dialog
    if (showAddWorkerDialog) {
        AddHeadwiseWorkerDialog(
            onDismiss = { showAddWorkerDialog = false },
            onConfirm = { name, village, isFull ->
                showAddWorkerDialog = false
                onAddWorker(name, village, isFull)
            },
        )
    }

    // Reset Confirmation Dialog
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Reset to Official PDF Baseline?") },
            text = {
                Text("This will restore the exact 44 ASHA workers from ASHA_Vadiv_Mandhan_2026-11_e917effe.pdf (34 Full at ₹10,000 and 10 No-VHND at ₹9,400; Total: ₹4,34,000).")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirmDialog = false
                        onResetToPdfBaseline()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalAmberTertiary),
                ) {
                    Text("Reset Baseline", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showAutoSumBreakdown) {
        HeadwiseAutoSumBreakdownSheet(
            grandTotal = grandTotal,
            totalBase = totalBase,
            totalExtra = totalExtra,
            infoSum = infoSum,
            vhncSum = vhncSum,
            vhndSum = vhndSum,
            phcSum = phcSum,
            covidSum = covidSum,
            fullCount = fullCount,
            noVhndCount = noVhndCount,
            onDismiss = { showAutoSumBreakdown = false },
        )
    }
}

@Composable
private fun HeadwiseKpiBadge(
    label: String,
    value: String,
    color: Color,
    subtext: String? = null,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(10.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontFamily = MonoNumeralFontFamily,
                fontWeight = FontWeight.Bold,
                color = color,
            )
            if (subtext != null) {
                Text(
                    text = subtext,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun HeadwiseWorkerCard(
    record: HeadwiseRecordEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag("headwise_worker_card_${record.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "${record.serialNo}",
                    style = MaterialTheme.typography.labelMedium,
                    fontFamily = MonoNumeralFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Text(
                text = record.ashaName,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Open entry",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EditHeadwiseHeaderDialog(
    report: HeadwiseReportEntity,
    onDismiss: () -> Unit,
    onConfirm: (HeadwiseReportEntity) -> Unit,
) {
    var phcName by remember { mutableStateOf(report.phcName) }
    var talukaName by remember { mutableStateOf(report.talukaName) }
    var monthName by remember { mutableStateOf(report.monthName) }
    var year by remember { mutableStateOf(report.year) }
    var leftTitle by remember { mutableStateOf(report.leftSignatoryTitle) }
    var centerTitle by remember { mutableStateOf(report.centerSignatoryTitle) }
    var rightTitle by remember { mutableStateOf(report.rightSignatoryTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Headwise Report Header & Signatures", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = phcName,
                        onValueChange = { phcName = it },
                        label = { Text("PHC Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = talukaName,
                        onValueChange = { talukaName = it },
                        label = { Text("Taluka") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = monthName,
                        onValueChange = { monthName = it },
                        label = { Text("Month") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Year") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = leftTitle,
                    onValueChange = { leftTitle = it },
                    label = { Text("Left Signatory") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = centerTitle,
                    onValueChange = { centerTitle = it },
                    label = { Text("Center Signatory") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rightTitle,
                    onValueChange = { rightTitle = it },
                    label = { Text("Right Signatory") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        report.copy(
                            phcName = phcName.trim(),
                            talukaName = talukaName.trim(),
                            monthName = monthName.trim(),
                            year = year.trim(),
                            leftSignatoryTitle = leftTitle.trim(),
                            centerSignatoryTitle = centerTitle.trim(),
                            rightSignatoryTitle = rightTitle.trim(),
                        ),
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Composable
private fun AddHeadwiseWorkerDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, village: String, isFull: Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var isFull by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add ASHA Volunteer to Headwise Report") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ASHA Worker Name") },
                    placeholder = { Text("e.g. Alka Hairshchandi Walle") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = village,
                    onValueChange = { village = it },
                    label = { Text("Village Name") },
                    placeholder = { Text("e.g. Pandharohal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = isFull,
                        onClick = { isFull = true },
                        label = { Text("Full ₹10,000") },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = !isFull,
                        onClick = { isFull = false },
                        label = { Text("No VHND ₹9,400") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), village.ifBlank { "Shendurwada" }.trim(), isFull)
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
            ) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}



@Composable
private fun HeadwiseAutoSumCard(
    grandTotal: Int,
    totalBase: Int,
    totalExtra: Int,
    filledCount: Int,
    totalCount: Int,
    onOpenBreakdown: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFF0284C7).copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().testTag("headwise_auto_sum_card"),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F2FE)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = "Live Auto Sum",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "$filledCount/$totalCount filled",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoNumeralFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onOpenBreakdown,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_headwise_auto_sum_breakdown"),
                ) {
                    Text("Breakdown", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "Base (5 Heads): ${formatRupees(totalBase)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoNumeralFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Extra (₹5,000): ${formatRupees(totalExtra)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoNumeralFontFamily,
                        color = Color(0xFF0284C7),
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Disbursed (Col 10)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatRupees(grandTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0284C7),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HeadwiseAutoSumBreakdownSheet(
    grandTotal: Int,
    totalBase: Int,
    totalExtra: Int,
    infoSum: Int,
    vhncSum: Int,
    vhndSum: Int,
    phcSum: Int,
    covidSum: Int,
    fullCount: Int,
    noVhndCount: Int,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F2FE)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, tint = Color(0xFF0284C7))
                    }
                    Text(
                        text = "Headwise Auto Sum",
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider()

            Text(
                text = "5 Official Base Fund Heads",
                style = MaterialTheme.typography.labelMedium,
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("1. Info & Report Compilation (₹3,050/ASHA)", style = MaterialTheme.typography.bodySmall, fontFamily = DevanagariFontFamily)
                Text(formatRupees(infoSum), style = MaterialTheme.typography.bodyMedium, fontFamily = MonoNumeralFontFamily, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("2. VHNC Meeting (₹525/ASHA)", style = MaterialTheme.typography.bodySmall, fontFamily = DevanagariFontFamily)
                Text(formatRupees(vhncSum), style = MaterialTheme.typography.bodyMedium, fontFamily = MonoNumeralFontFamily, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("3. VHND / UHND ($fullCount ASHA @ ₹600)", style = MaterialTheme.typography.bodySmall, fontFamily = DevanagariFontFamily)
                Text(formatRupees(vhndSum), style = MaterialTheme.typography.bodyMedium, fontFamily = MonoNumeralFontFamily, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("4. PHC Monthly Meeting (₹325/ASHA)", style = MaterialTheme.typography.bodySmall, fontFamily = DevanagariFontFamily)
                Text(formatRupees(phcSum), style = MaterialTheme.typography.bodyMedium, fontFamily = MonoNumeralFontFamily, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("5. COVID Duty (₹500/ASHA)", style = MaterialTheme.typography.bodySmall, fontFamily = DevanagariFontFamily)
                Text(formatRupees(covidSum), style = MaterialTheme.typography.bodyMedium, fontFamily = MonoNumeralFontFamily, fontWeight = FontWeight.Bold)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Base Govt Allowance Total", style = MaterialTheme.typography.bodyMedium, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.SemiBold)
                Text(formatRupees(totalBase), style = MaterialTheme.typography.titleSmall, fontFamily = MonoNumeralFontFamily, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Additional Extra Honorarium (State Extra ₹5,000)", style = MaterialTheme.typography.bodyMedium, fontFamily = DevanagariFontFamily, fontWeight = FontWeight.SemiBold)
                Text(formatRupees(totalExtra), style = MaterialTheme.typography.titleSmall, fontFamily = MonoNumeralFontFamily, fontWeight = FontWeight.Bold)
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Grand Total Allowance (Col 10)",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                )
                Text(
                    text = formatRupees(grandTotal),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = MonoNumeralFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0284C7),
                )
            }
        }
    }
}
