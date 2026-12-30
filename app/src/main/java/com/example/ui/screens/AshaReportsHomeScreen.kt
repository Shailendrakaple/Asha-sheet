package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.outlined.Assignment
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.ExtraMoneyReportEntity
import com.example.data.local.HeadwiseRecordEntity
import com.example.data.local.HeadwiseReportEntity
import com.example.data.local.IncentiveReportEntity
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.MedicalEmeraldSuccess
import com.example.ui.theme.MonoNumeralFontFamily
import com.example.ui.theme.VioletHeroEnd
import com.example.ui.theme.VioletHeroMid
import com.example.ui.theme.VioletHeroStart
import com.example.ui.theme.VioletSoft100
import com.example.ui.theme.VioletSoft200
import com.example.ui.theme.VioletSoft50
import kotlin.math.roundToInt

data class MonthOption(val englishName: String) {
    val displayLabel: String
        get() = englishName
}

val standardMonthsList = listOf(
    MonthOption("January"),
    MonthOption("February"),
    MonthOption("March"),
    MonthOption("April"),
    MonthOption("May"),
    MonthOption("June"),
    MonthOption("July"),
    MonthOption("August"),
    MonthOption("September"),
    MonthOption("October"),
    MonthOption("November"),
    MonthOption("December"),
)

val standardYearsList = listOf("2024", "2025", "2026", "2027", "2028")

enum class DashboardNavTab {
    HOME,
    REPORTS,
    ANALYTICS,
    SETTINGS,
}

@Composable
fun AshaReportsHomeScreen(
    activeReport: IncentiveReportEntity?,
    workers: List<AshaWorkerEntity>,
    extraMoneyReport: ExtraMoneyReportEntity?,
    extraMoneyRecords: List<ExtraMoneyRecordEntity>,
    headwiseReport: HeadwiseReportEntity?,
    headwiseRecords: List<HeadwiseRecordEntity>,
    onOpenMonthlyReport: () -> Unit,
    onOpenExtraMoney: () -> Unit,
    onOpenHeadwiseReport: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMonthYear: (month: String, year: String) -> Unit,
    onOpenAnalytics: () -> Unit = {},
    onQuickOpenWorker: (Long) -> Unit = { onOpenMonthlyReport() },
    modifier: Modifier = Modifier,
) {
    var isMonthDropdownOpen by remember { mutableStateOf(false) }
    var isYearDropdownOpen by remember { mutableStateOf(false) }

    val currentMonthName = activeReport?.monthName ?: "October"
    val currentYear = activeReport?.year ?: "2026"
    val phcName = activeReport?.phcName?.ifBlank { "Shendurwada" } ?: "Shendurwada"

    val currentMonthOption = remember(currentMonthName) {
        standardMonthsList.firstOrNull {
            it.englishName.equals(currentMonthName, ignoreCase = true)
        } ?: MonthOption(currentMonthName)
    }

    // Report 1 calculations
    val monthlyTotalWorkers = workers.size.coerceAtLeast(1)
    val monthlySubmittedWorkers = workers.count { it.totalIncentive > 0 }
    val monthlyTotalAmount = workers.sumOf { it.totalIncentive }

    // Report 2 calculations
    val extraTotalWorkers = extraMoneyRecords.size.coerceAtLeast(1)
    val extraFilledWorkers = extraMoneyRecords.count { it.totalAllowance > 0 }
    val extraTotalAmount = extraMoneyRecords.sumOf { it.totalAllowance }

    // Report 3 calculations
    val headwiseTotalWorkers = headwiseRecords.size.coerceAtLeast(1)
    val headwiseFilledWorkers = headwiseRecords.count { it.totalAllowance > 0 }
    val headwiseTotalAmount = headwiseRecords.sumOf { it.totalAllowance }

    val totalSlots = workers.size + extraMoneyRecords.size + headwiseRecords.size
    val totalFilledSlots = monthlySubmittedWorkers + extraFilledWorkers + headwiseFilledWorkers
    val overallProgress = if (totalSlots == 0) 0f else (totalFilledSlots.toFloat() / totalSlots).coerceIn(0f, 1f)
    val overallPercent = (overallProgress * 100f).roundToInt()
    val combinedTotal = monthlyTotalAmount + extraTotalAmount + headwiseTotalAmount

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            DashboardBottomNavBar(
                activeTab = DashboardNavTab.HOME,
                onSelectHome = {},
                onSelectReports = onOpenMonthlyReport,
                onSelectAnalytics = onOpenAnalytics,
                onSelectSettings = onOpenSettings,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 18.dp),
        ) {
            // Top Greeting Header with App Logo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.size(44.dp),
                ) {
                    Image(
                        painter = painterResource(R.drawable.asha_app_logo),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hello,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "PHC $phcName",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = JakartaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            letterSpacing = (-0.5).sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // "Your Reports" Header + Period Filter Chips (like "Your Accounts" + "+ Add")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Your Reports",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JakartaFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { isMonthDropdownOpen = true }
                                .testTag("home_month_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = currentMonthOption.displayLabel.take(3),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Select Month",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = isMonthDropdownOpen,
                            onDismissRequest = { isMonthDropdownOpen = false },
                        ) {
                            standardMonthsList.forEach { monthOpt ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = monthOpt.displayLabel,
                                            fontFamily = DevanagariFontFamily,
                                            fontWeight = if (monthOpt == currentMonthOption) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                    onClick = {
                                        isMonthDropdownOpen = false
                                        onSelectMonthYear(monthOpt.englishName, currentYear)
                                    },
                                )
                            }
                        }
                    }

                    Box {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable { isYearDropdownOpen = true }
                                .testTag("home_year_chip"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = currentYear,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Select Year",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }

                        DropdownMenu(
                            expanded = isYearDropdownOpen,
                            onDismissRequest = { isYearDropdownOpen = false },
                        ) {
                            standardYearsList.forEach { yr ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = yr,
                                            fontFamily = MonoNumeralFontFamily,
                                            fontWeight = if (yr == currentYear) FontWeight.Bold else FontWeight.Normal,
                                        )
                                    },
                                    onClick = {
                                        isYearDropdownOpen = false
                                        onSelectMonthYear(currentMonthName, yr)
                                    },
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Horizontal Gradient Cards Carousel (3 Official Reports)
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "card_monthly") {
                    HeroReportGradientCard(
                        badgeText = "1. Monthly Report",
                        subtitle = "$currentMonthName $currentYear • 27 Cols",
                        amountText = formatRupees(monthlyTotalAmount),
                        footerText = "$monthlySubmittedWorkers/$monthlyTotalWorkers submitted",
                        gradientColors = listOf(VioletHeroStart, VioletHeroMid, VioletHeroEnd),
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        onClick = onOpenMonthlyReport,
                        testTag = "card_open_monthly_report",
                    )
                }
                item(key = "card_extra") {
                    HeroReportGradientCard(
                        badgeText = "2. Extra Money",
                        subtitle = "${extraMoneyReport?.monthName ?: currentMonthName} • State Govt",
                        amountText = formatRupees(extraTotalAmount),
                        footerText = "$extraFilledWorkers/$extraTotalWorkers filled",
                        gradientColors = listOf(Color(0xFF5B21B6), Color(0xFF4338CA), Color(0xFF312E81)),
                        icon = Icons.Filled.Payments,
                        onClick = onOpenExtraMoney,
                        testTag = "card_open_extra_money",
                    )
                }
                item(key = "card_headwise") {
                    HeroReportGradientCard(
                        badgeText = "3. Headwise Report",
                        subtitle = "${headwiseReport?.monthName ?: currentMonthName} • 44 ASHA",
                        amountText = formatRupees(headwiseTotalAmount),
                        footerText = "$headwiseFilledWorkers/$headwiseTotalWorkers filled",
                        gradientColors = listOf(Color(0xFF4F46E5), Color(0xFF3730A3), Color(0xFF1E1B4B)),
                        icon = Icons.Filled.AccountBalance,
                        onClick = onOpenHeadwiseReport,
                        testTag = "card_open_headwise_report",
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // "Monthly Progress" Bar (matches "Monthly Balance 68%" in mockup)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .testTag("home_filter_card"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Monthly Submission",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "$overallPercent%",
                        style = MaterialTheme.typography.titleSmall,
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(VioletSoft50),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(overallProgress.coerceAtLeast(0.04f))
                            .height(10.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(VioletHeroStart, VioletHeroEnd),
                                ),
                            ),
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Quick Workers Strip (matches "Send Money To" circle row)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Quick Entry ASHA",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "All ${workers.size} →",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenMonthlyReport)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    workers.take(6).forEach { worker ->
                        val initials = worker.ashaName
                            .split(" ")
                            .filter { it.isNotBlank() }
                            .take(2)
                            .joinToString("") { it.first().uppercaseChar().toString() }
                            .ifEmpty { "${worker.serialNo}" }
                        val firstName = worker.ashaName.substringBefore(" ")
                        QuickCircleAvatarItem(
                            initials = initials,
                            label = firstName,
                            onClick = { onQuickOpenWorker(worker.id) },
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Disbursement Overview Donut Card
            DisbursementOverviewCard(
                combinedTotal = combinedTotal,
                monthlyAmount = monthlyTotalAmount,
                extraAmount = extraTotalAmount,
                headwiseAmount = headwiseTotalAmount,
                monthLabel = "$currentMonthName $currentYear",
                modifier = Modifier.padding(horizontal = 20.dp),
            )
        }
    }
}

@Composable
private fun HeroReportGradientCard(
    badgeText: String,
    subtitle: String,
    amountText: String,
    footerText: String,
    gradientColors: List<Color>,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
) {
    Box(
        modifier = Modifier
            .width(268.dp)
            .height(152.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors = gradientColors))
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.08f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.92f, size.height * 0.15f),
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.45f,
                    center = Offset(size.width * 0.12f, size.height * 0.92f),
                )
            }
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(18.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.78f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = MonoNumeralFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                    ),
                    color = Color.White,
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.18f),
                ) {
                    Text(
                        text = footerText,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCircleAvatarItem(
    initials: String,
    label: String,
    onClick: () -> Unit,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                fontFamily = JakartaFontFamily,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun DisbursementOverviewCard(
    combinedTotal: Int,
    monthlyAmount: Int,
    extraAmount: Int,
    headwiseAmount: Int,
    monthLabel: String,
    modifier: Modifier = Modifier,
) {
    val safeTotal = combinedTotal.coerceAtLeast(1).toFloat()
    val monthlyPct = ((monthlyAmount / safeTotal) * 100f).roundToInt()
    val extraPct = ((extraAmount / safeTotal) * 100f).roundToInt()
    val headwisePct = if (combinedTotal == 0) 0 else (100 - monthlyPct - extraPct).coerceAtLeast(0)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Disbursement Overview",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = monthLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Box(
                    modifier = Modifier.size(124.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeWidth = 22.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(inset, inset)

                        // Track circle
                        drawArc(
                            color = VioletSoft50,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                        )

                        if (combinedTotal > 0) {
                            var start = -90f
                            val segments = listOf(
                                monthlyAmount.toFloat() to VioletHeroMid,
                                extraAmount.toFloat() to VioletSoft200,
                                headwiseAmount.toFloat() to VioletSoft100,
                            )
                            segments.forEach { (value, color) ->
                                val sweep = (value / safeTotal) * 360f
                                if (sweep > 0.5f) {
                                    drawArc(
                                        color = color,
                                        startAngle = start,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
                                    )
                                    start += sweep
                                }
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = formatRupees(combinedTotal),
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = MonoNumeralFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                        )
                        Text(
                            text = "This Month",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OverviewLegendRow(
                        color = VioletHeroMid,
                        label = "Monthly",
                        percentText = "${if (combinedTotal == 0) 0 else monthlyPct}%",
                    )
                    OverviewLegendRow(
                        color = VioletSoft200,
                        label = "Extra Money",
                        percentText = "${if (combinedTotal == 0) 0 else extraPct}%",
                    )
                    OverviewLegendRow(
                        color = VioletSoft100,
                        label = "Headwise",
                        percentText = "${if (combinedTotal == 0) 0 else headwisePct}%",
                    )
                }
            }
        }
    }
}

@Composable
private fun OverviewLegendRow(
    color: Color,
    label: String,
    percentText: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(
            text = percentText,
            style = MaterialTheme.typography.labelMedium,
            fontFamily = MonoNumeralFontFamily,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
internal fun DashboardBottomNavBar(
    activeTab: DashboardNavTab,
    onSelectHome: () -> Unit,
    onSelectReports: () -> Unit,
    onSelectAnalytics: () -> Unit,
    onSelectSettings: () -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BottomNavItem(
                    label = "Home",
                    icon = if (activeTab == DashboardNavTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                    selected = activeTab == DashboardNavTab.HOME,
                    onClick = onSelectHome,
                    testTag = "bottom_nav_home",
                )
                BottomNavItem(
                    label = "Reports",
                    icon = if (activeTab == DashboardNavTab.REPORTS) Icons.AutoMirrored.Filled.Assignment else Icons.AutoMirrored.Outlined.Assignment,
                    selected = activeTab == DashboardNavTab.REPORTS,
                    onClick = onSelectReports,
                    testTag = "bottom_nav_reports",
                )
                BottomNavItem(
                    label = "Analytics",
                    icon = if (activeTab == DashboardNavTab.ANALYTICS) Icons.Filled.BarChart else Icons.Outlined.BarChart,
                    selected = activeTab == DashboardNavTab.ANALYTICS,
                    onClick = onSelectAnalytics,
                    testTag = "bottom_nav_analytics",
                )
                BottomNavItem(
                    label = "Settings",
                    icon = if (activeTab == DashboardNavTab.SETTINGS) Icons.Filled.Person else Icons.Outlined.Person,
                    selected = activeTab == DashboardNavTab.SETTINGS,
                    onClick = onSelectSettings,
                    testTag = "bottom_nav_settings",
                )
            }
        }
    }
}

@Composable
private fun BottomNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 4.dp),
    ) {
        Box(
            modifier = Modifier
                .size(width = 34.dp, height = 28.dp)
                .clip(RoundedCornerShape(9.dp))
                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
