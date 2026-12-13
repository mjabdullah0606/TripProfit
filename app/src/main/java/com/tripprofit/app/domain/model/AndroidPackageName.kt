package com.tripprofit.app.domain.model

/** Syntax rules for Android application ids such as `com.example.driver`. Matching is case-sensitive. */
object AndroidPackageName {

    const val MAX_LENGTH = 255

    private val FORMAT = Regex("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+")

    /** True when [value] is a syntactically valid package name with at least two segments. */
    fun isValid(value: String): Boolean = value.length <= MAX_LENGTH && FORMAT.matches(value)
}
