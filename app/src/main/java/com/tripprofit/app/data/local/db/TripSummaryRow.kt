package com.tripprofit.app.data.local.db

import androidx.room.ColumnInfo

/** Result of the aggregate query in [TripDao.observeSummarySince]. */
data class TripSummaryRow(
    @ColumnInfo(name = "trip_count")
    val tripCount: Int,
    @ColumnInfo(name = "total_fare")
    val totalFare: Double,
    @ColumnInfo(name = "total_cost")
    val totalCost: Double,
    @ColumnInfo(name = "total_distance_km")
    val totalDistanceKm: Double,
)
