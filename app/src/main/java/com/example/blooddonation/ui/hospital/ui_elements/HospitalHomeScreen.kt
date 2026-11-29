package com.example.blooddonation.ui.hospital.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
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
import com.example.blooddonation.ui.hospital.state_holder.HospitalHomeViewModel
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.TitleBlue

/** Les 3 onglets de l'espace hôpital : un libellé et une icône chacun. */
private enum class HospitalTab(val label: String, val icon: ImageVector) {
    REQUESTS("Demandes", Icons.Default.Home),
    HISTORY("Historique", Icons.Default.DateRange),
    PROFILE("Profil", Icons.Default.Person)
}

@Composable
fun HospitalHomeScreen(
    onNavigateToPublish: () -> Unit,
    onNavigateToDetail: (String) -> Unit,
    onSignedOut: () -> Unit,
    viewModel: HospitalHomeViewModel = hiltViewModel()
) {
    // Un seul ViewModel pour les 3 onglets : les données restent synchronisées
    val state by viewModel.state.collectAsState()

    // Onglet actuellement affiché (conservé quand on revient du détail d'une demande)
    var selectedTab by rememberSaveable { mutableStateOf(HospitalTab.REQUESTS) }

    // Action de déconnexion, utilisée par la barre du haut ET par l'onglet Profil
    val signOut: () -> Unit = {
        viewModel.signOut()
        onSignedOut()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HospitalTopBar(name = state.hospital?.name.orEmpty(), onSignOut = signOut)
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                HospitalTab.entries.forEach { tab ->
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
        val hospital = state.hospital
        if (state.isLoading || hospital == null) {
            Text(
                text = "Chargement…",
                color = NavyText,
                modifier = Modifier.padding(innerPadding).padding(20.dp)
            )
        } else {
            when (selectedTab) {
                HospitalTab.REQUESTS -> HospitalRequestsTab(
                    state = state,
                    onNavigateToPublish = onNavigateToPublish,
                    onNavigateToDetail = onNavigateToDetail,
                    modifier = Modifier.padding(innerPadding)
                )
                HospitalTab.HISTORY -> HospitalHistoryTab(
                    state = state,
                    onNavigateToDetail = onNavigateToDetail,
                    modifier = Modifier.padding(innerPadding)
                )
                HospitalTab.PROFILE -> HospitalProfileTab(
                    hospital = hospital,
                    state = state,
                    onSignOut = signOut,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

/** Barre du haut, visible sur tous les onglets : "Bienvenue" + nom à gauche, déconnexion à droite. */
@Composable
private fun HospitalTopBar(name: String, onSignOut: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .statusBarsPadding()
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