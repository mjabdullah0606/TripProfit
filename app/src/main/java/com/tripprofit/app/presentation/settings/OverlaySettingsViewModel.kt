package com.tripprofit.app.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripprofit.app.core.util.stateInWhileSubscribed
import com.tripprofit.app.domain.model.OverlayAnchor
import com.tripprofit.app.domain.model.OverlaySettings
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Exposes the floating overlay's preferences and writes every change straight back. A running
 * overlay observes the same repository, so each change shows up on it immediately.
 */
@HiltViewModel
class OverlaySettingsViewModel @Inject constructor(
    private val repository: OverlaySettingsRepository,
) : ViewModel() {

    val settings: StateFlow<OverlaySettings> = repository.settings
        .stateInWhileSubscribed(viewModelScope, OverlaySettings())

    fun onSizeScaleChange(scale: Float) {
        viewModelScope.launch { repository.setSizeScale(scale) }
    }

    fun onTransparencyChange(transparency: Float) {
        viewModelScope.launch { repository.setTransparency(transparency) }
    }

    fun onAnchorSelected(anchor: OverlayAnchor) {
        viewModelScope.launch { repository.setAnchor(anchor) }
    }

    fun onResetPosition() {
        viewModelScope.launch { repository.resetPosition() }
    }

    fun onAlwaysOnTopChange(enabled: Boolean) {
        viewModelScope.launch { repository.setAlwaysOnTop(enabled) }
    }

    fun onPositionLockedChange(locked: Boolean) {
        viewModelScope.launch { repository.setPositionLocked(locked) }
    }

    fun onRememberPositionChange(enabled: Boolean) {
        viewModelScope.launch { repository.setRememberPosition(enabled) }
    }
}
