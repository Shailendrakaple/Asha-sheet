package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReportDao {
    @Query("SELECT * FROM incentive_reports ORDER BY updatedAt DESC, id DESC")
    fun observeReports(): Flow<List<IncentiveReportEntity>>

    @Query("SELECT COUNT(*) FROM incentive_reports")
    suspend fun getReportCount(): Int

    @Query("SELECT * FROM incentive_reports")
    suspend fun getAllReports(): List<IncentiveReportEntity>

    @Query("SELECT * FROM asha_workers")
    suspend fun getAllWorkers(): List<AshaWorkerEntity>

    @Query("SELECT * FROM incentive_reports WHERE id = :reportId LIMIT 1")
    suspend fun getReportById(reportId: Long): IncentiveReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: IncentiveReportEntity): Long

    @Update
    suspend fun updateReport(report: IncentiveReportEntity)

    @Query("DELETE FROM incentive_reports WHERE id = :reportId")
    suspend fun deleteReportById(reportId: Long)

    @Query("SELECT * FROM asha_workers WHERE reportId = :reportId ORDER BY serialNo ASC, id ASC")
    fun observeWorkers(reportId: Long): Flow<List<AshaWorkerEntity>>

    @Query("SELECT * FROM asha_workers WHERE reportId = :reportId ORDER BY serialNo ASC, id ASC")
    suspend fun getWorkersOnce(reportId: Long): List<AshaWorkerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorker(worker: AshaWorkerEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkers(workers: List<AshaWorkerEntity>)

    @Update
    suspend fun updateWorker(worker: AshaWorkerEntity)

    @Update
    suspend fun updateWorkers(workers: List<AshaWorkerEntity>)

    @Query("DELETE FROM asha_workers WHERE id = :workerId")
    suspend fun deleteWorkerById(workerId: Long)

    // Extra Money Reports
    @Query("SELECT * FROM extra_money_reports ORDER BY updatedAt DESC, id DESC LIMIT 1")
    fun observeLatestExtraMoneyReport(): Flow<ExtraMoneyReportEntity?>

    @Query("SELECT * FROM extra_money_reports ORDER BY updatedAt DESC, id DESC")
    fun observeAllExtraMoneyReports(): Flow<List<ExtraMoneyReportEntity>>

    @Query("SELECT COUNT(*) FROM extra_money_reports")
    suspend fun getExtraMoneyReportCount(): Int

    @Query("SELECT * FROM extra_money_reports WHERE id = :reportId LIMIT 1")
    suspend fun getExtraMoneyReportById(reportId: Long): ExtraMoneyReportEntity?

    @Query("SELECT * FROM extra_money_reports ORDER BY updatedAt DESC, id DESC LIMIT 1")
    suspend fun getLatestExtraMoneyReportOnce(): ExtraMoneyReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraMoneyReport(report: ExtraMoneyReportEntity): Long

    @Update
    suspend fun updateExtraMoneyReport(report: ExtraMoneyReportEntity)

    @Query("DELETE FROM extra_money_reports WHERE id = :reportId")
    suspend fun deleteExtraMoneyReportById(reportId: Long)

    // Extra Money Records
    @Query("SELECT * FROM extra_money_records WHERE reportId = :reportId ORDER BY serialNo ASC, id ASC")
    fun observeExtraMoneyRecords(reportId: Long): Flow<List<ExtraMoneyRecordEntity>>

    @Query("SELECT * FROM extra_money_records WHERE reportId = :reportId ORDER BY serialNo ASC, id ASC")
    suspend fun getExtraMoneyRecordsOnce(reportId: Long): List<ExtraMoneyRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraMoneyRecord(record: ExtraMoneyRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExtraMoneyRecords(records: List<ExtraMoneyRecordEntity>)

    @Update
    suspend fun updateExtraMoneyRecord(record: ExtraMoneyRecordEntity)

    @Update
    suspend fun updateExtraMoneyRecords(records: List<ExtraMoneyRecordEntity>)

    @Query("DELETE FROM extra_money_records WHERE id = :recordId")
    suspend fun deleteExtraMoneyRecordById(recordId: Long)

    @Query("DELETE FROM extra_money_records WHERE reportId = :reportId")
    suspend fun deleteAllExtraMoneyRecordsForReport(reportId: Long)
}
