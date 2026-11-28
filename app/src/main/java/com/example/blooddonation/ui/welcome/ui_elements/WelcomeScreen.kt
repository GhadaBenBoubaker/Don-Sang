package com.example.blooddonation.ui.welcome.ui_elements

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.common.Constants
import com.example.blooddonation.domain.models.BloodType
import com.example.blooddonation.ui.components.InfoTile
import com.example.blooddonation.ui.components.PrimaryButton
import com.example.blooddonation.ui.components.RoleCard
import com.example.blooddonation.ui.components.SecondaryButton
import com.example.blooddonation.ui.components.SectionTitle
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.SoftPink
import com.example.blooddonation.ui.theme.TitleBlue

/**
 * Page d'accueil : présente l'application, puis propose Connexion / Inscription.
 * Écran "statique" : pas de ViewModel, il reçoit seulement 2 actions de navigation.
 */
@Composable
fun WelcomeScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToRegister: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()                 // évite la barre d'état et la barre de navigation
            .verticalScroll(rememberScrollState()) // la page défile
    ) {
        WelcomeTopBar(onNavigateToLogin, onNavigateToRegister)
        HeroSection(onNavigateToLogin, onNavigateToRegister)
        WhySection()
        RolesSection()
        CompatibilitySection()
        FooterSection(onNavigateToRegister)
    }
}

/** Barre du haut : nom de l'app à gauche, boutons Connexion / Inscription à droite. */
@Composable
private fun WelcomeTopBar(onLogin: () -> Unit, onRegister: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = Constants.APP_NAME,
            color = BloodRed,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onLogin) {
                Text("Connexion", color = TitleBlue, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onRegister,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BloodRed, contentColor = Color.White)
            ) {
                Text("Inscription", fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Bloc principal : grand titre, description de l'app, 2 gros boutons. */
@Composable
private fun HeroSection(onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionTitle("Un don, des vies sauvées")
        Spacer(Modifier.height(16.dp))
        Text(
            text = "Cette application met en relation les donneurs de sang et les hôpitaux. " +
                    "Les hôpitaux publient leurs besoins, les donneurs compatibles sont alertés " +
                    "et peuvent répondre en un geste.",
            color = NavyText,
            fontSize = 16.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Créer mon compte", onClick = onRegister, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        SecondaryButton("J'ai déjà un compte", onClick = onLogin, modifier = Modifier.fillMaxWidth())
    }
}

/** Grand bloc rose avec 4 pastilles : pourquoi utiliser l'app. */
@Composable
private fun WhySection() {
    SectionTitle("Le don de sang, c'est…", modifier = Modifier.padding(horizontal = 20.dp))
    Spacer(Modifier.height(20.dp))
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)                       // marge extérieure
            .background(SoftPink, RoundedCornerShape(24.dp))  // fond rose arrondi
            .padding(24.dp),                                   // marge intérieure
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        InfoTile(Icons.Default.Favorite, "Sauver des vies", "Un don peut aider plusieurs patients.")
        InfoTile(Icons.Default.Notifications, "Alertes ciblées", "Tu reçois seulement les demandes compatibles avec ton groupe sanguin.")
        InfoTile(Icons.Default.DateRange, "Éligibilité claire", "L'application calcule pour toi quand tu peux donner à nouveau.")
        InfoTile(Icons.Default.LocationOn, "Proche de toi", "Les hôpitaux publient leurs besoins par ville.")
    }
    Spacer(Modifier.height(40.dp))
}

/** Les deux rôles de l'application : donneur et hôpital. */
@Composable
private fun RolesSection() {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionTitle("Deux rôles, une seule app")
        RoleCard(
            title = "Je suis donneur",
            lines = listOf(
                "Je renseigne mon groupe sanguin et ma ville",
                "Je reçois les alertes compatibles",
                "Je vois si je suis éligible",
                "Je retrouve l'historique de mes dons"
            ),
            background = LightPink,
            titleColor = BloodRed,
            textColor = NavyText
        )
        RoleCard(
            title = "Je suis un hôpital ou un centre",
            lines = listOf(
                "Je publie une demande : groupe, quantité, urgence, lieu",
                "Je suis les donneurs qui répondent",
                "Je clôture la demande quand elle est comblée"
            ),
            background = BloodRed,
            titleColor = Color.White,
            textColor = Color.White
        )
    }
    Spacer(Modifier.height(40.dp))
}

/** Les 8 groupes sanguins (générés depuis l'enum du Domain) + une phrase de compatibilité. */
@Composable
private fun CompatibilitySection() {
    Column(
        modifier = Modifier.padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionTitle("8 groupes sanguins")
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Le groupe O- peut donner à tous les groupes. " +
                    "Le groupe AB+ peut recevoir de tous les groupes.",
            color = NavyText,
            fontSize = 15.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        // On découpe la liste des 8 groupes en 2 lignes de 4 pastilles
        BloodType.entries.chunked(4).forEach { rowTypes ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowTypes.forEach { type ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(SoftPink, RoundedCornerShape(12.dp))
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(type.label, color = BloodRed, fontSize = 18.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
    Spacer(Modifier.height(32.dp))
}

/** Bas de page : dernier appel à l'action. */
@Composable
private fun FooterSection(onRegister: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PrimaryButton("Commencer maintenant", onClick = onRegister, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Text(
            text = "${Constants.APP_NAME} · Projet de TP",
            color = NavyText,
            fontSize = 12.sp
        )
        Spacer(Modifier.height(16.dp))
    }
}