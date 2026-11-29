package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class ChangePasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(
        userId: String,
        oldPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Flow<Resource<Unit>> = flow {
        try {
            emit(Resource.Loading())
            if (oldPassword.isBlank()) throw IllegalArgumentException("Saisis ton ancien mot de passe")
            if (newPassword.length < 6) throw IllegalArgumentException("Nouveau mot de passe : 6 caractères minimum")
            if (newPassword != confirmPassword) throw IllegalArgumentException("Les deux nouveaux mots de passe sont différents")
            if (newPassword == oldPassword) throw IllegalArgumentException("Le nouveau mot de passe doit être différent de l'ancien")
            authRepository.changePassword(userId, oldPassword, newPassword)
            emit(Resource.Success(Unit))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}