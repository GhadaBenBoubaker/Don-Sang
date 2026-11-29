package com.example.blooddonation.ui.hospital.ui_elements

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
import com.example.blooddonation.domain.models.ResponseStatus
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.hospital.state_holder.HospitalHomeState
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText

/** Onglet 2 : l'historique des demandes clôturées. */
@Composable
fun HospitalHistoryTab(
    state: HospitalHomeState,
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
        SectionTitle("Historique des demandes", textAlign = TextAlign.Start)

        // Résumé : nombre de demandes clôturées et de dons effectués
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BloodRed, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val closedCount = state.closedRequests.size
            Text(
                text = if (closedCount <= 1) "$closedCount demande clôturée" else "$closedCount demandes clôturées",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "${state.completedDonations} don(s) effectué(s) au total",
                color = Color.White,
                fontSize = 14.sp
            )
        }

        if (state.closedRequests.isEmpty()) {
            Text(
                text = "Les demandes que tu clôtures apparaissent ici. Ouvre le détail pour revoir les donneurs.",
                color = NavyText
            )
        }
        state.closedRequests.forEach { request ->
            HospitalRequestCard(
                request = request,
                onClick = { onNavigateToDetail(request.id) },
                completedCount = state.countFor(request.id, ResponseStatus.COMPLETED),
                buttonLabel = "Voir le détail"
            )
        }
    }
}