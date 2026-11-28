package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Resource
import com.example.blooddonation.common.Validators
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.domain.models.AppUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RegisterHospitalUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(
        name: String,
        email: String,
        password: String,
        city: String
    ): Flow<Resource<AppUser>> = flow {
        try {
            emit(Resource.Loading())
            if (name.isBlank()) throw IllegalArgumentException("Le nom de l'établissement est obligatoire")
            if (!Validators.isValidEmail(email)) throw IllegalArgumentException("Email invalide")
            if (password.length < 6) throw IllegalArgumentException("Mot de passe : 6 caractères minimum")
            if (city.isBlank()) throw IllegalArgumentException("La ville est obligatoire")
            emit(Resource.Success(authRepository.registerHospital(name.trim(), email, password, city.trim())))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}