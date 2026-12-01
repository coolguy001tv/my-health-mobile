package com.coolguy.health.data

object BpLogic {

    const val MIN_SYSTOLIC = 50
    const val MAX_SYSTOLIC = 300
    const val MIN_DIASTOLIC = 30
    const val MAX_DIASTOLIC = 200
    const val MIN_HEART_RATE = 20
    const val MAX_HEART_RATE = 250

    fun readingError(systolic: Int?, diastolic: Int?, heartRate: Int?): String? = when {
        systolic == null || diastolic == null -> "请输入收缩压和舒张压"
        systolic !in MIN_SYSTOLIC..MAX_SYSTOLIC -> "收缩压需在 $MIN_SYSTOLIC–$MAX_SYSTOLIC"
        diastolic !in MIN_DIASTOLIC..MAX_DIASTOLIC -> "舒张压需在 $MIN_DIASTOLIC–$MAX_DIASTOLIC"
        systolic <= diastolic -> "收缩压需大于舒张压"
        heartRate != null && heartRate !in MIN_HEART_RATE..MAX_HEART_RATE ->
            "心率需在 $MIN_HEART_RATE–$MAX_HEART_RATE"
        else -> null
    }

    fun addReading(
        data: AppData,
        atEpochMs: Long,
        systolic: Int,
        diastolic: Int,
        heartRate: Int?,
    ): AppData = data.copy(
        readings = data.readings + BpReading(atEpochMs, systolic, diastolic, heartRate),
    )

    fun removeReading(data: AppData, atEpochMs: Long): AppData =
        data.copy(readings = data.readings.filterNot { it.atEpochMs == atEpochMs })

    fun latest(readings: List<BpReading>): BpReading? = readings.maxByOrNull { it.atEpochMs }
}
