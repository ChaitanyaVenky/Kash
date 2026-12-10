package com.example.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.example.data.AccountType
import com.example.data.BankAccount
import com.example.data.CommitmentFrequency
import com.example.data.CommitmentKind
import com.example.data.CreditCardMeta
import com.example.data.LinkedSourceType
import com.example.data.RecurringCommitment
import com.example.data.TransactionCategory
import com.example.data.TransactionRecord
import com.example.data.TransactionType
import com.example.security.AppThemeMode
import com.example.ui.CategorySpendSummary
import com.example.ui.CommitmentUiItem
import com.example.ui.DailySpendPoint
import com.example.ui.MainUiState
import com.example.ui.theme.KashTheme

private fun previewSampleState(): MainUiState {
    val now = System.currentTimeMillis()
    val bank1 = BankAccount(
        id = 1L,
        bankName = "HDFC Bank",
        nickname = "HDFC Bank",
        last4Digits = "4821",
        currentBalance = 148500.0,
        accountType = AccountType.CHECKING
    )
    val bank2 = BankAccount(
        id = 2L,
        bankName = "State Bank of India",
        nickname = "SBI Savings",
        last4Digits = "3345",
        currentBalance = 62400.0,
        accountType = AccountType.CHECKING
    )
    val card1 = CreditCardMeta(
        id = 1L,
        cardName = "Millennia",
        bankName = "HDFC",
        last4Digits = "9012",
        actualCreditLimit = 200000.0,
        availableCreditLimit = 158200.0,
        billingCycleDay = 15,
        paymentDueDay = 5
    )
    val txs = listOf(
        TransactionRecord(
            id = 1L,
            type = TransactionType.CREDIT,
            amount = 85000.0,
            accountOrCardLast4 = "4821",
            linkedSourceType = LinkedSourceType.BANK,
            linkedSourceId = 1L,
            merchantOrPayee = "ACME TECH SALARY",
            timestamp = now - 3600_000L * 12,
            category = TransactionCategory.SALARY
        ),
        TransactionRecord(
            id = 2L,
            type = TransactionType.DEBIT,
            amount = 1849.0,
            accountOrCardLast4 = "9012",
            linkedSourceType = LinkedSourceType.CARD,
            linkedSourceId = 1L,
            merchantOrPayee = "Swiggy Instamart",
            timestamp = now - 3600_000L * 4,
            category = TransactionCategory.FOOD
        ),
        TransactionRecord(
            id = 3L,
            type = TransactionType.DEBIT,
            amount = 649.0,
            accountOrCardLast4 = "3345",
            linkedSourceType = LinkedSourceType.BANK,
            linkedSourceId = 2L,
            merchantOrPayee = "Netflix",
            timestamp = now - 3600_000L * 2,
            category = TransactionCategory.SUBSCRIPTION
        )
    )
    val emi = CommitmentUiItem(
        commitment = RecurringCommitment(
            id = 1L,
            name = "Home Loan EMI",
            kind = CommitmentKind.EMI,
            amount = 14250.0,
            frequency = CommitmentFrequency.MONTHLY,
            nextDueDateEpochMs = now + 2L * 86_400_000L,
            linkedSourceType = LinkedSourceType.BANK,
            linkedSourceId = 1L
        ),
        daysUntilDue = 2,
        linkedLabel = "HDFC Bank (XX4821)",
        linkedBalance = 148500.0,
        isLowBalance = false,
        isDueSoon = true
    )

    return MainUiState(
        bankAccounts = listOf(bank1, bank2),
        creditCards = listOf(card1),
        allTransactions = txs,
        filteredTransactions = txs,
        commitments = listOf(emi),
        upcomingDues = listOf(emi),
        totalNetBankBalance = 210900.0,
        totalAvailableCreditLimit = 158200.0,
        totalActualCreditLimit = 200000.0,
        monthlyIncome = 85000.0,
        monthlySpend = 16748.0,
        categoryBreakdown = listOf(
            CategorySpendSummary(TransactionCategory.EMI, 14250.0, 1, 0.85f),
            CategorySpendSummary(TransactionCategory.FOOD, 1849.0, 1, 0.11f),
            CategorySpendSummary(TransactionCategory.SUBSCRIPTION, 649.0, 1, 0.04f)
        ),
        dailySpendPoints = listOf(
            DailySpendPoint("01 DEC", 1200.0),
            DailySpendPoint("02 DEC", 450.0),
            DailySpendPoint("03 DEC", 3200.0),
            DailySpendPoint("04 DEC", 800.0),
            DailySpendPoint("05 DEC", 2498.0)
        ),
        hasSmsPermission = true,
        salaryCycleDay = 28,
        payCycleLabel = "28 NOV – 27 DEC",
        themeMode = AppThemeMode.CARBON
    )
}

@Preview(name = "Kash — Dashboard Carbon", showBackground = true, showSystemUi = true)
@Composable
private fun PreviewDashboardCarbon() {
    KashTheme(darkTheme = true) {
        DashboardScreen(
            state = previewSampleState(),
            onSearchQueryChange = {},
            onTypeFilterChange = {},
            onSourceFilterChange = {},
            onCategoryFilterChange = {},
            onConfirmSalary = {},
            onConfirmRecurring = { _, _ -> },
            onDismissSuggestion = {},
            onSyncLocalSms = {},
            onDismissSmsSyncMessage = {},
            onAddTransactionClick = {},
            onTransactionClick = {},
            onNavigateToAccounts = {},
            onNavigateToCommitments = {}
        )
    }
}

@Preview(name = "Kash — Settings Carbon", showBackground = true)
@Composable
private fun PreviewSettingsCarbon() {
    KashTheme(darkTheme = true) {
        SettingsScreen(
            state = previewSampleState(),
            onSelectThemeMode = {},
            onToggleAppLock = {},
            onToggleLowBalanceAlerts = {},
            onRunLowBalanceCheckNow = {},
            onOpenNotificationListenerSettings = {}
        )
    }
}

@Preview(name = "Kash — Accounts Carbon", showBackground = true, showSystemUi = true)
@Composable
private fun PreviewAccountsCarbon() {
    val sample = previewSampleState()
    KashTheme(darkTheme = true) {
        AccountsScreen(
            accounts = sample.bankAccounts,
            totalNetBalance = sample.totalNetBankBalance,
            hasSmsPermission = true,
            isSyncingSms = false,
            onSyncSms = {},
            onRequestSmsPermission = {},
            onSaveAccount = {},
            onAdjustBalance = { _, _ -> },
            onDeleteAccount = {}
        )
    }
}

@Preview(name = "Kash — Card Vault Carbon", showBackground = true, showSystemUi = true)
@Composable
private fun PreviewCardVaultCarbon() {
    val sample = previewSampleState()
    KashTheme(darkTheme = true) {
        CardVaultScreen(
            cards = sample.creditCards,
            unlockedSecrets = emptyMap(),
            clipboardCountdown = null,
            onSaveCard = { _, _, _, _ -> },
            onDeleteCard = {},
            onRequestUnlockCard = {},
            onLockAllCards = {},
            onCopyField = { _, _ -> },
            onClearClipboardNow = {},
            getExistingSecretForEdit = { null }
        )
    }
}

@Preview(name = "Kash — Commitments Carbon", showBackground = true, showSystemUi = true)
@Composable
private fun PreviewCommitmentsCarbon() {
    val sample = previewSampleState()
    KashTheme(darkTheme = true) {
        CommitmentsScreen(
            commitments = sample.commitments,
            bankAccounts = sample.bankAccounts,
            creditCards = sample.creditCards,
            onSaveCommitment = {},
            onDeleteCommitment = {}
        )
    }
}
