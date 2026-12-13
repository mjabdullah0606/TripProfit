package com.tripprofit.app.service.overlay

import com.tripprofit.app.domain.model.OverlayAnchor
import com.tripprofit.app.domain.model.OverlayPosition

/** The part of the screen the overlay may occupy: the display minus the system bars, in pixels. */
internal data class ScreenArea(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

/** Pure position arithmetic for the overlay window, free of Android types so it is easy to reason about. */
internal object OverlayPlacement {

    /** Moves [position] the shortest way that keeps a [width] x [height] window inside [area]. */
    fun clamp(position: OverlayPosition, width: Int, height: Int, area: ScreenArea): OverlayPosition {
        val maxX = maxOf(area.left, area.right - width)
        val maxY = maxOf(area.top, area.bottom - height)
        return OverlayPosition(
            x = position.x.coerceIn(area.left, maxX),
            y = position.y.coerceIn(area.top, maxY),
        )
    }

    /** Position of a [width] x [height] window sitting [margin] pixels inside the chosen corner. */
    fun anchored(
        anchor: OverlayAnchor,
        width: Int,
        height: Int,
        area: ScreenArea,
        margin: Int,
    ): OverlayPosition {
        val x = when (anchor) {
            OverlayAnchor.TOP_LEFT, OverlayAnchor.BOTTOM_LEFT -> area.left + margin
            OverlayAnchor.TOP_RIGHT, OverlayAnchor.BOTTOM_RIGHT -> area.right - width - margin
        }
        val y = when (anchor) {
            OverlayAnchor.TOP_LEFT, OverlayAnchor.TOP_RIGHT -> area.top + margin
            OverlayAnchor.BOTTOM_LEFT, OverlayAnchor.BOTTOM_RIGHT -> area.bottom - height - margin
        }
        return clamp(OverlayPosition(x, y), width, height, area)
    }
}
