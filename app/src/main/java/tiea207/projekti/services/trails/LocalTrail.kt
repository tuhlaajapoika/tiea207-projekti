package tiea207.projekti.services.trails

import androidx.room.Entity
import tiea207.projekti.services.lipas.Feature
import tiea207.projekti.services.lipas.Geometries
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties
import java.util.UUID

@Entity
class LocalTrail(
    id: Long,
    name: String?,
    properties: Properties?,
    location: Location?,
    owner: String?,
    favourite: Boolean?,
    markers: List<Marker>? = emptyList()
) : Trail(
    id = id,
    name = name,
    properties = properties,
    location = location,
    owner = owner,
    favourite = favourite,
    markers = markers,
) {
    companion object {
        /**
         * Creates a new LocalTrail instance.
         *
         * @param name trail name (non-null)
         * @param routeLength total length of the route (defaults to 0.0)
         * @param geometry geometry used to build the trail location
         * @param owner owner of the trail (defaults to "User")
         * @param id OPTIONAL id; if 0 a random id will be generated
         * @return a new [LocalTrail] with `favourite` set to false
         */
        @JvmStatic
        fun createTrail(
            name: String,
            routeLength: Double = 0.0,
            geometry: Geometry = Geometry(),
            owner: String = "User",
            id: Long = 0,
        ): LocalTrail {
            val properties = Properties(routeLength = routeLength)
            val location = Location(geometries = Geometries(listOf(Feature(geometry))))
            val id = if (id != 0.toLong()) id else UUID.randomUUID().mostSignificantBits

            return LocalTrail(id, name, properties, location, owner, favourite = false)
        }
    }

    override fun copy(favourite: Boolean): Trail {
        return LocalTrail(
            id = this.id,
            name = this.name,
            properties = this.properties,
            location = this.location,
            owner = this.owner,
            favourite = favourite,
            markers = this.markers
        )
    }

}