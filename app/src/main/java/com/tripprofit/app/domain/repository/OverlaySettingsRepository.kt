package com.tripprofit.app.domain.repository

import com.tripprofit.app.domain.model.OverlayAnchor
import com.tripprofit.app.domain.model.OverlayPosition
import com.tripprofit.app.domain.model.OverlaySettings
import kotlinx.coroutines.flow.Flow

/** Domain contract for reading and updating the floating overlay's preferences. */
interface OverlaySettingsRepository {

    val settings: Flow<OverlaySettings>

    suspend fun setEnabled(enabled: Boolean)

    /** Values outside the allowed range are clamped. */
    suspend fun setSizeScale(scale: Float)

    /** Values outside the allowed range are clamped. */
    suspend fun setTransparency(transparency: Float)

    /** Selects a corner and forgets the saved position, so the overlay snaps to that corner. */
    suspend fun setAnchor(anchor: OverlayAnchor)

    suspend fun setAlwaysOnTop(enabled: Boolean)

    suspend fun setPositionLocked(locked: Boolean)

    suspend fun setRememberPosition(enabled: Boolean)

    suspend fun savePosition(position: OverlayPosition)

    /** Forgets the saved position, so the overlay snaps back to its corner. */
    suspend fun resetPosition()
}
