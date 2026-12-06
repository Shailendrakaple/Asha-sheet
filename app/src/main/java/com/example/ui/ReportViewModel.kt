package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AshaWorkerEntity
import com.example.data.local.IncentiveReportEntity
import com.example.data.model.CloneReportMode
import com.example.data.model.IncentiveField
import com.example.data.repository.ReportRepository
import com.example.pdf.PdfDownloadResult
import com.example.pdf.PdfExportManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

sealed interface PdfPreviewState {
    data object Idle : PdfPreviewState
    data object Generating : PdfPreviewState
    data class Ready(val pdfFile: File, val pages: List<Bitmap>) : PdfPreviewState
    data class Error(val message: String) : PdfPreviewState
}

enum class AppTab {
    REFILL,
    SHEET,
    EXPORT,
}

@OptIn(ExperimentalCoroutinesApi::class)
class ReportViewModel(
    private val app: Application,
    private val repository: ReportRepository,
) : ViewModel() {

    private val _selectedReportId = MutableStateFlow<Long?>(null)
    private val _activeTab = MutableStateFlow(AppTab.REFILL)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedWorkerId = MutableStateFlow<Long?>(null)
    val selectedWorkerId: StateFlow<Long?> = _selectedWorkerId.asStateFlow()

    private val _pdfPreviewState = MutableStateFlow<PdfPreviewState>(PdfPreviewState.Idle)
    val pdfPreviewState: StateFlow<PdfPreviewState> = _pdfPreviewState.asStateFlow()

    private val _lastDownload = MutableStateFlow<PdfDownloadResult?>(null)
    val lastDownload: StateFlow<PdfDownloadResult?> = _lastDownload.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _isExporting = MutableStateFlow(false)
    val isExporting: StateFlow<Boolean> = _isExporting.asStateFlow()

    val reports: StateFlow<List<IncentiveReportEntity>> = repository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeReport: StateFlow<IncentiveReportEntity?> = combine(
        reports,
        _selectedReportId,
    ) { reportList, selectedId ->
        reportList.firstOrNull { it.id == selectedId } ?: reportList.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val workers: StateFlow<List<AshaWorkerEntity>> = activeReport
        .flatMapLatest { report ->
            if (report == null) flowOf(emptyList())
            else repository.observeWorkers(report.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedWorker: StateFlow<AshaWorkerEntity?> = combine(
        workers,
        _selectedWorkerId,
    ) { list, id ->
        if (id == null) null else list.firstOrNull { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Extra Money (राज्यशासनाचा वाढीव मोबदला) State ---
    val extraMoneyReport: StateFlow<com.example.data.local.ExtraMoneyReportEntity?> = repository.latestExtraMoneyReport
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val extraMoneyRecords: StateFlow<List<com.example.data.local.ExtraMoneyRecordEntity>> = extraMoneyReport
        .flatMapLatest { report ->
            if (report == null) flowOf(emptyList())
            else repository.observeExtraMoneyRecords(report.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _extraMoneyPdfPreviewState = MutableStateFlow<PdfPreviewState>(PdfPreviewState.Idle)
    val extraMoneyPdfPreviewState: StateFlow<PdfPreviewState> = _extraMoneyPdfPreviewState.asStateFlow()

    private val _extraMoneyLastDownload = MutableStateFlow<PdfDownloadResult?>(null)
    val extraMoneyLastDownload: StateFlow<PdfDownloadResult?> = _extraMoneyLastDownload.asStateFlow()

    private val _isExtraMoneyExporting = MutableStateFlow(false)
    val isExtraMoneyExporting: StateFlow<Boolean> = _isExtraMoneyExporting.asStateFlow()

    init {
        viewModelScope.launch {
            val seededId = repository.ensureSeeded()
            if (seededId > 0L) {
                _selectedReportId.value = seededId
            }
            repository.ensureExtraMoneySeeded()
        }
    }

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
        if (tab == AppTab.EXPORT) {
            refreshPdfPreview()
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun openWorkerEditor(workerId: Long?) {
        _selectedWorkerId.value = workerId
    }

    fun navigateWorkerRelative(delta: Int) {
        val list = workers.value
        val currentId = _selectedWorkerId.value ?: return
        val index = list.indexOfFirst { it.id == currentId }
        if (index == -1) return
        val targetIndex = (index + delta).coerceIn(0, list.lastIndex)
        _selectedWorkerId.value = list[targetIndex].id
    }

    fun selectReport(reportId: Long) {
        _selectedReportId.value = reportId
        _selectedWorkerId.value = null
        _lastDownload.value = null
        if (_activeTab.value == AppTab.EXPORT) {
            refreshPdfPreview()
        }
    }

    fun updateReportHeader(updated: IncentiveReportEntity) {
        viewModelScope.launch {
            repository.updateReport(updated)
            _statusMessage.value = "Report header updated"
            refreshPdfPreview()
        }
    }

    fun updateReportMonthYear(month: String, year: String) {
        activeReport.value?.let { current ->
            viewModelScope.launch {
                repository.updateReport(current.copy(monthName = month, year = year))
                refreshPdfPreview()
            }
        }
        extraMoneyReport.value?.let { currentExtra ->
            viewModelScope.launch {
                repository.updateExtraMoneyReport(currentExtra.copy(monthName = month, year = year))
                refreshExtraMoneyPdfPreview()
            }
        }
        _statusMessage.value = "Updated period to $month $year"
    }

    fun createNewMonthReport(
        monthName: String,
        year: String,
        phcName: String,
        mode: CloneReportMode,
    ) {
        val current = activeReport.value ?: return
        viewModelScope.launch {
            val newId = repository.createClonedMonthReport(
                sourceReport = current,
                newMonthName = monthName,
                newYear = year,
                newPhcName = phcName,
                mode = mode,
            )
            _selectedReportId.value = newId
            _selectedWorkerId.value = null
            _lastDownload.value = null
            _statusMessage.value = "Created sheet for $monthName $year"
        }
    }

    fun deleteReport(reportId: Long) {
        if (reports.value.size <= 1) {
            _statusMessage.value = "At least one report must remain"
            return
        }
        viewModelScope.launch {
            repository.deleteReport(reportId)
            if (_selectedReportId.value == reportId) {
                _selectedReportId.value = null
            }
            _statusMessage.value = "Report deleted"
        }
    }

    fun updateWorker(worker: AshaWorkerEntity) {
        viewModelScope.launch {
            repository.updateWorker(worker)
        }
    }

    fun updateWorkerField(worker: AshaWorkerEntity, field: IncentiveField, newValue: Int) {
        viewModelScope.launch {
            repository.updateWorker(worker.withValue(field, newValue))
        }
    }

    fun addWorker(name: String, applyStandardFixed: Boolean) {
        val reportId = activeReport.value?.id ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            val newId = repository.addWorker(reportId, name, applyStandardFixed)
            _statusMessage.value = "Added $name"
            _selectedWorkerId.value = newId
        }
    }

    fun deleteWorker(worker: AshaWorkerEntity) {
        viewModelScope.launch {
            if (_selectedWorkerId.value == worker.id) {
                _selectedWorkerId.value = null
            }
            repository.deleteWorkerAndRenumber(worker)
            _statusMessage.value = "Removed ${worker.ashaName}"
        }
    }

    fun applyStandardFixedToAll() {
        val reportId = activeReport.value?.id ?: return
        viewModelScope.launch {
            repository.applyStandardFixedToAll(reportId)
            _statusMessage.value = "Cleared all variable data. Kept only ₹2,000 fixed data."
            refreshPdfPreview()
        }
    }

    fun resetVariablesToZero() {
        val reportId = activeReport.value?.id ?: return
        viewModelScope.launch {
            repository.resetVariablesToZero(reportId)
            _statusMessage.value = "Cleared all variable activities to 0."
            refreshPdfPreview()
        }
    }

    fun restoreDefaultSample() {
        val reportId = activeReport.value?.id ?: return
        viewModelScope.launch {
            repository.restoreDefaultSample(reportId)
            _selectedWorkerId.value = null
            _statusMessage.value = "Reset all 22 workers to ₹2,000 fixed data only."
            refreshPdfPreview()
        }
    }

    fun refreshPdfPreview() {
        val report = activeReport.value ?: return
        val currentWorkers = workers.value
        viewModelScope.launch {
            _pdfPreviewState.value = PdfPreviewState.Generating
            try {
                val pdfFile = PdfExportManager.generatePreviewPdf(app, report, currentWorkers)
                val bitmaps = PdfExportManager.renderPdfPreviewBitmaps(pdfFile)
                _pdfPreviewState.value = PdfPreviewState.Ready(pdfFile, bitmaps)
            } catch (e: Exception) {
                _pdfPreviewState.value = PdfPreviewState.Error(e.message ?: "Failed to render PDF preview")
            }
        }
    }

    fun downloadPdf(onReady: ((PdfDownloadResult) -> Unit)? = null) {
        val report = activeReport.value ?: return
        val currentWorkers = workers.value
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val result = PdfExportManager.downloadPdf(app, report, currentWorkers)
                _lastDownload.value = result
                _statusMessage.value = "Saved PDF: ${result.savedLocationLabel}"
                val bitmaps = PdfExportManager.renderPdfPreviewBitmaps(result.shareFile)
                _pdfPreviewState.value = PdfPreviewState.Ready(result.shareFile, bitmaps)
                onReady?.invoke(result)
            } catch (e: Exception) {
                _statusMessage.value = "PDF export failed: ${e.message}"
            } finally {
                _isExporting.value = false
            }
        }
    }

    fun preparePdfFileForAction(onFileReady: (File, String) -> Unit) {
        val report = activeReport.value ?: return
        val currentWorkers = workers.value
        viewModelScope.launch {
            _isExporting.value = true
            try {
                val file = PdfExportManager.generatePreviewPdf(app, report, currentWorkers)
                onFileReady(file, report.displayTitle)
            } catch (e: Exception) {
                _statusMessage.value = "Could not prepare PDF: ${e.message}"
            } finally {
                _isExporting.value = false
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun clearDownloadBanner() {
        _lastDownload.value = null
    }

    // --- Extra Money Actions ---
    fun updateExtraRecord(record: com.example.data.local.ExtraMoneyRecordEntity) {
        viewModelScope.launch {
            repository.updateExtraMoneyRecord(record)
        }
    }

    fun setExtraRecordPreset(recordId: Long, isFull: Boolean) {
        val reportId = extraMoneyReport.value?.id ?: return
        viewModelScope.launch {
            repository.setExtraRecordPreset(recordId, reportId, isFull)
        }
    }

    fun updateExtraReportHeader(updated: com.example.data.local.ExtraMoneyReportEntity) {
        viewModelScope.launch {
            repository.updateExtraMoneyReport(updated)
            _statusMessage.value = "Extra Money report header updated"
            refreshExtraMoneyPdfPreview()
        }
    }

    fun applyExtraPresetToAll(isFull: Boolean) {
        val reportId = extraMoneyReport.value?.id ?: return
        viewModelScope.launch {
            repository.applyExtraPresetToAll(reportId, isFull)
            _statusMessage.value = if (isFull) "Set all workers to Full ₹5,000 Govt Allowance" else "Set all workers to No-VHND ₹4,400"
            refreshExtraMoneyPdfPreview()
        }
    }

    fun setAllAdditionalHonorarium(amount: Int) {
        val reportId = extraMoneyReport.value?.id ?: return
        viewModelScope.launch {
            repository.setAllAdditionalHonorarium(reportId, amount)
            _statusMessage.value = "Set additional honorarium to ₹$amount for all workers"
            refreshExtraMoneyPdfPreview()
        }
    }

    fun resetExtraMoneyToPdfBaseline() {
        val reportId = extraMoneyReport.value?.id ?: return
        viewModelScope.launch {
            repository.resetExtraMoneyToPdfBaseline(reportId)
            _statusMessage.value = "Reset to official PDF baseline (17 Full + 5 at ₹4,400; ₹2,17,000 total)"
            refreshExtraMoneyPdfPreview()
        }
    }

    fun addExtraWorker(name: String, isFull: Boolean) {
        val reportId = extraMoneyReport.value?.id ?: return
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.addExtraMoneyWorker(reportId, name, isFull)
            _statusMessage.value = "Added $name to Extra Money report"
            refreshExtraMoneyPdfPreview()
        }
    }

    fun deleteExtraWorker(record: com.example.data.local.ExtraMoneyRecordEntity) {
        val reportId = extraMoneyReport.value?.id ?: return
        viewModelScope.launch {
            repository.deleteExtraMoneyWorker(record.id, reportId)
            _statusMessage.value = "Removed ${record.ashaName}"
            refreshExtraMoneyPdfPreview()
        }
    }

    fun refreshExtraMoneyPdfPreview() {
        val report = extraMoneyReport.value ?: return
        val currentRecords = extraMoneyRecords.value
        viewModelScope.launch {
            _extraMoneyPdfPreviewState.value = PdfPreviewState.Generating
            try {
                val pdfFile = PdfExportManager.generateExtraMoneyPreviewPdf(app, report, currentRecords)
                val bitmaps = PdfExportManager.renderPdfPreviewBitmaps(pdfFile)
                _extraMoneyPdfPreviewState.value = PdfPreviewState.Ready(pdfFile, bitmaps)
            } catch (e: Exception) {
                _extraMoneyPdfPreviewState.value = PdfPreviewState.Error(e.message ?: "Failed to generate Extra Money PDF preview")
            }
        }
    }

    fun downloadExtraMoneyPdf(onReady: ((PdfDownloadResult) -> Unit)? = null) {
        val report = extraMoneyReport.value ?: return
        val currentRecords = extraMoneyRecords.value
        viewModelScope.launch {
            _isExtraMoneyExporting.value = true
            try {
                val result = PdfExportManager.downloadExtraMoneyPdf(app, report, currentRecords)
                _extraMoneyLastDownload.value = result
                _statusMessage.value = "Saved PDF: ${result.savedLocationLabel}"
                val bitmaps = PdfExportManager.renderPdfPreviewBitmaps(result.shareFile)
                _extraMoneyPdfPreviewState.value = PdfPreviewState.Ready(result.shareFile, bitmaps)
                onReady?.invoke(result)
            } catch (e: Exception) {
                _statusMessage.value = "PDF export failed: ${e.message}"
            } finally {
                _isExtraMoneyExporting.value = false
            }
        }
    }

    fun prepareExtraMoneyPdfFileForAction(onFileReady: (File, String) -> Unit) {
        val report = extraMoneyReport.value ?: return
        val currentRecords = extraMoneyRecords.value
        viewModelScope.launch {
            _isExtraMoneyExporting.value = true
            try {
                val file = PdfExportManager.generateExtraMoneyPreviewPdf(app, report, currentRecords)
                onFileReady(file, report.displayTitle)
            } catch (e: Exception) {
                _statusMessage.value = "Could not prepare PDF: ${e.message}"
            } finally {
                _isExtraMoneyExporting.value = false
            }
        }
    }

    fun clearExtraMoneyDownloadBanner() {
        _extraMoneyLastDownload.value = null
    }

    class Factory(
        private val app: Application,
        private val repository: ReportRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ReportViewModel(app, repository) as T
        }
    }
}
