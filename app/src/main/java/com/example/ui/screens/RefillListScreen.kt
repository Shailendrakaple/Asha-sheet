package com.example.ui.screens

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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.ActivityGroup
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalCyanOnPrimary
import com.example.ui.theme.MedicalCyanPrimary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MedicalNavySurface
import com.example.ui.theme.MedicalSlateCard
import com.example.ui.theme.MonoNumeralFontFamily

@Composable
fun RefillListScreen(
    report: IncentiveReportEntity?,
    workers: List<AshaWorkerEntity>,
    selectedWorkerId: Long?,
    searchQuery: String,
    isExporting: Boolean,
    onSearchChange: (String) -> Unit,
    onSelectWorker: (Long) -> Unit,
    onStartWizard: () -> Unit,
    onKeepOnlyFixedClick: () -> Unit,
    onOpenReportSwitcher: () -> Unit,
    onOpenBulkTools: () -> Unit,
    onAddWorkerClick: () -> Unit,
    onDownloadPdfClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val filteredWorkers = remember(workers, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) workers
        else workers.filter {
            it.ashaName.contains(q, ignoreCase = true) ||
                it.serialNo.toString() == q
        }
    }
    val grandTotal = remember(workers) { workers.sumOf { it.totalIncentive } }
    val avgIncentive = remember(workers, grandTotal) {
        if (workers.isEmpty()) 0 else grandTotal / workers.size
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "hero_summary") {
            MedicalSlateHeroCard(
                report = report,
                workerCount = workers.size,
                grandTotal = grandTotal,
                avgIncentive = avgIncentive,
                isExporting = isExporting,
                onSwitchReport = onOpenReportSwitcher,
                onStartWizard = onStartWizard,
                onDownloadPdf = onDownloadPdfClick,
            )
        }

        item(key = "search_and_tools") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text(stringResource(R.string.search_workers_hint)) },
                    leadingIcon = {
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = MedicalCyanPrimary,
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
                        focusedContainerColor = MedicalNavySurface,
                        unfocusedContainerColor = MedicalNavySurface,
                        focusedBorderColor = MedicalCyanPrimary,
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
                            containerColor = MedicalCyanPrimary.copy(alpha = 0.2f),
                            contentColor = MedicalCyanPrimary,
                        ),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(48.dp)
                            .testTag("start_wizard_shortcut_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Guided Wizard", fontWeight = FontWeight.Bold)
                    }

                    FilledTonalButton(
                        onClick = onOpenBulkTools,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MedicalSlateCard,
                            contentColor = Color.White,
                        ),
                        modifier = Modifier
                            .weight(0.95f)
                            .height(48.dp)
                            .testTag("quick_refill_tools_button"),
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.action_bulk_tools))
                    }

                    FilledTonalButton(
                        onClick = onAddWorkerClick,
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MedicalEmeraldSuccess.copy(alpha = 0.2f),
                            contentColor = MedicalEmeraldSuccess,
                        ),
                        modifier = Modifier
                            .weight(0.85f)
                            .height(48.dp)
                            .testTag("add_worker_inline_button"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add")
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onKeepOnlyFixedClick)
                        .testTag("quick_clear_keep_fixed_strip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.RestartAlt,
                                contentDescription = null,
                                tint = MedicalCyanPrimary,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Clear All Activities • Keep Only Fix Data (₹2,000)",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White,
                            )
                        }
                        Text(
                            text = "Reset All",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MedicalCyanPrimary,
                        )
                    }
                }
            }
        }

        item(key = "section_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "ASHA ROSTER (${filteredWorkers.size})",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Tap to open wizard",
                    style = MaterialTheme.typography.labelSmall,
                    color = MedicalCyanPrimary,
                )
            }
        }

        if (filteredWorkers.isEmpty()) {
            item(key = "empty_state") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MedicalSlateCard,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (searchQuery.isNotBlank()) "No matching ASHA worker found" else "No ASHA workers in this sheet",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                        )
                        Text(
                            text = "Tap 'Add' above to add a new worker to this monthly report.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(filteredWorkers, key = { it.id }) { worker ->
                MedicalAshaWorkerCard(
                    worker = worker,
                    isSelected = worker.id == selectedWorkerId,
                    onClick = { onSelectWorker(worker.id) },
                )
            }
        }
    }
}

@Composable
private fun MedicalSlateHeroCard(
    report: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    avgIncentive: Int,
    isExporting: Boolean,
    onSwitchReport: () -> Unit,
    onStartWizard: () -> Unit,
    onDownloadPdf: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF0F172A),
                        Color(0xFF1E293B),
                        Color(0xFF0F1E36),
                    ),
                ),
            )
            .drawBehind {
                // Subtle high-contrast tech ledger lines
                val lineColor = MedicalCyanPrimary.copy(alpha = 0.05f)
                val step = 32.dp.toPx()
                var x = step
                while (x < size.width) {
                    drawLine(lineColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                drawCircle(
                    color = MedicalCyanPrimary.copy(alpha = 0.12f),
                    radius = size.height * 0.7f,
                    center = Offset(size.width * 0.95f, size.height * 0.15f),
                )
            }
            .padding(18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.08f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable(onClick = onSwitchReport)
                        .testTag("switch_report_chip"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = report?.displayTitle ?: "Loading…",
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

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MedicalEmeraldSuccess.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MedicalEmeraldSuccess.copy(alpha = 0.4f)),
                ) {
                    Text(
                        text = "A4 Landscape",
                        style = MaterialTheme.typography.labelSmall,
                        color = MedicalEmeraldSuccess,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "TOTAL MONTHLY INCENTIVE DISBURSED",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = formatRupees(grandTotal),
                    style = MaterialTheme.typography.displaySmall,
                    color = MedicalCyanPrimary,
                    modifier = Modifier.testTag("grand_total_text"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroStatPill(
                    label = "ASHA Workers",
                    value = workerCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                HeroStatPill(
                    label = "Avg / Worker",
                    value = formatRupees(avgIncentive),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = onDownloadPdf,
                    enabled = !isExporting && report != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MedicalCyanPrimary,
                        contentColor = MedicalCyanOnPrimary,
                    ),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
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
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = stringResource(R.string.cd_download_pdf),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "PDF",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroStatPill(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.White.copy(alpha = 0.06f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = MonoNumeralFontFamily,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun MedicalAshaWorkerCard(
    worker: AshaWorkerEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val fixedSum = worker.groupTotal(ActivityGroup.FIX_REGULAR)
    val variableSum = worker.totalIncentive - fixedSum

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) MedicalSlateCard else MedicalSlateCard.copy(alpha = 0.85f),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) MedicalCyanPrimary else MaterialTheme.colorScheme.outline,
        ),
        tonalElevation = if (isSelected) 3.dp else 0.dp,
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
                    .background(MedicalCyanPrimary.copy(alpha = 0.16f)),
            ) {
                Text(
                    text = worker.serialNo.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoNumeralFontFamily,
                    color = MedicalCyanPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = worker.ashaName,
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = DevanagariFontFamily,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (fixedSum >= 2000) MedicalEmeraldSuccess.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceVariant,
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
                        color = MedicalAmberTertiary.copy(alpha = 0.18f),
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
                    color = MedicalCyanPrimary,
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
