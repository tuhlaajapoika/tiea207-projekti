package tiea207.projekti.services.trails

import tiea207.projekti.services.lipas.CityCode
import tiea207.projekti.services.lipas.Feature
import tiea207.projekti.services.lipas.Geometries
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Properties
import java.util.UUID

/**
 * Factory helpers for creating Trail instances.
 *
 * This class exists for legacy uses; prefer using [LocalTrail.createTrail] directly.
 */
@Deprecated("Use LocalTrail.CreateTrail or LipasTrail.CreateTrail instead")
class TrailFactory {
    companion object {
        /**
         * Create a LocalTrail instance for testing or compatibility.
         *
         * @deprecated Use [LocalTrail.createTrail] instead
         */
        @JvmStatic
        @Deprecated("Use LocalTrail.CreateTrail instead")
        fun createLocalTrail(
            name: String,
            routeLength: Double = 0.0,
            geometry: Geometry,
            cityCode: String? = null,
            owner: String = "User",
            id: Long = 0,
        ): LocalTrail {
            val properties = Properties(routeLength = routeLength)
            val location = Location(
                geometries = Geometries(listOf(Feature(geometry))),
                city = CityCode(cityCode)
            )
            val id = if (id != 0.toLong()) id else UUID.randomUUID().mostSignificantBits

            return LocalTrail(
                id,
                name,
                properties,
                location,
                cityCode = cityCode,
                owner,
                markers = null,
                favourite = false
            )
        }
    }
}