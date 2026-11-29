package com.example.blooddonation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.domain.models.Urgency
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.LightPink
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.UrgencyCritical
import com.example.blooddonation.ui.theme.UrgencyNormal
import com.example.blooddonation.ui.theme.UrgencyUrgent

/** Pastille rouge avec le groupe sanguin (ex : "A+"). */
@Composable
fun BloodTypeBadge(label: String, modifier: Modifier = Modifier) {
    Text(
        text = label,
        modifier = modifier
            .background(BloodRed, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
        color = Color.White,
        fontSize = 18.sp,
        fontWeight = FontWeight.Black
    )
}

/** Badge coloré selon l'urgence : vert, orange ou rouge. */
@Composable
fun UrgencyBadge(urgency: Urgency, modifier: Modifier = Modifier) {
    val color = when (urgency) {
        Urgency.NORMAL -> UrgencyNormal
        Urgency.URGENT -> UrgencyUrgent
        Urgency.CRITICAL -> UrgencyCritical
    }
    Text(
        text = urgency.label.uppercase(),
        modifier = modifier
            .background(color, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        color = Color.White,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold
    )
}

/** Bandeau de message avec un bouton OK (n'affiche rien si le message est vide). */
@Composable
fun MessageBanner(message: String, onDismiss: () -> Unit) {
    if (message.isBlank()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LightPink, RoundedCornerShape(12.dp))
            .padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = message, color = NavyText, fontSize = 14.sp, modifier = Modifier.weight(1f))
        TextButton(onClick = onDismiss) {
            Text("OK", color = BloodRed, fontWeight = FontWeight.Bold)
        }
    }
}