package com.tripprofit.app.presentation.common

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricBike
import androidx.compose.material.icons.rounded.ElectricRickshaw
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.ui.graphics.vector.ImageVector
import com.tripprofit.app.R
import com.tripprofit.app.domain.model.ThemeMode
import com.tripprofit.app.domain.model.VehicleType

val VehicleType.icon: ImageVector
    get() = when (this) {
        VehicleType.ELECTRIC_BIKE -> Icons.Rounded.ElectricBike
        VehicleType.MOTORCYCLE -> Icons.Rounded.TwoWheeler
        VehicleType.CAR -> Icons.Rounded.DirectionsCar
        VehicleType.TUK_TUK -> Icons.Rounded.ElectricRickshaw
    }

@get:StringRes
val VehicleType.labelRes: Int
    get() = when (this) {
        VehicleType.ELECTRIC_BIKE -> R.string.vehicle_electric_bike
        VehicleType.MOTORCYCLE -> R.string.vehicle_motorcycle
        VehicleType.CAR -> R.string.vehicle_car
        VehicleType.TUK_TUK -> R.string.vehicle_tuk_tuk
    }

@get:StringRes
val ThemeMode.labelRes: Int
    get() = when (this) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }
