package com.coolguy.health.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        MicroBreakNotifier.show(context)
        ReminderScheduler.scheduleNext(context)
    }
}

// Boot, manual clock change, timezone change: the next wall-clock trigger moves.
class RescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderScheduler.scheduleNext(context)
    }
}
