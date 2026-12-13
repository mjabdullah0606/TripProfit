package com.tripprofit.app.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tripprofit.app.R
import com.tripprofit.app.core.permission.PermissionState
import com.tripprofit.app.core.util.formatEditableNumber
import com.tripprofit.app.core.util.parseNonNegativeNumber
import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.model.OverlaySettings
import com.tripprofit.app.domain.model.SupportedDriverApp
import com.tripprofit.app.domain.model.SupportedDriverApps
import com.tripprofit.app.domain.model.ThemeMode
import com.tripprofit.app.domain.model.VehicleType
import com.tripprofit.app.presentation.common.PermissionActions
import com.tripprofit.app.presentation.common.icon
import com.tripprofit.app.presentation.common.labelRes
import com.tripprofit.app.presentation.components.PermissionsCard
import com.tripprofit.app.presentation.components.ScreenScaffold
import com.tripprofit.app.presentation.theme.ThemePreviews
import com.tripprofit.app.presentation.theme.TripProfitTheme
import com.tripprofit.app.presentation.theme.isDynamicColorSupported

private const val MAX_CURRENCY_SYMBOL_LENGTH = 4

/** Appearance, vehicle, cost and permission settings. Every edit is persisted immediately. */
@Composable
fun SettingsScreen(
    permissionState: PermissionState,
    permissionActions: PermissionActions,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = hiltViewModel(),
    overlaySettingsViewModel: OverlaySettingsViewModel = hiltViewModel(),
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val overlaySettings by overlaySettingsViewModel.settings.collectAsStateWithLifecycle()
    val overlaySettingsActions = remember(overlaySettingsViewModel) {
        OverlaySettingsActions(
            onSizeScaleChange = overlaySettingsViewModel::onSizeScaleChange,
            onTransparencyChange = overlaySettingsViewModel::onTransparencyChange,
            onAnchorSelected = overlaySettingsViewModel::onAnchorSelected,
            onResetPosition = overlaySettingsViewModel::onResetPosition,
            onAlwaysOnTopChange = overlaySettingsViewModel::onAlwaysOnTopChange,
            onPositionLockedChange = overlaySettingsViewModel::onPositionLockedChange,
            onRememberPositionChange = overlaySettingsViewModel::onRememberPositionChange,
        )
    }
    val observedApps by viewModel.observedApps.collectAsStateWithLifecycle()
    val observedAppsActions = remember(viewModel) {
        ObservedAppsActions(
            onSupportedAppToggled = viewModel::onSupportedAppToggled,
            onCustomTextChange = viewModel::onCustomPackageTextChange,
            onAddCustom = viewModel::onAddCustomPackage,
            onRemoveCustom = viewModel::onRemoveCustomPackage,
            onTurnAllOff = viewModel::onTurnAllAppsOff,
        )
    }

    ScreenScaffold(
        title = stringResource(R.string.settings_title),
        modifier = modifier,
    ) { innerPadding ->
        val current = settings
        if (current == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            SettingsContent(
                settings = current,
                permissionState = permissionState,
                permissionActions = permissionActions,
                onThemeModeChange = viewModel::onThemeModeChange,
                onDynamicColorChange = viewModel::onDynamicColorChange,
                onVehicleTypeChange = viewModel::onVehicleTypeChange,
                onCostPerKmChange = viewModel::onCostPerKmChange,
                onMinProfitPerKmChange = viewModel::onMinProfitPerKmChange,
                onCurrencySymbolChange = viewModel::onCurrencySymbolChange,
                observedApps = observedApps,
                observedAppsActions = observedAppsActions,
                overlaySettings = overlaySettings,
                overlaySettingsActions = overlaySettingsActions,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        }
    }
}

@Composable
private fun SettingsContent(
    settings: AppSettings,
    permissionState: PermissionState,
    permissionActions: PermissionActions,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onVehicleTypeChange: (VehicleType) -> Unit,
    onCostPerKmChange: (Double) -> Unit,
    onMinProfitPerKmChange: (Double) -> Unit,
    onCurrencySymbolChange: (String) -> Unit,
    observedApps: ObservedAppsUiState,
    observedAppsActions: ObservedAppsActions,
    overlaySettings: OverlaySettings,
    overlaySettingsActions: OverlaySettingsActions,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        AppearanceSection(
            themeMode = settings.themeMode,
            useDynamicColor = settings.useDynamicColor,
            onThemeModeChange = onThemeModeChange,
            onDynamicColorChange = onDynamicColorChange,
        )

        VehicleSection(
            selected = settings.vehicleType,
            onSelect = onVehicleTypeChange,
        )

        CostsSection(
            settings = settings,
            onCostPerKmChange = onCostPerKmChange,
            onMinProfitPerKmChange = onMinProfitPerKmChange,
            onCurrencySymbolChange = onCurrencySymbolChange,
        )

        ObservedAppsSection(
            observedPackages = settings.observedPackages,
            state = observedApps,
            actions = observedAppsActions,
        )

        OverlaySettingsSection(
            settings = overlaySettings,
            actions = overlaySettingsActions,
        )

        PermissionsCard(
            title = stringResource(R.string.settings_section_permissions),
            state = permissionState,
            actions = permissionActions,
        )

        AboutSection()
    }
}

@Composable
internal fun SettingsSection(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            content()
        }
    }
}

@Composable
private fun AppearanceSection(
    themeMode: ThemeMode,
    useDynamicColor: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
) {
    SettingsSection(title = stringResource(R.string.settings_section_appearance)) {
        Text(
            text = stringResource(R.string.settings_theme),
            style = MaterialTheme.typography.bodyLarge,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ThemeMode.entries.forEach { mode ->
                val selected = mode == themeMode
                FilterChip(
                    selected = selected,
                    onClick = { onThemeModeChange(mode) },
                    label = { Text(text = stringResource(mode.labelRes)) },
                    leadingIcon = if (selected) {
                        {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                            )
                        }
                    } else {
                        null
                    },
                )
            }
        }

        val checked = useDynamicColor && isDynamicColorSupported
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = checked,
                    enabled = isDynamicColorSupported,
                    role = Role.Switch,
                    onValueChange = onDynamicColorChange,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.settings_dynamic_color),
                    style = MaterialTheme.typography.bodyLarge,
                )
                Text(
                    text = stringResource(
                        if (isDynamicColorSupported) {
                            R.string.settings_dynamic_color_summary
                        } else {
                            R.string.settings_dynamic_color_unsupported
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = null,
                enabled = isDynamicColorSupported,
            )
        }
    }
}

@Composable
private fun VehicleSection(
    selected: VehicleType,
    onSelect: (VehicleType) -> Unit,
) {
    SettingsSection(title = stringResource(R.string.settings_section_vehicle)) {
        Column(modifier = Modifier.selectableGroup()) {
            VehicleType.entries.forEach { vehicleType ->
                VehicleOptionRow(
                    vehicleType = vehicleType,
                    selected = vehicleType == selected,
                    onSelect = { onSelect(vehicleType) },
                )
            }
        }
    }
}

@Composable
private fun VehicleOptionRow(
    vehicleType: VehicleType,
    selected: Boolean,
    onSelect: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectable(
                selected = selected,
                onClick = onSelect,
                role = Role.RadioButton,
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = vehicleType.icon,
            contentDescription = null,
            tint = if (selected) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
        )
        Text(
            text = stringResource(vehicleType.labelRes),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        RadioButton(
            selected = selected,
            onClick = null,
        )
    }
}

@Composable
private fun CostsSection(
    settings: AppSettings,
    onCostPerKmChange: (Double) -> Unit,
    onMinProfitPerKmChange: (Double) -> Unit,
    onCurrencySymbolChange: (String) -> Unit,
) {
    SettingsSection(title = stringResource(R.string.settings_section_costs)) {
        CurrencySymbolField(
            initialValue = settings.currencySymbol,
            onValidValue = onCurrencySymbolChange,
        )
        DecimalSettingField(
            label = stringResource(R.string.settings_cost_per_km),
            supportingText = stringResource(R.string.settings_cost_per_km_hint),
            initialValue = settings.costPerKm,
            prefix = settings.currencySymbol,
            suffix = stringResource(R.string.settings_per_km_suffix),
            onValidValue = onCostPerKmChange,
        )
        DecimalSettingField(
            label = stringResource(R.string.settings_min_profit_per_km),
            supportingText = stringResource(R.string.settings_min_profit_per_km_hint),
            initialValue = settings.minProfitPerKm,
            prefix = settings.currencySymbol,
            suffix = stringResource(R.string.settings_per_km_suffix),
            onValidValue = onMinProfitPerKmChange,
        )
    }
}

/**
 * Text field for a non-negative decimal. It keeps its own text while the user types and only
 * reports values that parse, so a half-typed number such as "1." is never rewritten underneath them.
 */
@Composable
private fun DecimalSettingField(
    label: String,
    supportingText: String,
    initialValue: Double,
    prefix: String,
    suffix: String,
    onValidValue: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf(formatEditableNumber(initialValue)) }
    val isError = parseNonNegativeNumber(text) == null

    OutlinedTextField(
        value = text,
        onValueChange = { newText ->
            text = newText
            parseNonNegativeNumber(newText)?.let(onValidValue)
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = label) },
        prefix = { Text(text = prefix) },
        suffix = { Text(text = suffix) },
        isError = isError,
        supportingText = {
            Text(
                text = if (isError) {
                    stringResource(R.string.settings_invalid_number)
                } else {
                    supportingText
                },
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = ImeAction.Done,
        ),
    )
}

@Composable
private fun CurrencySymbolField(
    initialValue: String,
    onValidValue: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var text by rememberSaveable { mutableStateOf(initialValue) }
    val isError = text.isBlank()

    OutlinedTextField(
        value = text,
        onValueChange = { newText ->
            if (newText.length <= MAX_CURRENCY_SYMBOL_LENGTH) {
                text = newText
                val trimmed = newText.trim()
                if (trimmed.isNotEmpty()) onValidValue(trimmed)
            }
        },
        modifier = modifier.fillMaxWidth(),
        label = { Text(text = stringResource(R.string.settings_currency_symbol)) },
        isError = isError,
        supportingText = {
            Text(
                text = if (isError) {
                    stringResource(R.string.settings_currency_symbol_required)
                } else {
                    stringResource(R.string.settings_currency_symbol_hint)
                },
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
    )
}

@Composable
private fun AboutSection() {
    SettingsSection(title = stringResource(R.string.settings_section_about)) {
        AboutRow(
            icon = Icons.Rounded.Security,
            text = stringResource(R.string.settings_about_read_only),
        )
        AboutRow(
            icon = Icons.Rounded.Info,
            text = stringResource(R.string.settings_about_privacy),
        )
    }
}

@Composable
private fun AboutRow(
    icon: ImageVector,
    text: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ObservedAppsSection(
    observedPackages: Set<String>,
    state: ObservedAppsUiState,
    actions: ObservedAppsActions,
) {
    var showCustomField by rememberSaveable { mutableStateOf(false) }
    val customPackages = remember(observedPackages) {
        (observedPackages - SupportedDriverApps.packageNames).sorted()
    }

    SettingsSection(title = stringResource(R.string.settings_section_observed_apps)) {
        Text(
            text = stringResource(R.string.settings_observed_apps_summary),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Column(modifier = Modifier.fillMaxWidth()) {
            SupportedDriverApps.all.forEach { app ->
                SupportedAppRow(
                    app = app,
                    checked = app.packageName in observedPackages,
                    onCheckedChange = { enabled ->
                        actions.onSupportedAppToggled(app.packageName, enabled)
                    },
                )
            }
        }

        state.listError?.let { listError ->
            Text(
                text = stringResource(listError.messageRes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
            )
        }

        if (observedPackages.isEmpty()) {
            Text(
                text = stringResource(R.string.settings_observed_apps_empty),
                style = MaterialTheme.typography.bodyMedium,
            )
        }

        if (customPackages.isNotEmpty()) {
            Text(
                text = stringResource(R.string.settings_observed_apps_custom_title),
                style = MaterialTheme.typography.titleSmall,
            )
            customPackages.forEach { packageName ->
                CustomAppRow(
                    packageName = packageName,
                    onRemove = { actions.onRemoveCustom(packageName) },
                )
            }
        }

        TextButton(onClick = { showCustomField = !showCustomField }) {
            Text(text = stringResource(R.string.settings_observed_apps_advanced))
            Icon(
                imageVector = if (showCustomField) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                contentDescription = null,
                modifier = Modifier.padding(start = 4.dp),
            )
        }

        if (showCustomField) {
            OutlinedTextField(
                value = state.customText,
                onValueChange = actions.onCustomTextChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(text = stringResource(R.string.settings_observed_apps_input_label)) },
                isError = state.customError != null,
                supportingText = {
                    val messageRes = state.customError?.messageRes
                        ?: R.string.settings_observed_apps_input_hint
                    Text(text = stringResource(messageRes))
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Uri,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { actions.onAddCustom() }),
            )
            FilledTonalButton(
                onClick = actions.onAddCustom,
                enabled = state.customText.isNotBlank(),
            ) {
                Text(text = stringResource(R.string.settings_observed_apps_add))
            }
        }

        TextButton(
            onClick = actions.onTurnAllOff,
            enabled = observedPackages.isNotEmpty(),
        ) {
            Text(text = stringResource(R.string.settings_observed_apps_turn_all_off))
        }
    }
}

@Composable
private fun SupportedAppRow(
    app: SupportedDriverApp,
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
            Text(
                text = app.displayName,
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = null,
        )
    }
}

@Composable
private fun CustomAppRow(
    packageName: String,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = packageName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f),
        )
        IconButton(onClick = onRemove) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = stringResource(R.string.settings_observed_apps_remove, packageName),
            )
        }
    }
}

@ThemePreviews
@Composable
private fun SettingsContentPreview() {
    TripProfitTheme(dynamicColor = false) {
        Surface {
            SettingsContent(
                settings = AppSettings(
                    costPerKm = 0.42,
                    minProfitPerKm = 0.5,
                    observedPackages = setOf("com.ubercab.driver", "com.example.custom"),
                ),
                permissionState = PermissionState(overlayGranted = true),
                permissionActions = PermissionActions(
                    onRequestOverlay = {},
                    onRequestAccessibility = {},
                    onRequestNotifications = {},
                ),
                onThemeModeChange = {},
                onDynamicColorChange = {},
                onVehicleTypeChange = {},
                onCostPerKmChange = {},
                onMinProfitPerKmChange = {},
                onCurrencySymbolChange = {},
                observedApps = ObservedAppsUiState(),
                observedAppsActions = ObservedAppsActions(
                    onSupportedAppToggled = { _, _ -> },
                    onCustomTextChange = {},
                    onAddCustom = {},
                    onRemoveCustom = {},
                    onTurnAllOff = {},
                ),
                overlaySettings = OverlaySettings(),
                overlaySettingsActions = OverlaySettingsActions(
                    onSizeScaleChange = {},
                    onTransparencyChange = {},
                    onAnchorSelected = {},
                    onResetPosition = {},
                    onAlwaysOnTopChange = {},
                    onPositionLockedChange = {},
                    onRememberPositionChange = {},
                ),
                modifier = Modifier.height(2400.dp),
            )
        }
    }
}
