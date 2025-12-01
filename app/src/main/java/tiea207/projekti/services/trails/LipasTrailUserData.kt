package tiea207.projekti.services.trails

import tiea207.projekti.services.lipas.Marker

/**
 * This class is used to hold user's custom data temporarily during LIPAS network sync.
 *
 * @param id of the trail
 * @param favourite status if user has added to favourites
 * @param markers user's markers
 */
data class LipasTrailUserData(
    val id: Long,
    val favourite: Boolean?,
    val markers: List<Marker>?
)