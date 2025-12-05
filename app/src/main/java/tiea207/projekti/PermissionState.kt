package tiea207.projekti

/**
 * Class for holding the state of the app's permissions.
 *
 * @param hasLocationPermission Whether the app has location permissions.
 * @param hasNotificationPermission Whether the app has notification permissions.
 */
data class PermissionState(
    val hasLocationPermission: Boolean,
    val hasNotificationPermission: Boolean
)