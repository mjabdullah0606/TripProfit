package com.tripprofit.app.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Accessibility
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tripprofit.app.R
import com.tripprofit.app.core.permission.PermissionState
import com.tripprofit.app.presentation.common.PermissionActions
import com.tripprofit.app.presentation.theme.ThemePreviews
import com.tripprofit.app.presentation.theme.TripProfitTheme

/** Checklist of the permissions TripProfit needs, with a grant action for each missing one. */
@Composable
fun PermissionsCard(
    title: String,
    state: PermissionState,
    actions: PermissionActions,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
            )
            PermissionRow(
                icon = Icons.Rounded.Layers,
                titleRes = R.string.permission_overlay_title,
                bodyRes = R.string.permission_overlay_body,
                granted = state.overlayGranted,
                actionLabelRes = R.string.permission_action_grant,
                onAction = actions.onRequestOverlay,
            )
            PermissionRow(
                icon = Icons.Rounded.Accessibility,
                titleRes = R.string.permission_accessibility_title,
                bodyRes = R.string.permission_accessibility_body,
                granted = state.accessibilityEnabled,
                actionLabelRes = R.string.permission_action_open_settings,
                onAction = actions.onRequestAccessibility,
            )
            PermissionRow(
                icon = Icons.Rounded.Notifications,
                titleRes = R.string.permission_notifications_title,
                bodyRes = R.string.permission_notifications_body,
                granted = state.notificationsGranted,
                actionLabelRes = R.string.permission_action_grant,
                onAction = actions.onRequestNotifications,
            )
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    @StringRes titleRes: Int,
    @StringRes bodyRes: Int,
    granted: Boolean,
    @StringRes actionLabelRes: Int,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp),
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(titleRes),
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = stringResource(bodyRes),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!granted) {
                FilledTonalButton(
                    onClick = onAction,
                    modifier = Modifier.padding(top = 4.dp),
                ) {
                    Text(text = stringResource(actionLabelRes))
                }
            }
        }
        if (granted) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = stringResource(R.string.permission_granted),
                tint = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun PermissionsCardPreview() {
    TripProfitTheme(dynamicColor = false) {
        Surface {
            PermissionsCard(
                title = stringResource(R.string.home_setup_title),
                state = PermissionState(overlayGranted = true),
                actions = PermissionActions(
                    onRequestOverlay = {},
                    onRequestAccessibility = {},
                    onRequestNotifications = {},
                ),
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
