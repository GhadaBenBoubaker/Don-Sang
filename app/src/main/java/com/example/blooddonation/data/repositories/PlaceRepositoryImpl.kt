package com.example.blooddonation.data.repositories

import com.example.blooddonation.data.data_sources.remote.NominatimApi
import com.example.blooddonation.data.data_sources.remote.dto.PlaceDto
import javax.inject.Inject

class PlaceRepositoryImpl @Inject constructor(
    private val api: NominatimApi
) : PlaceRepository {

    override suspend fun searchPlaces(query: String): List<PlaceDto> = api.searchPlaces(query)
}