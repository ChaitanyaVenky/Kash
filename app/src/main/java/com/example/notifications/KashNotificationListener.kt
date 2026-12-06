package com.example.notifications

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.KashApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class KashNotificationListener : NotificationListenerService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        if (sbn == null) return
        val pkg = sbn.packageName ?: return
        if (pkg == applicationContext.packageName) return
        if (!ALLOWED_PACKAGES.contains(pkg)) return

        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
        val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        val body = bigText?.takeIf { it.isNotBlank() } ?: text

        if (body.isBlank() && title.isBlank()) return

        val app = applicationContext as? KashApplication ?: return
        val repository = app.container.repository
        val postedAt = sbn.postTime.takeIf { it > 0L } ?: System.currentTimeMillis()

        serviceScope.launch {
            repository.enqueueNotification(
                packageName = pkg,
                title = title,
                body = body,
                receivedAt = postedAt
            )
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        val ALLOWED_PACKAGES = setOf(
            // SMS & Messaging apps
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.android.mms",
            "com.microsoft.android.smsorganizer",
            "com.truecaller",
            "com.oneplus.mms",
            "com.miui.mms",
            // UPI & Indian Banking apps (catches sub-₹500 UPI payments where banks skip SMS)
            "com.google.android.apps.nbu.paisa.user",
            "com.phonepe.app",
            "net.one97.paytm",
            "in.org.npci.upiapp",
            "com.amazon.mShop.android.shopping",
            "com.dreamplug.androidapp",
            "com.snapwork.hdfc",
            "com.hdfcbank.payzapp",
            "com.sbi.lotusintouch",
            "com.csam.icici.bank.imobile",
            "com.axis.mobile",
            "com.msf.kbank.mobile",
            "money.jupiter",
            "com.epifi.paisa",
            "com.naviapp",
            "in.slice.android",
            // Email clients (catches instant bank email alerts for ₹1–₹500 UPI transactions offline)
            "com.google.android.gm",
            "com.microsoft.office.outlook",
            "com.samsung.android.email.provider",
            "com.yahoo.mobile.client.android.mail"
        )
    }
}

object NotificationAccessHelper {
    fun isNotificationListenerEnabled(context: Context): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val component = ComponentName(context, KashNotificationListener::class.java)
        return flat.split(":").any { item ->
            ComponentName.unflattenFromString(item) == component ||
                item.contains(component.flattenToString(), ignoreCase = true) ||
                item.contains(context.packageName, ignoreCase = true)
        }
    }

    fun openNotificationListenerSettings(context: Context) {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }
}
