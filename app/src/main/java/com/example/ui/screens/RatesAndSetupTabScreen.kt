package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CustomWorkEntity
import com.example.data.local.DefaultReportSeed
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.ActivityGroup
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

@Composable
fun RatesAndSetupTabScreen(
    report: IncentiveReportEntity?,
    customWorks: List<CustomWorkEntity> = emptyList(),
    onAddCustomWork: (name: String, rate: Int, category: String, unitLabel: String) -> Unit = { _, _, _, _ -> },
    onUpdateCustomWork: (CustomWorkEntity) -> Unit = {},
    onDeleteCustomWork: (Long) -> Unit = {},
    onResetCustomWorks: () -> Unit = {},
    onSaveHeader: (IncentiveReportEntity, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showAddWorkDialog by remember { mutableStateOf(false) }
    var workToEdit by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var workToDelete by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var showResetWorksConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 36.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Inline Report Header & Signatures Form
        if (report != null) {
            item(key = "tab3_header_setup_${report.id}") {
                InlineHeaderSetupCard(
                    report = report,
                    onSaveHeader = onSaveHeader,
                )
            }
        }

        // Custom Works & Rates Management Section
        item(key = "tab3_custom_works_header") {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "WORKS & RATES",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "${customWorks.size} Configured Works — Add, change rate/name or remove",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { showAddWorkDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .heightIn(min = 48.dp)
                                .testTag("tab3_add_work_button"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Work & Rate", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedButton(
                            onClick = { showResetWorksConfirm = true },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .heightIn(min = 48.dp)
                                .testTag("tab3_reset_works_button"),
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Reset List", fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        if (customWorks.isEmpty()) {
            item(key = "tab3_custom_works_empty") {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "No works configured yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Tap 'Add Work & Rate' above to add a work item and rupee rate.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        } else {
            items(customWorks, key = { "custom_work_${it.id}" }) { work ->
                RatesCustomWorkCard(
                    work = work,
                    onEdit = { workToEdit = work },
                    onRemove = { workToDelete = work },
                )
            }
        }

        // Official NHM 27-Activity Rate Card Reference
        item(key = "tab3_rate_card_title") {
            Text(
                text = "OFFICIAL NHM INCENTIVE RATE CHART (27 ACTIVITIES)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        items(ActivityGroup.entries, key = { it.name }) { group ->
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(width = 4.dp, height = 16.dp)
                                .background(Color(group.accentHex), RoundedCornerShape(2.dp)),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = group.pdfHeader,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                    group.fields.forEach { field ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = field.shortLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (field.isFixedRegular) {
                                    MedicalEmeraldSuccess.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                },
                            ) {
                                Text(
                                    text = field.rateLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoNumeralFontFamily,
                                    color = if (field.isFixedRegular) MedicalEmeraldSuccess else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddWorkDialog) {
        RatesAddEditWorkDialog(
            work = null,
            onDismiss = { showAddWorkDialog = false },
            onSave = { name, rate, category, unitLabel ->
                showAddWorkDialog = false
                onAddCustomWork(name, rate, category, unitLabel)
            },
        )
    }

    workToEdit?.let { work ->
        RatesAddEditWorkDialog(
            work = work,
            onDismiss = { workToEdit = null },
            onSave = { name, rate, category, unitLabel ->
                val updated = work.copy(
                    name = name,
                    rate = rate,
                    category = category,
                    unitLabel = unitLabel,
                )
                workToEdit = null
                onUpdateCustomWork(updated)
            },
        )
    }

    workToDelete?.let { work ->
        AlertDialog(
            onDismissRequest = { workToDelete = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text("Remove Work?", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                }
            },
            text = {
                Text(
                    text = "Are you sure you want to remove '${work.name}' (Rate: ${formatRupees(work.rate)})?",
                    style = MaterialTheme.typography.bodyMedium,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val id = work.id
                        workToDelete = null
                        onDeleteCustomWork(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("tab3_confirm_remove_work_btn"),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { workToDelete = null }) { Text("Cancel") }
            },
        )
    }

    if (showResetWorksConfirm) {
        AlertDialog(
            onDismissRequest = { showResetWorksConfirm = false },
            title = { Text("Restore Default Works List?") },
            text = { Text("This will restore the standard list of official incentive works and rates.") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetWorksConfirm = false
                        onResetCustomWorks()
                    },
                ) {
                    Text("Restore Defaults")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetWorksConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun RatesCustomWorkCard(
    work: CustomWorkEntity,
    onEdit: () -> Unit,
    onRemove: () -> Unit,
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tab3_work_card_${work.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                ) {
                    Text(
                        text = work.category,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = DevanagariFontFamily,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = formatRupees(work.rate),
                        style = MaterialTheme.typography.titleMedium,
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = work.unitLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp,
                    )
                }
            }

            Text(
                text = work.name,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = DevanagariFontFamily,
                    fontWeight = FontWeight.SemiBold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledTonalButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("tab3_btn_edit_work_${work.id}"),
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Change Rate & Name", style = MaterialTheme.typography.labelMedium)
                }

                OutlinedButton(
                    onClick = onRemove,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .testTag("tab3_btn_remove_work_${work.id}"),
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Remove", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
private fun RatesAddEditWorkDialog(
    work: CustomWorkEntity?,
    onDismiss: () -> Unit,
    onSave: (name: String, rate: Int, category: String, unitLabel: String) -> Unit,
) {
    val isEdit = work != null
    var name by remember(work?.id) { mutableStateOf(work?.name ?: "") }
    var rateStr by remember(work?.id) { mutableStateOf(work?.rate?.toString() ?: "") }
    var category by remember(work?.id) { mutableStateOf(work?.category ?: "General") }
    var unitLabel by remember(work?.id) { mutableStateOf(work?.unitLabel ?: "Per Activity") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (isEdit) Icons.Filled.Edit else Icons.Filled.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Text(
                    text = if (isEdit) "Change Work & Rate" else "Add New Work & Rate",
                    fontWeight = FontWeight.Bold,
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Work / Activity Name") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
                    singleLine = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tab3_input_work_name"),
                )

                OutlinedTextField(
                    value = rateStr,
                    onValueChange = { rateStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Rate in ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tab3_input_work_rate"),
                )

                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category / Group") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tab3_input_work_category"),
                )

                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("Unit (e.g. Per Activity, Per Month)") },
                    textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tab3_input_work_unit"),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rate = rateStr.toIntOrNull() ?: 0
                    if (name.isNotBlank()) {
                        onSave(name.trim(), rate, category.trim(), unitLabel.trim())
                    }
                },
                enabled = name.isNotBlank() && rateStr.isNotBlank(),
                modifier = Modifier.testTag("tab3_save_work_btn"),
            ) {
                Text(if (isEdit) "Save Changes" else "Add Work")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun InlineHeaderSetupCard(
    report: IncentiveReportEntity,
    onSaveHeader: (IncentiveReportEntity, Boolean) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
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

    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = !expanded },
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
                    Column {
                        Text(
                            text = "PHC Header & Signatures",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = report.displayTitle,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = DevanagariFontFamily,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                Text(
                    text = if (expanded) "Collapse" else "Edit",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (expanded) {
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
                    value = phcName,
                    onValueChange = { phcName = it },
                    label = { Text(stringResource(R.string.phc_name_label)) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthName,
                        onValueChange = { monthName = it },
                        label = { Text(stringResource(R.string.month_label)) },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        modifier = Modifier.weight(1.2f),
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text(stringResource(R.string.year_label)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        modifier = Modifier.weight(0.8f),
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
                OutlinedTextField(
                    value = orgTitle,
                    onValueChange = { orgTitle = it },
                    label = { Text(stringResource(R.string.org_title_label)) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = schemeTitle,
                    onValueChange = { schemeTitle = it },
                    label = { Text(stringResource(R.string.scheme_title_label)) },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = leftTitle,
                        onValueChange = { leftTitle = it },
                        label = { Text(stringResource(R.string.left_signatory_label)) },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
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
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily, color = MaterialTheme.colorScheme.onSurface),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        modifier = Modifier.weight(1f),
                    )
                }
                Button(
                    onClick = {
                        onSaveHeader(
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
                        expanded = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("tab3_save_header_button"),
                ) {
                    Text("Save Header Changes", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
