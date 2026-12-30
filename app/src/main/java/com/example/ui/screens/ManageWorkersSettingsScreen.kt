package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Print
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.ExtraMoneyReportEntity
import com.example.data.local.HeadwiseRecordEntity
import com.example.data.local.HeadwiseReportEntity
import com.example.data.local.IncentiveReportEntity
import com.example.data.local.ReportWorkSection
import com.example.data.model.ActivityGroup
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.MedicalRedError
import com.example.ui.theme.MonoNumeralFontFamily

private sealed interface ManagedWorkerItem {
    val idKey: String
    val serialNo: Int
    val name: String
    val subtitle: String
    val totalAmount: Int

    data class Monthly(val entity: AshaWorkerEntity) : ManagedWorkerItem {
        override val idKey: String = "M_${entity.id}"
        override val serialNo: Int = entity.serialNo
        override val name: String = entity.ashaName
        override val subtitle: String =
            "Fixed ${formatRupees(entity.groupTotal(ActivityGroup.FIX_REGULAR))}  •  Activity ${formatRupees(entity.totalIncentive - entity.groupTotal(ActivityGroup.FIX_REGULAR))}"
        override val totalAmount: Int = entity.totalIncentive
    }

    data class Extra(val entity: ExtraMoneyRecordEntity) : ManagedWorkerItem {
        override val idKey: String = "E_${entity.id}"
        override val serialNo: Int = entity.serialNo
        override val name: String = entity.ashaName
        override val subtitle: String =
            "Base ${formatRupees(entity.baseGovtAllowance)}  •  Extra ${formatRupees(entity.additionalHonorarium)}"
        override val totalAmount: Int = entity.totalAllowance
    }

    data class Headwise(val entity: HeadwiseRecordEntity) : ManagedWorkerItem {
        override val idKey: String = "H_${entity.id}"
        override val serialNo: Int = entity.serialNo
        override val name: String = entity.ashaName
        override val subtitle: String =
            "${entity.villageName}  •  Base ${formatRupees(entity.baseGovtAllowance)}"
        override val totalAmount: Int = entity.totalAllowance
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageWorkersSettingsScreen(
    activeReport: IncentiveReportEntity?,
    monthlyWorkers: List<AshaWorkerEntity>,
    extraMoneyReport: ExtraMoneyReportEntity?,
    extraMoneyRecords: List<ExtraMoneyRecordEntity>,
    headwiseReport: HeadwiseReportEntity?,
    headwiseRecords: List<HeadwiseRecordEntity>,
    onBack: () -> Unit,
    onAddMonthlyWorker: (name: String, applyFixed: Boolean) -> Unit,
    onUpdateMonthlyWorker: (AshaWorkerEntity) -> Unit,
    onDeleteMonthlyWorker: (AshaWorkerEntity) -> Unit,
    onAddExtraWorker: (name: String, isFull: Boolean) -> Unit,
    onUpdateExtraWorker: (ExtraMoneyRecordEntity) -> Unit,
    onDeleteExtraWorker: (ExtraMoneyRecordEntity) -> Unit,
    onAddHeadwiseWorker: (name: String, village: String, isFull: Boolean) -> Unit,
    onUpdateHeadwiseWorker: (HeadwiseRecordEntity) -> Unit,
    onDeleteHeadwiseWorker: (HeadwiseRecordEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedReport by remember { mutableStateOf<ReportWorkSection?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var workerToEdit by remember { mutableStateOf<ManagedWorkerItem?>(null) }
    var workerToDelete by remember { mutableStateOf<ManagedWorkerItem?>(null) }

    BackHandler {
        if (selectedReport != null) {
            selectedReport = null
            searchQuery = ""
        } else {
            onBack()
        }
    }

    val activeSection = selectedReport
    val sectionWorkers: List<ManagedWorkerItem> = remember(
        activeSection,
        monthlyWorkers,
        extraMoneyRecords,
        headwiseRecords,
    ) {
        when (activeSection) {
            null -> emptyList()
            ReportWorkSection.MONTHLY -> monthlyWorkers.map { ManagedWorkerItem.Monthly(it) }
            ReportWorkSection.EXTRA_MONEY -> extraMoneyRecords.map { ManagedWorkerItem.Extra(it) }
            ReportWorkSection.HEADWISE -> headwiseRecords.map { ManagedWorkerItem.Headwise(it) }
        }
    }

    val filteredWorkers = remember(sectionWorkers, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) sectionWorkers
        else sectionWorkers.filter { item ->
            item.name.lowercase().contains(q) ||
                item.serialNo.toString() == q ||
                item.subtitle.lowercase().contains(q)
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
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag(
                            if (activeSection != null) "settings_workers_report_back_btn" else "settings_workers_close_btn",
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
                            text = activeSection?.title ?: "Manage Workers",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = JakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = if (activeSection != null) {
                                "${sectionWorkers.size} ASHA workers • Add, rename or delete"
                            } else {
                                "Select a report first to manage ASHA workers"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        if (activeSection == null) {
            // Step 1: Show all 3 reports first (matching Reports Works & Rates flow)
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "workers_reports_banner") {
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
                                text = "Tap any report below to add new ASHA workers, edit worker names or villages, and delete workers.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                items(ReportWorkSection.entries, key = { it.key }) { section ->
                    val count = when (section) {
                        ReportWorkSection.MONTHLY -> monthlyWorkers.size
                        ReportWorkSection.EXTRA_MONEY -> extraMoneyRecords.size
                        ReportWorkSection.HEADWISE -> headwiseRecords.size
                    }
                    val periodLabel = when (section) {
                        ReportWorkSection.MONTHLY -> activeReport?.displayTitle ?: "Monthly NHM Sheet"
                        ReportWorkSection.EXTRA_MONEY -> extraMoneyReport?.displayTitle ?: "State Govt Extra Money"
                        ReportWorkSection.HEADWISE -> headwiseReport?.displayTitle ?: "State Fund Headwise Sheet"
                    }
                    val sectionDescription = when (section) {
                        ReportWorkSection.MONTHLY -> "Manage ASHA roster names & fixed baseline"
                        ReportWorkSection.EXTRA_MONEY -> "Manage ASHA workers for Extra Money report"
                        ReportWorkSection.HEADWISE -> "Manage ASHA workers & village names"
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_worker_report_card_${section.key}")
                            .clickable {
                                selectedReport = section
                                searchQuery = ""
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
                                            text = sectionDescription,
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
                                        text = "$count ASHA Workers",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    )
                                }

                                Text(
                                    text = periodLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Step 2: Full access CRUD for workers of selected report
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
                                .testTag("settings_btn_add_worker_to_report"),
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Add ASHA Worker to ${activeSection.title}", fontWeight = FontWeight.SemiBold)
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search ASHA name, Sr. No. or village...") },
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
                                .testTag("settings_workers_search_input"),
                        )
                    }
                }

                if (filteredWorkers.isEmpty()) {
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
                                    text = if (sectionWorkers.isEmpty()) "No ASHA workers yet" else "No matching ASHA worker",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Tap 'Add ASHA Worker' above to add a worker.",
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
                        items(filteredWorkers, key = { it.idKey }) { item ->
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_worker_card_${item.idKey}")
                                    .clickable { workerToEdit = item },
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.primaryContainer),
                                        ) {
                                            Text(
                                                text = item.serialNo.toString().padStart(2, '0'),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = MonoNumeralFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                            )
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontFamily = DevanagariFontFamily,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = item.subtitle,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                        ) {
                                            Text(
                                                text = formatRupees(item.totalAmount),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = MonoNumeralFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                            )
                                        }
                                    }

                                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        FilledTonalButton(
                                            onClick = { workerToEdit = item },
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1.3f)
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_btn_edit_worker_${item.idKey}"),
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = if (item is ManagedWorkerItem.Headwise) "Edit Name / Village" else "Edit Name / Info",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                            )
                                        }

                                        OutlinedButton(
                                            onClick = { workerToDelete = item },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, MedicalRedError.copy(alpha = 0.45f)),
                                            modifier = Modifier
                                                .weight(0.9f)
                                                .heightIn(min = 48.dp)
                                                .testTag("settings_btn_delete_worker_${item.idKey}"),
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
        AddWorkerForReportDialog(
            section = activeSection,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, village, flag ->
                showAddDialog = false
                when (activeSection) {
                    ReportWorkSection.MONTHLY -> onAddMonthlyWorker(name, flag)
                    ReportWorkSection.EXTRA_MONEY -> onAddExtraWorker(name, flag)
                    ReportWorkSection.HEADWISE -> onAddHeadwiseWorker(name, village, flag)
                }
            },
        )
    }

    workerToEdit?.let { item ->
        EditWorkerForReportDialog(
            item = item,
            onDismiss = { workerToEdit = null },
            onSave = { name, village, applyPreset ->
                workerToEdit = null
                when (item) {
                    is ManagedWorkerItem.Monthly -> {
                        val updated = item.entity.copy(ashaName = name)
                        onUpdateMonthlyWorker(if (applyPreset) updated.withStandardFixedOnly() else updated)
                    }
                    is ManagedWorkerItem.Extra -> {
                        val updated = item.entity.copy(ashaName = name)
                        onUpdateExtraWorker(if (applyPreset) updated.withPreset(true) else updated)
                    }
                    is ManagedWorkerItem.Headwise -> {
                        val updated = item.entity.copy(
                            ashaName = name,
                            villageName = village.ifBlank { item.entity.villageName },
                        )
                        onUpdateHeadwiseWorker(if (applyPreset) updated.withPreset(true) else updated)
                    }
                }
            },
        )
    }

    workerToDelete?.let { item ->
        AlertDialog(
            onDismissRequest = { workerToDelete = null },
            title = { Text("Delete ASHA Worker?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove #${item.serialNo} ${item.name} from ${activeSection?.title ?: "report"}? Remaining workers will be automatically renumbered.",
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        workerToDelete = null
                        when (item) {
                            is ManagedWorkerItem.Monthly -> onDeleteMonthlyWorker(item.entity)
                            is ManagedWorkerItem.Extra -> onDeleteExtraWorker(item.entity)
                            is ManagedWorkerItem.Headwise -> onDeleteHeadwiseWorker(item.entity)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalRedError),
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { workerToDelete = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun AddWorkerForReportDialog(
    section: ReportWorkSection,
    onDismiss: () -> Unit,
    onConfirm: (name: String, village: String, flag: Boolean) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("Shendurwada") }
    var flag by remember { mutableStateOf(true) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Worker • ${section.title}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ASHA Worker Full Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (section == ReportWorkSection.HEADWISE) {
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        label = { Text("Village / Sub-Centre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (section) {
                            ReportWorkSection.MONTHLY -> "Start with ₹2,000 Fixed"
                            ReportWorkSection.EXTRA_MONEY -> "Full ₹5,000 + ₹5,000 (VHND)"
                            ReportWorkSection.HEADWISE -> "Full ₹5,000 + ₹5,000 (VHND ₹600)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = flag, onCheckedChange = { flag = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), village.trim(), flag)
                    }
                },
                enabled = name.isNotBlank(),
            ) {
                Text("Add Worker")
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
private fun EditWorkerForReportDialog(
    item: ManagedWorkerItem,
    onDismiss: () -> Unit,
    onSave: (name: String, village: String, applyPreset: Boolean) -> Unit,
) {
    var name by remember(item.idKey) { mutableStateOf(item.name) }
    var village by remember(item.idKey) {
        mutableStateOf((item as? ManagedWorkerItem.Headwise)?.entity?.villageName ?: "")
    }
    var applyPreset by remember(item.idKey) { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Worker #${item.serialNo}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("ASHA Worker Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                if (item is ManagedWorkerItem.Headwise) {
                    OutlinedTextField(
                        value = village,
                        onValueChange = { village = it },
                        label = { Text("Village / Sub-Centre") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = when (item) {
                            is ManagedWorkerItem.Monthly -> "Reset to ₹2,000 Fixed Baseline"
                            is ManagedWorkerItem.Extra -> "Apply Full ₹10,000 Preset"
                            is ManagedWorkerItem.Headwise -> "Apply Full ₹10,000 Preset"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.weight(1f),
                    )
                    Switch(checked = applyPreset, onCheckedChange = { applyPreset = it })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name.trim(), village.trim(), applyPreset)
                    }
                },
                enabled = name.isNotBlank(),
            ) {
                Text("Save Changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
