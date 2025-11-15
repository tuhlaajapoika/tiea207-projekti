package tiea207.projekti.services

import androidx.room.TypeConverter
import kotlinx.serialization.json.Json
import tiea207.projekti.services.lipas.Feature
import tiea207.projekti.services.lipas.Geometry
import tiea207.projekti.services.lipas.Location
import tiea207.projekti.services.lipas.Marker
import tiea207.projekti.services.lipas.Properties

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromProperties(value: Properties?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toProperties(value: String?): Properties? {
        return value?.let { json.decodeFromString<Properties>(it) }
    }

    @TypeConverter
    fun fromLocation(value: Location?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toLocation(value: String?): Location? {
        return value?.let { json.decodeFromString<Location>(it) }
    }

    @TypeConverter
    fun fromFeatureList(value: List<Feature>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toFeatureList(value: String?): List<Feature>? {
        return value?.let { json.decodeFromString<List<Feature>>(it) }
    }

    @TypeConverter
    fun fromGeometry(value: Geometry?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toGeometry(value: String?): Geometry? {
        return value?.let { json.decodeFromString<Geometry>(it) }
    }

    @TypeConverter
    fun fromCoordinates(value: List<List<Double>>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toCoordinates(value: String?): List<List<Double>>? {
        return value?.let { json.decodeFromString<List<List<Double>>>(it) }
    }

    // Converters for Marker list used by Trail/LipasTrail
    @TypeConverter
    fun fromMarkerList(value: List<Marker>?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toMarkerList(value: String?): List<Marker>? {
        return value?.let { json.decodeFromString<List<Marker>>(it) }
    }
}