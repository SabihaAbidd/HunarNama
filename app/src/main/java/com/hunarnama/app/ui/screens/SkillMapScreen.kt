package com.hunarnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.ai.SkillGapResult
import com.hunarnama.app.data.*
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.ui.theme.HunarNamaColors

@Composable
fun SkillMapScreen(
    viewModel: MainViewModel,
    onWorkerClick: (String) -> Unit,
    onMatchFound: () -> Unit,
    onOpenDemand: () -> Unit = {},
    onOpenWakeelLog: () -> Unit = {}
) {
    val workers by viewModel.workers.collectAsState()
    val demands by viewModel.demands.collectAsState()
    val analysisResult by viewModel.analysisResult.collectAsState()
    val isAnalyzing by viewModel.isAnalyzing.collectAsState()
    val isAgentThinking by viewModel.wakeelAgent.isThinking.collectAsState()

    LaunchedEffect(Unit) {
        if (analysisResult == null) {
            viewModel.runMohallAnalysis()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.KitabCream)
    ) {
        Surface(
            color = HunarNamaColors.JungleInk,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("G-10/3 Mohalla", color = HunarNamaColors.HaldiGold, fontSize = 12.sp)
                    Text(
                        "Skill Map",
                        color = HunarNamaColors.KitabCream,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (isAnalyzing || isAgentThinking) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CircularProgressIndicator(
                            color = HunarNamaColors.HaldiGold,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Text("Wakeel thinking...", color = HunarNamaColors.KitabCream.copy(alpha = 0.7f), fontSize = 11.sp)
                    }
                } else {
                    Row {
                        IconButton(onClick = onOpenDemand) {
                            Icon(Icons.Outlined.AddCircleOutline, "Post a demand", tint = HunarNamaColors.KitabCream)
                        }
                        IconButton(onClick = onOpenWakeelLog) {
                            Icon(Icons.Outlined.AutoAwesome, "Wakeel log", tint = HunarNamaColors.KitabCream)
                        }
                        IconButton(onClick = { viewModel.runMohallAnalysis() }) {
                            Icon(Icons.Outlined.Refresh, "Refresh", tint = HunarNamaColors.KitabCream)
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            analysisResult?.skill_gaps?.let { gaps ->
                if (gaps.isNotEmpty()) {
                    item {
                        Text(
                            "Skill gaps in your mohalla",
                            style = MaterialTheme.typography.titleMedium,
                            color = HunarNamaColors.Charcoal,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                    items(gaps) { gap ->
                        GapAlertCard(gap)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Registered workers",
                        style = MaterialTheme.typography.titleMedium,
                        color = HunarNamaColors.Charcoal
                    )
                    Text(
                        "${workers.size} kaarigar",
                        style = MaterialTheme.typography.bodySmall,
                        color = HunarNamaColors.MidGray
                    )
                }
            }
            items(workers) { worker ->
                WorkerCard(worker = worker, onClick = { onWorkerClick(worker.id) })
            }

            analysisResult?.matches?.firstOrNull()?.let {
                item {
                    Spacer(Modifier.height(4.dp))
                    Button(
                        onClick = onMatchFound,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HunarNamaColors.GrowthGreen
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Handshake, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Wakeel ne match banaya — dekhein", fontSize = 14.sp)
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
fun GapAlertCard(gap: SkillGapResult) {
    val bgColor = HunarNamaColors.gapColorLight(gap.severity)
    val borderColor = HunarNamaColors.gapColor(gap.severity)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    gap.skill,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = HunarNamaColors.Charcoal
                )
                SeverityBadge(gap.severity)
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatChip("${gap.demand_count} requests", Icons.Outlined.PeopleAlt)
                StatChip("${gap.supply_count} workers", Icons.Outlined.Build)
            }
            if (gap.alert_message_urdu.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    gap.alert_message_urdu,
                    fontSize = 13.sp,
                    color = HunarNamaColors.Charcoal,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textDirection = TextDirection.Rtl
                    )
                )
            }
            if (gap.opportunity_value_weekly.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Opportunity: ${gap.opportunity_value_weekly}/week",
                    fontSize = 11.sp,
                    color = HunarNamaColors.GrowthGreen,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun WorkerCard(worker: Worker, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = HunarNamaColors.CardSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(0.5.dp, HunarNamaColors.LightGray)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(HunarNamaColors.JungleInkLight.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(worker.skill.icon, fontSize = 22.sp)
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    worker.name,
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = HunarNamaColors.Charcoal
                )
                Text(
                    "${worker.skill.displayName} · Street ${worker.streetNumber}",
                    fontSize = 12.sp,
                    color = HunarNamaColors.MidGray
                )
                Text(
                    "Rs ${worker.rateAmount} ${worker.rateUnit}",
                    fontSize = 12.sp,
                    color = if (worker.rateGapSeverity != GapSeverity.NONE)
                        HunarNamaColors.GapRed else HunarNamaColors.GrowthGreen
                )
            }

            if (worker.incomeLostThisWeek != null && worker.incomeLostThisWeek > 0) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        "-Rs ${worker.incomeLostThisWeek}",
                        fontSize = 12.sp,
                        color = HunarNamaColors.GapRed,
                        fontWeight = FontWeight.Medium
                    )
                    Text("this week", fontSize = 10.sp, color = HunarNamaColors.MidGray)
                }
            }

            Icon(
                Icons.Outlined.ChevronRight, null,
                tint = HunarNamaColors.MidGray,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}