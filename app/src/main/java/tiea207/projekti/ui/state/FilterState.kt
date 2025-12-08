package tiea207.projekti.ui.state

import tiea207.projekti.services.trails.Trail
import tiea207.projekti.utils.SortKeys

data class FilterState(
    val allTrails: List<Trail> = emptyList(),
    val query: String = "",
    val onlyFavourites: Boolean = false,
    val sortKey: SortKeys = SortKeys.NAME,
    val isAscending: Boolean = true
)