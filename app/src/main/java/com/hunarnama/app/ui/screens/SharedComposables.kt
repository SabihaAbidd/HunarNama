package com.hunarnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.ui.theme.HunarNamaColors

@Composable
fun WakeelCard(message: String, icon: ImageVector = Icons.Outlined.AutoAwesome) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HunarNamaColors.JungleInk.copy(alpha = 0.06f)),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, HunarNamaColors.JungleInk.copy(alpha = 0.15f))
    ) {
        Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(icon, "Wakeel", tint = HunarNamaColors.HaldiGold, modifier = Modifier.size(18.dp))
            Text(
                message,
                fontSize = 13.sp,
                color = HunarNamaColors.Charcoal,
                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl),
                lineHeight = 20.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SeverityBadge(severity: String) {
    val color = HunarNamaColors.gapColor(severity)
    Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(4.dp)) {
        Text(
            severity,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            fontSize = 10.sp, fontWeight = FontWeight.Bold, color = color
        )
    }
}

@Composable
fun StatChip(label: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icon, null, modifier = Modifier.size(14.dp), tint = HunarNamaColors.MidGray)
        Text(label, fontSize = 12.sp, color = HunarNamaColors.MidGray)
    }
}

@Composable
fun StatCard(label: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = HunarNamaColors.KitabCreamDark),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(label, fontSize = 10.sp, color = HunarNamaColors.MidGray)
            Text(value, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = HunarNamaColors.Charcoal)
        }
    }
}