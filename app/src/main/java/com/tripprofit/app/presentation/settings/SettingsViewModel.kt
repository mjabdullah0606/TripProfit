package com.tripprofit.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripprofit.app.core.util.stateInWhileSubscribed
import com.tripprofit.app.domain.model.AddObservedPackageResult
import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.model.ThemeMode
import com.tripprofit.app.domain.model.VehicleType
import com.tripprofit.app.domain.repository.SettingsRepository
import com.tripprofit.app.domain.usecase.AddObservedPackageUseCase
import com.tripprofit.app.domain.usecase.ClearObservedPackagesUseCase
import com.tripprofit.app.domain.usecase.RemoveObservedPackageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Exposes the persisted [AppSettings], writes each change straight back to the repository and
 * manages which driver apps the accessibility service may read.
 *
 * Catalog toggles and the advanced custom field share the same use cases, so both go through
 * identical validation and the same security policy.
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val addObservedPackage: AddObservedPackageUseCase,
    private val removeObservedPackage: RemoveObservedPackageUseCase,
    private val clearObservedPackages: ClearObservedPackagesUseCase,
) : ViewModel() {

    /** Null until DataStore delivers the first value. */
    val settings: StateFlow<AppSettings?> = settingsRepository.settings
        .stateInWhileSubscribed<AppSettings?>(viewModelScope, null)

    private val _observedApps = MutableStateFlow(ObservedAppsUiState())

    /** State of the supported-apps section: custom field text and errors. */
    val observedApps: StateFlow<ObservedAppsUiState> = _observedApps.asStateFlow()

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun onDynamicColorChange(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUseDynamicColor(enabled) }
    }

    fun onVehicleTypeChange(vehicleType: VehicleType) {
        viewModelScope.launch { settingsRepository.setVehicleType(vehicleType) }
    }

    fun onCostPerKmChange(value: Double) {
        viewModelScope.launch { settingsRepository.setCostPerKm(value) }
    }

    fun onMinProfitPerKmChange(value: Double) {
        viewModelScope.launch { settingsRepository.setMinProfitPerKm(value) }
    }

    fun onCurrencySymbolChange(symbol: String) {
        viewModelScope.launch { settingsRepository.setCurrencySymbol(symbol) }
    }

    /** Turns a catalog app on or off. */
    fun onSupportedAppToggled(packageName: String, enabled: Boolean) {
        viewModelScope.launch {
            if (enabled) {
                val result = addObservedPackage(packageName)
                _observedApps.update { state -> state.copy(listError = result.toInputError()) }
            } else {
                removeObservedPackage(packageName)
                _observedApps.update { state -> state.copy(listError = null) }
            }
        }
    }

    /** Editing the custom field clears its previous error. */
    fun onCustomPackageTextChange(text: String) {
        _observedApps.update { state -> state.copy(customText = text, customError = null) }
    }

    fun onAddCustomPackage() {
        val input = _observedApps.value.customText
        viewModelScope.launch {
            val result = addObservedPackage(input)
            _observedApps.update { state ->
                when (val error = result.toInputError()) {
                    null -> state.copy(customText = "", customError = null, listError = null)
                    else -> state.copy(customError = error)
                }
            }
        }
    }

    fun onRemoveCustomPackage(packageName: String) {
        viewModelScope.launch { removeObservedPackage(packageName) }
    }

    fun onTurnAllAppsOff() {
        viewModelScope.launch {
            clearObservedPackages()
            _observedApps.update { state -> state.copy(listError = null) }
        }
    }

    /** Maps a use-case outcome to a UI error; adding an app that is already on is not an error. */
    private fun AddObservedPackageResult.toInputError(): PackageInputError? = when (this) {
        AddObservedPackageResult.ADDED -> null
        AddObservedPackageResult.ALREADY_PRESENT -> null
        AddObservedPackageResult.INVALID_FORMAT -> PackageInputError.INVALID_FORMAT
        AddObservedPackageResult.PROTECTED_PACKAGE -> PackageInputError.PROTECTED_PACKAGE
        AddObservedPackageResult.LIMIT_REACHED -> PackageInputError.LIMIT_REACHED
    }
}
