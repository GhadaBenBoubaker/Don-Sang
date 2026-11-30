package com.example.blooddonation.data.data_sources.remote.dto

import com.example.blooddonation.domain.models.HospitalPlace
import com.google.gson.annotations.SerializedName

/** Un lieu tel que Nominatim le renvoie en JSON. */
data class PlaceDto(
    @SerializedName("osm_type") val osmType: String?,
    @SerializedName("osm_id") val osmId: Long,
    val lat: String?,
    val lon: String?,
    val name: String?,
    val type: String?,
    @SerializedName("display_name") val displayName: String?
)

/** DTO -> modèle du domaine (comme toCoin() dans Crypto). */
fun PlaceDto.toHospitalPlace(): HospitalPlace {
    val full = displayName.orEmpty()
    return HospitalPlace(
        name = name?.takeIf { it.isNotBlank() } ?: full.substringBefore(","),
        address = full.substringAfter(", ", ""),
        type = type.orEmpty().replace("_", " "),
        latitude = lat?.toDoubleOrNull() ?: 0.0,
        longitude = lon?.toDoubleOrNull() ?: 0.0
    )
}