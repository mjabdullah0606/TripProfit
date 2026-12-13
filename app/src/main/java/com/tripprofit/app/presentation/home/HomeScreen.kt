package com.tripprofit.app.presentation.home

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tripprofit.app.R
import com.tripprofit.app.core.permission.PermissionState
import com.tripprofit.app.core.util.formatMoney
import com.tripprofit.app.domain.model.ScreenReaderStatus
import com.tripprofit.app.domain.model.ServiceConnectionState
import com.tripprofit.app.domain.model.TripSummary
import com.tripprofit.app.domain.model.VehicleType
import com.tripprofit.app.presentation.common.PermissionActions
import com.tripprofit.app.presentation.common.icon
import com.tripprofit.app.presentation.common.labelRes
import com.tripprofit.app.presentation.components.IconBadge
import com.tripprofit.app.presentation.components.PermissionsCard
import com.tripprofit.app.presentation.components.ScreenScaffold
import com.tripprofit.app.presentation.components.StatTile
import com.tripprofit.app.presentation.overlay.OverlayControlUiState
import com.tripprofit.app.presentation.overlay.OverlayControlViewModel
import com.tripprofit.app.presentation.theme.ThemePreviews
import com.tripprofit.app.presentation.theme.TripProfitTheme

/** Dashboard: permission setup status, today's profit summary and the active vehicle. */
@Composable
fun HomeScreen(
    permissionState: PermissionState,
    permissionActions: PermissionActions,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
    overlayControlViewModel: OverlayControlViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val overlayState by overlayControlViewModel.uiState.collectAsStateWithLifecycle()

    // Starting the overlay without the permission sends the user to the system screen once.
    LaunchedEffect(overlayState.permissionMissing) {
        if (overlayState.permissionMissing) {
            permissionActions.onRequestOverlay()
            overlayControlViewModel.onPermissionPromptHandled()
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.onScreenResumed()
    }

    ScreenScaffold(
        title = stringResource(R.string.home_title),
        modifier = modifier,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (permissionState.allGranted) {
                ReadyCard()
            } else {
                PermissionsCard(
                    title = stringResource(R.string.home_setup_title),
                    state = permissionState,
                    actions = permissionActions,
                )
            }

            ScreenReaderCard(
                status = uiState.screenReader,
                onChooseApps = onOpenSettings,
            )

            OverlayControlCard(
                state = overlayState,
                onToggle = overlayControlViewModel::onToggle,
            )

            TodaySummaryCard(uiState = uiState)

            VehicleCard(
                uiState = uiState,
                onChange = onOpenSettings,
            )

            if (!uiState.isLoading && uiState.costPerKm <= 0.0) {
                CostHintCard(onOpenSettings = onOpenSettings)
            }
        }
    }
}

@Composable
private fun ReadyCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
            )
            Column {
                Text(
                    text = stringResource(R.string.home_ready_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(R.string.home_ready_body),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }
    }
}

@Composable
private fun TodaySummaryCard(
    uiState: HomeUiState,
    modifier: Modifier = Modifier,
) {
    val summary = uiState.summary
    val symbol = uiState.currencySymbol
    val profitColor = if (summary.netProfit >= 0.0) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    val perKmColor = if (summary.profitPerKm >= uiState.minProfitPerKm) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    ElevatedCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.home_today),
                style = MaterialTheme.typography.titleMedium,
            )

            Column {
                Text(
                    text = stringResource(R.string.home_net_profit),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = formatMoney(symbol, summary.netProfit),
                    style = MaterialTheme.typography.displaySmall,
                    color = profitColor,
                )
                if (summary.tripCount > 0) {
                    Text(
                        text = stringResource(
                            R.string.home_profit_per_km,
                            formatMoney(symbol, summary.profitPerKm),
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = perKmColor,
                    )
                } else {
                    Text(
                        text = stringResource(R.string.home_no_trips_today),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    icon = Icons.Rounded.Receipt,
                    label = stringResource(R.string.home_stat_trips),
                    value = summary.tripCount.toString(),
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    icon = Icons.Rounded.Straighten,
                    label = stringResource(R.string.home_stat_distance),
                    value = stringResource(R.string.value_km, summary.totalDistanceKm),
                    modifier = Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                StatTile(
                    icon = Icons.Rounded.Payments,
                    label = stringResource(R.string.home_stat_fare),
                    value = formatMoney(symbol, summary.totalFare),
                    modifier = Modifier.weight(1f),
                )
                StatTile(
                    icon = Icons.Rounded.LocalGasStation,
                    label = stringResource(R.string.home_stat_cost),
                    value = formatMoney(symbol, summary.totalCost),
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun VehicleCard(
    uiState: HomeUiState,
    onChange: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            IconBadge(icon = uiState.vehicleType.icon)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(uiState.vehicleType.labelRes),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        R.string.home_vehicle_cost_per_km,
                        formatMoney(uiState.currencySymbol, uiState.costPerKm),
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TextButton(onClick = onChange) {
                Text(text = stringResource(R.string.home_change))
            }
        }
    }
}

@Composable
private fun CostHintCard(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = stringResource(R.string.home_cost_hint_title),
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = stringResource(R.string.home_cost_hint_body),
                style = MaterialTheme.typography.bodyMedium,
            )
            TextButton(onClick = onOpenSettings) {
                Text(text = stringResource(R.string.home_cost_hint_action))
            }
        }
    }
}

@Composable
private fun ScreenReaderCard(
    status: ScreenReaderStatus,
    onChooseApps: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val connected = status.connection == ServiceConnectionState.CONNECTED
    val lastPackage = status.lastObservedPackage
    val lastUpdated = status.lastUpdatedMillis
    val lastReadTime = remember(lastUpdated) {
        lastUpdated?.let { millis ->
            DateUtils.formatDateTime(context, millis, DateUtils.FORMAT_SHOW_TIME)
        }
    }
    val noAppsSelected = connected && status.observedAppCount == 0

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            IconBadge(
                icon = Icons.Rounded.Visibility,
                containerColor = if (connected) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                },
                contentColor = if (connected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = stringResource(R.string.home_reader_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = when {
                        !connected -> stringResource(R.string.home_reader_disconnected)
                        noAppsSelected -> stringResource(R.string.home_reader_no_apps)
                        lastPackage != null && lastReadTime != null -> stringResource(
                            R.string.home_reader_last_read,
                            lastPackage,
                            status.lastNodeCount,
                            lastReadTime,
                        )
                        else -> stringResource(R.string.home_reader_waiting)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (noAppsSelected) {
                    TextButton(onClick = onChooseApps) {
                        Text(text = stringResource(R.string.home_reader_choose_apps))
                    }
                }
            }
        }
    }
}

@Composable
private fun OverlayControlCard(
    state: OverlayControlUiState,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .toggleable(
                    value = state.isEnabled,
                    role = Role.Switch,
                    onValueChange = onToggle,
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            IconBadge(
                icon = Icons.Rounded.Layers,
                containerColor = if (state.isRunning) {
                    MaterialTheme.colorScheme.primaryContainer
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                },
                contentColor = if (state.isRunning) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.home_overlay_title),
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = stringResource(
                        when {
                            state.permissionMissing -> R.string.home_overlay_permission_needed
                            state.isRunning -> R.string.home_overlay_on
                            else -> R.string.home_overlay_off
                        },
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(checked = state.isEnabled, onCheckedChange = null)
        }
    }
}

@ThemePreviews
@Composable
private fun HomeContentPreview() {
    val uiState = HomeUiState(
        isLoading = false,
        summary = TripSummary(
            tripCount = 8,
            totalFare = 96.5,
            totalCost = 31.2,
            totalDistanceKm = 74.3,
        ),
        vehicleType = VehicleType.MOTORCYCLE,
        costPerKm = 0.42,
        minProfitPerKm = 0.5,
        currencySymbol = "\$",
        screenReader = ScreenReaderStatus(
            connection = ServiceConnectionState.CONNECTED,
            observedAppCount = 1,
            lastObservedPackage = "com.ubercab.driver",
            lastNodeCount = 142,
            lastUpdatedMillis = 1_700_000_000_000L,
        ),
    )
    TripProfitTheme(dynamicColor = false) {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ScreenReaderCard(status = uiState.screenReader, onChooseApps = {})
                OverlayControlCard(
                    state = OverlayControlUiState(isEnabled = true, isRunning = true),
                    onToggle = {},
                )
                TodaySummaryCard(uiState = uiState)
                VehicleCard(uiState = uiState, onChange = {})
            }
        }
    }
}
