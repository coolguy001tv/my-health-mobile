package com.coolguy.health

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coolguy.health.data.AppData
import com.coolguy.health.data.BpLogic
import com.coolguy.health.data.WaterLogic
import com.coolguy.health.reminder.ReminderScheduler
import com.coolguy.health.data.HealthStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class HealthViewModel(app: Application) : AndroidViewModel(app) {

    private val store = HealthStore(app)

    val data: StateFlow<AppData> =
        store.data.stateIn(viewModelScope, SharingStarted.Eagerly, AppData())

    private var lastAddAt = 0L

    // Increments after every cup that leaves the day at or over goal (the crossing cup included).
    private val _celebrate = MutableStateFlow(0)
    val celebrate: StateFlow<Int> = _celebrate

    fun addCup() {
        val now = System.currentTimeMillis()
        if (now - lastAddAt < 300) return
        lastAddAt = now
        val today = WaterLogic.dateKey(LocalDate.now())
        viewModelScope.launch {
            val updated = store.update { WaterLogic.addCup(it, today, now) }
            val day = updated.days[today]
            if (day != null && WaterLogic.isGoalMet(day)) _celebrate.value++
        }
    }

    fun removeLastCup() {
        val today = WaterLogic.dateKey(LocalDate.now())
        viewModelScope.launch { store.update { WaterLogic.removeLastCup(it, today) } }
    }

    fun saveSettings(goalMl: Int, cupMl: Int) {
        if (WaterLogic.settingsError(goalMl, cupMl) != null) return
        val today = WaterLogic.dateKey(LocalDate.now())
        viewModelScope.launch { store.update { WaterLogic.applySettings(it, today, goalMl, cupMl) } }
    }

    fun saveReading(systolic: Int, diastolic: Int, heartRate: Int?) {
        if (BpLogic.readingError(systolic, diastolic, heartRate) != null) return
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            store.update { BpLogic.addReading(it, now, systolic, diastolic, heartRate) }
        }
    }

    fun removeReading(atEpochMs: Long) {
        viewModelScope.launch { store.update { BpLogic.removeReading(it, atEpochMs) } }
    }

    fun setReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            store.update { it.copy(settings = it.settings.copy(reminderEnabled = enabled)) }
            ReminderScheduler.scheduleNext(getApplication())
        }
    }

    fun setPausedToday(paused: Boolean) {
        val today = WaterLogic.dateKey(LocalDate.now())
        viewModelScope.launch {
            store.update {
                it.copy(settings = it.settings.copy(pausedOn = if (paused) today else null))
            }
            ReminderScheduler.scheduleNext(getApplication())
        }
    }
}
