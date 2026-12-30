package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.HeadwiseRecordEntity
import com.example.data.model.ActivityGroup
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily
import com.example.ui.theme.VioletHeroEnd
import com.example.ui.theme.VioletHeroMid
import com.example.ui.theme.VioletHeroStart
import com.example.ui.theme.VioletSoft50
import kotlin.math.roundToInt

private data class ChartBarBucket(
    val label: String,
    val amount: Int,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    workers: List<AshaWorkerEntity>,
    extraMoneyRecords: List<ExtraMoneyRecordEntity>,
    headwiseRecords: List<HeadwiseRecordEntity>,
    onBack: () -> Unit,
    onOpenHome: () -> Unit,
    onOpenMonthlyReport: () -> Unit,
    onOpenExtraMoney: () -> Unit,
    onOpenHeadwiseReport: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenWorker: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val monthlyTotal = remember(workers) { workers.sumOf { it.totalIncentive } }
    val extraTotal = remember(extraMoneyRecords) { extraMoneyRecords.sumOf { it.totalAllowance } }
    val headwiseTotal = remember(headwiseRecords) { headwiseRecords.sumOf { it.totalAllowance } }
    val combinedTotal = monthlyTotal + extraTotal + headwiseTotal

    val totalWorkers = workers.size + extraMoneyRecords.size + headwiseRecords.size
    val totalSubmitted = workers.count { it.totalIncentive > 0 } +
        extraMoneyRecords.count { it.totalAllowance > 0 } +
        headwiseRecords.count { it.totalAllowance > 0 }
    val completionPct = if (totalWorkers == 0) 0 else ((totalSubmitted.toFloat() / totalWorkers) * 100f).roundToInt()

    val barBuckets = remember(workers, extraTotal, headwiseTotal) {
        val fixed = workers.sumOf { it.groupTotal(ActivityGroup.FIX_REGULAR) }
        val child = workers.sumOf { it.groupTotal(ActivityGroup.RI_ACTIVITY) + it.groupTotal(ActivityGroup.CHILD_HEALTH) }
        val mother = workers.sumOf {
            it.groupTotal(ActivityGroup.MOTHER_HEALTH) + it.groupTotal(ActivityGroup.NCD_ACTIVITY)
        }
        val fp = workers.sumOf { it.groupTotal(ActivityGroup.RKSK) + it.groupTotal(ActivityGroup.FP_ACTIVITY) }
        val disease = workers.sumOf {
            it.groupTotal(ActivityGroup.NTEP) + it.groupTotal(ActivityGroup.LEPROSY) +
                it.groupTotal(ActivityGroup.MALARIA) + it.groupTotal(ActivityGroup.OTHER)
        }
        listOf(
            ChartBarBucket("Fixed", fixed),
            ChartBarBucket("Child", child),
            ChartBarBucket("Mother", mother),
            ChartBarBucket("FP", fp),
            ChartBarBucket("Disease", disease),
            ChartBarBucket("Extra", extraTotal),
            ChartBarBucket("Head", headwiseTotal),
        )
    }

    val maxBarAmount = remember(barBuckets) {
        barBuckets.maxOfOrNull { it.amount }?.coerceAtLeast(1) ?: 1
    }

    val recentWorkers = remember(workers) {
        val filled = workers.filter { it.totalIncentive > 0 }.sortedByDescending { it.totalIncentive }
        if (filled.isNotEmpty()) filled.take(5) else workers.take(5)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("analytics_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
                title = {
                    Text(
                        text = "Analytics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                },
            )
        },
        bottomBar = {
            DashboardBottomNavBar(
                activeTab = DashboardNavTab.ANALYTICS,
                onSelectHome = onOpenHome,
                onSelectReports = onOpenMonthlyReport,
                onSelectAnalytics = {},
                onSelectSettings = onOpenSettings,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            // 1. Total Disbursed + 7-Column Capsule Bar Chart (matches Analytics mockup)
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column {
                            Text(
                                text = "Total Disbursed",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatRupees(combinedTotal),
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 28.sp,
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MedicalEmeraldSuccess.copy(alpha = 0.14f),
                            ) {
                                Text(
                                    text = "$completionPct% filled",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MedicalEmeraldSuccess,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$totalSubmitted/$totalWorkers entries",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // 7 Vertical Capsule Gradient Bars
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(132.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        barBuckets.forEach { bucket ->
                            val ratio = if (combinedTotal == 0) 0.18f else (bucket.amount.toFloat() / maxBarAmount).coerceIn(0.14f, 1f)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom,
                                modifier = Modifier.weight(1f),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(22.dp)
                                        .height(104.dp),
                                    contentAlignment = Alignment.BottomCenter,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height((104f * ratio).dp)
                                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp, bottomStart = 4.dp, bottomEnd = 4.dp))
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(VioletHeroStart, VioletHeroMid, VioletSoft50),
                                                ),
                                            ),
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = bucket.label,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            // 2. Categories Row (3 Cards: Monthly [Featured Purple], Extra, Headwise)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Categories",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnalyticsCategoryCard(
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        amount = formatRupees(monthlyTotal),
                        title = "Monthly",
                        featured = true,
                        onClick = onOpenMonthlyReport,
                        modifier = Modifier.weight(1f),
                    )
                    AnalyticsCategoryCard(
                        icon = Icons.Filled.Payments,
                        amount = formatRupees(extraTotal),
                        title = "Extra",
                        featured = false,
                        onClick = onOpenExtraMoney,
                        modifier = Modifier.weight(1f),
                    )
                    AnalyticsCategoryCard(
                        icon = Icons.Filled.AccountBalance,
                        amount = formatRupees(headwiseTotal),
                        title = "Headwise",
                        featured = false,
                        onClick = onOpenHeadwiseReport,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 3. Recent Entries / Top Payouts Card (matches "Recent Transactions")
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Recent Worker Payouts",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "See All",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenMonthlyReport)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }

                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        recentWorkers.forEachIndexed { index, worker ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 56.dp)
                                    .clickable { onOpenWorker(worker.id) }
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "${worker.serialNo}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = MonoNumeralFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = worker.ashaName,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = DevanagariFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = "Monthly Incentive",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Text(
                                    text = formatRupees(worker.totalIncentive),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = if (worker.totalIncentive > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            if (index < recentWorkers.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun AnalyticsCategoryCard(
    icon: ImageVector,
    amount: String,
    title: String,
    featured: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color.Transparent,
        border = if (featured) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = if (featured) 4.dp else 1.dp,
        modifier = modifier
            .heightIn(min = 104.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (featured) {
                    Brush.verticalGradient(listOf(VioletHeroStart, VioletHeroEnd))
                } else {
                    Brush.verticalGradient(listOf(Color.White, Color.White))
                },
            )
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (featured) Color.White else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp),
            )
            Text(
                text = amount,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = MonoNumeralFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (featured) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = if (featured) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}
