package com.example.data.local

data class HeadwiseWorkerSeedItem(
    val ashaName: String,
    val villageName: String,
    val isFullAllowance: Boolean,
)

object HeadwiseReportSeed {
    // 44 ASHA workers from official report ASHA_Vadiv_Mandhan_2026-11_e917effe.pdf
    val official44AshaList: List<HeadwiseWorkerSeedItem> = listOf(
        HeadwiseWorkerSeedItem("Alka Hairshchandi Walle", "Pandharohal", false),
        HeadwiseWorkerSeedItem("Anita Ramesh Namekar", "Dahegaon", true),
        HeadwiseWorkerSeedItem("Anita Vitthal Gavande", "Deokarwadi", false),
        HeadwiseWorkerSeedItem("Anjali Dnyandev Parde", "Sarangpur", false),
        HeadwiseWorkerSeedItem("Anjana Dadasaheb Magar", "Tandulwadi", true),
        HeadwiseWorkerSeedItem("Asha Bhagwan Jadhav", "Savkheda", true),
        HeadwiseWorkerSeedItem("Bebby Subash Sabale", "Tembhapuri", true),
        HeadwiseWorkerSeedItem("Bhagyashri Laxman Ragade", "Shendurwada", true),
        HeadwiseWorkerSeedItem("Chhaya Raghunath Mhaske", "Bhagatwadi", false),
        HeadwiseWorkerSeedItem("Geeta Revanath Janjale", "Guru Dhanora", true),
        HeadwiseWorkerSeedItem("Hujarabi Isaq Shaikh", "Rahimpur", true),
        HeadwiseWorkerSeedItem("Jyoti Ganesh Karade", "Guru Dhanora", true),
        HeadwiseWorkerSeedItem("Jyoti Yogesh Shengule", "Talpimpri", false),
        HeadwiseWorkerSeedItem("Kamal Vishnu Shelke", "Dhamori Bk.", true),
        HeadwiseWorkerSeedItem("Kiran Dnyaneshwar Mahisamale", "Shendurwada", true),
        HeadwiseWorkerSeedItem("Lata Bhanudas Lahane", "Nagapur", true),
        HeadwiseWorkerSeedItem("Mangal Ashok Gawande", "Mangegaon", true),
        HeadwiseWorkerSeedItem("Mangal Bhagchand Walle", "Savkheda", true),
        HeadwiseWorkerSeedItem("Mangal Somnath Sukase", "Harsuli", true),
        HeadwiseWorkerSeedItem("Manisha Ramesh Dubile", "Aurangpur", false),
        HeadwiseWorkerSeedItem("Maya Ravosahb Jadhav", "Savkheda", true),
        HeadwiseWorkerSeedItem("Meena Vishnu waghmare", "Borodi", true),
        HeadwiseWorkerSeedItem("Nagina Jafar Pathan", "Nandrabad", true),
        HeadwiseWorkerSeedItem("Pramila Sahdeo Lihnar", "Savkhedavasti", true),
        HeadwiseWorkerSeedItem("Pushpa Babasaheb Rodage", "Zanzardi", true),
        HeadwiseWorkerSeedItem("Pushpa Balu More", "Puri", true),
        HeadwiseWorkerSeedItem("Rani Raju Motichur", "Murmi", false),
        HeadwiseWorkerSeedItem("Ranjana Ashok Kale", "Shendurwada", true),
        HeadwiseWorkerSeedItem("Sangita Santosh Pawar", "Shahapur Kadim", false),
        HeadwiseWorkerSeedItem("Sarika Narayan Kale", "Mandwa", true),
        HeadwiseWorkerSeedItem("Satyavati Eaknath Salve", "Shendurwada", true),
        HeadwiseWorkerSeedItem("Seeta Navnath Shinde", "Narsapur", true),
        HeadwiseWorkerSeedItem("Sharda Ashok Wagh", "Malwadi", true),
        HeadwiseWorkerSeedItem("Shoba Sanjay Raut", "Dahegaon", true),
        HeadwiseWorkerSeedItem("Shobha Pandurang Bhavar", "Shivpur", true),
        HeadwiseWorkerSeedItem("Sonali Narhari Nikam", "Savkheda", true),
        HeadwiseWorkerSeedItem("Sonali Yogesh Rodge", "Kodapur", false),
        HeadwiseWorkerSeedItem("Sunita Eaknath Aadmane", "Savkheda", true),
        HeadwiseWorkerSeedItem("Sunita Sadanand Gaikwad", "Mahalaxmi Kheda", true),
        HeadwiseWorkerSeedItem("Surekha Haridas Sirsath", "Shankarpur", false),
        HeadwiseWorkerSeedItem("Suvarna Raviraj Dubile", "Shendurwada", true),
        HeadwiseWorkerSeedItem("Vaishali Balu Shinde", "Chandikpur", true),
        HeadwiseWorkerSeedItem("Vidya Santosh Kadare", "Savkheda", true),
        HeadwiseWorkerSeedItem("Yogita Suresh Patil", "Wazar", true),
    )

    fun createInitialReport(): HeadwiseReportEntity = HeadwiseReportEntity(
        title = "ASHA State Govt Fund Headwise Report",
        phcName = "Shendurwada",
        talukaName = "Gangapur",
        monthName = "November",
        year = "2026",
        leftSignatoryTitle = "Block Facilitator",
        centerSignatoryTitle = "Health Assistant",
        rightSignatoryTitle = "Medical Officer",
    )

    fun createInitialRecords(reportId: Long): List<HeadwiseRecordEntity> =
        official44AshaList.mapIndexed { index, item ->
            HeadwiseRecordEntity(
                reportId = reportId,
                serialNo = index + 1,
                ashaName = item.ashaName,
                villageName = item.villageName,
                infoReportAmount = 0,
                vhncMeetingAmount = 0,
                vhndAmount = 0,
                phcMeetingAmount = 0,
                covidDutyAmount = 0,
                additionalHonorarium = 0,
            )
        }

    fun createOfficialBaselineRecords(reportId: Long): List<HeadwiseRecordEntity> =
        official44AshaList.mapIndexed { index, item ->
            HeadwiseRecordEntity(
                reportId = reportId,
                serialNo = index + 1,
                ashaName = item.ashaName,
                villageName = item.villageName,
                infoReportAmount = 3050,
                vhncMeetingAmount = 525,
                vhndAmount = if (item.isFullAllowance) 600 else 0,
                phcMeetingAmount = 325,
                covidDutyAmount = 500,
                additionalHonorarium = 5000,
            )
        }
}
