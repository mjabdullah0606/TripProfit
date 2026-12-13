package com.tripprofit.app.domain.model

/**
 * The single place that decides which packages the accessibility service may read.
 *
 * The user's list is a request, not a guarantee: [effectivePackages] removes invalid entries,
 * this app's own package and security-sensitive system packages before anything is observed.
 */
object ObservedPackagePolicy {

    /** Upper bound for the user's list, so the system-level filter and the settings stay small. */
    const val MAX_PACKAGES = 25

    /** System screens where permissions are granted or installs are approved. Never observed. */
    private val PROTECTED_PACKAGES: Set<String> = setOf(
        "com.android.settings",
        "com.android.systemui",
        "com.android.packageinstaller",
        "com.google.android.packageinstaller",
        "com.android.permissioncontroller",
        "com.google.android.permissioncontroller",
    )

    fun isProtected(packageName: String): Boolean = packageName in PROTECTED_PACKAGES

    /** Filters [configured] down to the packages that may really be read. */
    fun effectivePackages(configured: Set<String>, ownPackage: String): Set<String> =
        configured.filterTo(LinkedHashSet<String>()) { name ->
            name != ownPackage && AndroidPackageName.isValid(name) && !isProtected(name)
        }
}
