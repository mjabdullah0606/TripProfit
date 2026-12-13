package com.tripprofit.app.presentation.history

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripprofit.app.core.util.stateInWhileSubscribed
import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.model.Trip
import com.tripprofit.app.domain.repository.SettingsRepository
import com.tripprofit.app.domain.usecase.ClearTripsUseCase
import com.tripprofit.app.domain.usecase.DeleteTripUseCase
import com.tripprofit.app.domain.usecase.GetTripsUseCase
import com.tripprofit.app.domain.usecase.SaveTripUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Immutable state of the history screen.
 */
@Immutable
data class HistoryUiState(
    val isLoading: Boolean = true,
    val trips: List<Trip> = emptyList(),
    val minProfitPerKm: Double = 0.0,
    val currencySymbol: String = AppSettings.DEFAULT_CURRENCY_SYMBOL,
)

/**
 * Exposes the trip list as a single [HistoryUiState] stream and handles delete, undo and clear.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    getTrips: GetTripsUseCase,
    private val deleteTrip: DeleteTripUseCase,
    private val saveTrip: SaveTripUseCase,
    private val clearTrips: ClearTripsUseCase,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> = combine(
        getTrips(),
        settingsRepository.settings,
    ) { trips, settings ->
        HistoryUiState(
            isLoading = false,
            trips = trips,
            minProfitPerKm = settings.minProfitPerKm,
            currencySymbol = settings.currencySymbol,
        )
    }.stateInWhileSubscribed(viewModelScope, HistoryUiState())

    fun onDeleteTrip(trip: Trip) {
        viewModelScope.launch { deleteTrip(trip.id) }
    }

    /** Restores a trip deleted a moment ago; it keeps its original id and position. */
    fun onUndoDelete(trip: Trip) {
        viewModelScope.launch { saveTrip(trip) }
    }

    fun onClearAll() {
        viewModelScope.launch { clearTrips() }
    }
}
