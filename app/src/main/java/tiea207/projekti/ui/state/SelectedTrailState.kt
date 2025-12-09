package tiea207.projekti.ui.state

import tiea207.projekti.services.trails.Trail

/**
 * Represents the state of a selected trail event.
 *
 * @param trail The trail that was selected. Can be null if no trail is selected or the event has been consumed.
 * @param isConsumed A flag to indicate if the camera-move action for this selection has been handled.
 */
data class SelectedTrailState(
    val trail: Trail? = null,
    val isConsumed: Boolean = true // Default to true (no active, unhandled selection)
)