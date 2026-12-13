package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.model.ObservedPackagePolicy
import com.tripprofit.app.domain.model.ScreenReaderStatus
import com.tripprofit.app.domain.repository.ScreenContentRepository
import com.tripprofit.app.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Observes a content-free summary of the screen reader: connection, selected apps and last read. */
class ObserveScreenReaderStatusUseCase @Inject constructor(
    private val screenContentRepository: ScreenContentRepository,
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<ScreenReaderStatus> = combine(
        screenContentRepository.connectionState,
        screenContentRepository.latestSnapshot,
        settingsRepository.settings,
    ) { connection, snapshot, settings ->
        ScreenReaderStatus(
            connection = connection,
            observedAppCount = ObservedPackagePolicy
                .effectivePackages(settings.observedPackages, ownPackage = "")
                .size,
            lastObservedPackage = snapshot?.packageName,
            lastNodeCount = snapshot?.nodeCount ?: 0,
            lastUpdatedMillis = snapshot?.capturedAtMillis,
        )
    }
}
