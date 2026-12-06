package com.example.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.MainActivity
import com.example.KashApplication
import com.example.R
import com.example.data.LinkedSourceType
import com.example.util.Formatters
import java.util.concurrent.TimeUnit

class LowBalanceCheckWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? KashApplication ?: return Result.success()
        val container = app.container

        if (!container.secretStore.isLowBalanceAlertsEnabled()) {
            return Result.success()
        }

        ensureNotificationChannel(applicationContext)

        val accounts = container.repository.getBankAccountsOnce().associateBy { it.id }
        val commitments = container.repository.getCommitmentsOnce()
        val now = System.currentTimeMillis()
        var alertsTriggered = 0

        for (commitment in commitments) {
            // Respect per-EMI user reminder setting (null = reminder removed/off)
            val reminderDays = commitment.reminderDaysBefore ?: continue

            val daysRemaining = Formatters.daysUntilDue(commitment.nextDueDateEpochMs, now)
            if (daysRemaining !in 0..reminderDays) continue

            val urgency = when (daysRemaining) {
                0 -> "due today"
                1 -> "due tomorrow"
                else -> "due in $daysRemaining days"
            }

            val linkedAccount = if (commitment.linkedSourceType == LinkedSourceType.BANK) {
                commitment.linkedSourceId?.let { accounts[it] }
            } else null

            val title: String
            val message: String

            if (linkedAccount != null && linkedAccount.currentBalance < commitment.amount) {
                val shortfall = commitment.amount - linkedAccount.currentBalance
                title = "Low Balance Alert: ${commitment.name}"
                message = "${linkedAccount.bankName} (XX${linkedAccount.last4Digits}) has " +
                    "${Formatters.formatInr(linkedAccount.currentBalance)}, short by " +
                    "${Formatters.formatInr(shortfall)} for ${Formatters.formatInr(commitment.amount)} $urgency."
            } else {
                val kindLabel = commitment.kind.displayName
                val sourceSuffix = linkedAccount?.let { " via ${it.bankName} (XX${it.last4Digits})" } ?: ""
                title = "$kindLabel Reminder: ${commitment.name}"
                message = "${Formatters.formatInr(commitment.amount)} is $urgency$sourceSuffix."
            }

            postAlertNotification(
                context = applicationContext,
                notificationId = (1000 + commitment.id).toInt(),
                title = title,
                message = message
            )
            alertsTriggered++
        }

        container.secretStore.setLastAlertCheckTimestamp(now)
        return Result.success()
    }

    private fun postAlertNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    companion object {
        const val CHANNEL_ID = "low_balance_alerts"
        private const val PERIODIC_WORK_NAME = "daily_low_balance_check"
        private const val IMMEDIATE_WORK_NAME = "immediate_low_balance_check"

        fun ensureNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager =
                    context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.channel_low_balance_name),
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = context.getString(R.string.channel_low_balance_desc)
                }
                manager.createNotificationChannel(channel)
            }
        }

        fun scheduleDailyCheck(context: Context) {
            val request = PeriodicWorkRequestBuilder<LowBalanceCheckWorker>(24, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                PERIODIC_WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                request
            )
        }

        fun runImmediateCheck(context: Context) {
            val request = OneTimeWorkRequestBuilder<LowBalanceCheckWorker>().build()
            WorkManager.getInstance(context.applicationContext).enqueueUniqueWork(
                IMMEDIATE_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                request
            )
        }
    }
}
