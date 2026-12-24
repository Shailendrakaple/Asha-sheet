package com.example.data.local

object ExtraMoneySeed {
    // 22 ASHA workers from official Shendurwada PHC report EXTRA_MONEY_6c39a5a3.pdf
    val officialAshaList: List<Pair<String, Boolean>> = listOf(
        "Anjana Dadasaheb Magar" to true,
        "Bhagyashri Laxman Ragade" to true,
        "Chhaya Raghunath Mhaske" to false, // 4400 (vhnd 0)
        "Geeta Revanath Janjale" to true,
        "Jyoti Ganesh Karade" to true,
        "Jyoti Yogesh Shengule" to false, // 4400 (vhnd 0)
        "Kiran Dnyaneshwar Mahisamale" to true,
        "Lata Bhanudas Lahane" to true,
        "Mangal Ashok Gawande" to true,
        "Mangal Somnath Sukase" to true,
        "Manisha Ramesh Dubile" to false, // 4400 (vhnd 0)
        "Nagina Jafar Pathan" to true,
        "Pushpa Babasaheb Rodage" to true,
        "Ranjana Ashok Kale" to true,
        "Sarika Narayan Kale" to true,
        "Satyavati Eaknath Salve" to true,
        "Sharda Ashok Wagh" to true,
        "Shobha Pandurang Bhavar" to true,
        "Sonali Yogesh Rodge" to false, // 4400 (vhnd 0)
        "Sunita Sadanand Gaikwad" to true,
        "Surekha Haridas Sirsath" to false, // 4400 (vhnd 0)
        "Suvarna Raviraj Dubile" to true,
    )

    fun createInitialReport(): ExtraMoneyReportEntity = ExtraMoneyReportEntity(
        title = "ASHA Volunteer State Govt Extra Allowance Report - PHC Shendurwada",
        guidelineSubtitle = "As per Joint Director Mumbai letter guidelines",
        phcName = "Shendurwada",
        monthName = "September",
        year = "2026",
        leftSignatoryTitle = "Block Facilitator",
        leftSignatoryPlace = "PHC Shendurwada",
        rightSignatoryTitle = "Medical Officer",
        rightSignatoryPlace = "PHC Shendurwada",
    )

    fun createInitialRecords(reportId: Long): List<ExtraMoneyRecordEntity> =
        officialAshaList.mapIndexed { index, (name, _) ->
            ExtraMoneyRecordEntity(
                reportId = reportId,
                serialNo = index + 1,
                ashaName = name,
                infoReportAmount = 0,
                vhncMeetingAmount = 0,
                vhndAmount = 0,
                phcMeetingAmount = 0,
                covidDutyAmount = 0,
                additionalHonorarium = 0,
            )
        }

    fun createOfficialBaselineRecords(reportId: Long): List<ExtraMoneyRecordEntity> =
        officialAshaList.mapIndexed { index, (name, isFull) ->
            ExtraMoneyRecordEntity(
                reportId = reportId,
                serialNo = index + 1,
                ashaName = name,
                infoReportAmount = 3050,
                vhncMeetingAmount = 525,
                vhndAmount = if (isFull) 600 else 0,
                phcMeetingAmount = 325,
                covidDutyAmount = 500,
                additionalHonorarium = 5000,
            )
        }
}
