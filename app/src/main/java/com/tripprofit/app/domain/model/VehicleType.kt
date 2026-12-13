package com.tripprofit.app.domain.model

/** Vehicle classes a driver can operate. The enum [name] is the persisted representation. */
enum class VehicleType {
    ELECTRIC_BIKE,
    MOTORCYCLE,
    CAR,
    TUK_TUK;

    companion object {
        val DEFAULT: VehicleType = CAR

        /** Restores a stored value, falling back to [DEFAULT] for unknown or missing input. */
        fun fromStorageValue(value: String?): VehicleType =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
