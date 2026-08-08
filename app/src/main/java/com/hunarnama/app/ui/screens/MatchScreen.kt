package com.hunarnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Message
import androidx.compose.material.icons.outlined.Send
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.ui.theme.HunarNamaColors

@Composable
fun MatchScreen(viewModel: MainViewModel, onBack: () -> Unit) {
    val match by viewModel.analysisResult.collectAsState()
    val firstMatch = match?.matches?.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.KitabCream)
    ) {
        Surface(color = HunarNamaColors.GrowthGreen, modifier = Modifier.fillMaxWidth()) {
            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.KitabCream)
                }
                Column {
                    Text("Match banaya!", color = HunarNamaColors.KitabCream, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("Wakeel ne yeh rishta joda", color = HunarNamaColors.KitabCream.copy(alpha = 0.8f), fontSize = 12.sp)
                }
            }
        }

        if (firstMatch == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = HunarNamaColors.JungleInk)
                    Spacer(Modifier.height(12.dp))
                    Text("Wakeel match dhoond raha hai...", color = HunarNamaColors.MidGray)
                }
            }
            return@Column
        }

        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = HunarNamaColors.GrowthGreenLight),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${firstMatch.compatibility_score}%", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = HunarNamaColors.GrowthGreen)
                    Text("compatibility", color = HunarNamaColors.MidGray, fontSize = 13.sp)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = HunarNamaColors.CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, HunarNamaColors.LightGray)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Worker", fontSize = 10.sp, color = HunarNamaColors.MidGray)
                        Text(firstMatch.worker_name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        Text("Rs ${firstMatch.suggested_rate}", color = HunarNamaColors.GrowthGreen, fontSize = 13.sp)
                    }
                }
                Icon(Icons.Outlined.Handshake, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(28.dp).align(Alignment.CenterVertically))
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = HunarNamaColors.CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, HunarNamaColors.LightGray)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Needs", fontSize = 10.sp, color = HunarNamaColors.MidGray)
                        Text(firstMatch.requester_name, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = HunarNamaColors.JungleInk.copy(alpha = 0.05f)),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, HunarNamaColors.JungleInk.copy(alpha = 0.2f))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Message, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(16.dp))
                        Text("Taaruf ka paigham", fontWeight = FontWeight.Medium, color = HunarNamaColors.JungleInk)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        firstMatch.intro_message_urdu,
                        fontSize = 14.sp,
                        color = HunarNamaColors.Charcoal,
                        style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                        lineHeight = 22.sp
                    )
                }
            }

            WakeelCard(firstMatch.agent_reason_urdu)

            Button(
                onClick = { viewModel.wakeelVoice.speak(firstMatch.intro_message_urdu) },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.GrowthGreen),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Send, null)
                Spacer(Modifier.width(8.dp))
                Text("Paigham bhejna — تعارف بھیجیں")
            }
        }
    }
}