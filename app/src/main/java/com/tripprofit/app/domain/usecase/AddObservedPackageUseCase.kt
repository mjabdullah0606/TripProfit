package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.model.AddObservedPackageResult
import com.tripprofit.app.domain.model.AndroidPackageName
import com.tripprofit.app.domain.model.ObservedPackagePolicy
import com.tripprofit.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Validates a package name typed by the user and adds it to the observed list. */
class AddObservedPackageUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(rawInput: String): AddObservedPackageResult {
        val packageName = rawInput.trim()
        if (!AndroidPackageName.isValid(packageName)) return AddObservedPackageResult.INVALID_FORMAT
        if (ObservedPackagePolicy.isProtected(packageName)) return AddObservedPackageResult.PROTECTED_PACKAGE

        val current = settingsRepository.settings.first().observedPackages
        if (packageName in current) return AddObservedPackageResult.ALREADY_PRESENT
        if (current.size >= ObservedPackagePolicy.MAX_PACKAGES) return AddObservedPackageResult.LIMIT_REACHED

        settingsRepository.setObservedPackages(current + packageName)
        return AddObservedPackageResult.ADDED
    }
}
