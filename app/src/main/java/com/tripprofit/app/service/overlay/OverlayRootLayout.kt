package com.tripprofit.app.service.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.view.MotionEvent
import android.view.ViewConfiguration
import android.widget.FrameLayout
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Root view of the overlay window. It turns a finger drag into window movement while leaving taps
 * to the Compose controls inside it: a gesture only becomes a drag once it moves past the touch
 * slop, and from then on the children receive a cancel.
 *
 * Movement is measured in raw screen coordinates from the first touch. That is essential because
 * the window itself moves under the finger; view-relative coordinates would make the drag jitter
 * and crawl at half speed. It never touches anything outside its own window.
 */
internal class OverlayRootLayout(context: Context) : FrameLayout(context) {

    /** Receives drag progress. */
    interface DragListener {
        fun onDragStart()

        /** Total movement since the touch went down, in pixels. */
        fun onDrag(deltaX: Int, deltaY: Int)

        fun onDragEnd()
    }

    var dragListener: DragListener? = null

    /** When false the overlay is locked: touches reach the controls but never start a drag. */
    var isDragEnabled: Boolean = true

    private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
    private var downRawX = 0f
    private var downRawY = 0f
    private var isDragging = false

    override fun onInterceptTouchEvent(event: MotionEvent): Boolean {
        if (!isDragEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                rememberDown(event)
                isDragging = false
            }
            MotionEvent.ACTION_MOVE -> if (!isDragging && movedBeyondSlop(event)) {
                startDrag()
                return true
            }
        }
        return isDragging
    }

    // The layout never reacts to clicks itself, so there is nothing for performClick() to do.
    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isDragEnabled) return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                rememberDown(event)
                isDragging = false
            }
            MotionEvent.ACTION_MOVE -> {
                if (!isDragging && movedBeyondSlop(event)) startDrag()
                if (isDragging) {
                    dragListener?.onDrag(
                        deltaX = (event.rawX - downRawX).roundToInt(),
                        deltaY = (event.rawY - downRawY).roundToInt(),
                    )
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> finishDrag()
        }
        return true
    }

    override fun onDetachedFromWindow() {
        finishDrag()
        super.onDetachedFromWindow()
    }

    private fun rememberDown(event: MotionEvent) {
        downRawX = event.rawX
        downRawY = event.rawY
    }

    private fun movedBeyondSlop(event: MotionEvent): Boolean =
        abs(event.rawX - downRawX) > touchSlop || abs(event.rawY - downRawY) > touchSlop

    private fun startDrag() {
        isDragging = true
        dragListener?.onDragStart()
    }

    private fun finishDrag() {
        if (!isDragging) return
        isDragging = false
        dragListener?.onDragEnd()
    }
}
