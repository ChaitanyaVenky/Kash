package com.example.data

import androidx.room.withTransaction
import com.example.parser.BalanceSnapshot
import com.example.parser.ParsedTransaction
import com.example.parser.TransactionSmsParser
import com.example.security.CreditCardSecret
import com.example.security.VaultSecretStore
import com.example.sms.LocalSmsMessage
import com.example.sms.SmsSyncResult
import com.example.util.Formatters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.security.MessageDigest
import java.util.Calendar

class FinanceRepository(
    private val db: KashDatabase,
    private val secretStore: VaultSecretStore
) {
    private val bankAccountDao = db.bankAccountDao()
    private val creditCardDao = db.creditCardDao()
    private val transactionDao = db.transactionDao()
    private val queueDao = db.rawNotificationQueueDao()
    private val commitmentDao = db.recurringCommitmentDao()
    private val suggestionDao = db.pendingSuggestionDao()

    private val queueMutex = Mutex()

    val bankAccounts: Flow<List<BankAccount>> = bankAccountDao.observeAll()
    val creditCards: Flow<List<CreditCardMeta>> = creditCardDao.observeAll()
    val transactions: Flow<List<TransactionRecord>> = transactionDao.observeAll()
    val recurringCommitments: Flow<List<RecurringCommitment>> = commitmentDao.observeAll()
    val pendingSuggestions: Flow<List<PendingSuggestion>> = suggestionDao.observePending()
    val unprocessedQueueCount: Flow<Int> = queueDao.observeUnprocessedCount()

    // --- Bank Accounts ---
    suspend fun saveBankAccount(account: BankAccount): Long = bankAccountDao.insert(account)

    suspend fun updateBankAccount(account: BankAccount) = bankAccountDao.update(account)

    suspend fun deleteBankAccount(accountId: Long) = bankAccountDao.deleteById(accountId)

    suspend fun adjustBankBalance(accountId: Long, newBalance: Double) {
        val account = bankAccountDao.getById(accountId) ?: return
        bankAccountDao.update(account.copy(currentBalance = newBalance))
    }

    suspend fun getBankAccountsOnce(): List<BankAccount> = bankAccountDao.getAllOnce()

    // --- Credit Card Vault (Metadata in SQLCipher Room, Secrets in Keystore) ---
    suspend fun saveCreditCard(
        meta: CreditCardMeta,
        fullCardNumber: String,
        expiryMmYy: String,
        cvv: String,
        preserveBlankSecrets: Boolean = false
    ): Long {
        val id = creditCardDao.insert(meta)
        val effectiveId = if (meta.id != 0L) meta.id else id
        if (fullCardNumber.isNotBlank() || expiryMmYy.isNotBlank() || cvv.isNotBlank()) {
            secretStore.saveCardSecret(
                cardId = effectiveId,
                fullCardNumber = fullCardNumber,
                expiryMmYy = expiryMmYy,
                cvv = cvv,
                preserveBlankFields = preserveBlankSecrets
            )
        }
        return effectiveId
    }

    suspend fun updateCreditCardMeta(meta: CreditCardMeta) = creditCardDao.update(meta)

    suspend fun deleteCreditCard(cardId: Long) {
        creditCardDao.deleteById(cardId)
        secretStore.deleteCardSecret(cardId)
    }

    fun getCardSecret(cardId: Long): CreditCardSecret? = secretStore.getCardSecret(cardId)

    // --- Transactions (Manual & Auto-Parsed) ---
    suspend fun addManualTransaction(
        type: TransactionType,
        amount: Double,
        linkedSourceType: LinkedSourceType,
        linkedSourceId: Long?,
        merchantOrPayee: String,
        timestamp: Long = System.currentTimeMillis(),
        category: TransactionCategory? = null
    ): Long {
        val last4 = resolveLast4(linkedSourceType, linkedSourceId)
        val cleanMerchant = merchantOrPayee.trim().ifBlank { "Manual Entry" }
        val resolvedCategory = category ?: TransactionSmsParser.detectCategory(
            text = cleanMerchant,
            merchant = cleanMerchant,
            type = type
        )
        val record = TransactionRecord(
            type = type,
            amount = amount,
            accountOrCardLast4 = last4,
            linkedSourceType = linkedSourceType,
            linkedSourceId = linkedSourceId,
            merchantOrPayee = cleanMerchant,
            timestamp = timestamp,
            sourceAppPackage = "manual",
            rawSnippet = "",
            isManual = true,
            category = resolvedCategory
        )
        return db.withTransaction {
            val id = transactionDao.insert(record)
            applyBalanceAdjustment(linkedSourceType, linkedSourceId, type, amount, reverse = false)
            id
        }
    }

    suspend fun updateTransaction(updated: TransactionRecord) {
        db.withTransaction {
            val existing = transactionDao.getById(updated.id)
            if (existing != null) {
                applyBalanceAdjustment(
                    existing.linkedSourceType,
                    existing.linkedSourceId,
                    existing.type,
                    existing.amount,
                    reverse = true
                )
            }
            val resolvedLast4 = when {
                updated.linkedSourceType != LinkedSourceType.UNLINKED ->
                    resolveLast4(updated.linkedSourceType, updated.linkedSourceId)
                        ?: updated.accountOrCardLast4
                existing != null && existing.linkedSourceType == LinkedSourceType.UNLINKED ->
                    updated.accountOrCardLast4 ?: existing.accountOrCardLast4
                else -> updated.accountOrCardLast4
            }
            transactionDao.update(updated.copy(accountOrCardLast4 = resolvedLast4))
            applyBalanceAdjustment(
                updated.linkedSourceType,
                updated.linkedSourceId,
                updated.type,
                updated.amount,
                reverse = false
            )
        }
    }

    suspend fun deleteTransaction(transactionId: Long) {
        db.withTransaction {
            val existing = transactionDao.getById(transactionId) ?: return@withTransaction
            applyBalanceAdjustment(
                existing.linkedSourceType,
                existing.linkedSourceId,
                existing.type,
                existing.amount,
                reverse = true
            )
            transactionDao.deleteById(transactionId)
        }
    }

    // --- Local SMS Live Receiver & Full Inbox Auto-Discovery ---
    suspend fun enqueueLocalSms(
        sender: String,
        body: String,
        receivedAt: Long = System.currentTimeMillis()
    ) {
        val normalized = "${sender.trim()}|${body.trim()}".lowercase()
        if (normalized.length < 10) return
        val hash = sha256("sms|$receivedAt|$normalized")
        if (queueDao.countExactHash(hash) > 0) return
        val recentDup = queueDao.countRecentDuplicate(sha256(normalized), receivedAt - 120_000L)
        if (recentDup > 0) return

        queueDao.insert(
            RawNotificationQueue(
                packageName = "local_sms",
                title = sender.trim(),
                body = body.trim(),
                payloadHash = hash,
                receivedAt = receivedAt
            )
        )
        processPendingQueue()
    }

    /**
     * Scans local device SMS messages (ordered oldest -> newest), auto-discovers bank accounts,
     * syncs authoritative available balances, imports transactions without duplicates,
     * and detects the salary credited date to anchor the monthly pay cycle.
     */
    suspend fun syncLocalSmsInbox(messages: List<LocalSmsMessage>): SmsSyncResult {
        return queueMutex.withLock {
            var importedTx = 0
            var discoveredAccounts = 0
            var latestSalaryTimestamp = 0L
            val recentSuggestionCutoff = System.currentTimeMillis() - (35L * 24 * 60 * 60 * 1000L)

            for (msg in messages) {
                val normalized = "${msg.address.trim()}|${msg.body.trim()}".lowercase()
                val hash = sha256("sms|${msg.timestampMs}|$normalized")
                if (queueDao.countExactHash(hash) > 0) continue

                val parsed = TransactionSmsParser.parse(msg.address, msg.body, msg.timestampMs)
                if (parsed == null) {
                    // Also handle standalone Balance Enquiry SMS (e.g. missed call / balance check)
                    val balanceSnap = TransactionSmsParser.parseBalanceSnapshot(msg.address, msg.body)
                    if (balanceSnap != null) {
                        val updated = applyBalanceSnapshotInternal(balanceSnap, autoDiscoverAccount = true)
                        if (updated) {
                            queueDao.insert(
                                RawNotificationQueue(
                                    packageName = "local_sms",
                                    title = msg.address.trim(),
                                    body = msg.body.trim(),
                                    payloadHash = hash,
                                    receivedAt = msg.timestampMs,
                                    processed = true,
                                    parseStatus = "BALANCE_SYNCED"
                                )
                            )
                        }
                    }
                    continue
                }

                // Mark in queue first so re-scans never duplicate this SMS
                queueDao.insert(
                    RawNotificationQueue(
                        packageName = "local_sms",
                        title = msg.address.trim(),
                        body = msg.body.trim(),
                        payloadHash = hash,
                        receivedAt = msg.timestampMs,
                        processed = true,
                        parseStatus = "PARSED"
                    )
                )

                val outcome = commitParsedTransactionInternal(
                    parsed = parsed,
                    sourcePackage = "local_sms",
                    autoDiscoverAccount = true,
                    createSuggestions = msg.timestampMs >= recentSuggestionCutoff
                )
                importedTx++
                if (outcome.createdAccount) discoveredAccounts++
                if (parsed.isSalaryHint && parsed.timestamp > latestSalaryTimestamp) {
                    latestSalaryTimestamp = parsed.timestamp
                }
            }

            val detectedDay = if (latestSalaryTimestamp > 0L) {
                val day = Formatters.dayOfMonth(latestSalaryTimestamp)
                secretStore.setSalaryCycleDay(day)
                day
            } else {
                secretStore.getSalaryCycleDay()
            }

            secretStore.setLastSmsSyncTimestamp(System.currentTimeMillis())

            SmsSyncResult(
                scannedMessages = messages.size,
                importedTransactions = importedTx,
                discoveredAccounts = discoveredAccounts,
                detectedSalaryDay = detectedDay
            )
        }
    }

    // --- Notification Queue & Parsing ---
    suspend fun enqueueNotification(
        packageName: String,
        title: String,
        body: String,
        receivedAt: Long = System.currentTimeMillis()
    ) {
        val normalized = "${title.trim()}|${body.trim()}".lowercase()
        if (normalized.length < 10) return
        val hash = sha256(normalized)
        val recentCount = queueDao.countRecentDuplicate(hash, receivedAt - 120_000L)
        if (recentCount > 0) return

        queueDao.insert(
            RawNotificationQueue(
                packageName = packageName,
                title = title.trim(),
                body = body.trim(),
                payloadHash = hash,
                receivedAt = receivedAt
            )
        )
        processPendingQueue()
    }

    suspend fun processPendingQueue() {
        queueMutex.withLock {
            val items = queueDao.getUnprocessed()
            for (item in items) {
                val parsed = TransactionSmsParser.parse(item.title, item.body, item.receivedAt)
                if (parsed == null) {
                    val balanceSnap = TransactionSmsParser.parseBalanceSnapshot(item.title, item.body)
                    if (balanceSnap != null && applyBalanceSnapshotInternal(balanceSnap, autoDiscoverAccount = true)) {
                        queueDao.markProcessed(item.id, "BALANCE_SYNCED")
                    } else {
                        queueDao.markProcessed(item.id, "IGNORED")
                    }
                } else {
                    commitParsedTransactionInternal(
                        parsed = parsed,
                        sourcePackage = item.packageName,
                        autoDiscoverAccount = true,
                        createSuggestions = true
                    )
                    queueDao.markProcessed(item.id, "PARSED")
                }
            }
        }
    }

    /**
     * Applies a standalone balance-check SMS/notification to the matching bank account or credit card,
     * auto-discovering the bank account if last4 digits are present and unseen.
     */
    suspend fun applyBalanceSnapshot(snapshot: BalanceSnapshot): Boolean {
        return applyBalanceSnapshotInternal(snapshot, autoDiscoverAccount = true)
    }

    private suspend fun applyBalanceSnapshotInternal(
        snapshot: BalanceSnapshot,
        autoDiscoverAccount: Boolean
    ): Boolean {
        if (snapshot.isCardHint) {
            val card = snapshot.last4Digits?.let { creditCardDao.findByLast4(it) } ?: return false
            creditCardDao.update(
                card.copy(availableCreditLimit = snapshot.balance.coerceIn(0.0, card.actualCreditLimit))
            )
            return true
        }

        val existingByLast4 = snapshot.last4Digits?.let { bankAccountDao.findByLast4(it) }
        if (existingByLast4 != null) {
            bankAccountDao.update(existingByLast4.copy(currentBalance = snapshot.balance))
            return true
        }

        // If no last4 in notification (e.g., GPay/PhonePe bank balance check alert), match by bank name if unique
        val detectedBank = snapshot.detectedBankName
        if (!detectedBank.isNullOrBlank()) {
            val matches = bankAccountDao.getAllOnce().filter {
                it.bankName.equals(detectedBank, ignoreCase = true) ||
                    it.bankName.contains(detectedBank, ignoreCase = true)
            }
            if (matches.size == 1) {
                bankAccountDao.update(matches.first().copy(currentBalance = snapshot.balance))
                return true
            }
        }

        if (autoDiscoverAccount && !snapshot.last4Digits.isNullOrBlank()) {
            val bankName = detectedBank ?: "Bank Account"
            bankAccountDao.insert(
                BankAccount(
                    bankName = bankName,
                    nickname = bankName,
                    last4Digits = snapshot.last4Digits,
                    currentBalance = snapshot.balance,
                    accountType = AccountType.SAVINGS
                )
            )
            return true
        }
        return false
    }

    private data class CommitOutcome(
        val transactionId: Long,
        val createdAccount: Boolean
    )

    suspend fun commitParsedTransaction(
        parsed: ParsedTransaction,
        sourcePackage: String = "sms_test_parser"
    ): Long {
        return commitParsedTransactionInternal(
            parsed = parsed,
            sourcePackage = sourcePackage,
            autoDiscoverAccount = true,
            createSuggestions = true
        ).transactionId
    }

    private suspend fun commitParsedTransactionInternal(
        parsed: ParsedTransaction,
        sourcePackage: String,
        autoDiscoverAccount: Boolean,
        createSuggestions: Boolean
    ): CommitOutcome {
        var (sourceType, sourceId) = matchAccountOrCard(parsed.last4Digits, parsed.isCardHint)
        var createdAccount = false

        // Auto-discover bank account directly from local SMS if unseen
        if (autoDiscoverAccount &&
            sourceType == LinkedSourceType.UNLINKED &&
            !parsed.isCardHint &&
            !parsed.last4Digits.isNullOrBlank()
        ) {
            val bankName = parsed.detectedBankName ?: "Bank Account"
            val initialBal = parsed.availableBalance ?: if (parsed.type == TransactionType.CREDIT) parsed.amount else 0.0
            val newId = bankAccountDao.insert(
                BankAccount(
                    bankName = bankName,
                    nickname = bankName,
                    last4Digits = parsed.last4Digits,
                    currentBalance = initialBal,
                    accountType = AccountType.CHECKING
                )
            )
            sourceType = LinkedSourceType.BANK
            sourceId = newId
            createdAccount = true
        }

        val recordId = db.withTransaction {
            val record = TransactionRecord(
                type = parsed.type,
                amount = parsed.amount,
                accountOrCardLast4 = parsed.last4Digits,
                linkedSourceType = sourceType,
                linkedSourceId = sourceId,
                merchantOrPayee = parsed.merchantOrPayee,
                timestamp = parsed.timestamp,
                sourceAppPackage = sourcePackage,
                rawSnippet = parsed.rawText.take(240),
                isManual = false,
                category = parsed.category
            )
            val id = transactionDao.insert(record)

            if (!createdAccount) {
                if (sourceType == LinkedSourceType.BANK && sourceId != null && parsed.availableBalance != null) {
                    // Use authoritative available balance reported by bank SMS
                    val account = bankAccountDao.getById(sourceId)
                    if (account != null) {
                        bankAccountDao.update(account.copy(currentBalance = parsed.availableBalance))
                    }
                } else {
                    applyBalanceAdjustment(sourceType, sourceId, parsed.type, parsed.amount, reverse = false)
                }
            }
            id
        }

        // Auto-anchor pay cycle day when a salary SMS is received
        if (parsed.isSalaryHint) {
            secretStore.setSalaryCycleDay(Formatters.dayOfMonth(parsed.timestamp))
            if (sourceType == LinkedSourceType.BANK && sourceId != null) {
                bankAccountDao.getById(sourceId)?.let { account ->
                    bankAccountDao.update(
                        account.copy(
                            confirmedMonthlySalary = parsed.amount,
                            lastSalaryConfirmedMonth = Formatters.currentMonthKey(parsed.timestamp)
                        )
                    )
                }
            }
        }

        if (createSuggestions) {
            evaluateSalaryDetection(recordId, parsed, sourceType, sourceId)
            evaluateRecurringDetection(recordId, parsed, sourceType, sourceId)
        }
        return CommitOutcome(recordId, createdAccount)
    }

    suspend fun previewMatchForLast4(
        last4: String?,
        isCardHint: Boolean
    ): String {
        if (last4.isNullOrBlank()) return "Unlinked (no XX1234 digits found)"
        val (type, id) = matchAccountOrCard(last4, isCardHint)
        return when (type) {
            LinkedSourceType.CARD -> {
                val card = id?.let { creditCardDao.getById(it) }
                if (card != null) "${card.bankName} ${card.cardName} (XX${card.last4Digits})"
                else "Card XX$last4"
            }
            LinkedSourceType.BANK -> {
                val bank = id?.let { bankAccountDao.getById(it) }
                if (bank != null) "${bank.bankName} ${bank.nickname} (XX${bank.last4Digits})"
                else "Account XX$last4"
            }
            LinkedSourceType.UNLINKED -> "No saved account/card ending XX$last4"
        }
    }

    private suspend fun matchAccountOrCard(
        last4: String?,
        isCardHint: Boolean
    ): Pair<LinkedSourceType, Long?> {
        if (last4.isNullOrBlank()) return LinkedSourceType.UNLINKED to null

        if (isCardHint) {
            creditCardDao.findByLast4(last4)?.let { return LinkedSourceType.CARD to it.id }
            bankAccountDao.findByLast4(last4)?.let { return LinkedSourceType.BANK to it.id }
        } else {
            bankAccountDao.findByLast4(last4)?.let { return LinkedSourceType.BANK to it.id }
            creditCardDao.findByLast4(last4)?.let { return LinkedSourceType.CARD to it.id }
        }
        return LinkedSourceType.UNLINKED to null
    }

    private suspend fun resolveLast4(type: LinkedSourceType, id: Long?): String? {
        if (id == null) return null
        return when (type) {
            LinkedSourceType.BANK -> bankAccountDao.getById(id)?.last4Digits
            LinkedSourceType.CARD -> creditCardDao.getById(id)?.last4Digits
            LinkedSourceType.UNLINKED -> null
        }
    }

    private suspend fun applyBalanceAdjustment(
        sourceType: LinkedSourceType,
        sourceId: Long?,
        txType: TransactionType,
        amount: Double,
        reverse: Boolean
    ) {
        if (sourceId == null) return
        val effectiveSign = when (txType) {
            TransactionType.CREDIT -> 1.0
            TransactionType.DEBIT -> -1.0
        } * (if (reverse) -1.0 else 1.0)

        when (sourceType) {
            LinkedSourceType.BANK -> {
                val account = bankAccountDao.getById(sourceId) ?: return
                bankAccountDao.update(
                    account.copy(currentBalance = account.currentBalance + effectiveSign * amount)
                )
            }
            LinkedSourceType.CARD -> {
                val card = creditCardDao.getById(sourceId) ?: return
                val updatedAvail = (card.availableCreditLimit + effectiveSign * amount)
                    .coerceIn(0.0, card.actualCreditLimit)
                creditCardDao.update(card.copy(availableCreditLimit = updatedAvail))
            }
            LinkedSourceType.UNLINKED -> Unit
        }
    }

    // --- Smart Salary Detection (checks all bank accounts, no AccountType required) ---
    private suspend fun evaluateSalaryDetection(
        transactionId: Long,
        parsed: ParsedTransaction,
        sourceType: LinkedSourceType,
        sourceId: Long?
    ) {
        if (parsed.type != TransactionType.CREDIT) return
        if (sourceType != LinkedSourceType.BANK || sourceId == null) return
        val account = bankAccountDao.getById(sourceId) ?: return

        // If SMS already explicitly said SALARY, cycle day was auto-updated — no nagging banner needed
        if (parsed.isSalaryHint) return

        // Otherwise, if a sizable credit lands (>= ₹15,000) and no salary cycle is set yet, suggest it
        val hasCycle = secretStore.getSalaryCycleDay() != null
        val matchesExistingCycle = secretStore.getSalaryCycleDay()?.let { day ->
            Formatters.isWithinSalaryWindow(parsed.timestamp, day, day, toleranceDays = 3)
        } ?: false

        if (parsed.amount < 15_000.0) return
        if (hasCycle && !matchesExistingCycle) return

        suggestionDao.insert(
            PendingSuggestion(
                suggestionType = SuggestionType.SALARY_CONFIRMATION,
                transactionId = transactionId,
                targetAccountId = account.id,
                linkedSourceType = LinkedSourceType.BANK,
                amount = parsed.amount,
                labelOrMerchant = account.bankName,
                accountLast4 = account.last4Digits
            )
        )
    }

    // --- Recurring EMI / Subscription Auto-Detection ---
    private suspend fun evaluateRecurringDetection(
        transactionId: Long,
        parsed: ParsedTransaction,
        sourceType: LinkedSourceType,
        sourceId: Long?
    ) {
        if (parsed.type != TransactionType.DEBIT) return

        val priorMin = parsed.timestamp - (35L * 24 * 60 * 60 * 1000)
        val priorMax = parsed.timestamp - (25L * 24 * 60 * 60 * 1000)
        val matchingPrior = transactionDao.findMatchingPriorDebit(
            excludeId = transactionId,
            amount = parsed.amount,
            minTime = priorMin,
            maxTime = priorMax
        )

        if (!parsed.hasRecurringKeyword && matchingPrior == null) return

        // Skip if already tracked with same name/amount
        val existingCommitments = commitmentDao.getAllOnce()
        val alreadyTracked = existingCommitments.any {
            kotlin.math.abs(it.amount - parsed.amount) < 1.0 &&
                it.name.equals(parsed.merchantOrPayee, ignoreCase = true)
        }
        if (alreadyTracked) return

        suggestionDao.insert(
            PendingSuggestion(
                suggestionType = SuggestionType.RECURRING_DETECTION,
                transactionId = transactionId,
                targetAccountId = sourceId,
                linkedSourceType = sourceType,
                amount = parsed.amount,
                labelOrMerchant = parsed.merchantOrPayee,
                accountLast4 = parsed.last4Digits,
                suggestedKind = parsed.suggestedCommitmentKind
            )
        )
    }

    // --- Suggestion Confirmations ---
    suspend fun confirmSalarySuggestion(suggestionId: Long) {
        val suggestion = suggestionDao.getById(suggestionId) ?: return
        val tx = transactionDao.getById(suggestion.transactionId)
        val salaryTimestamp = tx?.timestamp ?: suggestion.createdAt
        val cycleDay = Formatters.dayOfMonth(salaryTimestamp)
        secretStore.setSalaryCycleDay(cycleDay)

        val accountId = suggestion.targetAccountId
        db.withTransaction {
            if (accountId != null) {
                val account = bankAccountDao.getById(accountId)
                if (account != null) {
                    bankAccountDao.update(
                        account.copy(
                            confirmedMonthlySalary = suggestion.amount,
                            lastSalaryConfirmedMonth = Formatters.currentMonthKey(salaryTimestamp)
                        )
                    )
                }
            }
            suggestionDao.updateStatus(suggestionId, SuggestionStatus.CONFIRMED)
        }
    }

    suspend fun confirmRecurringSuggestion(suggestionId: Long, kind: CommitmentKind) {
        val suggestion = suggestionDao.getById(suggestionId) ?: return
        val nextDue = Calendar.getInstance().apply {
            add(Calendar.MONTH, 1)
        }.timeInMillis

        db.withTransaction {
            commitmentDao.insert(
                RecurringCommitment(
                    name = suggestion.labelOrMerchant,
                    kind = kind,
                    amount = suggestion.amount,
                    frequency = CommitmentFrequency.MONTHLY,
                    nextDueDateEpochMs = nextDue,
                    linkedSourceType = suggestion.linkedSourceType,
                    linkedSourceId = suggestion.targetAccountId,
                    isAutoDetected = true
                )
            )
            suggestionDao.updateStatus(suggestionId, SuggestionStatus.CONFIRMED)
        }
    }

    suspend fun dismissSuggestion(suggestionId: Long) {
        suggestionDao.updateStatus(suggestionId, SuggestionStatus.DISMISSED)
    }

    // --- Commitments (Loans, EMIs & Subscriptions) ---
    suspend fun saveCommitment(commitment: RecurringCommitment): Long =
        commitmentDao.insert(commitment)

    suspend fun updateCommitment(commitment: RecurringCommitment) =
        commitmentDao.update(commitment)

    suspend fun deleteCommitment(commitmentId: Long) =
        commitmentDao.deleteById(commitmentId)

    suspend fun getCommitmentsOnce(): List<RecurringCommitment> =
        commitmentDao.getAllOnce()

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.joinToString("") { "%02x".format(it) }
    }
}
