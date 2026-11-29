package com.example.blooddonation.ui.hospital.ui_elements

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
import com.example.blooddonation.common.DateUtils
import com.example.blooddonation.domain.models.BloodRequest
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.ui.components.BloodTypeBadge
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.components.UrgencyBadge
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink
import com.example.blooddonation.ui.theme.UrgencyNormal
import com.example.blooddonation.ui.theme.UrgencyUrgent

@Composable
fun HospitalRequestCard(
    request: BloodRequest,
    onClick: () -> Unit,
    pendingCount: Int = 0,       // réponses en attente de ta décision
    completedCount: Int = 0,     // dons déjà effectués
    buttonLabel: String = "Voir les réponses"
) {
    val isClosed = request.status == RequestStatus.CLOSED
    val progress = (request.unitsCollected.toFloat() / request.unitsNeeded).coerceIn(0f, 1f)

    // Statut affiché : texte + couleur
    val (statusText, statusColor) = when {
        isClosed -> "Clôturée" to Color(0xFF6B7280)
        request.isFulfilled -> "Objectif atteint : tu peux clôturer" to UrgencyNormal
        else -> "Ouverte" to BloodRed
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(SoftPink, RoundedCornerShape(24.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BloodTypeBadge(request.bloodType.label)
            UrgencyBadge(request.urgency)
        }
        Text(request.city, color = NavyText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text("Publiée le ${DateUtils.format(request.createdAt)}", color = NavyText, fontSize = 14.sp)
        Text(statusText, color = statusColor, fontWeight = FontWeight.Bold)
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

        // Infos sur les réponses (affichées seulement s'il y en a)
        if (pendingCount > 0) {
            Text(
                text = if (pendingCount == 1) "1 réponse en attente de ta décision" else "$pendingCount réponses en attente de ta décision",
                color = UrgencyUrgent,
                fontWeight = FontWeight.Bold
            )
        }
        if (completedCount > 0) {
            Text(
                text = if (completedCount == 1) "1 don effectué" else "$completedCount dons effectués",
                color = UrgencyNormal,
                fontWeight = FontWeight.Bold
            )
        }

        SecondaryButton(buttonLabel, onClick = onClick, modifier = Modifier.fillMaxWidth())
    }
}