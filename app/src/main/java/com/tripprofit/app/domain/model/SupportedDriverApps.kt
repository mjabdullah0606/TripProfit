package com.tripprofit.app.domain.model

/**
 * Catalog of well-known driver apps shown as toggles in Settings. Every entry goes through the same
 * [AndroidPackageName] and [ObservedPackagePolicy] checks as a custom package.
 *
 * To support another app, add one entry here. Apps not listed can still be added from the
 * advanced custom option.
 */
object SupportedDriverApps {

    val all: List<SupportedDriverApp> = listOf(
        SupportedDriverApp(packageName = "com.ubercab.driver", displayName = "Uber Driver"),
        SupportedDriverApp(packageName = "com.lyft.android.driver", displayName = "Lyft Driver"),
        SupportedDriverApp(packageName = "com.grabtaxi.driver2", displayName = "Grab Driver"),
        SupportedDriverApp(packageName = "ee.mtakso.driver", displayName = "Bolt Driver"),
        SupportedDriverApp(packageName = "sinet.startup.inDriver", displayName = "inDrive"),
    )

    val packageNames: Set<String> = all.mapTo(LinkedHashSet<String>()) { app -> app.packageName }
}
