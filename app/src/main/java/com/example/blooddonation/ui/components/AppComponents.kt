package com.example.blooddonation.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.blooddonation.ui.theme.BloodRed
import com.example.blooddonation.ui.theme.NavyText
import com.example.blooddonation.ui.theme.Salmon
import com.example.blooddonation.ui.theme.TitleBlue

/** Grand titre de section : bleu, majuscules, très gras. */
@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TitleBlue,
    textAlign: TextAlign = TextAlign.Center
) {
    Text(
        text = text.uppercase(),
        modifier = modifier,
        color = color,
        fontSize = 28.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Black,
        textAlign = textAlign
    )
}

/** Bouton principal : fond rouge, texte blanc, coins arrondis. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BloodRed, contentColor = Color.White)
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/** Bouton secondaire : fond blanc, bordure et texte rouges. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, BloodRed),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = BloodRed)
    ) {
        Text(text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

/** Pastille saumon avec une icône blanche, un titre et une petite phrase dessous. */
@Composable
fun InfoTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Carré arrondi saumon qui contient l'icône
        Box(
            modifier = Modifier
                .size(64.dp)
                .background(Salmon, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(
            text = title,
            color = NavyText,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = subtitle,
            color = NavyText,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
    }
}

/** Grande carte arrondie avec un titre et une liste de lignes (utilisée pour les 2 rôles). */
@Composable
fun RoleCard(
    title: String,
    lines: List<String>,
    background: Color,
    titleColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(background, RoundedCornerShape(24.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title.uppercase(),
            color = titleColor,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            fontWeight = FontWeight.Black
        )
        lines.forEach { line ->
            Text(text = "•  $line", color = textColor, fontSize = 15.sp)
        }
    }
}