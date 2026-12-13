package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Removes an app from the observed list; the accessibility service stops reading it immediately. */
class RemoveObservedPackageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(packageName: String) {
        val current = settingsRepository.settings.first().observedPackages
        settingsRepository.setObservedPackages(current - packageName)
    }
}
