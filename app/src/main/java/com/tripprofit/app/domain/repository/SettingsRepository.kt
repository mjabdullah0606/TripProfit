package com.tripprofit.app.domain.repository

import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.model.ThemeMode
import com.tripprofit.app.domain.model.VehicleType
import kotlinx.coroutines.flow.Flow

/**
 * Domain contract for reading and updating user preferences.
 */
interface SettingsRepository {

    val settings: Flow<AppSettings>

    suspend fun setThemeMode(mode: ThemeMode)

    suspend fun setUseDynamicColor(enabled: Boolean)

    suspend fun setVehicleType(vehicleType: VehicleType)

    suspend fun setCostPerKm(value: Double)

    suspend fun setMinProfitPerKm(value: Double)

    suspend fun setCurrencySymbol(symbol: String)

    /** Replaces the set of packages the accessibility service is allowed to read. */
    suspend fun setObservedPackages(packages: Set<String>)
}
