package com.tripprofit.app.core.permission

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Reads the state of the special permissions TripProfit needs and builds the system-settings
 * intents that let the user grant them. It never starts an activity itself.
 */
@Singleton
class PermissionHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun currentState(): PermissionState = PermissionState(
        overlayGranted = hasOverlayPermission(),
        accessibilityEnabled = isAccessibilityServiceEnabled(),
        notificationsGranted = areNotificationsEnabled(),
    )

    /** True when the user allowed "Display over other apps" for this app. */
    fun hasOverlayPermission(): Boolean = Settings.canDrawOverlays(context)

    /** True when notifications are allowed (covers the Android 13+ runtime permission as well). */
    fun areNotificationsEnabled(): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /** True when this app's accessibility service is switched on in system settings. */
    fun isAccessibilityServiceEnabled(): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        ).orEmpty()
        if (enabledServices.isBlank()) return false

        val expected = ComponentName(context, ACCESSIBILITY_SERVICE_CLASS)
        return enabledServices
            .split(ENABLED_SERVICES_SEPARATOR)
            .any { ComponentName.unflattenFromString(it) == expected }
    }

    fun overlaySettingsIntent(): Intent = Intent(
        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
        Uri.parse("package:${context.packageName}"),
    )

    fun accessibilitySettingsIntent(): Intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)

    fun notificationSettingsIntent(): Intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)

    fun appDetailsSettingsIntent(): Intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    )

    companion object {
        /** Fully qualified name of the accessibility service class declared in the manifest. */
        const val ACCESSIBILITY_SERVICE_CLASS =
            "com.tripprofit.app.service.TripProfitAccessibilityService"

        private const val ENABLED_SERVICES_SEPARATOR = ':'
    }
}
