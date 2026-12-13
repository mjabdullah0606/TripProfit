package com.tripprofit.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

/**
 * Room access to the `trips` table. Reads are exposed as [kotlinx.coroutines.flow.Flow] so the UI
 * updates automatically when rows change.
 */
@Dao
interface TripDao {

    @Query("SELECT * FROM trips ORDER BY timestamp_millis DESC")
    fun observeAll(): Flow<List<TripEntity>>

    @Query(
        """
        SELECT COUNT(*) AS trip_count,
               COALESCE(SUM(fare), 0.0) AS total_fare,
               COALESCE(SUM(estimated_cost), 0.0) AS total_cost,
               COALESCE(SUM(distance_km), 0.0) AS total_distance_km
        FROM trips
        WHERE timestamp_millis >= :sinceMillis
        """,
    )
    fun observeSummarySince(sinceMillis: Long): Flow<TripSummaryRow>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(trip: TripEntity): Long

    @Query("DELETE FROM trips WHERE id = :tripId")
    suspend fun deleteById(tripId: Long)

    @Query("DELETE FROM trips")
    suspend fun deleteAll()
}
