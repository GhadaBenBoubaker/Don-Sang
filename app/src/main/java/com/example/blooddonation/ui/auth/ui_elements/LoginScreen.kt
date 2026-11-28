package com.example.blooddonation.ui.auth.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.blooddonation.domain.models.UserRole
import com.example.blooddonation.ui.auth.state_holder.LoginViewModel
import com.example.blooddonation.ui.components.AppTextField
import com.example.blooddonation.ui.components.ErrorText
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.TitleBlue

@Composable
fun LoginScreen(
    onNavigateToRegister: () -> Unit,
    onBack: () -> Unit,
    onLoggedIn: (UserRole) -> Unit,
    viewModel: LoginViewModel = hiltViewModel()   // Hilt crée le ViewModel pour nous
) {
    // L'état venant du ViewModel : chargement / erreur / succès
    val state = viewModel.state.value

    // Champs du formulaire : état purement visuel, géré dans l'écran
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    // Quand la connexion réussit, le state contient le rôle → on navigue
    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { role -> onLoggedIn(role) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Retour", color = TitleBlue, fontWeight = FontWeight.Bold)
        }
        SectionTitle("Connexion", textAlign = TextAlign.Start)
        Text(
            text = "Content de te revoir ! Connecte-toi pour continuer.",
            color = NavyText,
            fontSize = 16.sp
        )

        AppTextField(email, { email = it }, "Email", keyboardType = KeyboardType.Email)
        AppTextField(password, { password = it }, "Mot de passe", isPassword = true)

        ErrorText(state.error)

        PrimaryButton(
            text = if (state.isLoading) "Connexion…" else "Se connecter",
            onClick = { viewModel.signIn(email, password) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading
        )

        TextButton(onClick = onNavigateToRegister) {
            Text("Pas encore de compte ? S'inscrire", color = TitleBlue, fontWeight = FontWeight.Bold)
        }

        // Aide pour tester avec les faux comptes (à supprimer à la fin du projet)
        Text(
            text = "Comptes de test (mot de passe 1234) :\n" +
                    "• amine@test.com (donneur)\n• hopital@test.com (hôpital)",
            color = NavyText,
            fontSize = 12.sp
        )
    }
}