package com.tripprofit.app.presentation.common

import androidx.annotation.StringRes
import com.tripprofit.app.R
import com.tripprofit.app.domain.model.OverlayAnchor

@get:StringRes
val OverlayAnchor.labelRes: Int
    get() = when (this) {
        OverlayAnchor.TOP_LEFT -> R.string.settings_overlay_anchor_top_left
        OverlayAnchor.TOP_RIGHT -> R.string.settings_overlay_anchor_top_right
        OverlayAnchor.BOTTOM_LEFT -> R.string.settings_overlay_anchor_bottom_left
        OverlayAnchor.BOTTOM_RIGHT -> R.string.settings_overlay_anchor_bottom_right
    }
