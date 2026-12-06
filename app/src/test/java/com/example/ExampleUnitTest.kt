package com.example

import com.example.data.local.DefaultReportSeed
import com.example.data.model.IncentiveField
import org.junit.Assert.assertEquals
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun seedWorkersHaveOnlyFixedData() {
        val workers = DefaultReportSeed.createInitialWorkers(reportId = 1L)
        assertEquals(22, workers.size)

        // Every worker has exactly the 4 fixed regular activities: 1500 + 150 + 200 + 150 = 2000
        workers.forEach { worker ->
            assertEquals(1500, worker.recordKeeping)
            assertEquals(150, worker.monthlyPhcMeeting)
            assertEquals(200, worker.vhnd)
            assertEquals(150, worker.vhnc)
            assertEquals(2000, worker.totalIncentive)
        }
        assertEquals(44000, workers.sumOf { it.totalIncentive })
    }

    @Test
    fun updatingActivityFieldRecalculatesTotalAccurately() {
        val worker = DefaultReportSeed.createInitialWorkers(reportId = 1L).first()
        val updated = worker.withValue(IncentiveField.JSY_ANC, 300)
        assertEquals(300, updated.getValue(IncentiveField.JSY_ANC))
        assertEquals(worker.totalIncentive + 300, updated.totalIncentive)
    }

    @Test
    fun standardFixedPresetSetsExpectedBaseline() {
        val worker = DefaultReportSeed.createInitialWorkers(reportId = 1L).first()
        val fixedOnly = worker.withStandardFixedOnly()
        assertEquals(2000, fixedOnly.totalIncentive)
    }
}
