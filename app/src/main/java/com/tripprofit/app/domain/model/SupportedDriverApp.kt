package com.tripprofit.app.domain.model

/**
 * A ride-hailing driver app TripProfit offers as a one-tap choice.
 *
 * @property packageName Android application id, matched case-sensitively.
 * @property displayName product name shown next to the toggle.
 */
data class SupportedDriverApp(
    val packageName: String,
    val displayName: String,
)
