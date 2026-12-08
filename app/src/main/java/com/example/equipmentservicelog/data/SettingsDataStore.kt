package com.example.equipmentservicelog.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.catch
import java.io.IOException

private val Context.dataStore by preferencesDataStore(name = "user_settings")

interface RequestSettings {
    val lastStatusFilter: Flow<RequestStatus?>
    suspend fun saveStatusFilter(status: RequestStatus?)
}

class SettingsDataStore(context: Context) : RequestSettings {
    private val context = context.applicationContext
    private val lastStatusFilterKey = stringPreferencesKey("last_status_filter")

    override val lastStatusFilter: Flow<RequestStatus?> = this.context.dataStore.data.catch { error ->
        if (error is IOException) emit(emptyPreferences()) else throw error
    }.map { prefs ->
        val raw = prefs[lastStatusFilterKey]
        RequestStatus.entries.find { it.name == raw }
    }

    override suspend fun saveStatusFilter(status: RequestStatus?) {
        context.dataStore.edit { prefs ->
            if (status == null) prefs.remove(lastStatusFilterKey)
            else prefs[lastStatusFilterKey] = status.name
        }
    }
}
