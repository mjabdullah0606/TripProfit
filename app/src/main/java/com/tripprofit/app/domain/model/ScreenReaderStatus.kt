package com.tripprofit.app.domain.model

/**
 * Content-free summary of the screen reader for display in the UI: it carries counts and the
 * source package, never text from the observed screen.
 *
 * @property observedAppCount how many apps the user has turned on and the policy accepts.
 */
data class ScreenReaderStatus(
    val connection: ServiceConnectionState = ServiceConnectionState.DISCONNECTED,
    val observedAppCount: Int = 0,
    val lastObservedPackage: String? = null,
    val lastNodeCount: Int = 0,
    val lastUpdatedMillis: Long? = null,
)
