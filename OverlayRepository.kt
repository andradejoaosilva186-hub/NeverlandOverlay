package com.neverland.overlay

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "overlay_preferences")

class OverlayRepository(private val context: Context) {

    private val infiniteCabalaKey = intPreferencesKey("infinite_cabala_count")
    private val sapphiresKey = intPreferencesKey("sapphires_count")
    private val notificationsEnabledKey = booleanPreferencesKey("notifications_enabled")
    private val discreetModeEnabledKey = booleanPreferencesKey("discreet_mode_enabled")
    private val eventCountKey = intPreferencesKey("event_count")

    val infiniteCabalaCount: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[infiniteCabalaKey] ?: 0
        }

    val sapphiresCount: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[sapphiresKey] ?: 0
        }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[notificationsEnabledKey] ?: false
        }

    val discreetModeEnabled: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[discreetModeEnabledKey] ?: false
        }

    val eventCount: Flow<Int> = context.dataStore.data
        .map { preferences ->
            preferences[eventCountKey] ?: 0
        }

    suspend fun incrementInfiniteCabala() {
        context.dataStore.edit {
            it[infiniteCabalaKey] = (it[infiniteCabalaKey] ?: 0) + 1
        }
    }

    suspend fun incrementSapphires() {
        context.dataStore.edit {
            it[sapphiresKey] = (it[sapphiresKey] ?: 0) + 1
        }
    }

    suspend fun resetInfiniteCabala() {
        context.dataStore.edit {
            it[infiniteCabalaKey] = 0
        }
    }

    suspend fun resetSapphires() {
        context.dataStore.edit {
            it[sapphiresKey] = 0
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit {
            it[notificationsEnabledKey] = enabled
        }
    }

    suspend fun setDiscreetModeEnabled(enabled: Boolean) {
        context.dataStore.edit {
            it[discreetModeEnabledKey] = enabled
        }
    }

    suspend fun incrementEventCount() {
        context.dataStore.edit {
            it[eventCountKey] = (it[eventCountKey] ?: 0) + 1
        }
    }
}
