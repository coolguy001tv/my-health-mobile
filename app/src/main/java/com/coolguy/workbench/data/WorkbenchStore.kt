package com.coolguy.workbench.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.workbenchDataStore by preferencesDataStore(name = "workbench")

class WorkbenchStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }
    private val dataKey = stringPreferencesKey("app_data")

    val data: Flow<AppData> = context.workbenchDataStore.data.map { decode(it[dataKey]) }

    suspend fun update(transform: (AppData) -> AppData): AppData {
        var updated = AppData()
        context.workbenchDataStore.edit { prefs ->
            updated = transform(decode(prefs[dataKey]))
            prefs[dataKey] = json.encodeToString(AppData.serializer(), updated)
        }
        return updated
    }

    private fun decode(raw: String?): AppData =
        raw?.let { runCatching { json.decodeFromString(AppData.serializer(), it) }.getOrNull() }
            ?: AppData()
}
