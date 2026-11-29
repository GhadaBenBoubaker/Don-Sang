package com.example.blooddonation.ui.auth.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.blooddonation.ui.auth.state_holder.ProfileViewModel
import com.example.blooddonation.ui.components.AppTextField
import com.example.blooddonation.ui.components.ErrorText
import com.example.blooddonation.ui.components.MessageBanner
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.theme.NavyText

/**
 * Bloc "paramètres du compte" : modifier nom + ville, changer le mot de passe.
 * Réutilisable par le donneur et par l'hôpital.
 */
@Composable
fun AccountSettingsSection(
    currentName: String,
    currentCity: String,
    nameLabel: String = "Nom complet",
    note: String = "Le groupe sanguin et la date de naissance ne sont pas modifiables.",
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state = viewModel.state.value

    // Quel formulaire est ouvert ?
    var showEditInfo by rememberSaveable { mutableStateOf(false) }
    var showPassword by rememberSaveable { mutableStateOf(false) }

    // Champs du formulaire (pré-remplis avec les valeurs actuelles)
    var name by rememberSaveable(currentName) { mutableStateOf(currentName) }
    var city by rememberSaveable(currentCity) { mutableStateOf(currentCity) }
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }

    // Après un succès : on referme les formulaires et on vide les mots de passe
    LaunchedEffect(state.successCount) {
        showEditInfo = false
        showPassword = false
        oldPassword = ""
        newPassword = ""
        confirmPassword = ""
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Résultat de la dernière action : erreur en rouge, succès dans un bandeau
        if (state.isError) {
            ErrorText(state.message)
        } else {
            MessageBanner(message = state.message, onDismiss = viewModel::dismissMessage)
        }

        // --- Modifier nom et ville ---
        SecondaryButton(
            text = if (showEditInfo) "Annuler" else "Modifier mes informations",
            onClick = {
                showEditInfo = !showEditInfo
                showPassword = false
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (showEditInfo) {
            AppTextField(name, { name = it }, nameLabel)
            AppTextField(city, { city = it }, "Ville")
            PrimaryButton(
                text = if (state.isLoading) "Enregistrement…" else "Enregistrer",
                onClick = { viewModel.updateProfile(name, city) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading
            )
        }

        // --- Changer le mot de passe ---
        SecondaryButton(
            text = if (showPassword) "Annuler" else "Changer mon mot de passe",
            onClick = {
                showPassword = !showPassword
                showEditInfo = false
            },
            modifier = Modifier.fillMaxWidth()
        )
        if (showPassword) {
            AppTextField(oldPassword, { oldPassword = it }, "Ancien mot de passe", isPassword = true)
            AppTextField(newPassword, { newPassword = it }, "Nouveau mot de passe (6 caractères minimum)", isPassword = true)
            AppTextField(confirmPassword, { confirmPassword = it }, "Confirmer le nouveau mot de passe", isPassword = true)
            PrimaryButton(
                text = if (state.isLoading) "Modification…" else "Changer le mot de passe",
                onClick = { viewModel.changePassword(oldPassword, newPassword, confirmPassword) },
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.isLoading
            )
        }

        Text(note, color = NavyText, fontSize = 12.sp)
    }
}