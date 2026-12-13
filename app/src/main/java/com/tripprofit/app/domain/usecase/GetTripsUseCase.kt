package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.model.Trip
import com.tripprofit.app.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes the full trip history, newest first.
 */
class GetTripsUseCase @Inject constructor(
    private val repository: TripRepository,
) {
    operator fun invoke(): Flow<List<Trip>> = repository.observeTrips()
}
