package com.example.blooddonation.ui.auth.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.use_cases.RegisterDonorUseCase
import com.example.blooddonation.domain.use_cases.RegisterHospitalUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class RegisterViewModel @Inject constructor(
    private val registerDonorUseCase: RegisterDonorUseCase,
    private val registerHospitalUseCase: RegisterHospitalUseCase
) : ViewModel() {

    private val _state = mutableStateOf(AuthState())
    val state: State<AuthState> = _state

    fun registerDonor(
        name: String,
        email: String,
        password: String,
        bloodType: BloodType?,
        city: String,
        birthDate: String,
        lastDonation: String
    ) {
        registerDonorUseCase(name, email, password, bloodType, city, birthDate, lastDonation)
            .onEach { result -> _state.value = result.toAuthState() }
            .launchIn(viewModelScope)
    }

    fun registerHospital(
        name: String,
        email: String,
        password: String,
        city: String
    ) {
        registerHospitalUseCase(name, email, password, city)
            .onEach { result -> _state.value = result.toAuthState() }
            .launchIn(viewModelScope)
    }
}