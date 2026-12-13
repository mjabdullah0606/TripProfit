package com.tripprofit.app.data.mapper

import com.tripprofit.app.data.local.db.TripEntity
import com.tripprofit.app.data.local.db.TripSummaryRow
import com.tripprofit.app.domain.model.Trip
import com.tripprofit.app.domain.model.TripSummary
import com.tripprofit.app.domain.model.VehicleType

internal fun TripEntity.toDomain(): Trip = Trip(
    id = id,
    timestampMillis = timestampMillis,
    platformName = platformName,
    vehicleType = VehicleType.fromStorageValue(vehicleType),
    fare = fare,
    distanceKm = distanceKm,
    durationMinutes = durationMinutes,
    estimatedCost = estimatedCost,
)

internal fun Trip.toEntity(): TripEntity = TripEntity(
    id = id,
    timestampMillis = timestampMillis,
    platformName = platformName,
    vehicleType = vehicleType.name,
    fare = fare,
    distanceKm = distanceKm,
    durationMinutes = durationMinutes,
    estimatedCost = estimatedCost,
)

internal fun TripSummaryRow.toDomain(): TripSummary = TripSummary(
    tripCount = tripCount,
    totalFare = totalFare,
    totalCost = totalCost,
    totalDistanceKm = totalDistanceKm,
)
