package com.tripprofit.app.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

/**
 * Room database holding trip history. Schema version 1; schemas are exported for migration tests.
 */
@Database(
    entities = [TripEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class TripProfitDatabase : RoomDatabase() {

    abstract fun tripDao(): TripDao

    companion object {
        const val NAME = "tripprofit.db"
    }
}
