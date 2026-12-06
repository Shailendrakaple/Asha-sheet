package com.example.data.repository

import com.example.data.local.AshaWorkerEntity
import com.example.data.local.DefaultReportSeed
import com.example.data.local.IncentiveReportEntity
import com.example.data.local.ReportDao
import com.example.data.model.CloneReportMode
import kotlinx.coroutines.flow.Flow

class ReportRepository(private val dao: ReportDao) {
    val reports: Flow<List<IncentiveReportEntity>> = dao.observeReports()

    fun observeWorkers(reportId: Long): Flow<List<AshaWorkerEntity>> = dao.observeWorkers(reportId)

    suspend fun ensureSeeded(): Long {
        if (dao.getReportCount() == 0) {
            val reportId = dao.insertReport(DefaultReportSeed.createInitialReport())
            dao.insertWorkers(DefaultReportSeed.createInitialWorkers(reportId))
            return reportId
        } else {
            val allWorkers = dao.getAllWorkers()
            val resetWorkers = allWorkers.map { it.withFixedOnly() }
            dao.updateWorkers(resetWorkers)
            return -1L
        }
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
}
