package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.repository.TripRepository
import javax.inject.Inject

/**
 * Deletes the entire trip history.
 */
class ClearTripsUseCase @Inject constructor(
    private val repository: TripRepository,
) {
    suspend operator fun invoke() = repository.clearTrips()
}
