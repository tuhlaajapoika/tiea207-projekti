package tiea207.projekti.services.cities

import kotlinx.serialization.Serializable

// Data classes for serializing JSON data
@Serializable
data class CityResponse(
    val code: String,
    val classificationItemNames: List<ClassificationItemNames> = emptyList()
)

@Serializable
data class ClassificationItemNames(
    val name: String
)