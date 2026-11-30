package com.example.blooddonation.common

object Constants {
    /** Nom affiché dans l'application (change-le comme tu veux). */
    const val APP_NAME = "SangVie"

    /** Délai minimum entre deux dons de sang total. */
    const val MIN_DAYS_BETWEEN_DONATIONS = 56

    /** Nom du paramètre de navigation pour l'id d'une demande. */
    const val PARAM_REQUEST_ID = "requestId"
    /** Âges minimum et maximum pour donner (à adapter selon ton pays). */
    const val MIN_DONOR_AGE = 18
    const val MAX_DONOR_AGE = 65
    /** Adresse de base de l'API de localisation OpenStreetMap (Nominatim). */
    const val NOMINATIM_BASE_URL = "https://nominatim.openstreetmap.org/"

    /** Noms des paramètres de navigation pour localiser un hôpital. */
    const val PARAM_HOSPITAL_NAME = "hospitalName"
    const val PARAM_HOSPITAL_CITY = "hospitalCity"
}