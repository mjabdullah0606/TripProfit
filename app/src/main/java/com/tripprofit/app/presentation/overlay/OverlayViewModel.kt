package com.tripprofit.app.presentation.overlay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripprofit.app.core.util.stateInWhileSubscribed
import com.tripprofit.app.domain.model.OverlayPosition
import com.tripprofit.app.domain.model.ThemeMode
import com.tripprofit.app.domain.repository.AppVisibilityRepository
import com.tripprofit.app.domain.repository.OverlayDataRepository
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import com.tripprofit.app.domain.repository.SettingsRepository
import com.tripprofit.app.domain.usecase.StopOverlayUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * View model of the floating overlay. It is not a Hilt view model because no activity or fragment
 * hosts the overlay; [OverlayViewModelFactory] builds it with Hilt-provided dependencies and the
 * overlay service owns its [androidx.lifecycle.ViewModelStore], so clearing the store cancels
 * every coroutine started here.
 *
 * It only observes: display values come from [OverlayDataRepository], which it cannot write to.
 */
class OverlayViewModel(
    private val overlaySettingsRepository: OverlaySettingsRepository,
    settingsRepository: SettingsRepository,
    overlayDataRepository: OverlayDataRepository,
    appVisibilityRepository: AppVisibilityRepository,
    private val stopOverlay: StopOverlayUseCase,
) : ViewModel() {

    private val isExpanded = MutableStateFlow(true)

    /** Null until the stored settings have loaded, so the overlay never flashes wrong defaults. */
    val uiState: StateFlow<OverlayUiState?> = combine(
        overlaySettingsRepository.settings,
        settingsRepository.settings
            .map { settings -> ThemeChoice(settings.themeMode, settings.useDynamicColor) }
            .distinctUntilChanged(),
        overlayDataRepository.displayData,
        appVisibilityRepository.isAppInForeground,
        isExpanded,
    ) { overlay, theme, data, appInForeground, expanded ->
        OverlayUiState(
            data = data,
            isExpanded = expanded,
            isLocked = overlay.isPositionLocked,
            isVisible = overlay.isAlwaysOnTop || !appInForeground,
            sizeScale = overlay.sizeScale,
            transparency = overlay.transparency,
            anchor = overlay.anchor,
            rememberPosition = overlay.rememberPosition,
            savedPosition = overlay.savedPosition,
            themeMode = theme.mode,
            useDynamicColor = theme.dynamicColor,
        )
    }.stateInWhileSubscribed<OverlayUiState?>(viewModelScope, null)

    fun onToggleExpanded() {
        isExpanded.update { expanded -> !expanded }
    }

    fun onToggleLock() {
        val current = uiState.value ?: return
        viewModelScope.launch { overlaySettingsRepository.setPositionLocked(!current.isLocked) }
    }

    /** Turns the overlay off: clears the "enabled" flag, then stops the service. */
    fun onClose() {
        viewModelScope.launch { stopOverlay() }
    }

    /** Called when a drag ends. The position is saved only when "remember position" is on. */
    fun onPositionCommitted(position: OverlayPosition) {
        val current = uiState.value ?: return
        if (!current.rememberPosition) return
        viewModelScope.launch { overlaySettingsRepository.savePosition(position) }
    }

    private data class ThemeChoice(
        val mode: ThemeMode,
        val dynamicColor: Boolean,
    )
}
