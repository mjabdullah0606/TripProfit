package com.tripprofit.app.service

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.content.res.Configuration
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import com.tripprofit.app.data.overlay.OverlayPermissionMonitor
import com.tripprofit.app.domain.repository.OverlaySettingsRepository
import com.tripprofit.app.presentation.overlay.OverlayViewModel
import com.tripprofit.app.presentation.overlay.OverlayViewModelFactory
import com.tripprofit.app.service.overlay.OverlayNotification
import com.tripprofit.app.service.overlay.OverlayWindow
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service that owns the floating overlay window. It runs independently of every
 * activity and of the accessibility service: it never references the accessibility module, and
 * the accessibility service never references it.
 *
 * Lifecycle rules:
 * - It starts in the foreground immediately, as Android requires, and refuses to run if the
 *   system will not allow that.
 * - Starting it while it already runs does nothing, so there is never a second window.
 * - If the system restarts it after killing the process, the intent is null and the saved
 *   "enabled" setting decides whether the overlay comes back.
 * - Revoking "Display over other apps" removes the window, clears the setting and stops the service.
 * - Everything it creates (coroutines, view model store, window) is released in [onDestroy].
 */
@AndroidEntryPoint
class OverlayForegroundService : Service() {

    @Inject
    lateinit var viewModelFactory: OverlayViewModelFactory

    @Inject
    lateinit var permissionMonitor: OverlayPermissionMonitor

    @Inject
    lateinit var runningPublisher: OverlayRunningPublisher

    @Inject
    lateinit var overlaySettings: OverlaySettingsRepository

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var overlayJob: Job? = null
    private var window: OverlayWindow? = null
    private var viewModelStore: ViewModelStore? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!enterForeground()) {
            stopSelf()
            return START_NOT_STICKY
        }
        if (overlayJob?.isActive != true) {
            val explicitStart = intent?.action == ACTION_START
            overlayJob = serviceScope.launch { runOverlay(explicitStart) }
        }
        return START_STICKY
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        window?.onConfigurationChanged()
    }

    override fun onDestroy() {
        serviceScope.cancel()
        window?.release()
        window = null
        viewModelStore?.clear()
        viewModelStore = null
        runningPublisher.setRunning(false)
        super.onDestroy()
    }

    /** Promotes the service to the foreground. Returns false when Android does not allow it. */
    private fun enterForeground(): Boolean {
        val notification = OverlayNotification.build(this)
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    OverlayNotification.NOTIFICATION_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
                )
            } else {
                startForeground(OverlayNotification.NOTIFICATION_ID, notification)
            }
            true
        } catch (error: IllegalStateException) {
            Log.w(TAG, "Android does not allow the overlay service to run in the foreground", error)
            false
        } catch (error: SecurityException) {
            Log.w(TAG, "Missing permission for the overlay foreground service", error)
            false
        }
    }

    /**
     * Shows the overlay and keeps it in sync until the service is destroyed. An explicit start
     * from the app always shows it; a restart by the system (null intent) first checks that the
     * user still wants it.
     */
    private suspend fun runOverlay(explicitStart: Boolean) {
        if (!explicitStart && !overlaySettings.settings.first().isEnabled) {
            stopSelf()
            return
        }
        if (!permissionMonitor.canDrawOverlays()) {
            giveUp()
            return
        }

        val store = ViewModelStore()
        viewModelStore = store
        val viewModel = ViewModelProvider(store, viewModelFactory)[OverlayViewModel::class.java]
        viewModel.uiState.filterNotNull().first()

        val overlayWindow = OverlayWindow(context = this, viewModel = viewModel)
        window = overlayWindow
        try {
            overlayWindow.attach()
        } catch (error: RuntimeException) {
            Log.w(TAG, "Could not add the overlay window", error)
            giveUp()
            return
        }
        runningPublisher.setRunning(true)

        coroutineScope {
            launch {
                permissionMonitor.observe().first { granted -> !granted }
                giveUp()
            }
            viewModel.uiState.filterNotNull().collect { state -> overlayWindow.update(state) }
        }
    }

    /** Turns the overlay off for good: clears the saved "enabled" flag, then stops the service. */
    private suspend fun giveUp() {
        overlaySettings.setEnabled(false)
        stopSelf()
    }

    companion object {
        private const val TAG = "TripProfitOverlay"
        private const val ACTION_START = "com.tripprofit.app.action.START_OVERLAY"

        /** Intent that starts the overlay; the service treats it as an explicit user request. */
        fun startIntent(context: Context): Intent =
            Intent(context, OverlayForegroundService::class.java).setAction(ACTION_START)
    }
}
