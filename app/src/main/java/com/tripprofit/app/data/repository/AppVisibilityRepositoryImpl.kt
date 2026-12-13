package com.tripprofit.app.data.repository

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import com.tripprofit.app.domain.repository.AppVisibilityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reports whether any TripProfit activity is visible, using the process-wide lifecycle. The
 * observer is registered on the main thread, lives as long as the process, and holds nothing but a
 * flow, so it cannot leak a context. In a process that was restarted for the overlay alone, no
 * activity has started, so the value is false.
 */
@Singleton
class AppVisibilityRepositoryImpl @Inject constructor() : AppVisibilityRepository {

    private val foreground = MutableStateFlow(false)

    override val isAppInForeground: StateFlow<Boolean> = foreground.asStateFlow()

    init {
        Handler(Looper.getMainLooper()).post {
            ProcessLifecycleOwner.get().lifecycle.addObserver(
                LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_START -> foreground.value = true
                        Lifecycle.Event.ON_STOP -> foreground.value = false
                        else -> Unit
                    }
                },
            )
        }
    }
}
