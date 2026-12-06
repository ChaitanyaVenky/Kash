package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.security.VaultSecretStore
import net.zetetic.database.sqlcipher.SupportOpenHelperFactory

class KashConverters {
    @TypeConverter fun fromAccountType(value: AccountType): String = value.name
    @TypeConverter fun toAccountType(value: String): AccountType = AccountType.valueOf(value)

    @TypeConverter fun fromTransactionType(value: TransactionType): String = value.name
    @TypeConverter fun toTransactionType(value: String): TransactionType = TransactionType.valueOf(value)

    @TypeConverter fun fromLinkedSourceType(value: LinkedSourceType): String = value.name
    @TypeConverter fun toLinkedSourceType(value: String): LinkedSourceType = LinkedSourceType.valueOf(value)

    @TypeConverter fun fromCommitmentKind(value: CommitmentKind): String = value.name
    @TypeConverter fun toCommitmentKind(value: String): CommitmentKind = CommitmentKind.valueOf(value)

    @TypeConverter fun fromCommitmentFrequency(value: CommitmentFrequency): String = value.name
    @TypeConverter fun toCommitmentFrequency(value: String): CommitmentFrequency = CommitmentFrequency.valueOf(value)

    @TypeConverter fun fromSuggestionType(value: SuggestionType): String = value.name
    @TypeConverter fun toSuggestionType(value: String): SuggestionType = SuggestionType.valueOf(value)

    @TypeConverter fun fromSuggestionStatus(value: SuggestionStatus): String = value.name
    @TypeConverter fun toSuggestionStatus(value: String): SuggestionStatus = SuggestionStatus.valueOf(value)

    @TypeConverter fun fromTransactionCategory(value: TransactionCategory): String = value.name
    @TypeConverter fun toTransactionCategory(value: String): TransactionCategory =
        runCatching { TransactionCategory.valueOf(value) }.getOrDefault(TransactionCategory.OTHER)
}

@Database(
    entities = [
        BankAccount::class,
        CreditCardMeta::class,
        TransactionRecord::class,
        RawNotificationQueue::class,
        RecurringCommitment::class,
        PendingSuggestion::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(KashConverters::class)
abstract class KashDatabase : RoomDatabase() {
    abstract fun bankAccountDao(): BankAccountDao
    abstract fun creditCardDao(): CreditCardDao
    abstract fun transactionDao(): TransactionDao
    abstract fun rawNotificationQueueDao(): RawNotificationQueueDao
    abstract fun recurringCommitmentDao(): RecurringCommitmentDao
    abstract fun pendingSuggestionDao(): PendingSuggestionDao

    companion object {
        private const val DB_NAME = "kash_encrypted.db"

        @Volatile
        private var INSTANCE: KashDatabase? = null

        @Volatile
        private var nativeLoaded = false

        fun getInstance(context: Context, secretStore: VaultSecretStore): KashDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildEncryptedDatabase(context.applicationContext, secretStore)
                    .also { INSTANCE = it }
            }
        }

        private fun buildEncryptedDatabase(
            context: Context,
            secretStore: VaultSecretStore
        ): KashDatabase {
            if (!nativeLoaded) {
                System.loadLibrary("sqlcipher")
                nativeLoaded = true
            }
            val passphrase = secretStore.getOrCreateDatabasePassphrase()
            val factory = SupportOpenHelperFactory(passphrase)
            return Room.databaseBuilder(
                context,
                KashDatabase::class.java,
                DB_NAME
            )
                .openHelperFactory(factory)
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                .fallbackToDestructiveMigration(false)
                .build()
        }

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE recurring_commitments ADD COLUMN reminderDaysBefore INTEGER DEFAULT 1"
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE transactions ADD COLUMN category TEXT NOT NULL DEFAULT 'OTHER'"
                )
            }
        }
    }
}
