package com.tripprofit.app.presentation.overlay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.tripprofit.app.R
import com.tripprofit.app.domain.model.OverlayDisplayData
import com.tripprofit.app.presentation.theme.ThemePreviews
import com.tripprofit.app.presentation.theme.TripProfitTheme

private val CardWidth = 232.dp

/**
 * The floating card: a header with lock, collapse and close controls, and a body listing fare,
 * pickup distance, trip distance, profit and status. Missing values show a dash. The card is
 * stateless; the window dragging it lives outside Compose.
 */
@Composable
fun OverlayCard(
    state: OverlayUiState,
    onToggleExpanded: () -> Unit,
    onToggleLock: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .width(CardWidth)
            .animateContentSize(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 1f - state.transparency),
        contentColor = MaterialTheme.colorScheme.onSurface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(
            modifier = Modifier.padding(start = 14.dp, top = 6.dp, end = 6.dp, bottom = 10.dp),
        ) {
            OverlayHeader(
                state = state,
                onToggleExpanded = onToggleExpanded,
                onToggleLock = onToggleLock,
                onClose = onClose,
            )
            AnimatedVisibility(
                visible = state.isExpanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically(),
            ) {
                OverlayBody(data = state.data)
            }
        }
    }
}

@Composable
private fun OverlayHeader(
    state: OverlayUiState,
    onToggleExpanded: () -> Unit,
    onToggleLock: () -> Unit,
    onClose: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            imageVector = Icons.Rounded.DragIndicator,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
        Spacer(modifier = Modifier.width(6.dp))
        if (state.isExpanded) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
        } else {
            Text(
                text = stringResource(R.string.overlay_label_profit),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = state.data.profit ?: stringResource(R.string.overlay_value_none),
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        OverlayIconButton(
            icon = if (state.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
            description = stringResource(
                if (state.isLocked) R.string.overlay_action_unlock else R.string.overlay_action_lock,
            ),
            onClick = onToggleLock,
        )
        OverlayIconButton(
            icon = if (state.isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            description = stringResource(
                if (state.isExpanded) R.string.overlay_action_collapse else R.string.overlay_action_expand,
            ),
            onClick = onToggleExpanded,
        )
        OverlayIconButton(
            icon = Icons.Rounded.Close,
            description = stringResource(R.string.overlay_action_close),
            onClick = onClose,
        )
    }
}

@Composable
private fun OverlayBody(data: OverlayDisplayData) {
    val none = stringResource(R.string.overlay_value_none)
    Column(
        modifier = Modifier.padding(top = 4.dp, end = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        OverlayValueRow(stringResource(R.string.overlay_label_fare), data.fare ?: none)
        OverlayValueRow(stringResource(R.string.overlay_label_pickup_distance), data.pickupDistance ?: none)
        OverlayValueRow(stringResource(R.string.overlay_label_trip_distance), data.tripDistance ?: none)
        OverlayValueRow(stringResource(R.string.overlay_label_profit), data.profit ?: none)
        OverlayValueRow(
            label = stringResource(R.string.overlay_label_status),
            value = data.status ?: stringResource(R.string.overlay_status_waiting),
        )
    }
}

@Composable
private fun OverlayValueRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun OverlayIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            modifier = Modifier.size(20.dp),
        )
    }
}

@ThemePreviews
@Composable
private fun OverlayCardExpandedPreview() {
    TripProfitTheme(dynamicColor = false) {
        Surface {
            OverlayCard(
                state = OverlayUiState(),
                onToggleExpanded = {},
                onToggleLock = {},
                onClose = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun OverlayCardCollapsedLockedPreview() {
    TripProfitTheme(dynamicColor = false) {
        Surface {
            OverlayCard(
                state = OverlayUiState(isExpanded = false, isLocked = true, transparency = 0.3f),
                onToggleExpanded = {},
                onToggleLock = {},
                onClose = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
