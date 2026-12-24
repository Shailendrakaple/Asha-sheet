package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.outlined.AccountCircle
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.CustomWorkEntity
import com.example.data.local.IncentiveReportEntity
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

private enum class SettingsModalType {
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

@Composable
fun SettingsScreen(
    activeReport: IncentiveReportEntity?,
    workerCount: Int,
    grandTotal: Int,
    customWorks: List<CustomWorkEntity> = emptyList(),
    onBack: () -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateEntry: () -> Unit,
    onNavigateReport: () -> Unit,
    onNavigatePrint: () -> Unit,
    onSaveHeader: (IncentiveReportEntity) -> Unit,
    onClearAllZero: () -> Unit,
    onRestoreSample: () -> Unit,
    onZeroAllDataAcrossReports: (() -> Unit)? = null,
    onAddWorker: (() -> Unit)? = null,
    onAddCustomWork: (name: String, rate: Int, category: String, unitLabel: String) -> Unit = { _, _, _, _ -> },
    onUpdateCustomWork: (CustomWorkEntity) -> Unit = {},
    onDeleteCustomWork: (Long) -> Unit = {},
    onResetCustomWorks: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    var activeModal by remember { mutableStateOf(SettingsModalType.NONE) }
    var dailyReminderEnabled by remember { mutableStateOf(true) }
    var notificationTime by remember { mutableStateOf("10:00 AM") }

    val notificationSubtitle = if (dailyReminderEnabled) {
        "Daily $notificationTime pending report reminders"
    } else {
        "Reminders paused"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9)),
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
                color = Color(0xFF0F172A),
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
                // Main Rounded Container Card matching WhatsApp reference image
                Card(
                    shape = RoundedCornerShape(26.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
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
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        // 2. Notification
                        SettingsItemRow(
                            icon = Icons.Outlined.Notifications,
                            title = "Notification",
                            subtitle = notificationSubtitle,
                            onClick = { activeModal = SettingsModalType.NOTIFICATION },
                            testTag = "settings_row_notification",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        // 3. Manage Workers
                        SettingsItemRow(
                            icon = Icons.Outlined.Group,
                            title = "Manage Workers",
                            subtitle = "Add, edit & view history ($workerCount Workers)",
                            onClick = { activeModal = SettingsModalType.MANAGE_WORKERS },
                            testTag = "settings_row_manage_workers",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        // 4. Works & Rates
                        SettingsItemRow(
                            icon = Icons.AutoMirrored.Outlined.Assignment,
                            title = "Works & Rates",
                            subtitle = "Add, edit & remove works & rates (${customWorks.size} Configured)",
                            onClick = { activeModal = SettingsModalType.CUSTOM_ENTRIES },
                            testTag = "settings_row_custom_entries",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        // 5. Display & Theme
                        SettingsItemRow(
                            icon = Icons.Outlined.Tv,
                            title = "Display & Theme",
                            subtitle = "Theme mode (Light)",
                            onClick = { activeModal = SettingsModalType.DISPLAY_THEME },
                            testTag = "settings_row_display_theme",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        // 6. Data Backup & Restore
                        SettingsItemRow(
                            icon = Icons.Outlined.Storage,
                            title = "Data Backup & Restore",
                            subtitle = "Zero all bars or restore baseline data",
                            onClick = { activeModal = SettingsModalType.DATA_BACKUP },
                            testTag = "settings_row_data_backup",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        // 7. Help & Support
                        SettingsItemRow(
                            icon = Icons.AutoMirrored.Outlined.HelpOutline,
                            title = "Help & Support",
                            subtitle = "User guide & PHC Shendurwada system info",
                            onClick = { activeModal = SettingsModalType.HELP_SUPPORT },
                            testTag = "settings_row_help_support",
                        )
                        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

                        // 8. Logout (Red Accent)
                        SettingsItemRow(
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            iconBgColor = Color(0xFFFEE2E2),
                            iconTint = Color(0xFFEF4444),
                            title = "Logout",
                            titleColor = Color(0xFFEF4444),
                            subtitle = "Sign out or change verified mobile number",
                            onClick = { activeModal = SettingsModalType.LOGOUT },
                            testTag = "settings_row_logout",
                        )
                    }
                }
            }

            // Bottom Navigation Bar matching screenshot (Home, Dashboard, Entry, Report, Print)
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

        SettingsModalType.MANAGE_WORKERS -> {
            ManageWorkersModal(
                workerCount = workerCount,
                onDismiss = { activeModal = SettingsModalType.NONE },
                onAddWorker = {
                    activeModal = SettingsModalType.NONE
                    onAddWorker?.invoke()
                },
                onOpenRefill = {
                    activeModal = SettingsModalType.NONE
                    onNavigateEntry()
                },
            )
        }

        SettingsModalType.CUSTOM_ENTRIES -> {
            CustomEntriesModal(
                customWorks = customWorks,
                onDismiss = { activeModal = SettingsModalType.NONE },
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
private fun SettingsBottomBar(
    onNavigateHome: () -> Unit,
    onNavigateEntry: () -> Unit,
    onNavigateReport: () -> Unit,
    onNavigatePrint: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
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
    val tint = if (isActive) Color(0xFF0F766E) else Color(0xFF64748B)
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
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.AccountCircle, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
                }
                Text("Account & PHC Profile", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFFF1F5F9),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text("Verified Officer Account", style = MaterialTheme.typography.labelSmall, color = Color(0xFF0F766E), fontWeight = FontWeight.Bold)
                        Text("+91 98XXX XXXXX • Primary Health Centre", style = MaterialTheme.typography.bodySmall, color = Color(0xFF475569))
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
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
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
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Notifications, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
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
                        Text("Remind to verify pending ASHA data entries", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                    }
                    Switch(
                        checked = enabled,
                        onCheckedChange = { enabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0F766E), checkedTrackColor = Color(0xFFCCFBF1)),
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
                                    color = if (selectedTime == t) Color(0xFF0F766E) else Color(0xFFF1F5F9),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { selectedTime = t },
                                ) {
                                    Text(
                                        text = t,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selectedTime == t) Color.White else Color(0xFF334155),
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
            Button(
                onClick = { onSave(enabled, selectedTime) },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun ManageWorkersModal(
    workerCount: Int,
    onDismiss: () -> Unit,
    onAddWorker: () -> Unit,
    onOpenRefill: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Group, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
                }
                Text("Manage Workers", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Active Roster: $workerCount ASHA Workers (Monthly & Extra Money) • 44 ASHA Workers (Headwise)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF334155),
                )
                Text(
                    text = "All worker names, villages, and account details are stored safely in local database.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onAddWorker,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add New ASHA Worker")
                }
                OutlinedButton(
                    onClick = onOpenRefill,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Open Worker Refill & Entry")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomEntriesModal(
    customWorks: List<CustomWorkEntity>,
    onDismiss: () -> Unit,
    onAddWork: (name: String, rate: Int, category: String, unitLabel: String) -> Unit,
    onUpdateWork: (CustomWorkEntity) -> Unit,
    onDeleteWork: (Long) -> Unit,
    onResetWorks: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showAddDialog by remember { mutableStateOf(false) }
    var workToEdit by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var workToDelete by remember { mutableStateOf<CustomWorkEntity?>(null) }
    var showResetConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xFFF8FAFC),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE0F2FE)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.Assignment, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
                    }
                    Column {
                        Text(
                            text = "Works & Rates (${customWorks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                        )
                        Text(
                            text = "Add new works, change rates or remove items",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B),
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("settings_works_close_btn"),
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color(0xFF0F172A))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_btn_add_work"),
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Work & Rate", fontWeight = FontWeight.SemiBold)
                }

                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(0.9f)
                        .heightIn(min = 48.dp)
                        .testTag("settings_btn_reset_works"),
                ) {
                    Icon(Icons.Filled.RestartAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset List")
                }
            }

            if (customWorks.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text("No works configured", fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))
                        Text("Tap 'Add Work & Rate' to add a new work item and rate.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                    }
                }
            } else {
                customWorks.forEach { work ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_work_card_${work.id}"),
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
                                    shape = RoundedCornerShape(6.dp),
                                    color = Color(0xFFE0F2FE),
                                ) {
                                    Text(
                                        text = work.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF0369A1),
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
                                        color = Color(0xFF0F766E),
                                    )
                                    Text(
                                        text = work.unitLabel,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF64748B),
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
                                color = Color(0xFF0F172A),
                            )

                            HorizontalDivider(color = Color(0xFFF1F5F9))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                FilledTonalButton(
                                    onClick = { workToEdit = work },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1.3f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_btn_edit_work_${work.id}"),
                                ) {
                                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Change Rate & Name", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = { workToDelete = work },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .heightIn(min = 48.dp)
                                        .testTag("settings_btn_remove_work_${work.id}"),
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Remove", color = Color(0xFFEF4444), style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        SettingsAddEditWorkDialog(
            work = null,
            onDismiss = { showAddDialog = false },
            onSave = { name, rate, category, unitLabel ->
                showAddDialog = false
                onAddWork(name, rate, category, unitLabel)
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
            title = { Text("Remove Work?", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444)) },
            text = { Text("Remove '${work.name}' (${formatRupees(work.rate)}) from Works & Rates?") },
            confirmButton = {
                Button(
                    onClick = {
                        val id = work.id
                        workToDelete = null
                        onDeleteWork(id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.testTag("settings_confirm_remove_work_btn"),
                ) {
                    Text("Remove")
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
            title = { Text("Reset Works & Rates?", fontWeight = FontWeight.Bold) },
            text = { Text("Restore the default list of official ASHA incentive works and rates?") },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetWorks()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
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
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = unitLabel,
                    onValueChange = { unitLabel = it },
                    label = { Text("Unit (e.g. Per Activity, Per Month)") },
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
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Tv, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
                }
                Text("Display & Theme", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Theme: Light Clinical Medical", fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF0F766E)))
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF0284C7)))
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFD97706)))
                    Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(Color(0xFF10B981)))
                }
                Text("Typography: Outfit + Inter + Roboto Mono", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                Text("Monospace Numerals for INR currency & auto-sum calculations", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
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
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Storage, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
                }
                Text("Data Backup & Restore", fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onZeroAllBars,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalAmberTertiary),
                ) {
                    Icon(Icons.Filled.CleaningServices, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Empty All Bars (Zero All Data)", color = Color.Black, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = onRestoreBaseline,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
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
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFE0F2FE)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Outlined.HelpOutline, contentDescription = null, tint = Color(0xFF0D9488), modifier = Modifier.size(20.dp))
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
                Text("27-column official incentive form for 22 ASHA workers.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))

                Text("2. Extra Money Report", fontWeight = FontWeight.Bold)
                Text("5-column state increase allowance format (Full ₹10,000 / No-VHND ₹9,400).", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))

                Text("3. Headwise Report", fontWeight = FontWeight.Bold)
                Text("44 ASHA workers categorized across 5 official heads + ₹5,000 state grant.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))

                Text("Auto Sum Features", fontWeight = FontWeight.Bold)
                Text("Calculates all subtotals, grand totals, and breakdowns automatically in real time.", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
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
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color(0xFFFEE2E2)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(20.dp))
                }
                Text("Logout / Reset Session", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444))
            }
        },
        text = {
            Text(
                text = "Sign out or change verified mobile number. Your local database records remain safe and auto-saved on this device.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF334155),
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmLogout,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
            ) {
                Text("Confirm Logout")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
