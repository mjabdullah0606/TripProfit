package com.tripprofit.app.domain.model

/** Screen-space rectangle of a node in pixels. Plain integers keep the domain free of `android.graphics`. */
data class NodeBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
) {
    val width: Int
        get() = right - left

    val height: Int
        get() = bottom - top
}
