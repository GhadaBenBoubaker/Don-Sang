package com.example.blooddonation.ui.hospital.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.Urgency
import com.example.blooddonation.domain.use_cases.PublishRequestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class PublishRequestViewModel @Inject constructor(
    authRepository: AuthRepository,
    private val publishRequestUseCase: PublishRequestUseCase
) : ViewModel() {

    private val _state = mutableStateOf(PublishRequestState())
    val state: State<PublishRequestState> = _state

    init {
        // On récupère l'hôpital connecté (son nom et son id servent à publier)
        authRepository.observeCurrentUser()
            .filterNotNull()
            .onEach { user -> _state.value = _state.value.copy(hospital = user) }
            .launchIn(viewModelScope)
    }

    fun publish(bloodType: BloodType?, unitsText: String, urgency: Urgency, city: String) {
        val hospital = _state.value.hospital ?: return
        publishRequestUseCase(
            hospital = hospital,
            bloodType = bloodType,
            unitsNeeded = unitsText.trim().toIntOrNull(),   // null si ce n'est pas un nombre
            urgency = urgency,
            city = city
        ).onEach { result ->
            _state.value = when (result) {
                is Resource.Loading -> _state.value.copy(isLoading = true, error = "")
                is Resource.Success -> _state.value.copy(isLoading = false, published = true)
                is Resource.Error -> _state.value.copy(
                    isLoading = false,
                    error = result.message ?: "Erreur inattendue"
                )
            }
        }.launchIn(viewModelScope)
    }
}