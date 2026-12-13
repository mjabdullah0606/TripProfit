package com.tripprofit.app.domain.model

/**
 * Screen corner where the overlay first appears. The names are physical (left/right) rather than
 * start/end because overlay coordinates are physical screen coordinates in right-to-left layouts too.
 */
enum class OverlayAnchor {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT;

    companion object {
        val DEFAULT: OverlayAnchor = TOP_RIGHT

        /** Restores a stored value, falling back to [DEFAULT] for unknown or missing input. */
        fun fromStorageValue(value: String?): OverlayAnchor =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
