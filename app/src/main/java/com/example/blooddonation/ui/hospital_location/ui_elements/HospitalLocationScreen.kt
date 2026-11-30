package com.example.blooddonation.ui.hospital_location.ui_elements

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.hospital_location.state_holder.HospitalLocationViewModel
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.TitleBlue

@Composable
fun HospitalLocationScreen(
    onBack: () -> Unit,
    viewModel: HospitalLocationViewModel = hiltViewModel()
) {
    val state = viewModel.state.value
    val uriHandler = LocalUriHandler.current   // ouvre un lien : Google Maps ou le navigateur

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TextButton(onClick = onBack) {
            Text("← Retour", color = TitleBlue, fontWeight = FontWeight.Bold)
        }

        SectionTitle(viewModel.hospitalName, textAlign = TextAlign.Start)
        Text(viewModel.hospitalCity, color = NavyText, fontSize = 14.sp)

        if (state.isLoading) {
            CircularProgressIndicator(color = BloodRed)
        }

        // Position non trouvée : on propose de réessayer ou de chercher dans Google Maps
        if (state.error.isNotBlank()) {
            Text(state.error, color = BloodRed, fontWeight = FontWeight.Bold)
            SecondaryButton("Réessayer", onClick = viewModel::locate, modifier = Modifier.fillMaxWidth())
            PrimaryButton(
                text = "Chercher dans Google Maps",
                onClick = {
                    val search = Uri.encode("${viewModel.hospitalName} ${viewModel.hospitalCity}")
                    uriHandler.openUri("https://www.google.com/maps/search/?api=1&query=$search")
                },
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Position trouvée
        state.place?.let { place ->
            if (place.type.isNotBlank()) {
                Text(place.type.replaceFirstChar { it.uppercase() }, color = BloodRed, fontWeight = FontWeight.Bold)
            }
            if (place.address.isNotBlank()) {
                Text(place.address, color = NavyText, fontSize = 16.sp, lineHeight = 24.sp)
            }
            Text("GPS : ${place.latitude}, ${place.longitude}", color = NavyText, fontSize = 14.sp)

            PrimaryButton(
                text = "Itinéraire",
                onClick = {
                    uriHandler.openUri(
                        "https://www.google.com/maps/dir/?api=1&destination=${place.latitude},${place.longitude}"
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            SecondaryButton(
                text = "Voir sur la carte",
                onClick = {
                    uriHandler.openUri(
                        "https://www.google.com/maps/search/?api=1&query=${place.latitude},${place.longitude}"
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}