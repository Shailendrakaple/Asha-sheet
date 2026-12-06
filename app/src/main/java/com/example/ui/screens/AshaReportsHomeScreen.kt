package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.ExtraMoneyReportEntity
import com.example.data.local.IncentiveReportEntity
import com.example.ui.components.formatRupees
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.MonoNumeralFontFamily

data class MonthOption(val englishName: String, val marathiName: String) {
    val displayLabel: String
        get() = "$englishName ($marathiName)"
}

val standardMonthsList = listOf(
    MonthOption("January", "जानेवारी"),
    MonthOption("February", "फेब्रुवारी"),
    MonthOption("March", "मार्च"),
    MonthOption("April", "एप्रिल"),
    MonthOption("May", "मे"),
    MonthOption("June", "जून"),
    MonthOption("July", "जुलै"),
    MonthOption("August", "ऑगस्ट"),
    MonthOption("September", "सप्टेंबर"),
    MonthOption("October", "आक्टोबर"),
    MonthOption("November", "नोव्हेंबर"),
    MonthOption("December", "डिसेंबर"),
)

val standardYearsList = listOf("2024", "2025", "2026", "2027", "2028")

@Composable
fun AshaReportsHomeScreen(
    activeReport: IncentiveReportEntity?,
    workers: List<AshaWorkerEntity>,
    extraMoneyReport: ExtraMoneyReportEntity?,
    extraMoneyRecords: List<ExtraMoneyRecordEntity>,
    onOpenMonthlyReport: () -> Unit,
    onOpenExtraMoney: () -> Unit,
    onOpenSettings: () -> Unit,
    onSelectMonthYear: (monthMarathi: String, year: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isMonthDropdownOpen by remember { mutableStateOf(false) }
    var isYearDropdownOpen by remember { mutableStateOf(false) }

    val currentMonthMarathi = activeReport?.monthName ?: "आक्टोबर"
    val currentYear = activeReport?.year ?: "2026"

    val currentMonthOption = remember(currentMonthMarathi) {
        standardMonthsList.firstOrNull {
            it.marathiName.equals(currentMonthMarathi, ignoreCase = true) ||
                it.englishName.equals(currentMonthMarathi, ignoreCase = true)
        } ?: MonthOption(currentMonthMarathi, currentMonthMarathi)
    }

    // Calculations for Report 1: Monthly Report
    val monthlyTotalWorkers = workers.size.coerceAtLeast(1)
    val monthlySubmittedWorkers = workers.count { it.totalIncentive > 0 }
    val monthlyProgress = (monthlySubmittedWorkers.toFloat() / monthlyTotalWorkers).coerceIn(0f, 1f)
    val monthlyTotalAmount = workers.sumOf { it.totalIncentive }

    // Calculations for Report 2: Extra Money
    val extraTotalWorkers = extraMoneyRecords.size.coerceAtLeast(1)
    val extraFilledWorkers = extraMoneyRecords.count { it.totalAllowance > 0 }
    val extraProgress = (extraFilledWorkers.toFloat() / extraTotalWorkers).coerceIn(0f, 1f)
    val extraTotalAmount = extraMoneyRecords.sumOf { it.totalAllowance }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Hero Row: Centered Teal Hospital Icon + Top-Right Settings Pill (matches mockup)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(68.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF0F766E)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.LocalHospital,
                    contentDescription = "ASHA Hospital Ledger",
                    tint = Color.White,
                    modifier = Modifier.size(36.dp),
                )
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)),
                shadowElevation = 1.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .testTag("home_settings_pill_button")
                    .clickable(onClick = onOpenSettings),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "Settings",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "ASHA reports",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = JakartaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 28.sp,
                letterSpacing = (-0.5).sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "आशा स्वयंसेविका मानधन प्रपत्र व अहवाल प्रणाली",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = DevanagariFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Month & Year Filter Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("home_filter_card"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Month Dropdown
                Column(modifier = Modifier.weight(1.3f)) {
                    Text(
                        text = "Month (महिना)",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = DevanagariFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isMonthDropdownOpen = true },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = currentMonthOption.displayLabel,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Select Month",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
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
                                        onSelectMonthYear(monthOpt.marathiName, currentYear)
                                    },
                                )
                            }
                        }
                    }
                }

                // Year Dropdown
                Column(modifier = Modifier.weight(0.9f)) {
                    Text(
                        text = "Year (वर्ष)",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = DevanagariFontFamily,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Box {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isYearDropdownOpen = true },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = currentYear,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = MonoNumeralFontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = "Select Year",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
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
                                        onSelectMonthYear(currentMonthMarathi, yr)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Report 1: 1. Monthly Report Card
        ReportNavigationCard(
            title = "1. Monthly Report",
            subtitle = "मासिक अहवाल",
            subtitleColor = Color(0xFF0D9488),
            description = "२७ अधिकृत रकाने मानधन प्रपत्र, रेकॉर्ड्स व रिपोर्ट",
            badgeColor = Color(0xFFD1FAE5),
            iconTint = Color(0xFF0F766E),
            badgeIcon = Icons.Filled.Assignment,
            progress = monthlyProgress,
            progressColor = Color(0xFF0F766E),
            statusPrefix = "$monthlySubmittedWorkers/$monthlyTotalWorkers submitted · ",
            statusAmount = formatRupees(monthlyTotalAmount),
            onClick = onOpenMonthlyReport,
            testTag = "card_open_monthly_report",
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Report 2: 2. Extra Money Card
        ReportNavigationCard(
            title = "2. Extra Money",
            subtitle = "वाढीव मानधन",
            subtitleColor = Color(0xFFD97706),
            description = "राज्य शासन मासिक वाढीव मानधन व इतर विशेष प्रोत्साहन प्रपत्र",
            badgeColor = Color(0xFFFEF3C7),
            iconTint = Color(0xFFD97706),
            badgeIcon = Icons.Filled.Payments,
            progress = extraProgress,
            progressColor = Color(0xFFD97706),
            statusPrefix = "$extraFilledWorkers/$extraTotalWorkers filled · ",
            statusAmount = formatRupees(extraTotalAmount),
            onClick = onOpenExtraMoney,
            testTag = "card_open_extra_money",
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun ReportNavigationCard(
    title: String,
    subtitle: String,
    subtitleColor: Color,
    description: String,
    badgeColor: Color,
    iconTint: Color,
    badgeIcon: ImageVector,
    progress: Float,
    progressColor: Color,
    statusPrefix: String,
    statusAmount: String,
    onClick: () -> Unit,
    testTag: String,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Left Icon Badge
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            // Center Content + Progress Bar + Two-tone Status
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = DevanagariFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    ),
                    color = subtitleColor,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = DevanagariFontFamily,
                        fontSize = 12.5.sp,
                        lineHeight = 17.sp,
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(modifier = Modifier.height(10.dp))

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = progressColor,
                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    strokeCap = StrokeCap.Round,
                )

                Spacer(modifier = Modifier.height(7.dp))

                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.SemiBold,
                            ),
                        ) {
                            append(statusPrefix)
                        }
                        withStyle(
                            SpanStyle(
                                color = progressColor,
                                fontWeight = FontWeight.Bold,
                            ),
                        ) {
                            append(statusAmount)
                        }
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = MonoNumeralFontFamily,
                        fontSize = 12.5.sp,
                    ),
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right Chevron
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                contentDescription = "Open $title",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.size(16.dp),
            )
        }
    }
}
