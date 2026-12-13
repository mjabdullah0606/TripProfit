package com.tripprofit.app.service.overlay

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner

/**
 * Lifecycle and saved-state host for the Compose content of the overlay window. A window added
 * through the WindowManager has no activity, and Compose refuses to run without these owners.
 *
 * The overlay is RESUMED while it is shown and drops to CREATED while it is hidden, which pauses
 * Compose's frame clock so a hidden overlay does no drawing work. Must be used on the main thread.
 */
internal class OverlayLifecycleOwner : SavedStateRegistryOwner {

    private val registry = LifecycleRegistry(this)
    private val savedStateController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle
        get() = registry

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateController.savedStateRegistry

    /** Restores (empty) saved state and moves to CREATED. Call once, before the view is attached. */
    fun create() {
        savedStateController.performRestore(null)
        registry.currentState = Lifecycle.State.CREATED
    }

    /** RESUMED while the overlay is visible, CREATED while it is hidden. */
    fun setResumed(resumed: Boolean) {
        registry.currentState = if (resumed) Lifecycle.State.RESUMED else Lifecycle.State.CREATED
    }

    /** Ends the lifecycle for good. */
    fun destroy() {
        registry.currentState = Lifecycle.State.DESTROYED
    }
}
