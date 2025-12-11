package tiea207.projekti.ui.state

import tiea207.projekti.services.trails.Trail
import tiea207.projekti.utils.SortKeys

/**
 * Data class representing the state of the filter screen. Currently used as a workaround for # filteredTrails
 *
 * @property allTrails The list of all trails.
 * @property query The current search query.
 * @property onlyFavourites Whether to show only favourite trails.
 * @property sortKey The current sort key.
 * @property isAscending Whether the sort order is ascending.
 */
data class FilterState(
    val allTrails: List<Trail> = emptyList(),
    val query: String = "",
    val onlyFavourites: Boolean = false,
    val sortKey: SortKeys = SortKeys.NAME,
    val isAscending: Boolean = true,
    val distanceRange: ClosedFloatingPointRange<Float> = 0f..50f
)