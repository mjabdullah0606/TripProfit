package com.tripprofit.app.service.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.util.DisplayMetrics
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.tripprofit.app.domain.model.OverlayAnchor
import com.tripprofit.app.domain.model.OverlayPosition
import com.tripprofit.app.presentation.overlay.OverlayRoot
import com.tripprofit.app.presentation.overlay.OverlayUiState
import com.tripprofit.app.presentation.overlay.OverlayViewModel
import kotlin.math.roundToInt

/**
 * Owns the overlay's [WindowManager] window: a `TYPE_APPLICATION_OVERLAY` window that wraps its
 * content, never takes focus and lets every touch outside the card reach the app underneath.
 *
 * Because it is not focusable it can never become the active window, so it cannot interfere with
 * the accessibility service, which only reads the active window of the apps the user selected.
 *
 * Everything here runs on the main thread. [release] removes the window, disposes Compose and ends
 * the lifecycle, and is safe to call more than once.
 */
internal class OverlayWindow(
    private val context: Context,
    private val viewModel: OverlayViewModel,
) : OverlayRootLayout.DragListener {

    private val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private val lifecycleOwner = OverlayLifecycleOwner()
    private val rootView = OverlayRootLayout(context)
    private val params = createLayoutParams()
    private val marginPx = (MARGIN_DP * context.resources.displayMetrics.density).roundToInt()

    private var composeView: ComposeView? = null
    private var state: OverlayUiState? = null
    private var attached = false
    private var released = false
    private var shown = false
    private var placed = false
    private var dragStartX = 0
    private var dragStartY = 0

    private val layoutListener = View.OnLayoutChangeListener { _, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom ->
        val sizeChanged = right - left != oldRight - oldLeft || bottom - top != oldBottom - oldTop
        if (sizeChanged) onSizeChanged()
    }

    /**
     * Adds the window. Throws a [RuntimeException] when Android refuses, for example because the
     * overlay permission was just revoked; the caller then calls [release].
     */
    fun attach() {
        check(!released) { "The overlay window was already released" }
        lifecycleOwner.create()
        rootView.setViewTreeLifecycleOwner(lifecycleOwner)
        rootView.setViewTreeSavedStateRegistryOwner(lifecycleOwner)
        rootView.dragListener = this
        rootView.visibility = View.INVISIBLE

        val content = ComposeView(context).apply {
            setContent { OverlayRoot(viewModel) }
        }
        composeView = content
        rootView.addView(
            content,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT),
        )
        rootView.addOnLayoutChangeListener(layoutListener)
        windowManager.addView(rootView, params)
        attached = true
    }

    /** Applies the latest state: lock, visibility and, when asked to, a new position. */
    fun update(newState: OverlayUiState) {
        if (released || !attached) return
        val previous = state
        state = newState

        rootView.isDragEnabled = !newState.isLocked
        setShown(newState.isVisible)

        if (!placed) {
            onSizeChanged()
            return
        }
        val anchorChanged = previous != null && previous.anchor != newState.anchor
        val positionCleared = previous?.savedPosition != null && newState.savedPosition == null
        if (anchorChanged || positionCleared) moveTo(anchorPosition(newState.anchor))
    }

    /** Re-places the window after a rotation or other display change. */
    fun onConfigurationChanged() {
        if (released || !attached) return
        rootView.post { if (!released) placeForCurrentDisplay() }
    }

    /** Removes the window and frees everything it holds. Idempotent. */
    fun release() {
        if (released) return
        released = true
        rootView.dragListener = null
        rootView.removeOnLayoutChangeListener(layoutListener)
        if (attached) {
            attached = false
            try {
                windowManager.removeViewImmediate(rootView)
            } catch (error: IllegalArgumentException) {
                Log.w(TAG, "Overlay window was already removed", error)
            }
        }
        composeView?.disposeComposition()
        composeView = null
        rootView.removeAllViews()
        lifecycleOwner.destroy()
    }

    override fun onDragStart() {
        dragStartX = params.x
        dragStartY = params.y
    }

    override fun onDrag(deltaX: Int, deltaY: Int) {
        moveTo(OverlayPosition(dragStartX + deltaX, dragStartY + deltaY))
    }

    override fun onDragEnd() {
        viewModel.onPositionCommitted(OverlayPosition(params.x, params.y))
    }

    private fun setShown(visible: Boolean) {
        if (visible == shown) return
        shown = visible
        lifecycleOwner.setResumed(visible)
        rootView.visibility = when {
            !visible -> View.GONE
            placed -> View.VISIBLE
            else -> View.INVISIBLE
        }
    }

    private fun onSizeChanged() {
        if (released || !attached || rootView.width == 0 || rootView.height == 0) return
        if (placed) {
            moveTo(OverlayPosition(params.x, params.y))
        } else {
            val current = state ?: return
            placed = true
            placeForCurrentDisplay(current)
            if (shown) rootView.visibility = View.VISIBLE
        }
    }

    private fun placeForCurrentDisplay(current: OverlayUiState? = state) {
        val target = current ?: return
        val saved = target.savedPosition
        moveTo(if (target.rememberPosition && saved != null) saved else anchorPosition(target.anchor))
    }

    private fun anchorPosition(anchor: OverlayAnchor): OverlayPosition =
        OverlayPlacement.anchored(anchor, rootView.width, rootView.height, currentArea(), marginPx)

    private fun moveTo(target: OverlayPosition) {
        if (released || !attached) return
        val clamped = OverlayPlacement.clamp(target, rootView.width, rootView.height, currentArea())
        if (clamped.x == params.x && clamped.y == params.y) return
        params.x = clamped.x
        params.y = clamped.y
        try {
            windowManager.updateViewLayout(rootView, params)
        } catch (error: IllegalArgumentException) {
            Log.w(TAG, "Overlay window is no longer attached", error)
        }
    }

    private fun currentArea(): ScreenArea {
        val bounds = screenBounds()
        val insets = ViewCompat.getRootWindowInsets(rootView)
            ?.getInsets(WindowInsetsCompat.Type.systemBars())
            ?: Insets.NONE
        return ScreenArea(
            left = bounds.left + insets.left,
            top = bounds.top + insets.top,
            right = bounds.right - insets.right,
            bottom = bounds.bottom - insets.bottom,
        )
    }

    @Suppress("DEPRECATION")
    private fun screenBounds(): Rect =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager.maximumWindowMetrics.bounds
        } else {
            val metrics = DisplayMetrics()
            windowManager.defaultDisplay.getRealMetrics(metrics)
            Rect(0, 0, metrics.widthPixels, metrics.heightPixels)
        }

    private companion object {
        const val TAG = "TripProfitOverlay"
        const val MARGIN_DP = 16

        /**
         * Overlay window: wraps its content, never takes focus (so the keyboard and the active
         * window stay untouched) and passes touches outside its bounds to the apps behind it.
         * Gravity is absolute left/top, not start, so saved coordinates mean the same in RTL.
         */
        @SuppressLint("RtlHardcoded")
        fun createLayoutParams(): WindowManager.LayoutParams =
            WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT,
            ).apply {
                gravity = Gravity.TOP or Gravity.LEFT
                x = 0
                y = 0
            }
    }
}
