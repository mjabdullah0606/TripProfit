package com.tripprofit.app.domain.model

/** A single ride-hailing trip with its fare and the estimated cost of driving it. */
data class Trip(
    val id: Long = 0L,
    val timestampMillis: Long,
    val platformName: String,
    val vehicleType: VehicleType,
    val fare: Double,
    val distanceKm: Double,
    val durationMinutes: Int,
    val estimatedCost: Double,
) {
    val netProfit: Double
        get() = fare - estimatedCost

    val profitPerKm: Double
        get() = if (distanceKm > 0.0) netProfit / distanceKm else 0.0
}
