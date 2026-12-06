package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "extra_money_reports")
data class ExtraMoneyReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "आशा स्वंयसेवीकाना राज्यशासनाचा वाढीव मोबदला देण्याकरिता अहवाल प्रा. आ. केंद्र.... शेंदुरवांदा..",
    val guidelineSubtitle: String = "मा.सहसंचालक मुंबई यांचे पत्राच्या मार्गदर्शक सूचनेनुसार",
    val phcName: String = "शेंदुरवांदा",
    val monthName: String = "सप्टेंबर",
    val year: String = "2026",
    val leftSignatoryTitle: String = "गटप्रवर्तक",
    val leftSignatoryPlace: String = "प्रा. आ. केंद्र.....................",
    val rightSignatoryTitle: String = "वैद्यकीय अधिकारी",
    val rightSignatoryPlace: String = "प्रा. आ. केंद्र.....................",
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
        )
    }

    fun withAdditional(amount: Int): ExtraMoneyRecordEntity =
        copy(additionalHonorarium = amount.coerceIn(0, 99999))
}
