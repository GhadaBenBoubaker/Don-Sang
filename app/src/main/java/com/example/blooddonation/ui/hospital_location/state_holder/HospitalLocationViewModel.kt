package com.example.blooddonation.ui.hospital_location.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.common.Constants
import com.example.blooddonation.common.Resource
import com.example.blooddonation.domain.use_cases.FindHospitalLocationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class HospitalLocationViewModel @Inject constructor(
    private val findHospitalLocationUseCase: FindHospitalLocationUseCase,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = mutableStateOf(HospitalLocationState())
    val state: State<HospitalLocationState> = _state

    // Nom et ville de l'hôpital, reçus par la route de navigation (comme coinId dans Crypto)
    val hospitalName: String = savedStateHandle.get<String>(Constants.PARAM_HOSPITAL_NAME).orEmpty()
    val hospitalCity: String = savedStateHandle.get<String>(Constants.PARAM_HOSPITAL_CITY).orEmpty()

    init {
        locate()
    }

    /** Lance (ou relance) la recherche de position. */
    fun locate() {
        findHospitalLocationUseCase(hospitalName, hospitalCity).onEach { result ->
            _state.value = when (result) {
                is Resource.Loading -> HospitalLocationState(isLoading = true)
                is Resource.Success -> HospitalLocationState(place = result.data)
                is Resource.Error -> HospitalLocationState(error = result.message ?: "Erreur inattendue")
            }
        }.launchIn(viewModelScope)
    }
}