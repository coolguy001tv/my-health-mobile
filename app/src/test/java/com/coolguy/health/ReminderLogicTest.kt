package com.coolguy.health

import com.coolguy.health.data.ReminderLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime
import java.time.LocalTime

class ReminderLogicTest {

    // 2026-12-01 is a Tuesday, 12-04 Friday, 12-05 Saturday, 12-07 Monday.
    private fun at(date: String, hour: Int, minute: Int) =
        LocalDateTime.parse("${date}T%02d:%02d".format(hour, minute))

    @Test
    fun `grid has seven fixed times`() {
        assertEquals(7, ReminderLogic.TIMES.size)
        assertEquals(LocalTime.of(9, 45), ReminderLogic.TIMES.first())
        assertEquals(LocalTime.of(17, 15), ReminderLogic.TIMES.last())
    }

    @Test
    fun `next slot on the same workday`() {
        assertEquals(
            at("2026-12-01", 9, 45),
            ReminderLogic.nextReminderAt(at("2026-12-01", 9, 0), true, null),
        )
        // Strictly after: the current grid moment is already taken.
        assertEquals(
            at("2026-12-01", 10, 30),
            ReminderLogic.nextReminderAt(at("2026-12-01", 9, 45), true, null),
        )
    }

    @Test
    fun `lunch gap jumps to the afternoon`() {
        assertEquals(
            at("2026-12-01", 15, 0),
            ReminderLogic.nextReminderAt(at("2026-12-01", 11, 30), true, null),
        )
        assertEquals(
            at("2026-12-01", 15, 0),
            ReminderLogic.nextReminderAt(at("2026-12-01", 13, 0), true, null),
        )
        assertEquals(
            at("2026-12-01", 15, 45),
            ReminderLogic.nextReminderAt(at("2026-12-01", 15, 0), true, null),
        )
    }

    @Test
    fun `weekend rolls to Monday morning`() {
        assertEquals(
            at("2026-12-07", 9, 45),
            ReminderLogic.nextReminderAt(at("2026-12-04", 17, 30), true, null),
        )
        assertEquals(
            at("2026-12-07", 9, 45),
            ReminderLogic.nextReminderAt(at("2026-12-05", 10, 0), true, null),
        )
    }

    @Test
    fun `paused today skips to the next weekday`() {
        assertEquals(
            at("2026-12-02", 9, 45),
            ReminderLogic.nextReminderAt(at("2026-12-01", 10, 0), true, "2026-12-01"),
        )
        // A stale pause date from yesterday has no effect.
        assertEquals(
            at("2026-12-01", 10, 30),
            ReminderLogic.nextReminderAt(at("2026-12-01", 10, 0), true, "2026-11-30"),
        )
    }

    @Test
    fun `paused Friday rolls over the weekend`() {
        assertEquals(
            at("2026-12-07", 9, 45),
            ReminderLogic.nextReminderAt(at("2026-12-04", 10, 0), true, "2026-12-04"),
        )
    }

    @Test
    fun `disabled reminders have no next slot`() {
        assertNull(ReminderLogic.nextReminderAt(at("2026-12-01", 10, 0), false, null))
    }
}
