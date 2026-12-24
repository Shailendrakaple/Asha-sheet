package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "extra_money_reports")
data class ExtraMoneyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "ASHA Volunteer State Govt Extra Allowance Report - PHC Shendurwada",
    val guidelineSubtitle: String = "As per Joint Director Mumbai letter guidelines",
    val phcName: String = "Shendurwada",
    val monthName: String = "September",
    val year: String = "2026",
    val leftSignatoryTitle: String = "Block Facilitator",
    val leftSignatoryPlace: String = "PHC Shendurwada",
    val rightSignatoryTitle: String = "Medical Officer",
    val rightSignatoryPlace: String = "PHC Shendurwada",
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val displayTitle: String
        get() = "$monthName $year — $phcName"
}

@Entity(
    tableName = "extra_money_records",
    foreignKeys = [
        ForeignKey(
            entity = ExtraMoneyReportEntity::class,
            parentColumns = ["id"],
            childColumns = ["reportId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("reportId")],
)
data class ExtraMoneyRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: Long,
    val serialNo: Int,
    val ashaName: String,
    val infoReportAmount: Int = 3050,
    val vhncMeetingAmount: Int = 525,
    val vhndAmount: Int = 600,
    val phcMeetingAmount: Int = 325,
    val covidDutyAmount: Int = 500,
    val additionalHonorarium: Int = 5000,
) {
    val baseGovtAllowance: Int
        get() = infoReportAmount + vhncMeetingAmount + vhndAmount + phcMeetingAmount + covidDutyAmount

    val totalAllowance: Int
        get() = baseGovtAllowance + additionalHonorarium

    val isFullAllowance: Boolean
        get() = baseGovtAllowance == 5000

    val isNoVhndAllowance: Boolean
        get() = baseGovtAllowance == 4400

    fun withPreset(isFull: Boolean): ExtraMoneyRecordEntity {
        return copy(
            infoReportAmount = 3050,
            vhncMeetingAmount = 525,
            vhndAmount = if (isFull) 600 else 0,
            phcMeetingAmount = 325,
            covidDutyAmount = 500,
            additionalHonorarium = 5000,
        )
    }

    fun withAdditional(amount: Int): ExtraMoneyRecordEntity =
        copy(additionalHonorarium = amount.coerceIn(0, 99999))

    fun withAllZero(): ExtraMoneyRecordEntity = copy(
        infoReportAmount = 0,
        vhncMeetingAmount = 0,
        vhndAmount = 0,
        phcMeetingAmount = 0,
        covidDutyAmount = 0,
        additionalHonorarium = 0,
    )
}
