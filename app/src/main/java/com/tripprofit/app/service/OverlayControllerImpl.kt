package com.tripprofit.app.service

import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.core.content.ContextCompat
import com.tripprofit.app.data.overlay.OverlayPermissionMonitor
import com.tripprofit.app.domain.model.OverlayStartResult
import com.tripprofit.app.domain.repository.OverlayController
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Starts and stops [OverlayForegroundService] and keeps the shared running flag. One singleton
 * implements both the read-only [OverlayController] and the service-only [OverlayRunningPublisher].
 * Only the application context is held, so nothing here can leak an activity or the service.
 */
@Singleton
class OverlayControllerImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val permissionMonitor: OverlayPermissionMonitor,
) : OverlayController, OverlayRunningPublisher {

    private val running = MutableStateFlow(false)

    override val isRunning: StateFlow<Boolean> = running.asStateFlow()

    override fun start(): OverlayStartResult {
        if (!permissionMonitor.canDrawOverlays()) return OverlayStartResult.PERMISSION_MISSING
        return try {
            ContextCompat.startForegroundService(context, OverlayForegroundService.startIntent(context))
            OverlayStartResult.STARTED
        } catch (error: IllegalStateException) {
            Log.w(TAG, "Android refused to start the overlay service", error)
            OverlayStartResult.START_NOT_ALLOWED
        } catch (error: SecurityException) {
            Log.w(TAG, "Not allowed to start the overlay service", error)
            OverlayStartResult.START_NOT_ALLOWED
        }
    }

    override fun stop() {
        context.stopService(Intent(context, OverlayForegroundService::class.java))
    }

    override fun setRunning(running: Boolean) {
        this.running.value = running
    }

    private companion object {
        const val TAG = "TripProfitOverlay"
    }
}
