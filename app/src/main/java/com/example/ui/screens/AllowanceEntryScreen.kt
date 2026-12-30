package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.HeadwiseRecordEntity
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily
import com.example.ui.theme.VioletHeroEnd
import com.example.ui.theme.VioletHeroMid
import com.example.ui.theme.VioletHeroStart
import com.example.ui.theme.VioletSoft50
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun ExtraMoneyEntryScreen(
    record: ExtraMoneyRecordEntity,
    workerIndex: Int,
    totalWorkers: Int,
    onBack: () -> Unit,
    onPreviousWorker: () -> Unit,
    onNextWorker: () -> Unit,
    onSaveAndNext: (ExtraMoneyRecordEntity) -> Unit,
    onDeleteWorker: (ExtraMoneyRecordEntity) -> Unit,
    onAutoSave: (ExtraMoneyRecordEntity) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var autoAdvanceOnPreset by remember { mutableStateOf(true) }

    var infoVal by remember(record.id) { mutableIntStateOf(record.infoReportAmount) }
    var vhncVal by remember(record.id) { mutableIntStateOf(record.vhncMeetingAmount) }
    var vhndVal by remember(record.id) { mutableIntStateOf(record.vhndAmount) }
    var phcVal by remember(record.id) { mutableIntStateOf(record.phcMeetingAmount) }
    var covidVal by remember(record.id) { mutableIntStateOf(record.covidDutyAmount) }
    var extraVal by remember(record.id) { mutableIntStateOf(record.additionalHonorarium) }

    val baseSum = infoVal + vhncVal + vhndVal + phcVal + covidVal
    val totalSum = baseSum + extraVal

    fun buildUpdatedRecord(): ExtraMoneyRecordEntity = record.copy(
        infoReportAmount = infoVal.coerceAtLeast(0),
        vhncMeetingAmount = vhncVal.coerceAtLeast(0),
        vhndAmount = vhndVal.coerceAtLeast(0),
        phcMeetingAmount = phcVal.coerceAtLeast(0),
        covidDutyAmount = covidVal.coerceAtLeast(0),
        additionalHonorarium = extraVal.coerceAtLeast(0),
    )

    fun flushIfChanged() {
        val current = buildUpdatedRecord()
        if (current != record) {
            onAutoSave(current)
        }
    }

    LaunchedEffect(record.id, infoVal, vhncVal, vhndVal, phcVal, covidVal, extraVal) {
        val current = buildUpdatedRecord()
        if (current != record) {
            delay(250L)
            onAutoSave(current)
        }
    }

    BackHandler {
        flushIfChanged()
        onBack()
    }

    fun applyPreset(info: Int, vhnc: Int, vhnd: Int, phc: Int, covid: Int, extra: Int) {
        infoVal = info
        vhncVal = vhnc
        vhndVal = vhnd
        phcVal = phc
        covidVal = covid
        extraVal = extra
        val updated = record.copy(
            infoReportAmount = info,
            vhncMeetingAmount = vhnc,
            vhndAmount = vhnd,
            phcMeetingAmount = phc,
            covidDutyAmount = covid,
            additionalHonorarium = extra,
        )
        if (autoAdvanceOnPreset) {
            onSaveAndNext(updated)
        } else {
            onAutoSave(updated)
        }
    }

    AllowanceEntryScaffold(
        headerTitle = "Extra Money Entry",
        serialNo = record.serialNo,
        workerName = record.ashaName,
        subtitle = "Extra Money • ASHA ${workerIndex + 1} of $totalWorkers",
        workerIndex = workerIndex,
        totalWorkers = totalWorkers,
        baseSum = baseSum,
        extraSum = extraVal,
        totalSum = totalSum,
        recordId = record.id,
        autoAdvanceOnPreset = autoAdvanceOnPreset,
        onToggleAutoAdvance = { autoAdvanceOnPreset = it },
        onExtraSliderChange = { extraVal = it },
        onBack = {
            flushIfChanged()
            onBack()
        },
        onPreviousWorker = {
            flushIfChanged()
            onPreviousWorker()
        },
        onNextWorker = {
            flushIfChanged()
            onNextWorker()
        },
        onRequestDelete = { showDeleteDialog = true },
        onApplyFull = { applyPreset(3050, 525, 600, 325, 500, 5000) },
        onApplyNoVhnd = { applyPreset(3050, 525, 0, 325, 500, 5000) },
        onApplyClearZero = { applyPreset(0, 0, 0, 0, 0, 0) },
        onSaveAndNext = { onSaveAndNext(buildUpdatedRecord()) },
        saveTestTag = "btn_save_next_extra",
        modifier = modifier,
    ) {
        AllowanceNumericField(
            label = "1. Info & Report Compilation (₹3,050)",
            value = infoVal,
            onValueChange = { infoVal = it },
            testTag = "input_extra_info",
        )
        AllowanceNumericField(
            label = "2. VHNC Meeting (₹525)",
            value = vhncVal,
            onValueChange = { vhncVal = it },
            testTag = "input_extra_vhnc",
        )
        AllowanceNumericField(
            label = "3. VHND / UHND (₹600 or ₹0)",
            value = vhndVal,
            onValueChange = { vhndVal = it },
            testTag = "input_extra_vhnd",
        )
        AllowanceNumericField(
            label = "4. PHC Monthly Meeting (₹325)",
            value = phcVal,
            onValueChange = { phcVal = it },
            testTag = "input_extra_phc",
        )
        AllowanceNumericField(
            label = "5. COVID / Other Duty (₹500)",
            value = covidVal,
            onValueChange = { covidVal = it },
            testTag = "input_extra_covid",
        )
        AllowanceNumericField(
            label = "Additional Extra Honorarium (₹5,000)",
            value = extraVal,
            onValueChange = { extraVal = it },
            testTag = "input_extra_additional",
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Remove ASHA Worker?") },
            text = { Text("Are you sure you want to remove ${record.ashaName} from the Extra Money report?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteWorker(record)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
fun HeadwiseEntryScreen(
    record: HeadwiseRecordEntity,
    workerIndex: Int,
    totalWorkers: Int,
    onBack: () -> Unit,
    onPreviousWorker: () -> Unit,
    onNextWorker: () -> Unit,
    onSaveAndNext: (HeadwiseRecordEntity) -> Unit,
    onDeleteWorker: (HeadwiseRecordEntity) -> Unit,
    onAutoSave: (HeadwiseRecordEntity) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    var autoAdvanceOnPreset by remember { mutableStateOf(true) }

    var villageText by remember(record.id) { mutableStateOf(record.villageName) }
    var infoVal by remember(record.id) { mutableIntStateOf(record.infoReportAmount) }
    var vhncVal by remember(record.id) { mutableIntStateOf(record.vhncMeetingAmount) }
    var vhndVal by remember(record.id) { mutableIntStateOf(record.vhndAmount) }
    var phcVal by remember(record.id) { mutableIntStateOf(record.phcMeetingAmount) }
    var covidVal by remember(record.id) { mutableIntStateOf(record.covidDutyAmount) }
    var extraVal by remember(record.id) { mutableIntStateOf(record.additionalHonorarium) }

    val baseSum = infoVal + vhncVal + vhndVal + phcVal + covidVal
    val totalSum = baseSum + extraVal

    fun buildUpdatedRecord(): HeadwiseRecordEntity = record.copy(
        villageName = villageText.trim().ifBlank { record.villageName },
        infoReportAmount = infoVal.coerceAtLeast(0),
        vhncMeetingAmount = vhncVal.coerceAtLeast(0),
        vhndAmount = vhndVal.coerceAtLeast(0),
        phcMeetingAmount = phcVal.coerceAtLeast(0),
        covidDutyAmount = covidVal.coerceAtLeast(0),
        additionalHonorarium = extraVal.coerceAtLeast(0),
    )

    fun flushIfChanged() {
        val current = buildUpdatedRecord()
        if (current != record) {
            onAutoSave(current)
        }
    }

    LaunchedEffect(record.id, villageText, infoVal, vhncVal, vhndVal, phcVal, covidVal, extraVal) {
        val current = buildUpdatedRecord()
        if (current != record) {
            delay(250L)
            onAutoSave(current)
        }
    }

    BackHandler {
        flushIfChanged()
        onBack()
    }

    fun applyPreset(info: Int, vhnc: Int, vhnd: Int, phc: Int, covid: Int, extra: Int) {
        infoVal = info
        vhncVal = vhnc
        vhndVal = vhnd
        phcVal = phc
        covidVal = covid
        extraVal = extra
        val updated = record.copy(
            villageName = villageText.trim().ifBlank { record.villageName },
            infoReportAmount = info,
            vhncMeetingAmount = vhnc,
            vhndAmount = vhnd,
            phcMeetingAmount = phc,
            covidDutyAmount = covid,
            additionalHonorarium = extra,
        )
        if (autoAdvanceOnPreset) {
            onSaveAndNext(updated)
        } else {
            onAutoSave(updated)
        }
    }

    AllowanceEntryScaffold(
        headerTitle = "Headwise Entry",
        serialNo = record.serialNo,
        workerName = record.ashaName,
        subtitle = "${record.villageName} • ASHA ${workerIndex + 1} of $totalWorkers",
        workerIndex = workerIndex,
        totalWorkers = totalWorkers,
        baseSum = baseSum,
        extraSum = extraVal,
        totalSum = totalSum,
        recordId = record.id,
        autoAdvanceOnPreset = autoAdvanceOnPreset,
        onToggleAutoAdvance = { autoAdvanceOnPreset = it },
        onExtraSliderChange = { extraVal = it },
        onBack = {
            flushIfChanged()
            onBack()
        },
        onPreviousWorker = {
            flushIfChanged()
            onPreviousWorker()
        },
        onNextWorker = {
            flushIfChanged()
            onNextWorker()
        },
        onRequestDelete = { showDeleteDialog = true },
        onApplyFull = { applyPreset(3050, 525, 600, 325, 500, 5000) },
        onApplyNoVhnd = { applyPreset(3050, 525, 0, 325, 500, 5000) },
        onApplyClearZero = { applyPreset(0, 0, 0, 0, 0, 0) },
        onSaveAndNext = { onSaveAndNext(buildUpdatedRecord()) },
        saveTestTag = "btn_save_next_headwise",
        modifier = modifier,
    ) {
        OutlinedTextField(
            value = villageText,
            onValueChange = { villageText = it },
            label = { Text("Village Name") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("input_headwise_village"),
        )
        AllowanceNumericField(
            label = "1. Info & Report Compilation (₹3,050)",
            value = infoVal,
            onValueChange = { infoVal = it },
            testTag = "input_headwise_info",
        )
        AllowanceNumericField(
            label = "2. VHNC Meeting (₹525)",
            value = vhncVal,
            onValueChange = { vhncVal = it },
            testTag = "input_headwise_vhnc",
        )
        AllowanceNumericField(
            label = "3. VHND / UHND (₹600 or ₹0)",
            value = vhndVal,
            onValueChange = { vhndVal = it },
            testTag = "input_headwise_vhnd",
        )
        AllowanceNumericField(
            label = "4. PHC Monthly Meeting (₹325)",
            value = phcVal,
            onValueChange = { phcVal = it },
            testTag = "input_headwise_phc",
        )
        AllowanceNumericField(
            label = "5. COVID / Other Duty (₹500)",
            value = covidVal,
            onValueChange = { covidVal = it },
            testTag = "input_headwise_covid",
        )
        AllowanceNumericField(
            label = "Additional Extra Honorarium (₹5,000)",
            value = extraVal,
            onValueChange = { extraVal = it },
            testTag = "input_headwise_additional",
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Remove ASHA Worker?") },
            text = { Text("Are you sure you want to remove ${record.ashaName} (${record.villageName}) from the Headwise report?") },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteWorker(record)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                ) {
                    Text("Remove")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun AllowanceEntryScaffold(
    headerTitle: String,
    serialNo: Int,
    workerName: String,
    subtitle: String,
    workerIndex: Int,
    totalWorkers: Int,
    baseSum: Int,
    extraSum: Int,
    totalSum: Int,
    recordId: Long,
    autoAdvanceOnPreset: Boolean,
    onToggleAutoAdvance: (Boolean) -> Unit,
    onExtraSliderChange: (Int) -> Unit,
    onBack: () -> Unit,
    onPreviousWorker: () -> Unit,
    onNextWorker: () -> Unit,
    onRequestDelete: () -> Unit,
    onApplyFull: () -> Unit,
    onApplyNoVhnd: () -> Unit,
    onApplyClearZero: () -> Unit,
    onSaveAndNext: () -> Unit,
    saveTestTag: String,
    modifier: Modifier = Modifier,
    fieldsContent: @Composable () -> Unit,
) {
    val isLastWorker = workerIndex >= totalWorkers - 1

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            // Curved Royal Violet Header (matches Screen 3 "Send Money" header in mockup)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .background(Brush.linearGradient(listOf(VioletHeroStart, VioletHeroMid, VioletHeroEnd)))
                    .drawBehind {
                        drawCircle(
                            color = Color.White.copy(alpha = 0.08f),
                            radius = size.height * 0.85f,
                            center = Offset(size.width * 0.9f, size.height * 0.2f),
                        )
                    }
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("btn_entry_back"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to list",
                                tint = Color.White,
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = headerTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onPreviousWorker,
                            enabled = workerIndex > 0,
                            modifier = Modifier.testTag("btn_entry_prev_worker"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous customer",
                                tint = if (workerIndex > 0) Color.White else Color.White.copy(alpha = 0.35f),
                            )
                        }
                        IconButton(
                            onClick = onNextWorker,
                            enabled = !isLastWorker,
                            modifier = Modifier.testTag("btn_entry_next_worker"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next customer",
                                tint = if (!isLastWorker) Color.White else Color.White.copy(alpha = 0.35f),
                            )
                        }
                        IconButton(
                            onClick = onRequestDelete,
                            modifier = Modifier.testTag("btn_entry_delete_worker"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Remove customer",
                                tint = Color.White.copy(alpha = 0.9f),
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_entry_done_list"),
                    ) {
                        Text("List", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = onSaveAndNext,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White,
                        ),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag(saveTestTag),
                    ) {
                        Text(
                            text = if (isLastWorker) "Save & Finish" else "Save & Next Customer →",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = recordId,
            transitionSpec = {
                (slideInHorizontally(tween(200)) { it / 4 } + fadeIn(tween(180))) togetherWith
                    (slideOutHorizontally(tween(160)) { -it / 4 } + fadeOut(tween(140)))
            },
            label = "allowance_entry_slide",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { _ ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. Customer Account Card (matches "From Account: Visa •••• 4821")
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$serialNo",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = MonoNumeralFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = workerName,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                // 2. Amount + Slider + Speedy Fill Presets Card (matches "Amount: $150.00" + slider + chips)
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bolt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "Amount & Speedy Fill",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = "1-Tap Auto Next",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Switch(
                                    checked = autoAdvanceOnPreset,
                                    onCheckedChange = onToggleAutoAdvance,
                                    modifier = Modifier.testTag("switch_auto_next_preset"),
                                )
                            }
                        }

                        Text(
                            text = formatRupees(totalSum),
                            style = MaterialTheme.typography.displaySmall.copy(
                                fontFamily = MonoNumeralFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 34.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "Base ₹$baseSum + Extra ₹$extraSum",
                            style = MaterialTheme.typography.labelMedium,
                            fontFamily = MonoNumeralFontFamily,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )

                        Slider(
                            value = extraSum.coerceIn(0, 10000).toFloat(),
                            onValueChange = { raw ->
                                val snapped = ((raw / 500f).roundToInt() * 500).coerceIn(0, 10000)
                                onExtraSliderChange(snapped)
                            },
                            valueRange = 0f..10000f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = VioletSoft50,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = baseSum == 5000 && extraSum == 5000,
                                onClick = onApplyFull,
                                label = { Text("Full ₹10,000", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chip_preset_full"),
                            )
                            FilterChip(
                                selected = baseSum == 4400 && extraSum == 5000,
                                onClick = onApplyNoVhnd,
                                label = { Text("No VHND ₹9,400", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MedicalAmberTertiary.copy(alpha = 0.2f),
                                    selectedLabelColor = MedicalAmberTertiary,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chip_preset_no_vhnd"),
                            )
                            FilterChip(
                                selected = totalSum == 0,
                                onClick = onApplyClearZero,
                                label = { Text("Clear ₹0", fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MedicalEmeraldSuccess.copy(alpha = 0.16f),
                                    selectedLabelColor = MedicalEmeraldSuccess,
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                ),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("chip_preset_clear_zero"),
                            )
                        }
                    }
                }

                // 3. Headwise Breakdown Amounts Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "Headwise Breakdown Amounts",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        fieldsContent()
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun AllowanceNumericField(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    testTag: String,
) {
    var rawText by remember(testTag, value) { mutableStateOf(value.toString()) }

    OutlinedTextField(
        value = rawText,
        onValueChange = { input ->
            val digits = input.filter { it.isDigit() }.take(6)
            rawText = digits
            onValueChange(digits.toIntOrNull() ?: 0)
        },
        label = { Text(label) },
        prefix = { Text("₹ ", fontFamily = MonoNumeralFontFamily) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontFamily = MonoNumeralFontFamily,
            fontWeight = FontWeight.SemiBold,
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
    )
}
