package com.coolguy.health.data

import java.time.LocalDateTime
import java.time.LocalTime

object ReminderLogic {

    // Fixed workday grid; nothing between 12:00 and 14:15 (lunch / nap).
    val TIMES: List<LocalTime> = listOf(
        LocalTime.of(9, 45),
        LocalTime.of(10, 30),
        LocalTime.of(11, 15),
        LocalTime.of(15, 0),
        LocalTime.of(15, 45),
        LocalTime.of(16, 30),
        LocalTime.of(17, 15),
    )

    // Next trigger strictly after now; weekends are skipped and the paused day is a no-op.
    fun nextReminderAt(now: LocalDateTime, enabled: Boolean, pausedOn: String?): LocalDateTime? {
        if (!enabled) return null
        for (dayOffset in 0L..7L) {
            val day = now.toLocalDate().plusDays(dayOffset)
            if (day.dayOfWeek.value > 5) continue
            if (WaterLogic.dateKey(day) == pausedOn) continue
            val time = if (dayOffset == 0L) {
                TIMES.firstOrNull { it.isAfter(now.toLocalTime()) } ?: continue
            } else {
                TIMES.first()
            }
            return day.atTime(time)
        }
        return null
    }
}
