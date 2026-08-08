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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.data.*
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.ui.theme.HunarNamaColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(viewModel: MainViewModel, onRegistered: () -> Unit) {
    val scope = rememberCoroutineScope()
    var isRecording by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var extractedResult by remember { mutableStateOf<VoiceExtractionResult?>(null) }
    var followUpQ by remember { mutableStateOf<String?>(null) }

    var name by remember { mutableStateOf("") }
    var selectedSkill by remember { mutableStateOf(SkillCategory.ELECTRICIAN) }
    var experience by remember { mutableStateOf("") }
    var rate by remember { mutableStateOf("") }
    var availability by remember { mutableStateOf(Availability.MORNING) }
    var street by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.KitabCream)
            .verticalScroll(rememberScrollState())
    ) {
        Surface(color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Register your skill", color = HunarNamaColors.HaldiGold, fontSize = 12.sp)
                Text("اپنی مہارت درج کریں", color = HunarNamaColors.KitabCream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isRecording) HunarNamaColors.GapRedLight else HunarNamaColors.KitabCream
                ),
                border = BorderStroke(
                    if (isRecording) 2.dp else 1.dp,
                    if (isRecording) HunarNamaColors.GapRed else HunarNamaColors.JungleInk
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        Icons.Outlined.Mic,
                        null,
                        tint = if (isRecording) HunarNamaColors.GapRed else HunarNamaColors.JungleInk,
                        modifier = Modifier.size(40.dp)
                    )
                    Text(
                        if (isRecording) "Recording... release to stop"
                        else "Hold to speak in Urdu",
                        fontWeight = FontWeight.Medium,
                        color = if (isRecording) HunarNamaColors.GapRed else HunarNamaColors.JungleInk
                    )
                    Text(
                        "مثال: میں رفیق ہوں، بجلی کا کام کرتا ہوں، 22 سال سے",
                        fontSize = 12.sp,
                        color = HunarNamaColors.MidGray,
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodySmall.copy(textDirection = TextDirection.Rtl)
                    )
                    Button(
                        onClick = {
                            if (!isRecording) {
                                isRecording = true
                                viewModel.wakeelVoice.startRecording()
                            } else {
                                isRecording = false
                                isProcessing = true
                                val file = viewModel.wakeelVoice.stopRecording()
                                scope.launch {
                                    val result = if (file != null) {
                                        viewModel.geminiService.extractFromVoice(file)
                                    } else null
                                    extractedResult = result
                                    followUpQ = result?.followUpQuestionUrdu
                                    if (followUpQ != null) {
                                        viewModel.wakeelVoice.speak(followUpQ!!)
                                    }
                                    isProcessing = false
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecording) HunarNamaColors.GapRed else HunarNamaColors.JungleInk
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (isRecording) "Stop recording" else "Start recording")
                    }
                }
            }

            if (isProcessing) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    Text("Gemini samjh raha hai...", fontSize = 13.sp, color = HunarNamaColors.MidGray)
                }
            }

            extractedResult?.let { result ->
                WakeelCard(
                    message = if (followUpQ != null) followUpQ!!
                    else "Shukriya ${result.name ?: ""}! Aap ka andraaj ho gaya. ✓",
                    icon = if (followUpQ != null) Icons.Outlined.HelpOutline else Icons.Outlined.CheckCircle
                )

                LaunchedEffect(result) {
                    result.name?.let { name = it }
                    result.experienceYears?.let { experience = it.toString() }
                    result.rate?.let { rate = it.toString() }
                    result.streetNumber?.let { street = it.toString() }
                }
            }

            HorizontalDivider(color = HunarNamaColors.LightGray)
            Text("Or fill the form:", style = MaterialTheme.typography.labelLarge, color = HunarNamaColors.MidGray)

            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Your name / آپ کا نام") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            var skillExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = skillExpanded, onExpandedChange = { skillExpanded = it }) {
                OutlinedTextField(
                    value = "${selectedSkill.icon} ${selectedSkill.displayName}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Skill / مہارت") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = skillExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = skillExpanded, onDismissRequest = { skillExpanded = false }) {
                    SkillCategory.values().forEach { skill ->
                        DropdownMenuItem(
                            text = { Text("${skill.icon} ${skill.displayName}") },
                            onClick = { selectedSkill = skill; skillExpanded = false }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = experience, onValueChange = { experience = it },
                    label = { Text("Experience (years)") },
                    modifier = Modifier.weight(1f), singleLine = true
                )
                OutlinedTextField(
                    value = street, onValueChange = { street = it },
                    label = { Text("Street no.") },
                    modifier = Modifier.weight(1f), singleLine = true
                )
            }

            OutlinedTextField(
                value = rate, onValueChange = { rate = it },
                label = { Text("Your rate (Rs)") },
                modifier = Modifier.fillMaxWidth(), singleLine = true,
                suffix = { Text("per job") }
            )

            Text("Availability / وقت:", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Availability.values().forEach { avail ->
                    FilterChip(
                        selected = availability == avail,
                        onClick = { availability = avail },
                        label = { Text(avail.labelUrdu) }
                    )
                }
            }

            Button(
                onClick = {
                    if (name.isNotEmpty() && rate.isNotEmpty()) {
                        val worker = Worker(
                            name = name,
                            nameUrdu = name,
                            skill = selectedSkill,
                            experienceYears = experience.toIntOrNull() ?: 0,
                            rateAmount = rate.toIntOrNull() ?: 0,
                            rateUnit = "per job",
                            availability = availability,
                            streetNumber = street.toIntOrNull() ?: 1,
                            marketRateMin = MarketRates.rates[selectedSkill]?.min,
                            marketRateMax = MarketRates.rates[selectedSkill]?.max,
                            rateGapSeverity = if (MarketRates.isUnderpriced(selectedSkill, rate.toIntOrNull() ?: 0))
                                GapSeverity.HIGH else GapSeverity.NONE
                        )
                        viewModel.addWorker(worker)
                        onRegistered()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.JungleInk),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Register — درج کریں", fontSize = 15.sp)
            }
        }
    }
}