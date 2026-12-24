package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.CustomWorkEntity
import com.example.data.local.IncentiveReportEntity
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

private enum class SheetModalType {
    NONE,
    ACCOUNT,
    NOTIFICATION,
    MANAGE_WORKERS,
    CUSTOM_ENTRIES,
    DISPLAY_THEME,
    DATA_BACKUP,
    HELP_SUPPORT,
    LOGOUT,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    activeReport: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    customWorks: List<CustomWorkEntity> = emptyList(),
    onDismiss: () -> Unit,
    onSaveHeader: (IncentiveReportEntity) -> Unit,
    onKeepOnlyFixedAll: () -> Unit,
    onClearAllZero: () -> Unit,
    onRestoreSample: () -> Unit,
    onZeroAllDataAcrossReports: (() -> Unit)? = null,
    onAddCustomWork: (name: String, rate: Int, category: String, unitLabel: String) -> Unit = { _, _, _, _ -> },
    onUpdateCustomWork: (CustomWorkEntity) -> Unit = {},
    onDeleteCustomWork: (Long) -> Unit = {},
    onResetCustomWorks: () -> Unit = {},
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var activeModal by remember { mutableStateOf(SheetModalType.NONE) }
    var dailyReminderEnabled by remember { mutableStateOf(true) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF1F5F9),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 32.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header Row: Title & Close
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = JakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        letterSpacing = (-0.5).sp,
                    ),
                    color = Color(0xFF0F172A),
                )
                IconButton(onClick = onDismiss, modifier = Modifier.testTag("settings_close_btn")) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = Color(0xFF0F172A),
                    )
                }
            }

            // Reference Image Central Card
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 1. Account
                    SheetRowItem(
                        icon = Icons.Outlined.AccountCircle,
                        title = "Account",
                        subtitle = "PHC ${activeReport?.phcName ?: "Shendurwada"} (Verified)",
                        onClick = { activeModal = SheetModalType.ACCOUNT },
                        testTag = "sheet_row_account",
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // 2. Notification
                    SheetRowItem(
                        icon = Icons.Outlined.Notifications,
                        title = "Notification",
                        subtitle = if (dailyReminderEnabled) "Daily 10:00 AM pending report reminders" else "Reminders paused",
                        onClick = { activeModal = SheetModalType.NOTIFICATION },
                        testTag = "sheet_row_notification",
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // 3. Manage Workers
                    SheetRowItem(
                        icon = Icons.Outlined.Group,
                        title = "Manage Workers",
                        subtitle = "Add, edit & view history ($workerCount Workers)",
                        onClick = { activeModal = SheetModalType.MANAGE_WORKERS },
                        testTag = "sheet_row_manage_workers",
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // 4. Works & Rates
                    SheetRowItem(
                        icon = Icons.AutoMirrored.Outlined.Assignment,
                        title = "Works & Rates",
                        subtitle = "Add, edit & remove works & rates (${customWorks.size} Configured)",
                        onClick = { activeModal = SheetModalType.CUSTOM_ENTRIES },
                        testTag = "sheet_row_custom_entries",
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // 5. Display & Theme
                    SheetRowItem(
                        icon = Icons.Outlined.Tv,
                        title = "Display & Theme",
                        subtitle = "Theme mode (Light)",
                        onClick = { activeModal = SheetModalType.DISPLAY_THEME },
                        testTag = "sheet_row_display_theme",
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // 6. Data Backup & Restore
                    SheetRowItem(
                        icon = Icons.Outlined.Storage,
                        title = "Data Backup & Restore",
                        subtitle = "Zero all bars or restore baseline data",
                        onClick = { activeModal = SheetModalType.DATA_BACKUP },
                        testTag = "sheet_row_data_backup",
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // 7. Help & Support
                    SheetRowItem(
                        icon = Icons.AutoMirrored.Outlined.HelpOutline,
                        title = "Help & Support",
                        subtitle = "User guide & PHC Shendurwada system info",
                        onClick = { activeModal = SheetModalType.HELP_SUPPORT },
                        testTag = "sheet_row_help_support",
                    )
                    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                    // 8. Logout
                    SheetRowItem(
                        icon = Icons.AutoMirrored.Outlined.Logout,
                        iconBgColor = Color(0xFFFEE2E2),
                        iconTint = Color(0xFFEF4444),
                        title = "Logout",
                        titleColor = Color(0xFFEF4444),
                        subtitle = "Sign out or change verified mobile number",
                        onClick = { activeModal = SheetModalType.LOGOUT },
                        testTag = "sheet_row_logout",
                    )
                }
            }
        }
    }

    // Modal Sheet Sub-Dialogs
    when (activeModal) {
        SheetModalType.NONE -> {}

        SheetModalType.ACCOUNT -> {
            EditHeaderDialog(
                report = activeReport ?: IncentiveReportEntity(id = 1L),
                onDismiss = { activeModal = SheetModalType.NONE },
                onSave = { updated ->
                    onSaveHeader(updated)
                    activeModal = SheetModalType.NONE
                    Toast.makeText(context, "Account / PHC Profile Updated", Toast.LENGTH_SHORT).show()
                },
            )
        }

        SheetModalType.NOTIFICATION -> {
            AlertDialog(
                onDismissRequest = { activeModal = SheetModalType.NONE },
                title = { Text("Notification Settings", fontWeight = FontWeight.Bold) },
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Daily 10:00 AM reminders")
                        Switch(
                            checked = dailyReminderEnabled,
                            onCheckedChange = { dailyReminderEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0F766E), checkedTrackColor = Color(0xFFCCFBF1)),
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = { activeModal = SheetModalType.NONE }) { Text("Save") }
                },
            )
        }

        SheetModalType.MANAGE_WORKERS -> {
            AlertDialog(
                onDismissRequest = { activeModal = SheetModalType.NONE },
                title = { Text("Manage Workers ($workerCount Active)", fontWeight = FontWeight.Bold) },
                text = {
                    Text("Total active ASHA workers: $workerCount in Monthly & Extra Money, 44 in Headwise Report. All worker names, villages, and account details are preserved.")
                },
                confirmButton = {
                    Button(onClick = { activeModal = SheetModalType.NONE }) { Text("OK") }
                },
            )
        }

        SheetModalType.CUSTOM_ENTRIES -> {
            SheetWorksAndRatesDialog(
                customWorks = customWorks,
                onDismiss = { activeModal = SheetModalType.NONE },
                onAddWork = { name, rate, category, unitLabel ->
                    onAddCustomWork(name, rate, category, unitLabel)
                    Toast.makeText(context, "Added '$name' at ${formatRupees(rate)}", Toast.LENGTH_SHORT).show()
                },
                onUpdateWork = { updated ->
                    onUpdateCustomWork(updated)
                    Toast.makeText(context, "Updated '${updated.name}'", Toast.LENGTH_SHORT).show()
                },
                onDeleteWork = { id ->
                    onDeleteCustomWork(id)
                    Toast.makeText(context, "Removed work item", Toast.LENGTH_SHORT).show()
                },
                onResetWorks = {
                    onResetCustomWorks()
                    Toast.makeText(context, "Restored default works & rates", Toast.LENGTH_SHORT).show()
                },
            )
        }

        SheetModalType.DISPLAY_THEME -> {
            AlertDialog(
                onDismissRequest = { activeModal = SheetModalType.NONE },
                title = { Text("Display & Theme", fontWeight = FontWeight.Bold) },
                text = { Text("Theme: Light Clinical Medical Teal\nFonts: Outfit + Inter + Roboto Mono") },
                confirmButton = { TextButton(onClick = { activeModal = SheetModalType.NONE }) { Text("OK") } },
            )
        }

        SheetModalType.DATA_BACKUP -> {
            AlertDialog(
                onDismissRequest = { activeModal = SheetModalType.NONE },
                title = { Text("Data Backup & Restore", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                onZeroAllDataAcrossReports?.invoke() ?: onClearAllZero()
                                activeModal = SheetModalType.NONE
                                Toast.makeText(context, "All amounts set to ₹0", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MedicalAmberTertiary),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Empty All Bars (Zero All Data)", color = Color.Black, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                onRestoreSample()
                                activeModal = SheetModalType.NONE
                                Toast.makeText(context, "Restored official PDF baseline data", Toast.LENGTH_SHORT).show()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Reset to Official Baseline Data")
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { activeModal = SheetModalType.NONE }) { Text("Close") } },
            )
        }

        SheetModalType.HELP_SUPPORT -> {
            AlertDialog(
                onDismissRequest = { activeModal = SheetModalType.NONE },
                title = { Text("Help & Support", fontWeight = FontWeight.Bold) },
                text = {
                    Text("PHC Shendurwada System User Guide.\nSupports 3 official reports: Monthly Incentive Report (27 cols), Extra Money Report (5 cols), and Headwise Report (44 workers).\nAuto sum recalculates subtotals live.")
                },
                confirmButton = { TextButton(onClick = { activeModal = SheetModalType.NONE }) { Text("Close") } },
            )
        }

        SheetModalType.LOGOUT -> {
            AlertDialog(
                onDismissRequest = { activeModal = SheetModalType.NONE },
                title = { Text("Logout / Reset Session", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444)) },
                text = { Text("Sign out or change verified mobile number. Local data remains saved on device.") },
                confirmButton = {
                    Button(
                        onClick = {
                            activeModal = SheetModalType.NONE
                            onDismiss()
                            Toast.makeText(context, "Signed out safely", Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    ) {
                        Text("Confirm Logout")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { activeModal = SheetModalType.NONE }) { Text("Cancel") }
                },
            )
        }
    }
}

@Composable
private fun SheetRowItem(
    icon: ImageVector,
    iconBgColor: Color = Color(0xFFE0F2FE),
    iconTint: Color = Color(0xFF0F766E),
    title: String,
    subtitle: String,
    titleColor: Color = Color(0xFF0F172A),
    subtitleColor: Color = Color(0xFF64748B),
    onClick: () -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(iconBgColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JakartaFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                    ),
                    color = titleColor,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 12.5.sp,
                    ),
                    color = subtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = if (titleColor == Color(0xFFEF4444)) Color(0xFFEF4444) else Color(0xFF94A3B8),
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun EditHeaderDialog(
    report: IncentiveReportEntity,
    onDismiss: () -> Unit,
    onSave: (IncentiveReportEntity) -> Unit,
) {
    var phcName by remember(report.id) { mutableStateOf(report.phcName) }
    var monthName by remember(report.id) { mutableStateOf(report.monthName) }
    var year by remember(report.id) { mutableStateOf(report.year) }
    var orgTitle by remember(report.id) { mutableStateOf(report.organizationTitle) }
    var leftTitle by remember(report.id) { mutableStateOf(report.leftSignatoryTitle) }
    var rightTitle by remember(report.id) { mutableStateOf(report.rightSignatoryTitle) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Edit Report Details",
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
                    label = { Text("PHC Name") },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = DevanagariFontFamily),
                    modifier = Modifier.fillMaxWidth().testTag("settings_input_phc"),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = monthName,
                        onValueChange = { monthName = it },
                        label = { Text("Month") },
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = leftTitle,
                        onValueChange = { leftTitle = it },
                        label = { Text("Left Signatory") },
                        textStyle = MaterialTheme.typography.bodySmall.copy(fontFamily = DevanagariFontFamily),
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = rightTitle,
                        onValueChange = { rightTitle = it },
                        label = { Text("Right Signatory") },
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
                            phcName = phcName.trim(),
                            monthName = monthName.trim(),
                            year = year.trim(),
                            organizationTitle = orgTitle.trim(),
                            leftSignatoryTitle = leftTitle.trim(),
                            rightSignatoryTitle = rightTitle.trim(),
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

@Composable
private fun SheetWorksAndRatesDialog(
    customWorks: List<CustomWorkEntity>,
    onDismiss: () -> Unit,
    onAddWork: (name: String, rate: Int, category: String, unitLabel: String) -> Unit,
    onUpdateWork: (CustomWorkEntity) -> Unit,
    onDeleteWork: (Long) -> Unit,
    onResetWorks: () -> Unit,
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var workToEdit by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var workToDelete by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Works & Rates (${customWorks.size})", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = { showAddDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("sheet_btn_add_work"),
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Work & Rate", fontSize = 12.sp)
                    }
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier
                            .weight(0.9f)
                            .heightIn(min = 48.dp)
                            .testTag("sheet_btn_reset_works"),
                    ) {
                        Text("Reset List", fontSize = 12.sp)
                    }
                }

                if (customWorks.isEmpty()) {
                    Text(
                        text = "No works configured. Tap 'Add Work & Rate' to add one.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF64748B),
                    )
                } else {
                    customWorks.forEach { work ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF8FAFC),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = work.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF0369A1),
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "${formatRupees(work.rate)} • ${work.unitLabel}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = MonoNumeralFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F766E),
                                    )
                                }
                                Text(
                                    text = work.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0F172A),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    FilledTonalButton(
                                        onClick = { workToEdit = work },
                                        modifier = Modifier
                                            .weight(1.3f)
                                            .heightIn(min = 48.dp)
                                            .testTag("sheet_btn_edit_work_${work.id}"),
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Change Rate & Name", fontSize = 11.sp)
                                    }
                                    OutlinedButton(
                                        onClick = { workToDelete = work },
                                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                        modifier = Modifier
                                            .weight(0.9f)
                                            .heightIn(min = 48.dp)
                                            .testTag("sheet_btn_remove_work_${work.id}"),
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(14.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Remove", fontSize = 11.sp, color = Color(0xFFEF4444))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )

    if (showAddDialog) {
        SheetAddEditWorkDialog(
            work = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, rate, category, unitLabel ->
                showAddDialog = false
                onAddWork(name, rate, category, unitLabel)
            },
        )
    }

    workToEdit?.let { work ->
        SheetAddEditWorkDialog(
            work = work,
            onDismiss = { workToEdit = null },
            onSave = { name, rate, category, unitLabel ->
                val updated = work.copy(name = name, rate = rate, category = category, unitLabel = unitLabel)
                workToEdit = null
                onUpdateWork(updated)
            },
        )
    }

    workToDelete?.let { work ->
        AlertDialog(
            onDismissRequest = { workToDelete = null },
            title = { Text("Remove Work?", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444)) },
            text = { Text("Remove '${work.name}' (${formatRupees(work.rate)})?") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = work.id
                        workToDelete = null
                        onDeleteWork(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                ) { Text("Remove") }
            },
            dismissButton = {
                TextButton(onClick = { workToDelete = null }) { Text("Cancel") }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("Reset Works & Rates?", fontWeight = FontWeight.Bold) },
            text = { Text("Restore the default list of official ASHA incentive works and rates?") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetWorks()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                ) { Text("Reset List") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SheetAddEditWorkDialog(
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
        title = { Text(if (isEdit) "Change Work & Rate" else "Add New Work & Rate", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Work / Activity Name") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = rateStr,
                    onValueChange = { rateStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Rate in ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("Unit") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rate = rateStr.toIntOrNull() ?: 0
                    if (name.isNotBlank()) {
                        onSave(name.trim(), rate, category.trim().ifBlank { "General" }, unitLabel.trim().ifBlank { "Per Activity" })
                    }
                },
                enabled = name.isNotBlank() && rateStr.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
            ) {
                Text(if (isEdit) "Save Changes" else "Add Work")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
