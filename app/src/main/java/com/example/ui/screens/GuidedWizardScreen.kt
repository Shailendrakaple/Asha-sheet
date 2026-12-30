package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.R
import com.example.data.local.AshaWorkerEntity
import com.example.data.model.ActivityGroup
import com.example.data.model.IncentiveField
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily

private enum class WizardStage(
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
        stageTitle = "3. Mother Health & NCD",
        subtitle = "JSY ANC, deliveries, women IFA, MAA, Aayushman & NCD",
        groups = listOf(ActivityGroup.MOTHER_HEALTH, ActivityGroup.NCD_ACTIVITY),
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
    ),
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
    val currentStage = stages[currentStageIndex.coerceIn(0, stages.lastIndex)]
    val listState = rememberLazyListState()

    LaunchedEffect(worker.id, currentStageIndex) {
        listState.scrollToItem(0)
    }

    val isFirstStage = currentStageIndex == 0
    val isLastStage = currentStageIndex == stages.lastIndex
    val isLastWorker = workerIndex >= totalWorkers - 1

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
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
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = "${worker.serialNo}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Column {
                                Text(
                                    text = worker.ashaName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = DevanagariFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "Worker ${workerIndex + 1} of $totalWorkers  •  Stage ${currentStageIndex + 1} of ${stages.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
                            enabled = !isLastWorker,
                            modifier = Modifier.testTag("wizard_next_worker_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = stringResource(R.string.action_next_worker),
                                tint = if (!isLastWorker) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            )
                        }
                    },
                )

                StageStepHeader(
                    stages = stages,
                    currentStageIndex = currentStageIndex,
                    worker = worker,
                    onSelectStage = { currentStageIndex = it },
                )

                WorkerSummaryStrip(
                    stageTitle = currentStage.stageTitle,
                    stageTotal = currentStage.groups.sumOf { worker.groupTotal(it) },
                    workerTotal = worker.totalIncentive,
                )
            }
        },
        bottomBar = {
            WizardBottomActionBar(
                isFirstStage = isFirstStage,
                isLastStage = isLastStage,
                isLastWorker = isLastWorker,
                currentStageIndex = currentStageIndex,
                totalStages = stages.size,
                onPrevOrQuickFixed = {
                    if (isFirstStage) {
                        onUpdateWorker(worker.withStandardFixedOnly())
                    } else {
                        currentStageIndex = (currentStageIndex - 1).coerceAtLeast(0)
                    }
                },
                onNextOrFinish = {
                    if (!isLastStage) {
                        currentStageIndex = (currentStageIndex + 1).coerceAtMost(stages.lastIndex)
                    } else if (!isLastWorker) {
                        onNextWorker()
                    } else {
                        onBack()
                    }
                },
            )
        },
    ) { innerPadding ->
        AnimatedContent(
            targetState = currentStageIndex,
            transitionSpec = {
                if (targetState >= initialState) {
                    (slideInHorizontally { it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { -it / 4 } + fadeOut())
                } else {
                    (slideInHorizontally { -it / 4 } + fadeIn()) togetherWith
                        (slideOutHorizontally { it / 4 } + fadeOut())
                }
            },
            label = "WizardStageTransition",
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) { stageIdx ->
            val stage = stages[stageIdx]
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item(key = "stage_header_${stage.name}") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = stage.stageTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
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
                                .padding(top = 6.dp, bottom = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(width = 4.dp, height = 16.dp)
                                        .background(Color(group.accentHex), RoundedCornerShape(2.dp)),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = group.shortTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(group.accentHex),
                                )
                            }
                            Text(
                                text = formatRupees(worker.groupTotal(group)),
                                style = MaterialTheme.typography.labelMedium,
                                fontFamily = MonoNumeralFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    items(group.fields, key = { it.name }) { field ->
                        WizardActivityCard(
                            field = field,
                            value = worker.getValue(field),
                            accentColor = Color(group.accentHex),
                            onValueChange = { newVal ->
                                onUpdateWorker(worker.withValue(field, newVal))
                            },
                        )
                    }
                }

                item(key = "wizard_bottom_spacer") {
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun StageStepHeader(
    stages: List<WizardStage>,
    currentStageIndex: Int,
    worker: AshaWorkerEntity,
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
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            stages.forEachIndexed { index, stage ->
                val isSelected = index == currentStageIndex
                val stageAmount = stage.groups.sumOf { worker.groupTotal(it) }
                val hasAmount = stageAmount > 0

                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectStage(index) },
                    label = {
                        Text(
                            text = stage.stageTitle,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        )
                    },
                    leadingIcon = if (hasAmount && !isSelected) {
                        {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Completed",
                                tint = MedicalEmeraldSuccess,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("wizard_step_chip_$index"),
                )
            }
        }
    }
}

@Composable
private fun WorkerSummaryStrip(
    stageTitle: String,
    stageTotal: Int,
    workerTotal: Int,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("wizard_worker_total_strip"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(
                    text = "This Stage",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatRupees(stageTotal),
                    style = MaterialTheme.typography.titleSmall,
                    fontFamily = MonoNumeralFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "Worker Total",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatRupees(workerTotal),
                    style = MaterialTheme.typography.titleMedium,
                    fontFamily = MonoNumeralFontFamily,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@Composable
private fun WizardActivityCard(
    field: IncentiveField,
    value: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit,
) {
    var rawText by remember(field.name, value) { mutableStateOf(value.toString()) }
    val step = field.rateStep
    val quickValues = remember(field.name) {
        if (field.isFixedRegular) {
            listOf(0, step)
        } else {
            listOf(0, step, step * 2, step * 3, step * 4)
        }
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = 1.dp,
            color = if (value > 0) accentColor.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = field.shortLabel,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${field.pdfHeader}  •  ${field.rateLabel}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                IconButton(
                    onClick = {
                        val next = (value - step).coerceAtLeast(0)
                        rawText = next.toString()
                        onValueChange(next)
                    },
                    enabled = value > 0,
                    modifier = Modifier.testTag("wizard_${field.name.lowercase()}_dec"),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Remove,
                                contentDescription = stringResource(R.string.cd_decrease_amount),
                                tint = if (value > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = rawText,
                    onValueChange = { input ->
                        val digits = input.filter { it.isDigit() }.take(6)
                        rawText = digits
                        onValueChange(digits.toIntOrNull() ?: 0)
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        color = if (value > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                    modifier = Modifier
                        .width(78.dp)
                        .testTag("wizard_${field.name.lowercase()}_input"),
                )

                IconButton(
                    onClick = {
                        val next = (value + step).coerceAtMost(99999)
                        rawText = next.toString()
                        onValueChange(next)
                    },
                    modifier = Modifier.testTag("wizard_${field.name.lowercase()}_inc"),
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        modifier = Modifier.size(32.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Add,
                                contentDescription = stringResource(R.string.cd_increase_amount),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                quickValues.forEachIndexed { multIdx, presetVal ->
                    val label = when {
                        presetVal == 0 -> "0"
                        field.isFixedRegular -> "₹$presetVal"
                        else -> "${multIdx}x (₹$presetVal)"
                    }
                    FilterChip(
                        selected = value == presetVal,
                        onClick = {
                            rawText = presetVal.toString()
                            onValueChange(presetVal)
                        },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = MonoNumeralFontFamily,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.16f),
                            selectedLabelColor = accentColor,
                        ),
                        modifier = Modifier.heightIn(min = 48.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun WizardBottomActionBar(
    isFirstStage: Boolean,
    isLastStage: Boolean,
    isLastWorker: Boolean,
    currentStageIndex: Int,
    totalStages: Int,
    onPrevOrQuickFixed: () -> Unit,
    onNextOrFinish: () -> Unit,
) {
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
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = onPrevOrQuickFixed,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag(if (isFirstStage) "wizard_quick_fixed_button" else "wizard_prev_stage_button"),
            ) {
                if (isFirstStage) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Fixed ₹2,000", fontWeight = FontWeight.SemiBold)
                } else {
                    Text("Prev Stage", fontWeight = FontWeight.SemiBold)
                }
            }

            val nextLabel = when {
                !isLastStage -> "Next Stage (${currentStageIndex + 2}/$totalStages)"
                !isLastWorker -> "Done • Next Worker →"
                else -> "Finish Refill & Review"
            }

            Button(
                onClick = onNextOrFinish,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLastStage) MedicalEmeraldSuccess else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 48.dp)
                    .testTag("wizard_next_stage_button"),
            ) {
                Text(
                    text = nextLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
