@file:Suppress("DEPRECATION")

package com.example.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom

data class CreditCardSecret(
    val cardId: Long,
    val fullCardNumber: String,
    val expiryMmYy: String,
    val cvv: String
)

enum class AppThemeMode(val displayName: String) {
    CARBON("Carbon"),
    LIGHT("Light"),
    SYSTEM("System")
}

interface VaultSecretStore {
    fun getOrCreateDatabasePassphrase(): ByteArray
    fun saveCardSecret(
        cardId: Long,
        fullCardNumber: String,
        expiryMmYy: String,
        cvv: String,
        preserveBlankFields: Boolean = false
    )
    fun getCardSecret(cardId: Long): CreditCardSecret?
    fun deleteCardSecret(cardId: Long)
    fun isAppLockEnabled(): Boolean
    fun setAppLockEnabled(enabled: Boolean)
    fun isLowBalanceAlertsEnabled(): Boolean
    fun setLowBalanceAlertsEnabled(enabled: Boolean)
    fun getLastAlertCheckTimestamp(): Long
    fun setLastAlertCheckTimestamp(timestamp: Long)
    fun getThemeMode(): AppThemeMode
    fun setThemeMode(mode: AppThemeMode)
    fun getSalaryCycleDay(): Int?
    fun setSalaryCycleDay(day: Int?)
    fun getLastSmsSyncTimestamp(): Long
    fun setLastSmsSyncTimestamp(timestamp: Long)
    fun hasPromptedInitialSetup(): Boolean
    fun setHasPromptedInitialSetup(prompted: Boolean)
}

class KeystoreVaultManager(context: Context) : VaultSecretStore {

    private val appContext = context.applicationContext

    private val encryptedPrefs: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        EncryptedSharedPreferences.create(
            appContext,
            VAULT_PREFS_FILE,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    override fun getOrCreateDatabasePassphrase(): ByteArray {
        val existing = encryptedPrefs.getString(KEY_SQLCIPHER_PASSPHRASE, null)
        if (!existing.isNullOrBlank()) {
            return Base64.decode(existing, Base64.NO_WRAP)
        }
        val randomBytes = ByteArray(32)
        SecureRandom().nextBytes(randomBytes)
        val encoded = Base64.encodeToString(randomBytes, Base64.NO_WRAP)
        encryptedPrefs.edit().putString(KEY_SQLCIPHER_PASSPHRASE, encoded).apply()
        return randomBytes
    }

    override fun saveCardSecret(
        cardId: Long,
        fullCardNumber: String,
        expiryMmYy: String,
        cvv: String,
        preserveBlankFields: Boolean
    ) {
        val existing = if (preserveBlankFields) getCardSecret(cardId) else null
        val sanitizedNumber = fullCardNumber.filter { it.isDigit() }
        val finalNumber = if (preserveBlankFields && sanitizedNumber.isBlank()) {
            existing?.fullCardNumber.orEmpty()
        } else {
            sanitizedNumber
        }
        val trimmedExpiry = expiryMmYy.trim()
        val finalExpiry = if (preserveBlankFields && trimmedExpiry.isBlank()) {
            existing?.expiryMmYy.orEmpty()
        } else {
            trimmedExpiry
        }
        val trimmedCvv = cvv.trim()
        val finalCvv = if (preserveBlankFields && trimmedCvv.isBlank()) {
            existing?.cvv.orEmpty()
        } else {
            trimmedCvv
        }

        encryptedPrefs.edit()
            .putString(cardNumberKey(cardId), finalNumber)
            .putString(cardExpiryKey(cardId), finalExpiry)
            .putString(cardCvvKey(cardId), finalCvv)
            .apply()
    }

    override fun getCardSecret(cardId: Long): CreditCardSecret? {
        val number = encryptedPrefs.getString(cardNumberKey(cardId), null) ?: return null
        val expiry = encryptedPrefs.getString(cardExpiryKey(cardId), null) ?: ""
        val cvv = encryptedPrefs.getString(cardCvvKey(cardId), null) ?: ""
        return CreditCardSecret(
            cardId = cardId,
            fullCardNumber = number,
            expiryMmYy = expiry,
            cvv = cvv
        )
    }

    override fun deleteCardSecret(cardId: Long) {
        encryptedPrefs.edit()
            .remove(cardNumberKey(cardId))
            .remove(cardExpiryKey(cardId))
            .remove(cardCvvKey(cardId))
            .apply()
    }

    override fun isAppLockEnabled(): Boolean =
        encryptedPrefs.getBoolean(KEY_APP_LOCK_ENABLED, false)

    override fun setAppLockEnabled(enabled: Boolean) {
        encryptedPrefs.edit().putBoolean(KEY_APP_LOCK_ENABLED, enabled).apply()
    }

    override fun isLowBalanceAlertsEnabled(): Boolean =
        encryptedPrefs.getBoolean(KEY_LOW_BALANCE_ALERTS_ENABLED, true)

    override fun setLowBalanceAlertsEnabled(enabled: Boolean) {
        encryptedPrefs.edit().putBoolean(KEY_LOW_BALANCE_ALERTS_ENABLED, enabled).apply()
    }

    override fun getLastAlertCheckTimestamp(): Long =
        encryptedPrefs.getLong(KEY_LAST_ALERT_CHECK, 0L)

    override fun setLastAlertCheckTimestamp(timestamp: Long) {
        encryptedPrefs.edit().putLong(KEY_LAST_ALERT_CHECK, timestamp).apply()
    }

    override fun getThemeMode(): AppThemeMode {
        val raw = encryptedPrefs.getString(KEY_THEME_MODE, AppThemeMode.CARBON.name)
        return when (raw) {
            "CARBON", "DARK" -> AppThemeMode.CARBON
            "LIGHT" -> AppThemeMode.LIGHT
            "SYSTEM" -> AppThemeMode.SYSTEM
            else -> AppThemeMode.CARBON
        }
    }

    override fun setThemeMode(mode: AppThemeMode) {
        encryptedPrefs.edit().putString(KEY_THEME_MODE, mode.name).apply()
    }

    override fun getSalaryCycleDay(): Int? {
        val v = encryptedPrefs.getInt(KEY_SALARY_CYCLE_DAY, -1)
        return if (v in 1..31) v else null
    }

    override fun setSalaryCycleDay(day: Int?) {
        if (day == null) {
            encryptedPrefs.edit().remove(KEY_SALARY_CYCLE_DAY).apply()
        } else {
            encryptedPrefs.edit().putInt(KEY_SALARY_CYCLE_DAY, day.coerceIn(1, 31)).apply()
        }
    }

    override fun getLastSmsSyncTimestamp(): Long =
        encryptedPrefs.getLong(KEY_LAST_SMS_SYNC, 0L)

    override fun setLastSmsSyncTimestamp(timestamp: Long) {
        encryptedPrefs.edit().putLong(KEY_LAST_SMS_SYNC, timestamp).apply()
    }

    override fun hasPromptedInitialSetup(): Boolean =
        encryptedPrefs.getBoolean(KEY_INITIAL_SETUP_PROMPTED, false)

    override fun setHasPromptedInitialSetup(prompted: Boolean) {
        encryptedPrefs.edit().putBoolean(KEY_INITIAL_SETUP_PROMPTED, prompted).apply()
    }

    private fun cardNumberKey(cardId: Long) = "card_pan_$cardId"
    private fun cardExpiryKey(cardId: Long) = "card_exp_$cardId"
    private fun cardCvvKey(cardId: Long) = "card_cvv_$cardId"

    companion object {
        private const val VAULT_PREFS_FILE = "kash_keystore_secrets"
        private const val KEY_SQLCIPHER_PASSPHRASE = "sqlcipher_db_key_b64"
        private const val KEY_APP_LOCK_ENABLED = "pref_app_lock_enabled"
        private const val KEY_LOW_BALANCE_ALERTS_ENABLED = "pref_low_balance_alerts"
        private const val KEY_LAST_ALERT_CHECK = "pref_last_alert_check"
        private const val KEY_THEME_MODE = "pref_theme_mode"
        private const val KEY_SALARY_CYCLE_DAY = "pref_salary_cycle_day"
        private const val KEY_LAST_SMS_SYNC = "pref_last_sms_sync"
        private const val KEY_INITIAL_SETUP_PROMPTED = "pref_initial_setup_prompted"
    }
}
