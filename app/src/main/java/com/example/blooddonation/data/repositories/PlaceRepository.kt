package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.remote.dto.PlaceDto

/** Comme CoinRepository : le repository renvoie les DTO, le use case les convertit. */
interface PlaceRepository {
    suspend fun searchPlaces(query: String): List<PlaceDto>
}