package com.example.blooddonation.ui.hospital.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.BloodRequestRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HospitalHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    requestRepository: BloodRequestRepository
) : ViewModel() {

    // On part de l'hôpital connecté, puis on suit la liste de SES demandes.
    // Dès qu'une demande change (réponse d'un donneur, clôture...), l'écran se met à jour.
    val state: StateFlow<HospitalHomeState> = authRepository.observeCurrentUser()
        .filterNotNull()
        .flatMapLatest { user ->
            requestRepository.observeHospitalRequests(user.id).map { requests ->
                HospitalHomeState(isLoading = false, hospital = user, requests = requests)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HospitalHomeState())

    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }
}