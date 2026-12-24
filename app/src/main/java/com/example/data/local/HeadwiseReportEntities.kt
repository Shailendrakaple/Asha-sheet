package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "headwise_reports")
data class HeadwiseReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "ASHA State Govt Fund Headwise Report",
    val phcName: String = "Shendurwada",
    val talukaName: String = "Gangapur",
    val monthName: String = "November",
    val year: String = "2026",
    val leftSignatoryTitle: String = "Block Facilitator",
    val centerSignatoryTitle: String = "Health Assistant",
    val rightSignatoryTitle: String = "Medical Officer",
    val updatedAt: Long = System.currentTimeMillis(),
) {
    val displayTitle: String
        get() = "$monthName $year — PHC $phcName ($talukaName)"
}

@Entity(
    tableName = "headwise_records",
    foreignKeys = [
        ForeignKey(
            entity = HeadwiseReportEntity::class,
            parentColumns = ["id"],
            childColumns = ["reportId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("reportId")],
)
data class HeadwiseRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: Long,
    val serialNo: Int,
    val ashaName: String,
    val villageName: String,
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

    fun withPreset(isFull: Boolean): HeadwiseRecordEntity {
        return copy(
            infoReportAmount = 3050,
            vhncMeetingAmount = 525,
            vhndAmount = if (isFull) 600 else 0,
            phcMeetingAmount = 325,
            covidDutyAmount = 500,
            additionalHonorarium = 5000,
        )
    }

    fun withValues(
        info: Int = infoReportAmount,
        vhnc: Int = vhncMeetingAmount,
        vhnd: Int = vhndAmount,
        phc: Int = phcMeetingAmount,
        covid: Int = covidDutyAmount,
        extra: Int = additionalHonorarium,
    ): HeadwiseRecordEntity = copy(
        infoReportAmount = info.coerceAtLeast(0),
        vhncMeetingAmount = vhnc.coerceAtLeast(0),
        vhndAmount = vhnd.coerceAtLeast(0),
        phcMeetingAmount = phc.coerceAtLeast(0),
        covidDutyAmount = covid.coerceAtLeast(0),
        additionalHonorarium = extra.coerceAtLeast(0),
    )

    fun withAllZero(): HeadwiseRecordEntity = copy(
        infoReportAmount = 0,
        vhncMeetingAmount = 0,
        vhndAmount = 0,
        phcMeetingAmount = 0,
        covidDutyAmount = 0,
        additionalHonorarium = 0,
    )
}
