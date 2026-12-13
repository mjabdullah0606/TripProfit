package com.tripprofit.app.presentation.overlay

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.tripprofit.app.presentation.theme.TripProfitTheme

/**
 * Content of the overlay window. It applies the app theme and the user's size setting, then draws
 * [OverlayCard]. Nothing is drawn until the first state arrives, and the card only recomposes when
 * the state actually changes.
 *
 * The size setting scales the density, which scales every dp and sp value of the card together.
 */
@Composable
fun OverlayRoot(viewModel: OverlayViewModel) {
    val state by viewModel.uiState.collectAsState()

    state?.let { current ->
        TripProfitTheme(
            themeMode = current.themeMode,
            dynamicColor = current.useDynamicColor,
        ) {
            val baseDensity = LocalDensity.current
            val scaledDensity = remember(baseDensity, current.sizeScale) {
                Density(
                    density = baseDensity.density * current.sizeScale,
                    fontScale = baseDensity.fontScale,
                )
            }
            CompositionLocalProvider(LocalDensity provides scaledDensity) {
                OverlayCard(
                    state = current,
                    onToggleExpanded = viewModel::onToggleExpanded,
                    onToggleLock = viewModel::onToggleLock,
                    onClose = viewModel::onClose,
                )
            }
        }
    }
}
