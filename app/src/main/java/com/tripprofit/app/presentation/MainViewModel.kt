package com.tripprofit.app.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripprofit.app.core.permission.PermissionHelper
import com.tripprofit.app.core.permission.PermissionState
import com.tripprofit.app.core.util.stateInWhileSubscribed
import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/** Activity-level state: the current permission snapshot and the settings that drive the theme. */
@HiltViewModel
class MainViewModel @Inject constructor(
    private val permissionHelper: PermissionHelper,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val _permissionState = MutableStateFlow(permissionHelper.currentState())
    val permissionState: StateFlow<PermissionState> = _permissionState.asStateFlow()

    /** Null until DataStore has produced its first value, so the UI never flashes a wrong theme. */
    val settings: StateFlow<AppSettings?> = settingsRepository.settings
        .stateInWhileSubscribed<AppSettings?>(viewModelScope, null)

    /** True once Android stopped showing the notification permission dialog. */
    var notificationsPermanentlyDenied: Boolean = false
        private set

    fun refreshPermissions() {
        _permissionState.value = permissionHelper.currentState()
    }

    fun onNotificationPermissionPermanentlyDenied() {
        notificationsPermanentlyDenied = true
    }
}
