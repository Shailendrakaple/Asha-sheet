package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.ActivityGroup
import com.example.data.model.IncentiveField
import com.example.pdf.PdfDownloadResult
import com.example.ui.AppTab
import com.example.ui.PdfPreviewState
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalCyanOnPrimary
import com.example.ui.theme.MedicalCyanPrimary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

@Composable
fun MonthlyReportHubScreen(
    report: IncentiveReportEntity?,
    workers: List<AshaWorkerEntity>,
    activeSection: AppTab,
    selectedWorkerId: Long?,
    searchQuery: String,
    pdfPreviewState: PdfPreviewState,
    lastDownload: PdfDownloadResult?,
    isExporting: Boolean,
    onSelectSection: (AppTab) -> Unit,
    onSearchChange: (String) -> Unit,
    onSelectWorker: (Long) -> Unit,
    onStartWizard: () -> Unit,
    onKeepOnlyFixedClick: () -> Unit,
    onOpenReportSwitcher: () -> Unit,
    onOpenBulkTools: () -> Unit,
    onAddWorkerClick: () -> Unit,
    onUpdateCell: (AshaWorkerEntity, IncentiveField, Int) -> Unit,
    onRefreshPreview: () -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onOpenPdf: () -> Unit,
    onPrintPdf: () -> Unit,
    onSaveHeader: (IncentiveReportEntity) -> Unit,
    onDismissDownloadBanner: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val grandTotal = remember(workers) { workers.sumOf { it.totalIncentive } }
    val avgIncentive = remember(workers, grandTotal) {
        if (workers.isEmpty()) 0 else grandTotal / workers.size
    }
    val filteredWorkers = remember(workers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) workers
        else workers.filter {
            it.ashaName.contains(q, ignoreCase = true) ||
                it.serialNo.toString() == q
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Unified Front Command Header + One-Tap Action Dock
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CompactMonthlyHeroCard(
                report = report,
                workerCount = workers.size,
                grandTotal = grandTotal,
                avgIncentive = avgIncentive,
                isExporting = isExporting,
                onSwitchReport = onOpenReportSwitcher,
                onDownloadPdf = onDownloadPdf,
                onSharePdf = onSharePdf,
                onOpenPdf = onOpenPdf,
                onPrintPdf = onPrintPdf,
            )

            AnimatedVisibility(visible = lastDownload != null) {
                lastDownload?.let { result ->
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MedicalEmeraldSuccess.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, MedicalEmeraldSuccess),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("front_download_banner"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MedicalEmeraldSuccess,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "PDF Saved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MedicalEmeraldSuccess,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = result.savedLocationLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            TextButton(
                                onClick = onOpenPdf,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                Text("Open", color = MaterialTheme.colorScheme.primary)
                            }
                            IconButton(
                                onClick = onDismissDownloadBanner,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.action_close),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Single-Front-Tab Inline Segmented View Switcher
            FrontViewToggleRow(
                activeSection = activeSection,
                workerCount = workers.size,
                onSelectSection = onSelectSection,
            )
        }

        // Dynamic Workspace Body inside the Single Front Screen
        when (activeSection) {
            AppTab.REFILL -> {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 92.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    item(key = "front_search_and_actions") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchChange,
                                placeholder = { Text(stringResource(R.string.search_workers_hint)) },
                                leadingIcon = {
                                    Icon(
                                        Icons.Filled.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchChange("") }) {
                                            Icon(
                                                Icons.Filled.Close,
                                                contentDescription = stringResource(R.string.cd_clear_search),
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("search_workers_input"),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = onStartWizard,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        contentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(1.15f)
                                        .height(48.dp)
                                        .testTag("start_wizard_shortcut_button"),
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Wizard", fontWeight = FontWeight.Bold, maxLines = 1)
                                }

                                FilledTonalButton(
                                    onClick = onOpenBulkTools,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .height(48.dp)
                                        .testTag("quick_refill_tools_button"),
                                ) {
                                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(5.dp))
                                    Text("Tools", maxLines = 1)
                                }

                                FilledTonalButton(
                                    onClick = onKeepOnlyFixedClick,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MedicalAmberTertiary.copy(alpha = 0.16f),
                                        contentColor = MedicalAmberTertiary,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(0.95f)
                                        .height(48.dp)
                                        .testTag("quick_clear_keep_fixed_strip"),
                                ) {
                                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Fix Only", maxLines = 1)
                                }

                                FilledTonalButton(
                                    onClick = onAddWorkerClick,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MedicalEmeraldSuccess.copy(alpha = 0.2f),
                                        contentColor = MedicalEmeraldSuccess,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp),
                                    modifier = Modifier
                                        .weight(0.85f)
                                        .height(48.dp)
                                        .testTag("add_worker_inline_button"),
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Add", maxLines = 1)
                                }
                            }
                        }
                    }

                    if (filteredWorkers.isEmpty()) {
                        item(key = "empty_roster") {
                            Surface(
                                shape = MaterialTheme.shapes.large,
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "No matching ASHA worker found" else "No ASHA workers yet",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = "Tap 'Add' above to add a worker to Monthly Report.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredWorkers, key = { it.id }) { worker ->
                            FrontRosterWorkerCard(
                                worker = worker,
                                isSelected = worker.id == selectedWorkerId,
                                onClick = { onSelectWorker(worker.id) },
                            )
                        }
                    }
                }
            }

            AppTab.SHEET -> {
                SheetMatrixScreen(
                    report = report,
                    workers = workers,
                    onUpdateCell = onUpdateCell,
                    onOpenWorker = onSelectWorker,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }

            AppTab.EXPORT -> {
                PdfExportScreen(
                    report = report,
                    workerCount = workers.size,
                    grandTotal = grandTotal,
                    previewState = pdfPreviewState,
                    lastDownload = null, // Banner already shown cleanly at top of front screen
                    isExporting = isExporting,
                    onRefreshPreview = onRefreshPreview,
                    onDownloadPdf = onDownloadPdf,
                    onSharePdf = onSharePdf,
                    onOpenPdf = onOpenPdf,
                    onPrintPdf = onPrintPdf,
                    onSaveHeader = onSaveHeader,
                    onDismissDownloadBanner = onDismissDownloadBanner,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CompactMonthlyHeroCard(
    report: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    avgIncentive: Int,
    isExporting: Boolean,
    onSwitchReport: () -> Unit,
    onDownloadPdf: () -> Unit,
    onSharePdf: () -> Unit,
    onOpenPdf: () -> Unit,
    onPrintPdf: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B),
                        Color(0xFF0F213D),
                    ),
                ),
            )
            .drawBehind {
                val lineColor = MedicalCyanPrimary.copy(alpha = 0.05f)
                val step = 30.dp.toPx()
                var x = step
                while (x < size.width) {
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                drawCircle(
                    color = MedicalCyanPrimary.copy(alpha = 0.13f),
                    radius = size.height * 0.68f,
                    center = Offset(size.width * 0.94f, size.height * 0.12f),
                )
            }
            .padding(16.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onSwitchReport)
                        .testTag("switch_report_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = report?.displayTitle ?: "Monthly Report",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = DevanagariFontFamily,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_switch_report),
                            tint = MedicalCyanPrimary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MedicalEmeraldSuccess.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MedicalEmeraldSuccess.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = "$workerCount ASHA  •  Avg ${formatRupees(avgIncentive)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoNumeralFontFamily,
                        color = MedicalEmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Column {
                    Text(
                        text = "MONTHLY REPORT TOTAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = formatRupees(grandTotal),
                        style = MaterialTheme.typography.displaySmall,
                        color = MedicalCyanPrimary,
                        modifier = Modifier.testTag("grand_total_text"),
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HeroMiniIconAction(
                        icon = Icons.Filled.OpenInNew,
                        contentDescription = stringResource(R.string.cd_open_pdf),
                        onClick = onOpenPdf,
                        enabled = !isExporting && report != null,
                        testTag = "front_open_pdf_icon",
                    )
                    HeroMiniIconAction(
                        icon = Icons.Filled.Share,
                        contentDescription = stringResource(R.string.cd_share_pdf),
                        onClick = onSharePdf,
                        enabled = !isExporting && report != null,
                        testTag = "front_share_pdf_icon",
                    )
                    HeroMiniIconAction(
                        icon = Icons.Filled.Print,
                        contentDescription = stringResource(R.string.cd_print_pdf),
                        onClick = onPrintPdf,
                        enabled = !isExporting && report != null,
                        testTag = "front_print_pdf_icon",
                    )
                }
            }

            Button(
                onClick = onDownloadPdf,
                enabled = !isExporting && report != null,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MedicalCyanPrimary,
                    contentColor = MedicalCyanOnPrimary,
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("hero_download_pdf_button"),
            ) {
                if (isExporting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MedicalCyanOnPrimary,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = stringResource(R.string.cd_download_pdf),
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Download Monthly Report PDF",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun HeroMiniIconAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    enabled: Boolean,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        modifier = Modifier.size(44.dp),
    ) {
        IconButton(
            onClick = onClick,
            enabled = enabled,
            modifier = Modifier.testTag(testTag),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun FrontViewToggleRow(
    activeSection: AppTab,
    workerCount: Int,
    onSelectSection: (AppTab) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            FrontSegmentPill(
                label = "Roster ($workerCount)",
                icon = Icons.Filled.EditNote,
                selected = activeSection == AppTab.REFILL,
                onClick = { onSelectSection(AppTab.REFILL) },
                testTag = "front_mode_roster",
                modifier = Modifier.weight(1f),
            )
            FrontSegmentPill(
                label = "Table",
                icon = Icons.Filled.GridOn,
                selected = activeSection == AppTab.SHEET,
                onClick = { onSelectSection(AppTab.SHEET) },
                testTag = "front_mode_table",
                modifier = Modifier.weight(1f),
            )
            FrontSegmentPill(
                label = "PDF View",
                icon = Icons.Filled.PictureAsPdf,
                selected = activeSection == AppTab.EXPORT,
                onClick = { onSelectSection(AppTab.EXPORT) },
                testTag = "front_mode_pdf",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun FrontSegmentPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)) else null,
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun FrontRosterWorkerCard(
    worker: AshaWorkerEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val fixedSum = worker.groupTotal(ActivityGroup.FIX_REGULAR)
    val variableSum = worker.totalIncentive - fixedSum

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("worker_card_${worker.serialNo}")
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
            ) {
                Text(
                    text = worker.serialNo.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoNumeralFontFamily,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = worker.ashaName,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = DevanagariFontFamily,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (fixedSum >= 2000) MedicalEmeraldSuccess.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = "Fixed ₹$fixedSum",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoNumeralFontFamily,
                            color = if (fixedSum >= 2000) MedicalEmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MedicalAmberTertiary.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "+Act ₹$variableSum",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoNumeralFontFamily,
                            color = MedicalAmberTertiary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = formatRupees(worker.totalIncentive),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoNumeralFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
