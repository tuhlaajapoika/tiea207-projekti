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
        @JvmStatic
        fun createLocalTrail(
            name: String,
            routeLength: Double = 0.0,
            geometry: Geometry,
            owner: String = "User",
            id: Long = 0,
        ): LocalTrail {
            val properties = Properties(routeLength = routeLength)
            val location = Location(geometries = Geometries(listOf(Feature(geometry))))
            val id = if (id != 0.toLong()) id else UUID.randomUUID().mostSignificantBits

            return LocalTrail(id, name, properties, location, owner, favourite = false)
        }
    }
}