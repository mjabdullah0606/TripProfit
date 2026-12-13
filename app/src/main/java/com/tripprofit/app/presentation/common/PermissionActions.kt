package com.tripprofit.app.presentation.common

import androidx.compose.runtime.Immutable

/**
 * User-triggered permission flows, hoisted from [com.tripprofit.app.MainActivity] to the UI.
 * Lives in the presentation layer because it exists only to carry callbacks into composables.
 */
@Immutable
data class PermissionActions(
    val onRequestOverlay: () -> Unit,
    val onRequestAccessibility: () -> Unit,
    val onRequestNotifications: () -> Unit,
)
