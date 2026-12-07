package com.example.equipmentservicelog.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_settings")

class SettingsDataStore(private val context: Context) {
    private val lastStatusFilterKey = stringPreferencesKey("last_status_filter")

    val lastStatusFilter: Flow<RequestStatus?> = context.dataStore.data.map { prefs ->
        val raw = prefs[lastStatusFilterKey]
        RequestStatus.entries.find { it.name == raw }
    }

    suspend fun saveStatusFilter(status: RequestStatus?) {
        context.dataStore.edit { prefs ->
            if (status == null) prefs.remove(lastStatusFilterKey)
            else prefs[lastStatusFilterKey] = status.name
        }
    }
}
