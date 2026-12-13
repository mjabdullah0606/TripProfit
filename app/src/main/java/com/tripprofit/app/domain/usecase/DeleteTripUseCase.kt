package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.repository.TripRepository
import javax.inject.Inject

/**
 * Deletes one trip by id.
 */
class DeleteTripUseCase @Inject constructor(
    private val repository: TripRepository,
) {
    suspend operator fun invoke(tripId: Long) = repository.deleteTrip(tripId)
}
