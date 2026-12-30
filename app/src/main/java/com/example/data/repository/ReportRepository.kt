package com.example.data.repository

import com.example.data.local.AshaWorkerEntity
import com.example.data.local.CustomWorkEntity
import com.example.data.local.DefaultReportSeed
import com.example.data.local.ExtraMoneyRecordEntity
import com.example.data.local.ExtraMoneyReportEntity
import com.example.data.local.HeadwiseRecordEntity
import com.example.data.local.HeadwiseReportEntity
import com.example.data.local.HeadwiseReportSeed
import com.example.data.local.IncentiveReportEntity
import com.example.data.local.ReportDao
import com.example.data.model.CloneReportMode
import kotlinx.coroutines.flow.Flow

class ReportRepository(private val dao: ReportDao) {
    val reports: Flow<List<IncentiveReportEntity>> = dao.observeReports()

    fun observeWorkers(reportId: Long): Flow<List<AshaWorkerEntity>> = dao.observeWorkers(reportId)

    suspend fun ensureSeeded(): Long {
        ensureCustomWorksSeeded()
        val existing = dao.getAllReports()
        if (existing.isEmpty()) {
            val reportId = dao.insertReport(DefaultReportSeed.createInitialReport())
            dao.insertWorkers(DefaultReportSeed.createInitialWorkers(reportId))
            return reportId
        }
        return existing.maxByOrNull { it.updatedAt }?.id ?: existing.first().id
    }

    suspend fun updateReport(report: IncentiveReportEntity) {
        dao.updateReport(report.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteReport(reportId: Long) {
        dao.deleteReportById(reportId)
    }

    suspend fun createClonedMonthReport(
        sourceReport: IncentiveReportEntity,
        newMonthName: String,
        newYear: String,
        newPhcName: String,
        mode: CloneReportMode,
    ): Long {
        val cleanPhc = newPhcName.trim().ifEmpty { sourceReport.phcName }
        val newReport = sourceReport.copy(
            id = 0,
            monthName = newMonthName.trim().ifEmpty { sourceReport.monthName },
            year = newYear.trim().ifEmpty { sourceReport.year },
            phcName = cleanPhc,
            leftSignatoryPlace = if (sourceReport.leftSignatoryPlace.contains(sourceReport.phcName)) {
                sourceReport.leftSignatoryPlace.replace(sourceReport.phcName, cleanPhc)
            } else {
                sourceReport.leftSignatoryPlace
            },
            rightSignatoryPlace = if (sourceReport.rightSignatoryPlace.contains(sourceReport.phcName)) {
                sourceReport.rightSignatoryPlace.replace(sourceReport.phcName, cleanPhc)
            } else {
                sourceReport.rightSignatoryPlace
            },
            updatedAt = System.currentTimeMillis(),
        )
        val newReportId = dao.insertReport(newReport)
        val sourceWorkers = dao.getWorkersOnce(sourceReport.id)
        val clonedWorkers = sourceWorkers.mapIndexed { idx, worker ->
            val base = worker.copy(id = 0, reportId = newReportId, serialNo = idx + 1)
            when (mode) {
                CloneReportMode.KEEP_FIXED_ONLY -> base.withStandardFixedOnly()
                CloneReportMode.COPY_ALL_VALUES -> base
                CloneReportMode.START_ALL_ZERO -> base.withAllZero()
            }
        }
        if (clonedWorkers.isNotEmpty()) {
            dao.insertWorkers(clonedWorkers)
        }
        return newReportId
    }

    suspend fun updateWorker(worker: AshaWorkerEntity) {
        dao.updateWorker(worker)
        dao.getReportById(worker.reportId)?.let { report ->
            dao.updateReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun addWorker(reportId: Long, name: String, applyStandardFixed: Boolean): Long {
        val current = dao.getWorkersOnce(reportId)
        val nextSr = (current.maxOfOrNull { it.serialNo } ?: 0) + 1
        val base = AshaWorkerEntity(
            reportId = reportId,
            serialNo = nextSr,
            ashaName = name.trim(),
        )
        val entity = if (applyStandardFixed) base.withStandardFixedOnly() else base.withAllZero()
        val id = dao.insertWorker(entity)
        dao.getReportById(reportId)?.let { report ->
            dao.updateReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
        return id
    }

    suspend fun deleteWorkerAndRenumber(worker: AshaWorkerEntity) {
        dao.deleteWorkerById(worker.id)
        val remaining = dao.getWorkersOnce(worker.reportId)
        val renumbered = remaining.mapIndexed { idx, item -> item.copy(serialNo = idx + 1) }
        if (renumbered.isNotEmpty()) {
            dao.updateWorkers(renumbered)
        }
        dao.getReportById(worker.reportId)?.let { report ->
            dao.updateReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun applyStandardFixedToAll(reportId: Long) {
        val workers = dao.getWorkersOnce(reportId)
        val updated = workers.map { it.withFixedOnly() }
        dao.updateWorkers(updated)
        dao.getReportById(reportId)?.let { report ->
            dao.updateReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun resetVariablesToZero(reportId: Long) {
        val workers = dao.getWorkersOnce(reportId)
        val updated = workers.map { it.withFixedOnly() }
        dao.updateWorkers(updated)
        dao.getReportById(reportId)?.let { report ->
            dao.updateReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun restoreDefaultSample(reportId: Long) {
        val existing = dao.getWorkersOnce(reportId)
        existing.forEach { dao.deleteWorkerById(it.id) }
        val seedReport = DefaultReportSeed.createInitialReport().copy(
            id = reportId,
            updatedAt = System.currentTimeMillis(),
        )
        dao.updateReport(seedReport)
        dao.insertWorkers(DefaultReportSeed.createInitialWorkers(reportId))
    }

    // --- Extra Money (State Govt Extra Allowance) ---
    val latestExtraMoneyReport: Flow<ExtraMoneyReportEntity?> = dao.observeLatestExtraMoneyReport()

    fun observeExtraMoneyRecords(reportId: Long): Flow<List<ExtraMoneyRecordEntity>> =
        dao.observeExtraMoneyRecords(reportId)

    suspend fun ensureExtraMoneySeeded(): Long {
        val existing = dao.getLatestExtraMoneyReportOnce()
        if (existing == null) {
            val reportId = dao.insertExtraMoneyReport(com.example.data.local.ExtraMoneySeed.createInitialReport())
            dao.insertExtraMoneyRecords(com.example.data.local.ExtraMoneySeed.createInitialRecords(reportId))
            return reportId
        }
        return existing.id
    }

    suspend fun getLatestExtraMoneyReportOnce(): ExtraMoneyReportEntity? =
        dao.getLatestExtraMoneyReportOnce()

    suspend fun updateExtraMoneyReport(report: ExtraMoneyReportEntity) {
        dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun zeroAllExtraMoneyRecords(reportId: Long) {
        val records = dao.getExtraMoneyRecordsOnce(reportId)
        dao.updateExtraMoneyRecords(records.map { it.withAllZero() })
        dao.getExtraMoneyReportById(reportId)?.let { report ->
            dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun updateExtraMoneyRecord(record: ExtraMoneyRecordEntity) {
        dao.updateExtraMoneyRecord(record)
        dao.getExtraMoneyReportById(record.reportId)?.let { report ->
            dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun setExtraRecordPreset(recordId: Long, reportId: Long, isFull: Boolean) {
        val records = dao.getExtraMoneyRecordsOnce(reportId)
        val target = records.find { it.id == recordId } ?: return
        dao.updateExtraMoneyRecord(target.withPreset(isFull))
        dao.getExtraMoneyReportById(reportId)?.let { report ->
            dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun applyExtraPresetToAll(reportId: Long, isFull: Boolean) {
        val records = dao.getExtraMoneyRecordsOnce(reportId)
        val updated = records.map { it.withPreset(isFull) }
        dao.updateExtraMoneyRecords(updated)
        dao.getExtraMoneyReportById(reportId)?.let { report ->
            dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun setAllAdditionalHonorarium(reportId: Long, amount: Int) {
        val records = dao.getExtraMoneyRecordsOnce(reportId)
        val updated = records.map { it.withAdditional(amount) }
        dao.updateExtraMoneyRecords(updated)
        dao.getExtraMoneyReportById(reportId)?.let { report ->
            dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun resetExtraMoneyToPdfBaseline(reportId: Long) {
        dao.deleteAllExtraMoneyRecordsForReport(reportId)
        dao.insertExtraMoneyRecords(com.example.data.local.ExtraMoneySeed.createOfficialBaselineRecords(reportId))
        dao.getExtraMoneyReportById(reportId)?.let { report ->
            dao.updateExtraMoneyReport(
                report.copy(
                    phcName = "Shendurwada",
                    monthName = "September",
                    year = "2026",
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun addExtraMoneyWorker(reportId: Long, name: String, isFull: Boolean): Long {
        val records = dao.getExtraMoneyRecordsOnce(reportId)
        val nextSr = (records.maxOfOrNull { it.serialNo } ?: 0) + 1
        val record = ExtraMoneyRecordEntity(
            reportId = reportId,
            serialNo = nextSr,
            ashaName = name.trim(),
            infoReportAmount = 3050,
            vhncMeetingAmount = 525,
            vhndAmount = if (isFull) 600 else 0,
            phcMeetingAmount = 325,
            covidDutyAmount = 500,
            additionalHonorarium = 5000,
        )
        val id = dao.insertExtraMoneyRecord(record)
        dao.getExtraMoneyReportById(reportId)?.let { report ->
            dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
        return id
    }

    suspend fun deleteExtraMoneyWorker(recordId: Long, reportId: Long) {
        dao.deleteExtraMoneyRecordById(recordId)
        val remaining = dao.getExtraMoneyRecordsOnce(reportId)
        val renumbered = remaining.mapIndexed { idx, item -> item.copy(serialNo = idx + 1) }
        if (renumbered.isNotEmpty()) {
            dao.updateExtraMoneyRecords(renumbered)
        }
        dao.getExtraMoneyReportById(reportId)?.let { report ->
            dao.updateExtraMoneyReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    // --- Report 3: Headwise Report (ASHA State Govt Fund Headwise Report) ---
    val latestHeadwiseReport: Flow<HeadwiseReportEntity?> = dao.observeLatestHeadwiseReport()

    fun observeHeadwiseRecords(reportId: Long): Flow<List<HeadwiseRecordEntity>> =
        dao.observeHeadwiseRecords(reportId)

    suspend fun ensureHeadwiseReportSeeded(): Long {
        val existing = dao.getLatestHeadwiseReportOnce()
        if (existing == null) {
            val reportId = dao.insertHeadwiseReport(HeadwiseReportSeed.createInitialReport())
            dao.insertHeadwiseRecords(HeadwiseReportSeed.createInitialRecords(reportId))
            return reportId
        }
        return existing.id
    }

    suspend fun getLatestHeadwiseReportOnce(): HeadwiseReportEntity? =
        dao.getLatestHeadwiseReportOnce()

    suspend fun updateHeadwiseReport(report: HeadwiseReportEntity) {
        dao.updateHeadwiseReport(report.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun zeroAllHeadwiseRecords(reportId: Long) {
        val records = dao.getHeadwiseRecordsOnce(reportId)
        dao.updateHeadwiseRecords(records.map { it.withAllZero() })
        dao.getHeadwiseReportById(reportId)?.let { report ->
            dao.updateHeadwiseReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun zeroAllMonthlyWorkers(reportId: Long) {
        val workers = dao.getWorkersOnce(reportId)
        dao.updateWorkers(workers.map { it.withAllZero() })
        dao.getReportById(reportId)?.let { report ->
            dao.updateReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun zeroAllReportsData() {
        val allReports = dao.getAllReports()
        allReports.forEach { rep -> zeroAllMonthlyWorkers(rep.id) }
        dao.getLatestExtraMoneyReportOnce()?.let { zeroAllExtraMoneyRecords(it.id) }
        dao.getLatestHeadwiseReportOnce()?.let { zeroAllHeadwiseRecords(it.id) }
    }

    suspend fun updateHeadwiseRecord(record: HeadwiseRecordEntity) {
        dao.updateHeadwiseRecord(record)
        dao.getHeadwiseReportById(record.reportId)?.let { report ->
            dao.updateHeadwiseReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun setHeadwiseRecordPreset(recordId: Long, reportId: Long, isFull: Boolean) {
        val records = dao.getHeadwiseRecordsOnce(reportId)
        val target = records.find { it.id == recordId } ?: return
        dao.updateHeadwiseRecord(target.withPreset(isFull))
        dao.getHeadwiseReportById(reportId)?.let { report ->
            dao.updateHeadwiseReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun applyHeadwisePresetToAll(reportId: Long, isFull: Boolean) {
        val records = dao.getHeadwiseRecordsOnce(reportId)
        val updated = records.map { it.withPreset(isFull) }
        dao.updateHeadwiseRecords(updated)
        dao.getHeadwiseReportById(reportId)?.let { report ->
            dao.updateHeadwiseReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    suspend fun resetHeadwiseToPdfBaseline(reportId: Long) {
        dao.deleteAllHeadwiseRecordsForReport(reportId)
        dao.insertHeadwiseRecords(HeadwiseReportSeed.createOfficialBaselineRecords(reportId))
        dao.getHeadwiseReportById(reportId)?.let { report ->
            dao.updateHeadwiseReport(
                report.copy(
                    phcName = "Shendurwada",
                    talukaName = "Gangapur",
                    monthName = "November",
                    year = "2026",
                    updatedAt = System.currentTimeMillis(),
                ),
            )
        }
    }

    suspend fun addHeadwiseWorker(reportId: Long, name: String, village: String, isFull: Boolean): Long {
        val records = dao.getHeadwiseRecordsOnce(reportId)
        val nextSr = (records.maxOfOrNull { it.serialNo } ?: 0) + 1
        val record = HeadwiseRecordEntity(
            reportId = reportId,
            serialNo = nextSr,
            ashaName = name.trim(),
            villageName = village.trim(),
            infoReportAmount = 3050,
            vhncMeetingAmount = 525,
            vhndAmount = if (isFull) 600 else 0,
            phcMeetingAmount = 325,
            covidDutyAmount = 500,
            additionalHonorarium = 5000,
        )
        val id = dao.insertHeadwiseRecord(record)
        dao.getHeadwiseReportById(reportId)?.let { report ->
            dao.updateHeadwiseReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
        return id
    }

    suspend fun deleteHeadwiseWorker(recordId: Long, reportId: Long) {
        dao.deleteHeadwiseRecordById(recordId)
        val remaining = dao.getHeadwiseRecordsOnce(reportId)
        val renumbered = remaining.mapIndexed { idx, item -> item.copy(serialNo = idx + 1) }
        if (renumbered.isNotEmpty()) {
            dao.updateHeadwiseRecords(renumbered)
        }
        dao.getHeadwiseReportById(reportId)?.let { report ->
            dao.updateHeadwiseReport(report.copy(updatedAt = System.currentTimeMillis()))
        }
    }

    // --- Custom Works & Rates ---
    fun observeCustomWorks(): Flow<List<CustomWorkEntity>> = dao.observeCustomWorks()

    suspend fun ensureCustomWorksSeeded() {
        val existing = dao.getCustomWorksOnce()
        val hasAllReports = existing.any { it.reportType == com.example.data.local.ReportWorkSection.MONTHLY.key } &&
            existing.any { it.reportType == com.example.data.local.ReportWorkSection.EXTRA_MONEY.key } &&
            existing.any { it.reportType == com.example.data.local.ReportWorkSection.HEADWISE.key }
        if (existing.isEmpty() || (!hasAllReports && existing.all { it.isDefault })) {
            dao.deleteAllCustomWorks()
            dao.insertCustomWorks(createDefaultCustomWorks())
            return
        }
        val existingMonthly = existing.filter { it.reportType == com.example.data.local.ReportWorkSection.MONTHLY.key }
        if (existingMonthly.isNotEmpty() && existingMonthly.all { it.isDefault }) {
            val defaultMonthly = createDefaultCustomWorksForReport(com.example.data.local.ReportWorkSection.MONTHLY.key)
            val missing = defaultMonthly.filter { def -> existingMonthly.none { it.name == def.name } }
            if (missing.isNotEmpty()) {
                dao.insertCustomWorks(missing)
            }
        }
    }

    suspend fun addCustomWork(
        name: String,
        rate: Int,
        category: String,
        unitLabel: String,
        reportType: String = com.example.data.local.ReportWorkSection.MONTHLY.key,
    ): Long {
        return dao.insertCustomWork(
            CustomWorkEntity(
                name = name.trim(),
                rate = rate.coerceAtLeast(0),
                category = category.trim().ifEmpty { "General" },
                unitLabel = unitLabel.trim().ifEmpty { "Per Activity" },
                reportType = reportType,
            ),
        )
    }

    suspend fun updateCustomWork(work: CustomWorkEntity) {
        dao.updateCustomWork(work)
    }

    suspend fun deleteCustomWork(workId: Long) {
        dao.deleteCustomWorkById(workId)
    }

    suspend fun resetCustomWorksToDefault() {
        dao.deleteAllCustomWorks()
        dao.insertCustomWorks(createDefaultCustomWorks())
    }

    suspend fun resetReportWorksToDefault(reportType: String) {
        dao.deleteCustomWorksByReportType(reportType)
        dao.insertCustomWorks(createDefaultCustomWorksForReport(reportType))
    }

    companion object {
        fun createDefaultCustomWorksForReport(reportType: String): List<CustomWorkEntity> {
            return createDefaultCustomWorks().filter { it.reportType == reportType }
        }

        fun createDefaultCustomWorks(): List<CustomWorkEntity> {
            val monthlyNhmWorks = com.example.data.model.IncentiveField.entries.map { field ->
                val defaultRate = if (field == com.example.data.model.IncentiveField.AROGYA_VARDHINI) {
                    1000
                } else {
                    field.rateStep
                }
                val unit = when {
                    field.rateLabel.contains("child", ignoreCase = true) -> "Per Child"
                    field.rateLabel.contains("case", ignoreCase = true) -> "Per Case"
                    field.rateLabel.contains("visit", ignoreCase = true) -> "Per Visit"
                    field.rateLabel.contains("dose", ignoreCase = true) -> "Per Dose"
                    field.rateLabel.contains("sample", ignoreCase = true) -> "Per Sample"
                    field.rateLabel.contains("slide", ignoreCase = true) -> "Per Slide"
                    field.rateLabel.contains("meet", ignoreCase = true) -> "Per Meeting"
                    field.rateLabel.contains("quarter", ignoreCase = true) -> "Per Quarter"
                    field == com.example.data.model.IncentiveField.VHND -> "Per Session"
                    else -> "Per Month"
                }
                CustomWorkEntity(
                    name = field.shortLabel,
                    rate = defaultRate,
                    category = field.group.shortTitle,
                    unitLabel = unit,
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.MONTHLY.key,
                )
            }

            val extraMoneyWorks = listOf(
                CustomWorkEntity(
                    name = "Information & Report Compilation (MIS)",
                    rate = 3050,
                    category = "State Allowance",
                    unitLabel = "Per Month",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.EXTRA_MONEY.key,
                ),
                CustomWorkEntity(
                    name = "VHNC Meeting Attendance",
                    rate = 525,
                    category = "Meeting",
                    unitLabel = "Per Meeting",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.EXTRA_MONEY.key,
                ),
                CustomWorkEntity(
                    name = "VHND / UHND Session Attendance",
                    rate = 600,
                    category = "Immunization",
                    unitLabel = "Per Session",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.EXTRA_MONEY.key,
                ),
                CustomWorkEntity(
                    name = "PHC Monthly Review Meeting",
                    rate = 325,
                    category = "Meeting",
                    unitLabel = "Per Meeting",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.EXTRA_MONEY.key,
                ),
                CustomWorkEntity(
                    name = "COVID / Field Health Survey Duty",
                    rate = 500,
                    category = "Field Duty",
                    unitLabel = "Per Session",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.EXTRA_MONEY.key,
                ),
                CustomWorkEntity(
                    name = "State Govt Extra Allowance Increase",
                    rate = 5000,
                    category = "State Grant",
                    unitLabel = "Per Month",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.EXTRA_MONEY.key,
                ),
            )

            val headwiseWorks = listOf(
                CustomWorkEntity(
                    name = "Info & Report Compilation (MIS Head)",
                    rate = 3050,
                    category = "Head 1 • MIS",
                    unitLabel = "Per Month",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.HEADWISE.key,
                ),
                CustomWorkEntity(
                    name = "VHNC Meeting Head",
                    rate = 525,
                    category = "Head 2 • VHNC",
                    unitLabel = "Per Meeting",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.HEADWISE.key,
                ),
                CustomWorkEntity(
                    name = "VHND / UHND Session Head",
                    rate = 600,
                    category = "Head 3 • VHND",
                    unitLabel = "Per Session",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.HEADWISE.key,
                ),
                CustomWorkEntity(
                    name = "PHC Monthly Meeting Head",
                    rate = 325,
                    category = "Head 4 • PHC",
                    unitLabel = "Per Meeting",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.HEADWISE.key,
                ),
                CustomWorkEntity(
                    name = "COVID / Survey Duty Head",
                    rate = 500,
                    category = "Head 5 • Duty",
                    unitLabel = "Per Session",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.HEADWISE.key,
                ),
                CustomWorkEntity(
                    name = "State Govt Additional Honorarium",
                    rate = 5000,
                    category = "State Grant",
                    unitLabel = "Per Month",
                    isDefault = true,
                    reportType = com.example.data.local.ReportWorkSection.HEADWISE.key,
                ),
            )

            return monthlyNhmWorks + extraMoneyWorks + headwiseWorks
        }
    }
}

