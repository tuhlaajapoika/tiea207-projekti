package tiea207.projekti.ui.state

/**
 * Class holding state of the location button.
 */
data class LocationButtonState(
    val isCenteredOnUser: Boolean = false,
    val isFineLocation: Boolean = false,
    val isLocationAvailable: Boolean = false,
    val isMyLocationEnabled: Boolean = false,
    val isMyLocationVisible: Boolean = false
)