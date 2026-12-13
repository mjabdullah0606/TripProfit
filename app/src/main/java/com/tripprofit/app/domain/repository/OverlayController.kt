package com.tripprofit.app.domain.repository

import com.tripprofit.app.domain.model.OverlayStartResult
import kotlinx.coroutines.flow.StateFlow

/** Starts and stops the overlay service and reports whether its window is currently on screen. */
interface OverlayController {

    /** True while the overlay window is attached. Resets to false when the process restarts. */
    val isRunning: StateFlow<Boolean>

    /** Asks Android to start the overlay service. Safe to call when it is already running. */
    fun start(): OverlayStartResult

    /** Stops the overlay service. Safe to call when it is not running. */
    fun stop()
}
