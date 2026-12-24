package com.example.data.local

object DefaultReportSeed {
    val months = listOf(
        "January",
        "February",
        "March",
        "April",
        "May",
        "June",
        "July",
        "August",
        "September",
        "October",
        "November",
        "December",
    )

    val defaultAshaNames = listOf(
        "Anjana Dadasaheb Magar",
        "Bhagyashri Laxman Ragade",
        "Chhaya Raghunath Mhaske",
        "Geeta Revanath Janjale",
        "Jyoti Yogesh Kardile",
        "Jyoti Yogesh Shengule",
        "Kiran Dnyaneshwar Mahisamale",
        "Lata Bhanudas Lahane",
        "Mangal Ashok Gawande",
        "Mangal Somnath Sukase",
        "Manisha Ramesh Dubile",
        "Nagina Jafar Pathan",
        "Pushpa Babasaheb Rodage",
        "Ranjana Ashok Kale",
        "Sarika Narayan Kale",
        "Satyavati Eaknath Salve",
        "Sharda Ashok Wagh",
        "Shobha Pandurang Bhavar",
        "Sonali Yogesh Rodge",
        "Sunita Sadanand Gaikwad",
        "Surekha Haridas Sirsath",
        "Suvarna Raviraj Dubile",
    )

    fun createInitialReport(): IncentiveReportEntity = IncentiveReportEntity(
        organizationTitle = "National Health Mission, Zilla Parishad Chh. Sambhajinagar",
        schemeTitle = "ASHA Volunteer Scheme 2025-26",
        phcName = "Shendurwada",
        monthName = "October",
        year = "2026",
        leftSignatoryTitle = "Block Facilitator",
        leftSignatoryPlace = "PHC Shendurwada",
        rightSignatoryTitle = "Medical Officer",
        rightSignatoryPlace = "PHC Shendurwada",
    )

    fun createInitialWorkers(reportId: Long): List<AshaWorkerEntity> = defaultAshaNames.mapIndexed { idx, name ->
        AshaWorkerEntity(
            reportId = reportId,
            serialNo = idx + 1,
            ashaName = name,
        ).withAllZero()
    }

    fun createFixedBaselineWorkers(reportId: Long): List<AshaWorkerEntity> = defaultAshaNames.mapIndexed { idx, name ->
        AshaWorkerEntity(
            reportId = reportId,
            serialNo = idx + 1,
            ashaName = name,
        ).withFixedOnly()
    }
}
