package com.example.blooddonation.ui.donor.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.common.DateUtils
import com.example.blooddonation.domain.models.DonationRecord
import com.example.blooddonation.ui.components.BloodTypeBadge
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink

/** Onglet 2 : l'historique des dons du donneur. */
@Composable
fun HistoryTab(
    history: List<DonationRecord>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle("Historique des dons", textAlign = TextAlign.Start)

        // Résumé : nombre de dons et date du dernier (la liste est déjà triée du plus récent au plus ancien)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BloodRed, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = if (history.size <= 1) "${history.size} don" else "${history.size} dons",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )
            val last = history.firstOrNull()
            Text(
                text = if (last != null) "Dernier don : ${DateUtils.format(last.date)}" else "Pas encore de don enregistré",
                color = Color.White,
                fontSize = 14.sp
            )
        }

        if (history.isEmpty()) {
            Text("Ton historique apparaîtra ici après ton premier don.", color = NavyText)
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SoftPink, RoundedCornerShape(24.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                history.forEach { record ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(record.hospitalName, color = NavyText, fontWeight = FontWeight.Bold)
                            Text(DateUtils.format(record.date), color = NavyText, fontSize = 14.sp)
                        }
                        BloodTypeBadge(record.bloodType.label)
                    }
                }
            }
        }
    }
}