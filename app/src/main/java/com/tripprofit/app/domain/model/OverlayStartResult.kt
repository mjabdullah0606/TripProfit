package com.tripprofit.app.domain.model

/** Outcome of asking for the overlay to start. */
enum class OverlayStartResult {
    /** The overlay service was started. */
    STARTED,

    /** The user has not allowed "Display over other apps". */
    PERMISSION_MISSING,

    /** Android refused to start the foreground service, for example because the app is in the background. */
    START_NOT_ALLOWED,
}
