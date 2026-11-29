package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.BloodRequestRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/** L'hôpital accepte (accept = true) ou refuse (accept = false) un donneur. */
class ReviewResponseUseCase @Inject constructor(
    private val requestRepository: BloodRequestRepository
) {
    operator fun invoke(responseId: String, accept: Boolean): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            requestRepository.reviewResponse(responseId, accept)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}