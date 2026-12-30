package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Print
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.CustomWorkEntity
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.ExtraMoneyReportEntity
import com.example.data.local.HeadwiseRecordEntity
import com.example.data.local.HeadwiseReportEntity
import com.example.data.local.IncentiveReportEntity
import com.example.data.local.ReportWorkSection
import com.example.ui.components.ChangeMonthYearDialog
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MedicalRedContainer
import com.example.ui.theme.MedicalRedError
import com.example.ui.theme.MonoNumeralFontFamily

private enum class SettingsModalType {
    NONE,
    ACCOUNT,
    CHANGE_MONTH,
    NOTIFICATION,
    MANAGE_WORKERS,
    CUSTOM_ENTRIES,
    DISPLAY_THEME,
    DATA_BACKUP,
    HELP_SUPPORT,
    LOGOUT,
}

@Composable
fun SettingsScreen(
    activeReport: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    customWorks: List<CustomWorkEntity> = emptyList(),
    monthlyWorkers: List<AshaWorkerEntity> = emptyList(),
    extraMoneyReport: ExtraMoneyReportEntity? = null,
    extraMoneyRecords: List<ExtraMoneyRecordEntity> = emptyList(),
    headwiseReport: HeadwiseReportEntity? = null,
    headwiseRecords: List<HeadwiseRecordEntity> = emptyList(),
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateEntry: () -> Unit,
    onNavigateReport: () -> Unit,
    onNavigatePrint: () -> Unit,
    onSaveHeader: (IncentiveReportEntity) -> Unit,
    onChangeMonthYear: (month: String, year: String, applyToAllReports: Boolean) -> Unit = { _, _, _ -> },
    onClearAllZero: () -> Unit,
    onRestoreSample: () -> Unit,
    onZeroAllDataAcrossReports: (() -> Unit)? = null,
    onAddWorker: (() -> Unit)? = null,
    onAddMonthlyWorker: (name: String, applyFixed: Boolean) -> Unit = { _, _ -> },
    onUpdateMonthlyWorker: (AshaWorkerEntity) -> Unit = {},
    onDeleteMonthlyWorker: (AshaWorkerEntity) -> Unit = {},
    onAddExtraWorker: (name: String, isFull: Boolean) -> Unit = { _, _ -> },
    onUpdateExtraWorker: (ExtraMoneyRecordEntity) -> Unit = {},
    onDeleteExtraWorker: (ExtraMoneyRecordEntity) -> Unit = {},
    onAddHeadwiseWorker: (name: String, village: String, isFull: Boolean) -> Unit = { _, _, _ -> },
    onUpdateHeadwiseWorker: (HeadwiseRecordEntity) -> Unit = {},
    onDeleteHeadwiseWorker: (HeadwiseRecordEntity) -> Unit = {},
    onAddCustomWork: (name: String, rate: Int, category: String, unitLabel: String) -> Unit = { _, _, _, _ -> },
    onAddCustomWorkForReport: ((reportType: String, name: String, rate: Int, category: String, unitLabel: String) -> Unit)? = null,
    onUpdateCustomWork: (CustomWorkEntity) -> Unit = {},
    onDeleteCustomWork: (Long) -> Unit = {},
    onResetCustomWorks: () -> Unit = {},
    onResetReportWorks: ((reportType: String) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var activeModal by remember { mutableStateOf(SettingsModalType.NONE) }
    var dailyReminderEnabled by remember { mutableStateOf(true) }
    var notificationTime by remember { mutableStateOf("10:00 AM") }

    BackHandler(enabled = activeModal == SettingsModalType.NONE, onBack = onBack)

    val notificationSubtitle = if (dailyReminderEnabled) {
        "Daily $notificationTime pending report reminders"
    } else {
        "Reminders paused"
    }

    if (activeModal == SettingsModalType.MANAGE_WORKERS) {
        ManageWorkersSettingsScreen(
            activeReport = activeReport,
            monthlyWorkers = monthlyWorkers,
            extraMoneyReport = extraMoneyReport,
            extraMoneyRecords = extraMoneyRecords,
            headwiseReport = headwiseReport,
            headwiseRecords = headwiseRecords,
            onBack = { activeModal = SettingsModalType.NONE },
            onAddMonthlyWorker = { name, applyFixed ->
                onAddMonthlyWorker(name, applyFixed)
                Toast.makeText(context, "Added '$name' to Monthly Report", Toast.LENGTH_SHORT).show()
            },
            onUpdateMonthlyWorker = { updated ->
                onUpdateMonthlyWorker(updated)
                Toast.makeText(context, "Updated '${updated.ashaName}'", Toast.LENGTH_SHORT).show()
            },
            onDeleteMonthlyWorker = { deleted ->
                onDeleteMonthlyWorker(deleted)
                Toast.makeText(context, "Deleted '${deleted.ashaName}'", Toast.LENGTH_SHORT).show()
            },
            onAddExtraWorker = { name, isFull ->
                onAddExtraWorker(name, isFull)
                Toast.makeText(context, "Added '$name' to Extra Money", Toast.LENGTH_SHORT).show()
            },
            onUpdateExtraWorker = { updated ->
                onUpdateExtraWorker(updated)
                Toast.makeText(context, "Updated '${updated.ashaName}'", Toast.LENGTH_SHORT).show()
            },
            onDeleteExtraWorker = { deleted ->
                onDeleteExtraWorker(deleted)
                Toast.makeText(context, "Deleted '${deleted.ashaName}'", Toast.LENGTH_SHORT).show()
            },
            onAddHeadwiseWorker = { name, village, isFull ->
                onAddHeadwiseWorker(name, village, isFull)
                Toast.makeText(context, "Added '$name' to Headwise Report", Toast.LENGTH_SHORT).show()
            },
            onUpdateHeadwiseWorker = { updated ->
                onUpdateHeadwiseWorker(updated)
                Toast.makeText(context, "Updated '${updated.ashaName}'", Toast.LENGTH_SHORT).show()
            },
            onDeleteHeadwiseWorker = { deleted ->
                onDeleteHeadwiseWorker(deleted)
                Toast.makeText(context, "Deleted '${deleted.ashaName}'", Toast.LENGTH_SHORT).show()
            },
            modifier = modifier,
        )
        return
    }

    if (activeModal == SettingsModalType.CUSTOM_ENTRIES) {
        WorksAndRatesManagerScreen(
            customWorks = customWorks,
            onBack = { activeModal = SettingsModalType.NONE },
            onAddWork = { reportType, name, rate, category, unitLabel ->
                if (onAddCustomWorkForReport != null) {
                    onAddCustomWorkForReport(reportType, name, rate, category, unitLabel)
                } else {
                    onAddCustomWork(name, rate, category, unitLabel)
                }
                Toast.makeText(context, "Added '$name' at ${formatRupees(rate)}", Toast.LENGTH_SHORT).show()
            },
            onUpdateWork = { updated ->
                onUpdateCustomWork(updated)
                Toast.makeText(context, "Updated '${updated.name}' (${formatRupees(updated.rate)})", Toast.LENGTH_SHORT).show()
            },
            onDeleteWork = { id ->
                onDeleteCustomWork(id)
                Toast.makeText(context, "Deleted work item", Toast.LENGTH_SHORT).show()
            },
            onResetAllWorks = {
                onResetCustomWorks()
                Toast.makeText(context, "Restored all reports default works & rates", Toast.LENGTH_SHORT).show()
            },
            onResetReportWorks = { reportType ->
                if (onResetReportWorks != null) {
                    onResetReportWorks(reportType)
                } else {
                    onResetCustomWorks()
                }
                Toast.makeText(context, "Restored ${ReportWorkSection.fromKey(reportType).title} works & rates", Toast.LENGTH_SHORT).show()
            },
            modifier = modifier,
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
        ) {
            // Top Title
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = JakartaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 32.sp,
                    letterSpacing = (-0.5).sp,
                ),
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .padding(top = 16.dp, bottom = 12.dp),
            )

            // Scrollable Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 16.dp),
            ) {
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // 1. Account
                        SettingsItemRow(
                            icon = Icons.Outlined.AccountCircle,
                            title = "Account",
                            subtitle = "PHC ${activeReport?.phcName ?: "Shendurwada"} (Verified)",
                            onClick = { activeModal = SettingsModalType.ACCOUNT },
                            testTag = "settings_row_account",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 1b. Report Month & Year
                        SettingsItemRow(
                            icon = Icons.Outlined.CalendarMonth,
                            title = "Report Month & Year",
                            subtitle = "${activeReport?.monthName ?: "October"} ${activeReport?.year ?: "2026"} • Change in all reports",
                            onClick = { activeModal = SettingsModalType.CHANGE_MONTH },
                            testTag = "settings_row_change_month",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 2. Notification
                        SettingsItemRow(
                            icon = Icons.Outlined.Notifications,
                            title = "Notification",
                            subtitle = notificationSubtitle,
                            onClick = { activeModal = SettingsModalType.NOTIFICATION },
                            testTag = "settings_row_notification",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 3. Manage Workers
                        SettingsItemRow(
                            icon = Icons.Outlined.Group,
                            title = "Manage Workers",
                            subtitle = "3 Reports • Add, rename or delete ASHA workers",
                            onClick = { activeModal = SettingsModalType.MANAGE_WORKERS },
                            testTag = "settings_row_manage_workers",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 4. Reports Works & Rates (Report-wise)
                        SettingsItemRow(
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            title = "Reports Works & Rates",
                            subtitle = "3 Reports • ${customWorks.size} works • Select report to edit name & rate",
                            onClick = { activeModal = SettingsModalType.CUSTOM_ENTRIES },
                            testTag = "settings_row_custom_entries",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 5. Display & Theme
                        SettingsItemRow(
                            icon = Icons.Outlined.Tv,
                            title = "Display & Theme",
                            subtitle = "Theme mode (Royal Violet Light)",
                            onClick = { activeModal = SettingsModalType.DISPLAY_THEME },
                            testTag = "settings_row_display_theme",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 6. Data Backup & Restore
                        SettingsItemRow(
                            icon = Icons.Outlined.Storage,
                            title = "Data Backup & Restore",
                            subtitle = "Zero all bars or restore baseline data",
                            onClick = { activeModal = SettingsModalType.DATA_BACKUP },
                            testTag = "settings_row_data_backup",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 7. Help & Support
                        SettingsItemRow(
                            icon = Icons.AutoMirrored.Outlined.HelpOutline,
                            title = "Help & Support",
                            subtitle = "User guide & PHC Shendurwada system info",
                            onClick = { activeModal = SettingsModalType.HELP_SUPPORT },
                            testTag = "settings_row_help_support",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)

                        // 8. Logout (Red Accent)
                        SettingsItemRow(
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            iconBgColor = MedicalRedContainer,
                            iconTint = MedicalRedError,
                            title = "Logout",
                            titleColor = MedicalRedError,
                            subtitle = "Sign out or change verified mobile number",
                            onClick = { activeModal = SettingsModalType.LOGOUT },
                            testTag = "settings_row_logout",
                        )
                    }
                }
            }

            // Bottom Navigation Bar
            SettingsBottomBar(
                onNavigateHome = onNavigateHome,
                onNavigateEntry = onNavigateEntry,
                onNavigateReport = onNavigateReport,
                onNavigatePrint = onNavigatePrint,
            )
        }
    }

    // Interactive Modals for each setting item
    when (activeModal) {
        SettingsModalType.NONE -> {}

        SettingsModalType.ACCOUNT -> {
            AccountDetailsDialog(
                activeReport = activeReport,
                onDismiss = { activeModal = SettingsModalType.NONE },
                onSave = { updated ->
                    onSaveHeader(updated)
                    activeModal = SettingsModalType.NONE
                    Toast.makeText(context, "PHC Account Details Saved", Toast.LENGTH_SHORT).show()
                },
            )
        }

        SettingsModalType.CHANGE_MONTH -> {
            ChangeMonthYearDialog(
                reportLabel = "All Saved Reports",
                currentMonth = activeReport?.monthName ?: "October",
                currentYear = activeReport?.year ?: "2026",
                onDismiss = { activeModal = SettingsModalType.NONE },
                onConfirm = { month, year, applyToAll ->
                    onChangeMonthYear(month, year, applyToAll)
                    activeModal = SettingsModalType.NONE
                    Toast.makeText(
                        context,
                        if (applyToAll) "Updated month to $month $year in all 3 reports"
                        else "Updated Monthly Report to $month $year",
                        Toast.LENGTH_SHORT,
                    ).show()
                },
            )
        }

        SettingsModalType.NOTIFICATION -> {
            NotificationSettingsDialog(
                dailyEnabled = dailyReminderEnabled,
                time = notificationTime,
                onDismiss = { activeModal = SettingsModalType.NONE },
                onSave = { enabled, newTime ->
                    dailyReminderEnabled = enabled
                    notificationTime = newTime
                    activeModal = SettingsModalType.NONE
                    Toast.makeText(context, "Notification preferences updated", Toast.LENGTH_SHORT).show()
                },
            )
        }

        SettingsModalType.MANAGE_WORKERS -> Unit

        SettingsModalType.CUSTOM_ENTRIES -> Unit

        SettingsModalType.DISPLAY_THEME -> {
            DisplayThemeModal(
                onDismiss = { activeModal = SettingsModalType.NONE },
            )
        }

        SettingsModalType.DATA_BACKUP -> {
            DataBackupModal(
                onDismiss = { activeModal = SettingsModalType.NONE },
                onZeroAllBars = {
                    onZeroAllDataAcrossReports?.invoke() ?: onClearAllZero()
                    activeModal = SettingsModalType.NONE
                    Toast.makeText(context, "Empty all bars completed (₹0 across all reports)", Toast.LENGTH_SHORT).show()
                },
                onRestoreBaseline = {
                    onRestoreSample()
                    activeModal = SettingsModalType.NONE
                    Toast.makeText(context, "Restored official baseline records", Toast.LENGTH_SHORT).show()
                },
            )
        }

        SettingsModalType.HELP_SUPPORT -> {
            HelpSupportModal(
                onDismiss = { activeModal = SettingsModalType.NONE },
            )
        }

        SettingsModalType.LOGOUT -> {
            LogoutConfirmDialog(
                onDismiss = { activeModal = SettingsModalType.NONE },
                onConfirmLogout = {
                    activeModal = SettingsModalType.NONE
                    Toast.makeText(context, "Signed out safely. Session closed.", Toast.LENGTH_SHORT).show()
                    onNavigateHome()
                },
            )
        }
    }
}

@Composable
private fun SettingsItemRow(
    icon: ImageVector,
    iconBgColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconTint: Color = MaterialTheme.colorScheme.primary,
    title: String,
    subtitle: String,
    titleColor: Color = MaterialTheme.colorScheme.onSurface,
    subtitleColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            tint = if (titleColor == MedicalRedError) MedicalRedError else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun SettingsBottomBar(
    onNavigateHome: () -> Unit,
    onNavigateEntry: () -> Unit,
    onNavigateReport: () -> Unit,
    onNavigatePrint: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomNavItem(
                icon = Icons.Outlined.Home,
                label = "Home",
                isActive = false,
                onClick = onNavigateHome,
                testTag = "settings_bottom_home",
            )
            BottomNavItem(
                icon = Icons.Outlined.Edit,
                label = "Monthly",
                isActive = false,
                onClick = onNavigateEntry,
                testTag = "settings_bottom_entry",
            )
            BottomNavItem(
                icon = Icons.Outlined.Description,
                label = "Extra Money",
                isActive = false,
                onClick = onNavigateReport,
                testTag = "settings_bottom_report",
            )
            BottomNavItem(
                icon = Icons.Outlined.Print,
                label = "Headwise",
                isActive = false,
                onClick = onNavigatePrint,
                testTag = "settings_bottom_print",
            )
        }
    }
}

@Composable
private fun BottomNavItem(
    icon: ImageVector,
    label: String,
    isActive: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    val tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .minimumInteractiveComponentSize()
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag(testTag),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(24.dp),
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.sp,
                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
            ),
            color = tint,
        )
    }
}

// ----------------- Interactive Modals -----------------

@Composable
private fun AccountDetailsDialog(
    activeReport: IncentiveReportEntity?,
    onDismiss: () -> Unit,
    onSave: (IncentiveReportEntity) -> Unit,
) {
    var phc by remember { mutableStateOf(activeReport?.phcName ?: "Shendurwada") }
    var org by remember { mutableStateOf(activeReport?.organizationTitle ?: "National Health Mission, Zilla Parishad Chh. Sambhajinagar") }
    var officer by remember { mutableStateOf(activeReport?.rightSignatoryTitle ?: "Medical Officer") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Text("Account & PHC Profile", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Verified Officer Account", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        Text("+91 98XXX XXXXX • Primary Health Centre", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                OutlinedTextField(
                    value = phc,
                    onValueChange = { phc = it },
                    label = { Text("Primary Health Centre (PHC Name)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = org,
                    onValueChange = { org = it },
                    label = { Text("Organization Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = officer,
                    onValueChange = { officer = it },
                    label = { Text("Medical Officer Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (activeReport != null) {
                        onSave(activeReport.copy(phcName = phc.trim(), organizationTitle = org.trim(), rightSignatoryTitle = officer.trim()))
                    } else {
                        onDismiss()
                    }
                },
            ) {
                Text("Save Profile")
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
private fun NotificationSettingsDialog(
    dailyEnabled: Boolean,
    time: String,
    onDismiss: () -> Unit,
    onSave: (Boolean, String) -> Unit,
) {
    var enabled by remember { mutableStateOf(dailyEnabled) }
    var selectedTime by remember { mutableStateOf(time) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Text("Notification Settings", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Report Reminders", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("Remind to verify pending ASHA data entries", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.primary,
                            checkedTrackColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                    )
                }

                if (enabled) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("Reminder Time", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("09:00 AM", "10:00 AM", "05:00 PM").forEach { t ->
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (selectedTime == t) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { selectedTime = t },
                                ) {
                                    Text(
                                        text = t,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedTime == t) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(enabled, selectedTime) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WorksAndRatesManagerScreen(
    customWorks: List<CustomWorkEntity>,
    onBack: () -> Unit,
    onAddWork: (reportType: String, name: String, rate: Int, category: String, unitLabel: String) -> Unit,
    onUpdateWork: (CustomWorkEntity) -> Unit,
    onDeleteWork: (Long) -> Unit,
    onResetAllWorks: () -> Unit,
    onResetReportWorks: (reportType: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedReport by remember { mutableStateOf<ReportWorkSection?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }
    var workToEdit by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var workToDelete by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    BackHandler {
        if (selectedReport != null) {
            selectedReport = null
            searchQuery = ""
            selectedCategory = "All"
        } else {
            onBack()
        }
    }

    val activeSection = selectedReport
    val reportWorks = remember(customWorks, activeSection) {
        if (activeSection == null) emptyList()
        else customWorks.filter { it.reportType == activeSection.key }
    }

    val categories = remember(reportWorks) {
        listOf("All") + reportWorks.map { it.category }.distinct()
    }

    val filteredWorks = remember(reportWorks, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        reportWorks.filter { work ->
            val matchesCat = selectedCategory == "All" || work.category == selectedCategory
            val matchesQuery = q.isEmpty() ||
                work.name.lowercase().contains(q) ||
                work.category.lowercase().contains(q) ||
                work.rate.toString().contains(q)
            matchesCat && matchesQuery
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (activeSection != null) {
                                selectedReport = null
                                searchQuery = ""
                                selectedCategory = "All"
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag(
                            if (activeSection != null) "settings_works_report_back_btn" else "settings_works_close_btn",
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (activeSection != null) "Back to Reports" else "Back to Settings",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                title = {
                    Column {
                        Text(
                            text = activeSection?.title ?: "Reports Works & Rates",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (activeSection != null) {
                                "${reportWorks.size} works • Edit work name, rate or delete"
                            } else {
                                "Select a report first to edit works & rates"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showResetConfirm = true },
                        modifier = Modifier.testTag(
                            if (activeSection != null) "settings_btn_reset_report_works" else "settings_btn_reset_works",
                        ),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RestartAlt,
                            contentDescription = "Reset Default Works",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (activeSection == null) {
            // STEP 1: Show all reports first
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "reports_picker_banner") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "Choose a Report",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = JakartaFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Tap any report below to view its works and edit work names, rates, add new works, or delete items.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                items(ReportWorkSection.entries, key = { it.key }) { section ->
                    val worksInReport = customWorks.filter { it.reportType == section.key }
                    val ratePreview = worksInReport.take(3).joinToString(" • ") { formatRupees(it.rate) }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_report_card_${section.key}")
                            .clickable {
                                selectedReport = section
                                searchQuery = ""
                                selectedCategory = "All"
                            },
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
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(46.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = when (section) {
                                                ReportWorkSection.MONTHLY -> Icons.Outlined.Edit
                                                ReportWorkSection.EXTRA_MONEY -> Icons.Outlined.Description
                                                ReportWorkSection.HEADWISE -> Icons.Outlined.Print
                                            },
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    }

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = section.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontFamily = JakartaFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                        Text(
                                            text = section.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }

                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Open ${section.title}",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }

                            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                ) {
                                    Text(
                                        text = "${worksInReport.size} Works & Rates",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }

                                if (ratePreview.isNotEmpty()) {
                                    Text(
                                        text = ratePreview,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontFamily = MonoNumeralFontFamily,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // STEP 2: Show selected report's works & rates to edit name, rate, add, or delete
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Button(
                            onClick = { showAddDialog = true },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("settings_btn_add_work"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add Work & Rate to ${activeSection.title}", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search work name, category or ₹ rate...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Filled.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_works_search_input"),
                        )

                        if (categories.size > 2) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                categories.forEach { category ->
                                    val isSelected = selectedCategory == category
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedCategory = category },
                                        label = {
                                            Text(
                                                text = category,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                                        ),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("settings_works_filter_${category.lowercase().replace(" ", "_")}"),
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredWorks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = if (reportWorks.isEmpty()) "No works in ${activeSection.title}" else "No matching works found",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = if (reportWorks.isEmpty()) {
                                        "Tap 'Add Work & Rate' above or tap Reset to restore defaults."
                                    } else {
                                        "Try clearing your search or switching category filter."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(filteredWorks, key = { it.id }) { work ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_work_card_${work.id}")
                                    .clickable { workToEdit = work },
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                        ) {
                                            Text(
                                                text = work.category,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant,
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .clickable { workToEdit = work },
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            ) {
                                                Text(
                                                    text = formatRupees(work.rate),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontFamily = MonoNumeralFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary,
                                                )
                                                Text(
                                                    text = "• ${work.unitLabel}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                )
                                            }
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

                                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        FilledTonalButton(
                                            onClick = { workToEdit = work },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_btn_edit_work_${work.id}"),
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Change Rate / Name", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                        OutlinedButton(
                                            onClick = { workToDelete = work },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, MedicalRedError.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .weight(0.9f)
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_btn_remove_work_${work.id}"),
                                        ) {
                                            Icon(Icons.Filled.Delete, contentDescription = null, tint = MedicalRedError, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Delete", color = MedicalRedError, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog && activeSection != null) {
        SettingsAddEditWorkDialog(
            work = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, rate, category, unitLabel ->
                showAddDialog = false
                onAddWork(activeSection.key, name, rate, category, unitLabel)
            },
        )
    }

    workToEdit?.let { work ->
        SettingsAddEditWorkDialog(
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
                onUpdateWork(updated)
            },
        )
    }

    workToDelete?.let { work ->
        AlertDialog(
            onDismissRequest = { workToDelete = null },
            title = { Text("Delete Work?", fontWeight = FontWeight.Bold, color = MedicalRedError) },
            text = { Text("Delete '${work.name}' (${formatRupees(work.rate)}) from ${ReportWorkSection.fromKey(work.reportType).title}?") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = work.id
                        workToDelete = null
                        onDeleteWork(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalRedError),
                    modifier = Modifier.testTag("settings_confirm_remove_work_btn"),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { workToDelete = null }) { Text("Cancel") }
            },
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = {
                Text(
                    text = if (activeSection != null) "Reset ${activeSection.title}?" else "Reset All Reports Works & Rates?",
                    fontWeight = FontWeight.Bold,
                )
            },
            text = {
                Text(
                    text = if (activeSection != null) {
                        "Restore the default works and rates for ${activeSection.title}?"
                    } else {
                        "Restore the default works and rates across all 3 reports?"
                    },
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        if (activeSection != null) {
                            onResetReportWorks(activeSection.key)
                        } else {
                            onResetAllWorks()
                        }
                    },
                ) {
                    Text("Reset List")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun SettingsAddEditWorkDialog(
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
            Text(
                text = if (isEdit) "Change Work & Rate" else "Add New Work & Rate",
                fontWeight = FontWeight.Bold,
            )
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
                    singleLine = false,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_input_work_name"),
                )
                OutlinedTextField(
                    value = rateStr,
                    onValueChange = { rateStr = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Rate in ₹") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_input_work_rate"),
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_input_work_category"),
                )
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("Unit (e.g. Per Activity, Per Month)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_input_work_unit"),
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
                modifier = Modifier.testTag("settings_save_work_btn"),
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
private fun DisplayThemeModal(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Tv, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Text("Display & Theme", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Theme: Royal Violet Clean", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondary))
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(MedicalAmberTertiary))
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(MedicalEmeraldSuccess))
                }
                Text("Typography: Plus Jakarta Sans + Roboto Mono", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Monospace Numerals for INR currency & auto-sum calculations", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("OK") }
        },
    )
}

@Composable
private fun DataBackupModal(
    onDismiss: () -> Unit,
    onZeroAllBars: () -> Unit,
    onRestoreBaseline: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Storage, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Text("Data Backup & Restore", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onZeroAllBars,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalAmberTertiary),
                ) {
                    Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Empty All Bars (Zero All Data)", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onRestoreBaseline,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                ) {
                    Icon(Icons.Filled.Restore, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Reset to Official Baseline Data")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@Composable
private fun HelpSupportModal(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                }
                Text("Help & Support", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("1. Monthly Report", fontWeight = FontWeight.Bold)
                Text("27-column official incentive form for 22 ASHA workers.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Text("2. Extra Money Report", fontWeight = FontWeight.Bold)
                Text("5-column state increase allowance format (Full ₹10,000 / No-VHND ₹9,400).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Text("3. Headwise Report", fontWeight = FontWeight.Bold)
                Text("44 ASHA workers categorized across 5 official heads + ₹5,000 state grant.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Text("Auto Sum Features", fontWeight = FontWeight.Bold)
                Text("Calculates all subtotals, grand totals, and breakdowns automatically in real time.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Got It") }
        },
    )
}

@Composable
private fun LogoutConfirmDialog(
    onDismiss: () -> Unit,
    onConfirmLogout: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(MedicalRedContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = MedicalRedError, modifier = Modifier.size(20.dp))
                }
                Text("Logout / Reset Session", fontWeight = FontWeight.Bold, color = MedicalRedError)
            }
        },
        text = {
            Text(
                text = "Sign out or change verified mobile number. Your local database records remain safe and auto-saved on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                colors = ButtonDefaults.buttonColors(containerColor = MedicalRedError),
            ) {
                Text("Confirm Logout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
