package com.example.blooddonation.ui.auth.state_holder

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.blooddonation.data.repositories.AuthRepository
import com.example.blooddonation.domain.models.UserRole
import com.example.blooddonation.ui.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
//Il décide quel écran afficher en premier.
/**
 * Choisit le premier écran au lancement de l'app :
 *  - utilisateur déjà connecté -> directement son espace (donneur ou hôpital)
 *  - sinon -> écran d'accueil
 * Valeur null = on cherche encore (l'écran affiche un chargement).
 */
@HiltViewModel
class StartViewModel @Inject constructor(
    authRepository: AuthRepository
) : ViewModel() {

    val startRoute: StateFlow<String?> = flow {
        // On attend le profil au maximum 3 secondes (instantané si Room l'a déjà)
        val user = withTimeoutOrNull(3_000) { authRepository.observeCurrentUser().first() }
        emit(
            when (user?.role) {
                UserRole.DONOR -> Screen.DonorHome.route
                UserRole.HOSPITAL -> Screen.HospitalHome.route
                else -> Screen.Welcome.route
            }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)
}