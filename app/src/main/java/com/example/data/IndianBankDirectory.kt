package com.example.data

import androidx.compose.ui.graphics.Color

data class IndianBankInfo(
    val name: String,
    val shortCode: String,
    val accentHex: Long,
    val senderCodes: List<String>,
    val isPopular: Boolean = false
) {
    val accentColor: Color get() = Color(accentHex)
}

object IndianBankDirectory {

    val allBanks: List<IndianBankInfo> = listOf(
        IndianBankInfo(
            name = "HDFC Bank",
            shortCode = "HDFC",
            accentHex = 0xFF004C8F,
            senderCodes = listOf("HDFCBK", "HDFC", "HDFCCC", "HDFCBANK"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "State Bank of India",
            shortCode = "SBI",
            accentHex = 0xFF1A73E8,
            senderCodes = listOf("SBIINB", "SBIPSG", "CBSSBI", "SBICRD", "SBIUPI", "ATMSBI", "SBI"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "ICICI Bank",
            shortCode = "ICICI",
            accentHex = 0xFFF37021,
            senderCodes = listOf("ICICIB", "ICICI", "ICICIC", "ICICIBANK"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "Axis Bank",
            shortCode = "AXIS",
            accentHex = 0xFF97144D,
            senderCodes = listOf("AXISBK", "AXIS", "AXISBANK", "AXSBNK"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "Kotak Mahindra Bank",
            shortCode = "KOTAK",
            accentHex = 0xFFED1C24,
            senderCodes = listOf("KOTAKB", "KOTAK", "KMBL"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "IDFC FIRST Bank",
            shortCode = "IDFC",
            accentHex = 0xFF9C1D26,
            senderCodes = listOf("IDFCFB", "IDFCBK", "IDFC"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "Bank of Baroda",
            shortCode = "BOB",
            accentHex = 0xFFF26522,
            senderCodes = listOf("BOBTXN", "BOBSMS", "BOBCRM", "BARODA"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "Punjab National Bank",
            shortCode = "PNB",
            accentHex = 0xFFA20E37,
            senderCodes = listOf("PNBSMS", "PNB", "PNBBNK"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "Canara Bank",
            shortCode = "CANARA",
            accentHex = 0xFF0091D5,
            senderCodes = listOf("CANBNK", "CANARA"),
            isPopular = true
        ),
        IndianBankInfo(
            name = "IndusInd Bank",
            shortCode = "INDUS",
            accentHex = 0xFF8C1D40,
            senderCodes = listOf("INDUSB", "INDUSIND")
        ),
        IndianBankInfo(
            name = "Yes Bank",
            shortCode = "YES",
            accentHex = 0xFF0057A8,
            senderCodes = listOf("YESBNK", "YESBANK")
        ),
        IndianBankInfo(
            name = "Federal Bank",
            shortCode = "FED",
            accentHex = 0xFF004B87,
            senderCodes = listOf("FEDBNK", "FEDERAL")
        ),
        IndianBankInfo(
            name = "Union Bank of India",
            shortCode = "UNION",
            accentHex = 0xFF0066B3,
            senderCodes = listOf("UBOI", "UNIONB", "UNION BANK")
        ),
        IndianBankInfo(
            name = "Indian Bank",
            shortCode = "INDBK",
            accentHex = 0xFF1D4E89,
            senderCodes = listOf("INDBNK", "INDIAN BANK")
        ),
        IndianBankInfo(
            name = "Bank of India",
            shortCode = "BOI",
            accentHex = 0xFF005AA7,
            senderCodes = listOf("BOIIND", "BANK OF INDIA")
        ),
        IndianBankInfo(
            name = "RBL Bank",
            shortCode = "RBL",
            accentHex = 0xFF21409A,
            senderCodes = listOf("RBLBNK", "RBLCRD", "RBL")
        ),
        IndianBankInfo(
            name = "AU Small Finance Bank",
            shortCode = "AU",
            accentHex = 0xFF6B2D8B,
            senderCodes = listOf("AUBANK", "AUSFB")
        ),
        IndianBankInfo(
            name = "IDBI Bank",
            shortCode = "IDBI",
            accentHex = 0xFF00836C,
            senderCodes = listOf("IDBIBK", "IDBI")
        ),
        IndianBankInfo(
            name = "Bandhan Bank",
            shortCode = "BANDHAN",
            accentHex = 0xFF004B8D,
            senderCodes = listOf("BANDHN", "BANDHAN")
        ),
        IndianBankInfo(
            name = "Central Bank of India",
            shortCode = "CBI",
            accentHex = 0xFF005596,
            senderCodes = listOf("CENTBK", "CENTRAL BANK")
        ),
        IndianBankInfo(
            name = "Indian Overseas Bank",
            shortCode = "IOB",
            accentHex = 0xFF0054A6,
            senderCodes = listOf("IOBCHN", "IOB")
        ),
        IndianBankInfo(
            name = "UCO Bank",
            shortCode = "UCO",
            accentHex = 0xFF0066B2,
            senderCodes = listOf("UCOBNK", "UCO")
        ),
        IndianBankInfo(
            name = "Karnataka Bank",
            shortCode = "KBL",
            accentHex = 0xFF8B1D41,
            senderCodes = listOf("KBLBNK", "KARNATAKA")
        ),
        IndianBankInfo(
            name = "South Indian Bank",
            shortCode = "SIB",
            accentHex = 0xFF9A1B2F,
            senderCodes = listOf("SIBSMS", "SOUTH INDIAN")
        ),
        IndianBankInfo(
            name = "Standard Chartered",
            shortCode = "SCB",
            accentHex = 0xFF0072AA,
            senderCodes = listOf("SCBL", "STANCHART", "STANDARD CHARTERED")
        ),
        IndianBankInfo(
            name = "HSBC India",
            shortCode = "HSBC",
            accentHex = 0xFFDB0011,
            senderCodes = listOf("HSBCIN", "HSBC")
        ),
        IndianBankInfo(
            name = "DBS Bank",
            shortCode = "DBS",
            accentHex = 0xFFE31837,
            senderCodes = listOf("DBSBNK", "DBSBANK", "DIGIBK")
        ),
        IndianBankInfo(
            name = "Equitas Small Finance",
            shortCode = "EQUITAS",
            accentHex = 0xFF1F4E9E,
            senderCodes = listOf("EQUTAS", "EQUITAS")
        ),
        IndianBankInfo(
            name = "Ujjivan Small Finance",
            shortCode = "UJJIVAN",
            accentHex = 0xFF007A5E,
            senderCodes = listOf("UJJIVN", "UJJIVAN")
        ),
        IndianBankInfo(
            name = "Airtel Payments Bank",
            shortCode = "AIRTEL",
            accentHex = 0xFFE40000,
            senderCodes = listOf("AIRBNK", "AIRTEL")
        ),
        IndianBankInfo(
            name = "Paytm Payments Bank",
            shortCode = "PAYTM",
            accentHex = 0xFF00BAF2,
            senderCodes = listOf("PYTM", "PAYTMB")
        ),
        IndianBankInfo(
            name = "Jio Payments Bank",
            shortCode = "JIO",
            accentHex = 0xFF0A2885,
            senderCodes = listOf("JIOPAY", "JIOBNK")
        ),
        IndianBankInfo(
            name = "City Union Bank",
            shortCode = "CUB",
            accentHex = 0xFF00529B,
            senderCodes = listOf("CUBANK", "CITY UNION")
        ),
        IndianBankInfo(
            name = "Karur Vysya Bank",
            shortCode = "KVB",
            accentHex = 0xFF00843D,
            senderCodes = listOf("KVBSMS", "KARUR VYSYA")
        ),
        IndianBankInfo(
            name = "Bank of Maharashtra",
            shortCode = "BOM",
            accentHex = 0xFF005CA9,
            senderCodes = listOf("MAHABK", "MAHARASHTRA")
        ),
        IndianBankInfo(
            name = "Punjab & Sind Bank",
            shortCode = "PSB",
            accentHex = 0xFF006B3F,
            senderCodes = listOf("PSBSMS", "PUNJAB & SIND")
        ),
        IndianBankInfo(
            name = "Slice / North East SFB",
            shortCode = "SLICE",
            accentHex = 0xFF7B61FF,
            senderCodes = listOf("SLICE", "NESFB")
        )
    )

    val popularBanks: List<IndianBankInfo> = allBanks.filter { it.isPopular }

    fun findByName(name: String): IndianBankInfo? {
        val q = name.trim().lowercase()
        if (q.isEmpty()) return null
        return allBanks.firstOrNull { bank ->
            bank.name.equals(q, ignoreCase = true) ||
                bank.shortCode.equals(q, ignoreCase = true) ||
                bank.name.lowercase().contains(q)
        }
    }

    /**
     * Detects the Indian bank name from an SMS sender address (e.g. "VM-HDFCBK-S")
     * or from bank names mentioned inside the message body.
     */
    fun detectFromSms(sender: String, body: String): IndianBankInfo? {
        val normalizedSender = sender.uppercase().replace(Regex("[^A-Z0-9]"), "")
        if (normalizedSender.isNotEmpty()) {
            allBanks.firstOrNull { bank ->
                bank.senderCodes.any { code ->
                    val cleanCode = code.replace(" ", "")
                    normalizedSender.contains(cleanCode)
                }
            }?.let { return it }
        }

        val upperBody = body.uppercase()
        return allBanks.firstOrNull { bank ->
            upperBody.contains(bank.name.uppercase()) ||
                bank.senderCodes.any { code ->
                    code.length >= 4 && upperBody.contains(code)
                }
        }
    }

    fun search(query: String): List<IndianBankInfo> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return allBanks
        return allBanks.filter { bank ->
            bank.name.lowercase().contains(q) ||
                bank.shortCode.lowercase().contains(q)
        }
    }

    fun badgeCodeFor(bankName: String): String {
        findByName(bankName)?.let { return it.shortCode.take(4) }
        val words = bankName.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            words.size >= 2 -> words.take(3).joinToString("") { it.first().uppercase() }
            words.size == 1 -> words.first().take(4).uppercase()
            else -> "BANK"
        }
    }
}
