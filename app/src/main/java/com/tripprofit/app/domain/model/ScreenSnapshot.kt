package com.tripprofit.app.domain.model

/**
 * A point-in-time copy of the visible UI tree of one observed app.
 *
 * @property packageName package of the app the tree belongs to.
 * @property eventType the accessibility event that caused this read.
 * @property capturedAtMillis wall-clock time of the read; use it to judge how fresh the data is.
 * @property isTruncated true when the tree hit the node or depth limit and is incomplete.
 * @property root the top of the visible tree.
 */
data class ScreenSnapshot(
    val packageName: String,
    val eventType: ScreenEventType,
    val capturedAtMillis: Long,
    val isTruncated: Boolean,
    val root: ScreenNode,
) {
    /** Total number of nodes in the snapshot. */
    val nodeCount: Int
        get() = root.nodeCount
}
