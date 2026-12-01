package com.coolguy.health.data

import java.time.LocalDate

object WaterLogic {

    const val MIN_GOAL_ML = 100
    const val MAX_GOAL_ML = 20000
    const val MIN_CUP_ML = 50
    const val MAX_CUP_ML = 2000

    // LocalDate.toString() is ISO yyyy-MM-dd, zero-padded
    fun dateKey(date: LocalDate): String = date.toString()

    fun totalMl(day: DayRecord): Int = day.records.sumOf { it.ml }

    fun isGoalMet(day: DayRecord): Boolean = totalMl(day) >= day.goalMl

    fun addCup(data: AppData, dateKey: String, nowEpochMs: Long): AppData {
        val day = data.days[dateKey] ?: DayRecord(data.settings.goalMl, data.settings.cupMl)
        val updated = day.copy(records = day.records + CupRecord(nowEpochMs, day.cupMl))
        return data.copy(days = data.days + (dateKey to updated))
    }

    fun removeLastCup(data: AppData, dateKey: String): AppData {
        val day = data.days[dateKey] ?: return data
        val remaining = day.records.dropLast(1)
        val days = if (remaining.isEmpty()) {
            data.days - dateKey
        } else {
            data.days + (dateKey to day.copy(records = remaining))
        }
        return data.copy(days = days)
    }

    // Settings changes take effect today; past days keep their snapshot.
    fun applySettings(data: AppData, todayKey: String, goalMl: Int, cupMl: Int): AppData {
        val today = data.days[todayKey]
        val days = if (today == null) {
            data.days
        } else {
            data.days + (todayKey to today.copy(goalMl = goalMl, cupMl = cupMl))
        }
        return data.copy(days = days, settings = data.settings.copy(goalMl = goalMl, cupMl = cupMl))
    }

    // Days without records (not at the office) are skipped, not counted as breaks.
    fun currentStreak(days: Map<String, DayRecord>, today: LocalDate): Int {
        val earliest = days.keys.minOrNull()?.let(LocalDate::parse) ?: return 0
        var streak = 0
        var day = today
        // Today still in progress: only broke once the day is over.
        val todayRecord = days[dateKey(today)]
        if (todayRecord != null && isGoalMet(todayRecord)) streak++
        while (day > earliest) {
            day = day.minusDays(1)
            val record = days[dateKey(day)] ?: continue
            if (!isGoalMet(record)) break
            streak++
        }
        return streak
    }

    // Same rule as currentStreak, over all recorded days.
    fun bestStreak(days: Map<String, DayRecord>): Int {
        var best = 0
        var run = 0
        for (day in days.toSortedMap().values) {
            run = if (isGoalMet(day)) run + 1 else 0
            best = maxOf(best, run)
        }
        return best
    }

    fun settingsError(goalMl: Int?, cupMl: Int?): String? = when {
        goalMl == null || cupMl == null -> "请输入数字"
        goalMl !in MIN_GOAL_ML..MAX_GOAL_ML -> "目标需在 $MIN_GOAL_ML–$MAX_GOAL_ML ml"
        cupMl !in MIN_CUP_ML..MAX_CUP_ML -> "每杯需在 $MIN_CUP_ML–$MAX_CUP_ML ml"
        else -> null
    }
}
