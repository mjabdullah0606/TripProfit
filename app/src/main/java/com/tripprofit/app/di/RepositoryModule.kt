package com.tripprofit.app.di

import com.tripprofit.app.data.accessibility.ScreenContentPublisher
import com.tripprofit.app.data.repository.ScreenContentRepositoryImpl
import com.tripprofit.app.data.repository.SettingsRepositoryImpl
import com.tripprofit.app.data.repository.TripRepositoryImpl
import com.tripprofit.app.domain.repository.ScreenContentRepository
import com.tripprofit.app.domain.repository.SettingsRepository
import com.tripprofit.app.domain.repository.TripRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds each domain repository interface to its data-layer implementation.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTripRepository(impl: TripRepositoryImpl): TripRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(impl: SettingsRepositoryImpl): SettingsRepository

    /** Read side, used by use cases and view models. */
    @Binds
    @Singleton
    abstract fun bindScreenContentRepository(impl: ScreenContentRepositoryImpl): ScreenContentRepository

    /** Write side, used only by the accessibility service. Resolves to the same singleton. */
    @Binds
    @Singleton
    abstract fun bindScreenContentPublisher(impl: ScreenContentRepositoryImpl): ScreenContentPublisher
}
