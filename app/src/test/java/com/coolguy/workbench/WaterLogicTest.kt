package com.coolguy.workbench

import com.coolguy.workbench.data.AppData
import com.coolguy.workbench.data.CupRecord
import com.coolguy.workbench.data.DayRecord
import com.coolguy.workbench.data.Settings
import com.coolguy.workbench.data.WaterLogic
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class WaterLogicTest {

    private val today = "2026-11-30"
    private val yesterday = "2026-11-29"

    @Test
    fun `date key is zero padded ISO`() {
        assertEquals("2026-01-05", WaterLogic.dateKey(LocalDate.of(2026, 1, 5)))
    }

    @Test
    fun `first cup creates day with settings snapshot`() {
        val data = WaterLogic.addCup(AppData(), today, 1000L)
        val day = data.days.getValue(today)
        assertEquals(2000, day.goalMl)
        assertEquals(500, day.cupMl)
        assertEquals(listOf(CupRecord(1000L, 500)), day.records)
    }

    @Test
    fun `existing day keeps its own snapshot`() {
        val data = AppData(
            days = mapOf(today to DayRecord(1800, 300)),
            settings = Settings(2000, 500),
        )
        val updated = WaterLogic.addCup(data, today, 1000L)
        assertEquals(300, updated.days.getValue(today).records.single().ml)
        assertEquals(1800, updated.days.getValue(today).goalMl)
    }

    @Test
    fun `remove last cup deletes the day at zero`() {
        var data = AppData()
        data = WaterLogic.addCup(data, today, 1L)
        data = WaterLogic.addCup(data, today, 2L)
        data = WaterLogic.removeLastCup(data, today)
        assertEquals(1, data.days.getValue(today).records.size)
        data = WaterLogic.removeLastCup(data, today)
        assertFalse(data.days.containsKey(today))
        data = WaterLogic.removeLastCup(data, today)
        assertFalse(data.days.containsKey(today))
    }

    @Test
    fun `goal met uses ml total not cup count`() {
        val day = DayRecord(
            goalMl = 2000,
            cupMl = 500,
            records = listOf(
                CupRecord(1L, 500),
                CupRecord(2L, 500),
                CupRecord(3L, 500),
                CupRecord(4L, 500),
            ),
        )
        assertEquals(2000, WaterLogic.totalMl(day))
        assertTrue(WaterLogic.isGoalMet(day))
        assertFalse(WaterLogic.isGoalMet(day.copy(records = day.records.dropLast(1))))
    }

    @Test
    fun `settings change updates today only`() {
        val data = AppData(
            days = mapOf(
                yesterday to DayRecord(2000, 500, listOf(CupRecord(1L, 500))),
                today to DayRecord(2000, 500),
            ),
        )
        val updated = WaterLogic.applySettings(data, today, 1800, 400)
        assertEquals(1800, updated.days.getValue(today).goalMl)
        assertEquals(400, updated.days.getValue(today).cupMl)
        assertEquals(2000, updated.days.getValue(yesterday).goalMl)
        assertEquals(500, updated.days.getValue(yesterday).cupMl)
        assertEquals(Settings(1800, 400), updated.settings)
    }

    @Test
    fun `settings validation catches bad input`() {
        assertNull(WaterLogic.settingsError(2000, 500))
        assertNull(WaterLogic.settingsError(WaterLogic.MIN_GOAL_ML, WaterLogic.MIN_CUP_ML))
        assertNull(WaterLogic.settingsError(WaterLogic.MAX_GOAL_ML, WaterLogic.MAX_CUP_ML))
        assertNotNull(WaterLogic.settingsError(null, 500))
        assertNotNull(WaterLogic.settingsError(2000, null))
        assertNotNull(WaterLogic.settingsError(WaterLogic.MIN_GOAL_ML - 1, 500))
        assertNotNull(WaterLogic.settingsError(WaterLogic.MAX_GOAL_ML + 1, 500))
        assertNotNull(WaterLogic.settingsError(2000, WaterLogic.MIN_CUP_ML - 1))
        assertNotNull(WaterLogic.settingsError(2000, WaterLogic.MAX_CUP_ML + 1))
    }

    @Test
    fun `app data round trips through json`() {
        val data = AppData(
            days = mapOf(today to DayRecord(2000, 500, listOf(CupRecord(123L, 500)))),
            settings = Settings(1800, 400),
        )
        val encoded = Json.encodeToString(AppData.serializer(), data)
        val restored = Json.decodeFromString(AppData.serializer(), encoded)
        assertEquals(data, restored)
    }
}
