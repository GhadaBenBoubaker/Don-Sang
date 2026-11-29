package com.example.blooddonation.ui.hospital.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.blooddonation.common.DateUtils
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.ui.components.BloodTypeBadge
import com.example.blooddonation.ui.components.MessageBanner
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.components.UrgencyBadge
import com.example.blooddonation.ui.hospital.state_holder.RequestDetailViewModel
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink
import com.example.blooddonation.ui.theme.TitleBlue
import com.example.blooddonation.ui.theme.UrgencyNormal

@Composable
fun RequestDetailScreen(
    onBack: () -> Unit,
    viewModel: RequestDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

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
        SectionTitle("Détail de la demande", textAlign = TextAlign.Start)

        MessageBanner(message = state.message, onDismiss = viewModel::dismissMessage)

        val request = state.request
        if (state.isLoading) {
            Text("Chargement…", color = NavyText)
        } else if (request == null) {
            Text("Demande introuvable.", color = NavyText)
        } else {
            val isClosed = request.status == RequestStatus.CLOSED
            val progress = (request.unitsCollected.toFloat() / request.unitsNeeded).coerceIn(0f, 1f)

            // Résumé de la demande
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
                Text("Publiée le ${DateUtils.formatDateTime(request.createdAt)}", color = NavyText, fontSize = 14.sp)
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
            }

            // Clôture : visible seulement si la demande est encore ouverte
            if (isClosed) {
                Text("Cette demande est clôturée.", color = Color(0xFF6B7280), fontWeight = FontWeight.Bold)
            } else {
                if (request.isFulfilled) {
                    Text(
                        text = "Objectif atteint ! Tu peux clôturer la demande.",
                        color = UrgencyNormal,
                        fontWeight = FontWeight.Bold
                    )
                }
                PrimaryButton(
                    text = if (state.isClosing) "Clôture…" else "Clôturer la demande",
                    onClick = viewModel::closeRequest,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isClosing
                )
            }

            // Liste des donneurs qui ont répondu
            SectionTitle("Donneurs qui ont répondu (${state.responses.size})", textAlign = TextAlign.Start)
            if (state.responses.isEmpty()) {
                Text("Aucun donneur n'a encore répondu.", color = NavyText)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftPink, RoundedCornerShape(24.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.responses.forEach { response ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(response.donorName, color = NavyText, fontWeight = FontWeight.Bold)
                                Text(DateUtils.formatDateTime(response.respondedAt), color = NavyText, fontSize = 14.sp)
                            }
                            BloodTypeBadge(response.bloodType.label)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}