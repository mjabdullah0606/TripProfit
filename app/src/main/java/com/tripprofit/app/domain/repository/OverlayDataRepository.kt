package com.tripprofit.app.domain.repository

import com.tripprofit.app.domain.model.OverlayDisplayData
import kotlinx.coroutines.flow.StateFlow

/**
 * Read-only source of the values shown on the overlay card. The overlay only observes this; it has
 * no way to write to it and no dependency on the module that fills it.
 */
interface OverlayDataRepository {

    /** The latest values to display. */
    val displayData: StateFlow<OverlayDisplayData>
}
