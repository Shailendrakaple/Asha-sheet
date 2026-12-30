package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.ActivityGroup
import com.example.data.model.IncentiveField
import com.example.ui.components.QuickCellEditDialog
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoNumeralFontFamily

private val PINNED_COL_WIDTH = 148.dp
private val CELL_WIDTH = 66.dp
private val TOTAL_COL_WIDTH = 78.dp

@Composable
fun SheetMatrixScreen(
    report: IncentiveReportEntity?,
    workers: List<AshaWorkerEntity>,
    onUpdateCell: (AshaWorkerEntity, IncentiveField, Int) -> Unit,
    onOpenWorker: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val hScroll = rememberScrollState()
    var editingCell by remember { mutableStateOf<Pair<AshaWorkerEntity, IncentiveField>?>(null) }
    val grandTotal = remember(workers) { workers.sumOf { it.totalIncentive } }
    val fields = IncentiveField.entries
    val borderColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxSize()) {
        // Sheet info strip
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = report?.displayTitle ?: "Monthly Sheet",
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = DevanagariFontFamily,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "Tap any cell to refill  •  Scroll →",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        // 2-tier Sticky Table Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                .border(BorderStroke(0.75.dp, borderColor)),
        ) {
            Box(
                contentAlignment = Alignment.CenterStart,
                modifier = Modifier
                    .width(PINNED_COL_WIDTH)
                    .height(74.dp)
                    .border(BorderStroke(0.5.dp, borderColor))
                    .padding(horizontal = 8.dp),
            ) {
                Text(
                    text = "Sr. / Asha Name",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .horizontalScroll(hScroll),
            ) {
                Column {
                    // Row 1: Category Group Spans
                    Row {
                        ActivityGroup.entries.forEach { group ->
                            val spanWidth = CELL_WIDTH * group.fields.size
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(spanWidth)
                                    .height(26.dp)
                                    .background(Color(group.accentHex).copy(alpha = 0.16f))
                                    .border(BorderStroke(0.5.dp, borderColor))
                                    .padding(horizontal = 4.dp),
                            ) {
                                Text(
                                    text = group.shortTitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(TOTAL_COL_WIDTH)
                                .height(26.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                .border(BorderStroke(0.5.dp, borderColor)),
                        ) {
                            Text(
                                text = "TOTAL",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }

                    // Row 2: Individual Field Labels
                    Row {
                        fields.forEach { field ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(CELL_WIDTH)
                                    .height(48.dp)
                                    .border(BorderStroke(0.5.dp, borderColor))
                                    .padding(horizontal = 3.dp, vertical = 2.dp),
                            ) {
                                Text(
                                    text = field.shortLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        lineHeight = 12.sp,
                                    ),
                                    textAlign = TextAlign.Center,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(TOTAL_COL_WIDTH)
                                .height(48.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                                .border(BorderStroke(0.5.dp, borderColor)),
                        ) {
                            Text(
                                text = "Incentive\n(Rs.)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                ),
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        // Scrollable Data Rows
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("sheet_matrix_list"),
        ) {
            itemsIndexed(workers, key = { _, w -> w.id }) { idx, worker ->
                val rowBg = if (idx % 2 == 0) {
                    MaterialTheme.colorScheme.surface
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(rowBg),
                ) {
                    // Pinned Sr + Name cell
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .width(PINNED_COL_WIDTH)
                            .height(48.dp)
                            .border(BorderStroke(0.5.dp, borderColor))
                            .clickable { onOpenWorker(worker.id) }
                            .padding(horizontal = 6.dp),
                    ) {
                        Text(
                            text = "${worker.serialNo}.",
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = MonoNumeralFontFamily,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.width(22.dp),
                        )
                        Text(
                            text = worker.ashaName,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Scrollable activity cells + row total
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(hScroll),
                    ) {
                        fields.forEach { field ->
                            val value = worker.getValue(field)
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(CELL_WIDTH)
                                    .height(48.dp)
                                    .border(BorderStroke(0.5.dp, borderColor))
                                    .clickable { editingCell = worker to field }
                                    .testTag("cell_${worker.serialNo}_${field.ordinal}"),
                            ) {
                                Text(
                                    text = value.toString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = if (value > 0) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (value > 0) {
                                        MaterialTheme.colorScheme.onSurface
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                    },
                                )
                            }
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(TOTAL_COL_WIDTH)
                                .height(48.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                                .border(BorderStroke(0.5.dp, borderColor)),
                        ) {
                            Text(
                                text = worker.totalIncentive.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = MonoNumeralFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // Column-wise TOTAL row matching PDF layout
            item(key = "sheet_column_totals_row") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                ) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .width(PINNED_COL_WIDTH)
                            .height(44.dp)
                            .border(BorderStroke(0.75.dp, borderColor))
                            .padding(horizontal = 8.dp),
                    ) {
                        Text(
                            text = "TOTAL",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }

                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(hScroll),
                    ) {
                        fields.forEach { field ->
                            val colSum = workers.sumOf { it.getValue(field) }
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .width(CELL_WIDTH)
                                    .height(44.dp)
                                    .border(BorderStroke(0.75.dp, borderColor)),
                            ) {
                                Text(
                                    text = colSum.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .width(TOTAL_COL_WIDTH)
                                .height(44.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                .border(BorderStroke(0.75.dp, borderColor)),
                        ) {
                            Text(
                                text = grandTotal.toString(),
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = MonoNumeralFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        // Sticky Grand Total Footer Bar
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.primary)
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "TOTAL (${workers.size} ASHA Workers)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = formatRupees(grandTotal),
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = MonoNumeralFontFamily,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.testTag("matrix_grand_total"),
                )
            }
        }
    }

    editingCell?.let { (worker, field) ->
        QuickCellEditDialog(
            workerName = worker.ashaName,
            field = field,
            currentValue = worker.getValue(field),
            onDismiss = { editingCell = null },
            onSave = { newVal ->
                onUpdateCell(worker, field, newVal)
                editingCell = null
            },
        )
    }
}
