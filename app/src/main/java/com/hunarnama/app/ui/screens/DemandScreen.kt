package com.hunarnama.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.data.*
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.ui.theme.HunarNamaColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DemandScreen(viewModel: MainViewModel, onPosted: () -> Unit) {
    var selectedSkill by remember { mutableStateOf(SkillCategory.PLUMBER) }
    var urgency by remember { mutableStateOf(Urgency.TODAY) }
    var street by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var requesterName by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.KitabCream)
            .verticalScroll(rememberScrollState())
    ) {
        Surface(color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("Post a need", color = HunarNamaColors.HaldiGold, fontSize = 12.sp)
                Text("کام چاہیے", color = HunarNamaColors.KitabCream, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }

        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {

            var skillExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = skillExpanded, onExpandedChange = { skillExpanded = it }) {
                OutlinedTextField(
                    value = "${selectedSkill.icon} ${selectedSkill.displayName}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Skill needed / کونسا کام") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = skillExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor()
                )
                ExposedDropdownMenu(expanded = skillExpanded, onDismissRequest = { skillExpanded = false }) {
                    SkillCategory.values().forEach { skill ->
                        DropdownMenuItem(
                            text = { Text("${skill.icon} ${skill.displayName} — ${skill.displayUrdu}") },
                            onClick = { selectedSkill = skill; skillExpanded = false }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = requesterName, onValueChange = { requesterName = it },
                label = { Text("Your name / آپ کا نام") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = street, onValueChange = { street = it },
                label = { Text("Your street number") },
                modifier = Modifier.fillMaxWidth(), singleLine = true
            )
            OutlinedTextField(
                value = description, onValueChange = { description = it },
                label = { Text("Describe the work (optional)") },
                modifier = Modifier.fillMaxWidth(), minLines = 2
            )

            Text("Urgency / کب چاہیے:", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Urgency.values().forEach { u ->
                    FilterChip(
                        selected = urgency == u,
                        onClick = { urgency = u },
                        label = { Text(u.labelUrdu) }
                    )
                }
            }

            Button(
                onClick = {
                    val demand = DemandRequest(
                        skill = selectedSkill,
                        requesterName = requesterName.ifEmpty { "House ${street}" },
                        requesterStreet = street.toIntOrNull() ?: 1,
                        urgency = urgency,
                        description = description
                    )
                    viewModel.addDemand(demand)
                    onPosted()
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.JungleInk),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Post request — درج کریں")
            }
        }
    }
}