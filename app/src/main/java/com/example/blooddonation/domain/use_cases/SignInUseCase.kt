package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.domain.models.AppUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(email: String, password: String): Flow<Resource<AppUser>> = flow {
        try {
            emit(Resource.Loading())
            if (email.isBlank() || password.isBlank()) {
                throw IllegalArgumentException("Email et mot de passe obligatoires")
            }
            emit(Resource.Success(authRepository.signIn(email, password)))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}