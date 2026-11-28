package com.example.blooddonation.ui.auth.state_holder

import com.example.blooddonation.common.Resource
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.domain.models.UserRole
//l'état partagé par la connexion et l'inscription.
/** Ce que l'écran doit afficher : chargement, erreur, ou succès (avec le rôle pour naviguer). */
data class AuthState(
    val isLoading: Boolean = false,
    val error: String = "",
    val loggedInRole: UserRole? = null
)

/** Transforme le résultat d'un use case (Resource) en AuthState. */
fun Resource<AppUser>.toAuthState(): AuthState = when (this) {
    is Resource.Loading -> AuthState(isLoading = true)
    is Resource.Success -> AuthState(loggedInRole = data?.role)
    is Resource.Error -> AuthState(error = message ?: "Erreur inattendue")
}