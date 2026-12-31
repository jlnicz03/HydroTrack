package com.hydrotrack.app.util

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
import com.hydrotrack.app.MainActivity
import com.hydrotrack.app.R

object NotificationHelper {
    const val CHANNEL_ID = "hydrotrack_daily_reminders"
    private const val CHANNEL_NAME = "HydroTrack Daily Care Reminders"
    private const val CHANNEL_DESCRIPTION = "Daily alerts for due hydroponic tasks and harvest-ready lettuce batches."
    private const val DAILY_NOTIFICATION_ID = 1001
    private const val TEST_NOTIFICATION_ID = 1002

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = CHANNEL_DESCRIPTION
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showDailyReminderNotification(
        context: Context,
        title: String,
        body: String
    ): Boolean {
        return showNotification(
            context = context,
            notificationId = DAILY_NOTIFICATION_ID,
            title = title,
            body = body
        )
    }

    fun showTestNotification(context: Context): Boolean {
        return showNotification(
            context = context,
            notificationId = TEST_NOTIFICATION_ID,
            title = "HydroTrack Reminder Check",
            body = "Notifications are working! Daily lettuce care checks are active (Asia/Manila)."
        )
    }

    private fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        body: String
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
