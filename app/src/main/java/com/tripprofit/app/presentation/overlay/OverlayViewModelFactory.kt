package com.tripprofit.app.presentation.overlay

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.tripprofit.app.domain.repository.AppVisibilityRepository
import com.tripprofit.app.domain.repository.OverlayDataRepository
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import com.tripprofit.app.domain.repository.SettingsRepository
import com.tripprofit.app.domain.usecase.StopOverlayUseCase
import javax.inject.Inject

/**
 * Creates [OverlayViewModel] with its dependencies. Hilt injects this factory into the overlay
 * service by constructor injection, which keeps all wiring in Hilt without needing an activity.
 */
class OverlayViewModelFactory @Inject constructor(
    private val overlaySettingsRepository: OverlaySettingsRepository,
    private val settingsRepository: SettingsRepository,
    private val overlayDataRepository: OverlayDataRepository,
    private val appVisibilityRepository: AppVisibilityRepository,
    private val stopOverlay: StopOverlayUseCase,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(OverlayViewModel::class.java)) {
            "Unsupported view model class: ${modelClass.name}"
        }
        val viewModel = OverlayViewModel(
            overlaySettingsRepository = overlaySettingsRepository,
            settingsRepository = settingsRepository,
            overlayDataRepository = overlayDataRepository,
            appVisibilityRepository = appVisibilityRepository,
            stopOverlay = stopOverlay,
        )
        @Suppress("UNCHECKED_CAST")
        return viewModel as T
    }
}
