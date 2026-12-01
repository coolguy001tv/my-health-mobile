package com.coolguy.health

import com.coolguy.health.data.AppData
import com.coolguy.health.data.BpLogic
import com.coolguy.health.data.BpReading
import com.coolguy.health.data.Settings
import com.coolguy.health.data.WaterLogic
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BpLogicTest {

    @Test
    fun `reading validation catches bad input`() {
        assertNull(BpLogic.readingError(120, 80, null))
        assertNull(BpLogic.readingError(120, 80, 70))
        assertNull(BpLogic.readingError(BpLogic.MIN_SYSTOLIC, BpLogic.MIN_DIASTOLIC, null))
        assertNull(BpLogic.readingError(BpLogic.MAX_SYSTOLIC, BpLogic.MAX_DIASTOLIC, BpLogic.MAX_HEART_RATE))
        assertNotNull(BpLogic.readingError(null, 80, null))
        assertNotNull(BpLogic.readingError(120, null, null))
        assertNotNull(BpLogic.readingError(BpLogic.MIN_SYSTOLIC - 1, 40, null))
        assertNotNull(BpLogic.readingError(BpLogic.MAX_SYSTOLIC + 1, 80, null))
        assertNotNull(BpLogic.readingError(120, BpLogic.MIN_DIASTOLIC - 1, null))
        assertNotNull(BpLogic.readingError(120, BpLogic.MAX_DIASTOLIC + 1, null))
        assertNotNull(BpLogic.readingError(120, 80, BpLogic.MIN_HEART_RATE - 1))
        assertNotNull(BpLogic.readingError(120, 80, BpLogic.MAX_HEART_RATE + 1))
        // Systolic must exceed diastolic.
        assertNotNull(BpLogic.readingError(80, 120, null))
        assertNotNull(BpLogic.readingError(90, 90, null))
    }

    @Test
    fun `add and remove reading by timestamp`() {
        var data = AppData()
        data = BpLogic.addReading(data, 1_000L, 120, 80, 70)
        data = BpLogic.addReading(data, 2_000L, 118, 76, null)
        assertEquals(2, data.readings.size)
        assertEquals(BpReading(1_000L, 120, 80, 70), data.readings.first())

        data = BpLogic.removeReading(data, 1_000L)
        assertEquals(listOf(BpReading(2_000L, 118, 76, null)), data.readings)

        // Removing a missing timestamp is a no-op.
        assertEquals(data, BpLogic.removeReading(data, 9_999L))
    }

    @Test
    fun `latest picks the newest reading`() {
        assertNull(BpLogic.latest(emptyList()))
        val readings = listOf(
            BpReading(2_000L, 118, 76),
            BpReading(3_000L, 122, 81),
            BpReading(1_000L, 120, 80),
        )
        assertEquals(3_000L, BpLogic.latest(readings)?.atEpochMs)
    }

    @Test
    fun `reminder fields do not leak into water settings change`() {
        val data = AppData(settings = Settings(reminderEnabled = false, pausedOn = "2026-12-01"))
        val updated = WaterLogic.applySettings(data, "2026-12-01", 1800, 400)
        assertEquals(1800, updated.settings.goalMl)
        assertEquals(400, updated.settings.cupMl)
        assertFalse(updated.settings.reminderEnabled)
        assertEquals("2026-12-01", updated.settings.pausedOn)
    }

    @Test
    fun `readings round trip through json`() {
        val data = AppData(
            settings = Settings(reminderEnabled = false),
            readings = listOf(BpReading(1_000L, 120, 80, 70), BpReading(2_000L, 118, 76)),
        )
        val json = Json { encodeDefaults = true }
        val restored = json.decodeFromString(
            AppData.serializer(),
            json.encodeToString(AppData.serializer(), data),
        )
        assertEquals(data, restored)
        assertTrue(restored.readings.last().heartRate == null)
    }
}
