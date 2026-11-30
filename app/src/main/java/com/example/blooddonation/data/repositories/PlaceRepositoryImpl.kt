package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.local.dao.PlaceDao
import com.example.blooddonation.data.data_sources.local.entities.toCacheEntity
import com.example.blooddonation.data.data_sources.local.entities.toDto
import com.example.blooddonation.data.data_sources.remote.NominatimApi
import com.example.blooddonation.data.data_sources.remote.dto.PlaceDto
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/**
 * Recherche d'un lieu : on essaie l'API, et on mémorise la réponse dans Room.
 * Si l'API échoue (pas de réseau, serveur en erreur), on renvoie la dernière réponse mémorisée.
 * Le use case reçoit toujours des PlaceDto : il n'a rien à changer.
 */
class PlaceRepositoryImpl @Inject constructor(
    private val api: NominatimApi,
    private val dao: PlaceDao
) : PlaceRepository {

    override suspend fun searchPlaces(query: String): List<PlaceDto> {
        // Clé de cache normalisée : "Charles Nicolle " et "charles nicolle" = même recherche
        val key = query.trim().lowercase()

        // Appelée si l'API échoue : renvoie la copie locale, ou relance l'erreur s'il n'y en a pas
        suspend fun fromCache(error: Exception): List<PlaceDto> {
            val cached = dao.getBySearchText(key)
            if (cached.isEmpty()) throw error
            return cached.map { it.toDto() }
        }

        return try {
            val places = api.searchPlaces(query)
            dao.replace(key, places.map { it.toCacheEntity(key) })   // on mémorise pour la prochaine fois
            places
        } catch (e: IOException) {          // pas de connexion
            fromCache(e)
        } catch (e: HttpException) {        // erreur serveur (ex : 429 trop de requêtes)
            fromCache(e)
        }
    }
}