package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.KashApplication
import com.example.data.AccountType
import com.example.data.BankAccount
import com.example.data.CommitmentFrequency
import com.example.data.CommitmentKind
import com.example.data.CreditCardMeta
import com.example.data.FinanceRepository
import com.example.data.LinkedSourceType
import com.example.data.PendingSuggestion
import com.example.data.RecurringCommitment
import com.example.data.TransactionCategory
import com.example.data.TransactionRecord
import com.example.data.TransactionType
import com.example.notifications.NotificationAccessHelper
import com.example.parser.ParsedTransaction
import com.example.parser.TransactionSmsParser
import com.example.security.AppThemeMode
import com.example.security.ClipboardCountdownState
import com.example.security.ClipboardSecurityHelper
import com.example.security.CreditCardSecret
import com.example.security.VaultSecretStore
import com.example.sms.LocalSmsInboxScanner
import com.example.util.Formatters
import com.example.worker.LowBalanceCheckWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TransactionTypeFilter(val label: String) {
    ALL("All"),
    CREDITS("Credits"),
    DEBITS("Debits")
}

sealed interface SourceFilter {
    data object All : SourceFilter
    data class Bank(val accountId: Long, val label: String) : SourceFilter
    data class Card(val cardId: Long, val label: String) : SourceFilter
}

data class CommitmentUiItem(
    val commitment: RecurringCommitment,
    val daysUntilDue: Int,
    val linkedLabel: String,
    val linkedBalance: Double?,
    val isLowBalance: Boolean,
    val isDueSoon: Boolean
)

data class CategorySpendSummary(
    val category: TransactionCategory,
    val totalAmount: Double,
    val transactionCount: Int,
    val percentage: Float
)

data class DailySpendPoint(
    val label: String,
    val amount: Double
)

data class TestParserPreview(
    val rawText: String = "",
    val parsed: ParsedTransaction? = null,
    val matchedAccountLabel: String = "",
    val hasAttempted: Boolean = false
)

data class MainUiState(
    val bankAccounts: List<BankAccount> = emptyList(),
    val creditCards: List<CreditCardMeta> = emptyList(),
    val allTransactions: List<TransactionRecord> = emptyList(),
    val filteredTransactions: List<TransactionRecord> = emptyList(),
    val uncategorizedTransactions: List<TransactionRecord> = emptyList(),
    val commitments: List<CommitmentUiItem> = emptyList(),
    val upcomingDues: List<CommitmentUiItem> = emptyList(),
    val pendingSuggestions: List<PendingSuggestion> = emptyList(),
    val totalNetBankBalance: Double = 0.0,
    val totalAvailableCreditLimit: Double = 0.0,
    val totalActualCreditLimit: Double = 0.0,
    val monthlyIncome: Double = 0.0,
    val monthlySpend: Double = 0.0,
    val searchQuery: String = "",
    val typeFilter: TransactionTypeFilter = TransactionTypeFilter.ALL,
    val sourceFilter: SourceFilter = SourceFilter.All,
    val categoryFilter: TransactionCategory? = null,
    val categoryBreakdown: List<CategorySpendSummary> = emptyList(),
    val dailySpendPoints: List<DailySpendPoint> = emptyList(),
    val appLockEnabled: Boolean = false,
    val isAppUnlocked: Boolean = true,
    val lowBalanceAlertsEnabled: Boolean = true,
    val isNotificationListenerEnabled: Boolean = false,
    val unprocessedQueueCount: Int = 0,
    val clipboardCountdown: ClipboardCountdownState? = null,
    val unlockedSecrets: Map<Long, CreditCardSecret> = emptyMap(),
    val testParserPreview: TestParserPreview = TestParserPreview(),
    val lastAlertCheckTimestamp: Long = 0L,
    val themeMode: AppThemeMode = AppThemeMode.CARBON,
    val hasSmsPermission: Boolean = false,
    val isSyncingSms: Boolean = false,
    val lastSmsSyncTimestamp: Long = 0L,
    val smsSyncMessage: String? = null,
    val salaryCycleDay: Int? = null,
    val payCycleLabel: String = "",
    val hasPromptedInitialSetup: Boolean = false
)

private data class FilterState(
    val searchQuery: String = "",
    val typeFilter: TransactionTypeFilter = TransactionTypeFilter.ALL,
    val sourceFilter: SourceFilter = SourceFilter.All,
    val categoryFilter: TransactionCategory? = null
)

private data class SecurityUiState(
    val appLockEnabled: Boolean,
    val isAppUnlocked: Boolean,
    val lowBalanceAlertsEnabled: Boolean,
    val isNotificationListenerEnabled: Boolean,
    val unlockedSecrets: Map<Long, CreditCardSecret>,
    val lastAlertCheckTimestamp: Long,
    val themeMode: AppThemeMode,
    val hasSmsPermission: Boolean,
    val isSyncingSms: Boolean,
    val lastSmsSyncTimestamp: Long,
    val smsSyncMessage: String?,
    val salaryCycleDay: Int?,
    val hasPromptedInitialSetup: Boolean
)

class MainViewModel(
    application: Application,
    private val repository: FinanceRepository,
    private val secretStore: VaultSecretStore,
    private val clipboardHelper: ClipboardSecurityHelper
) : AndroidViewModel(application) {

    private val filterState = MutableStateFlow(FilterState())
    private val testParserState = MutableStateFlow(TestParserPreview())

    private val initialLockEnabled = secretStore.isAppLockEnabled()
    private val initialThemeMode = secretStore.getThemeMode()
    private val initialSmsGranted = LocalSmsInboxScanner.hasSmsPermissions(application)
    private val securityState = MutableStateFlow(
        SecurityUiState(
            appLockEnabled = initialLockEnabled,
            isAppUnlocked = !initialLockEnabled,
            lowBalanceAlertsEnabled = secretStore.isLowBalanceAlertsEnabled(),
            isNotificationListenerEnabled = NotificationAccessHelper.isNotificationListenerEnabled(application),
            unlockedSecrets = emptyMap(),
            lastAlertCheckTimestamp = secretStore.getLastAlertCheckTimestamp(),
            themeMode = initialThemeMode,
            hasSmsPermission = initialSmsGranted,
            isSyncingSms = false,
            lastSmsSyncTimestamp = secretStore.getLastSmsSyncTimestamp(),
            smsSyncMessage = null,
            salaryCycleDay = secretStore.getSalaryCycleDay(),
            hasPromptedInitialSetup = secretStore.hasPromptedInitialSetup()
        )
    )

    private val coreDataFlow = combine(
        repository.bankAccounts,
        repository.creditCards,
        repository.transactions,
        repository.recurringCommitments,
        repository.pendingSuggestions
    ) { accounts, cards, transactions, commitments, suggestions ->
        CoreDataSnapshot(accounts, cards, transactions, commitments, suggestions)
    }

    val uiState: StateFlow<MainUiState> = combine(
        coreDataFlow,
        filterState,
        securityState,
        clipboardHelper.countdownState,
        combine(testParserState, repository.unprocessedQueueCount) { p, q -> p to q }
    ) { core, filters, sec, clipboard, parserAndQueue ->
        val accountsById = core.accounts.associateBy { it.id }
        val cardsById = core.cards.associateBy { it.id }

        val netBankBalance = core.accounts.sumOf { it.currentBalance }
        val totalAvailCredit = core.cards.sumOf { it.availableCreditLimit }
        val totalActualCredit = core.cards.sumOf { it.actualCreditLimit }

        val now = System.currentTimeMillis()
        val payCycle = Formatters.computePayCycleWindow(sec.salaryCycleDay, now)

        val monthlyIncome = core.transactions
            .filter { tx ->
                tx.type == TransactionType.CREDIT &&
                    tx.timestamp in payCycle.startMs..payCycle.endMs
            }
            .sumOf { it.amount }

        val cycleDebits = core.transactions.filter { tx ->
            tx.type == TransactionType.DEBIT &&
                tx.timestamp in payCycle.startMs..payCycle.endMs
        }
        val monthlySpend = cycleDebits.sumOf { it.amount }

        val categoryBreakdown = if (cycleDebits.isNotEmpty()) {
            val totalSpendSafe = monthlySpend.coerceAtLeast(1.0)
            cycleDebits
                .groupBy { it.category }
                .map { (cat, list) ->
                    val sum = list.sumOf { it.amount }
                    CategorySpendSummary(
                        category = cat,
                        totalAmount = sum,
                        transactionCount = list.size,
                        percentage = (sum / totalSpendSafe).toFloat().coerceIn(0f, 1f)
                    )
                }
                .sortedByDescending { it.totalAmount }
        } else {
            emptyList()
        }

        // Last 14 days daily spend trend for the minimalist line graph
        val dailySpendPoints = buildDailySpendTrend(core.transactions, now, days = 14)

        val commitmentItems = core.commitments.map { item ->
            val days = Formatters.daysUntilDue(item.nextDueDateEpochMs, now)
            val linkedBank = if (item.linkedSourceType == LinkedSourceType.BANK) {
                item.linkedSourceId?.let { accountsById[it] }
            } else null
            val linkedCard = if (item.linkedSourceType == LinkedSourceType.CARD) {
                item.linkedSourceId?.let { cardsById[it] }
            } else null

            val label = when {
                linkedBank != null -> "${linkedBank.bankName} (XX${linkedBank.last4Digits})"
                linkedCard != null -> "${linkedCard.cardName} (XX${linkedCard.last4Digits})"
                else -> "Unlinked"
            }
            val balance = linkedBank?.currentBalance
            val lowBalance = linkedBank != null && linkedBank.currentBalance < item.amount
            val dueSoon = days in 0..3

            CommitmentUiItem(
                commitment = item,
                daysUntilDue = days,
                linkedLabel = label,
                linkedBalance = balance,
                isLowBalance = lowBalance,
                isDueSoon = dueSoon
            )
        }

        val upcomingDues = commitmentItems.filter { it.daysUntilDue in -1..7 }

        val effectiveSourceFilter = when (val src = filters.sourceFilter) {
            SourceFilter.All -> SourceFilter.All
            is SourceFilter.Bank -> if (accountsById.containsKey(src.accountId)) src else SourceFilter.All
            is SourceFilter.Card -> if (cardsById.containsKey(src.cardId)) src else SourceFilter.All
        }

        val filteredTx = core.transactions.filter { tx ->
            val matchesType = when (filters.typeFilter) {
                TransactionTypeFilter.ALL -> true
                TransactionTypeFilter.CREDITS -> tx.type == TransactionType.CREDIT
                TransactionTypeFilter.DEBITS -> tx.type == TransactionType.DEBIT
            }
            val matchesSource = when (val src = effectiveSourceFilter) {
                SourceFilter.All -> true
                is SourceFilter.Bank ->
                    tx.linkedSourceType == LinkedSourceType.BANK && tx.linkedSourceId == src.accountId
                is SourceFilter.Card ->
                    tx.linkedSourceType == LinkedSourceType.CARD && tx.linkedSourceId == src.cardId
            }
            val matchesCategory = filters.categoryFilter == null || tx.category == filters.categoryFilter
            val q = filters.searchQuery.trim()
            val matchesQuery = q.isEmpty() ||
                tx.merchantOrPayee.contains(q, ignoreCase = true) ||
                tx.category.displayName.contains(q, ignoreCase = true) ||
                (tx.accountOrCardLast4?.contains(q, ignoreCase = true) == true) ||
                tx.rawSnippet.contains(q, ignoreCase = true) ||
                tx.amount.toString().contains(q)

            matchesType && matchesSource && matchesCategory && matchesQuery
        }

        val uncategorizedTx = core.transactions
            .filter { !it.isManual && it.category == TransactionCategory.OTHER }
            .take(5)

        MainUiState(
            bankAccounts = core.accounts,
            creditCards = core.cards,
            allTransactions = core.transactions,
            filteredTransactions = filteredTx,
            uncategorizedTransactions = uncategorizedTx,
            commitments = commitmentItems,
            upcomingDues = upcomingDues,
            pendingSuggestions = core.suggestions,
            totalNetBankBalance = netBankBalance,
            totalAvailableCreditLimit = totalAvailCredit,
            totalActualCreditLimit = totalActualCredit,
            monthlyIncome = monthlyIncome,
            monthlySpend = monthlySpend,
            searchQuery = filters.searchQuery,
            typeFilter = filters.typeFilter,
            sourceFilter = effectiveSourceFilter,
            categoryFilter = filters.categoryFilter,
            categoryBreakdown = categoryBreakdown,
            dailySpendPoints = dailySpendPoints,
            appLockEnabled = sec.appLockEnabled,
            isAppUnlocked = sec.isAppUnlocked,
            lowBalanceAlertsEnabled = sec.lowBalanceAlertsEnabled,
            isNotificationListenerEnabled = sec.isNotificationListenerEnabled,
            unprocessedQueueCount = parserAndQueue.second,
            clipboardCountdown = clipboard,
            unlockedSecrets = sec.unlockedSecrets,
            testParserPreview = parserAndQueue.first,
            lastAlertCheckTimestamp = sec.lastAlertCheckTimestamp,
            themeMode = sec.themeMode,
            hasSmsPermission = sec.hasSmsPermission,
            isSyncingSms = sec.isSyncingSms,
            lastSmsSyncTimestamp = sec.lastSmsSyncTimestamp,
            smsSyncMessage = sec.smsSyncMessage,
            salaryCycleDay = sec.salaryCycleDay,
            payCycleLabel = payCycle.label,
            hasPromptedInitialSetup = sec.hasPromptedInitialSetup
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(
            appLockEnabled = initialLockEnabled,
            isAppUnlocked = !initialLockEnabled,
            themeMode = initialThemeMode,
            hasSmsPermission = initialSmsGranted,
            payCycleLabel = Formatters.computePayCycleWindow(secretStore.getSalaryCycleDay()).label,
            hasPromptedInitialSetup = secretStore.hasPromptedInitialSetup()
        )
    )

    fun refreshSystemStatus() {
        val enabled = NotificationAccessHelper.isNotificationListenerEnabled(getApplication())
        val smsGranted = LocalSmsInboxScanner.hasSmsPermissions(getApplication())
        securityState.value = securityState.value.copy(
            isNotificationListenerEnabled = enabled,
            hasSmsPermission = smsGranted,
            lastAlertCheckTimestamp = secretStore.getLastAlertCheckTimestamp(),
            lastSmsSyncTimestamp = secretStore.getLastSmsSyncTimestamp(),
            salaryCycleDay = secretStore.getSalaryCycleDay()
        )
        viewModelScope.launch(Dispatchers.IO) {
            repository.processPendingQueue()
            val lastSync = secretStore.getLastSmsSyncTimestamp()
            val shouldAutoSync = smsGranted && (lastSync == 0L || System.currentTimeMillis() - lastSync > 5 * 60 * 1000L)
            if (shouldAutoSync) {
                syncFromLocalSmsInternal(silent = lastSync > 0L)
            }
        }
    }

    fun markInitialSetupPrompted() {
        secretStore.setHasPromptedInitialSetup(true)
        securityState.value = securityState.value.copy(hasPromptedInitialSetup = true)
    }

    fun onSmsPermissionResult(granted: Boolean) {
        secretStore.setHasPromptedInitialSetup(true)
        securityState.value = securityState.value.copy(
            hasSmsPermission = granted,
            hasPromptedInitialSetup = true
        )
        if (granted) {
            syncFromLocalSms()
        }
    }

    fun syncFromLocalSms() {
        val hasPerm = LocalSmsInboxScanner.hasSmsPermissions(getApplication())
        securityState.value = securityState.value.copy(hasSmsPermission = hasPerm)
        if (!hasPerm || securityState.value.isSyncingSms) return
        viewModelScope.launch(Dispatchers.IO) {
            syncFromLocalSmsInternal(silent = false)
        }
    }

    private suspend fun syncFromLocalSmsInternal(silent: Boolean = false) {
        securityState.value = securityState.value.copy(isSyncingSms = true)
        try {
            val messages = LocalSmsInboxScanner.readInboxMessages(getApplication())
            val result = repository.syncLocalSmsInbox(messages)
            val summary = if (silent && result.importedTransactions == 0) {
                null
            } else {
                when {
                    result.importedTransactions > 0 && result.discoveredAccounts > 0 ->
                        "Synced ${result.importedTransactions} entries & ${result.discoveredAccounts} bank(s) from SMS."
                    result.importedTransactions > 0 ->
                        "Synced ${result.importedTransactions} new entries from SMS."
                    else ->
                        "Ledger is up to date."
                }
            }
            securityState.value = securityState.value.copy(
                isSyncingSms = false,
                lastSmsSyncTimestamp = secretStore.getLastSmsSyncTimestamp(),
                salaryCycleDay = result.detectedSalaryDay ?: secretStore.getSalaryCycleDay(),
                smsSyncMessage = summary
            )
        } catch (_: Exception) {
            securityState.value = securityState.value.copy(isSyncingSms = false)
        }
    }

    fun dismissSmsSyncMessage() {
        securityState.value = securityState.value.copy(smsSyncMessage = null)
    }

    fun setSalaryCycleDay(day: Int) {
        val clamped = day.coerceIn(1, 31)
        secretStore.setSalaryCycleDay(clamped)
        securityState.value = securityState.value.copy(salaryCycleDay = clamped)
    }

    fun setSalaryCycleFromTransaction(timestampMs: Long) {
        setSalaryCycleDay(Formatters.dayOfMonth(timestampMs))
    }

    fun adjustBankBalance(accountId: Long, newBalance: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.adjustBankBalance(accountId, newBalance)
        }
    }

    fun markAppUnlocked() {
        securityState.value = securityState.value.copy(isAppUnlocked = true)
    }

    fun setAppLockEnabled(enabled: Boolean) {
        secretStore.setAppLockEnabled(enabled)
        securityState.value = securityState.value.copy(appLockEnabled = enabled)
    }

    fun setLowBalanceAlertsEnabled(enabled: Boolean) {
        secretStore.setLowBalanceAlertsEnabled(enabled)
        securityState.value = securityState.value.copy(lowBalanceAlertsEnabled = enabled)
        if (enabled) {
            LowBalanceCheckWorker.scheduleDailyCheck(getApplication())
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        secretStore.setThemeMode(mode)
        securityState.value = securityState.value.copy(themeMode = mode)
    }

    fun triggerImmediateLowBalanceCheck() {
        LowBalanceCheckWorker.runImmediateCheck(getApplication())
        viewModelScope.launch(Dispatchers.IO) {
            delay(1500L)
            securityState.value = securityState.value.copy(
                lastAlertCheckTimestamp = secretStore.getLastAlertCheckTimestamp()
            )
        }
    }

    // --- Filters ---
    fun updateSearchQuery(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun updateTypeFilter(filter: TransactionTypeFilter) {
        filterState.value = filterState.value.copy(typeFilter = filter)
    }

    fun updateSourceFilter(filter: SourceFilter) {
        filterState.value = filterState.value.copy(sourceFilter = filter)
    }

    fun updateCategoryFilter(category: TransactionCategory?) {
        val next = if (filterState.value.categoryFilter == category) null else category
        filterState.value = filterState.value.copy(categoryFilter = next)
    }

    // --- Bank Accounts ---
    fun saveBankAccount(account: BankAccount) {
        viewModelScope.launch(Dispatchers.IO) {
            if (account.id == 0L) {
                repository.saveBankAccount(account)
            } else {
                repository.updateBankAccount(account)
            }
        }
    }

    fun deleteBankAccount(accountId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteBankAccount(accountId)
        }
    }

    fun quickCategorizeTransaction(transaction: TransactionRecord, category: TransactionCategory) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateTransaction(transaction.copy(category = category))
        }
    }

    // --- Credit Card Vault ---
    fun saveCreditCard(
        meta: CreditCardMeta,
        fullCardNumber: String,
        expiryMmYy: String,
        cvv: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            val isExistingLocked = meta.id != 0L && !securityState.value.unlockedSecrets.containsKey(meta.id)
            val savedId = repository.saveCreditCard(
                meta = meta,
                fullCardNumber = fullCardNumber,
                expiryMmYy = expiryMmYy,
                cvv = cvv,
                preserveBlankSecrets = isExistingLocked
            )
            if (securityState.value.unlockedSecrets.containsKey(savedId)) {
                val refreshed = repository.getCardSecret(savedId)
                if (refreshed != null) {
                    val map = securityState.value.unlockedSecrets.toMutableMap()
                    map[savedId] = refreshed
                    securityState.value = securityState.value.copy(unlockedSecrets = map)
                }
            }
        }
    }

    fun deleteCreditCard(cardId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCreditCard(cardId)
            val map = securityState.value.unlockedSecrets.toMutableMap()
            map.remove(cardId)
            securityState.value = securityState.value.copy(unlockedSecrets = map)
        }
    }

    fun unlockCardSecret(cardId: Long) {
        val secret = repository.getCardSecret(cardId) ?: CreditCardSecret(cardId, "", "", "")
        val updated = securityState.value.unlockedSecrets.toMutableMap()
        updated[cardId] = secret
        securityState.value = securityState.value.copy(unlockedSecrets = updated)
    }

    fun lockAllCardSecrets() {
        securityState.value = securityState.value.copy(unlockedSecrets = emptyMap())
    }

    fun copyCardField(label: String, value: String) {
        if (value.isBlank()) return
        clipboardHelper.copySensitiveText(label, value)
    }

    fun clearClipboardNow() {
        clipboardHelper.clearClipboardNow()
    }

    // --- Manual Transactions ---
    fun saveManualTransaction(
        existingTransaction: TransactionRecord?,
        type: TransactionType,
        amount: Double,
        linkedSourceType: LinkedSourceType,
        linkedSourceId: Long?,
        merchantOrPayee: String,
        timestamp: Long,
        category: TransactionCategory
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            if (existingTransaction == null) {
                repository.addManualTransaction(
                    type = type,
                    amount = amount,
                    linkedSourceType = linkedSourceType,
                    linkedSourceId = linkedSourceId,
                    merchantOrPayee = merchantOrPayee,
                    timestamp = timestamp,
                    category = category
                )
            } else {
                repository.updateTransaction(
                    existingTransaction.copy(
                        type = type,
                        amount = amount,
                        accountOrCardLast4 = null,
                        linkedSourceType = linkedSourceType,
                        linkedSourceId = linkedSourceId,
                        merchantOrPayee = merchantOrPayee.trim().ifBlank { "Manual Entry" },
                        timestamp = timestamp,
                        category = category
                    )
                )
            }
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteTransaction(transactionId)
        }
    }

    // --- Pending Suggestions ---
    fun confirmSalarySuggestion(suggestionId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.confirmSalarySuggestion(suggestionId)
            securityState.value = securityState.value.copy(
                salaryCycleDay = secretStore.getSalaryCycleDay()
            )
        }
    }

    fun confirmRecurringSuggestion(suggestionId: Long, kind: CommitmentKind) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.confirmRecurringSuggestion(suggestionId, kind)
        }
    }

    fun dismissSuggestion(suggestionId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.dismissSuggestion(suggestionId)
        }
    }

    // --- Commitments ---
    fun saveCommitment(commitment: RecurringCommitment) {
        viewModelScope.launch(Dispatchers.IO) {
            if (commitment.id == 0L) {
                repository.saveCommitment(commitment)
            } else {
                repository.updateCommitment(commitment)
            }
        }
    }

    fun deleteCommitment(commitmentId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteCommitment(commitmentId)
        }
    }

    // --- Test SMS Parser ---
    fun previewTestSms(rawText: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val parsed = TransactionSmsParser.parse(title = "", body = rawText)
            val matchLabel = if (parsed != null) {
                repository.previewMatchForLast4(parsed.last4Digits, parsed.isCardHint)
            } else {
                ""
            }
            testParserState.value = TestParserPreview(
                rawText = rawText,
                parsed = parsed,
                matchedAccountLabel = matchLabel,
                hasAttempted = true
            )
        }
    }

    fun commitTestSmsToLedger(rawText: String, onDone: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            val parsed = TransactionSmsParser.parse(title = "", body = rawText)
            if (parsed != null) {
                repository.commitParsedTransaction(parsed, sourcePackage = "sms_test_parser")
            }
            testParserState.value = TestParserPreview()
            launch(Dispatchers.Main) { onDone() }
        }
    }

    fun resetTestParser() {
        testParserState.value = TestParserPreview()
    }

    private fun buildDailySpendTrend(
        transactions: List<TransactionRecord>,
        nowMs: Long,
        days: Int = 14
    ): List<DailySpendPoint> {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val dayMs = 24L * 60L * 60L * 1000L
        val todayStart = cal.timeInMillis
        val points = ArrayList<DailySpendPoint>(days)
        for (i in (days - 1) downTo 0) {
            val start = todayStart - i * dayMs
            val end = start + dayMs - 1
            val total = transactions
                .filter { it.type == TransactionType.DEBIT && it.timestamp in start..end }
                .sumOf { it.amount }
            points.add(
                DailySpendPoint(
                    label = Formatters.formatShortDate(start).uppercase(),
                    amount = total
                )
            )
        }
        return points
    }

    private data class CoreDataSnapshot(
        val accounts: List<BankAccount>,
        val cards: List<CreditCardMeta>,
        val transactions: List<TransactionRecord>,
        val commitments: List<RecurringCommitment>,
        val suggestions: List<PendingSuggestion>
    )

    companion object {
        fun factory(app: KashApplication): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MainViewModel(
                        application = app,
                        repository = app.container.repository,
                        secretStore = app.container.secretStore,
                        clipboardHelper = app.container.clipboardHelper
                    ) as T
                }
            }
    }
}
