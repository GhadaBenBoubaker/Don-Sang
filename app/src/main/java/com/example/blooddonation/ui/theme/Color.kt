package com.example.blooddonation.ui.theme

import androidx.compose.ui.graphics.Color

// ---- Palette de l'application (inspirée d'un style "santé" : rouge + bleu + rose pâle) ----

val BloodRed = Color(0xFFE02D26)     // boutons principaux, titres de cartes
val TitleBlue = Color(0xFF0A8FD6)    // grands titres de sections
val NavyText = Color(0xFF1F2A5A)     // texte courant (bleu marine)
val SoftPink = Color(0xFFFEEEEC)     // fond des grands blocs
val LightPink = Color(0xFFF9D2CF)    // fond des cartes claires
val Salmon = Color(0xFFF9706A)       // pastilles d'icônes

// Couleurs d'urgence d'une demande (utilisées plus tard)
val UrgencyNormal = Color(0xFF2E7D32)
val UrgencyUrgent = Color(0xFFEF6C00)
val UrgencyCritical = BloodRed