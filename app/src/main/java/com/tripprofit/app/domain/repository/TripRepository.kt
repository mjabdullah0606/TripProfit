package com.tripprofit.app.domain.repository

import com.tripprofit.app.domain.model.Trip
import com.tripprofit.app.domain.model.TripSummary
import kotlinx.coroutines.flow.Flow

/**
 * Domain contract for storing and querying trips.
 */
interface TripRepository {

    /** All trips, newest first. */
    fun observeTrips(): Flow<List<Trip>>

    /** Totals for every trip recorded at or after [sinceMillis]. */
    fun observeSummarySince(sinceMillis: Long): Flow<TripSummary>

    /** Inserts the trip, or replaces the stored trip with the same id. Returns the row id. */
    suspend fun saveTrip(trip: Trip): Long

    suspend fun deleteTrip(tripId: Long)

    suspend fun clearTrips()
}
