package com.example.blooddonation.ui.donor.ui_elements
import com.example.blooddonation.ui.auth.ui_elements.AccountSettingsSection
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
import com.example.blooddonation.domain.models.Donor
import com.example.blooddonation.domain.models.EligibilityStatus
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink

/** Onglet 3 : le profil du donneur et la déconnexion. */
@Composable
fun ProfileTab(
    donor: Donor,
    eligibility: EligibilityStatus,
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
        SectionTitle("Mon profil", textAlign = TextAlign.Start)

        // Carte rouge : nom, groupe sanguin, ville
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BloodRed, RoundedCornerShape(24.dp))
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(donor.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Pastille blanche avec le groupe sanguin
                Text(
                    text = donor.bloodType.label,
                    modifier = Modifier
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    color = BloodRed,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black
                )
                Text(donor.city, color = Color.White, fontSize = 16.sp)
            }
        }

        EligibilityCard(eligibility)

        // Informations détaillées
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SoftPink, RoundedCornerShape(24.dp))
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            InfoRow("Groupe sanguin", donor.bloodType.label)
            InfoRow("Ville", donor.city)
            InfoRow("Date de naissance", DateUtils.format(donor.birthDate))
            InfoRow("Âge", "${DateUtils.ageInYears(donor.birthDate)} ans")
            InfoRow(
                "Dernier don",
                donor.lastDonationDate?.let { DateUtils.format(it) } ?: "Aucun don enregistré"
            )
        }
        // Modifier le nom, la ville et le mot de passe
        AccountSettingsSection(
            currentName = donor.name,
            currentCity = donor.city
        )

        SecondaryButton("Se déconnecter", onClick = onSignOut, modifier = Modifier.fillMaxWidth())
    }
}

/** Une ligne "libellé ... valeur". */
@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = NavyText, fontSize = 14.sp)
        Text(value, color = NavyText, fontSize = 14.sp, fontWeight = FontWeight.Bold)
    }
}