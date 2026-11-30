package com.example.blooddonation.data.data_sources.remote

import com.example.blooddonation.data.data_sources.remote.dto.PlaceDto
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Query

/**
 * L'API REST OpenStreetMap, décrite comme CoinPaprikaApi dans l'exemple.
 * Nominatim exige un User-Agent qui identifie l'application.
 * countrycodes=tn limite la recherche à la Tunisie (change-le si besoin).
 */
interface NominatimApi {

    // Cherche un lieu par texte (par exemple "Hôpital Charles Nicolle Tunis")
    @Headers("User-Agent: SangVie/1.0 (projet etudiant)")
    @GET("search?format=jsonv2&limit=5&countrycodes=tn")
    suspend fun searchPlaces(@Query("q") query: String): List<PlaceDto>
}