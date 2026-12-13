package com.tripprofit.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tripprofit.app.presentation.common.PermissionActions
import com.tripprofit.app.core.permission.PermissionHelper
import com.tripprofit.app.presentation.MainViewModel
import com.tripprofit.app.presentation.TripProfitApp
import com.tripprofit.app.presentation.theme.TripProfitTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * Single-activity host. Owns the Compose content, the notification permission launcher and the
 * system-settings intents for overlay and accessibility access, and refreshes the permission
 * snapshot every time the user returns to the app.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var permissionHelper: PermissionHelper

    private val mainViewModel: MainViewModel by viewModels()

    private val notificationPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            onNotificationPermissionResult(granted)
        }

    private val permissionActions = PermissionActions(
        onRequestOverlay = ::requestOverlayPermission,
        onRequestAccessibility = ::requestAccessibilityPermission,
        onRequestNotifications = ::requestNotificationPermission,
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            val settings by mainViewModel.settings.collectAsStateWithLifecycle()
            val permissionState by mainViewModel.permissionState.collectAsStateWithLifecycle()

            // Wait for the first settings value so the saved theme is applied from the first frame.
            settings?.let { appSettings ->
                TripProfitTheme(
                    themeMode = appSettings.themeMode,
                    dynamicColor = appSettings.useDynamicColor,
                ) {
                    TripProfitApp(
                        permissionState = permissionState,
                        permissionActions = permissionActions,
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // The user may have granted or revoked a permission in system settings.
        mainViewModel.refreshPermissions()
    }

    private fun requestOverlayPermission() {
        openSystemSettings(permissionHelper.overlaySettingsIntent())
    }

    private fun requestAccessibilityPermission() {
        openSystemSettings(permissionHelper.accessibilitySettingsIntent())
    }

    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !mainViewModel.notificationsPermanentlyDenied
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openSystemSettings(permissionHelper.notificationSettingsIntent())
        }
    }

    private fun onNotificationPermissionResult(granted: Boolean) {
        if (!granted &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !shouldShowRequestPermissionRationale(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            // Denied without a rationale: the system will not show the dialog again.
            mainViewModel.onNotificationPermissionPermanentlyDenied()
        }
        mainViewModel.refreshPermissions()
    }

    /** Opens [intent], falling back to this app's details page when the screen is unavailable. */
    private fun openSystemSettings(intent: Intent) {
        try {
            startActivity(intent)
        } catch (ignored: ActivityNotFoundException) {
            try {
                startActivity(permissionHelper.appDetailsSettingsIntent())
            } catch (ignoredAgain: ActivityNotFoundException) {
                Toast.makeText(this, R.string.error_settings_unavailable, Toast.LENGTH_LONG).show()
            }
        }
    }
}
