package com.example.data.local

object DefaultReportSeed {
    val marathiMonths = listOf(
        "जानेवारी",
        "फेब्रुवारी",
        "मार्च",
        "एप्रिल",
        "मे",
        "जून",
        "जुलै",
        "ऑगस्ट",
        "सप्टेंबर",
        "आक्टोबर",
        "नोव्हेंबर",
        "डिसेंबर",
    )

    val defaultAshaNames = listOf(
        "अंजना दादासाहेब मगर",
        "भाग्यश्री लक्ष्मण रगडे",
        "छाया रघुनाथ मस्के",
        "गीता रेवन नाथ जंजाळे",
        "ज्योती योगेश कर्डिले",
        "ज्योती योगेश शेंगुळे",
        "किरण ज्ञानेश्वर म्हैसमाळे",
        "लता भानुदास लहाने",
        "मंगल अशोक गावंडे",
        "मंगल सोमीनाथ सुकासे",
        "मनीषा रमेश दुबिले",
        "नगीना जाफर पठाण",
        "पुष्पा बाबासाहेब रोडगे",
        "रंजना अशोक काळे",
        "सारिका नारायण काळे",
        "सत्यवती एकनाथ साळवे",
        "शारदा अशोक वाघ",
        "शोभा पांडुरंग भवर",
        "सोनाली योगेश रोडगे",
        "सुनिता सदानंद गायकवाड",
        "सुरेखा हरिदास शिरसाट",
        "सुवर्णा रविराज दुबिले",
    )

    fun createInitialReport(): IncentiveReportEntity = IncentiveReportEntity(
        organizationTitle = "राष्ट्रीय आरोग्य अभियान जिल्हा परिषद छ.संभाजीनगर",
        schemeTitle = "आशा स्वंयसेविका योजना २०२५-२६",
        phcName = "शेंदूरवादा",
        monthName = "आक्टोबर",
        year = "2026",
        leftSignatoryTitle = "गटप्रवर्तक",
        leftSignatoryPlace = "प्रा. आ .केंद शेंदूरवादा",
        rightSignatoryTitle = "वैद्यकीय अधिकारी",
        rightSignatoryPlace = "प्रा. आ .केंद शेंदूरवादा",
    )

    fun createInitialWorkers(reportId: Long): List<AshaWorkerEntity> = defaultAshaNames.mapIndexed { idx, name ->
        AshaWorkerEntity(
            reportId = reportId,
            serialNo = idx + 1,
            ashaName = name,
        ).withFixedOnly()
    }
}
