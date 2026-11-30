package com.coolguy.workbench.data

import kotlinx.serialization.Serializable

@Serializable
data class AppData(
    val days: Map<String, DayRecord> = emptyMap(),
    val settings: Settings = Settings(),
)

@Serializable
data class Settings(val goalMl: Int = 2000, val cupMl: Int = 500)

@Serializable
data class DayRecord(
    val goalMl: Int,
    val cupMl: Int,
    val records: List<CupRecord> = emptyList(),
)

@Serializable
data class CupRecord(val atEpochMs: Long, val ml: Int)
