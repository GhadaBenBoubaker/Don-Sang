package com.example.blooddonation.ui

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.blooddonation.common.Constants
import com.example.blooddonation.domain.models.UserRole
import com.example.blooddonation.ui.auth.state_holder.StartViewModel
import com.example.blooddonation.ui.auth.ui_elements.LoginScreen
import com.example.blooddonation.ui.auth.ui_elements.RegisterScreen
import com.example.blooddonation.ui.donor.ui_elements.DonorHomeScreen
import com.example.blooddonation.ui.hospital.ui_elements.HospitalHomeScreen
import com.example.blooddonation.ui.hospital.ui_elements.PublishRequestScreen
import com.example.blooddonation.ui.hospital.ui_elements.RequestDetailScreen
import com.example.blooddonation.ui.hospital_location.ui_elements.HospitalLocationScreen
import com.example.blooddonation.ui.theme.BloodDonationTheme
import com.example.blooddonation.ui.welcome.ui_elements.WelcomeScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BloodDonationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    // Écran de départ : espace de l'utilisateur déjà connecté, ou accueil
                    val startViewModel: StartViewModel = hiltViewModel()
                    val startRoute by startViewModel.startRoute.collectAsState()

                    if (startRoute == null) {
                        // On cherche encore si quelqu'un est connecté : petit chargement
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else {
                        AppNavigation(startDestination = startRoute!!)
                    }
                }
            }
        }
    }
}

/** La "carte" des écrans. startDestination = premier écran affiché. */
@androidx.compose.runtime.Composable
private fun AppNavigation(startDestination: String) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(route = Screen.Welcome.route) {
            WelcomeScreen(
                onNavigateToLogin = { navController.navigate(Screen.Login.route) },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }
        composable(route = Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = { navController.navigate(Screen.Register.route) },
                onBack = { navController.popBackStack() },
                onLoggedIn = { role -> navController.navigateToHome(role) }
            )
        }
        composable(route = Screen.Register.route) {
            RegisterScreen(
                onBack = { navController.popBackStack() },
                onRegistered = { role -> navController.navigateToHome(role) }
            )
        }

        // Espace donneur : 3 onglets + accès à la localisation d'un hôpital
        composable(route = Screen.DonorHome.route) {
            DonorHomeScreen(
                onSignedOut = { navController.navigateToWelcome() },
                onNavigateToLocation = { name, city ->
                    // Uri.encode protège les espaces et les accents dans la route
                    navController.navigate(
                        Screen.HospitalLocation.route + "/${Uri.encode(name)}/${Uri.encode(city)}"
                    )
                }
            )
        }

        // Espace hôpital : 3 onglets
        composable(route = Screen.HospitalHome.route) {
            HospitalHomeScreen(
                onNavigateToPublish = { navController.navigate(Screen.PublishRequest.route) },
                onNavigateToDetail = { id ->
                    navController.navigate(Screen.RequestDetail.route + "/$id")
                },
                onSignedOut = { navController.navigateToWelcome() }
            )
        }
        composable(route = Screen.PublishRequest.route) {
            PublishRequestScreen(onBack = { navController.popBackStack() })
        }
        composable(
            route = Screen.RequestDetail.route + "/{${Constants.PARAM_REQUEST_ID}}"
        ) {
            RequestDetailScreen(onBack = { navController.popBackStack() })
        }

        // Localisation d'un hôpital (API REST OpenStreetMap)
        composable(
            route = Screen.HospitalLocation.route +
                    "/{${Constants.PARAM_HOSPITAL_NAME}}/{${Constants.PARAM_HOSPITAL_CITY}}"
        ) {
            HospitalLocationScreen(onBack = { navController.popBackStack() })
        }
    }
}

/** Va à l'accueil du bon rôle et vide l'historique (le bouton Retour ne revient pas à la connexion). */
private fun NavController.navigateToHome(role: UserRole) {
    val route = if (role == UserRole.DONOR) Screen.DonorHome.route else Screen.HospitalHome.route
    navigate(route) { popUpTo(graph.id) { inclusive = true } }
}

/** Retour à la page d'accueil (après déconnexion) en vidant l'historique. */
private fun NavController.navigateToWelcome() {
    navigate(Screen.Welcome.route) { popUpTo(graph.id) { inclusive = true } }
}