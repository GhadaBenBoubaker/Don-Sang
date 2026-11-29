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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.ui.components.BloodTypeBadge
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.UrgencyBadge
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink
import com.example.blooddonation.ui.theme.UrgencyNormal

@Composable
fun RequestCard(
    request: BloodRequest,
    alreadyResponded: Boolean,   // le donneur a déjà répondu à cette demande
    canRespond: Boolean,         // le donneur est éligible
    isSending: Boolean,          // envoi de la réponse en cours
    onRespond: () -> Unit
) {
    // Part des poches déjà promises, entre 0 et 1 (pour la barre de progression)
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
            text = "${request.unitsCollected} / ${request.unitsNeeded} poches promises",
            color = NavyText,
            fontSize = 14.sp
        )
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
            color = BloodRed,
            trackColor = LightPink
        )

        if (alreadyResponded) {
            Text("✓ Réponse envoyée", color = UrgencyNormal, fontWeight = FontWeight.Bold)
        } else {
            PrimaryButton(
                text = if (isSending) "Envoi…" else "Je réponds",
                onClick = onRespond,
                modifier = Modifier.fillMaxWidth(),
                enabled = canRespond && !isSending
            )
        }
    }
}