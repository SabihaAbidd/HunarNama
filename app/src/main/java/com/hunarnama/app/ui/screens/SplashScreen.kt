package com.hunarnama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.ui.theme.HunarNamaColors

@Composable
fun SplashScreen(onEnter: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        onEnter()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.JungleInk),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(HunarNamaColors.HaldiGold),
                contentAlignment = Alignment.Center
            ) {
                Text("ہ", fontSize = 36.sp, color = HunarNamaColors.JungleInk, fontWeight = FontWeight.Bold)
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Hunar Nama",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = HunarNamaColors.KitabCream
            )
            Text(
                text = "ہنر نامہ",
                fontSize = 20.sp,
                color = HunarNamaColors.HaldiGold
            )

            Spacer(Modifier.height(4.dp))

            Text(
                text = "Har hunar ki qadr",
                fontSize = 14.sp,
                color = HunarNamaColors.KitabCream.copy(alpha = 0.7f),
                fontStyle = FontStyle.Italic
            )
            Text(
                text = "ہر ہنر کی قدر",
                fontSize = 13.sp,
                color = HunarNamaColors.HaldiGold.copy(alpha = 0.8f)
            )

            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(
                color = HunarNamaColors.HaldiGold,
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp
            )
        }
    }
}