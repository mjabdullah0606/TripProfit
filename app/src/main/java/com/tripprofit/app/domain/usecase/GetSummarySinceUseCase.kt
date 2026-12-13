package com.tripprofit.app.domain.usecase

import com.tripprofit.app.domain.model.TripSummary
import com.tripprofit.app.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/**
 * Observes aggregated totals for trips recorded since a given moment.
 */
class GetSummarySinceUseCase @Inject constructor(
    private val repository: TripRepository,
) {
    operator fun invoke(sinceMillis: Long): Flow<TripSummary> =
        repository.observeSummarySince(sinceMillis)
}
