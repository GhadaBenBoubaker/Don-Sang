package com.example.blooddonation.ui.donor.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.ResponseStatus
import com.example.blooddonation.ui.components.BloodTypeBadge
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.components.UrgencyBadge
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink
import com.example.blooddonation.ui.theme.UrgencyNormal
import com.example.blooddonation.ui.theme.UrgencyUrgent

@Composable
fun RequestCard(
    request: BloodRequest,
    responseStatus: ResponseStatus?,   // null = le donneur n'a pas encore répondu
    canRespond: Boolean,               // le donneur est éligible
    isSending: Boolean,                // envoi de la réponse en cours
    onRespond: () -> Unit,
    onLocate: () -> Unit               // ouvre la localisation de l'hôpital (API OpenStreetMap)
) {
    // Part des poches déjà confirmées, entre 0 et 1 (pour la barre de progression)
    val progress = (request.unitsCollected.toFloat() / request.unitsNeeded).coerceIn(0f, 1f)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SoftPink, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Ligne du haut : groupe demandé à gauche, urgence à droite
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BloodTypeBadge(request.bloodType.label)
            UrgencyBadge(request.urgency)
        }

        Text(request.hospitalName, color = NavyText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(request.city, color = NavyText, fontSize = 14.sp)
        Text(
            text = "${request.unitsCollected} / ${request.unitsNeeded} poches confirmées",
            color = NavyText,
            fontSize = 14.sp
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = BloodRed,
            trackColor = LightPink
        )

        // Le bas de la carte dépend du statut de MA réponse
        when (responseStatus) {
            null -> PrimaryButton(
                text = if (isSending) "Envoi…" else "Je réponds",
                onClick = onRespond,
                modifier = Modifier.fillMaxWidth(),
                enabled = canRespond && !isSending
            )
            ResponseStatus.PENDING -> StatusText(
                "En attente de la confirmation de l'hôpital", UrgencyUrgent
            )
            ResponseStatus.ACCEPTED -> StatusText(
                "✓ Confirmée : rends-toi à l'hôpital (${request.city})", UrgencyNormal
            )
            ResponseStatus.COMPLETED -> StatusText(
                "Merci ! Ton don a été enregistré", UrgencyNormal
            )
            ResponseStatus.REJECTED -> StatusText(
                "L'hôpital n'a pas retenu ta réponse", Color(0xFF6B7280)
            )
        }

        // Bouton qui utilise l'API de localisation
        SecondaryButton(
            text = "Localiser l'hôpital",
            onClick = onLocate,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun StatusText(text: String, color: Color) {
    Text(text = text, color = color, fontWeight = FontWeight.Bold)
}