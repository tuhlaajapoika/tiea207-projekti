package tiea207.projekti.ui.state

/**
 * Class holding state of the location button.
 * @property isCenteredOnUser Whether the button is centered on the user's location.
 * @property isCoarseLocation Whether the app has coarse location permission.
 * @property isFineLocation Whether the app has fine location permission.
 * @property isLocationAvailable Whether the location is available.
 * @property isMyLocationEnabled Whether the location is enabled.
 * @property isMyLocationVisible Whether the location is visible.
 * @property isPressed Whether the button is pressed (an action is in progress).
 */
data class LocationButtonState(
    val isCenteredOnUser: Boolean = false,
    val isCoarseLocation: Boolean = false,
    val isFineLocation: Boolean = false,
    val isLocationAvailable: Boolean = false,
    val isMyLocationEnabled: Boolean = false,
    val isMyLocationVisible: Boolean = false,
    val isPressed: Boolean = false
)