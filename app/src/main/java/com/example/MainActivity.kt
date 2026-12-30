package com.example

import android.content.ActivityNotFoundException
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.AppDatabase
import com.example.data.repository.ReportRepository
import com.example.pdf.PdfExportManager
import com.example.ui.AppTab
import com.example.ui.ReportViewModel
import com.example.ui.components.AddWorkerDialog
import com.example.ui.components.BulkRefillSheet
import com.example.ui.components.ChangeMonthYearDialog
import com.example.ui.components.NewMonthReportDialog
import com.example.ui.components.ReportSwitcherSheet
import androidx.activity.compose.BackHandler
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AshaReportsHomeScreen
import com.example.ui.screens.ExtraMoneyEntryScreen
import com.example.ui.screens.ExtraMoneyTabScreen
import com.example.ui.screens.GuidedWizardScreen
import com.example.ui.screens.HeadwiseEntryScreen
import com.example.ui.screens.HeadwiseReportTabScreen
import com.example.ui.screens.MonthlyReportHubScreen
import com.example.ui.screens.RatesAndSetupTabScreen
import com.example.ui.screens.SavedReportsTabScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.AshaSheetTheme
import com.example.ui.theme.DevanagariFontFamily

enum class AppScreen {
    HOME,
    ANALYTICS,
    MONTHLY_REPORT,
    EXTRA_MONEY,
    HEADWISE_REPORT,
    SETTINGS,
}

enum class MainPageTab(val title: String) {
    MONTHLY_REPORT("Monthly Report"),
    SAVED_SHEETS("Saved Sheets"),
    RATES_SETUP("Rates & Setup"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )
        val database = AppDatabase.getInstance(applicationContext)
        val repository = ReportRepository(database.reportDao())

        setContent {
            AshaSheetTheme {
                val vm: ReportViewModel = viewModel(
                    factory = ReportViewModel.Factory(application, repository),
                )
                MonthlyReportApp(viewModel = vm)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportApp(
    viewModel: ReportViewModel,
) {
    val context = LocalContext.current
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val activeReport by viewModel.activeReport.collectAsStateWithLifecycle()
    val workers by viewModel.workers.collectAsStateWithLifecycle()
    val selectedWorker by viewModel.selectedWorker.collectAsStateWithLifecycle()
    val activeSection by viewModel.activeTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val pdfPreviewState by viewModel.pdfPreviewState.collectAsStateWithLifecycle()
    val lastDownload by viewModel.lastDownload.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val isExporting by viewModel.isExporting.collectAsStateWithLifecycle()

    val extraMoneyReport by viewModel.extraMoneyReport.collectAsStateWithLifecycle()
    val extraMoneyRecords by viewModel.extraMoneyRecords.collectAsStateWithLifecycle()
    val selectedExtraRecord by viewModel.selectedExtraRecord.collectAsStateWithLifecycle()
    val extraMoneyPdfPreviewState by viewModel.extraMoneyPdfPreviewState.collectAsStateWithLifecycle()
    val extraMoneyLastDownload by viewModel.extraMoneyLastDownload.collectAsStateWithLifecycle()
    val isExtraMoneyExporting by viewModel.isExtraMoneyExporting.collectAsStateWithLifecycle()

    val headwiseReport by viewModel.headwiseReport.collectAsStateWithLifecycle()
    val headwiseRecords by viewModel.headwiseRecords.collectAsStateWithLifecycle()
    val selectedHeadwiseRecord by viewModel.selectedHeadwiseRecord.collectAsStateWithLifecycle()
    val headwisePdfPreviewState by viewModel.headwisePdfPreviewState.collectAsStateWithLifecycle()
    val headwiseLastDownload by viewModel.headwiseLastDownload.collectAsStateWithLifecycle()
    val isHeadwiseExporting by viewModel.isHeadwiseExporting.collectAsStateWithLifecycle()
    val customWorks by viewModel.customWorks.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf(AppScreen.HOME) }
    var selectedMainTab by remember { mutableStateOf(MainPageTab.MONTHLY_REPORT) }
    var showReportSwitcher by remember { mutableStateOf(false) }
    var showNewMonthDialog by remember { mutableStateOf(false) }
    var showMonthlyChangeMonthDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showBulkToolsSheet by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusMessage) {
        statusMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    val sharePdfAction: () -> Unit = {
        viewModel.preparePdfFileForAction { file, title ->
            val intent = PdfExportManager.createShareIntent(context, file, title)
            context.startActivity(intent)
        }
    }

    val openPdfAction: () -> Unit = {
        viewModel.preparePdfFileForAction { file, _ ->
            try {
                context.startActivity(PdfExportManager.createOpenIntent(context, file))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(
                    context,
                    "No external PDF viewer found; switch to PDF View to inspect or Share.",
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    val printPdfAction: () -> Unit = {
        viewModel.preparePdfFileForAction { file, title ->
            PdfExportManager.printPdf(context, file, "Monthly Report - $title")
        }
    }

    val shareExtraMoneyPdfAction: () -> Unit = {
        viewModel.prepareExtraMoneyPdfFileForAction { file, title ->
            val intent = PdfExportManager.createShareIntent(context, file, "Extra Money Report - $title")
            context.startActivity(intent)
        }
    }

    val openExtraMoneyPdfAction: () -> Unit = {
        viewModel.prepareExtraMoneyPdfFileForAction { file, _ ->
            try {
                context.startActivity(PdfExportManager.createOpenIntent(context, file))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "No external PDF viewer found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val printExtraMoneyPdfAction: () -> Unit = {
        viewModel.prepareExtraMoneyPdfFileForAction { file, title ->
            PdfExportManager.printPdf(context, file, "Extra Money - $title", isLandscape = false)
        }
    }

    val shareHeadwisePdfAction: () -> Unit = {
        viewModel.prepareHeadwisePdfFileForAction { file, title ->
            val intent = PdfExportManager.createShareIntent(context, file, "Headwise Report - $title")
            context.startActivity(intent)
        }
    }

    val openHeadwisePdfAction: () -> Unit = {
        viewModel.prepareHeadwisePdfFileForAction { file, _ ->
            try {
                context.startActivity(PdfExportManager.createOpenIntent(context, file))
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(context, "No external PDF viewer found", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val printHeadwisePdfAction: () -> Unit = {
        viewModel.prepareHeadwisePdfFileForAction { file, title ->
            PdfExportManager.printPdf(context, file, "Headwise Report - $title", isLandscape = true)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        when (currentScreen) {
            AppScreen.HOME -> {
                AshaReportsHomeScreen(
                    activeReport = activeReport,
                    workers = workers,
                    extraMoneyReport = extraMoneyReport,
                    extraMoneyRecords = extraMoneyRecords,
                    headwiseReport = headwiseReport,
                    headwiseRecords = headwiseRecords,
                    onOpenMonthlyReport = {
                        selectedMainTab = MainPageTab.MONTHLY_REPORT
                        currentScreen = AppScreen.MONTHLY_REPORT
                    },
                    onOpenExtraMoney = {
                        currentScreen = AppScreen.EXTRA_MONEY
                    },
                    onOpenHeadwiseReport = {
                        currentScreen = AppScreen.HEADWISE_REPORT
                    },
                    onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                    onSelectMonthYear = { month, year -> viewModel.updateReportMonthYear(month, year) },
                    onOpenAnalytics = { currentScreen = AppScreen.ANALYTICS },
                    onQuickOpenWorker = { workerId ->
                        selectedMainTab = MainPageTab.MONTHLY_REPORT
                        currentScreen = AppScreen.MONTHLY_REPORT
                        viewModel.openWorkerEditor(workerId)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            AppScreen.ANALYTICS -> {
                BackHandler { currentScreen = AppScreen.HOME }
                AnalyticsScreen(
                    workers = workers,
                    extraMoneyRecords = extraMoneyRecords,
                    headwiseRecords = headwiseRecords,
                    onBack = { currentScreen = AppScreen.HOME },
                    onOpenHome = { currentScreen = AppScreen.HOME },
                    onOpenMonthlyReport = {
                        selectedMainTab = MainPageTab.MONTHLY_REPORT
                        currentScreen = AppScreen.MONTHLY_REPORT
                    },
                    onOpenExtraMoney = { currentScreen = AppScreen.EXTRA_MONEY },
                    onOpenHeadwiseReport = { currentScreen = AppScreen.HEADWISE_REPORT },
                    onOpenSettings = { currentScreen = AppScreen.SETTINGS },
                    onOpenWorker = { workerId ->
                        selectedMainTab = MainPageTab.MONTHLY_REPORT
                        currentScreen = AppScreen.MONTHLY_REPORT
                        viewModel.openWorkerEditor(workerId)
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }

            AppScreen.SETTINGS -> {
                BackHandler { currentScreen = AppScreen.HOME }
                SettingsScreen(
                    activeReport = activeReport,
                    workerCount = workers.size,
                    grandTotal = workers.sumOf { it.totalIncentive },
                    customWorks = customWorks,
                    monthlyWorkers = workers,
                    extraMoneyReport = extraMoneyReport,
                    extraMoneyRecords = extraMoneyRecords,
                    headwiseReport = headwiseReport,
                    headwiseRecords = headwiseRecords,
                    onBack = { currentScreen = AppScreen.HOME },
                    onNavigateHome = { currentScreen = AppScreen.HOME },
                    onNavigateEntry = {
                        selectedMainTab = MainPageTab.MONTHLY_REPORT
                        currentScreen = AppScreen.MONTHLY_REPORT
                    },
                    onNavigateReport = { currentScreen = AppScreen.EXTRA_MONEY },
                    onNavigatePrint = { currentScreen = AppScreen.HEADWISE_REPORT },
                    onSaveHeader = viewModel::updateReportHeader,
                    onChangeMonthYear = viewModel::updateReportMonthYear,
                    onClearAllZero = viewModel::resetVariablesToZero,
                    onRestoreSample = viewModel::restoreDefaultSample,
                    onZeroAllDataAcrossReports = viewModel::zeroAllDataAcrossReports,
                    onAddWorker = { showAddWorkerDialog = true },
                    onAddMonthlyWorker = { name, applyFixed ->
                        viewModel.addWorker(name = name, applyStandardFixed = applyFixed, openEditor = false)
                    },
                    onUpdateMonthlyWorker = viewModel::updateWorker,
                    onDeleteMonthlyWorker = viewModel::deleteWorker,
                    onAddExtraWorker = viewModel::addExtraWorker,
                    onUpdateExtraWorker = viewModel::updateExtraRecord,
                    onDeleteExtraWorker = viewModel::deleteExtraWorker,
                    onAddHeadwiseWorker = viewModel::addHeadwiseWorker,
                    onUpdateHeadwiseWorker = viewModel::updateHeadwiseRecord,
                    onDeleteHeadwiseWorker = viewModel::deleteHeadwiseWorker,
                    onAddCustomWork = viewModel::addCustomWork,
                    onAddCustomWorkForReport = viewModel::addCustomWorkForReport,
                    onUpdateCustomWork = viewModel::updateCustomWork,
                    onDeleteCustomWork = viewModel::deleteCustomWork,
                    onResetCustomWorks = viewModel::resetCustomWorksToDefault,
                    onResetReportWorks = viewModel::resetReportWorksToDefault,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            AppScreen.EXTRA_MONEY -> {
                BackHandler { currentScreen = AppScreen.HOME }
                if (!isExpanded && selectedExtraRecord != null) {
                    val record = selectedExtraRecord!!
                    val idx = extraMoneyRecords.indexOfFirst { it.id == record.id }.coerceAtLeast(0)
                    ExtraMoneyEntryScreen(
                        record = record,
                        workerIndex = idx,
                        totalWorkers = extraMoneyRecords.size,
                        onBack = { viewModel.openExtraRecordEditor(null) },
                        onPreviousWorker = { viewModel.navigateExtraRecordRelative(-1) },
                        onNextWorker = { viewModel.navigateExtraRecordRelative(1) },
                        onSaveAndNext = viewModel::saveExtraRecordAndAdvance,
                        onDeleteWorker = viewModel::deleteExtraWorker,
                        onAutoSave = viewModel::updateExtraRecord,
                    )
                } else {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ),
                                navigationIcon = {
                                    IconButton(
                                        onClick = { currentScreen = AppScreen.HOME },
                                        modifier = Modifier.testTag("btn_back_to_home_from_extra"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back to ASHA Reports",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                },
                                title = {
                                    Text(
                                        text = "2. Extra Money",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                },
                                actions = {
                                    IconButton(
                                        onClick = { currentScreen = AppScreen.SETTINGS },
                                        modifier = Modifier.testTag("topbar_extra_settings_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Settings,
                                            contentDescription = stringResource(R.string.cd_settings),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                },
                            )
                        },
                    ) { innerPadding ->
                        val startSpeedyExtra: () -> Unit = {
                            val next = extraMoneyRecords.firstOrNull { it.totalAllowance == 0 }
                                ?: extraMoneyRecords.firstOrNull()
                            next?.let { viewModel.openExtraRecordEditor(it.id) }
                        }
                        if (isExpanded) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            ) {
                                ExtraMoneyTabScreen(
                                    report = extraMoneyReport,
                                    records = extraMoneyRecords,
                                    pdfPreviewState = extraMoneyPdfPreviewState,
                                    lastDownload = extraMoneyLastDownload,
                                    isExporting = isExtraMoneyExporting,
                                    onSelectRecord = viewModel::openExtraRecordEditor,
                                    onStartSpeedyEntry = startSpeedyExtra,
                                    onUpdateHeader = viewModel::updateExtraReportHeader,
                                    onApplyPresetAll = viewModel::applyExtraPresetToAll,
                                    onResetToPdfBaseline = viewModel::resetExtraMoneyToPdfBaseline,
                                    onAddWorker = viewModel::addExtraWorker,
                                    onRefreshPreview = viewModel::refreshExtraMoneyPdfPreview,
                                    onDownloadPdf = { viewModel.downloadExtraMoneyPdf() },
                                    onSharePdf = shareExtraMoneyPdfAction,
                                    onOpenPdf = openExtraMoneyPdfAction,
                                    onPrintPdf = printExtraMoneyPdfAction,
                                    onDismissDownloadBanner = viewModel::clearExtraMoneyDownloadBanner,
                                    modifier = Modifier.width(420.dp),
                                )
                                VerticalDivider(color = MaterialTheme.colorScheme.outline)
                                val detailRecord = selectedExtraRecord ?: extraMoneyRecords.firstOrNull()
                                if (detailRecord != null) {
                                    val idx = extraMoneyRecords.indexOfFirst { it.id == detailRecord.id }.coerceAtLeast(0)
                                    ExtraMoneyEntryScreen(
                                        record = detailRecord,
                                        workerIndex = idx,
                                        totalWorkers = extraMoneyRecords.size,
                                        onBack = { viewModel.openExtraRecordEditor(null) },
                                        onPreviousWorker = { viewModel.navigateExtraRecordRelative(-1) },
                                        onNextWorker = { viewModel.navigateExtraRecordRelative(1) },
                                        onSaveAndNext = viewModel::saveExtraRecordAndAdvance,
                                        onDeleteWorker = viewModel::deleteExtraWorker,
                                        onAutoSave = viewModel::updateExtraRecord,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        } else {
                            ExtraMoneyTabScreen(
                                report = extraMoneyReport,
                                records = extraMoneyRecords,
                                pdfPreviewState = extraMoneyPdfPreviewState,
                                lastDownload = extraMoneyLastDownload,
                                isExporting = isExtraMoneyExporting,
                                onSelectRecord = viewModel::openExtraRecordEditor,
                                onStartSpeedyEntry = startSpeedyExtra,
                                onUpdateHeader = viewModel::updateExtraReportHeader,
                                onApplyPresetAll = viewModel::applyExtraPresetToAll,
                                onResetToPdfBaseline = viewModel::resetExtraMoneyToPdfBaseline,
                                onAddWorker = viewModel::addExtraWorker,
                                onRefreshPreview = viewModel::refreshExtraMoneyPdfPreview,
                                onDownloadPdf = { viewModel.downloadExtraMoneyPdf() },
                                onSharePdf = shareExtraMoneyPdfAction,
                                onOpenPdf = openExtraMoneyPdfAction,
                                onPrintPdf = printExtraMoneyPdfAction,
                                onDismissDownloadBanner = viewModel::clearExtraMoneyDownloadBanner,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            )
                        }
                    }
                }
            }

            AppScreen.HEADWISE_REPORT -> {
                BackHandler { currentScreen = AppScreen.HOME }
                if (!isExpanded && selectedHeadwiseRecord != null) {
                    val record = selectedHeadwiseRecord!!
                    val idx = headwiseRecords.indexOfFirst { it.id == record.id }.coerceAtLeast(0)
                    HeadwiseEntryScreen(
                        record = record,
                        workerIndex = idx,
                        totalWorkers = headwiseRecords.size,
                        onBack = { viewModel.openHeadwiseRecordEditor(null) },
                        onPreviousWorker = { viewModel.navigateHeadwiseRecordRelative(-1) },
                        onNextWorker = { viewModel.navigateHeadwiseRecordRelative(1) },
                        onSaveAndNext = viewModel::saveHeadwiseRecordAndAdvance,
                        onDeleteWorker = viewModel::deleteHeadwiseWorker,
                        onAutoSave = viewModel::updateHeadwiseRecord,
                    )
                } else {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            TopAppBar(
                                colors = TopAppBarDefaults.topAppBarColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                ),
                                navigationIcon = {
                                    IconButton(
                                        onClick = { currentScreen = AppScreen.HOME },
                                        modifier = Modifier.testTag("btn_back_to_home_from_headwise"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back to ASHA Reports",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                },
                                title = {
                                    Text(
                                        text = "3. Headwise Report",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                },
                                actions = {
                                    IconButton(
                                        onClick = { currentScreen = AppScreen.SETTINGS },
                                        modifier = Modifier.testTag("topbar_headwise_settings_button"),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Settings,
                                            contentDescription = stringResource(R.string.cd_settings),
                                            tint = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                },
                            )
                        },
                    ) { innerPadding ->
                        val startSpeedyHeadwise: () -> Unit = {
                            val next = headwiseRecords.firstOrNull { it.totalAllowance == 0 }
                                ?: headwiseRecords.firstOrNull()
                            next?.let { viewModel.openHeadwiseRecordEditor(it.id) }
                        }
                        if (isExpanded) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            ) {
                                HeadwiseReportTabScreen(
                                    report = headwiseReport,
                                    records = headwiseRecords,
                                    pdfPreviewState = headwisePdfPreviewState,
                                    lastDownload = headwiseLastDownload,
                                    isExporting = isHeadwiseExporting,
                                    onSelectRecord = viewModel::openHeadwiseRecordEditor,
                                    onStartSpeedyEntry = startSpeedyHeadwise,
                                    onUpdateHeader = viewModel::updateHeadwiseReportHeader,
                                    onApplyPresetAll = viewModel::applyHeadwisePresetToAll,
                                    onResetToPdfBaseline = viewModel::resetHeadwiseToPdfBaseline,
                                    onAddWorker = viewModel::addHeadwiseWorker,
                                    onRefreshPreview = viewModel::refreshHeadwisePdfPreview,
                                    onDownloadPdf = { viewModel.downloadHeadwisePdf() },
                                    onSharePdf = shareHeadwisePdfAction,
                                    onOpenPdf = openHeadwisePdfAction,
                                    onPrintPdf = printHeadwisePdfAction,
                                    onDismissDownloadBanner = viewModel::clearHeadwiseDownloadBanner,
                                    modifier = Modifier.width(420.dp),
                                )
                                VerticalDivider(color = MaterialTheme.colorScheme.outline)
                                val detailRecord = selectedHeadwiseRecord ?: headwiseRecords.firstOrNull()
                                if (detailRecord != null) {
                                    val idx = headwiseRecords.indexOfFirst { it.id == detailRecord.id }.coerceAtLeast(0)
                                    HeadwiseEntryScreen(
                                        record = detailRecord,
                                        workerIndex = idx,
                                        totalWorkers = headwiseRecords.size,
                                        onBack = { viewModel.openHeadwiseRecordEditor(null) },
                                        onPreviousWorker = { viewModel.navigateHeadwiseRecordRelative(-1) },
                                        onNextWorker = { viewModel.navigateHeadwiseRecordRelative(1) },
                                        onSaveAndNext = viewModel::saveHeadwiseRecordAndAdvance,
                                        onDeleteWorker = viewModel::deleteHeadwiseWorker,
                                        onAutoSave = viewModel::updateHeadwiseRecord,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                            }
                        } else {
                            HeadwiseReportTabScreen(
                                report = headwiseReport,
                                records = headwiseRecords,
                                pdfPreviewState = headwisePdfPreviewState,
                                lastDownload = headwiseLastDownload,
                                isExporting = isHeadwiseExporting,
                                onSelectRecord = viewModel::openHeadwiseRecordEditor,
                                onStartSpeedyEntry = startSpeedyHeadwise,
                                onUpdateHeader = viewModel::updateHeadwiseReportHeader,
                                onApplyPresetAll = viewModel::applyHeadwisePresetToAll,
                                onResetToPdfBaseline = viewModel::resetHeadwiseToPdfBaseline,
                                onAddWorker = viewModel::addHeadwiseWorker,
                                onRefreshPreview = viewModel::refreshHeadwisePdfPreview,
                                onDownloadPdf = { viewModel.downloadHeadwisePdf() },
                                onSharePdf = shareHeadwisePdfAction,
                                onOpenPdf = openHeadwisePdfAction,
                                onPrintPdf = printHeadwisePdfAction,
                                onDismissDownloadBanner = viewModel::clearHeadwiseDownloadBanner,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(innerPadding),
                            )
                        }
                    }
                }
            }

            AppScreen.MONTHLY_REPORT -> {
                BackHandler { currentScreen = AppScreen.HOME }

                if (!isExpanded && selectedWorker != null) {
                    val worker = selectedWorker!!
                    val workerIdx = workers.indexOfFirst { it.id == worker.id }.coerceAtLeast(0)
                    GuidedWizardScreen(
                        worker = worker,
                        workerIndex = workerIdx,
                        totalWorkers = workers.size,
                        onBack = { viewModel.openWorkerEditor(null) },
                        onPreviousWorker = { viewModel.navigateWorkerRelative(-1) },
                        onNextWorker = { viewModel.navigateWorkerRelative(1) },
                        onUpdateWorker = { viewModel.updateWorker(it) },
                    )
                } else {
                    Scaffold(
                        contentWindowInsets = WindowInsets.safeDrawing,
                        containerColor = MaterialTheme.colorScheme.background,
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        topBar = {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = MaterialTheme.colorScheme.surface,
                                    ),
                                    navigationIcon = {
                                        IconButton(
                                            onClick = { currentScreen = AppScreen.HOME },
                                            modifier = Modifier.testTag("btn_back_to_home_from_monthly"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                contentDescription = "Back to ASHA Reports",
                                                tint = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    },
                                    title = {
                                        Text(
                                            text = "1. Monthly Report",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    },
                                    actions = {
                                        IconButton(
                                            onClick = { currentScreen = AppScreen.SETTINGS },
                                            modifier = Modifier.testTag("topbar_settings_button"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Settings,
                                                contentDescription = stringResource(R.string.cd_settings),
                                                tint = MaterialTheme.colorScheme.onSurface,
                                            )
                                        }
                                    },
                                )

                                PrimaryTabRow(
                                    selectedTabIndex = selectedMainTab.ordinal,
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary,
                                ) {
                                    MainPageTab.entries.forEach { tab ->
                                        val isSelected = selectedMainTab == tab
                                        Tab(
                                            selected = isSelected,
                                            onClick = { selectedMainTab = tab },
                                            modifier = Modifier.testTag("main_tab_${tab.name.lowercase()}"),
                                            text = {
                                                Text(
                                                    text = tab.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            },
                                        )
                                    }
                                }
                            }
                        },
                        floatingActionButton = {
                            if (selectedMainTab == MainPageTab.MONTHLY_REPORT && activeSection == AppTab.REFILL) {
                                FloatingActionButton(
                                    onClick = { showAddWorkerDialog = true },
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.testTag("fab_add_worker"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Add,
                                        contentDescription = stringResource(R.string.cd_add_worker),
                                    )
                                }
                            }
                        },
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding),
                        ) {
                            when (selectedMainTab) {
                                MainPageTab.MONTHLY_REPORT -> {
                                    if (isExpanded) {
                                        Row(modifier = Modifier.fillMaxSize()) {
                                            MonthlyReportHubScreen(
                                                report = activeReport,
                                                workers = workers,
                                                activeSection = activeSection,
                                                selectedWorkerId = selectedWorker?.id,
                                                searchQuery = searchQuery,
                                                pdfPreviewState = pdfPreviewState,
                                                lastDownload = lastDownload,
                                                isExporting = isExporting,
                                                onSelectSection = viewModel::selectTab,
                                                onSearchChange = viewModel::setSearchQuery,
                                                onSelectWorker = viewModel::openWorkerEditor,
                                                onStartWizard = {
                                                    workers.firstOrNull()?.let { viewModel.openWorkerEditor(it.id) }
                                                },
                                                onOpenReportSwitcher = { showReportSwitcher = true },
                                                onOpenChangeMonth = { showMonthlyChangeMonthDialog = true },
                                                onOpenBulkTools = { showBulkToolsSheet = true },
                                                onUpdateCell = viewModel::updateWorkerField,
                                                onRefreshPreview = viewModel::refreshPdfPreview,
                                                onDownloadPdf = { viewModel.downloadPdf() },
                                                onSharePdf = sharePdfAction,
                                                onOpenPdf = openPdfAction,
                                                onPrintPdf = printPdfAction,
                                                onSaveHeader = viewModel::updateReportHeader,
                                                onDismissDownloadBanner = viewModel::clearDownloadBanner,
                                                modifier = Modifier.width(420.dp),
                                            )
                                            VerticalDivider(color = MaterialTheme.colorScheme.outline)
                                            val detailWorker = selectedWorker ?: workers.firstOrNull()
                                            if (detailWorker != null) {
                                                val idx = workers.indexOfFirst { it.id == detailWorker.id }.coerceAtLeast(0)
                                                GuidedWizardScreen(
                                                    worker = detailWorker,
                                                    workerIndex = idx,
                                                    totalWorkers = workers.size,
                                                    onBack = { viewModel.openWorkerEditor(null) },
                                                    onPreviousWorker = { viewModel.navigateWorkerRelative(-1) },
                                                    onNextWorker = { viewModel.navigateWorkerRelative(1) },
                                                    onUpdateWorker = viewModel::updateWorker,
                                                    modifier = Modifier.weight(1f),
                                                )
                                            } else {
                                                Surface(
                                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                                    color = MaterialTheme.colorScheme.background,
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text("Select an ASHA worker to refill data")
                                                    }
                                                }
                                            }
                                        }
                                    } else {
                                        MonthlyReportHubScreen(
                                            report = activeReport,
                                            workers = workers,
                                            activeSection = activeSection,
                                            selectedWorkerId = null,
                                            searchQuery = searchQuery,
                                            pdfPreviewState = pdfPreviewState,
                                            lastDownload = lastDownload,
                                            isExporting = isExporting,
                                            onSelectSection = viewModel::selectTab,
                                            onSearchChange = viewModel::setSearchQuery,
                                            onSelectWorker = viewModel::openWorkerEditor,
                                            onStartWizard = {
                                                workers.firstOrNull()?.let { viewModel.openWorkerEditor(it.id) }
                                            },
                                            onOpenReportSwitcher = { showReportSwitcher = true },
                                            onOpenChangeMonth = { showMonthlyChangeMonthDialog = true },
                                            onOpenBulkTools = { showBulkToolsSheet = true },
                                            onUpdateCell = viewModel::updateWorkerField,
                                            onRefreshPreview = viewModel::refreshPdfPreview,
                                            onDownloadPdf = { viewModel.downloadPdf() },
                                            onSharePdf = sharePdfAction,
                                            onOpenPdf = openPdfAction,
                                            onPrintPdf = printPdfAction,
                                            onSaveHeader = viewModel::updateReportHeader,
                                            onDismissDownloadBanner = viewModel::clearDownloadBanner,
                                            modifier = Modifier.fillMaxSize(),
                                        )
                                    }
                                }

                                MainPageTab.SAVED_SHEETS -> {
                                    SavedReportsTabScreen(
                                        reports = reports,
                                        activeReportId = activeReport?.id,
                                        onSelectAndOpenReport = { reportId ->
                                            viewModel.selectReport(reportId)
                                            selectedMainTab = MainPageTab.MONTHLY_REPORT
                                        },
                                        onCreateNewMonth = { showNewMonthDialog = true },
                                        onDeleteReport = viewModel::deleteReport,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }

                                MainPageTab.RATES_SETUP -> {
                                    RatesAndSetupTabScreen(
                                        report = activeReport,
                                        customWorks = customWorks,
                                        onAddCustomWork = viewModel::addCustomWork,
                                        onUpdateCustomWork = viewModel::updateCustomWork,
                                        onDeleteCustomWork = viewModel::deleteCustomWork,
                                        onResetCustomWorks = viewModel::resetCustomWorksToDefault,
                                        onSaveHeader = viewModel::updateReportHeader,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReportSwitcher) {
        ReportSwitcherSheet(
            reports = reports,
            activeReportId = activeReport?.id,
            onDismiss = { showReportSwitcher = false },
            onSelectReport = { reportId ->
                viewModel.selectReport(reportId)
                selectedMainTab = MainPageTab.MONTHLY_REPORT
            },
            onDeleteReport = viewModel::deleteReport,
            onCreateNewMonth = { showNewMonthDialog = true },
            onEditCurrentMonth = { showMonthlyChangeMonthDialog = true },
        )
    }

    if (showMonthlyChangeMonthDialog && activeReport != null) {
        val current = activeReport!!
        ChangeMonthYearDialog(
            reportLabel = "1. Monthly Report • ${current.phcName}",
            currentMonth = current.monthName,
            currentYear = current.year,
            onDismiss = { showMonthlyChangeMonthDialog = false },
            onConfirm = { newMonth, newYear, applyToAll ->
                showMonthlyChangeMonthDialog = false
                viewModel.updateReportMonthYear(newMonth, newYear, applyToAll)
            },
            onOpenSavedSheets = { showReportSwitcher = true },
        )
    }

    if (showNewMonthDialog && activeReport != null) {
        NewMonthReportDialog(
            currentReport = activeReport!!,
            onDismiss = { showNewMonthDialog = false },
            onCreate = { month, year, phc, mode ->
                showNewMonthDialog = false
                viewModel.createNewMonthReport(month, year, phc, mode)
                selectedMainTab = MainPageTab.MONTHLY_REPORT
            },
        )
    }

    if (showAddWorkerDialog) {
        AddWorkerDialog(
            onDismiss = { showAddWorkerDialog = false },
            onConfirm = { name, applyFixed ->
                showAddWorkerDialog = false
                viewModel.addWorker(name, applyFixed)
            },
        )
    }

    if (showBulkToolsSheet) {
        BulkRefillSheet(
            onDismiss = { showBulkToolsSheet = false },
            onApplyStandardFixedAll = viewModel::applyStandardFixedToAll,
            onResetVariablesZero = viewModel::resetVariablesToZero,
        )
    }
}
