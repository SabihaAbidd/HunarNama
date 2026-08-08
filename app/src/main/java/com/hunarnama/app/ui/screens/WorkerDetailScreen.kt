package com.hunarnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.data.*
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.ui.theme.HunarNamaColors

@Composable
fun WorkerDetailScreen(
    workerId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit
) {
    val worker = remember(workerId) { MockData.getWorkerById(workerId) }
    val analysisResult by viewModel.analysisResult.collectAsState()
    val rateGap = remember(analysisResult) {
        analysisResult?.rate_gaps?.find { it.worker_id == workerId }
    }

    if (worker == null) { onBack(); return }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.KitabCream)
            .verticalScroll(rememberScrollState())
    ) {
        Surface(color = HunarNamaColors.JungleInk) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.KitabCream)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(worker.name, color = HunarNamaColors.KitabCream, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("${worker.skill.displayUrdu} · گلی ${worker.streetNumber}", color = HunarNamaColors.HaldiGold, fontSize = 13.sp)
                }
                Text(worker.skill.icon, fontSize = 32.sp)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatCard("Experience", "${worker.experienceYears} years", Modifier.weight(1f))
                StatCard("Jobs this week", "${worker.jobsThisWeek}", Modifier.weight(1f))
                StatCard("Availability", worker.availability.labelUrdu, Modifier.weight(1f))
            }

            if (rateGap != null || (worker.incomeLostThisWeek ?: 0) > 0) {
                val lost = rateGap?.income_lost_max ?: worker.incomeLostThisWeek ?: 0
                val suggested = rateGap?.suggested_rate ?: worker.suggestedRate ?: 0

                Card(
                    colors = CardDefaults.cardColors(containerColor = HunarNamaColors.GapRedLight),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HunarNamaColors.GapRed)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Outlined.TrendingDown, null, tint = HunarNamaColors.GapRed, modifier = Modifier.size(18.dp))
                            Text("Income gap this week", fontWeight = FontWeight.SemiBold, color = HunarNamaColors.GapRed)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Charging now", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                                Text("Rs ${worker.rateAmount}", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = HunarNamaColors.GapRed)
                                Text(worker.rateUnit, fontSize = 11.sp, color = HunarNamaColors.MidGray)
                            }
                            Icon(Icons.Outlined.ArrowForward, null, tint = HunarNamaColors.MidGray)
                            Column(horizontalAlignment = Alignment.End) {
                                Text("Should charge", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                                Text("Rs $suggested", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = HunarNamaColors.GrowthGreen)
                                Text(worker.rateUnit, fontSize = 11.sp, color = HunarNamaColors.MidGray)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = HunarNamaColors.GapRed.copy(alpha = 0.2f))
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Is hafte Rs $lost kum kamaye",
                            fontWeight = FontWeight.Medium,
                            color = HunarNamaColors.GapRed,
                            style = MaterialTheme.typography.bodyMedium.copy(textDirection = TextDirection.Rtl)
                        )
                        rateGap?.reason_urdu?.let {
                            Spacer(Modifier.height(4.dp))
                            Text(it, fontSize = 13.sp, color = HunarNamaColors.Charcoal,
                                style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl))
                        }
                    }
                }
            }

            rateGap?.rate_suggestion_urdu?.let {
                WakeelCard(message = it)
            }

            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.JungleInk),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Visibility, null)
                Spacer(Modifier.width(8.dp))
                Text("Poore mohalle mein dikhao")
            }
        }
    }
}