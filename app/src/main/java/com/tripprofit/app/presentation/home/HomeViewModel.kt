package com.tripprofit.app.presentation.home

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tripprofit.app.core.util.startOfTodayMillis
import com.tripprofit.app.core.util.stateInWhileSubscribed
import com.tripprofit.app.domain.model.AppSettings
import com.tripprofit.app.domain.model.ScreenReaderStatus
import com.tripprofit.app.domain.model.TripSummary
import com.tripprofit.app.domain.model.VehicleType
import com.tripprofit.app.domain.repository.SettingsRepository
import com.tripprofit.app.domain.usecase.GetSummarySinceUseCase
import com.tripprofit.app.domain.usecase.ObserveScreenReaderStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

/** Immutable state of the home screen: today's totals, vehicle and cost settings, reader status. */
@Immutable
data class HomeUiState(
    val isLoading: Boolean = true,
    val summary: TripSummary = TripSummary.Empty,
    val vehicleType: VehicleType = VehicleType.DEFAULT,
    val costPerKm: Double = 0.0,
    val minProfitPerKm: Double = 0.0,
    val currencySymbol: String = AppSettings.DEFAULT_CURRENCY_SYMBOL,
    val screenReader: ScreenReaderStatus = ScreenReaderStatus(),
)

/** Combines today's trip totals, the user's settings and the screen-reader status into [HomeUiState]. */
@HiltViewModel
class HomeViewModel @Inject constructor(
    getSummarySince: GetSummarySinceUseCase,
    settingsRepository: SettingsRepository,
    observeScreenReaderStatus: ObserveScreenReaderStatusUseCase,
) : ViewModel() {

    private val dayStartMillis = MutableStateFlow(startOfTodayMillis())

    @OptIn(ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<HomeUiState> = combine(
        dayStartMillis.flatMapLatest { since -> getSummarySince(since) },
        settingsRepository.settings,
        observeScreenReaderStatus(),
    ) { summary, settings, readerStatus ->
        HomeUiState(
            isLoading = false,
            summary = summary,
            vehicleType = settings.vehicleType,
            costPerKm = settings.costPerKm,
            minProfitPerKm = settings.minProfitPerKm,
            currencySymbol = settings.currencySymbol,
            screenReader = readerStatus,
        )
    }.stateInWhileSubscribed(viewModelScope, HomeUiState())

    /** Re-evaluates "today" so the summary rolls over if the app stayed open past midnight. */
    fun onScreenResumed() {
        dayStartMillis.value = startOfTodayMillis()
    }
}
