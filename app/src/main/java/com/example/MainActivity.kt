package com.example

import android.content.ActivityNotFoundException
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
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
import androidx.compose.material.icons.filled.CalendarMonth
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
import com.example.ui.components.NewMonthReportDialog
import com.example.ui.components.ReportSwitcherSheet
import com.example.ui.components.SettingsSheet
import com.example.ui.screens.GuidedWizardScreen
import com.example.ui.screens.MonthlyReportHubScreen
import com.example.ui.screens.RatesAndSetupTabScreen
import com.example.ui.screens.SavedReportsTabScreen
import com.example.ui.theme.AshaSheetTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.MedicalCyanOnPrimary
import com.example.ui.theme.MedicalCyanPrimary
import com.example.ui.theme.MedicalNavySurface

enum class MainPageTab(val title: String) {
    MONTHLY_REPORT("Monthly Report"),
    SAVED_SHEETS("Saved Sheets"),
    RATES_SETUP("Rates & Setup"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
fun MonthlyReportApp(viewModel: ReportViewModel) {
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

    var selectedMainTab by remember { mutableStateOf(MainPageTab.MONTHLY_REPORT) }
    var showReportSwitcher by remember { mutableStateOf(false) }
    var showNewMonthDialog by remember { mutableStateOf(false) }
    var showAddWorkerDialog by remember { mutableStateOf(false) }
    var showBulkToolsSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }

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

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpanded = maxWidth >= 840.dp

        // Full-screen Guided Card Wizard when a worker is tapped on handheld screens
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
                                containerColor = MedicalNavySurface,
                            ),
                            title = {
                                Column {
                                    Text(
                                        text = stringResource(R.string.app_name),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                    )
                                    activeReport?.let { rep ->
                                        Text(
                                            text = rep.displayTitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontFamily = DevanagariFontFamily,
                                            color = MedicalCyanPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            },
                            actions = {
                                IconButton(
                                    onClick = { showReportSwitcher = true },
                                    modifier = Modifier.testTag("topbar_switch_report_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = stringResource(R.string.cd_switch_report),
                                        tint = Color.White,
                                    )
                                }
                                IconButton(
                                    onClick = { showSettingsSheet = true },
                                    modifier = Modifier.testTag("topbar_settings_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = stringResource(R.string.cd_settings),
                                        tint = Color.White,
                                    )
                                }
                            },
                        )

                        // Single-Page 3-Tab Header (Tab 1: Monthly Report holds the entire app)
                        PrimaryTabRow(
                            selectedTabIndex = selectedMainTab.ordinal,
                            containerColor = MedicalNavySurface,
                            contentColor = MedicalCyanPrimary,
                            indicator = {
                                TabRowDefaults.PrimaryIndicator(
                                    modifier = Modifier.tabIndicatorOffset(selectedMainTab.ordinal),
                                    color = MedicalCyanPrimary,
                                )
                            },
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
                                            color = if (isSelected) MedicalCyanPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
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
                            containerColor = MedicalCyanPrimary,
                            contentColor = MedicalCyanOnPrimary,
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
                                        onKeepOnlyFixedClick = viewModel::applyStandardFixedToAll,
                                        onOpenReportSwitcher = { showReportSwitcher = true },
                                        onOpenBulkTools = { showBulkToolsSheet = true },
                                        onAddWorkerClick = { showAddWorkerDialog = true },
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
                                    onKeepOnlyFixedClick = viewModel::applyStandardFixedToAll,
                                    onOpenReportSwitcher = { showReportSwitcher = true },
                                    onOpenBulkTools = { showBulkToolsSheet = true },
                                    onAddWorkerClick = { showAddWorkerDialog = true },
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
                                onSaveHeader = viewModel::updateReportHeader,
                                onKeepOnlyFixedAll = viewModel::applyStandardFixedToAll,
                                onRestoreSample = viewModel::restoreDefaultSample,
                                modifier = Modifier.fillMaxSize(),
                            )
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
            onRestoreSample = viewModel::restoreDefaultSample,
        )
    }

    if (showSettingsSheet) {
        SettingsSheet(
            activeReport = activeReport,
            workerCount = workers.size,
            grandTotal = workers.sumOf { it.totalIncentive },
            onDismiss = { showSettingsSheet = false },
            onSaveHeader = viewModel::updateReportHeader,
            onKeepOnlyFixedAll = viewModel::applyStandardFixedToAll,
            onClearAllZero = viewModel::resetVariablesToZero,
            onRestoreSample = viewModel::restoreDefaultSample,
        )
    }
}
