package com.coolguy.health

import com.coolguy.health.data.AppData
import com.coolguy.health.data.CupRecord
import com.coolguy.health.data.DayRecord
import com.coolguy.health.data.Settings
import com.coolguy.health.data.WaterLogic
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
    fun `streak skips days without records and breaks on a missed day`() {
        // Mon/Tue met, Wed unrecorded (at home), Thu recorded under goal, Fri met.
        val days = mapOf(
            "2026-11-23" to metDay(),
            "2026-11-24" to metDay(),
            "2026-11-26" to metDay(500),
            "2026-11-27" to metDay(),
        )
        assertEquals(1, WaterLogic.currentStreak(days, LocalDate.parse("2026-11-28")))
        assertEquals(2, WaterLogic.bestStreak(days))
    }

    @Test
    fun `today in progress does not break streak`() {
        val days = mapOf(
            "2026-11-28" to metDay(),
            "2026-11-29" to metDay(),
            "2026-11-30" to metDay(500),
        )
        // Today still under goal: streak shown as of yesterday.
        assertEquals(2, WaterLogic.currentStreak(days, LocalDate.parse("2026-11-30")))
        // Met today: today joins the run.
        val met = days + ("2026-11-30" to metDay())
        assertEquals(3, WaterLogic.currentStreak(met, LocalDate.parse("2026-11-30")))
        assertEquals(3, WaterLogic.bestStreak(met))
    }

    @Test
    fun `streak is zero when the latest recorded day missed goal`() {
        val days = mapOf("2026-11-29" to metDay(500))
        assertEquals(0, WaterLogic.currentStreak(days, LocalDate.parse("2026-11-30")))
        assertEquals(0, WaterLogic.bestStreak(days))
    }

    @Test
    fun `empty history has no streak`() {
        assertEquals(0, WaterLogic.currentStreak(emptyMap(), LocalDate.parse("2026-11-30")))
        assertEquals(0, WaterLogic.bestStreak(emptyMap()))
    }

    private fun metDay(ml: Int = 2000) =
        DayRecord(2000, 500, listOf(CupRecord(1L, ml)))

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

    @Test
    fun `time unknown cup round trips and still counts toward goal`() {
        val data = AppData(
            days = mapOf(
                today to DayRecord(
                    goalMl = 2000,
                    cupMl = 500,
                    records = List(4) { CupRecord(null, 500) },
                ),
            ),
        )
        val encoded = Json.encodeToString(AppData.serializer(), data)
        val restored = Json.decodeFromString(AppData.serializer(), encoded)

        assertNull(restored.days.getValue(today).records.first().atEpochMs)
        assertEquals(2000, WaterLogic.totalMl(restored.days.getValue(today)))
        assertTrue(WaterLogic.isGoalMet(restored.days.getValue(today)))
    }
}
