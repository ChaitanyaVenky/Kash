package com.example.parser

import com.example.data.CommitmentKind
import com.example.data.IndianBankDirectory
import com.example.data.TransactionCategory
import com.example.data.TransactionType

data class BalanceSnapshot(
    val balance: Double,
    val last4Digits: String?,
    val detectedBankName: String?,
    val isCardHint: Boolean,
    val rawText: String
)

data class ParsedTransaction(
    val type: TransactionType,
    val amount: Double,
    val last4Digits: String?,
    val isCardHint: Boolean,
    val merchantOrPayee: String,
    val timestamp: Long,
    val hasRecurringKeyword: Boolean,
    val suggestedCommitmentKind: CommitmentKind,
    val rawText: String,
    val availableBalance: Double? = null,
    val detectedBankName: String? = null,
    val isSalaryHint: Boolean = false,
    val category: TransactionCategory = TransactionCategory.OTHER
)

object TransactionSmsParser {

    private val hardIgnoreKeywords = listOf(
        "otp",
        "one time password",
        "verification code",
        "do not share",
        "failed",
        "declined",
        "unsuccessful",
        "could not be processed",
        "is due on",
        "statement is generated",
        "minimum due"
    )

    private val promoIgnoreKeywords = listOf(
        "apply now",
        "pre-approved",
        "eligible for",
        "loan offer",
        "special offer",
        "exclusive offer"
    )

    private val creditPatterns = listOf(
        Regex("""\bcredited\b""", RegexOption.IGNORE_CASE),
        Regex("""\breceived\b""", RegexOption.IGNORE_CASE),
        Regex("""\bdeposited\b""", RegexOption.IGNORE_CASE),
        Regex("""\brefund(?:ed)?\b""", RegexOption.IGNORE_CASE),
        Regex("""\bsalary\b""", RegexOption.IGNORE_CASE),
        Regex("""\bcr\.?\s+to\b""", RegexOption.IGNORE_CASE),
        Regex("""\badded\s+to\b""", RegexOption.IGNORE_CASE)
    )

    private val debitPatterns = listOf(
        Regex("""\bdebited\b""", RegexOption.IGNORE_CASE),
        Regex("""\bspent\b""", RegexOption.IGNORE_CASE),
        Regex("""\bpaid\b""", RegexOption.IGNORE_CASE),
        Regex("""\bsent\b""", RegexOption.IGNORE_CASE),
        Regex("""\bwithdrawn\b""", RegexOption.IGNORE_CASE),
        Regex("""\bcharged\b""", RegexOption.IGNORE_CASE),
        Regex("""\bpurchase\b""", RegexOption.IGNORE_CASE),
        Regex("""\bpayment\s+of\b""", RegexOption.IGNORE_CASE),
        Regex("""\bdr\.?\s+from\b""", RegexOption.IGNORE_CASE),
        Regex("""\bused\s+(?:at|on)\b""", RegexOption.IGNORE_CASE)
    )

    private val amountRegex = Regex(
        """(?:₹|rs\.?|inr)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""",
        RegexOption.IGNORE_CASE
    )

    private val availableBalancePatterns = listOf(
        Regex(
            """(?:avl\.?\s*bal(?:ance)?|available\s+bal(?:ance)?|a/c\s*bal(?:ance)?|closing\s+bal(?:ance)?|updated\s+bal(?:ance)?|clear\s+bal(?:ance)?|curr(?:ent)?\s+bal(?:ance)?|bal(?:ance)?|avl\.?\s*lmt|available\s+limit)\s*(?:is|[:=\-])?\s*(?:₹|rs\.?|inr)?\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            """(?:avl\.?\s*|available\s+|closing\s+|clear\s+|current\s+)?bal(?:ance)?\s+(?:in|of|for)\s+[^.\n]{2,50}?\b(?:is|[:=\-])\s*(?:₹|rs\.?|inr)?\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""",
            RegexOption.IGNORE_CASE
        ),
        Regex(
            """(?:bal(?:ance)?|lmt)\s*(?:₹|rs\.?|inr)\s*([0-9][0-9,]*(?:\.[0-9]{1,2})?)""",
            RegexOption.IGNORE_CASE
        )
    )

    private val salaryHintRegex = Regex(
        """\b(?:salary|payroll|sal\s*cr|sal\s*credit|monthly\s*sal)\b""",
        RegexOption.IGNORE_CASE
    )

    private val last4Patterns = listOf(
        Regex("""(?:a/c|acct|account|card)\s*(?:no\.?|number|ending(?:\s+with)?|#)?\s*[:\-]?\s*[x*]*([0-9]{4})\b""", RegexOption.IGNORE_CASE),
        Regex("""\b[x*]{2,}\s*([0-9]{4})\b""", RegexOption.IGNORE_CASE),
        Regex("""ending\s+(?:with\s+)?([0-9]{4})\b""", RegexOption.IGNORE_CASE)
    )

    private val cardHintRegex = Regex(
        """\b(?:credit\s+card|cc\s+xx|card\s*(?:no\.?|xx|\*\*|ending)|spent\s+on\s+.*card)\b""",
        RegexOption.IGNORE_CASE
    )

    private val infoMerchantRegex = Regex(
        """(?:info|remarks|desc|narration)\s*[:\-]\s*([^.\n;]{2,42})""",
        RegexOption.IGNORE_CASE
    )

    private val merchantClauseRegex = Regex(
        """\b(?:to|at|towards|for|via)\s+([A-Za-z0-9@._&*\- ]{2,36}?)(?=\s+(?:on\s+\d|at\s+\d|ref|utr|upi|avl|bal|not\s+you|if\s+not|call|sms)|[.;,\n]|$)""",
        RegexOption.IGNORE_CASE
    )

    private val fromMerchantRegex = Regex(
        """\bfrom\s+([A-Za-z0-9@._&*\- ]{2,32}?)(?=\s+(?:on\s+\d|ref|utr|avl|bal)|[.;,\n]|$)""",
        RegexOption.IGNORE_CASE
    )

    private val vpaRegex = Regex("""([a-zA-Z0-9._\-]{2,}@[a-zA-Z]{2,})""")

    private val emiKeywords = listOf(
        "emi", "ach", "nach", "loan", "bajaj fin", "bajaj finance", "hdfc ltd",
        "home loan", "car loan", "bike loan", "personal loan", "lic "
    )

    /**
     * Known subscriptions & popular services mapped to crisp display names so
     * subscription names always show cleanly in the transaction history.
     */
    private val knownSubscriptions: List<Pair<List<String>, String>> = listOf(
        listOf("netflix") to "Netflix",
        listOf("spotify") to "Spotify",
        listOf("amazon prime", "prime video", "prime member") to "Amazon Prime",
        listOf("youtube", "yt premium") to "YouTube Premium",
        listOf("jiohotstar", "disney+ hotstar", "hotstar", "disney+") to "JioHotstar",
        listOf("icloud", "apple.com/bill", "apple services", "apple one", "apple music") to "Apple / iCloud",
        listOf("google one", "google play", "google storage") to "Google One",
        listOf("swiggy one") to "Swiggy One",
        listOf("zomato gold") to "Zomato Gold",
        listOf("openai", "chatgpt") to "ChatGPT Plus",
        listOf("anthropic", "claude") to "Claude Pro",
        listOf("adobe") to "Adobe Creative Cloud",
        listOf("microsoft 365", "office 365", "xbox game pass") to "Microsoft 365",
        listOf("sonyliv", "sony liv") to "SonyLIV",
        listOf("zee5") to "ZEE5",
        listOf("jiocinema", "jio cinema") to "JioCinema",
        listOf("audible") to "Audible",
        listOf("linkedin") to "LinkedIn Premium",
        listOf("notion") to "Notion",
        listOf("cult.fit", "cultfit") to "Cult.fit",
        listOf("airtel black") to "Airtel Black"
    )

    private val subscriptionKeywords = listOf(
        "netflix", "spotify", "prime", "hotstar", "youtube", "apple.com/bill", "icloud",
        "disney", "jiohotstar", "google one", "swiggy one", "zomato gold", "autopay",
        "si ", "subscription", "membership", "openai", "chatgpt", "sonyliv", "zee5", "audible"
    )

    private val foodKeywords = listOf(
        "swiggy", "zomato", "blinkit", "zepto", "instamart", "bigbasket", "dmart",
        "mcdonald", "kfc", "domino", "pizza", "burger", "starbucks", "cafe", "coffee",
        "chai", "tea ", " tea", "restaurant", "bakery", "eatery", "dining", "eatfit", "dunzo",
        "grocer", "supermarket", "fresh", "biryani", "kitchen", "foods", "sweet", "haldiram"
    )

    private val travelKeywords = listOf(
        "uber", "ola", "rapido", "metro", "irctc", "makemytrip", "mmt", "goibibo",
        "redbus", "indigo", "air india", "akasa", "vistara", "spicejet", "cleartrip",
        "fuel", "petrol", "diesel", "shell", "hpcl", "bpcl", "iocl", "indianoil",
        "bharat petroleum", "fastag", "toll", "parking", "yulu", "flight", "rail", "cab"
    )

    private val shoppingKeywords = listOf(
        "amazon", "flipkart", "myntra", "ajio", "nykaa", "meesho", "croma",
        "reliance digital", "reliance retail", "decathlon", "zara", "h&m", "uniqlo",
        "westside", "tata cliq", "lenskart", "ikea", "mall", "mart", "store", "shopping"
    )

    private val billsKeywords = listOf(
        "electricity", "bescom", "tata power", "adani power", "mseb", "water bill",
        "gas bill", "indane", "hp gas", "bharat gas", "broadband", "act fibernet",
        "airtel", "jio", "vi ", "vodafone", "bsnl", "recharge", "dth", "tata play",
        "rent", "nobroker", "mygate", "maintenance", "insurance", "policybazaar", "billdesk"
    )

    private val healthKeywords = listOf(
        "apollo", "1mg", "pharmeasy", "medplus", "netmeds", "pharmacy", "medical",
        "hospital", "clinic", "doctor", "dental", "diagnostic", "pathology", "lab",
        "gym", "fitness", "health", "wellness"
    )

    private val entertainmentKeywords = listOf(
        "bookmyshow", "pvr", "inox", "cinepolis", "cinema", "movie", "multiplex",
        "district", "paytm insider", "zomato live", "concert", "theatre", "theater",
        "steam", "playstation", "psn", "xbox", "nintendo", "gaming", "esports",
        "bowling", "arcade", "amusement", "wonderla", "imagica", "pub", "brewery",
        "club", "lounge", "ticket", "event", "entertainment"
    )

    private val investmentKeywords = listOf(
        "zerodha", "groww", "kuvera", "coin", "upstox", "angel one", "angelone",
        "smallcase", "indmoney", "paytm money", "mutual fund", "sip ", "nps",
        "ppf", "demat", "icici direct", "hdfc sec", "sbi mutual", "nippon", "cams"
    )

    /**
     * Parses standalone bank balance enquiry SMS or UPI/Bank app balance-check notifications
     * (messages that report an authoritative Available Balance without a credit/debit event).
     */
    fun parseBalanceSnapshot(title: String, body: String): BalanceSnapshot? {
        val combined = listOf(title.trim(), body.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (combined.length < 8) return null
        val lower = combined.lowercase()
        if (hardIgnoreKeywords.any { lower.contains(it) }) return null
        if (promoIgnoreKeywords.any { lower.contains(it) }) return null

        val balance = extractAvailableBalance(combined) ?: return null
        val last4 = last4Patterns.firstNotNullOfOrNull { regex ->
            regex.find(combined)?.groupValues?.getOrNull(1)
        }
        val detectedBank = IndianBankDirectory.detectFromSms(title, body)?.name
        if (last4.isNullOrBlank() && detectedBank == null) return null

        val isCardHint = cardHintRegex.containsMatchIn(combined)
        return BalanceSnapshot(
            balance = balance,
            last4Digits = last4,
            detectedBankName = detectedBank,
            isCardHint = isCardHint,
            rawText = combined
        )
    }

    fun parse(title: String, body: String, timestamp: Long = System.currentTimeMillis()): ParsedTransaction? {
        val combined = listOf(title.trim(), body.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
            .replace(Regex("\\s+"), " ")
            .trim()

        if (combined.length < 8) return null

        val lower = combined.lowercase()
        if (hardIgnoreKeywords.any { lower.contains(it) }) {
            return null
        }

        val amountMatch = amountRegex.find(combined) ?: return null
        val amount = amountMatch.groupValues[1].replace(",", "").toDoubleOrNull()
        if (amount == null || amount <= 0.0) return null

        val hasCredit = creditPatterns.any { it.containsMatchIn(combined) }
        val hasDebit = debitPatterns.any { it.containsMatchIn(combined) }

        if (!hasCredit && !hasDebit) return null
        val hasSettlementCue = Regex("""\b(?:a/c|acct|account|card|upi|imps|neft|rtgs|utr|ref|bal|avl)\b""", RegexOption.IGNORE_CASE)
            .containsMatchIn(combined)
        if (!hasSettlementCue && promoIgnoreKeywords.any { lower.contains(it) }) {
            return null
        }

        val type = when {
            hasCredit && !hasDebit -> TransactionType.CREDIT
            hasDebit && !hasCredit -> TransactionType.DEBIT
            hasDebit && hasCredit -> {
                val creditIdx = creditPatterns.minOfOrNull { it.find(combined)?.range?.first ?: Int.MAX_VALUE } ?: Int.MAX_VALUE
                val debitIdx = debitPatterns.minOfOrNull { it.find(combined)?.range?.first ?: Int.MAX_VALUE } ?: Int.MAX_VALUE
                if (creditIdx < debitIdx) TransactionType.CREDIT else TransactionType.DEBIT
            }
            else -> return null
        }

        val last4 = last4Patterns.firstNotNullOfOrNull { regex ->
            regex.find(combined)?.groupValues?.getOrNull(1)
        }

        val isCardHint = cardHintRegex.containsMatchIn(combined)
        val rawMerchant = extractMerchant(title, combined, type)
        val matchedSubName = detectSubscriptionBrandName(combined)
        val merchant = matchedSubName ?: rawMerchant

        val hasRecurring = hasRecurringKeyword(combined) || matchedSubName != null
        val suggestedKind = suggestCommitmentKind(combined)
        val availableBalance = extractAvailableBalance(combined)
        val detectedBank = IndianBankDirectory.detectFromSms(title, body)?.name
        val isSalaryHint = type == TransactionType.CREDIT && salaryHintRegex.containsMatchIn(combined)
        val category = detectCategory(
            text = combined,
            merchant = merchant,
            type = type,
            isSalaryHint = isSalaryHint,
            matchedSubscriptionName = matchedSubName
        )

        return ParsedTransaction(
            type = type,
            amount = amount,
            last4Digits = last4,
            isCardHint = isCardHint,
            merchantOrPayee = merchant,
            timestamp = timestamp,
            hasRecurringKeyword = hasRecurring,
            suggestedCommitmentKind = suggestedKind,
            rawText = combined,
            availableBalance = availableBalance,
            detectedBankName = detectedBank,
            isSalaryHint = isSalaryHint,
            category = category
        )
    }

    fun detectSubscriptionBrandName(text: String): String? {
        val lower = text.lowercase()
        for ((keys, cleanName) in knownSubscriptions) {
            if (keys.any { lower.contains(it) }) {
                return cleanName
            }
        }
        return null
    }

    fun detectCategory(
        text: String,
        merchant: String,
        type: TransactionType,
        isSalaryHint: Boolean = false,
        matchedSubscriptionName: String? = null
    ): TransactionCategory {
        val hay = "$text $merchant".lowercase()
        if (isSalaryHint || (type == TransactionType.CREDIT && salaryHintRegex.containsMatchIn(hay))) {
            return TransactionCategory.SALARY
        }
        if (emiKeywords.any { hay.contains(it) }) {
            return TransactionCategory.EMI
        }
        if (matchedSubscriptionName != null ||
            subscriptionKeywords.any { hay.contains(it) } ||
            Regex("""\bsi\b|\bmandate\b""", RegexOption.IGNORE_CASE).containsMatchIn(hay)
        ) {
            return TransactionCategory.SUBSCRIPTION
        }
        if (foodKeywords.any { hay.contains(it) }) {
            return TransactionCategory.FOOD
        }
        if (entertainmentKeywords.any { hay.contains(it) }) {
            return TransactionCategory.ENTERTAINMENT
        }
        if (investmentKeywords.any { hay.contains(it) }) {
            return TransactionCategory.INVESTMENT
        }
        if (travelKeywords.any { hay.contains(it) }) {
            return TransactionCategory.TRAVEL
        }
        if (healthKeywords.any { hay.contains(it) }) {
            return TransactionCategory.HEALTH
        }
        if (billsKeywords.any { hay.contains(it) }) {
            return TransactionCategory.BILLS
        }
        if (shoppingKeywords.any { hay.contains(it) }) {
            return TransactionCategory.SHOPPING
        }
        if (type == TransactionType.CREDIT) {
            return TransactionCategory.TRANSFER
        }
        return TransactionCategory.OTHER
    }

    fun extractAvailableBalance(text: String): Double? {
        for (pattern in availableBalancePatterns) {
            val match = pattern.find(text) ?: continue
            val parsed = match.groupValues.getOrNull(1)?.replace(",", "")?.toDoubleOrNull()
            if (parsed != null && parsed >= 0.0) {
                return parsed
            }
        }
        return null
    }

    fun hasRecurringKeyword(text: String): Boolean {
        val lower = text.lowercase()
        return emiKeywords.any { lower.contains(it) } ||
            subscriptionKeywords.any { lower.contains(it) } ||
            Regex("""\bsi\b|\bmandate\b""", RegexOption.IGNORE_CASE).containsMatchIn(text)
    }

    fun suggestCommitmentKind(text: String): CommitmentKind {
        val lower = text.lowercase()
        return if (emiKeywords.any { lower.contains(it) }) {
            CommitmentKind.EMI
        } else {
            CommitmentKind.SUBSCRIPTION
        }
    }

    private fun extractMerchant(title: String, text: String, type: TransactionType): String {
        val infoMatch = infoMerchantRegex.find(text)?.groupValues?.getOrNull(1)?.trim()
        if (!infoMatch.isNullOrBlank()) {
            return cleanMerchantName(infoMatch)
        }

        val clauseMatch = merchantClauseRegex.find(text)?.groupValues?.getOrNull(1)?.trim()
        if (!clauseMatch.isNullOrBlank() && !isNoiseMerchant(clauseMatch)) {
            return cleanMerchantName(clauseMatch)
        }

        if (type == TransactionType.CREDIT) {
            val fromMatch = fromMerchantRegex.find(text)?.groupValues?.getOrNull(1)?.trim()
            if (!fromMatch.isNullOrBlank() && !isNoiseMerchant(fromMatch)) {
                return cleanMerchantName(fromMatch)
            }
        }

        val vpaMatch = vpaRegex.find(text)?.groupValues?.getOrNull(1)
        if (!vpaMatch.isNullOrBlank()) {
            return vpaMatch
        }

        val cleanTitle = title.trim()
        if (cleanTitle.isNotBlank() &&
            !cleanTitle.contains("message", ignoreCase = true) &&
            !Regex("""^[A-Z]{2}-[A-Z0-9]{4,8}(?:-[A-Z])?$""").matches(cleanTitle.uppercase())
        ) {
            return cleanMerchantName(cleanTitle)
        }

        return if (type == TransactionType.CREDIT) "Bank Credit" else "UPI / Card Spend"
    }

    private fun isNoiseMerchant(candidate: String): Boolean {
        val lower = candidate.lowercase().trim()
        return lower.startsWith("a/c") ||
            lower.startsWith("acct") ||
            lower.startsWith("account") ||
            lower.startsWith("your ") ||
            lower.startsWith("card") ||
            lower.all { it.isDigit() || it == 'x' || it == '*' }
    }

    private fun cleanMerchantName(raw: String): String {
        return raw
            .replace(Regex("""^(UPI|IMPS|NEFT|ACH|POS|VPS)[/\-: ]+""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .take(36)
            .ifBlank { "Transaction" }
    }
}
