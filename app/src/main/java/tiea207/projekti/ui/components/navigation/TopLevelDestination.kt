package tiea207.projekti.ui.components.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsWalk
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.outlined.Map
import androidx.compose.ui.graphics.vector.ImageVector

/**
 * Represents the primary top-level navigation destinations within the application.
 *
 * This class defines main screens used for a navigation bar, a navigation rail etc.
 */
enum class TopLevelDestination(
    val route: String,
    var label: String,
    val icon: ImageVector,
    val contentDescription: String
) {
    LOCAL_TRAILS(
        "local_trails",
        "Omat reitit",
        Icons.AutoMirrored.Filled.DirectionsWalk,
        "Omat reitit"
    ),
    RECORD("record", "Kartta", Icons.Outlined.Map, "Kartta"),
    TRAIL_LIST("trail_list", "Valmiit reitit", Icons.AutoMirrored.Filled.List, "Valmiit reitit")
}