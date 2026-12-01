package com.coolguy.health.reminder

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.coolguy.health.MainActivity
import com.coolguy.health.R

object MicroBreakNotifier {

    private const val CHANNEL_ID = "micro_break"
    private const val NOTIFICATION_ID = 1
    private const val ACTIONS = "远眺 20 秒 · 起身 2 分钟 · 收下巴 5 次 · 肩胛后缩 10 秒"

    fun show(context: Context) {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "微休息提醒", NotificationManager.IMPORTANCE_DEFAULT),
        )
        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_micro_break)
            .setContentTitle("微休息时间")
            .setContentText(ACTIONS)
            .setStyle(NotificationCompat.BigTextStyle().bigText(ACTIONS))
            .setContentIntent(openApp)
            .setAutoCancel(true)
            .build()
        manager.notify(NOTIFICATION_ID, notification)
    }
}
