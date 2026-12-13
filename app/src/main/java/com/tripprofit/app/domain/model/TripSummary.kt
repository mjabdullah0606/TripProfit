package com.tripprofit.app.domain.model

/** Aggregated figures for a set of trips. */
data class TripSummary(
    val tripCount: Int,
    val totalFare: Double,
    val totalCost: Double,
    val totalDistanceKm: Double,
) {
    val netProfit: Double
        get() = totalFare - totalCost

    val profitPerKm: Double
        get() = if (totalDistanceKm > 0.0) netProfit / totalDistanceKm else 0.0

    companion object {
        val Empty = TripSummary(
            tripCount = 0,
            totalFare = 0.0,
            totalCost = 0.0,
            totalDistanceKm = 0.0,
        )
    }
}
