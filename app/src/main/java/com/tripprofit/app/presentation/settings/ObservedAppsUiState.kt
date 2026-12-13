package com.tripprofit.app.presentation.settings

import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.tripprofit.app.R

/** Why a package could not be turned on or added. */
enum class PackageInputError(@StringRes val messageRes: Int) {
    INVALID_FORMAT(R.string.settings_observed_apps_error_invalid),
    PROTECTED_PACKAGE(R.string.settings_observed_apps_error_protected),
    ALREADY_ADDED(R.string.settings_observed_apps_error_duplicate),
    LIMIT_REACHED(R.string.settings_observed_apps_error_limit),
}

/**
 * Immutable state of the supported-apps section: the advanced custom field and any error from
 * turning an app on.
 */
@Immutable
data class ObservedAppsUiState(
    val customText: String = "",
    val customError: PackageInputError? = null,
    val listError: PackageInputError? = null,
)

/** User actions of the supported-apps section, grouped so screens pass one stable object. */
@Immutable
data class ObservedAppsActions(
    val onSupportedAppToggled: (packageName: String, enabled: Boolean) -> Unit,
    val onCustomTextChange: (String) -> Unit,
    val onAddCustom: () -> Unit,
    val onRemoveCustom: (String) -> Unit,
    val onTurnAllOff: () -> Unit,
)
