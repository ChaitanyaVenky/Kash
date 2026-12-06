package com.example.sms

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Telephony
import androidx.core.content.ContextCompat

data class LocalSmsMessage(
    val smsId: Long,
    val address: String,
    val body: String,
    val timestampMs: Long
)

data class SmsSyncResult(
    val scannedMessages: Int = 0,
    val importedTransactions: Int = 0,
    val discoveredAccounts: Int = 0,
    val detectedSalaryDay: Int? = null
)

object LocalSmsInboxScanner {

    fun hasSmsPermissions(context: Context): Boolean {
        val readGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
        return readGranted
    }

    /**
     * Reads local bank/transaction SMS messages from the device inbox (last [lookbackDays] days),
     * ordered oldest-to-newest so sequential balance extraction ends on the freshest SMS.
     */
    fun readInboxMessages(
        context: Context,
        lookbackDays: Int = 180,
        maxMessages: Int = 800
    ): List<LocalSmsMessage> {
        if (!hasSmsPermissions(context)) return emptyList()

        val cutoffMs = System.currentTimeMillis() - (lookbackDays.toLong() * 24L * 60L * 60L * 1000L)
        val projection = arrayOf(
            Telephony.Sms._ID,
            Telephony.Sms.ADDRESS,
            Telephony.Sms.BODY,
            Telephony.Sms.DATE
        )
        val selection = "${Telephony.Sms.DATE} >= ?"
        val selectionArgs = arrayOf(cutoffMs.toString())
        val sortOrder = "${Telephony.Sms.DATE} DESC"

        val messages = mutableListOf<LocalSmsMessage>()
        try {
            context.contentResolver.query(
                Telephony.Sms.Inbox.CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndexOrThrow(Telephony.Sms._ID)
                val addrIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.ADDRESS)
                val bodyIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.BODY)
                val dateIdx = cursor.getColumnIndexOrThrow(Telephony.Sms.DATE)

                while (cursor.moveToNext() && messages.size < maxMessages) {
                    val body = cursor.getString(bodyIdx)?.trim().orEmpty()
                    if (body.length < 12) continue
                    val address = cursor.getString(addrIdx)?.trim().orEmpty()
                    val dateMs = cursor.getLong(dateIdx)
                    val id = cursor.getLong(idIdx)
                    messages.add(
                        LocalSmsMessage(
                            smsId = id,
                            address = address,
                            body = body,
                            timestampMs = dateMs
                        )
                    )
                }
            }
        } catch (_: SecurityException) {
            return emptyList()
        } catch (_: Exception) {
            return emptyList()
        }

        // Return oldest -> newest so latest SMS Avl Bal wins at the end
        return messages.asReversed()
    }
}
