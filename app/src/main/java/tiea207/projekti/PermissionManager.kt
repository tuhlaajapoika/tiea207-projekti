package tiea207.projekti

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Manages permission state for the application.
 * It provides a single StateFlow of [PermissionState] that the UI layer can observe and react to
 * permission changes for location, notifications, etc.
 *
 * @param context The application context.
 */
class PermissionManager(private val context: Context) {

    private val _permissionState = MutableStateFlow(
        PermissionState(
            hasLocationPermission = hasLocationPermission(),
            hasNotificationPermission = hasNotificationPermission()
        )
    )

    val permissionState: StateFlow<PermissionState> = _permissionState.asStateFlow()

    /**
     * Checks if the app has been granted location permissions.
     * @return True if the app has granted location permissions, false otherwise.
     */
    private fun hasLocationPermission(): Boolean {
        val fineLocationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val coarseLocationGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        // Fine location is required for the recording feature.
        return fineLocationGranted && coarseLocationGranted
    }


    /**
     * Checks if the app has been granted notification permissions.
     * This is only required for Android 13 (API 33) and above.
     * @return True if the app has granted notification permissions, false otherwise.
     */
    private fun hasNotificationPermission(): Boolean {
        // For versions below Android 13, permission is granted by default.
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            return true
        }
        // For Android 13+, we must check the specific permission.
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Updates the permission state based on the results from a permission request dialog.
     * @param result A map of permission names to their granted status.
     */
    fun onPermissionResult(result: Map<String, Boolean>) { // TODO: utilise result parameter or just test everything?
        _permissionState.update { currentState ->
            currentState.copy(
                hasLocationPermission = hasLocationPermission(),
                hasNotificationPermission = hasNotificationPermission()
            )
        }
    }

    /**
     * Returns a list of permissions that still need to be requested from the user.
     * This can be used to dynamically build the permission request.
     * @return An array of missing permissions.
     */
    fun getMissingPermissions(): Array<String> {
        val missing = mutableListOf<String>()

        if (!hasLocationPermission()) {
            missing.add(Manifest.permission.ACCESS_FINE_LOCATION)
            missing.add(Manifest.permission.ACCESS_COARSE_LOCATION)
        }

        if (!hasNotificationPermission()) {
            // Only add the notification permission if on the correct Android version or higher
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                missing.add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        return missing.toTypedArray()
    }
}