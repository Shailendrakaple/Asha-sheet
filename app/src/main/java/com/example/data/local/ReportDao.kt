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
}
