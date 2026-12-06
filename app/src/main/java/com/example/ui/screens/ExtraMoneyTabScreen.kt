package com.example.ui.screens

import android.content.ActivityNotFoundException
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.OpenInNew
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
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.local.DefaultReportSeed
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.ExtraMoneyReportEntity
import com.example.pdf.PdfDownloadResult
import com.example.pdf.PdfExportManager
import com.example.ui.PdfPreviewState
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalCyanOnPrimary
import com.example.ui.theme.MedicalCyanPrimary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MedicalNavySurface
import com.example.ui.theme.MedicalSlateSurfaceVariant
import com.example.ui.theme.MonoNumeralFontFamily

private enum class ExtraMoneySubTab(val label: String) {
    REFILL("Refill & Edit"),
    PDF_PREVIEW("PDF Preview & Export"),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExtraMoneyTabScreen(
    report: ExtraMoneyReportEntity?,
    records: List<ExtraMoneyRecordEntity>,
    pdfPreviewState: PdfPreviewState,
    lastDownload: PdfDownloadResult?,
    isExporting: Boolean,
    onUpdateRecord: (ExtraMoneyRecordEntity) -> Unit,
    onSetRecordPreset: (Long, Boolean) -> Unit,
    onUpdateHeader: (ExtraMoneyReportEntity) -> Unit,
    onApplyPresetAll: (Boolean) -> Unit,
    onSetAllExtraHonorarium: (Int) -> Unit,
    onResetToPdfBaseline: () -> Unit,
    onAddWorker: (String, Boolean) -> Unit,
    onDeleteWorker: (ExtraMoneyRecordEntity) -> Unit,
    onRefreshPreview: () -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onOpenPdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onDismissDownloadBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var selectedSubTab by remember { mutableStateOf(ExtraMoneySubTab.REFILL) }
    var searchQuery by remember { mutableStateOf("") }
    var showEditHeaderDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var recordToEditBreakdown by remember { mutableStateOf<ExtraMoneyRecordEntity?>(null) }
    var recordToDelete by remember { mutableStateOf<ExtraMoneyRecordEntity?>(null) }

    val filteredRecords = remember(records, searchQuery) {
        if (searchQuery.isBlank()) records
        else records.filter {
            it.ashaName.contains(searchQuery.trim(), ignoreCase = true) ||
                it.serialNo.toString() == searchQuery.trim()
        }
    }

    val totalBase = remember(records) { records.sumOf { it.baseGovtAllowance } }
    val totalExtra = remember(records) { records.sumOf { it.additionalHonorarium } }
    val grandTotal = remember(records) { records.sumOf { it.totalAllowance } }
    val fullCount = remember(records) { records.count { it.isFullAllowance } }
    val noVhndCount = remember(records) { records.count { it.isNoVhndAllowance } }

    LaunchedEffect(selectedSubTab) {
        if (selectedSubTab == ExtraMoneySubTab.PDF_PREVIEW && pdfPreviewState is PdfPreviewState.Idle) {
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
                        modifier = Modifier.size(28.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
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
                            text = "राज्यशासनाचा वाढीव मोबदला अहवाल",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        report?.let { rep ->
                            Text(
                                text = "${rep.monthName} ${rep.year} • प्रा. आ. केंद्र ${rep.phcName}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = DevanagariFontFamily,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { showEditHeaderDialog = true },
                            modifier = Modifier.testTag("btn_edit_extra_header"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = "Edit Header",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(
                            onClick = { showResetConfirmDialog = true },
                            modifier = Modifier.testTag("btn_reset_extra_baseline"),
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
                    KpiStatBadge(
                        label = "Total Disbursed",
                        value = formatRupees(grandTotal),
                        color = MedicalEmeraldSuccess,
                    )
                    KpiStatBadge(
                        label = "Base Govt (Col 3)",
                        value = formatRupees(totalBase),
                        subtext = "$fullCount Full • $noVhndCount No-VHND",
                        color = MaterialTheme.colorScheme.primary,
                    )
                    KpiStatBadge(
                        label = "Extra Honorarium (Col 4)",
                        value = formatRupees(totalExtra),
                        subtext = "₹5,000 / worker",
                        color = MaterialTheme.colorScheme.primary,
                    )
                    KpiStatBadge(
                        label = "ASHA Workers",
                        value = "${records.size}",
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Sub-Tab Switcher: Refill & Edit vs PDF Preview & Export
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ExtraMoneySubTab.entries.forEachIndexed { index, tab ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = ExtraMoneySubTab.entries.size),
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
            ExtraMoneySubTab.REFILL -> {
                // Quick Bulk Presets & Search Bar
                Column(modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 2.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Button(
                            onClick = { onApplyPresetAll(true) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp),
                        ) {
                            Text("Set All Full (₹5k)", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onApplyPresetAll(false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MedicalAmberTertiary.copy(alpha = 0.2f),
                                contentColor = MedicalAmberTertiary,
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp),
                        ) {
                            Text("Set All No-VHND (₹4.4k)", style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = { onSetAllExtraHonorarium(5000) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            ),
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp),
                        ) {
                            Text("Extra ₹5,000 All", style = MaterialTheme.typography.labelSmall)
                        }
                        OutlinedButton(
                            onClick = { showAddWorkerDialog = true },
                            contentPadding = ButtonDefaults.TextButtonContentPadding,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(36.dp),
                        ) {
                            Icon(imageVector = Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Add ASHA", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    // Search text field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("search_extra_workers"),
                        placeholder = { Text("Search ASHA by Marathi name or Sr...", style = MaterialTheme.typography.bodySmall) },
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
                        items(filteredRecords, key = { it.id }) { record ->
                            ExtraMoneyWorkerCard(
                                record = record,
                                onSelectPreset = { isFull -> onSetRecordPreset(record.id, isFull) },
                                onEditBreakdown = { recordToEditBreakdown = record },
                                onDelete = { recordToDelete = record },
                            )
                        }
                        item {
                            Spacer(modifier = Modifier.height(60.dp))
                        }
                    }
                }
            }

            ExtraMoneySubTab.PDF_PREVIEW -> {
                // PDF Preview and Download view
                Column(
                    modifier = Modifier
                        .fillMaxSize()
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
                                containerColor = MedicalCyanPrimary,
                                contentColor = MedicalCyanOnPrimary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1.3f).height(46.dp).testTag("btn_download_extra_pdf"),
                        ) {
                            if (isExporting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MedicalCyanOnPrimary,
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
                            modifier = Modifier.weight(1f).height(46.dp),
                        ) {
                            Icon(imageVector = Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Share")
                        }

                        OutlinedButton(
                            onClick = onPrintPdf,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(46.dp),
                        ) {
                            Icon(imageVector = Icons.Filled.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Print")
                        }

                        IconButton(
                            onClick = onRefreshPreview,
                            modifier = Modifier.size(46.dp).border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp)),
                        ) {
                            Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Refresh", tint = MedicalCyanPrimary)
                        }
                    }

                    // Rendered PDF Page View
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
                                            text = "Rendering official A4 Portrait PDF...",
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
                                    val firstPage = state.pages.firstOrNull()
                                    if (firstPage != null) {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize().padding(8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            item {
                                                Image(
                                                    bitmap = firstPage.asImageBitmap(),
                                                    contentDescription = "Official Maharashtra State Government Extra Money Report PDF Preview",
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(6.dp)),
                                                )
                                            }
                                            item {
                                                Spacer(modifier = Modifier.height(8.dp))
                                                Text(
                                                    text = "Single-Page Official A4 Portrait • 22 ASHA Workers • Total: ${formatRupees(grandTotal)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
                                        }
                                    } else {
                                        Text("No preview pages generated")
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
        EditExtraHeaderDialog(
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
        AddExtraWorkerDialog(
            onDismiss = { showAddWorkerDialog = false },
            onConfirm = { name, isFull ->
                showAddWorkerDialog = false
                onAddWorker(name, isFull)
            },
        )
    }

    // Reset Confirmation Dialog
    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = { Text("Reset to Official PDF Baseline?") },
            text = {
                Text("This will restore the exact 22 ASHA workers and amounts from EXTRA_MONEY_6c39a5a3.pdf (17 Full at ₹5,000 and 5 No-VHND at ₹4,400; ₹2,17,000 total disbursed).")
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

    // Breakdown Edit Dialog
    recordToEditBreakdown?.let { record ->
        EditBreakdownDialog(
            record = record,
            onDismiss = { recordToEditBreakdown = null },
            onSave = { updated ->
                recordToEditBreakdown = null
                onUpdateRecord(updated)
            },
        )
    }

    // Delete Worker Confirmation
    recordToDelete?.let { record ->
        AlertDialog(
            onDismissRequest = { recordToDelete = null },
            title = { Text("Remove ASHA Worker?") },
            text = { Text("Are you sure you want to remove ${record.ashaName} from the Extra Money report?") },
            confirmButton = {
                Button(
                    onClick = {
                        val target = recordToDelete
                        recordToDelete = null
                        if (target != null) onDeleteWorker(target)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { recordToDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun KpiStatBadge(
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
private fun ExtraMoneyWorkerCard(
    record: ExtraMoneyRecordEntity,
    onSelectPreset: (Boolean) -> Unit,
    onEditBreakdown: () -> Unit,
    onDelete: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${record.serialNo}",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoNumeralFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = record.ashaName,
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Total Allowance Pill
                Surface(
                    color = if (record.totalAllowance >= 10000) MedicalEmeraldSuccess.copy(alpha = 0.16f) else MedicalAmberTertiary.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = "Total: ${formatRupees(record.totalAllowance)}",
                        style = MaterialTheme.typography.labelMedium,
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = if (record.totalAllowance >= 10000) MedicalEmeraldSuccess else MedicalAmberTertiary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = "Remove ASHA",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Presets and details toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilterChip(
                    selected = record.isFullAllowance,
                    onClick = { onSelectPreset(true) },
                    label = { Text("Full ₹5,000", style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = if (record.isFullAllowance) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.height(32.dp),
                )

                FilterChip(
                    selected = record.isNoVhndAllowance,
                    onClick = { onSelectPreset(false) },
                    label = { Text("No VHND ₹4,400", style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = if (record.isNoVhndAllowance) {
                        { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MedicalAmberTertiary.copy(alpha = 0.2f),
                        selectedLabelColor = MedicalAmberTertiary,
                    ),
                    modifier = Modifier.height(32.dp),
                )

                OutlinedButton(
                    onClick = onEditBreakdown,
                    modifier = Modifier.height(32.dp),
                    contentPadding = ButtonDefaults.TextButtonContentPadding,
                ) {
                    Text("Breakdown", style = MaterialTheme.typography.labelSmall)
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sub-line summary
            Text(
                text = "Govt Base: ₹${record.baseGovtAllowance} (Info 3050, VHNC 525, VHND ${record.vhndAmount}, PHC 325, Covid 500) + Extra: ₹${record.additionalHonorarium}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun EditExtraHeaderDialog(
    report: ExtraMoneyReportEntity,
    onDismiss: () -> Unit,
    onConfirm: (ExtraMoneyReportEntity) -> Unit,
) {
    var phcName by remember { mutableStateOf(report.phcName) }
    var monthName by remember { mutableStateOf(report.monthName) }
    var year by remember { mutableStateOf(report.year) }
    var guideline by remember { mutableStateOf(report.guidelineSubtitle) }
    var leftTitle by remember { mutableStateOf(report.leftSignatoryTitle) }
    var leftPlace by remember { mutableStateOf(report.leftSignatoryPlace) }
    var rightTitle by remember { mutableStateOf(report.rightSignatoryTitle) }
    var rightPlace by remember { mutableStateOf(report.rightSignatoryPlace) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Extra Money Report Header & Signatures", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = phcName,
                    onValueChange = { phcName = it },
                    label = { Text("PHC Name (प्रा. आ. केंद्र)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = monthName,
                        onValueChange = { monthName = it },
                        label = { Text("Month (महिना)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it },
                        label = { Text("Year (वर्ष)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedTextField(
                    value = guideline,
                    onValueChange = { guideline = it },
                    label = { Text("Guideline Subtitle") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = leftTitle,
                    onValueChange = { leftTitle = it },
                    label = { Text("Left Signatory Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rightTitle,
                    onValueChange = { rightTitle = it },
                    label = { Text("Right Signatory Title") },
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
                            monthName = monthName.trim(),
                            year = year.trim(),
                            guidelineSubtitle = guideline.trim(),
                            leftSignatoryTitle = leftTitle.trim(),
                            leftSignatoryPlace = leftPlace.trim(),
                            rightSignatoryTitle = rightTitle.trim(),
                            rightSignatoryPlace = rightPlace.trim(),
                        ),
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MedicalCyanPrimary),
            ) {
                Text("Save Changes", color = MedicalCyanOnPrimary)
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
private fun AddExtraWorkerDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, isFull: Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var isFull by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add ASHA Volunteer") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ASHA Worker Name (मराठीत नाव)") },
                    placeholder = { Text("उदा. सुवर्णा रविराज दुबिले") },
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
                        label = { Text("Full ₹5,000") },
                        modifier = Modifier.weight(1f),
                    )
                    FilterChip(
                        selected = !isFull,
                        onClick = { isFull = false },
                        label = { Text("No VHND ₹4,400") },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank()) onConfirm(name.trim(), isFull) },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = MedicalCyanPrimary),
            ) {
                Text("Add", color = MedicalCyanOnPrimary)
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
private fun EditBreakdownDialog(
    record: ExtraMoneyRecordEntity,
    onDismiss: () -> Unit,
    onSave: (ExtraMoneyRecordEntity) -> Unit,
) {
    var info by remember { mutableIntStateOf(record.infoReportAmount) }
    var vhnc by remember { mutableIntStateOf(record.vhncMeetingAmount) }
    var vhnd by remember { mutableIntStateOf(record.vhndAmount) }
    var phc by remember { mutableIntStateOf(record.phcMeetingAmount) }
    var covid by remember { mutableIntStateOf(record.covidDutyAmount) }
    var extra by remember { mutableIntStateOf(record.additionalHonorarium) }

    val baseSum = info + vhnc + vhnd + phc + covid
    val totalSum = baseSum + extra

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "${record.ashaName} — Amount Breakdown",
                style = MaterialTheme.typography.titleMedium,
                fontFamily = DevanagariFontFamily,
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Base Govt Allowance: ₹$baseSum + Extra: ₹$extra = Total: ₹$totalSum",
                    style = MaterialTheme.typography.labelMedium,
                    color = MedicalCyanPrimary,
                    fontWeight = FontWeight.Bold,
                )

                OutlinedTextField(
                    value = info.toString(),
                    onValueChange = { info = it.toIntOrNull() ?: 0 },
                    label = { Text("1. माहिती व अहवाल संकलन (₹3050)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = vhnc.toString(),
                    onValueChange = { vhnc = it.toIntOrNull() ?: 0 },
                    label = { Text("2. व्हिएचएनसी बैठक (₹525)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = vhnd.toString(),
                    onValueChange = { vhnd = it.toIntOrNull() ?: 0 },
                    label = { Text("3. व्हिएचएनडी (₹600 किंवा 0)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = phc.toString(),
                    onValueChange = { phc = it.toIntOrNull() ?: 0 },
                    label = { Text("4. पिएचसी बैठक (₹325)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = covid.toString(),
                    onValueChange = { covid = it.toIntOrNull() ?: 0 },
                    label = { Text("5. कोविड / इतर (₹500)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = extra.toString(),
                    onValueChange = { extra = it.toIntOrNull() ?: 0 },
                    label = { Text("अतिरिक्त वाढीव मानधन (₹5000)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        record.copy(
                            infoReportAmount = info,
                            vhncMeetingAmount = vhnc,
                            vhndAmount = vhnd,
                            phcMeetingAmount = phc,
                            covidDutyAmount = covid,
                            additionalHonorarium = extra,
                        ),
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = MedicalCyanPrimary),
            ) {
                Text("Save", color = MedicalCyanOnPrimary)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
