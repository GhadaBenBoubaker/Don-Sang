package com.example.blooddonation.ui.hospital.state_holder

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.common.Constants
import com.example.blooddonation.common.Resource
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.data.repositories.BloodRequestRepository
import com.example.blooddonation.domain.use_cases.CloseRequestUseCase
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
import javax.inject.Inject

/** État de l'action "Clôturer" (chargement + message). */
private data class CloseActionState(
    val isClosing: Boolean = false,
    val message: String = ""
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class RequestDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    authRepository: AuthRepository,
    requestRepository: BloodRequestRepository,
    private val closeRequestUseCase: CloseRequestUseCase
) : ViewModel() {

    // L'id de la demande vient de la navigation ("request_detail_screen/{requestId}")
    private val requestId: String = savedStateHandle.get<String>(Constants.PARAM_REQUEST_ID).orEmpty()

    private val _action = MutableStateFlow(CloseActionState())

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
                    responses = responses
                )
            }
        }

    val state: StateFlow<RequestDetailState> = combine(dataFlow, _action) { data, action ->
        data.copy(isClosing = action.isClosing, message = action.message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RequestDetailState())

    fun closeRequest() {
        closeRequestUseCase(requestId)
            .onEach { result ->
                _action.value = when (result) {
                    is Resource.Loading -> CloseActionState(isClosing = true)
                    is Resource.Success -> CloseActionState(message = "La demande est clôturée.")
                    is Resource.Error -> CloseActionState(message = result.message ?: "Erreur inattendue")
                }
            }
            .launchIn(viewModelScope)
    }

    fun dismissMessage() {
        _action.value = CloseActionState()
    }
}