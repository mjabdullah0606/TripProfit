package com.tripprofit.app.domain.model

/** User preferences persisted in DataStore. */
data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.DEFAULT,
    val useDynamicColor: Boolean = true,
    val vehicleType: VehicleType = VehicleType.DEFAULT,
    /** Running cost (fuel or energy, maintenance, wear) for each kilometre driven. */
    val costPerKm: Double = 0.0,
    /** Profit per kilometre below this value is flagged as low. */
    val minProfitPerKm: Double = 0.0,
    val currencySymbol: String = DEFAULT_CURRENCY_SYMBOL,
    /**
     * Packages the accessibility service may read. Every other app is ignored, so an empty set
     * means nothing is read at all. Entries are filtered by
     * [ObservedPackagePolicy.effectivePackages] before use.
     */
    val observedPackages: Set<String> = DEFAULT_OBSERVED_PACKAGES,
) {
    companion object {
        const val DEFAULT_CURRENCY_SYMBOL = "\$"

        /** Opt-in: nothing is observed until the user turns on at least one app. */
        val DEFAULT_OBSERVED_PACKAGES: Set<String> = emptySet()
    }
}
