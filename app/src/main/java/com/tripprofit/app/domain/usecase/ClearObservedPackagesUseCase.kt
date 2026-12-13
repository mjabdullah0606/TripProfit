package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.repository.SettingsRepository
import javax.inject.Inject

/** Turns every app off by restoring the default list, which is empty. */
class ClearObservedPackagesUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke() {
        settingsRepository.setObservedPackages(AppSettings.DEFAULT_OBSERVED_PACKAGES)
    }
}
