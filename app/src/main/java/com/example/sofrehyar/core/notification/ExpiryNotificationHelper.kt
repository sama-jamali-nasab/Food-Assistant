package com.example.sofrehyar.core.notification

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
import com.example.sofrehyar.MainActivity
import com.example.sofrehyar.R

object ExpiryNotificationHelper {

    const val CHANNEL_ID = "expiry_notifications_channel"
    private const val CHANNEL_NAME = "یادآوری انقضای مواد غذایی"
    private const val CHANNEL_DESC = "هشدار نزدیک شدن به تاریخ انقضای مواد موجود در انبار و یخچال"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESC
                enableVibration(true)
            }
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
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

    fun showExpiryNotification(
        context: Context,
        title: String,
        message: String,
        notificationId: Int = System.currentTimeMillis().toInt()
    ) {
        if (!hasNotificationPermission(context)) {
            return
        }

        createNotificationChannel(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

        try {
            val notificationManager = NotificationManagerCompat.from(context)
            notificationManager.notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            e.printStackTrace()
        }
    }

    fun checkAndNotifyExpiringItems(context: Context, itemNames: List<Pair<String, Int>>) {
        if (itemNames.isEmpty()) return

        if (itemNames.size == 1) {
            val (name, daysLeft) = itemNames.first()
            val text = if (daysLeft < 0) {
                "ماده غذایی «$name» منقضی شده است!"
            } else if (daysLeft == 0) {
                "ماده غذایی «$name» امروز منقضی می‌شود!"
            } else {
                "ماده غذایی «$name» تا $daysLeft روز دیگر منقضی می‌شود!"
            }
            showExpiryNotification(
                context = context,
                title = "⚠️ هشدار انقضای ماده غذایی",
                message = text,
                notificationId = name.hashCode()
            )
        } else {
            val namesText = itemNames.take(3).joinToString("، ") { it.first }
            val countMore = itemNames.size - 3
            val moreText = if (countMore > 0) " و $countMore مورد دیگر" else ""
            showExpiryNotification(
                context = context,
                title = "⚠️ هشدار انقضای مواد غذایی",
                message = "${itemNames.size} ماده غذایی ($namesText$moreText) نزدیک به تاریخ انقضا هستند.",
                notificationId = 9999
            )
        }
    }
}
