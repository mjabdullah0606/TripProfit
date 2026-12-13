package com.tripprofit.app.domain.model

/** Outcome of trying to add an app to the observed list. */
enum class AddObservedPackageResult {
    ADDED,
    INVALID_FORMAT,
    PROTECTED_PACKAGE,
    ALREADY_PRESENT,
    LIMIT_REACHED,
}
