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
import com.example.blooddonation.domain.models.DonorResponse
import com.example.blooddonation.domain.models.RequestStatus
import com.example.blooddonation.domain.models.ResponseStatus
import com.example.blooddonation.ui.components.BloodTypeBadge
import com.example.blooddonation.ui.components.MessageBanner
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.components.UrgencyBadge
import com.example.blooddonation.ui.hospital.state_holder.RequestDetailViewModel
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink
import com.example.blooddonation.ui.theme.TitleBlue
import com.example.blooddonation.ui.theme.UrgencyNormal
import com.example.blooddonation.ui.theme.UrgencyUrgent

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
            }

            // Clôture : visible seulement si la demande est encore ouverte
            if (isClosed) {
                Text("Cette demande est clôturée.", color = Color(0xFF6B7280), fontWeight = FontWeight.Bold)
            } else {
                if (request.isFulfilled) {
                    Text(
                        text = "Objectif atteint ! Tu ne peux plus accepter de donneur. Refuse les autres réponses ou clôture la demande.",
                        color = UrgencyNormal,
                        fontWeight = FontWeight.Bold
                    )
                }
                PrimaryButton(
                    text = if (state.isWorking) "Veuillez patienter…" else "Clôturer la demande",
                    onClick = viewModel::closeRequest,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.isWorking
                )
            }

            // Liste des donneurs qui ont répondu
            SectionTitle("Donneurs qui ont répondu (${state.responses.size})", textAlign = TextAlign.Start)
            Text(
                text = "Accepte un donneur pour confirmer sa venue. Après le don, appuie sur « Don effectué ».",
                color = NavyText,
                fontSize = 14.sp
            )
            if (state.responses.isEmpty()) {
                Text("Aucun donneur n'a encore répondu.", color = NavyText)
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SoftPink, RoundedCornerShape(24.dp))
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    state.responses.forEach { response ->
                        ResponseRow(
                            response = response,
                            canReview = !isClosed,
                            canAccept = !request.isFulfilled,
                            isWorking = state.isWorking,
                            onAccept = { viewModel.review(response.id, accept = true) },
                            onReject = { viewModel.review(response.id, accept = false) },
                            onComplete = { viewModel.completeDonation(response.id) }
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

/** Une ligne de donneur : infos, statut, et les boutons adaptés au statut. */
@Composable
private fun ResponseRow(
    response: DonorResponse,
    canReview: Boolean,       // false si la demande est clôturée
    canAccept: Boolean,       // false si le nombre de poches demandé est atteint   // false si la demande est clôturée
    isWorking: Boolean,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onComplete: () -> Unit
) {
    val statusColor = when (response.status) {
        ResponseStatus.PENDING -> UrgencyUrgent
        ResponseStatus.ACCEPTED, ResponseStatus.COMPLETED -> UrgencyNormal
        ResponseStatus.REJECTED -> Color(0xFF6B7280)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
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

        Text(response.status.label, color = statusColor, fontWeight = FontWeight.Bold)

        // Les boutons changent selon le statut du donneur
        when (response.status) {
            ResponseStatus.PENDING -> if (canReview) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PrimaryButton("Accepter", onClick = onAccept, modifier = Modifier.weight(1f), enabled = !isWorking && canAccept)
                    SecondaryButton("Refuser", onClick = onReject, modifier = Modifier.weight(1f))
                }
            }
            ResponseStatus.ACCEPTED -> PrimaryButton(
                text = "Don effectué",
                onClick = onComplete,
                modifier = Modifier.fillMaxWidth(),
                enabled = !isWorking
            )
            ResponseStatus.COMPLETED, ResponseStatus.REJECTED -> Unit
        }
    }
}