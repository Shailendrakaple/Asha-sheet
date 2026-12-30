package com.example.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.data.model.ActivityGroup
import com.example.data.model.IncentiveField

@Entity(tableName = "incentive_reports")
data class IncentiveReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val organizationTitle: String = "National Health Mission, Zilla Parishad Chh. Sambhajinagar",
    val schemeTitle: String = "ASHA Volunteer Scheme 2025-26",
    val phcName: String = "Shendurwada",
    val monthName: String = "October",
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
    tableName = "asha_workers",
    foreignKeys = [
        ForeignKey(
            entity = IncentiveReportEntity::class,
            parentColumns = ["id"],
            childColumns = ["reportId"],
            onDelete = ForeignKey.CASCADE,
        )
    ],
    indices = [Index("reportId")],
)
data class AshaWorkerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportId: Long,
    val serialNo: Int,
    val ashaName: String,
    val recordKeeping: Int = 1500,
    val monthlyPhcMeeting: Int = 150,
    val vhnd: Int = 200,
    val vhnc: Int = 150,
    val ri1Year: Int = 0,
    val ri15Year: Int = 0,
    val ri5YearDpt: Int = 0,
    val hbnc: Int = 0,
    val hbyc: Int = 0,
    val ifaSyrup: Int = 100,
    val lbwChildVisit: Int = 0,
    val jsyAnc: Int = 0,
    val jsyDelivery: Int = 0,
    val womanIfaTablet: Int = 50,
    val maaMeeting: Int = 0,
    val aayushmanCard: Int = 0,
    val ncdFollowup: Int = 0,
    val menstrualHygiene: Int = 0,
    val kishorBaithak: Int = 50,
    val antara: Int = 0,
    val ppicudPaiucd: Int = 0,
    val esb2YearGap: Int = 0,
    val esb3YearGap: Int = 0,
    val tbSputum: Int = 0,
    val newTbPatient: Int = 0,
    val newLeprosySearch: Int = 0,
    val malariaBs: Int = 0,
    val arogyaVardhini: Int = 0,
    val abhaCard: Int = 0,
    val nrhmFlexipool: Int = 150,
) {
    val totalIncentive: Int
        get() = recordKeeping + monthlyPhcMeeting + vhnd + vhnc +
            ri1Year + ri15Year + ri5YearDpt +
            hbnc + hbyc + ifaSyrup + lbwChildVisit +
            jsyAnc + jsyDelivery + womanIfaTablet + maaMeeting + aayushmanCard +
            ncdFollowup + menstrualHygiene + kishorBaithak +
            antara + ppicudPaiucd + esb2YearGap + esb3YearGap +
            tbSputum + newTbPatient + newLeprosySearch +
            malariaBs + arogyaVardhini + abhaCard + nrhmFlexipool

    fun getValue(field: IncentiveField): Int = when (field) {
        IncentiveField.RECORD_KEEPING -> recordKeeping
        IncentiveField.MONTHLY_PHC_MEETING -> monthlyPhcMeeting
        IncentiveField.VHND -> vhnd
        IncentiveField.VHNC -> vhnc
        IncentiveField.RI_1_YEAR -> ri1Year
        IncentiveField.RI_1_5_YEAR -> ri15Year
        IncentiveField.RI_5_YEAR_DPT -> ri5YearDpt
        IncentiveField.HBNC -> hbnc
        IncentiveField.HBYC -> hbyc
        IncentiveField.IFA_SYRUP -> ifaSyrup
        IncentiveField.LBW_CHILD_VISIT -> lbwChildVisit
        IncentiveField.JSY_ANC -> jsyAnc
        IncentiveField.JSY_DELIVERY -> jsyDelivery
        IncentiveField.WOMAN_IFA_TABLET -> womanIfaTablet
        IncentiveField.MAA_MEETING -> maaMeeting
        IncentiveField.AAYUSHMAN_CARD -> aayushmanCard
        IncentiveField.NCD_FOLLOWUP -> ncdFollowup
        IncentiveField.MENSTRUAL_HYGIENE -> menstrualHygiene
        IncentiveField.KISHOR_BAITHAK -> kishorBaithak
        IncentiveField.ANTARA -> antara
        IncentiveField.PPICUD_PAIUCD -> ppicudPaiucd
        IncentiveField.ESB_2_YEAR_GAP -> esb2YearGap
        IncentiveField.ESB_3_YEAR_GAP -> esb3YearGap
        IncentiveField.TB_SPUTUM -> tbSputum
        IncentiveField.NEW_TB_PATIENT -> newTbPatient
        IncentiveField.NEW_LEPROSY_SEARCH -> newLeprosySearch
        IncentiveField.MALARIA_BS -> malariaBs
        IncentiveField.AROGYA_VARDHINI -> arogyaVardhini
        IncentiveField.ABHA_CARD -> abhaCard
        IncentiveField.NRHM_FLEXIPOOL -> nrhmFlexipool
    }

    fun withValue(field: IncentiveField, value: Int): AshaWorkerEntity {
        val safe = value.coerceIn(0, 99999)
        return when (field) {
            IncentiveField.RECORD_KEEPING -> copy(recordKeeping = safe)
            IncentiveField.MONTHLY_PHC_MEETING -> copy(monthlyPhcMeeting = safe)
            IncentiveField.VHND -> copy(vhnd = safe)
            IncentiveField.VHNC -> copy(vhnc = safe)
            IncentiveField.RI_1_YEAR -> copy(ri1Year = safe)
            IncentiveField.RI_1_5_YEAR -> copy(ri15Year = safe)
            IncentiveField.RI_5_YEAR_DPT -> copy(ri5YearDpt = safe)
            IncentiveField.HBNC -> copy(hbnc = safe)
            IncentiveField.HBYC -> copy(hbyc = safe)
            IncentiveField.IFA_SYRUP -> copy(ifaSyrup = safe)
            IncentiveField.LBW_CHILD_VISIT -> copy(lbwChildVisit = safe)
            IncentiveField.JSY_ANC -> copy(jsyAnc = safe)
            IncentiveField.JSY_DELIVERY -> copy(jsyDelivery = safe)
            IncentiveField.WOMAN_IFA_TABLET -> copy(womanIfaTablet = safe)
            IncentiveField.MAA_MEETING -> copy(maaMeeting = safe)
            IncentiveField.AAYUSHMAN_CARD -> copy(aayushmanCard = safe)
            IncentiveField.NCD_FOLLOWUP -> copy(ncdFollowup = safe)
            IncentiveField.MENSTRUAL_HYGIENE -> copy(menstrualHygiene = safe)
            IncentiveField.KISHOR_BAITHAK -> copy(kishorBaithak = safe)
            IncentiveField.ANTARA -> copy(antara = safe)
            IncentiveField.PPICUD_PAIUCD -> copy(ppicudPaiucd = safe)
            IncentiveField.ESB_2_YEAR_GAP -> copy(esb2YearGap = safe)
            IncentiveField.ESB_3_YEAR_GAP -> copy(esb3YearGap = safe)
            IncentiveField.TB_SPUTUM -> copy(tbSputum = safe)
            IncentiveField.NEW_TB_PATIENT -> copy(newTbPatient = safe)
            IncentiveField.NEW_LEPROSY_SEARCH -> copy(newLeprosySearch = safe)
            IncentiveField.MALARIA_BS -> copy(malariaBs = safe)
            IncentiveField.AROGYA_VARDHINI -> copy(arogyaVardhini = safe)
            IncentiveField.ABHA_CARD -> copy(abhaCard = safe)
            IncentiveField.NRHM_FLEXIPOOL -> copy(nrhmFlexipool = safe)
        }
    }

    fun groupTotal(group: ActivityGroup): Int = group.fields.sumOf { getValue(it) }

    fun withStandardFixedOnly(): AshaWorkerEntity = copy(
        recordKeeping = 1500,
        monthlyPhcMeeting = 150,
        vhnd = 200,
        vhnc = 150,
        ri1Year = 0,
        ri15Year = 0,
        ri5YearDpt = 0,
        hbnc = 0,
        hbyc = 0,
        ifaSyrup = 0,
        lbwChildVisit = 0,
        jsyAnc = 0,
        jsyDelivery = 0,
        womanIfaTablet = 0,
        maaMeeting = 0,
        aayushmanCard = 0,
        ncdFollowup = 0,
        menstrualHygiene = 0,
        kishorBaithak = 0,
        antara = 0,
        ppicudPaiucd = 0,
        esb2YearGap = 0,
        esb3YearGap = 0,
        tbSputum = 0,
        newTbPatient = 0,
        newLeprosySearch = 0,
        malariaBs = 0,
        arogyaVardhini = 0,
        abhaCard = 0,
        nrhmFlexipool = 0,
    )

    fun withFixedOnly(): AshaWorkerEntity = withStandardFixedOnly()

    fun withAllZero(): AshaWorkerEntity = copy(
        recordKeeping = 0,
        monthlyPhcMeeting = 0,
        vhnd = 0,
        vhnc = 0,
        ri1Year = 0,
        ri15Year = 0,
        ri5YearDpt = 0,
        hbnc = 0,
        hbyc = 0,
        ifaSyrup = 0,
        lbwChildVisit = 0,
        jsyAnc = 0,
        jsyDelivery = 0,
        womanIfaTablet = 0,
        maaMeeting = 0,
        aayushmanCard = 0,
        ncdFollowup = 0,
        menstrualHygiene = 0,
        kishorBaithak = 0,
        antara = 0,
        ppicudPaiucd = 0,
        esb2YearGap = 0,
        esb3YearGap = 0,
        tbSputum = 0,
        newTbPatient = 0,
        newLeprosySearch = 0,
        malariaBs = 0,
        arogyaVardhini = 0,
        abhaCard = 0,
        nrhmFlexipool = 0,
    )
}
