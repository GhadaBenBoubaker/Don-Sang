package com.example.blooddonation.ui.donor.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.data.repositories.DonorRepository
import com.example.blooddonation.domain.use_cases.CheckEligibilityUseCase
import com.example.blooddonation.domain.use_cases.GetCompatibleRequestsUseCase
import com.example.blooddonation.domain.use_cases.RespondToRequestUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/** État des actions ponctuelles (clic sur "Je réponds"). */
private data class ActionState(
    val respondingRequestId: String? = null,
    val message: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DonorHomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val donorRepository: DonorRepository,
    private val requestRepository: BloodRequestRepository,
    private val getCompatibleRequests: GetCompatibleRequestsUseCase,
    private val checkEligibility: CheckEligibilityUseCase,
    private val respondToRequest: RespondToRequestUseCase
) : ViewModel() {

    private val _action = MutableStateFlow(ActionState())

    // 1) On part de l'utilisateur connecté, puis on combine 4 flux de données.
    //    Dès qu'un seul change (nouvelle demande, réponse confirmée...), l'état est recalculé.
    private val dataFlow = authRepository.observeCurrentUser()
        .filterNotNull()
        .flatMapLatest { user ->
            combine(
                donorRepository.observeDonor(user.id),
                getCompatibleRequests(user.id),
                requestRepository.observeDonorResponses(user.id),
                donorRepository.observeDonationHistory(user.id)
            ) { donor, requests, myResponses, history ->
                DonorHomeState(
                    isLoading = false,
                    donor = donor,
                    eligibility = checkEligibility(donor?.lastDonationDate),
                    requests = requests,
                    responseStatuses = myResponses.associate { it.requestId to it.status },
                    history = history
                )
            }
        }

    // 2) On ajoute l'état des actions ponctuelles, puis on expose un StateFlow à l'écran.
    //    WhileSubscribed : le calcul s'arrête quand l'écran n'est plus visible.
    val state: StateFlow<DonorHomeState> = combine(dataFlow, _action) { data, action ->
        data.copy(
            respondingRequestId = action.respondingRequestId,
            message = action.message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DonorHomeState())

    /** Le donneur clique sur "Je réponds". */
    fun respond(requestId: String) {
        val donorId = state.value.donor?.id ?: return
        respondToRequest(donorId, requestId)
            .onEach { result ->
                _action.value = when (result) {
                    is Resource.Loading -> ActionState(respondingRequestId = requestId)
                    is Resource.Success -> ActionState(message = "Ta réponse est envoyée. Attends la confirmation de l'hôpital.")
                    is Resource.Error -> ActionState(message = result.message ?: "Erreur inattendue")
                }
            }
            .launchIn(viewModelScope)
    }

    fun dismissMessage() {
        _action.value = ActionState()
    }

    fun signOut() {
        viewModelScope.launch { authRepository.signOut() }
    }
}