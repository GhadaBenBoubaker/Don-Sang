package com.example.blooddonation.data.data_sources.local.entities

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.blooddonation.data.data_sources.remote.dto.PlaceDto

/**
 * Table "place_cache" : mémorise le résultat d'une recherche Nominatim.
 * "searchText" = le texte cherché (ex : "hôpital charles nicolle tunis").
 * Une recherche renvoie jusqu'à 5 lieux, donc plusieurs lignes ont le même searchText.
 */
@Entity(tableName = "place_cache", indices = [Index("searchText")])
data class PlaceCacheEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,   // 0 = Room génère l'id
    val searchText: String,
    val osmType: String?,
    val osmId: Long,
    val lat: String?,
    val lon: String?,
    val name: String?,
    val type: String?,
    val displayName: String?
)

/** DTO (reçu de l'API) -> entité à enregistrer. */
fun PlaceDto.toCacheEntity(searchText: String) = PlaceCacheEntity(
    searchText = searchText,
    osmType = osmType,
    osmId = osmId,
    lat = lat,
    lon = lon,
    name = name,
    type = type,
    displayName = displayName
)

/** Entité -> DTO : le reste de l'app (use case, mapper toHospitalPlace) ne voit aucune différence. */
fun PlaceCacheEntity.toDto() = PlaceDto(
    osmType = osmType,
    osmId = osmId,
    lat = lat,
    lon = lon,
    name = name,
    type = type,
    displayName = displayName
)