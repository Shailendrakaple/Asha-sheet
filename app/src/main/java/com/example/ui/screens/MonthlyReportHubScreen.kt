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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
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
    onOpenReportSwitcher: () -> Unit,
    onOpenBulkTools: () -> Unit,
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
    var showAutoSumBreakdown by remember { mutableStateOf(false) }
    val fixedTotal = remember(workers) { workers.sumOf { it.groupTotal(ActivityGroup.FIX_REGULAR) } }
    val variableTotal = remember(workers, fixedTotal, grandTotal) { (grandTotal - fixedTotal).coerceAtLeast(0) }
    val filledCount = remember(workers) { workers.count { it.totalIncentive > 0 } }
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
                onSwitchReport = onOpenReportSwitcher,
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
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = stringResource(R.string.action_close),
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.size(18.dp),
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = onStartWizard,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                        contentColor = MaterialTheme.colorScheme.primary,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("start_wizard_shortcut_button"),
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Quick Fill", fontWeight = FontWeight.Bold, maxLines = 1)
                                }

                                FilledTonalButton(
                                    onClick = onOpenBulkTools,
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = MaterialTheme.colorScheme.onSurface,
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("quick_refill_tools_button"),
                                ) {
                                    Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Bulk Actions", fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                        }
                    }

                    item(key = "monthly_auto_sum_summary_card") {
                        MonthlyAutoSumCard(
                            grandTotal = grandTotal,
                            fixedTotal = fixedTotal,
                            variableTotal = variableTotal,
                            filledCount = filledCount,
                            totalCount = workers.size,
                            onOpenBreakdown = { showAutoSumBreakdown = true },
                        )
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
                                        text = "Tap '+' below to add a worker to Monthly Report.",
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

        if (showAutoSumBreakdown) {
            MonthlyAutoSumBreakdownSheet(
                workers = workers,
                grandTotal = grandTotal,
                onDismiss = { showAutoSumBreakdown = false },
            )
        }
    }
}

@Composable
private fun CompactMonthlyHeroCard(
    report: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    avgIncentive: Int,
    onSwitchReport: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onSwitchReport)
                        .testTag("switch_report_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = report?.displayTitle ?: "Monthly Report",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = DevanagariFontFamily,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_switch_report),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MedicalEmeraldSuccess.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, MedicalEmeraldSuccess.copy(alpha = 0.35f)),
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
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = formatRupees(grandTotal),
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("grand_total_text"),
                    )
                }
            }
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
            .heightIn(min = 48.dp)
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

@Composable
private fun MonthlyAutoSumCard(
    grandTotal: Int,
    fixedTotal: Int,
    variableTotal: Int,
    filledCount: Int,
    totalCount: Int,
    onOpenBreakdown: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth().testTag("monthly_auto_sum_card"),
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
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Calculate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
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
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("btn_monthly_auto_sum_breakdown"),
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
                        text = "Fixed: ${formatRupees(fixedTotal)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoNumeralFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Var: ${formatRupees(variableTotal)}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = MonoNumeralFontFamily,
                        color = MedicalAmberTertiary,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Total Auto Sum",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatRupees(grandTotal),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthlyAutoSumBreakdownSheet(
    workers: List<AshaWorkerEntity>,
    grandTotal: Int,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val fixedSum = workers.sumOf { it.groupTotal(ActivityGroup.FIX_REGULAR) }
    val maternalSum = workers.sumOf { it.groupTotal(ActivityGroup.MOTHER_HEALTH) }
    val childHealthSum = workers.sumOf { it.groupTotal(ActivityGroup.CHILD_HEALTH) }
    val immSum = workers.sumOf { it.groupTotal(ActivityGroup.RI_ACTIVITY) }
    val fpSum = workers.sumOf { it.groupTotal(ActivityGroup.FP_ACTIVITY) }
    val rkskSum = workers.sumOf { it.groupTotal(ActivityGroup.RKSK) }
    val diseaseSum = workers.sumOf {
        it.groupTotal(ActivityGroup.NTEP) +
        it.groupTotal(ActivityGroup.LEPROSY) +
        it.groupTotal(ActivityGroup.MALARIA)
    }
    val otherSum = workers.sumOf { it.groupTotal(ActivityGroup.OTHER) }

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
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Filled.Calculate, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    }
                    Text(
                        text = "Auto Sum Breakdown",
                        style = MaterialTheme.typography.titleLarge,
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Close")
                }
            }

            HorizontalDivider()

            AutoSumCategoryRow("1. Fixed Regular Activity (Fixed ₹2,000)", fixedSum)
            AutoSumCategoryRow("2. Maternal Health (ANC, PNC, JSY, Delivery)", maternalSum)
            AutoSumCategoryRow("3. Child Health (Child Health, HBNC, HBYC)", childHealthSum)
            AutoSumCategoryRow("4. Child Immunization (RI Activity)", immSum)
            AutoSumCategoryRow("5. Family Planning", fpSum)
            AutoSumCategoryRow("6. Adolescent Health (RKSK)", rkskSum)
            AutoSumCategoryRow("7. Communicable Diseases (NTEP/TB, Leprosy, Malaria)", diseaseSum)
            AutoSumCategoryRow("8. Community & Other Activities", otherSum)

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Grand Auto Sum",
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = formatRupees(grandTotal),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = MonoNumeralFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun AutoSumCategoryRow(label: String, amount: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontFamily = DevanagariFontFamily,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = formatRupees(amount),
            style = MaterialTheme.typography.titleSmall,
            fontFamily = MonoNumeralFontFamily,
            fontWeight = FontWeight.SemiBold,
            color = if (amount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
        )
    }
}

