package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.model.OverlayStartResult
import com.tripprofit.app.domain.repository.OverlayController
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import javax.inject.Inject

/**
 * Turns the overlay on. The "enabled" flag is written first so the service always finds it set,
 * and it is rolled back when the service could not be started.
 */
class StartOverlayUseCase @Inject constructor(
    private val settingsRepository: OverlaySettingsRepository,
    private val controller: OverlayController,
) {
    suspend operator fun invoke(): OverlayStartResult {
        settingsRepository.setEnabled(true)
        val result = controller.start()
        if (result != OverlayStartResult.STARTED) {
            settingsRepository.setEnabled(false)
        }
        return result
    }
}
