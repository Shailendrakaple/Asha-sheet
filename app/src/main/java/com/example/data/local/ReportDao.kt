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

    // Headwise Reports (Report 3)
    @Query("SELECT * FROM headwise_reports ORDER BY updatedAt DESC, id DESC LIMIT 1")
    fun observeLatestHeadwiseReport(): Flow<HeadwiseReportEntity?>

    @Query("SELECT * FROM headwise_reports ORDER BY updatedAt DESC, id DESC")
    fun observeAllHeadwiseReports(): Flow<List<HeadwiseReportEntity>>

    @Query("SELECT COUNT(*) FROM headwise_reports")
    suspend fun getHeadwiseReportCount(): Int

    @Query("SELECT * FROM headwise_reports WHERE id = :reportId LIMIT 1")
    suspend fun getHeadwiseReportById(reportId: Long): HeadwiseReportEntity?

    @Query("SELECT * FROM headwise_reports ORDER BY updatedAt DESC, id DESC LIMIT 1")
    suspend fun getLatestHeadwiseReportOnce(): HeadwiseReportEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeadwiseReport(report: HeadwiseReportEntity): Long

    @Update
    suspend fun updateHeadwiseReport(report: HeadwiseReportEntity)

    @Query("DELETE FROM headwise_reports WHERE id = :reportId")
    suspend fun deleteHeadwiseReportById(reportId: Long)

    // Headwise Records
    @Query("SELECT * FROM headwise_records WHERE reportId = :reportId ORDER BY serialNo ASC, id ASC")
    fun observeHeadwiseRecords(reportId: Long): Flow<List<HeadwiseRecordEntity>>

    @Query("SELECT * FROM headwise_records WHERE reportId = :reportId ORDER BY serialNo ASC, id ASC")
    suspend fun getHeadwiseRecordsOnce(reportId: Long): List<HeadwiseRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeadwiseRecord(record: HeadwiseRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHeadwiseRecords(records: List<HeadwiseRecordEntity>)

    @Update
    suspend fun updateHeadwiseRecord(record: HeadwiseRecordEntity)

    @Update
    suspend fun updateHeadwiseRecords(records: List<HeadwiseRecordEntity>)

    @Query("DELETE FROM headwise_records WHERE id = :recordId")
    suspend fun deleteHeadwiseRecordById(recordId: Long)

    @Query("DELETE FROM headwise_records WHERE reportId = :reportId")
    suspend fun deleteAllHeadwiseRecordsForReport(reportId: Long)

    // Custom Works & Rates
    @Query("SELECT * FROM custom_works ORDER BY id ASC")
    fun observeCustomWorks(): Flow<List<CustomWorkEntity>>

    @Query("SELECT * FROM custom_works ORDER BY id ASC")
    suspend fun getCustomWorksOnce(): List<CustomWorkEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWork(work: CustomWorkEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomWorks(works: List<CustomWorkEntity>)

    @Update
    suspend fun updateCustomWork(work: CustomWorkEntity)

    @Query("DELETE FROM custom_works WHERE id = :workId")
    suspend fun deleteCustomWorkById(workId: Long)

    @Query("DELETE FROM custom_works WHERE reportType = :reportType")
    suspend fun deleteCustomWorksByReportType(reportType: String)

    @Query("DELETE FROM custom_works")
    suspend fun deleteAllCustomWorks()
}

