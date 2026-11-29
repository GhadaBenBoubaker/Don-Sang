package com.example.blooddonation.ui.hospital.ui_elements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.blooddonation.domain.models.ResponseStatus
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.hospital.state_holder.HospitalHomeState
import com.example.blooddonation.ui.theme.NavyText

/** Onglet 1 : les demandes ouvertes + le bouton pour en publier une. */
@Composable
fun HospitalRequestsTab(
    state: HospitalHomeState,
    onNavigateToPublish: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle("Mes demandes", textAlign = TextAlign.Start)

        PrimaryButton(
            text = "Publier une demande",
            onClick = onNavigateToPublish,
            modifier = Modifier.fillMaxWidth()
        )

        if (state.openRequests.isEmpty()) {
            Text("Aucune demande ouverte. Publie ta première demande !", color = NavyText)
        }
        state.openRequests.forEach { request ->
            HospitalRequestCard(
                request = request,
                onClick = { onNavigateToDetail(request.id) },
                pendingCount = state.countFor(request.id, ResponseStatus.PENDING),
                completedCount = state.countFor(request.id, ResponseStatus.COMPLETED)
            )
        }
    }
}