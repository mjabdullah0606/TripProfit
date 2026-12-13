package com.tripprofit.app.data.repository

import com.tripprofit.app.domain.model.OverlayDisplayData
import com.tripprofit.app.domain.repository.OverlayDataRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * The overlay's data source while no module publishes values: it always reports
 * [OverlayDisplayData.Empty], so the card shows dashes. A module that owns real values replaces
 * this binding in [com.tripprofit.app.di.OverlayModule]; the overlay itself does not change.
 */
@Singleton
class OverlayDataRepositoryImpl @Inject constructor() : OverlayDataRepository {

    override val displayData: StateFlow<OverlayDisplayData> =
        MutableStateFlow(OverlayDisplayData.Empty).asStateFlow()
}
