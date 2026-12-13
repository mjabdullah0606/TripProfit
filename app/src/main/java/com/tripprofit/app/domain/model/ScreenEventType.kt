package com.tripprofit.app.domain.model

/** The accessibility event kinds that trigger a screen read. */
enum class ScreenEventType {
    /** A window appeared, such as a new screen or dialog. */
    WINDOW_STATE_CHANGED,

    /** Content inside the current window changed. */
    WINDOW_CONTENT_CHANGED,
}
