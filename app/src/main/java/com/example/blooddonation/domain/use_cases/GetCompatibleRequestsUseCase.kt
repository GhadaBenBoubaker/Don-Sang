package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.data.repositories.DonorRepository
import com.example.blooddonation.domain.models.BloodRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
//les alertes compatibles avec le groupe
class GetCompatibleRequestsUseCase @Inject constructor(
    private val donorRepository: DonorRepository,
    private val requestRepository: BloodRequestRepository
) {
    operator fun invoke(donorId: String): Flow<List<BloodRequest>> =
        combine(
            donorRepository.observeDonor(donorId),
            requestRepository.observeOpenRequests()
        ) { donor, requests ->
            if (donor == null) {
                emptyList()
            } else {
                requests
                    .filter { donor.bloodType.canDonateTo(it.bloodType) }
                    .sortedWith(
                        compareByDescending<BloodRequest> { it.urgency.ordinal }
                            .thenByDescending { it.createdAt }
                    )
            }
        }
}