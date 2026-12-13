package com.tripprofit.app.data.accessibility

import android.os.Build
import android.view.accessibility.AccessibilityNodeInfo

/**
 * Returns a node to the framework's pool. Android 13 deprecated pooling and Android 14 made it a
 * no-op, but releases below 13 still leak pooled nodes if they are not recycled.
 */
@Suppress("DEPRECATION")
internal fun AccessibilityNodeInfo.recycleCompat() {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        recycle()
    }
}
