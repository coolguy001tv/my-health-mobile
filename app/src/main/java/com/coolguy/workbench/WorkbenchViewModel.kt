package com.coolguy.workbench

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.coolguy.workbench.data.AppData
import com.coolguy.workbench.data.WaterLogic
import com.coolguy.workbench.data.WorkbenchStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class WorkbenchViewModel(app: Application) : AndroidViewModel(app) {

    private val store = WorkbenchStore(app)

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
}
