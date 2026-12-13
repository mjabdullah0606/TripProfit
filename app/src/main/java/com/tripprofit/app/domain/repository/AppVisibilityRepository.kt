package com.tripprofit.app.domain.repository

import kotlinx.coroutines.flow.StateFlow

/** Tells whether TripProfit's own screens are currently visible to the user. */
interface AppVisibilityRepository {

    /** True while any TripProfit activity is visible. */
    val isAppInForeground: StateFlow<Boolean>
}
