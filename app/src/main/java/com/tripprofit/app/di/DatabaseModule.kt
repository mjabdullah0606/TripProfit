package com.tripprofit.app.di

import android.content.Context
import androidx.room.Room
import com.tripprofit.app.data.local.db.TripDao
import com.tripprofit.app.data.local.db.TripProfitDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Provides the Room database and its DAOs.
 */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): TripProfitDatabase =
        Room.databaseBuilder(
            context,
            TripProfitDatabase::class.java,
            TripProfitDatabase.NAME,
        ).build()

    @Provides
    fun provideTripDao(database: TripProfitDatabase): TripDao = database.tripDao()
}
