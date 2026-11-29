package com.example.blooddonation.ui.auth.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.domain.use_cases.ChangePasswordUseCase
import com.example.blooddonation.domain.use_cases.UpdateProfileUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val changePasswordUseCase: ChangePasswordUseCase
) : ViewModel() {

    private val _state = mutableStateOf(ProfileState())
    val state: State<ProfileState> = _state

    /** Enregistre le nouveau nom et la nouvelle ville. */
    fun updateProfile(name: String, city: String) {
        viewModelScope.launch {
            val userId = authRepository.observeCurrentUser().first()?.id ?: return@launch
            updateProfileUseCase(userId, name, city).collect { result ->
                handle(result, "Profil mis à jour.")
            }
        }
    }

    /** Change le mot de passe (l'ancien est vérifié). */
    fun changePassword(oldPassword: String, newPassword: String, confirmPassword: String) {
        viewModelScope.launch {
            val userId = authRepository.observeCurrentUser().first()?.id ?: return@launch
            changePasswordUseCase(userId, oldPassword, newPassword, confirmPassword).collect { result ->
                handle(result, "Mot de passe modifié.")
            }
        }
    }

    fun dismissMessage() {
        _state.value = _state.value.copy(message = "")
    }

    /** Transforme le résultat d'un use case en état pour l'écran. */
    private fun handle(result: Resource<Unit>, successMessage: String) {
        val current = _state.value
        _state.value = when (result) {
            is Resource.Loading -> current.copy(isLoading = true, message = "", isError = false)
            is Resource.Success -> ProfileState(
                message = successMessage,
                successCount = current.successCount + 1
            )
            is Resource.Error -> current.copy(
                isLoading = false,
                message = result.message ?: "Erreur inattendue",
                isError = true
            )
        }
    }
}