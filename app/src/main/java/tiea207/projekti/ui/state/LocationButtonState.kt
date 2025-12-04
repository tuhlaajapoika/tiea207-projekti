package tiea207.projekti.ui.state

/**
 * Class holding state of the location button.
 * @property isCenteredOnUser If position is centered on the user's location.
 * @property isFollowing If the camera position should follow the user's location.
 * @property isLocationAvailable If the location is available.
 * @property isMyLocationEnabled If location is enabled by user (for eg. turn on or off).
 * @property isPressed Whether the button is pressed (an action is in progress).
 */
data class LocationButtonState(
    val isCenteredOnUser: Boolean = false,
//    val isCoarseLocation: Boolean = false,
//    val isFineLocation: Boolean = false,
    val isFollowing: Boolean = false,
    val isLocationAvailable: Boolean = false,
    val isMyLocationEnabled: Boolean = false,
    val isPressed: Boolean = false
)