package com.coolguy.health.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.coolguy.health.data.HealthStore
import com.coolguy.health.data.ReminderLogic
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import java.time.ZoneId

object ReminderScheduler {

    private const val ALARM_REQUEST_CODE = 1

    private const val INEXACT_WINDOW_MS = 15 * 60_000L

    // Single chained alarm: each fire schedules the next one. Also cancels when reminders are off.
    fun scheduleNext(context: Context) {
        val app = context.applicationContext
        val settings = runBlocking { HealthStore(app).data.first() }.settings
        val next = ReminderLogic.nextReminderAt(
            LocalDateTime.now(),
            settings.reminderEnabled,
            settings.pausedOn,
        )
        val alarmManager = app.getSystemService(AlarmManager::class.java)
        val pending = alarmIntent(app)
        if (next == null) {
            alarmManager.cancel(pending)
            return
        }
        val triggerAt = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        if (Build.VERSION.SDK_INT >= 31 && !alarmManager.canScheduleExactAlarms()) {
            // shortcut: inexact fallback per plan, may drift by minutes; upgrade if timing matters
            alarmManager.setWindow(AlarmManager.RTC_WAKEUP, triggerAt, INEXACT_WINDOW_MS, pending)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }

    private fun alarmIntent(context: Context): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            ALARM_REQUEST_CODE,
            Intent(context, ReminderReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
}
