package com.coolguy.health.data

import kotlinx.serialization.Serializable

@Serializable
data class AppData(
    val days: Map<String, DayRecord> = emptyMap(),
    val settings: Settings = Settings(),
    val readings: List<BpReading> = emptyList(),
)

@Serializable
data class Settings(
    val goalMl: Int = 2000,
    val cupMl: Int = 500,
    val reminderEnabled: Boolean = true,
    // Date key (yyyy-MM-dd) of the day reminders are paused; stale values expire by comparison.
    val pausedOn: String? = null,
    val notificationAsked: Boolean = false,
)

@Serializable
data class DayRecord(
    val goalMl: Int,
    val cupMl: Int,
    val records: List<CupRecord> = emptyList(),
)

@Serializable
data class CupRecord(val atEpochMs: Long? = null, val ml: Int)

@Serializable
data class BpReading(
    val atEpochMs: Long,
    val systolic: Int,
    val diastolic: Int,
    val heartRate: Int? = null,
)
