package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Urgency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class PublishRequestUseCase @Inject constructor(
    private val requestRepository: BloodRequestRepository
) {
    operator fun invoke(
        hospital: AppUser,
        bloodType: BloodType?,
        unitsNeeded: Int?,
        urgency: Urgency,
        city: String
    ): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            if (bloodType == null) throw IllegalArgumentException("Choisissez un groupe sanguin")
            if (unitsNeeded == null || unitsNeeded !in 1..20) {
                throw IllegalArgumentException("Quantité : entre 1 et 20 poches")
            }
            if (city.isBlank()) throw IllegalArgumentException("La ville est obligatoire")
            requestRepository.publishRequest(
                hospitalId = hospital.id,
                hospitalName = hospital.name,
                bloodType = bloodType,
                unitsNeeded = unitsNeeded,
                urgency = urgency,
                city = city.trim()
            )
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}