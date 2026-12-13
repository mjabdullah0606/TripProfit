package com.tripprofit.app.data.accessibility

import android.graphics.Rect
import android.view.accessibility.AccessibilityNodeInfo
import com.tripprofit.app.domain.model.NodeBounds
import com.tripprofit.app.domain.model.ScreenEventType
import com.tripprofit.app.domain.model.ScreenNode
import com.tripprofit.app.domain.model.ScreenSnapshot
import javax.inject.Inject

/**
 * Copies a live [AccessibilityNodeInfo] tree into an immutable [ScreenSnapshot].
 *
 * It only reads. Safety rules applied while copying:
 * - invisible nodes and their subtrees are skipped, so the snapshot is what is on screen;
 * - nodes that do not belong to the expected package are skipped;
 * - text of password and editable fields is never copied;
 * - the read is bounded in depth, node count, text length and time, and the snapshot is marked
 *   truncated when a bound is hit;
 * - the read stops and returns null as soon as the caller reports cancellation, so a stuck read
 *   does not outlive the service.
 *
 * The caller owns the root node passed to [read] and must recycle it. Child nodes are recycled here.
 */
class AccessibilityTreeReader @Inject constructor() {

    /**
     * Reads the visible tree under [root].
     *
     * @param packageName package the tree must belong to; nodes of any other package are dropped.
     * @param shouldContinue polled while reading; return false to abandon the read.
     * @return the snapshot, or null when the root is not visible, belongs to another package or
     *   the read was abandoned.
     */
    fun read(
        root: AccessibilityNodeInfo,
        packageName: String,
        eventType: ScreenEventType,
        capturedAtMillis: Long,
        shouldContinue: () -> Boolean = ALWAYS_CONTINUE,
    ): ScreenSnapshot? {
        val state = ReadState(
            packageName = packageName,
            shouldContinue = shouldContinue,
            deadlineNanos = System.nanoTime() + MAX_READ_NANOS,
        )
        val rootNode = readNode(node = root, depth = 0, state = state)
        if (state.aborted || rootNode == null) return null
        return ScreenSnapshot(
            packageName = packageName,
            eventType = eventType,
            capturedAtMillis = capturedAtMillis,
            isTruncated = state.truncated,
            root = rootNode,
        )
    }

    private fun readNode(node: AccessibilityNodeInfo, depth: Int, state: ReadState): ScreenNode? {
        if (state.shouldStop()) return null
        if (!node.isVisibleToUser) return null
        if (node.packageName?.toString() != state.packageName) return null
        if (state.nodesRead >= MAX_NODES) {
            state.truncated = true
            return null
        }
        state.nodesRead += 1

        val children = readChildren(node = node, depth = depth, state = state)
        node.getBoundsInScreen(state.rect)
        val isPassword = node.isPassword
        val isEditable = node.isEditable

        return ScreenNode(
            className = node.className?.toString(),
            viewId = node.viewIdResourceName,
            text = if (isPassword || isEditable) null else node.text.toBoundedString(),
            contentDescription = if (isPassword) null else node.contentDescription.toBoundedString(),
            hintText = node.hintText.toBoundedString(),
            bounds = NodeBounds(
                left = state.rect.left,
                top = state.rect.top,
                right = state.rect.right,
                bottom = state.rect.bottom,
            ),
            isClickable = node.isClickable,
            isEnabled = node.isEnabled,
            isEditable = isEditable,
            isPassword = isPassword,
            children = children,
        )
    }

    private fun readChildren(
        node: AccessibilityNodeInfo,
        depth: Int,
        state: ReadState,
    ): List<ScreenNode> {
        val childCount = node.childCount
        if (childCount == 0) return emptyList()
        if (depth >= MAX_DEPTH) {
            state.truncated = true
            return emptyList()
        }

        val children = ArrayList<ScreenNode>(minOf(childCount, MAX_INITIAL_CAPACITY))
        for (index in 0 until childCount) {
            if (state.shouldStop()) break
            if (state.nodesRead >= MAX_NODES) {
                state.truncated = true
                break
            }
            val child = node.getChild(index) ?: continue
            try {
                readNode(node = child, depth = depth + 1, state = state)?.let { children.add(it) }
            } finally {
                child.recycleCompat()
            }
        }
        return children
    }

    private fun CharSequence?.toBoundedString(): String? =
        this?.toString()?.take(MAX_TEXT_LENGTH)?.takeIf { it.isNotBlank() }

    /** Mutable bookkeeping for one read; never escapes this class. */
    private class ReadState(
        val packageName: String,
        private val shouldContinue: () -> Boolean,
        private val deadlineNanos: Long,
    ) {
        /** Reused for every node; its values are copied out immediately. */
        val rect = Rect()
        var nodesRead: Int = 0
        var truncated: Boolean = false
        var aborted: Boolean = false
        private var stopped: Boolean = false

        /** True once the read was cancelled or ran out of time. */
        fun shouldStop(): Boolean {
            if (stopped) return true
            if (!shouldContinue()) {
                aborted = true
                stopped = true
            } else if (System.nanoTime() >= deadlineNanos) {
                truncated = true
                stopped = true
            }
            return stopped
        }
    }

    private companion object {
        const val MAX_NODES = 2_000
        const val MAX_DEPTH = 60
        const val MAX_TEXT_LENGTH = 500
        const val MAX_INITIAL_CAPACITY = 32
        const val MAX_READ_NANOS = 1_500_000_000L
        val ALWAYS_CONTINUE: () -> Boolean = { true }
    }
}
