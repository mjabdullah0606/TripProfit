package com.tripprofit.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.tripprofit.app.domain.model.OverlayAnchor
import com.tripprofit.app.domain.model.OverlayPosition
import com.tripprofit.app.domain.model.OverlaySettings
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DataStore-backed [OverlaySettingsRepository]. It shares the app's preferences file but owns its
 * own keys. Out-of-range or missing values fall back to safe defaults, and [settings] only emits
 * when an overlay value really changed, so edits to unrelated settings never redraw the overlay.
 */
@Singleton
class OverlaySettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : OverlaySettingsRepository {

    override val settings: Flow<OverlaySettings> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences -> preferences.toOverlaySettings() }
        .distinctUntilChanged()

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.ENABLED] = enabled }
    }

    override suspend fun setSizeScale(scale: Float) {
        dataStore.edit { it[Keys.SIZE_SCALE] = scale.toSizeScale() }
    }

    override suspend fun setTransparency(transparency: Float) {
        dataStore.edit { it[Keys.TRANSPARENCY] = transparency.toTransparency() }
    }

    override suspend fun setAnchor(anchor: OverlayAnchor) {
        dataStore.edit { preferences ->
            preferences[Keys.ANCHOR] = anchor.name
            preferences.remove(Keys.SAVED_X)
            preferences.remove(Keys.SAVED_Y)
        }
    }

    override suspend fun setAlwaysOnTop(enabled: Boolean) {
        dataStore.edit { it[Keys.ALWAYS_ON_TOP] = enabled }
    }

    override suspend fun setPositionLocked(locked: Boolean) {
        dataStore.edit { it[Keys.POSITION_LOCKED] = locked }
    }

    override suspend fun setRememberPosition(enabled: Boolean) {
        dataStore.edit { it[Keys.REMEMBER_POSITION] = enabled }
    }

    override suspend fun savePosition(position: OverlayPosition) {
        dataStore.edit { preferences ->
            preferences[Keys.SAVED_X] = position.x
            preferences[Keys.SAVED_Y] = position.y
        }
    }

    override suspend fun resetPosition() {
        dataStore.edit { preferences ->
            preferences.remove(Keys.SAVED_X)
            preferences.remove(Keys.SAVED_Y)
        }
    }

    private fun Preferences.toOverlaySettings(): OverlaySettings {
        val defaults = OverlaySettings()
        val savedX = this[Keys.SAVED_X]
        val savedY = this[Keys.SAVED_Y]
        return OverlaySettings(
            isEnabled = this[Keys.ENABLED] ?: defaults.isEnabled,
            sizeScale = (this[Keys.SIZE_SCALE] ?: defaults.sizeScale).toSizeScale(),
            transparency = (this[Keys.TRANSPARENCY] ?: defaults.transparency).toTransparency(),
            anchor = OverlayAnchor.fromStorageValue(this[Keys.ANCHOR]),
            isAlwaysOnTop = this[Keys.ALWAYS_ON_TOP] ?: defaults.isAlwaysOnTop,
            isPositionLocked = this[Keys.POSITION_LOCKED] ?: defaults.isPositionLocked,
            rememberPosition = this[Keys.REMEMBER_POSITION] ?: defaults.rememberPosition,
            savedPosition = if (savedX != null && savedY != null) OverlayPosition(savedX, savedY) else null,
        )
    }

    private fun Float.toSizeScale(): Float =
        if (isFinite()) coerceIn(OverlaySettings.MIN_SIZE_SCALE, OverlaySettings.MAX_SIZE_SCALE) else OverlaySettings.DEFAULT_SIZE_SCALE

    private fun Float.toTransparency(): Float =
        if (isFinite()) coerceIn(0f, OverlaySettings.MAX_TRANSPARENCY) else OverlaySettings.DEFAULT_TRANSPARENCY

    private object Keys {
        val ENABLED = booleanPreferencesKey("overlay_enabled")
        val SIZE_SCALE = floatPreferencesKey("overlay_size_scale")
        val TRANSPARENCY = floatPreferencesKey("overlay_transparency")
        val ANCHOR = stringPreferencesKey("overlay_anchor")
        val ALWAYS_ON_TOP = booleanPreferencesKey("overlay_always_on_top")
        val POSITION_LOCKED = booleanPreferencesKey("overlay_position_locked")
        val REMEMBER_POSITION = booleanPreferencesKey("overlay_remember_position")
        val SAVED_X = intPreferencesKey("overlay_saved_x")
        val SAVED_Y = intPreferencesKey("overlay_saved_y")
    }
}
