package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BankAccountDao {
    @Query("SELECT * FROM bank_accounts ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<BankAccount>>

    @Query("SELECT * FROM bank_accounts ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<BankAccount>

    @Query("SELECT * FROM bank_accounts WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): BankAccount?

    @Query("SELECT * FROM bank_accounts WHERE last4Digits = :last4 LIMIT 1")
    suspend fun findByLast4(last4: String): BankAccount?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(account: BankAccount): Long

    @Update
    suspend fun update(account: BankAccount)

    @Query("DELETE FROM bank_accounts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CreditCardDao {
    @Query("SELECT * FROM credit_cards ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<CreditCardMeta>>

    @Query("SELECT * FROM credit_cards ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<CreditCardMeta>

    @Query("SELECT * FROM credit_cards WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): CreditCardMeta?

    @Query("SELECT * FROM credit_cards WHERE last4Digits = :last4 LIMIT 1")
    suspend fun findByLast4(last4: String): CreditCardMeta?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(card: CreditCardMeta): Long

    @Update
    suspend fun update(card: CreditCardMeta)

    @Query("DELETE FROM credit_cards WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<TransactionRecord>>

    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    suspend fun getAllOnce(): List<TransactionRecord>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): TransactionRecord?

    @Query(
        "SELECT * FROM transactions WHERE type = 'DEBIT' AND id != :excludeId " +
            "AND ABS(amount - :amount) < 1.0 AND timestamp BETWEEN :minTime AND :maxTime LIMIT 1"
    )
    suspend fun findMatchingPriorDebit(
        excludeId: Long,
        amount: Double,
        minTime: Long,
        maxTime: Long
    ): TransactionRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: TransactionRecord): Long

    @Update
    suspend fun update(transaction: TransactionRecord)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface RawNotificationQueueDao {
    @Query("SELECT * FROM raw_notification_queue WHERE processed = 0 ORDER BY receivedAt ASC")
    suspend fun getUnprocessed(): List<RawNotificationQueue>

    @Query("SELECT COUNT(*) FROM raw_notification_queue WHERE processed = 0")
    fun observeUnprocessedCount(): Flow<Int>

    @Query(
        "SELECT COUNT(*) FROM raw_notification_queue WHERE payloadHash = :hash AND receivedAt > :sinceMs"
    )
    suspend fun countRecentDuplicate(hash: String, sinceMs: Long): Int

    @Query("SELECT COUNT(*) FROM raw_notification_queue WHERE payloadHash = :hash")
    suspend fun countExactHash(hash: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: RawNotificationQueue): Long

    @Query(
        "UPDATE raw_notification_queue SET processed = 1, parseStatus = :status WHERE id = :id"
    )
    suspend fun markProcessed(id: Long, status: String)
}

@Dao
interface RecurringCommitmentDao {
    @Query("SELECT * FROM recurring_commitments ORDER BY nextDueDateEpochMs ASC")
    fun observeAll(): Flow<List<RecurringCommitment>>

    @Query("SELECT * FROM recurring_commitments ORDER BY nextDueDateEpochMs ASC")
    suspend fun getAllOnce(): List<RecurringCommitment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(commitment: RecurringCommitment): Long

    @Update
    suspend fun update(commitment: RecurringCommitment)

    @Query("DELETE FROM recurring_commitments WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PendingSuggestionDao {
    @Query("SELECT * FROM pending_suggestions WHERE status = 'PENDING' ORDER BY createdAt DESC")
    fun observePending(): Flow<List<PendingSuggestion>>

    @Query("SELECT * FROM pending_suggestions WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): PendingSuggestion?

    @Query("UPDATE pending_suggestions SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: SuggestionStatus)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(suggestion: PendingSuggestion): Long
}
