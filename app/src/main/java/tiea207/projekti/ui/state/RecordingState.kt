package tiea207.projekti.ui.state

import tiea207.projekti.feature.markers.Coordinates
import tiea207.projekti.feature.markers.Marker

/**
 * Represents the complete, immutable state of a single recording session.
 *
 * @param isRecording Flag indicating if the recording is currently active.
 * @param routePoints The list of geographic coordinates that make up the trail's path.
 * @param markers The list of user-added markers along the route.
 * @param totalDistance The total distance traveled in meters.
 * @param time The elapsed time in seconds.
 */
data class RecordingState(
    val isRecording: Boolean = false,
    val isPaused: Boolean = false,
    val routePoints: List<Coordinates> = emptyList(),
    val markers: List<Marker> = emptyList(),
    val totalDistance: Float = 0f,
    val time: Int = 0
)