package com.example.blooddonation.ui.auth.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.domain.models.UserRole
import com.example.blooddonation.ui.auth.state_holder.RegisterViewModel
import com.example.blooddonation.ui.components.AppTextField
import com.example.blooddonation.ui.components.ChoiceChip
import com.example.blooddonation.ui.components.ErrorText
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.TitleBlue

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegistered: (UserRole) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
) {
    val state = viewModel.state.value

    // Champs du formulaire (état visuel géré dans l'écran)
    var role by rememberSaveable { mutableStateOf(UserRole.DONOR) }  // rôle choisi
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var bloodType by rememberSaveable { mutableStateOf<BloodType?>(null) } // seulement pour le donneur
    var birthDate by rememberSaveable { mutableStateOf("") }      // JJ/MM/AAAA
    var lastDonation by rememberSaveable { mutableStateOf("") }   // JJ/MM/AAAA (facultatif)

    // Inscription réussie → on navigue vers l'accueil du bon rôle
    LaunchedEffect(state.loggedInRole) {
        state.loggedInRole?.let { r -> onRegistered(r) }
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
        SectionTitle("Inscription", textAlign = TextAlign.Start)
        Text("Tu es :", color = NavyText, fontSize = 16.sp, fontWeight = FontWeight.Bold)

        // Choix du rôle : 2 pastilles côte à côte
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChoiceChip(
                text = "Donneur",
                selected = role == UserRole.DONOR,
                onClick = { role = UserRole.DONOR },
                modifier = Modifier.weight(1f)
            )
            ChoiceChip(
                text = "Hôpital / centre",
                selected = role == UserRole.HOSPITAL,
                onClick = { role = UserRole.HOSPITAL },
                modifier = Modifier.weight(1f)
            )
        }

        // Le libellé du premier champ change selon le rôle
        AppTextField(
            value = name,
            onValueChange = { name = it },
            label = if (role == UserRole.DONOR) "Nom complet" else "Nom de l'établissement"
        )
        AppTextField(email, { email = it }, "Email", keyboardType = KeyboardType.Email)
        AppTextField(password, { password = it }, "Mot de passe (6 caractères minimum)", isPassword = true)
        AppTextField(city, { city = it }, "Ville")

        // Le groupe sanguin n'existe que pour un donneur
        if (role == UserRole.DONOR) {
            AppTextField(birthDate, { birthDate = it }, "Date de naissance (JJ/MM/AAAA)", keyboardType = KeyboardType.Number)
            AppTextField(lastDonation, { lastDonation = it }, "Dernier don (JJ/MM/AAAA), facultatif", keyboardType = KeyboardType.Number)
            Text("Ton groupe sanguin :", color = NavyText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            // 8 groupes affichés en 2 lignes de 4
            BloodType.entries.chunked(4).forEach { rowTypes ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    rowTypes.forEach { type ->
                        ChoiceChip(
                            text = type.label,
                            selected = bloodType == type,
                            onClick = { bloodType = type },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        ErrorText(state.error)

        PrimaryButton(
            text = if (state.isLoading) "Création du compte…" else "Créer mon compte",
            onClick = {
                if (role == UserRole.DONOR) {
                    viewModel.registerDonor(name, email, password, bloodType, city, birthDate, lastDonation)                } else {
                    viewModel.registerHospital(name, email, password, city)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading
        )
    }
}