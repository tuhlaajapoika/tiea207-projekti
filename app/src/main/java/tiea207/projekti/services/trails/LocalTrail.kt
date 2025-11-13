package tiea207.projekti.services.trails

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Properties

@Entity
data class LocalTrail(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "name") val name: String?,
    @ColumnInfo(name = "properties") val properties: Properties?,
    @ColumnInfo(name = "location") val location: Location?,
    @ColumnInfo(name = "owner") val owner: String? = "User",
    @ColumnInfo(name = "favourite") val favourite: Boolean? = false
)
