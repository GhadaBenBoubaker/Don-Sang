package com.example.blooddonation.ui.hospital.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.common.Constants
import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.domain.use_cases.CloseRequestUseCase
import com.example.blooddonation.domain.use_cases.CompleteDonationUseCase
import com.example.blooddonation.domain.use_cases.ReviewResponseUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/** État des actions ponctuelles (accepter, refuser, don effectué, clôturer). */
private data class ActionState(
    val isWorking: Boolean = false,
    val message: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RequestDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    authRepository: AuthRepository,
    requestRepository: BloodRequestRepository,
    private val closeRequestUseCase: CloseRequestUseCase,
    private val reviewResponseUseCase: ReviewResponseUseCase,
    private val completeDonationUseCase: CompleteDonationUseCase
) : ViewModel() {

    // L'id de la demande vient de la navigation ("request_detail_screen/{requestId}")
    private val requestId: String = savedStateHandle.get<String>(Constants.PARAM_REQUEST_ID).orEmpty()

    private val _action = MutableStateFlow(ActionState())

    // On combine : la demande (parmi celles de l'hôpital) + la liste des réponses
    private val dataFlow = authRepository.observeCurrentUser()
        .filterNotNull()
        .flatMapLatest { user ->
            combine(
                requestRepository.observeHospitalRequests(user.id),
                requestRepository.observeResponses(requestId)
            ) { requests, responses ->
                RequestDetailState(
                    isLoading = false,
                    request = requests.firstOrNull { it.id == requestId },
                    // "En attente" d'abord, puis "Confirmée", "Don effectué", "Refusée"
                    responses = responses.sortedBy { it.status.ordinal }
                )
            }
        }

    val state: StateFlow<RequestDetailState> = combine(dataFlow, _action) { data, action ->
        data.copy(isWorking = action.isWorking, message = action.message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RequestDetailState())

    fun closeRequest() =
        runAction(closeRequestUseCase(requestId), "La demande est clôturée.")

    fun review(responseId: String, accept: Boolean) = runAction(
        reviewResponseUseCase(responseId, accept),
        if (accept) "Donneur accepté : il voit la confirmation dans son application."
        else "Réponse refusée."
    )

    fun completeDonation(responseId: String) = runAction(
        completeDonationUseCase(responseId),
        "Don enregistré : l'historique du donneur est mis à jour."
    )

    fun dismissMessage() {
        _action.value = ActionState()
    }

    /** Lance une action et met à jour l'état : chargement, puis succès ou erreur. */
    private fun runAction(flow: Flow<Resource<Unit>>, successMessage: String) {
        flow.onEach { result ->
            _action.value = when (result) {
                is Resource.Loading -> ActionState(isWorking = true)
                is Resource.Success -> ActionState(message = successMessage)
                is Resource.Error -> ActionState(message = result.message ?: "Erreur inattendue")
            }
        }.launchIn(viewModelScope)
    }
}