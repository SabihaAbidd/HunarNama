package com.hunarnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.data.Opportunity
import com.hunarnama.app.data.OpportunityCategory
import com.hunarnama.app.ui.theme.HunarNamaColors

// ═══════════════════════════════════════════════════════════════════════════════
// Mauqay list
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun MauqayListScreen(
    viewModel: MainViewModel,
    onOpportunityClick: (String) -> Unit,
    onNotificationsClick: () -> Unit,
    onAddOpportunity: () -> Unit = {}
) {
    val opportunities by viewModel.opportunities.collectAsState()
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<OpportunityCategory?>(null) }

    val filtered = remember(opportunities, query, selectedCategory) {
        opportunities.filter { op ->
            (selectedCategory == null || op.category == selectedCategory) &&
                (query.isBlank() || op.title.contains(query, ignoreCase = true) ||
                    op.location.contains(query, ignoreCase = true))
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Mauqay", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HunarNamaColors.JungleInk)
                Text("مواقع", fontSize = 13.sp, color = HunarNamaColors.MidGray)
            }
            IconButton(onClick = onNotificationsClick) {
                Icon(Icons.Outlined.Notifications, "Notifications", tint = HunarNamaColors.JungleInk)
            }
        }

        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Mauqay search karein...", fontSize = 13.sp) },
                        leadingIcon = { Icon(Icons.Outlined.Search, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions.Default,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = HunarNamaColors.JungleInk,
                            unfocusedBorderColor = HunarNamaColors.LightGray
                        )
                    )
                    OutlinedIconButton(onClick = { }, border = BorderStroke(1.dp, HunarNamaColors.LightGray)) {
                        Icon(Icons.Outlined.FilterList, "Filter", tint = HunarNamaColors.JungleInk)
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        CategoryChip("Sab Mauqay", null, selectedCategory) { selectedCategory = null }
                    }
                    items(OpportunityCategory.values().toList()) { cat ->
                        CategoryChip(cat.label, cat, selectedCategory) { selectedCategory = cat }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(HunarNamaColors.OnboardingLimeLight)
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Apne hunar se kamai ka mauqa payein",
                            fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk
                        )
                        Text("Naye mauqay har roz add hote hain.", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = onAddOpportunity,
                            colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.JungleInk),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Naya Mauqa Add Karein", fontSize = 12.sp)
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Outlined.Add, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Featured Mauqay", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = HunarNamaColors.JungleInk)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Sab Dekhein", fontSize = 12.sp, color = HunarNamaColors.GrowthGreen)
                        Icon(Icons.Outlined.ChevronRight, null, tint = HunarNamaColors.GrowthGreen, modifier = Modifier.size(16.dp))
                    }
                }
                Spacer(Modifier.height(10.dp))
            }

            items(filtered, key = { it.id }) { op ->
                OpportunityCard(op, onClick = { onOpportunityClick(op.id) })
                Spacer(Modifier.height(12.dp))
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun CategoryChip(label: String, category: OpportunityCategory?, selected: OpportunityCategory?, onClick: () -> Unit) {
    val isSelected = category == selected
    Surface(
        color = if (isSelected) HunarNamaColors.JungleInk else HunarNamaColors.CardSurface,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (isSelected) Color.Transparent else HunarNamaColors.LightGray),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (isSelected) HunarNamaColors.KitabCream else HunarNamaColors.Charcoal
        )
    }
}

@Composable
private fun OpportunityCard(op: Opportunity, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = HunarNamaColors.CardSurface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(0.5.dp, HunarNamaColors.LightGray)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(12.dp)).background(HunarNamaColors.OnboardingLimeLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Handyman, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (op.isFeatured) BadgeChip("Featured", HunarNamaColors.HaldiGold)
                        if (op.isNew) BadgeChip("New", HunarNamaColors.GrowthGreen)
                    }
                    Text(op.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = HunarNamaColors.Charcoal)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.LocationOn, null, tint = HunarNamaColors.MidGray, modifier = Modifier.size(12.dp))
                        Text(op.location, fontSize = 11.sp, color = HunarNamaColors.MidGray)
                    }
                }
                Icon(Icons.Outlined.BookmarkBorder, null, tint = HunarNamaColors.MidGray)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                op.tags.take(2).forEach { tag ->
                    Surface(color = HunarNamaColors.KitabCreamDark, shape = RoundedCornerShape(6.dp)) {
                        Text(tag, fontSize = 10.sp, color = HunarNamaColors.MidGray, modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp))
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Rs ${op.price}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HunarNamaColors.JungleInk)
                    Text(op.paymentTerm.label, fontSize = 10.sp, color = HunarNamaColors.MidGray)
                }
                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.JungleInk),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Apply Karein", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun BadgeChip(label: String, color: androidx.compose.ui.graphics.Color) {
    Surface(color = color.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp), modifier = Modifier.padding(end = 6.dp, bottom = 4.dp)) {
        Text(label, fontSize = 9.sp, color = color, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Mauqay detail
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun MauqayDetailScreen(
    opportunityId: String,
    viewModel: MainViewModel,
    onBack: () -> Unit,
    onApplied: () -> Unit,
    onMessagePoster: () -> Unit
) {
    val opportunity = remember(opportunityId) { viewModel.getOpportunityById(opportunityId) }
    var applied by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Overview", "Requirements", "Location", "Reviews (12)")

    if (opportunity == null) { onBack(); return }

    Column(modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.JungleInk) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Mauqay Detail", fontWeight = FontWeight.SemiBold, fontSize = 16.sp, color = HunarNamaColors.JungleInk)
                Text("موقع کی تفصیل", fontSize = 11.sp, color = HunarNamaColors.MidGray)
            }
            Icon(Icons.Outlined.Notifications, null, tint = HunarNamaColors.JungleInk)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(HunarNamaColors.OnboardingLimeLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Outlined.Handyman, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        if (opportunity.isFeatured) BadgeChip("Featured", HunarNamaColors.HaldiGold)
                        Text(opportunity.title, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = HunarNamaColors.Charcoal)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, null, tint = HunarNamaColors.MidGray, modifier = Modifier.size(13.dp))
                            Text(opportunity.location, fontSize = 12.sp, color = HunarNamaColors.MidGray)
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Icon(Icons.Outlined.BookmarkBorder, null, tint = HunarNamaColors.MidGray)
                        Text("Rs ${opportunity.price}", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HunarNamaColors.JungleInk)
                        Text(opportunity.paymentTerm.label, fontSize = 10.sp, color = HunarNamaColors.MidGray)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Posted on ${formatDate(opportunity.postedAt)}  ·  👁 ${opportunity.viewCount} Views",
                    fontSize = 11.sp, color = HunarNamaColors.MidGray
                )
                Spacer(Modifier.height(14.dp))
            }

            item {
                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = Color.Transparent,
                    contentColor = HunarNamaColors.JungleInk,
                    edgePadding = 0.dp
                ) {
                    tabs.forEachIndexed { i, label ->
                        Tab(selected = selectedTab == i, onClick = { selectedTab = i }, text = { Text(label, fontSize = 12.sp) })
                    }
                }
                Spacer(Modifier.height(14.dp))
            }

            item {
                Text("Mauqay ki Tafseel", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
                Spacer(Modifier.height(6.dp))
                Text(opportunity.description, fontSize = 13.sp, color = HunarNamaColors.Charcoal, lineHeight = 19.sp)
                Spacer(Modifier.height(16.dp))
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DetailStat(Icons.Outlined.Payments, "Payment Type", opportunity.paymentTerm.label, Modifier.weight(1f))
                    DetailStat(Icons.Outlined.AttachMoney, "Payment", "Rs ${opportunity.price}", Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DetailStat(Icons.Outlined.Schedule, "Estimated Time", opportunity.estimatedTime.ifBlank { "—" }, Modifier.weight(1f))
                    DetailStat(Icons.Outlined.CalendarToday, "Posted On", formatDate(opportunity.postedAt), Modifier.weight(1f))
                }
                Spacer(Modifier.height(16.dp))
            }

            item {
                Text("Tags", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    opportunity.tags.forEach { tag ->
                        Surface(color = HunarNamaColors.KitabCreamDark, shape = RoundedCornerShape(8.dp)) {
                            Text(tag, fontSize = 11.sp, color = HunarNamaColors.MidGray, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            item {
                Text("Mauqa Kisne Post Kiya?", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
                Spacer(Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(containerColor = HunarNamaColors.CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(0.5.dp, HunarNamaColors.LightGray)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(42.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLimeLight),
                            contentAlignment = Alignment.Center
                        ) { Icon(Icons.Outlined.Person, null, tint = HunarNamaColors.JungleInk) }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(opportunity.postedByName, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            Text(opportunity.postedByLocation, fontSize = 11.sp, color = HunarNamaColors.MidGray)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Star, null, tint = HunarNamaColors.HaldiGold, modifier = Modifier.size(12.dp))
                                Text(
                                    "${opportunity.postedByRating}  ·  ${opportunity.postedByCompletedJobs} Completed Jobs",
                                    fontSize = 10.sp, color = HunarNamaColors.MidGray
                                )
                            }
                        }
                        OutlinedButton(onClick = { }, shape = RoundedCornerShape(8.dp)) {
                            Text("View Profile", fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }

            item {
                Text("Location", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
                Spacer(Modifier.height(8.dp))
                Box(
                    modifier = Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(12.dp)).background(HunarNamaColors.KitabCreamDark),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Map, null, tint = HunarNamaColors.MidGray, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text(opportunity.location, fontSize = 12.sp, color = HunarNamaColors.MidGray)
                Spacer(Modifier.height(80.dp))
            }
        }

        if (applied) {
            Text(
                "Application bhej di gayi — poster jaldi rabta karega.",
                fontSize = 11.sp, color = HunarNamaColors.GrowthGreen, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            )
        }
        Column(Modifier.padding(16.dp)) {
            Button(
                onClick = { applied = true; onApplied() },
                enabled = !applied,
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.JungleInk),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Send, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (applied) "Applied ✓" else "Apply Karein")
            }
            Spacer(Modifier.height(8.dp))
            OutlinedButton(
                onClick = onMessagePoster,
                modifier = Modifier.fillMaxWidth().height(46.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Chat, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Message Karein")
            }
        }
    }
}

@Composable
private fun DetailStat(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(HunarNamaColors.OnboardingLimeLight).padding(10.dp)
    ) {
        Icon(icon, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(16.dp))
        Spacer(Modifier.height(4.dp))
        Text(label, fontSize = 10.sp, color = HunarNamaColors.MidGray)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = HunarNamaColors.JungleInk)
    }
}

private fun formatDate(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}
