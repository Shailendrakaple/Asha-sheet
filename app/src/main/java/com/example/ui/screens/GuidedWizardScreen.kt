package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AshaWorkerEntity
import com.example.data.model.ActivityGroup
import com.example.data.model.IncentiveField
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalAmberTertiary
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

enum class WizardStage(
    val stageTitle: String,
    val subtitle: String,
    val groups: List<ActivityGroup>,
) {
    STAGE_FIXED(
        stageTitle = "1. Fixed Regular",
        subtitle = "Standard ₹2,000 monthly activities",
        groups = listOf(ActivityGroup.FIX_REGULAR),
    ),
    STAGE_CHILD(
        stageTitle = "2. Child Health & RI",
        subtitle = "Immunizations, HBNC, HBYC & IFA syrup",
        groups = listOf(ActivityGroup.RI_ACTIVITY, ActivityGroup.CHILD_HEALTH),
    ),
    STAGE_MOTHER(
        stageTitle = "3. Mother Health",
        subtitle = "JSY ANC, deliveries, women IFA & NCD",
        groups = listOf(ActivityGroup.MOTHER_HEALTH),
    ),
    STAGE_FP_RKSK(
        stageTitle = "4. FP & RKSK",
        subtitle = "Antara, PPIUCD, 2/3 year gap & adolescent baithaks",
        groups = listOf(ActivityGroup.RKSK, ActivityGroup.FP_ACTIVITY),
    ),
    STAGE_DISEASE_OTHER(
        stageTitle = "5. Disease & Flexipool",
        subtitle = "NTEP TB, Leprosy, Malaria, Vardhini & Flexipool",
        groups = listOf(ActivityGroup.NTEP, ActivityGroup.LEPROSY, ActivityGroup.MALARIA, ActivityGroup.OTHER),
    );

    val allFields: List<IncentiveField>
        get() = groups.flatMap { it.fields }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidedWizardScreen(
    worker: AshaWorkerEntity,
    workerIndex: Int,
    totalWorkers: Int,
    onBack: () -> Unit,
    onPreviousWorker: () -> Unit,
    onNextWorker: () -> Unit,
    onUpdateWorker: (AshaWorkerEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    var currentStageIndex by remember(worker.id) { mutableIntStateOf(0) }
    val stages = WizardStage.entries
    val currentStage = stages[currentStageIndex]

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("wizard_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                            modifier = Modifier.size(34.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "${worker.serialNo}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = MonoNumeralFontFamily,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                        Column {
                            Text(
                                text = worker.ashaName,
                                style = MaterialTheme.typography.titleMedium,
                                fontFamily = DevanagariFontFamily,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "Worker ${workerIndex + 1} of $totalWorkers  •  Stage ${currentStageIndex + 1} of 5",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    IconButton(
                        onClick = onPreviousWorker,
                        enabled = workerIndex > 0,
                        modifier = Modifier.testTag("wizard_prev_worker_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = stringResource(R.string.action_previous_worker),
                            tint = if (workerIndex > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        )
                    }
                    IconButton(
                        onClick = onNextWorker,
                        enabled = workerIndex < totalWorkers - 1,
                        modifier = Modifier.testTag("wizard_next_worker_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = stringResource(R.string.action_next_worker),
                            tint = if (workerIndex < totalWorkers - 1) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        )
                    }
                },
            )
        },
        bottomBar = {
            WizardBottomActionBar(
                currentStageIndex = currentStageIndex,
                totalStages = stages.size,
                workerIndex = workerIndex,
                totalWorkers = totalWorkers,
                onPreviousStage = {
                    if (currentStageIndex > 0) currentStageIndex--
                },
                onNextStage = {
                    if (currentStageIndex < stages.lastIndex) {
                        currentStageIndex++
                    } else if (workerIndex < totalWorkers - 1) {
                        onNextWorker()
                        currentStageIndex = 0
                    } else {
                        onBack()
                    }
                },
                onQuickApplyFixed = {
                    onUpdateWorker(worker.withStandardFixedOnly())
                },
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Stage Step Indicator Bar
            StageStepHeader(
                stages = stages,
                currentStageIndex = currentStageIndex,
                onSelectStage = { currentStageIndex = it },
            )

            // Worker Summary Sticky Pill
            WorkerSummaryStrip(
                worker = worker,
                currentStage = currentStage,
            )

            // Content Area with Slide Animation
            AnimatedContent(
                targetState = currentStage,
                transitionSpec = {
                    if (targetState.ordinal > initialState.ordinal) {
                        slideInHorizontally { width -> width } togetherWith
                            slideOutHorizontally { width -> -width }
                    } else {
                        slideInHorizontally { width -> -width } togetherWith
                            slideOutHorizontally { width -> width }
                    }
                },
                label = "WizardStageTransition",
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) { stage ->
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item(key = "stage_card_header") {
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = stage.stageTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = stage.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    stage.groups.forEach { group ->
                        item(key = "group_header_${group.name}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp, bottom = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 4.dp, height = 16.dp)
                                            .background(Color(group.accentHex), RoundedCornerShape(2.dp)),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = group.shortTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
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

                        items(group.fields, key = { it.name }) { field ->
                            WizardActivityCard(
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
        }
    }
}

@Composable
private fun StageStepHeader(
    stages: List<WizardStage>,
    currentStageIndex: Int,
    onSelectStage: (Int) -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            stages.forEachIndexed { index, stage ->
                val isActive = index == currentStageIndex
                val isDone = index < currentStageIndex

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = when {
                        isActive -> MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)
                        isDone -> MedicalEmeraldSuccess.copy(alpha = 0.12f)
                        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                    },
                    border = BorderStroke(
                        width = if (isActive) 1.5.dp else 1.dp,
                        color = when {
                            isActive -> MaterialTheme.colorScheme.primary
                            isDone -> MedicalEmeraldSuccess.copy(alpha = 0.5f)
                            else -> MaterialTheme.colorScheme.outline
                        },
                    ),
                    modifier = Modifier
                        .clickable { onSelectStage(index) }
                        .testTag("wizard_step_chip_$index"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isDone) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MedicalEmeraldSuccess,
                                modifier = Modifier.size(14.dp),
                            )
                        }
                        Text(
                            text = stage.stageTitle,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                            color = when {
                                isActive -> MaterialTheme.colorScheme.primary
                                isDone -> MedicalEmeraldSuccess
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkerSummaryStrip(
    worker: AshaWorkerEntity,
    currentStage: WizardStage,
) {
    val stageSum = currentStage.allFields.sumOf { worker.getValue(it) }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "This Stage: ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatRupees(stageSum),
                    style = MaterialTheme.typography.labelLarge,
                    fontFamily = MonoNumeralFontFamily,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Worker Total: ",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatRupees(worker.totalIncentive),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoNumeralFontFamily,
                    color = MedicalAmberTertiary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("wizard_worker_total_strip"),
                )
            }
        }
    }
}

@Composable
private fun WizardActivityCard(
    field: IncentiveField,
    value: Int,
    onValueChange: (Int) -> Unit,
) {
    var rawText by remember(field, value) { mutableStateOf(value.toString()) }
    val isNonZero = value > 0

    // Quick multiplier presets depending on the unit rate
    val quickPresets = remember(field) {
        val step = field.rateStep
        if (field.isFixedRegular) {
            listOf(0, step)
        } else {
            listOf(0, step, step * 2, step * 3, step * 4).distinct().filter { it <= 2500 }
        }
    }

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isNonZero) 1.5.dp else 1.dp,
            color = if (isNonZero) MaterialTheme.colorScheme.primary.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
        ),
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
                        text = field.shortLabel,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = "${field.pdfHeader}  •  ${field.rateLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                // Numeric Stepper
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val next = (value - field.rateStep).coerceAtLeast(0)
                            rawText = next.toString()
                            onValueChange(next)
                        },
                        enabled = value > 0,
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("wizard_dec_${field.name.lowercase()}"),
                    ) {
                        Icon(
                            Icons.Filled.Remove,
                            contentDescription = stringResource(R.string.cd_decrease_amount),
                            modifier = Modifier.size(18.dp),
                        )
                    }

                    OutlinedTextField(
                        value = rawText,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(5)
                            rawText = digits
                            onValueChange(digits.toIntOrNull() ?: 0)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                        ),
                        textStyle = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = MonoNumeralFontFamily,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = if (isNonZero) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        ),
                        modifier = Modifier
                            .width(80.dp)
                            .testTag("wizard_input_${field.name.lowercase()}"),
                    )

                    FilledTonalIconButton(
                        onClick = {
                            val next = (value + field.rateStep).coerceAtMost(99999)
                            rawText = next.toString()
                            onValueChange(next)
                        },
                        modifier = Modifier
                            .size(42.dp)
                            .testTag("wizard_inc_${field.name.lowercase()}"),
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = stringResource(R.string.cd_increase_amount),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Quick Single-Tap Rate Multiplier Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                quickPresets.forEach { preset ->
                    val isSelected = value == preset
                    val label = when {
                        preset == 0 -> "₹0"
                        preset == field.rateStep -> "1x ₹$preset"
                        preset % field.rateStep == 0 -> "${preset / field.rateStep}x ₹$preset"
                        else -> "₹$preset"
                    }

                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            rawText = preset.toString()
                            onValueChange(preset)
                        },
                        label = {
                            Text(
                                text = label,
                                fontFamily = MonoNumeralFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.height(32.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardBottomActionBar(
    currentStageIndex: Int,
    totalStages: Int,
    workerIndex: Int,
    totalWorkers: Int,
    onPreviousStage: () -> Unit,
    onNextStage: () -> Unit,
    onQuickApplyFixed: () -> Unit,
) {
    val isFirstStage = currentStageIndex == 0
    val isLastStage = currentStageIndex == totalStages - 1
    val isLastWorker = workerIndex == totalWorkers - 1

    Surface(
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (!isFirstStage) {
                OutlinedButton(
                    onClick = onPreviousStage,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("wizard_prev_stage_button"),
                ) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Prev Stage")
                }
            } else {
                FilledTonalButton(
                    onClick = onQuickApplyFixed,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                        contentColor = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("wizard_quick_fixed_button"),
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Fixed ₹2,000")
                }
            }

            Button(
                onClick = onNextStage,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLastStage) MedicalEmeraldSuccess else MaterialTheme.colorScheme.primary,
                    contentColor = if (isLastStage) Color.White else MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("wizard_next_stage_button"),
            ) {
                Text(
                    text = when {
                        !isLastStage -> "Next Stage (${currentStageIndex + 2}/5)"
                        !isLastWorker -> "Done • Next Worker →"
                        else -> "Finish Refill & Review"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                )
                Spacer(Modifier.width(6.dp))
                Icon(
                    imageVector = if (isLastStage && isLastWorker) Icons.Filled.Done else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                )
            }
        }
    }
}
