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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.ActivityGroup
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalCyanOnPrimary
import com.example.ui.theme.MedicalCyanPrimary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MedicalNavySurface
import com.example.ui.theme.MedicalSlateCard
import com.example.ui.theme.MonoNumeralFontFamily

@Composable
fun RatesAndSetupTabScreen(
    report: IncentiveReportEntity?,
    onSaveHeader: (IncentiveReportEntity) -> Unit,
    onKeepOnlyFixedAll: () -> Unit,
    onRestoreSample: () -> Unit,
    modifier: Modifier = Modifier,
) {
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

        // Quick Baseline Reset Controls
        item(key = "tab3_quick_resets") {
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
                    Text(
                        text = "Data Reset Controls",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        FilledTonalButton(
                            onClick = onKeepOnlyFixedAll,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MedicalAmberTertiary.copy(alpha = 0.18f),
                                contentColor = MedicalAmberTertiary,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tab3_keep_fix_button"),
                        ) {
                            Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Keep Fix ₹2,000")
                        }
                        FilledTonalButton(
                            onClick = onRestoreSample,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MedicalEmeraldSuccess.copy(alpha = 0.18f),
                                contentColor = MedicalEmeraldSuccess,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("tab3_reset_22_button"),
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset 22 Roster")
                        }
                    }
                }
            }
        }

        // Official NHM 27-Activity Rate Card Reference
        item(key = "tab3_rate_card_title") {
            Text(
                text = "OFFICIAL NHM INCENTIVE RATE CHART (27 ACTIVITIES)",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp),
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
}

@Composable
private fun InlineHeaderSetupCard(
    report: IncentiveReportEntity,
    onSaveHeader: (IncentiveReportEntity) -> Unit,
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
                        )
                        expanded = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MedicalCyanPrimary,
                        contentColor = MedicalCyanOnPrimary,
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
