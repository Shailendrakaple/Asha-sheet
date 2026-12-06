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

    @Test
    fun extraMoneySeedMatchesOfficialPdfExactly() {
        val records = com.example.data.local.ExtraMoneySeed.createInitialRecords(reportId = 1L)
        assertEquals(22, records.size)

        val fullWorkers = records.filter { it.isFullAllowance }
        val noVhndWorkers = records.filter { it.isNoVhndAllowance }
        assertEquals(17, fullWorkers.size)
        assertEquals(5, noVhndWorkers.size)

        // Col 3 Total = 1,07,000
        val baseTotal = records.sumOf { it.baseGovtAllowance }
        assertEquals(107000, baseTotal)

        // Col 4 Total = 1,10,000 (22 x 5,000)
        val extraTotal = records.sumOf { it.additionalHonorarium }
        assertEquals(110000, extraTotal)

        // Col 5 Total = 2,17,000
        val grandTotal = records.sumOf { it.totalAllowance }
        assertEquals(217000, grandTotal)
    }

    @Test
    fun extraMoneyPresetsToggleBetween5000And4400() {
        val record = com.example.data.local.ExtraMoneySeed.createInitialRecords(reportId = 1L).first()
        val noVhnd = record.withPreset(isFull = false)
        assertEquals(4400, noVhnd.baseGovtAllowance)
        assertEquals(9400, noVhnd.totalAllowance)

        val full = noVhnd.withPreset(isFull = true)
        assertEquals(5000, full.baseGovtAllowance)
        assertEquals(10000, full.totalAllowance)
    }
}
