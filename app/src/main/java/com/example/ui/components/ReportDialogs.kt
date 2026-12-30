package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DefaultReportSeed
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.CloneReportMode
import com.example.data.model.IncentiveField
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoNumeralFontFamily

@Composable
fun AddWorkerDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, applyFixed: Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var applyFixed by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.Add, contentDescription = null) },
        title = { Text("Add ASHA Worker", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ASHA Worker Name") },
                    placeholder = { Text("e.g. Suman Prakash Jadhav") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("add_worker_name_input"),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { applyFixed = !applyFixed }
                        .padding(vertical = 4.dp),
                ) {
                    Checkbox(
                        checked = applyFixed,
                        onCheckedChange = { applyFixed = it },
                    )
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Pre-fill Standard Monthly Fixed",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Fixed ₹2,000 + IFA ₹150 + Kishor ₹50 + Flexipool ₹150",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name.trim(), applyFixed) },
                enabled = name.isNotBlank(),
                modifier = Modifier.testTag("confirm_add_worker_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
fun NewMonthReportDialog(
    currentReport: IncentiveReportEntity,
    onDismiss: () -> Unit,
    onCreate: (month: String, year: String, phc: String, mode: CloneReportMode) -> Unit,
) {
    val currentIdx = DefaultReportSeed.months.indexOf(currentReport.monthName)
    val suggestedMonth = if (currentIdx >= 0) {
        DefaultReportSeed.months[(currentIdx + 1) % DefaultReportSeed.months.size]
    } else {
        "November"
    }
    var monthName by remember { mutableStateOf(suggestedMonth) }
    var year by remember { mutableStateOf(currentReport.year) }
    var phcName by remember { mutableStateOf(currentReport.phcName) }
    var mode by remember { mutableStateOf(CloneReportMode.KEEP_FIXED_ONLY) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
        title = { Text("Create New Month Sheet", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Quick select month:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DefaultReportSeed.months.forEach { m ->
                        FilterChip(
                            selected = monthName == m,
                            onClick = { monthName = m },
                            label = {
                                Text(
                                    text = m,
                                    fontFamily = DevanagariFontFamily,
                                )
                            },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthName,
                        onValueChange = { monthName = it },
                        label = { Text("Month") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("new_month_input"),
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Year") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("new_year_input"),
                    )
                }
                OutlinedTextField(
                    value = phcName,
                    onValueChange = { phcName = it },
                    label = { Text("PHC Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                HorizontalDivider()
                Text(
                    text = "How should the 22+ worker rows be initialized?",
                    style = MaterialTheme.typography.labelLarge,
                )
                CloneOptionRow(
                    selected = mode == CloneReportMode.KEEP_FIXED_ONLY,
                    title = "Keep Fixed Amounts, Zero Variables",
                    subtitle = "Recommended for monthly refill (keeps ₹2,000 fixed + Flexipool)",
                    onClick = { mode = CloneReportMode.KEEP_FIXED_ONLY },
                )
                CloneOptionRow(
                    selected = mode == CloneReportMode.COPY_ALL_VALUES,
                    title = "Copy All Previous Values",
                    subtitle = "Duplicate every number from ${currentReport.monthName} and edit differences",
                    onClick = { mode = CloneReportMode.COPY_ALL_VALUES },
                )
                CloneOptionRow(
                    selected = mode == CloneReportMode.START_ALL_ZERO,
                    title = "Keep Worker Names Only (All 0)",
                    subtitle = "Start completely blank for every column",
                    onClick = { mode = CloneReportMode.START_ALL_ZERO },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onCreate(monthName, year, phcName, mode) },
                enabled = monthName.isNotBlank() && year.isNotBlank(),
                modifier = Modifier.testTag("confirm_new_month_button"),
            ) {
                Text("Create Sheet")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@Composable
private fun CloneOptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(6.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ChangeMonthYearDialog(
    reportLabel: String,
    currentMonth: String,
    currentYear: String,
    defaultApplyToAllReports: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (month: String, year: String, applyToAllReports: Boolean) -> Unit,
    onOpenSavedSheets: (() -> Unit)? = null,
) {
    var monthName by remember(currentMonth) { mutableStateOf(currentMonth) }
    var year by remember(currentYear) { mutableStateOf(currentYear) }
    var applyToAll by remember { mutableStateOf(defaultApplyToAllReports) }
    val years = remember { listOf("2024", "2025", "2026", "2027", "2028") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Filled.CalendarMonth, contentDescription = null) },
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Change Month & Year", style = MaterialTheme.typography.titleLarge)
                if (reportLabel.isNotBlank()) {
                    Text(
                        text = reportLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = "Select Month:",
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
                            label = {
                                Text(
                                    text = m,
                                    fontFamily = DevanagariFontFamily,
                                )
                            },
                        )
                    }
                }
                Text(
                    text = "Select Year:",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    years.forEach { y ->
                        FilterChip(
                            selected = year == y,
                            onClick = { year = y },
                            label = {
                                Text(
                                    text = y,
                                    fontFamily = MonoNumeralFontFamily,
                                )
                            },
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthName,
                        onValueChange = { monthName = it },
                        label = { Text("Month") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1.3f)
                            .testTag("change_month_input"),
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Year") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("change_year_input"),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { applyToAll = !applyToAll }
                        .testTag("change_month_sync_all_row"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp),
                        ) {
                            Text(
                                text = "Apply to all 3 reports",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = "Updates Monthly, Extra Money & Headwise together",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Switch(
                            checked = applyToAll,
                            onCheckedChange = { applyToAll = it },
                            modifier = Modifier.testTag("change_month_sync_all_switch"),
                        )
                    }
                }

                if (onOpenSavedSheets != null) {
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            onOpenSavedSheets()
                        },
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Switch or Create Saved Sheet")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(monthName.trim(), year.trim(), applyToAll) },
                enabled = monthName.isNotBlank() && year.isNotBlank(),
                modifier = Modifier.testTag("confirm_change_month_button"),
            ) {
                Text("Update Month")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportSwitcherSheet(
    reports: List<IncentiveReportEntity>,
    activeReportId: Long?,
    onDismiss: () -> Unit,
    onSelectReport: (Long) -> Unit,
    onDeleteReport: (Long) -> Unit,
    onCreateNewMonth: () -> Unit,
    onEditCurrentMonth: (() -> Unit)? = null,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Saved Monthly Sheets",
                    style = MaterialTheme.typography.titleLarge,
                )
                Button(
                    onClick = {
                        onDismiss()
                        onCreateNewMonth()
                    },
                    modifier = Modifier.testTag("sheet_new_month_button"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Month")
                }
            }
            if (onEditCurrentMonth != null) {
                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onEditCurrentMonth()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sheet_edit_current_month_button"),
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Change Current Month & Year")
                }
            }
            reports.forEach { report ->
                val isSelected = report.id == activeReportId
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.outlineVariant
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onSelectReport(report.id)
                            onDismiss()
                        },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (isSelected) Icons.Filled.Check else Icons.Filled.Description,
                            contentDescription = null,
                            tint = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = report.displayTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = DevanagariFontFamily,
                            )
                            Text(
                                text = report.schemeTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontFamily = DevanagariFontFamily,
                            )
                        }
                        if (reports.size > 1) {
                            IconButton(onClick = { onDeleteReport(report.id) }) {
                                Icon(
                                    imageVector = Icons.Filled.DeleteOutline,
                                    contentDescription = "Delete monthly sheet",
                                    tint = MaterialTheme.colorScheme.error,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BulkRefillSheet(
    onDismiss: () -> Unit,
    onApplyStandardFixedAll: () -> Unit,
    onResetVariablesZero: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Bulk Actions",
                style = MaterialTheme.typography.titleLarge,
            )
            Text(
                text = "Update all ASHA workers in this sheet at once.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(4.dp))
            BulkToolCard(
                icon = Icons.Filled.AutoFixHigh,
                title = "Apply Fixed ₹2,000 to All",
                subtitle = "Sets Record Keeping (1500), PHC (150), VHND (200), VHNC (150) and clears variable activities to ₹0.",
                onClick = {
                    onApplyStandardFixedAll()
                    onDismiss()
                },
                testTag = "bulk_apply_fixed_button",
            )
            BulkToolCard(
                icon = Icons.Filled.RestartAlt,
                title = "Clear All Variable Activities to ₹0",
                subtitle = "Zeroes Immunization, Child, Mother, FP, NTEP, Malaria & Vardhini activities.",
                onClick = {
                    onResetVariablesZero()
                    onDismiss()
                },
                testTag = "bulk_reset_variables_button",
            )
        }
    }
}

@Composable
private fun BulkToolCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(44.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
fun QuickCellEditDialog(
    workerName: String,
    field: IncentiveField,
    currentValue: Int,
    onDismiss: () -> Unit,
    onSave: (Int) -> Unit,
) {
    var textValue by remember { mutableStateOf(currentValue.toString()) }
    val numericValue = textValue.toIntOrNull() ?: 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = field.shortLabel,
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "$workerName  •  ${field.rateLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontFamily = DevanagariFontFamily,
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val next = (numericValue - field.rateStep).coerceAtLeast(0)
                            textValue = next.toString()
                        },
                        modifier = Modifier.height(52.dp),
                    ) {
                        Text("-${field.rateStep}", fontFamily = MonoNumeralFontFamily)
                    }
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { raw ->
                            val clean = raw.filter { it.isDigit() }.take(5)
                            textValue = clean
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        textStyle = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = MonoNumeralFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("cell_edit_input"),
                    )
                    OutlinedButton(
                        onClick = {
                            val next = (numericValue + field.rateStep).coerceAtMost(99999)
                            textValue = next.toString()
                        },
                        modifier = Modifier.height(52.dp),
                    ) {
                        Text("+${field.rateStep}", fontFamily = MonoNumeralFontFamily)
                    }
                }
                val presets = remember(field) {
                    listOf(0, field.rateStep, field.rateStep * 2, field.rateStep * 3).distinct()
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = numericValue == preset,
                            onClick = { textValue = preset.toString() },
                            label = { Text("₹$preset", fontFamily = MonoNumeralFontFamily) },
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(numericValue) },
                modifier = Modifier.testTag("cell_edit_save_button"),
            ) {
                Text(stringResource(R.string.action_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        },
    )
}
