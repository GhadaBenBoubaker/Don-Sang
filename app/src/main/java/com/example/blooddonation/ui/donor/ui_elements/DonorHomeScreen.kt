package com.example.blooddonation.ui.donor.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.blooddonation.ui.donor.state_holder.DonorHomeViewModel
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.TitleBlue

/** Les 3 onglets de l'espace donneur : un libellé et une icône chacun. */
private enum class DonorTab(val label: String, val icon: ImageVector) {
    ALERTS("Alertes", Icons.Default.Notifications),
    HISTORY("Historique", Icons.Default.DateRange),
    PROFILE("Profil", Icons.Default.Person)
}

@Composable
fun DonorHomeScreen(
    onSignedOut: () -> Unit,
    onNavigateToLocation: (String, String) -> Unit,
    viewModel: DonorHomeViewModel = hiltViewModel()
) {
    // Un seul ViewModel pour les 3 onglets : les données restent synchronisées
    val state by viewModel.state.collectAsState()

    // Onglet actuellement affiché (conservé si on tourne l'écran)
    var selectedTab by rememberSaveable { mutableStateOf(DonorTab.ALERTS) }

    // Action de déconnexion, utilisée par la barre du haut ET par l'onglet Profil
    val signOut: () -> Unit = {
        viewModel.signOut()
        onSignedOut()
    }

    // Scaffold = structure d'écran : barre du haut + contenu + barre de navigation en bas.
    // innerPadding évite que le contenu passe sous les barres.
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            DonorTopBar(name = state.donor?.name.orEmpty(), onSignOut = signOut)
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                DonorTab.entries.forEach { tab ->
                    NavigationBarItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            selectedTextColor = BloodRed,
                            indicatorColor = BloodRed,
                            unselectedIconColor = NavyText,
                            unselectedTextColor = NavyText
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val donor = state.donor
        if (state.isLoading || donor == null) {
            Text(
                text = "Chargement…",
                color = NavyText,
                modifier = Modifier.padding(innerPadding).padding(20.dp)
            )
        } else {
            // On affiche le contenu de l'onglet choisi
            when (selectedTab) {
                DonorTab.ALERTS -> AlertsTab(
                    state = state,
                    donor = donor,
                    onRespond = viewModel::respond,
                    onDismissMessage = viewModel::dismissMessage,
                    onLocateHospital = onNavigateToLocation,
                    modifier = Modifier.padding(innerPadding)
                )
                DonorTab.HISTORY -> HistoryTab(
                    history = state.history,
                    modifier = Modifier.padding(innerPadding)
                )
                DonorTab.PROFILE -> ProfileTab(
                    donor = donor,
                    eligibility = state.eligibility,
                    onSignOut = signOut,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

/** Barre du haut, visible sur tous les onglets : "Bienvenue" + nom à gauche, déconnexion à droite. */
@Composable
private fun DonorTopBar(name: String, onSignOut: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()                       // laisse la place à la barre d'état du téléphone
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Bienvenue", color = NavyText, fontSize = 13.sp)
            Text(
                text = name,
                color = BloodRed,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
        }
        TextButton(onClick = onSignOut) {
            Text("Déconnexion", color = TitleBlue, fontWeight = FontWeight.Bold)
        }
    }
}