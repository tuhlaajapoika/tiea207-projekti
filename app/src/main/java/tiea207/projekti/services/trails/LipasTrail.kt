package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties

/**
 * Room entity representing a trail sourced from Lipas data.
 *
 * @param id numeric identifier for the trail (mapped to base `Trail` id)
 * @param name optional human-readable name for the trail
 * @param properties optional Lipas `Properties` containing metadata like route length
 * @param location optional Lipas `Location` holding geometric information
 * @param cityCode An optional identifier for the city where the trail is located.
 * @param owner optional owner or creator identifier
 * @param favourite optional flag indicating whether the trail is marked as a favorite
 * @param markers optional list of Lipas `Marker` associated with this trail
 */
@Entity
data class LipasTrail(
    @PrimaryKey override val id: Long,
    @ColumnInfo(name = "name") override val name: String?,
    @ColumnInfo(name = "properties") override val properties: Properties?,
    @ColumnInfo(name = "location") override val location: Location?,
    @ColumnInfo(name = "city_code") override val cityCode: String?,
    @ColumnInfo(name = "owner") override val owner: String?,
    @ColumnInfo(name = "favourite") override val favourite: Boolean?,
    @ColumnInfo(name = "markers") override val markers: List<Marker>?
) : Trail

// Data class can create shallow copies with LipasTrail.copy()
