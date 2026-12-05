package com.luisfernando.mandohid.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "gamepad_preferences")

data class ControlLayoutState(
    val id: String,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val scale: Float = 1.0f,
    val isVisible: Boolean = true
)

class GamepadPreferencesRepository(private val context: Context) {

    fun getControlState(controlId: String, defaultX: Float = 0f, defaultY: Float = 0f): Flow<ControlLayoutState> {
        val xKey = floatPreferencesKey("${controlId}_offset_x")
        val yKey = floatPreferencesKey("${controlId}_offset_y")
        val scaleKey = floatPreferencesKey("${controlId}_scale")
        val visibleKey = booleanPreferencesKey("${controlId}_visible")

        return context.dataStore.data.map { preferences ->
            ControlLayoutState(
                id = controlId,
                offsetX = preferences[xKey] ?: defaultX,
                offsetY = preferences[yKey] ?: defaultY,
                scale = preferences[scaleKey] ?: 1.0f,
                isVisible = preferences[visibleKey] ?: true
            )
        }
    }

    suspend fun updateControlOffset(controlId: String, offsetX: Float, offsetY: Float) {
        val xKey = floatPreferencesKey("${controlId}_offset_x")
        val yKey = floatPreferencesKey("${controlId}_offset_y")
        context.dataStore.edit { preferences ->
            preferences[xKey] = offsetX
            preferences[yKey] = offsetY
        }
    }

    suspend fun updateControlVisibility(controlId: String, isVisible: Boolean) {
        val visibleKey = booleanPreferencesKey("${controlId}_visible")
        context.dataStore.edit { preferences ->
            preferences[visibleKey] = isVisible
        }
    }

    suspend fun updateControlScale(controlId: String, scale: Float) {
        val scaleKey = floatPreferencesKey("${controlId}_scale")
        context.dataStore.edit { preferences ->
            preferences[scaleKey] = scale
        }
    }

    suspend fun resetAllLayouts() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
