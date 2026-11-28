package com.example.blooddonation.ui.auth.state_holder

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.domain.use_cases.SignInUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase
) : ViewModel() {

    // _state est modifiable ici seulement ; l'écran lit "state" (lecture seule)
    private val _state = mutableStateOf(AuthState())
    val state: State<AuthState> = _state

    /** Appelée par l'écran quand on clique sur "Se connecter". */
    fun signIn(email: String, password: String) {
        signInUseCase(email, password)
            .onEach { result -> _state.value = result.toAuthState() }
            .launchIn(viewModelScope)
    }
}