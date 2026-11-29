package com.example.blooddonation.ui.hospital.ui_elements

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
import com.example.blooddonation.domain.models.Urgency
import com.example.blooddonation.ui.components.AppTextField
import com.example.blooddonation.ui.components.ChoiceChip
import com.example.blooddonation.ui.components.ErrorText
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.hospital.state_holder.PublishRequestViewModel
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.TitleBlue

@Composable
fun PublishRequestScreen(
    onBack: () -> Unit,
    viewModel: PublishRequestViewModel = hiltViewModel()
) {
    val state = viewModel.state.value

    // Champs du formulaire (état visuel géré dans l'écran)
    var bloodType by rememberSaveable { mutableStateOf<BloodType?>(null) }
    var units by rememberSaveable { mutableStateOf("") }
    var urgency by rememberSaveable { mutableStateOf(Urgency.NORMAL) }
    var city by rememberSaveable { mutableStateOf("") }

    // Pré-remplit la ville avec celle de l'hôpital (une seule fois)
    LaunchedEffect(state.hospital) {
        if (city.isBlank()) city = state.hospital?.city.orEmpty()
    }

    // Demande publiée → on revient à l'accueil
    LaunchedEffect(state.published) {
        if (state.published) onBack()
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
        SectionTitle("Publier une demande", textAlign = TextAlign.Start)

        Text("Groupe sanguin recherché :", color = NavyText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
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

        AppTextField(
            value = units,
            onValueChange = { units = it },
            label = "Nombre de poches (1 à 20)",
            keyboardType = KeyboardType.Number
        )

        Text("Urgence :", color = NavyText, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Urgency.entries.forEach { level ->
                ChoiceChip(
                    text = level.label,
                    selected = urgency == level,
                    onClick = { urgency = level },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        AppTextField(city, { city = it }, "Ville / lieu du don")

        ErrorText(state.error)

        PrimaryButton(
            text = if (state.isLoading) "Publication…" else "Publier la demande",
            onClick = { viewModel.publish(bloodType, units, urgency, city) },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.isLoading
        )
    }
}