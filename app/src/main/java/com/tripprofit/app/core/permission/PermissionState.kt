package com.tripprofit.app.core.permission

/** Snapshot of every permission TripProfit depends on. */
data class PermissionState(
    val overlayGranted: Boolean = false,
    val accessibilityEnabled: Boolean = false,
    val notificationsGranted: Boolean = false,
) {
    val allGranted: Boolean
        get() = overlayGranted && accessibilityEnabled && notificationsGranted
}
