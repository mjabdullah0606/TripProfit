package com.tripprofit.app.data.local.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Room row for one trip. Kept separate from the domain [com.tripprofit.app.domain.model.Trip]
 * so the storage schema can evolve independently of business rules.
 */
@Entity(
    tableName = "trips",
    indices = [Index(value = ["timestamp_millis"])],
)
data class TripEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    @ColumnInfo(name = "timestamp_millis")
    val timestampMillis: Long,
    @ColumnInfo(name = "platform_name")
    val platformName: String,
    @ColumnInfo(name = "vehicle_type")
    val vehicleType: String,
    @ColumnInfo(name = "fare")
    val fare: Double,
    @ColumnInfo(name = "distance_km")
    val distanceKm: Double,
    @ColumnInfo(name = "duration_minutes")
    val durationMinutes: Int,
    @ColumnInfo(name = "estimated_cost")
    val estimatedCost: Double,
)
