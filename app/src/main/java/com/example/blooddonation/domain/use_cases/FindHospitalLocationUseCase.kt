package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.data_sources.remote.dto.toHospitalPlace
import com.example.blooddonation.data.repositories.PlaceRepository
import com.example.blooddonation.domain.models.HospitalPlace
import com.google.gson.JsonParseException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

/** Trouve la position GPS d'un hôpital à partir de son nom et de sa ville. */
class FindHospitalLocationUseCase @Inject constructor(
    private val repository: PlaceRepository
) {
    operator fun invoke(hospitalName: String, city: String): Flow<Resource<HospitalPlace>> = flow {
        try {
            emit(Resource.Loading())
            // 1) on cherche "nom + ville" ; 2) si rien, on réessaie avec le nom seul
            var places = repository.searchPlaces("${hospitalName.trim()} ${city.trim()}")
            if (places.isEmpty()) {
                places = repository.searchPlaces(hospitalName.trim())
            }
            val place = places.firstOrNull()?.toHospitalPlace()
            if (place == null) {
                emit(Resource.Error("Hôpital introuvable sur la carte"))
            } else {
                emit(Resource.Success(place))
            }
        } catch (e: HttpException) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur HTTP"))
        } catch (e: IOException) {
            emit(Resource.Error("Vérifie ta connexion internet"))
        } catch (e: JsonParseException) {
            emit(Resource.Error("Réponse inattendue du serveur"))
        }
    }
}