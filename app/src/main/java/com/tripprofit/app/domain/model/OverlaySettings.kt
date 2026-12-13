package com.tripprofit.app.domain.model

/**
 * User preferences for the floating overlay, persisted in DataStore.
 *
 * @property isEnabled whether the user wants the overlay running; survives service and process restarts.
 * @property sizeScale multiplier applied to the whole card, within [MIN_SIZE_SCALE]..[MAX_SIZE_SCALE].
 * @property transparency 0 is fully opaque; at most [MAX_TRANSPARENCY] so the card stays readable.
 * @property anchor corner the overlay snaps to when it has no remembered position.
 * @property isAlwaysOnTop when false the overlay hides while TripProfit itself is open.
 * @property isPositionLocked when true the overlay cannot be dragged.
 * @property rememberPosition whether the position after a drag is saved and restored.
 * @property savedPosition last saved position, or null when none is stored.
 */
data class OverlaySettings(
    val isEnabled: Boolean = false,
    val sizeScale: Float = DEFAULT_SIZE_SCALE,
    val transparency: Float = DEFAULT_TRANSPARENCY,
    val anchor: OverlayAnchor = OverlayAnchor.DEFAULT,
    val isAlwaysOnTop: Boolean = true,
    val isPositionLocked: Boolean = false,
    val rememberPosition: Boolean = true,
    val savedPosition: OverlayPosition? = null,
) {
    companion object {
        const val MIN_SIZE_SCALE = 0.8f
        const val MAX_SIZE_SCALE = 1.4f
        const val DEFAULT_SIZE_SCALE = 1.0f
        const val MAX_TRANSPARENCY = 0.7f
        const val DEFAULT_TRANSPARENCY = 0.15f
    }
}
