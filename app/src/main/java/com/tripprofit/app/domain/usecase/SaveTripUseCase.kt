package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.model.Trip
import com.tripprofit.app.domain.repository.TripRepository
import javax.inject.Inject

/** Stores a new trip (id 0) or restores a previously deleted one (keeps its id). */
class SaveTripUseCase @Inject constructor(
    private val repository: TripRepository,
) {
    suspend operator fun invoke(trip: Trip): Long = repository.saveTrip(trip)
}
