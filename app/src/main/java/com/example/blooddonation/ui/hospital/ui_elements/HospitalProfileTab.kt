package com.example.blooddonation.ui.hospital.ui_elements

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.domain.models.AppUser
import com.example.blooddonation.ui.auth.ui_elements.AccountSettingsSection
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.hospital.state_holder.HospitalHomeState
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink

/** Onglet 3 : profil de l'établissement, statistiques et déconnexion. */
@Composable
fun HospitalProfileTab(
    hospital: AppUser,
    state: HospitalHomeState,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle("Mon établissement", textAlign = TextAlign.Start)

        // Carte rouge : nom et ville
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BloodRed, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(hospital.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Text(hospital.city, color = Color.White, fontSize = 16.sp)
            Text(hospital.email, color = Color.White, fontSize = 14.sp)
        }

        // Statistiques : 2 lignes de 2 tuiles
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(state.openRequests.size.toString(), "Demandes ouvertes", Modifier.weight(1f))
            StatTile(state.closedRequests.size.toString(), "Demandes clôturées", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatTile(state.completedDonations.toString(), "Dons effectués", Modifier.weight(1f))
            StatTile(state.pendingResponses.toString(), "Réponses en attente", Modifier.weight(1f))
        }

        // Modifier le nom, la ville et le mot de passe
        AccountSettingsSection(
            currentName = hospital.name,
            currentCity = hospital.city,
            nameLabel = "Nom de l'établissement",
            note = "L'email ne peut pas être modifié."
        )

        SecondaryButton("Se déconnecter", onClick = onSignOut, modifier = Modifier.fillMaxWidth())
    }
}

/** Une tuile de statistique : un grand chiffre et un libellé. */
@Composable
private fun StatTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(SoftPink, RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(value, color = BloodRed, fontSize = 32.sp, fontWeight = FontWeight.Black)
        Text(label, color = NavyText, fontSize = 13.sp)
    }
}