package com.tripprofit.app.service

/**
 * Write side of the overlay's running state. Only [OverlayForegroundService] uses it; everything
 * else observes [com.tripprofit.app.domain.repository.OverlayController.isRunning].
 */
interface OverlayRunningPublisher {

    /** Records whether the overlay window is currently attached. */
    fun setRunning(running: Boolean)
}
