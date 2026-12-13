package com.tripprofit.app.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.model.ThemeMode
import com.tripprofit.app.domain.model.VehicleType
import com.tripprofit.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/**
 * DataStore-backed [SettingsRepository]. Missing or unreadable values fall back to the defaults in
 * [AppSettings], and an I/O failure while reading yields defaults instead of crashing.
 */
@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { throwable ->
            if (throwable is IOException) emit(emptyPreferences()) else throw throwable
        }
        .map { preferences -> preferences.toAppSettings() }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    override suspend fun setUseDynamicColor(enabled: Boolean) {
        dataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    override suspend fun setVehicleType(vehicleType: VehicleType) {
        dataStore.edit { it[Keys.VEHICLE_TYPE] = vehicleType.name }
    }

    override suspend fun setCostPerKm(value: Double) {
        dataStore.edit { it[Keys.COST_PER_KM] = value }
    }

    override suspend fun setMinProfitPerKm(value: Double) {
        dataStore.edit { it[Keys.MIN_PROFIT_PER_KM] = value }
    }

    override suspend fun setCurrencySymbol(symbol: String) {
        dataStore.edit { it[Keys.CURRENCY_SYMBOL] = symbol }
    }

    override suspend fun setObservedPackages(packages: Set<String>) {
        dataStore.edit { it[Keys.OBSERVED_PACKAGES] = packages }
    }

    private fun Preferences.toAppSettings(): AppSettings {
        val defaults = AppSettings()
        return AppSettings(
            themeMode = ThemeMode.fromStorageValue(this[Keys.THEME_MODE]),
            useDynamicColor = this[Keys.USE_DYNAMIC_COLOR] ?: defaults.useDynamicColor,
            vehicleType = VehicleType.fromStorageValue(this[Keys.VEHICLE_TYPE]),
            costPerKm = this[Keys.COST_PER_KM] ?: defaults.costPerKm,
            minProfitPerKm = this[Keys.MIN_PROFIT_PER_KM] ?: defaults.minProfitPerKm,
            currencySymbol = this[Keys.CURRENCY_SYMBOL] ?: defaults.currencySymbol,
            observedPackages = this[Keys.OBSERVED_PACKAGES] ?: defaults.observedPackages,
        )
    }

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val VEHICLE_TYPE = stringPreferencesKey("vehicle_type")
        val COST_PER_KM = doublePreferencesKey("cost_per_km")
        val MIN_PROFIT_PER_KM = doublePreferencesKey("min_profit_per_km")
        val CURRENCY_SYMBOL = stringPreferencesKey("currency_symbol")
        val OBSERVED_PACKAGES = stringSetPreferencesKey("observed_packages")
    }
}
