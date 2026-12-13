package com.tripprofit.app.domain.model

/**
 * One visible element of another app's screen, copied out of the accessibility tree as an
 * immutable value.
 *
 * Text is never populated for password or editable fields, so anything a user types never leaves
 * the accessibility service. [isClickable] is descriptive only; TripProfit never performs clicks.
 */
data class ScreenNode(
    val className: String?,
    val viewId: String?,
    val text: String?,
    val contentDescription: String?,
    val hintText: String?,
    val bounds: NodeBounds,
    val isClickable: Boolean,
    val isEnabled: Boolean,
    val isEditable: Boolean,
    val isPassword: Boolean,
    val children: List<ScreenNode>,
) {
    /** Number of nodes in this subtree, including this node. */
    val nodeCount: Int
        get() = 1 + children.sumOf { child -> child.nodeCount }
}
