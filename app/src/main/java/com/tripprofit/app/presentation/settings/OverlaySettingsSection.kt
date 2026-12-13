package com.tripprofit.app.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.tripprofit.app.R
import com.tripprofit.app.domain.model.OverlayAnchor
import com.tripprofit.app.domain.model.OverlaySettings
import com.tripprofit.app.presentation.common.labelRes
import com.tripprofit.app.presentation.theme.ThemePreviews
import com.tripprofit.app.presentation.theme.TripProfitTheme
import kotlin.math.roundToInt

/** User actions of the overlay settings section, grouped so screens pass one stable object. */
@Immutable
data class OverlaySettingsActions(
    val onSizeScaleChange: (Float) -> Unit,
    val onTransparencyChange: (Float) -> Unit,
    val onAnchorSelected: (OverlayAnchor) -> Unit,
    val onResetPosition: () -> Unit,
    val onAlwaysOnTopChange: (Boolean) -> Unit,
    val onPositionLockedChange: (Boolean) -> Unit,
    val onRememberPositionChange: (Boolean) -> Unit,
)

private const val SIZE_SLIDER_STEPS = 5
private const val TRANSPARENCY_SLIDER_STEPS = 13

/**
 * Settings for the floating overlay: size, transparency, starting corner, and the always-on-top,
 * lock and remember-position switches. Sliders apply when released, so a drag does not write to
 * disk on every frame.
 */
@Composable
internal fun OverlaySettingsSection(
    settings: OverlaySettings,
    actions: OverlaySettingsActions,
) {
    SettingsSection(title = stringResource(R.string.settings_section_overlay)) {
        PercentSliderRow(
            label = stringResource(R.string.settings_overlay_size),
            value = settings.sizeScale,
            valueRange = OverlaySettings.MIN_SIZE_SCALE..OverlaySettings.MAX_SIZE_SCALE,
            steps = SIZE_SLIDER_STEPS,
            onCommit = actions.onSizeScaleChange,
        )
        PercentSliderRow(
            label = stringResource(R.string.settings_overlay_transparency),
            value = settings.transparency,
            valueRange = 0f..OverlaySettings.MAX_TRANSPARENCY,
            steps = TRANSPARENCY_SLIDER_STEPS,
            onCommit = actions.onTransparencyChange,
        )

        Text(
            text = stringResource(R.string.settings_overlay_position),
            style = MaterialTheme.typography.bodyLarge,
        )
        AnchorPicker(selected = settings.anchor, onSelect = actions.onAnchorSelected)
        TextButton(
            onClick = actions.onResetPosition,
            enabled = settings.savedPosition != null,
        ) {
            Text(text = stringResource(R.string.settings_overlay_reset_position))
        }

        SettingsSwitchRow(
            title = stringResource(R.string.settings_overlay_always_on_top),
            summary = stringResource(R.string.settings_overlay_always_on_top_summary),
            checked = settings.isAlwaysOnTop,
            onCheckedChange = actions.onAlwaysOnTopChange,
        )
        SettingsSwitchRow(
            title = stringResource(R.string.settings_overlay_lock_position),
            summary = stringResource(R.string.settings_overlay_lock_position_summary),
            checked = settings.isPositionLocked,
            onCheckedChange = actions.onPositionLockedChange,
        )
        SettingsSwitchRow(
            title = stringResource(R.string.settings_overlay_remember_position),
            summary = stringResource(R.string.settings_overlay_remember_position_summary),
            checked = settings.rememberPosition,
            onCheckedChange = actions.onRememberPositionChange,
        )
    }
}

@Composable
private fun PercentSliderRow(
    label: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    onCommit: (Float) -> Unit,
) {
    var sliderValue by remember(value) { mutableFloatStateOf(value) }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = stringResource(R.string.settings_overlay_percent, (sliderValue * 100).roundToInt()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onCommit(sliderValue) },
            valueRange = valueRange,
            steps = steps,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
}

/** Four chips laid out like the screen corners they select. */
@Composable
private fun AnchorPicker(
    selected: OverlayAnchor,
    onSelect: (OverlayAnchor) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(
            listOf(OverlayAnchor.TOP_LEFT, OverlayAnchor.TOP_RIGHT),
            listOf(OverlayAnchor.BOTTOM_LEFT, OverlayAnchor.BOTTOM_RIGHT),
        ).forEach { rowAnchors ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowAnchors.forEach { anchor ->
                    val isSelected = anchor == selected
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelect(anchor) },
                        label = { Text(text = stringResource(anchor.labelRes)) },
                        leadingIcon = if (isSelected) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                )
                            }
                        } else {
                            null
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

/** A title and summary on the left and a switch on the right; the whole row is the touch target. */
@Composable
internal fun SettingsSwitchRow(
    title: String,
    summary: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = summary,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@ThemePreviews
@Composable
private fun OverlaySettingsSectionPreview() {
    TripProfitTheme(dynamicColor = false) {
        Surface {
            Column(modifier = Modifier.padding(16.dp)) {
                OverlaySettingsSection(
                    settings = OverlaySettings(transparency = 0.3f),
                    actions = OverlaySettingsActions(
                        onSizeScaleChange = {},
                        onTransparencyChange = {},
                        onAnchorSelected = {},
                        onResetPosition = {},
                        onAlwaysOnTopChange = {},
                        onPositionLockedChange = {},
                        onRememberPositionChange = {},
                    ),
                )
            }
        }
    }
}
