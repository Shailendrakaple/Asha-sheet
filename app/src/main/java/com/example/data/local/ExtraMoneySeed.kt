package com.example.data.local

object ExtraMoneySeed {
    // 22 ASHA workers from official Shendurwada PHC report EXTRA_MONEY_6c39a5a3.pdf
    val officialAshaList: List<Pair<String, Boolean>> = listOf(
        "अंजना दादासाहेब मगर" to true,
        "भाग्यश्री लक्ष्मण रगडे" to true,
        "छाया रघुनाथ मस्के" to false, // 4400 (vhnd 0)
        "गीता रेवननाथ जंजाळे" to true,
        "ज्योती गणेश करडे" to true,
        "ज्योती योगेश शेंगुळे" to false, // 4400 (vhnd 0)
        "किरण ज्ञानेश्वर म्हैसमाळे" to true,
        "लता भानुदास लहाने" to true,
        "मंगल अशोक गावंडे" to true,
        "मंगल सोमीनाथ सुकासे" to true,
        "मनीषा रमेश दुबिले" to false, // 4400 (vhnd 0)
        "नगीना जाफर पठाण" to true,
        "पुष्पा बाबासाहेब रोडगे" to true,
        "रंजना अशोक काळे" to true,
        "सारिका नारायण काळे" to true,
        "सत्यवती एकनाथ साळवे" to true,
        "शारदा अशोक वाघ" to true,
        "शोभा पांडुरंग भवर" to true,
        "सोनाली योगेश रोडगे" to false, // 4400 (vhnd 0)
        "सुनिता सदानंद गायकवाड" to true,
        "सुरेखा हरिदास शिरसाट" to false, // 4400 (vhnd 0)
        "सुवर्णा रविराज दुबिले" to true,
    )

    fun createInitialReport(): ExtraMoneyReportEntity = ExtraMoneyReportEntity(
        title = "आशा स्वंयसेवीकाना राज्यशासनाचा वाढीव मोबदला देण्याकरिता अहवाल प्रा. आ. केंद्र.... शेंदुरवांदा..",
        guidelineSubtitle = "मा.सहसंचालक मुंबई यांचे पत्राच्या मार्गदर्शक सूचनेनुसार",
        phcName = "शेंदुरवांदा",
        monthName = "सप्टेंबर",
        year = "2026",
        leftSignatoryTitle = "गटप्रवर्तक",
        leftSignatoryPlace = "प्रा. आ. केंद्र.....................",
        rightSignatoryTitle = "वैद्यकीय अधिकारी",
        rightSignatoryPlace = "प्रा. आ. केंद्र.....................",
    )

    fun createInitialRecords(reportId: Long): List<ExtraMoneyRecordEntity> =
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
