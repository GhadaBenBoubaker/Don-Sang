package com.example.blooddonation.domain.use_cases

import com.example.blooddonation.common.Constants
import com.example.blooddonation.common.DateUtils
import com.example.blooddonation.common.Resource
import com.example.blooddonation.common.Validators
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.BloodType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class RegisterDonorUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(
        name: String,
        email: String,
        password: String,
        bloodType: BloodType?,
        city: String,
        birthDateText: String,        // format JJ/MM/AAAA
        lastDonationText: String      // format JJ/MM/AAAA, peut être vide
    ): Flow<Resource<AppUser>> = flow {
        try {
            emit(Resource.Loading())
            if (name.isBlank()) throw IllegalArgumentException("Le nom est obligatoire")
            if (!Validators.isValidEmail(email)) throw IllegalArgumentException("Email invalide")
            if (password.length < 6) throw IllegalArgumentException("Mot de passe : 6 caractères minimum")
            if (city.isBlank()) throw IllegalArgumentException("La ville est obligatoire")
            if (bloodType == null) throw IllegalArgumentException("Choisissez votre groupe sanguin")

            // Date de naissance : format valide + âge autorisé
            val birthDate = DateUtils.parse(birthDateText)
                ?: throw IllegalArgumentException("Date de naissance invalide (format JJ/MM/AAAA)")
            val age = DateUtils.ageInYears(birthDate)
            if (age < Constants.MIN_DONOR_AGE) {
                throw IllegalArgumentException("Il faut avoir au moins ${Constants.MIN_DONOR_AGE} ans pour donner")
            }
            if (age > Constants.MAX_DONOR_AGE) {
                throw IllegalArgumentException("Âge maximum pour donner : ${Constants.MAX_DONOR_AGE} ans")
            }

            // Dernier don : facultatif, mais s'il est rempli il doit être valide
            val lastDonation: Long? = if (lastDonationText.isBlank()) {
                null
            } else {
                val date = DateUtils.parse(lastDonationText)
                    ?: throw IllegalArgumentException("Date du dernier don invalide (format JJ/MM/AAAA)")
                if (date > System.currentTimeMillis()) {
                    throw IllegalArgumentException("La date du dernier don ne peut pas être dans le futur")
                }
                date
            }

            val user = authRepository.registerDonor(
                name.trim(), email, password, bloodType, city.trim(), birthDate, lastDonation
            )
            emit(Resource.Success(user))
        } catch (e: Exception) {
            emit(Resource.Error(e.localizedMessage ?: "Erreur inattendue"))
        }
    }
}