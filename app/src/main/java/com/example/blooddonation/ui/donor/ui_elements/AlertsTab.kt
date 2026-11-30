package com.example.blooddonation.ui.donor.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.EligibilityStatus
import com.example.blooddonation.ui.components.MessageBanner
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.donor.state_holder.DonorHomeState
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.UrgencyNormal

/** Onglet 1 : les demandes compatibles avec le groupe sanguin du donneur. */
@Composable
fun AlertsTab(
    state: DonorHomeState,
    donor: Donor,
    onRespond: (String) -> Unit,
    onDismissMessage: () -> Unit,
    onLocateHospital: (String, String) -> Unit,   // (nom de l'hôpital, ville)
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle("Alertes", textAlign = TextAlign.Start)

        // Message "Merci !" ou erreur après un clic sur "Je réponds"
        MessageBanner(message = state.message, onDismiss = onDismissMessage)

        EligibilityCard(state.eligibility)

        Text(
            text = "Demandes que ton groupe ${donor.bloodType.label} peut aider :",
            color = NavyText,
            fontSize = 14.sp
        )
        if (state.requests.isEmpty()) {
            Text("Aucune demande compatible pour le moment.", color = NavyText)
        }
        state.requests.forEach { request ->
            RequestCard(
                request = request,
                responseStatus = state.responseStatuses[request.id],
                canRespond = state.eligibility is EligibilityStatus.Eligible,
                isSending = state.respondingRequestId == request.id,
                onRespond = { onRespond(request.id) },
                onLocate = { onLocateHospital(request.hospitalName, request.city) }
            )
        }
    }
}

/** Carte qui dit si le donneur peut donner maintenant (réutilisée dans l'onglet Profil). */
@Composable
internal fun EligibilityCard(eligibility: EligibilityStatus) {
    val (background, textColor, message) = when (eligibility) {
        is EligibilityStatus.Eligible ->
            Triple(Color(0xFFE6F4EA), UrgencyNormal, "Tu es éligible : tu peux donner dès maintenant !")
        is EligibilityStatus.NotEligible ->
            Triple(LightPink, BloodRed, "Tu pourras donner à nouveau dans ${eligibility.daysRemaining} jours.")
    }
    Text(
        text = message,
        modifier = Modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(16.dp))
            .padding(16.dp),
        color = textColor,
        fontSize = 16.sp,
        fontWeight = FontWeight.Bold
    )
}