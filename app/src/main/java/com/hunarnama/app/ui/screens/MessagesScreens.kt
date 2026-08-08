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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.data.ChatMessage
import com.hunarnama.app.data.Conversation
import com.hunarnama.app.data.ConversationCategory
import com.hunarnama.app.data.MessageDeliveryStatus
import com.hunarnama.app.ui.theme.HunarNamaColors

// ═══════════════════════════════════════════════════════════════════════════════
// Messages list
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun MessagesListScreen(
    viewModel: MainViewModel,
    onConversationClick: (String) -> Unit,
    onNotificationsClick: () -> Unit
) {
    val conversations by viewModel.conversations.collectAsState()
    var query by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf<ConversationCategory?>(null) }

    val filtered = remember(conversations, query, selectedFilter) {
        conversations
            .filter { selectedFilter == null || it.category == selectedFilter }
            .filter { query.isBlank() || it.title.contains(query, ignoreCase = true) }
            .sortedByDescending { it.timestamp }
    }

    Column(modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Messages", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HunarNamaColors.JungleInk)
                Text("پیغامات", fontSize = 12.sp, color = HunarNamaColors.MidGray)
            }
            IconButton(onClick = onNotificationsClick) {
                Icon(Icons.Outlined.Notifications, "Notifications", tint = HunarNamaColors.JungleInk)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Search messages...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Outlined.Search, null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HunarNamaColors.JungleInk)
            )
        }
        Spacer(Modifier.height(10.dp))

        LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip("All", null, selectedFilter) { selectedFilter = null }
                    FilterChip("System", ConversationCategory.SYSTEM, selectedFilter) { selectedFilter = ConversationCategory.SYSTEM }
                    FilterChip("Mauqay", ConversationCategory.MAUQAY, selectedFilter) { selectedFilter = ConversationCategory.MAUQAY }
                    FilterChip("Payments", ConversationCategory.PAYMENTS, selectedFilter) { selectedFilter = ConversationCategory.PAYMENTS }
                    FilterChip("Support", ConversationCategory.SUPPORT, selectedFilter) { selectedFilter = ConversationCategory.SUPPORT }
                }
                Spacer(Modifier.height(12.dp))
            }
            items(filtered, key = { it.id }) { convo ->
                ConversationRow(convo, onClick = { onConversationClick(convo.id) })
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, category: ConversationCategory?, selected: ConversationCategory?, onClick: () -> Unit) {
    val isSelected = category == selected
    Surface(
        color = if (isSelected) HunarNamaColors.JungleInk else HunarNamaColors.CardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, if (isSelected) Color.Transparent else HunarNamaColors.LightGray),
        modifier = Modifier.clickable(onClick = onClick)
    ) {
        Text(
            label, fontSize = 11.sp, fontWeight = FontWeight.Medium,
            color = if (isSelected) HunarNamaColors.KitabCream else HunarNamaColors.Charcoal,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

private fun iconFor(category: ConversationCategory): ImageVector = when (category) {
    ConversationCategory.SYSTEM -> Icons.Outlined.Campaign
    ConversationCategory.MAUQAY -> Icons.Outlined.Work
    ConversationCategory.PAYMENTS -> Icons.Outlined.AccountBalanceWallet
    ConversationCategory.SUPPORT -> Icons.Outlined.SupportAgent
    ConversationCategory.PERSON -> Icons.Outlined.Person
    ConversationCategory.COMMUNITY -> Icons.Outlined.Groups
    ConversationCategory.PROMOTION -> Icons.Outlined.Star
}

@Composable
private fun ConversationRow(convo: Conversation, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(44.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLimeLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(iconFor(convo.category), null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(convo.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.Charcoal)
                if (convo.isVerifiedOfficial) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Outlined.Verified, null, tint = HunarNamaColors.GrowthGreen, modifier = Modifier.size(14.dp))
                }
            }
            Text(
                convo.subtitle, fontSize = 12.sp, color = HunarNamaColors.MidGray,
                maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(relativeTime(convo.timestamp), fontSize = 10.sp, color = HunarNamaColors.MidGray)
            if (convo.unreadCount > 0) {
                Spacer(Modifier.height(4.dp))
                Box(
                    modifier = Modifier.size(18.dp).clip(CircleShape).background(HunarNamaColors.GrowthGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${convo.unreadCount}", fontSize = 9.sp, color = HunarNamaColors.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Message detail (chat thread)
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun MessageDetailScreen(conversationId: String, viewModel: MainViewModel, onBack: () -> Unit) {
    val conversation = remember(conversationId) { viewModel.getConversationById(conversationId) }
    val allMessages by viewModel.messages.collectAsState()
    val thread = remember(allMessages, conversationId) { allMessages.filter { it.conversationId == conversationId } }
    var draft by remember { mutableStateOf("") }

    LaunchedEffect(conversationId) { viewModel.markConversationRead(conversationId) }

    if (conversation == null) { onBack(); return }

    Column(modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.JungleInk) }
            Box(
                modifier = Modifier.size(38.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLimeLight),
                contentAlignment = Alignment.Center
            ) {
                Icon(iconFor(conversation.category), null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(conversation.title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = HunarNamaColors.JungleInk)
                    if (conversation.isVerifiedOfficial) {
                        Spacer(Modifier.width(4.dp))
                        Surface(color = HunarNamaColors.GrowthGreenLight, shape = RoundedCornerShape(4.dp)) {
                            Text("Official", fontSize = 9.sp, color = HunarNamaColors.GrowthGreen, modifier = Modifier.padding(horizontal = 4.dp))
                        }
                    }
                }
                Text(java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(conversation.timestamp)), fontSize = 10.sp, color = HunarNamaColors.MidGray)
            }
            Icon(Icons.Outlined.Notifications, null, tint = HunarNamaColors.JungleInk)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(thread, key = { it.id }) { msg -> ChatBubble(msg) }
        }

        if (conversation.category != ConversationCategory.PERSON) {
            Column(Modifier.padding(16.dp)) {
                Text("Mauqa Detail", color = HunarNamaColors.JungleInk, fontSize = 12.sp)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { }) { Icon(Icons.Outlined.AttachFile, null, tint = HunarNamaColors.MidGray) }
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type your message...", fontSize = 13.sp) },
                shape = RoundedCornerShape(24.dp),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HunarNamaColors.JungleInk)
            )
            Spacer(Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (draft.isNotBlank()) {
                        viewModel.sendMessage(conversationId, draft.trim())
                        draft = ""
                    }
                },
                modifier = Modifier.clip(CircleShape).background(HunarNamaColors.JungleInk)
            ) {
                Icon(Icons.Outlined.Send, "Send", tint = HunarNamaColors.KitabCream)
            }
        }
    }
}

@Composable
private fun ChatBubble(message: ChatMessage) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = if (message.isFromUser) Arrangement.End else Arrangement.Start) {
        Column(horizontalAlignment = if (message.isFromUser) Alignment.End else Alignment.Start) {
            Surface(
                color = if (message.isFromUser) HunarNamaColors.JungleInk else HunarNamaColors.OnboardingLimeLight,
                shape = RoundedCornerShape(
                    topStart = 14.dp, topEnd = 14.dp,
                    bottomStart = if (message.isFromUser) 14.dp else 2.dp,
                    bottomEnd = if (message.isFromUser) 2.dp else 14.dp
                ),
                modifier = Modifier.widthIn(max = 260.dp)
            ) {
                Text(
                    message.text,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    fontSize = 13.sp,
                    color = if (message.isFromUser) HunarNamaColors.KitabCream else HunarNamaColors.Charcoal
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(message.timestamp)),
                    fontSize = 9.sp, color = HunarNamaColors.MidGray
                )
                if (message.isFromUser) {
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        if (message.status == MessageDeliveryStatus.READ) Icons.Outlined.DoneAll else Icons.Outlined.Done,
                        null,
                        tint = if (message.status == MessageDeliveryStatus.READ) HunarNamaColors.GrowthGreen else HunarNamaColors.MidGray,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

private fun relativeTime(timestamp: Long): String {
    val diff = System.currentTimeMillis() - timestamp
    val hours = diff / (60 * 60 * 1000)
    return when {
        hours < 1 -> "Now"
        hours < 24 -> "${hours}h ago"
        hours < 48 -> "Yesterday"
        else -> java.text.SimpleDateFormat("dd MMM", java.util.Locale.getDefault()).format(java.util.Date(timestamp))
    }
}
