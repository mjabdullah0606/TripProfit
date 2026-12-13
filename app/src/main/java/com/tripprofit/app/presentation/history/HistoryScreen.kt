package com.tripprofit.app.presentation.history

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tripprofit.app.R
import com.tripprofit.app.core.util.formatMoney
import com.tripprofit.app.domain.model.Trip
import com.tripprofit.app.domain.model.VehicleType
import com.tripprofit.app.presentation.common.icon
import com.tripprofit.app.presentation.components.EmptyState
import com.tripprofit.app.presentation.components.IconBadge
import com.tripprofit.app.presentation.components.ScreenScaffold
import com.tripprofit.app.presentation.theme.ThemePreviews
import com.tripprofit.app.presentation.theme.TripProfitTheme
import kotlinx.coroutines.launch

/** Trip history list with delete-and-undo and a confirmed clear-all action. */
@Composable
fun HistoryScreen(
    modifier: Modifier = Modifier,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showClearDialog by rememberSaveable { mutableStateOf(false) }

    val deletedMessage = stringResource(R.string.history_trip_deleted)
    val undoLabel = stringResource(R.string.action_undo)

    ScreenScaffold(
        title = stringResource(R.string.history_title),
        modifier = modifier,
        snackbarHostState = snackbarHostState,
        actions = {
            if (uiState.trips.isNotEmpty()) {
                IconButton(onClick = { showClearDialog = true }) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = stringResource(R.string.history_clear_all),
                    )
                }
            }
        },
    ) { innerPadding ->
        when {
            uiState.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.trips.isEmpty() -> {
                EmptyState(
                    icon = Icons.Rounded.History,
                    title = stringResource(R.string.history_empty_title),
                    message = stringResource(R.string.history_empty_body),
                    modifier = Modifier.padding(innerPadding),
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(items = uiState.trips, key = { trip -> trip.id }) { trip ->
                        TripCard(
                            trip = trip,
                            currencySymbol = uiState.currencySymbol,
                            minProfitPerKm = uiState.minProfitPerKm,
                            onDelete = {
                                viewModel.onDeleteTrip(trip)
                                scope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    val result = snackbarHostState.showSnackbar(
                                        message = deletedMessage,
                                        actionLabel = undoLabel,
                                        duration = SnackbarDuration.Short,
                                    )
                                    if (result == SnackbarResult.ActionPerformed) {
                                        viewModel.onUndoDelete(trip)
                                    }
                                }
                            },
                        )
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(text = stringResource(R.string.history_clear_dialog_title)) },
            text = { Text(text = stringResource(R.string.history_clear_dialog_body)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        viewModel.onClearAll()
                    },
                ) {
                    Text(text = stringResource(R.string.action_clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            },
        )
    }
}

@Composable
private fun TripCard(
    trip: Trip,
    currencySymbol: String,
    minProfitPerKm: Double,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val dateText = remember(trip.timestampMillis) {
        DateUtils.formatDateTime(
            context,
            trip.timestampMillis,
            DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_SHOW_TIME or DateUtils.FORMAT_ABBREV_MONTH,
        )
    }
    val profitColor = if (trip.netProfit >= 0.0) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }
    val perKmColor = if (trip.profitPerKm >= minProfitPerKm) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.error
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                IconBadge(icon = trip.vehicleType.icon)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = trip.platformName.ifBlank {
                            stringResource(R.string.history_unknown_platform)
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = dateText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.history_delete_trip),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.history_net_profit),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatMoney(currencySymbol, trip.netProfit),
                        style = MaterialTheme.typography.headlineSmall,
                        color = profitColor,
                    )
                    Text(
                        text = stringResource(
                            R.string.home_profit_per_km,
                            formatMoney(currencySymbol, trip.profitPerKm),
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = perKmColor,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = stringResource(R.string.history_fare),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = formatMoney(currencySymbol, trip.fare),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoPill(
                    icon = Icons.Rounded.Straighten,
                    text = stringResource(R.string.value_km, trip.distanceKm),
                )
                InfoPill(
                    icon = Icons.Rounded.Timer,
                    text = stringResource(R.string.value_minutes, trip.durationMinutes),
                )
                InfoPill(
                    icon = Icons.Rounded.LocalGasStation,
                    text = formatMoney(currencySymbol, trip.estimatedCost),
                )
            }
        }
    }
}

@Composable
private fun InfoPill(
    icon: ImageVector,
    text: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
            )
        }
    }
}

@ThemePreviews
@Composable
private fun TripCardPreview() {
    TripProfitTheme(dynamicColor = false) {
        Surface {
            TripCard(
                trip = Trip(
                    id = 1L,
                    timestampMillis = 1_700_000_000_000L,
                    platformName = "Sample ride",
                    vehicleType = VehicleType.CAR,
                    fare = 12.5,
                    distanceKm = 6.2,
                    durationMinutes = 18,
                    estimatedCost = 4.1,
                ),
                currencySymbol = "\$",
                minProfitPerKm = 1.0,
                onDelete = {},
                modifier = Modifier.padding(16.dp),
            )
        }
    }
}
