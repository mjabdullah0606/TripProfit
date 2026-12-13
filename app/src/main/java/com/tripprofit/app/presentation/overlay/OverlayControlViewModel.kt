package com.tripprofit.app.presentation.overlay

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripprofit.app.core.util.stateInWhileSubscribed
import com.tripprofit.app.domain.model.OverlayStartResult
import com.tripprofit.app.domain.repository.OverlayController
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import com.tripprofit.app.domain.usecase.StartOverlayUseCase
import com.tripprofit.app.domain.usecase.StopOverlayUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Immutable state of the overlay switch on the home screen.
 *
 * @property isEnabled the user wants the overlay on.
 * @property isRunning the overlay window is actually on screen.
 * @property permissionMissing starting failed because "Display over other apps" is not allowed.
 */
@Immutable
data class OverlayControlUiState(
    val isEnabled: Boolean = false,
    val isRunning: Boolean = false,
    val permissionMissing: Boolean = false,
)

/** Turns the floating overlay on and off from the home screen. */
@HiltViewModel
class OverlayControlViewModel @Inject constructor(
    overlaySettingsRepository: OverlaySettingsRepository,
    overlayController: OverlayController,
    private val startOverlay: StartOverlayUseCase,
    private val stopOverlay: StopOverlayUseCase,
) : ViewModel() {

    private val permissionMissing = MutableStateFlow(false)

    val uiState: StateFlow<OverlayControlUiState> = combine(
        overlaySettingsRepository.settings.map { settings -> settings.isEnabled }.distinctUntilChanged(),
        overlayController.isRunning,
        permissionMissing,
    ) { enabled, running, missing ->
        OverlayControlUiState(isEnabled = enabled, isRunning = running, permissionMissing = missing)
    }.stateInWhileSubscribed(viewModelScope, OverlayControlUiState())

    fun onToggle(enable: Boolean) {
        viewModelScope.launch {
            if (enable) {
                permissionMissing.value = startOverlay() == OverlayStartResult.PERMISSION_MISSING
            } else {
                stopOverlay()
            }
        }
    }

    /** Called once the screen has reacted to [OverlayControlUiState.permissionMissing]. */
    fun onPermissionPromptHandled() {
        permissionMissing.value = false
    }
}
