package tiea207.projekti.ui.state

import tiea207.projekti.services.trails.Trail
import tiea207.projekti.utils.SortKeys

data class FilterState(
    val allTrails: List<Trail>,
    val query: String,
    val onlyFavourites: Boolean,
    val sortKey: SortKeys,
    val isAscending: Boolean
)