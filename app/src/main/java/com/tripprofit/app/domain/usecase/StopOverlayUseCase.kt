package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.repository.OverlayController
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import javax.inject.Inject

/**
 * Turns the overlay off. The "enabled" flag is cleared before the service is stopped, so a system
 * restart of the service cannot bring the overlay back.
 */
class StopOverlayUseCase @Inject constructor(
    private val settingsRepository: OverlaySettingsRepository,
    private val controller: OverlayController,
) {
    suspend operator fun invoke() {
        settingsRepository.setEnabled(false)
        controller.stop()
    }
}
