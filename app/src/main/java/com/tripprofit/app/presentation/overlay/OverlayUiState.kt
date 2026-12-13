package com.tripprofit.app.presentation.overlay

import androidx.compose.runtime.Immutable
import com.tripprofit.app.domain.model.OverlayAnchor
import com.tripprofit.app.domain.model.OverlayDisplayData
import com.tripprofit.app.domain.model.OverlayPosition
import com.tripprofit.app.domain.model.OverlaySettings
import com.tripprofit.app.domain.model.ThemeMode

/**
 * Immutable state of the floating overlay: what to show, how to show it and where it belongs.
 * Equal states are never re-emitted, so an unchanged overlay is never redrawn.
 */
@Immutable
data class OverlayUiState(
    val data: OverlayDisplayData = OverlayDisplayData.Empty,
    val isExpanded: Boolean = true,
    val isLocked: Boolean = false,
    val isVisible: Boolean = true,
    val sizeScale: Float = OverlaySettings.DEFAULT_SIZE_SCALE,
    val transparency: Float = OverlaySettings.DEFAULT_TRANSPARENCY,
    val anchor: OverlayAnchor = OverlayAnchor.DEFAULT,
    val rememberPosition: Boolean = true,
    val savedPosition: OverlayPosition? = null,
    val themeMode: ThemeMode = ThemeMode.DEFAULT,
    val useDynamicColor: Boolean = true,
)
