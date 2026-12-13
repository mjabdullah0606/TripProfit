package com.tripprofit.app.data.repository

import com.tripprofit.app.data.local.db.TripDao
import com.tripprofit.app.data.mapper.toDomain
import com.tripprofit.app.data.mapper.toEntity
import com.tripprofit.app.domain.model.Trip
import com.tripprofit.app.domain.model.TripSummary
import com.tripprofit.app.domain.repository.TripRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Room-backed [TripRepository]. Maps storage entities to domain models at this boundary.
 */
@Singleton
class TripRepositoryImpl @Inject constructor(
    private val tripDao: TripDao,
) : TripRepository {

    override fun observeTrips(): Flow<List<Trip>> =
        tripDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeSummarySince(sinceMillis: Long): Flow<TripSummary> =
        tripDao.observeSummarySince(sinceMillis).map { it.toDomain() }

    override suspend fun saveTrip(trip: Trip): Long = tripDao.insert(trip.toEntity())

    override suspend fun deleteTrip(tripId: Long) = tripDao.deleteById(tripId)

    override suspend fun clearTrips() = tripDao.deleteAll()
}
