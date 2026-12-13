package com.tripprofit.app.domain.model

/** How the app chooses between its light and dark color schemes. */
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK;

    companion object {
        val DEFAULT: ThemeMode = SYSTEM

        fun fromStorageValue(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: DEFAULT
    }
}
