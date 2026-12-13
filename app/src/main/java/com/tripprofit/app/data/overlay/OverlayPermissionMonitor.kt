package com.tripprofit.app.data.overlay

import android.app.AppOpsManager
import android.content.Context
import android.provider.Settings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Knows whether TripProfit may draw over other apps and notices the moment the user revokes it.
 * Android sends no broadcast for this permission, so [observe] watches the underlying app-op.
 */
@Singleton
class OverlayPermissionMonitor @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    /** True when "Display over other apps" is currently allowed. */
    fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)

    /**
     * Emits the current state immediately and again whenever the user changes the permission. The
     * system listener is registered when collection starts and removed when it is cancelled.
     */
    fun observe(): Flow<Boolean> = callbackFlow {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val listener = AppOpsManager.OnOpChangedListener { _, _ ->
            trySend(canDrawOverlays())
        }
        appOps.startWatchingMode(AppOpsManager.OPSTR_SYSTEM_ALERT_WINDOW, context.packageName, listener)
        trySend(canDrawOverlays())
        awaitClose { appOps.stopWatchingMode(listener) }
    }.distinctUntilChanged()
}
