package tiea207.projekti.services.trails

import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties

/**
 * Interface for LocalTrail and LipasTrail.
 *
 * @property id numeric identifier for the trail
 * @property name optional human-readable name for the trail
 * @property properties optional Lipas `Properties` containing metadata like route length
 * @property location optional Lipas `Location` holding geometric information
 * @property owner optional owner or creator identifier
 * @property favourite optional flag indicating whether the trail is marked as a favorite
 * @property markers optional list of Lipas `Marker` associated with this trail
 */
interface Trail {
    val id: Long
    val name: String?
    val properties: Properties?
    val location: Location?
    val cityCode: String?
    val owner: String?
    val favourite: Boolean?
    val markers: List<Marker>?
}