package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class AccountType(val displayName: String) {
    SALARY("Salary"),
    SAVINGS("Savings"),
    CHECKING("Checking")
}

@Serializable
enum class TransactionType(val displayName: String) {
    CREDIT("Credit"),
    DEBIT("Debit")
}

@Serializable
enum class LinkedSourceType {
    BANK,
    CARD,
    UNLINKED
}

@Serializable
enum class CommitmentKind(val displayName: String) {
    EMI("Loan / EMI"),
    SUBSCRIPTION("Subscription")
}

@Serializable
enum class CommitmentFrequency(val displayName: String) {
    MONTHLY("Monthly"),
    YEARLY("Yearly")
}

@Serializable
enum class SuggestionType {
    SALARY_CONFIRMATION,
    RECURRING_DETECTION
}

@Serializable
enum class SuggestionStatus {
    PENDING,
    CONFIRMED,
    DISMISSED
}

@Serializable
enum class TransactionCategory(
    val displayName: String,
    val shortLabel: String
) {
    FOOD("Food & Dining", "FOOD"),
    ENTERTAINMENT("Entertainment", "FUN"),
    SUBSCRIPTION("Subscription", "SUB"),
    EMI("Loan & EMI", "EMI"),
    TRAVEL("Travel & Fuel", "TRAVEL"),
    SHOPPING("Shopping", "SHOP"),
    BILLS("Bills & Utilities", "BILLS"),
    HEALTH("Health & Care", "HEALTH"),
    INVESTMENT("Investments", "INVEST"),
    SALARY("Salary", "SALARY"),
    TRANSFER("Transfer", "UPI"),
    OTHER("Other", "OTHER")
}

@Entity(tableName = "bank_accounts")
data class BankAccount(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val bankName: String,
    val nickname: String,
    val last4Digits: String,
    val currentBalance: Double,
    val accountType: AccountType,
    val expectedSalaryAmount: Double? = null,
    val salaryWindowStartDay: Int? = null,
    val salaryWindowEndDay: Int? = null,
    val confirmedMonthlySalary: Double? = null,
    val lastSalaryConfirmedMonth: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "credit_cards")
data class CreditCardMeta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val cardName: String,
    val bankName: String,
    val last4Digits: String,
    val actualCreditLimit: Double,
    val availableCreditLimit: Double,
    val billingCycleDay: Int,
    val paymentDueDay: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class TransactionRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Double,
    val accountOrCardLast4: String?,
    val linkedSourceType: LinkedSourceType,
    val linkedSourceId: Long?,
    val merchantOrPayee: String,
    val timestamp: Long,
    val sourceAppPackage: String = "manual",
    val rawSnippet: String = "",
    val isManual: Boolean = false,
    val category: TransactionCategory = TransactionCategory.OTHER
)

@Entity(tableName = "raw_notification_queue")
data class RawNotificationQueue(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val title: String,
    val body: String,
    val payloadHash: String,
    val receivedAt: Long,
    val processed: Boolean = false,
    val parseStatus: String = "PENDING"
)

@Entity(tableName = "recurring_commitments")
data class RecurringCommitment(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val kind: CommitmentKind,
    val amount: Double,
    val frequency: CommitmentFrequency,
    val nextDueDateEpochMs: Long,
    val linkedSourceType: LinkedSourceType,
    val linkedSourceId: Long?,
    val isAutoDetected: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    /** Days before due date to notify (default = 1, i.e. day before). Null = reminder disabled. */
    val reminderDaysBefore: Int? = 1
)

@Entity(tableName = "pending_suggestions")
data class PendingSuggestion(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val suggestionType: SuggestionType,
    val transactionId: Long,
    val targetAccountId: Long? = null,
    val linkedSourceType: LinkedSourceType = LinkedSourceType.UNLINKED,
    val amount: Double,
    val labelOrMerchant: String,
    val accountLast4: String? = null,
    val suggestedKind: CommitmentKind = CommitmentKind.SUBSCRIPTION,
    val status: SuggestionStatus = SuggestionStatus.PENDING,
    val createdAt: Long = System.currentTimeMillis()
)
