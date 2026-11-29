package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(userId: String, name: String, city: String): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            if (name.isBlank()) throw IllegalArgumentException("Le nom est obligatoire")
            if (city.isBlank()) throw IllegalArgumentException("La ville est obligatoire")
            authRepository.updateProfile(userId, name.trim(), city.trim())
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}