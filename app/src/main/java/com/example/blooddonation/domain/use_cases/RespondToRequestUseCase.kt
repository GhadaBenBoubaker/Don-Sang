package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.data.repositories.DonorRepository
import com.example.blooddonation.domain.models.EligibilityStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
//un donneur répond à une demande, après vérification de son éligibilité et de la compatibilité
class RespondToRequestUseCase @Inject constructor(
    private val donorRepository: DonorRepository,
    private val requestRepository: BloodRequestRepository,
    private val checkEligibility: CheckEligibilityUseCase
) {
    operator fun invoke(donorId: String, requestId: String): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            val donor = donorRepository.observeDonor(donorId).first()
                ?: throw IllegalStateException("Profil donneur introuvable")
            val request = requestRepository.observeOpenRequests().first()
                .firstOrNull { it.id == requestId }
                ?: throw IllegalStateException("Cette demande n'est plus disponible")

            val eligibility = checkEligibility(donor.lastDonationDate)
            if (eligibility is EligibilityStatus.NotEligible) {
                throw IllegalStateException(
                    "Vous pourrez donner à nouveau dans ${eligibility.daysRemaining} jours"
                )
            }
            if (!donor.bloodType.canDonateTo(request.bloodType)) {
                throw IllegalStateException("Votre groupe sanguin n'est pas compatible")
            }

            requestRepository.respondToRequest(requestId, donor)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}