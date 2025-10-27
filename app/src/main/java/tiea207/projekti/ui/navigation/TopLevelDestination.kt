package tiea207.projekti.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.FiberManualRecord
import androidx.compose.material.icons.filled.Search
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
    SEARCH("search", "Search", Icons.Default.Search, "Search"),
    RECORD("record", "Record", Icons.Default.FiberManualRecord, "Record"),
    TRAIL_LIST("trail_list", "List", Icons.AutoMirrored.Filled.List, "Trail list")
}