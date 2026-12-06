package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AshaWorkerEntity
import com.example.data.model.ActivityGroup
import com.example.data.model.IncentiveField
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MonoNumeralFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkerRefillScreen(
    worker: AshaWorkerEntity,
    workerIndex: Int,
    totalWorkers: Int,
    showBackButton: Boolean,
    onBack: () -> Unit,
    onPreviousWorker: () -> Unit,
    onNextWorker: () -> Unit,
    onUpdateWorker: (AshaWorkerEntity) -> Unit,
    onDeleteWorker: (AshaWorkerEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (showBackButton) {
        BackHandler(onBack = onBack)
    }

    var selectedGroup by remember { mutableStateOf<ActivityGroup?>(null) }
    var nameDraft by remember(worker.id) { mutableStateOf(worker.ashaName) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(worker.id, worker.ashaName) {
        if (nameDraft != worker.ashaName) {
            nameDraft = worker.ashaName
        }
    }

    val visibleGroups = remember(selectedGroup) {
        if (selectedGroup == null) ActivityGroup.entries else listOf(selectedGroup!!)
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("editor_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                            )
                        }
                    }
                },
                title = {
                    Column {
                        Text(
                            text = "Sr. #${worker.serialNo}  •  ${worker.ashaName}",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = DevanagariFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "Worker ${workerIndex + 1} of $totalWorkers",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onPreviousWorker,
                        enabled = workerIndex > 0,
                        modifier = Modifier.testTag("editor_prev_worker_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.action_previous_worker),
                        )
                    }
                    IconButton(
                        onClick = onNextWorker,
                        enabled = workerIndex < totalWorkers - 1,
                        modifier = Modifier.testTag("editor_next_worker_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.action_next_worker),
                        )
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("editor_delete_worker_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete_worker),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "worker_identity_card") {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = "WORKER TOTAL INCENTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = formatRupees(worker.totalIncentive),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontFamily = MonoNumeralFontFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.testTag("editor_worker_total"),
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                AssistChip(
                                    onClick = { onUpdateWorker(worker.withStandardFixedOnly()) },
                                    label = { Text("Reset Fixed") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.AutoFixHigh,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    modifier = Modifier.testTag("editor_reset_fixed_chip"),
                                )
                                AssistChip(
                                    onClick = { onUpdateWorker(worker.withAllZero()) },
                                    label = { Text("Zero") },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.RestartAlt,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    },
                                    modifier = Modifier.testTag("editor_zero_all_chip"),
                                )
                            }
                        }

                        OutlinedTextField(
                            value = nameDraft,
                            onValueChange = { updated ->
                                nameDraft = updated
                                if (updated.isNotBlank()) {
                                    onUpdateWorker(worker.copy(ashaName = updated))
                                }
                            },
                            label = { Text("ASHA Name (आशा स्वंयसेविका नाव)") },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DevanagariFontFamily,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_name_input"),
                        )
                    }
                }
            }

            item(key = "group_filter_chips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedGroup == null,
                        onClick = { selectedGroup = null },
                        label = { Text("All (27)") },
                    )
                    ActivityGroup.entries.forEach { group ->
                        val gSum = worker.groupTotal(group)
                        FilterChip(
                            selected = selectedGroup == group,
                            onClick = {
                                selectedGroup = if (selectedGroup == group) null else group
                            },
                            label = {
                                Text(
                                    text = if (gSum > 0) "${group.shortTitle} • ₹$gSum" else group.shortTitle,
                                )
                            },
                        )
                    }
                }
            }

            visibleGroups.forEach { group ->
                item(key = "group_header_${group.name}") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(width = 4.dp, height = 18.dp)
                                    .background(Color(group.accentHex), RoundedCornerShape(4.dp)),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = group.pdfHeader,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                        Text(
                            text = formatRupees(worker.groupTotal(group)),
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = MonoNumeralFontFamily,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }

                items(group.fields, key = { "${worker.id}_${it.name}" }) { field ->
                    ActivityFieldRefillRow(
                        field = field,
                        value = worker.getValue(field),
                        onValueChange = { newVal ->
                            onUpdateWorker(worker.withValue(field, newVal))
                        },
                    )
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove ASHA Worker?") },
            text = {
                Text(
                    text = "Remove ${worker.ashaName} from this monthly sheet? Remaining workers will be renumbered automatically.",
                    fontFamily = DevanagariFontFamily,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteWorker(worker)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                    ),
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun ActivityFieldRefillRow(
    field: IncentiveField,
    value: Int,
    onValueChange: (Int) -> Unit,
) {
    var textValue by remember(field, value) { mutableStateOf(value.toString()) }
    val isNonZero = value > 0

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (isNonZero) {
            MaterialTheme.colorScheme.surface
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.72f)
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isNonZero) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = field.shortLabel,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = field.rateLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilledTonalIconButton(
                    onClick = {
                        val next = (value - field.rateStep).coerceAtLeast(0)
                        textValue = next.toString()
                        onValueChange(next)
                    },
                    enabled = value > 0,
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("dec_${field.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Remove,
                        contentDescription = stringResource(R.string.cd_decrease_amount),
                        modifier = Modifier.size(18.dp),
                    )
                }

                OutlinedTextField(
                    value = textValue,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(5)
                        textValue = digits
                        onValueChange(digits.toIntOrNull() ?: 0)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = if (isNonZero) FontWeight.Bold else FontWeight.Normal,
                        textAlign = TextAlign.Center,
                    ),
                    modifier = Modifier
                        .width(78.dp)
                        .testTag("input_${field.name.lowercase()}"),
                )

                FilledTonalIconButton(
                    onClick = {
                        val next = (value + field.rateStep).coerceAtMost(99999)
                        textValue = next.toString()
                        onValueChange(next)
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .testTag("inc_${field.name.lowercase()}"),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.cd_increase_amount),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}
