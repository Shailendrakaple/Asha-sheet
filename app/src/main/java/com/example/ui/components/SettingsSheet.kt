package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.IncentiveReportEntity
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalCyanOnPrimary
import com.example.ui.theme.MedicalCyanPrimary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MedicalNavySurface
import com.example.ui.theme.MedicalSlateCard
import com.example.ui.theme.MonoNumeralFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    activeReport: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    currentThemeMode: AppThemeMode,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onDismiss: () -> Unit,
    onSaveHeader: (IncentiveReportEntity) -> Unit,
    onKeepOnlyFixedAll: () -> Unit,
    onClearAllZero: () -> Unit,
    onRestoreSample: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showEditHeaderDialog by remember { mutableStateOf(false) }
    var confirmResetAction by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        modifier = Modifier.size(38.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "Settings & Configuration",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Section 0: Appearance & Theme
            SettingsSectionHeader(title = "APPEARANCE & THEME")
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = when (currentThemeMode) {
                                        AppThemeMode.DARK -> Icons.Filled.DarkMode
                                        AppThemeMode.LIGHT -> Icons.Filled.LightMode
                                        AppThemeMode.SYSTEM -> Icons.Filled.Palette
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Theme: ${currentThemeMode.title}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = currentThemeMode.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    // SingleChoiceSegmentedButtonRow for 1-tap switching between Dark, Light, System
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_theme_segmented_row"),
                    ) {
                        AppThemeMode.entries.forEachIndexed { index, mode ->
                            val isSelected = currentThemeMode == mode
                            SegmentedButton(
                                shape = SegmentedButtonDefaults.itemShape(index = index, count = AppThemeMode.entries.size),
                                onClick = { onThemeModeChange(mode) },
                                selected = isSelected,
                                modifier = Modifier.testTag("theme_button_${mode.name.lowercase()}"),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = MaterialTheme.colorScheme.primary,
                                    activeContentColor = MaterialTheme.colorScheme.onPrimary,
                                    inactiveContainerColor = MaterialTheme.colorScheme.surface,
                                    inactiveContentColor = MaterialTheme.colorScheme.onSurface,
                                ),
                                icon = {
                                    SegmentedButtonDefaults.Icon(active = isSelected) {
                                        Icon(
                                            imageVector = when (mode) {
                                                AppThemeMode.DARK -> Icons.Filled.DarkMode
                                                AppThemeMode.LIGHT -> Icons.Filled.LightMode
                                                AppThemeMode.SYSTEM -> Icons.Filled.Palette
                                            },
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                },
                            ) {
                                Text(
                                    text = mode.title,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }

            // Section 1: Active Sheet & Header Info
            SettingsSectionHeader(title = "ACTIVE REPORT & PHC HEADER")
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeReport?.displayTitle ?: "Monthly Sheet",
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = DevanagariFontFamily,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "$workerCount ASHA workers  •  Total ${formatRupees(grandTotal)}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = MonoNumeralFontFamily,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        FilledTonalButton(
                            onClick = { showEditHeaderDialog = true },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                                contentColor = MaterialTheme.colorScheme.primary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("settings_edit_header_button"),
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit")
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

                    Text(
                        text = "Scheme: ${activeReport?.schemeTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = DevanagariFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Signatories: ${activeReport?.leftSignatoryTitle} & ${activeReport?.rightSignatoryTitle}",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = DevanagariFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Section 2: Data & Baseline Controls
            SettingsSectionHeader(title = "DATA RESET & BASELINE ACTIONS")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                SettingsActionCard(
                    icon = Icons.Filled.RestartAlt,
                    title = "Keep Only Fix Data (₹2,000 / Worker)",
                    subtitle = "Sets Record Keeping (1500), Meeting (150), VHND (200), VHNC (150) and zeroes variable activities.",
                    accentColor = MedicalCyanPrimary,
                    onClick = {
                        onKeepOnlyFixedAll()
                        onDismiss()
                    },
                    testTag = "settings_keep_fixed_only_button",
                )
                SettingsActionCard(
                    icon = Icons.Filled.DeleteSweep,
                    title = "Clear All Variable Activities to 0",
                    subtitle = "Zeroes all immunization, maternal, FP, and disease control activities.",
                    accentColor = Color(0xFFF59E0B),
                    onClick = {
                        onClearAllZero()
                        onDismiss()
                    },
                    testTag = "settings_clear_variables_button",
                )
                SettingsActionCard(
                    icon = Icons.Filled.Restore,
                    title = "Reset All 22 Workers to Fix Data Only",
                    subtitle = "Re-seeds initial 22 Shendurwada PHC workers with only ₹2,000 fixed each (₹44,000).",
                    accentColor = MedicalEmeraldSuccess,
                    onClick = { confirmResetAction = "restore_seed" },
                    testTag = "settings_restore_seed_button",
                )
            }

            // Section 3: PDF Format & Export Info
            SettingsSectionHeader(title = "PDF EXPORT SPECIFICATION")
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Page Format: ISO A4 Landscape & Portrait",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Text(
                        text = "File Destination: Downloads/AshaSheet/",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = MonoNumeralFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Typography: Noto Sans Devanagari (Marathi) + JetBrains Mono (Numerals)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Section 4: App Information
            SettingsSectionHeader(title = "ABOUT APPLICATION")
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "ASHA Reports  •  Version 1.0",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Monthly Public Health ASHA Worker Incentive Ledger & PDF Generator",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showEditHeaderDialog && activeReport != null) {
        EditHeaderDialog(
            report = activeReport,
            onDismiss = { showEditHeaderDialog = false },
            onSave = { updated ->
                onSaveHeader(updated)
                showEditHeaderDialog = false
            },
        )
    }

    if (confirmResetAction == "restore_seed") {
        AlertDialog(
            onDismissRequest = { confirmResetAction = null },
            title = { Text("Reset All 22 Workers?") },
            text = {
                Text("This will reset all 22 ASHA workers in this sheet to the clean fixed baseline of ₹2,000 each (Total ₹44,000).")
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmResetAction = null
                        onRestoreSample()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MedicalCyanPrimary,
                        contentColor = MedicalCyanOnPrimary,
                    ),
                ) {
                    Text("Confirm Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmResetAction = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 4.dp),
    )
}

@Composable
private fun SettingsActionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.16f),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                )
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
private fun EditHeaderDialog(
    report: IncentiveReportEntity,
    onDismiss: () -> Unit,
    onSave: (IncentiveReportEntity) -> Unit,
) {
    var orgTitle by remember(report.id) { mutableStateOf(report.organizationTitle) }
    var schemeTitle by remember(report.id) { mutableStateOf(report.schemeTitle) }
    var phcName by remember(report.id) { mutableStateOf(report.phcName) }
    var monthName by remember(report.id) { mutableStateOf(report.monthName) }
    var year by remember(report.id) { mutableStateOf(report.year) }
    var leftTitle by remember(report.id) { mutableStateOf(report.leftSignatoryTitle) }
    var leftPlace by remember(report.id) { mutableStateOf(report.leftSignatoryPlace) }
    var rightTitle by remember(report.id) { mutableStateOf(report.rightSignatoryTitle) }
    var rightPlace by remember(report.id) { mutableStateOf(report.rightSignatoryPlace) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Report Header & Signatures",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = phcName,
                    onValueChange = { phcName = it },
                    label = { Text("PHC Name (प्रा. आ. केंद्र)") },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily),
                    modifier = Modifier.fillMaxWidth().testTag("settings_input_phc"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthName,
                        onValueChange = { monthName = it },
                        label = { Text("Month (महिना)") },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily),
                        modifier = Modifier.weight(1.2f).testTag("settings_input_month"),
                    )
                    OutlinedTextField(
                        value = year,
                        onValueChange = { year = it.filter { ch -> ch.isDigit() }.take(4) },
                        label = { Text("Year") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.8f).testTag("settings_input_year"),
                    )
                }
                OutlinedTextField(
                    value = orgTitle,
                    onValueChange = { orgTitle = it },
                    label = { Text("Organization Title") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = schemeTitle,
                    onValueChange = { schemeTitle = it },
                    label = { Text("Scheme & FY Title") },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
                    modifier = Modifier.fillMaxWidth(),
                )
                HorizontalDivider()
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = leftTitle,
                        onValueChange = { leftTitle = it },
                        label = { Text("Left Signatory Title") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = rightTitle,
                        onValueChange = { rightTitle = it },
                        label = { Text("Right Signatory Title") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
        confirmButton = {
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
                    )
                },
                modifier = Modifier.testTag("settings_save_header_confirm"),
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
