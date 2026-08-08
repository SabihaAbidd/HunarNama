package com.hunarnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.VolumeUp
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
import com.hunarnama.app.data.AgentAction
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.ui.theme.HunarNamaColors

@Composable
fun WakeelLogScreen(viewModel: MainViewModel) {
    val actions by viewModel.wakeelAgent.actionLog.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.KitabCream)
    ) {
        Surface(color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Mohalla Wakeel", color = HunarNamaColors.HaldiGold, fontSize = 12.sp)
                Text("محلہ وکیل", color = HunarNamaColors.KitabCream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Agent actions — every decision explained",
                    color = HunarNamaColors.KitabCream.copy(alpha = 0.6f),
                    fontSize = 12.sp
                )
            }
        }

        if (actions.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Wakeel abhi koi kaam nahi kiya", color = HunarNamaColors.MidGray)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(actions) { action ->
                    AgentActionCard(
                        action = action,
                        onRead = { viewModel.wakeelAgent.markActionRead(action.id) },
                        onSpeak = { viewModel.wakeelVoice.speak(action.reasonUrdu) }
                    )
                }
            }
        }
    }
}

@Composable
fun AgentActionCard(action: AgentAction, onRead: () -> Unit, onSpeak: () -> Unit) {
    val toolColor = when (action.toolName) {
        "send_match_introduction"   -> HunarNamaColors.GrowthGreen
        "send_rate_alert"           -> HunarNamaColors.GapRed
        "raise_gap_alert"           -> HunarNamaColors.GapRed
        "flag_seasonal_opportunity" -> HunarNamaColors.HaldiGold
        else                        -> HunarNamaColors.JungleInk
    }
    val toolLabel = when (action.toolName) {
        "send_match_introduction"   -> "Match made"
        "send_rate_alert"           -> "Rate alert"
        "raise_gap_alert"           -> "Gap alert"
        "flag_seasonal_opportunity" -> "Seasonal alert"
        else                        -> action.toolName
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (!action.isRead) HunarNamaColors.KitabCream else HunarNamaColors.CardSurface
        ),
        border = BorderStroke(if (!action.isRead) 1.5.dp else 0.5.dp, toolColor.copy(if (!action.isRead) 1f else 0.3f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().clickable { onRead() }
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = toolColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        toolLabel,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        fontSize = 11.sp, fontWeight = FontWeight.Medium, color = toolColor
                    )
                }
                IconButton(onClick = onSpeak, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Outlined.VolumeUp, "Speak", tint = HunarNamaColors.MidGray, modifier = Modifier.size(18.dp))
                }
            }

            Spacer(Modifier.height(8.dp))

            action.targetWorkerName?.let {
                Text(it, fontWeight = FontWeight.Medium, fontSize = 14.sp, color = HunarNamaColors.Charcoal)
            }

            Text(
                action.reasonUrdu,
                fontSize = 13.sp,
                color = HunarNamaColors.Charcoal,
                style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl),
                lineHeight = 20.sp
            )

            action.incomeGapRupees?.let {
                Spacer(Modifier.height(4.dp))
                Text("Income gap: Rs $it this week", fontSize = 12.sp, color = HunarNamaColors.GapRed, fontWeight = FontWeight.Medium)
            }

            action.suggestedRate?.let {
                Text("Suggested rate: Rs $it", fontSize = 12.sp, color = HunarNamaColors.GrowthGreen)
            }
        }
    }
}