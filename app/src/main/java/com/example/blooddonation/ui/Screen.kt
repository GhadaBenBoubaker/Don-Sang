package com.example.blooddonation.ui

/** Liste des écrans de l'application, avec leur "route" de navigation. */
sealed class Screen(val route: String) {
    data object Welcome : Screen("welcome_screen")
    data object Login : Screen("login_screen")
    data object Register : Screen("register_screen")
    data object DonorHome : Screen("donor_home_screen")
    data object HospitalHome : Screen("hospital_home_screen")
    data object PublishRequest : Screen("publish_request_screen")
    data object RequestDetail : Screen("request_detail_screen")
    data object HospitalLocation : Screen("hospital_location_screen")
}