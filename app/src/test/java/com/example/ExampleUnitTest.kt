package com.example

import com.example.data.local.CustomWorkEntity
import com.example.data.local.DefaultReportSeed
import com.example.data.local.ExtraMoneySeed
import com.example.data.local.HeadwiseReportSeed
import com.example.data.model.IncentiveField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun seedWorkersStartEmptyWithZeroAmounts() {
        val workers = DefaultReportSeed.createInitialWorkers(reportId = 1L)
        assertEquals(22, workers.size)

        // As requested by user, all amounts start at 0 so progress bar is empty (0/22 submitted · ₹0)
        // while preserving worker names, villages, and account info
        workers.forEach { worker ->
            assertEquals(0, worker.recordKeeping)
            assertEquals(0, worker.monthlyPhcMeeting)
            assertEquals(0, worker.vhnd)
            assertEquals(0, worker.vhnc)
            assertEquals(0, worker.totalIncentive)
        }
        assertEquals(0, workers.sumOf { it.totalIncentive })
    }

    @Test
    fun fixedBaselineWorkersProvideStandardTwoThousandEach() {
        val workers = DefaultReportSeed.createFixedBaselineWorkers(reportId = 1L)
        assertEquals(22, workers.size)

        // 4 fixed regular activities: 1500 + 150 + 200 + 150 = 2000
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
        assertEquals(300, updated.totalIncentive)
    }

    @Test
    fun standardFixedPresetSetsExpectedBaseline() {
        val worker = DefaultReportSeed.createInitialWorkers(reportId = 1L).first()
        val fixedOnly = worker.withStandardFixedOnly()
        assertEquals(2000, fixedOnly.totalIncentive)
    }

    @Test
    fun extraMoneyInitialRecordsStartEmptyWithZeroAmounts() {
        val records = ExtraMoneySeed.createInitialRecords(reportId = 1L)
        assertEquals(22, records.size)

        records.forEach { record ->
            assertEquals(0, record.baseGovtAllowance)
            assertEquals(0, record.additionalHonorarium)
            assertEquals(0, record.totalAllowance)
        }
        assertEquals(0, records.sumOf { it.totalAllowance })
    }

    @Test
    fun extraMoneyOfficialBaselineMatchesOfficialPdfExactly() {
        val records = ExtraMoneySeed.createOfficialBaselineRecords(reportId = 1L)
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
        val record = ExtraMoneySeed.createInitialRecords(reportId = 1L).first()
        val noVhnd = record.withPreset(isFull = false)
        assertEquals(4400, noVhnd.baseGovtAllowance)
        assertEquals(9400, noVhnd.totalAllowance)

        val full = noVhnd.withPreset(isFull = true)
        assertEquals(5000, full.baseGovtAllowance)
        assertEquals(10000, full.totalAllowance)
    }

    @Test
    fun headwiseInitialRecordsStartEmptyWithZeroAmounts() {
        val records = HeadwiseReportSeed.createInitialRecords(reportId = 1L)
        assertEquals(44, records.size)

        records.forEach { record ->
            assertEquals(0, record.baseGovtAllowance)
            assertEquals(0, record.additionalHonorarium)
            assertEquals(0, record.totalAllowance)
        }
        assertEquals(0, records.sumOf { it.totalAllowance })
    }

    @Test
    fun headwiseOfficialBaselineMatchesOfficialPdfExactly() {
        val records = HeadwiseReportSeed.createOfficialBaselineRecords(reportId = 1L)
        assertEquals(44, records.size)

        val fullWorkers = records.filter { it.isFullAllowance }
        val noVhndWorkers = records.filter { it.isNoVhndAllowance }
        assertEquals(34, fullWorkers.size)
        assertEquals(10, noVhndWorkers.size)

        // Col 9 Base Total: 34 * 5000 + 10 * 4400 = 214000
        val baseTotal = records.sumOf { it.baseGovtAllowance }
        assertEquals(214000, baseTotal)

        // State Increase: 44 * 5000 = 220000
        val stateIncreaseTotal = records.sumOf { it.additionalHonorarium }
        assertEquals(220000, stateIncreaseTotal)

        // Col 10 Grand Total: 34 * 10000 + 10 * 9400 = 434000
        val grandTotal = records.sumOf { it.totalAllowance }
        assertEquals(434000, grandTotal)

        // Verify specific known workers from PDF
        val alka = records.first { it.serialNo == 1 }
        assertEquals("Alka Hairshchandi Walle", alka.ashaName)
        assertEquals("Pandharohal", alka.villageName)
        assertEquals(0, alka.vhndAmount)
        assertEquals(4400, alka.baseGovtAllowance)
        assertEquals(9400, alka.totalAllowance)

        val anita = records.first { it.serialNo == 2 }
        assertEquals("Anita Ramesh Namekar", anita.ashaName)
        assertEquals("Dahegaon", anita.villageName)
        assertEquals(600, anita.vhndAmount)
        assertEquals(5000, anita.baseGovtAllowance)
        assertEquals(10000, anita.totalAllowance)

        val yogita = records.first { it.serialNo == 44 }
        assertEquals("Yogita Suresh Patil", yogita.ashaName)
        assertEquals("Wazar", yogita.villageName)
        assertEquals(600, yogita.vhndAmount)
        assertEquals(5000, yogita.baseGovtAllowance)
        assertEquals(10000, yogita.totalAllowance)
    }

    @Test
    fun headwiseRecordCalculatesTotalsAndPresetsCorrectly() {
        val record = HeadwiseReportSeed.createInitialRecords(reportId = 1L).first()
        val full = record.withPreset(isFull = true)
        assertEquals(600, full.vhndAmount)
        assertEquals(5000, full.baseGovtAllowance)
        assertEquals(10000, full.totalAllowance)

        val noVhnd = full.withPreset(isFull = false)
        assertEquals(0, noVhnd.vhndAmount)
        assertEquals(4400, noVhnd.baseGovtAllowance)
        assertEquals(9400, noVhnd.totalAllowance)
    }

    @Test
    fun appScreenIncludesSettingsDestination() {
        val screens = AppScreen.entries
        assertEquals(true, screens.contains(AppScreen.SETTINGS))
        assertEquals(true, screens.contains(AppScreen.HOME))
    }

    @Test
    fun customWorkSupportsUpdatingNameAndRate() {
        val original = CustomWorkEntity(
            id = 1L,
            name = "Record Keeping",
            rate = 1500,
            category = "Fixed Monthly",
            unitLabel = "Per Month",
        )
        assertEquals("Record Keeping", original.name)
        assertEquals(1500, original.rate)

        val updated = original.copy(name = "Monthly Record Keeping", rate = 1800)
        assertEquals(1L, updated.id)
        assertEquals("Monthly Record Keeping", updated.name)
        assertEquals(1800, updated.rate)
    }

    @Test
    fun defaultCustomWorksIncludesAllNhmAndStateFundWorks() {
        val works = com.example.data.repository.ReportRepository.createDefaultCustomWorks()
        val monthlyWorks = works.filter { it.reportType == com.example.data.local.ReportWorkSection.MONTHLY.key }
        val extraWorks = works.filter { it.reportType == com.example.data.local.ReportWorkSection.EXTRA_MONEY.key }
        val headwiseWorks = works.filter { it.reportType == com.example.data.local.ReportWorkSection.HEADWISE.key }

        assertEquals(30, IncentiveField.entries.size)
        assertEquals(IncentiveField.entries.size, monthlyWorks.size)
        assertEquals(6, extraWorks.size)
        assertEquals(6, headwiseWorks.size)
        assertEquals(42, works.size)

        IncentiveField.entries.forEach { field ->
            assertTrue(
                "Missing NHM work ${field.shortLabel}",
                monthlyWorks.any { it.name == field.shortLabel },
            )
        }
        assertTrue(extraWorks.any { it.name.contains("Extra Allowance") && it.rate == 5000 })
        assertTrue(headwiseWorks.any { it.name.contains("MIS") && it.rate == 3050 })
    }

    @Test
    fun monthlyWorkerIncludesMaaMeetingAayushmanAndAbhaColumns() {
        val worker = DefaultReportSeed.createInitialWorkers(reportId = 1L).first()
            .withValue(IncentiveField.MAA_MEETING, 100)
            .withValue(IncentiveField.AAYUSHMAN_CARD, 25)
            .withValue(IncentiveField.ABHA_CARD, 30)
        assertEquals(155, worker.totalIncentive)
    }

    @Test
    fun reportSeedsAndMonthsUseEnglishLabels() {
        val devanagariRegex = Regex("[\\u0900-\\u097F]")
        assertEquals(12, DefaultReportSeed.months.size)
        assertEquals("January", DefaultReportSeed.months.first())
        assertEquals("December", DefaultReportSeed.months.last())

        val initialReport = DefaultReportSeed.createInitialReport()
        assertTrue(!devanagariRegex.containsMatchIn(initialReport.phcName))
        assertTrue(!devanagariRegex.containsMatchIn(initialReport.monthName))
        assertTrue(!devanagariRegex.containsMatchIn(initialReport.organizationTitle))

        DefaultReportSeed.createInitialWorkers(1L).forEach { worker ->
            assertTrue(!devanagariRegex.containsMatchIn(worker.ashaName))
        }
    }
}
