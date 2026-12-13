package com.tripprofit.app.di

import com.tripprofit.app.data.repository.AppVisibilityRepositoryImpl
import com.tripprofit.app.data.repository.OverlayDataRepositoryImpl
import com.tripprofit.app.data.repository.OverlaySettingsRepositoryImpl
import com.tripprofit.app.domain.repository.AppVisibilityRepository
import com.tripprofit.app.domain.repository.OverlayController
import com.tripprofit.app.domain.repository.OverlayDataRepository
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import com.tripprofit.app.service.OverlayControllerImpl
import com.tripprofit.app.service.OverlayRunningPublisher
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Bindings for the floating overlay. To feed the card with real values later, bind a different
 * [OverlayDataRepository] here; nothing in the overlay needs to change.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class OverlayModule {

    @Binds
    @Singleton
    abstract fun bindOverlaySettingsRepository(impl: OverlaySettingsRepositoryImpl): OverlaySettingsRepository

    @Binds
    @Singleton
    abstract fun bindOverlayDataRepository(impl: OverlayDataRepositoryImpl): OverlayDataRepository

    @Binds
    @Singleton
    abstract fun bindAppVisibilityRepository(impl: AppVisibilityRepositoryImpl): AppVisibilityRepository

    /** Read side, used by use cases and view models. */
    @Binds
    @Singleton
    abstract fun bindOverlayController(impl: OverlayControllerImpl): OverlayController

    /** Write side, used only by the overlay service. Resolves to the same singleton. */
    @Binds
    @Singleton
    abstract fun bindOverlayRunningPublisher(impl: OverlayControllerImpl): OverlayRunningPublisher
}
