package com.example.sms

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.example.KashApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SmsTransactionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val smsMessages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
        if (smsMessages.isNullOrEmpty()) return

        // Group multipart SMS segments by sender address
        val groupedBySender = LinkedHashMap<String, Pair<StringBuilder, Long>>()
        for (msg in smsMessages) {
            val sender = msg.displayOriginatingAddress?.trim().orEmpty()
            val bodyPart = msg.displayMessageBody.orEmpty()
            val ts = msg.timestampMillis.takeIf { it > 0L } ?: System.currentTimeMillis()
            val existing = groupedBySender[sender]
            if (existing == null) {
                groupedBySender[sender] = StringBuilder(bodyPart) to ts
            } else {
                existing.first.append(bodyPart)
            }
        }

        val app = context.applicationContext as? KashApplication ?: return
        val pendingResult = goAsync()

        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                for ((sender, pair) in groupedBySender) {
                    val fullBody = pair.first.toString().trim()
                    if (fullBody.length >= 10) {
                        app.container.repository.enqueueLocalSms(
                            sender = sender,
                            body = fullBody,
                            receivedAt = pair.second
                        )
                    }
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
