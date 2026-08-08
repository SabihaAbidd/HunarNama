package com.hunarnama.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.data.TransactionStatus
import com.hunarnama.app.data.TransactionType
import com.hunarnama.app.data.UserProfile
import com.hunarnama.app.data.WalletTransaction
import com.hunarnama.app.ui.theme.HunarNamaColors

// ═══════════════════════════════════════════════════════════════════════════════
// Mera Profile — account settings
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun MeraProfileScreen(
    viewModel: MainViewModel,
    onEditProfile: () -> Unit,
    onViewPublicProfile: () -> Unit,
    onNotificationsClick: () -> Unit,
    onLogout: () -> Unit
) {
    val profile by viewModel.userProfile.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Mera Profile", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HunarNamaColors.JungleInk)
                    Text("میرا پروفائل", fontSize = 12.sp, color = HunarNamaColors.MidGray)
                }
                IconButton(onClick = onNotificationsClick) {
                    Icon(Icons.Outlined.Notifications, "Notifications", tint = HunarNamaColors.JungleInk)
                }
            }
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable(onClick = onViewPublicProfile)) {
                Box(
                    modifier = Modifier.size(56.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLimeLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(28.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(profile.fullName.ifBlank { "Add your name" }, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HunarNamaColors.Charcoal)
                    Text(profile.phone.ifBlank { "Add phone number" }, fontSize = 12.sp, color = HunarNamaColors.MidGray)
                    Text(profile.email.ifBlank { "Add email" }, fontSize = 12.sp, color = HunarNamaColors.MidGray)
                    if (profile.isVerified) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Verified, null, tint = HunarNamaColors.GrowthGreen, modifier = Modifier.size(12.dp))
                            Text("Verified Member", fontSize = 11.sp, color = HunarNamaColors.GrowthGreen)
                        }
                    }
                }
                Icon(Icons.Outlined.ChevronRight, null, tint = HunarNamaColors.MidGray)
            }
            Spacer(Modifier.height(20.dp))

            Text("Mohalla Info", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = HunarNamaColors.JungleInk)
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(HunarNamaColors.OnboardingLimeLight)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.LocationOn, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text(profile.areaBlock.ifBlank { "Add area" }, fontWeight = FontWeight.Medium, fontSize = 13.sp)
                    Text(profile.city.ifBlank { "Add city" } + ", Pakistan", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                }
                Text("Badlein", fontSize = 12.sp, color = HunarNamaColors.GrowthGreen, modifier = Modifier.clickable(onClick = onEditProfile))
            }
            Spacer(Modifier.height(20.dp))

            Text("Account Settings", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = HunarNamaColors.JungleInk)
            Spacer(Modifier.height(8.dp))
        }

        item {
            SettingsRow(Icons.Outlined.Person, "Personal Information", "Apni personal details dekhein aur update karein.", onEditProfile)
            SettingsRow(Icons.Outlined.Shield, "Security", "Password, Login & Security settings.", { })
            SettingsRow(Icons.Outlined.Notifications, "Notifications", "Mauqay aur zaroori updates ke preferences.", { })
            SettingsRow(Icons.Outlined.Language, "Language", "App ki zubaan ka intekhab karein.", { }, trailing = profile.language.labelNative)
            SettingsRow(Icons.Outlined.HelpOutline, "Help & Support", "Madad aur rehnumai hasil karein.", { })
            SettingsRow(Icons.Outlined.Info, "About HunarNama", "Version 1.0.0", { })

            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HunarNamaColors.GapRed),
                border = BorderStroke(1.dp, HunarNamaColors.GapRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Logout, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Log Out")
            }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit, trailing: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = HunarNamaColors.Charcoal)
            Text(subtitle, fontSize = 11.sp, color = HunarNamaColors.MidGray)
        }
        trailing?.let { Text(it, fontSize = 12.sp, color = HunarNamaColors.MidGray) }
        Icon(Icons.Outlined.ChevronRight, null, tint = HunarNamaColors.MidGray)
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Public worker profile
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun WorkerPublicProfileScreen(viewModel: MainViewModel, onBack: () -> Unit, onEditProfile: () -> Unit, onOpenWallet: () -> Unit) {
    val profile by viewModel.userProfile.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.JungleInk) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("HUNAR NAMA", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
                    Text("ہنر نامہ", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                }
                Icon(Icons.Outlined.Settings, null, tint = HunarNamaColors.JungleInk)
            }
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(64.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLimeLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(profile.fullName, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = HunarNamaColors.Charcoal)
                        if (profile.isVerified) {
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.Outlined.Verified, null, tint = HunarNamaColors.GrowthGreen, modifier = Modifier.size(14.dp))
                        }
                    }
                    Text("Hunar Provider  ·  ہنر فراہم کنندہ", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                    Text(profile.areaBlock, fontSize = 11.sp, color = HunarNamaColors.MidGray)
                }
                IconButton(onClick = onEditProfile) { Icon(Icons.Outlined.Edit, "Edit", tint = HunarNamaColors.JungleInk) }
            }
            Spacer(Modifier.height(16.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatColumn("${profile.mauqayPosted}", "Mauqay\nمواقع")
                StatColumn("${profile.completedJobs}", "Completed\nمکمل")
                StatColumn("${profile.rating}", "Rating\nدرجہ بندی")
            }
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(HunarNamaColors.JungleInk)
                    .clickable(onClick = onOpenWallet)
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.AccountBalanceWallet, null, tint = HunarNamaColors.OnboardingLime)
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Mera Wallet  میرا والیٹ", fontSize = 11.sp, color = HunarNamaColors.KitabCream.copy(alpha = 0.7f))
                    Text("Rs ${"%,d".format(viewModel.walletBalance)}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = HunarNamaColors.KitabCream)
                }
                OutlinedButton(
                    onClick = onOpenWallet,
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = HunarNamaColors.KitabCream),
                    border = BorderStroke(1.dp, HunarNamaColors.KitabCream.copy(alpha = 0.5f))
                ) { Text("View Wallet", fontSize = 11.sp) }
            }
            Spacer(Modifier.height(16.dp))
        }

        item {
            SettingsRow(Icons.Outlined.Person, "Personal Information  ذاتی معلومات", "", onEditProfile)
            SettingsRow(Icons.Outlined.Build, "Meri Skills  میری مہارتیں", "", { })
            SettingsRow(Icons.Outlined.Photo, "Portfolio  پورٹ فولیو", "", { })
            SettingsRow(Icons.Outlined.WorkspacePremium, "Certificates  سرٹیفیکیٹس", "", { })
            SettingsRow(Icons.Outlined.AccountBalance, "Bank Accounts  بینک اکاؤنٹس", "", { })
            SettingsRow(Icons.Outlined.NotificationsActive, "Notification Settings  اطلاع کی ترتیبات", "", { })
            SettingsRow(Icons.Outlined.PrivacyTip, "Privacy & Security  رازداری اور سیکورٹی", "", { })
            SettingsRow(Icons.Outlined.HelpOutline, "Help & Support  مدد اور تعاون", "", { })
            SettingsRow(Icons.Outlined.Info, "About HunarNama  ہنر نامہ کے بارے میں", "", { })
            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = HunarNamaColors.GapRed),
                border = BorderStroke(1.dp, HunarNamaColors.GapRed),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Logout  لاگ آؤٹ") }
            Spacer(Modifier.height(80.dp))
        }
    }
}

@Composable
private fun StatColumn(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = HunarNamaColors.JungleInk)
        Text(label, fontSize = 10.sp, color = HunarNamaColors.MidGray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Wallet
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun WalletScreen(viewModel: MainViewModel, onBack: () -> Unit, onNotificationsClick: () -> Unit) {
    val transactions by viewModel.walletTransactions.collectAsState()
    var balanceVisible by remember { mutableStateOf(true) }

    val totalAdd = transactions.filter { it.type == TransactionType.ADD && it.status == TransactionStatus.COMPLETE }.sumOf { it.amount }
    val totalSpent = transactions.filter { it.type == TransactionType.PAYMENT && it.status == TransactionStatus.COMPLETE }.sumOf { it.amount }
    val available = viewModel.walletBalance
    val pending = transactions.filter { it.status == TransactionStatus.PENDING }.sumOf { it.amount }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream),
        contentPadding = PaddingValues(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.JungleInk) }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("Mera Wallet", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HunarNamaColors.JungleInk)
                    Text("میرا والیٹ", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                }
                IconButton(onClick = onNotificationsClick) { Icon(Icons.Outlined.Notifications, null, tint = HunarNamaColors.JungleInk) }
            }
            Spacer(Modifier.height(12.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(HunarNamaColors.OnboardingLimeLight)
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Kul Balance", fontSize = 12.sp, color = HunarNamaColors.MidGray)
                    Text("  کل بیلنس", fontSize = 12.sp, color = HunarNamaColors.MidGray)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { balanceVisible = !balanceVisible }, modifier = Modifier.size(20.dp)) {
                        Icon(if (balanceVisible) Icons.Outlined.Visibility else Icons.Outlined.VisibilityOff, null, tint = HunarNamaColors.MidGray, modifier = Modifier.size(16.dp))
                    }
                }
                Text(
                    if (balanceVisible) "Rs ${"%,d".format(available)}.00" else "Rs ••••••",
                    fontWeight = FontWeight.Bold, fontSize = 26.sp, color = HunarNamaColors.JungleInk
                )
                Text("HunarNama Wallet Balance", fontSize = 11.sp, color = HunarNamaColors.MidGray)
            }
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Outlined.AddCircle, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Paise Add Karein", fontSize = 12.sp)
                }
                OutlinedButton(onClick = { }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Outlined.Description, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Statement Dekhein", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(16.dp))

            Text("Quick Summary", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = HunarNamaColors.JungleInk)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SummaryTile("Rs $totalAdd", "Total Add", Modifier.weight(1f))
                SummaryTile("Rs $totalSpent", "Total Kharch", Modifier.weight(1f))
                SummaryTile("Rs $available", "Available", Modifier.weight(1f))
                SummaryTile("Rs $pending", "Pending", Modifier.weight(1f))
            }
            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Recent Transactions", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
                Text("Sab Dekhein", fontSize = 12.sp, color = HunarNamaColors.GrowthGreen)
            }
            Spacer(Modifier.height(8.dp))
        }

        items(transactions, key = { it.id }) { tx ->
            TransactionRow(tx)
            Spacer(Modifier.height(4.dp))
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
private fun SummaryTile(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.clip(RoundedCornerShape(10.dp)).background(HunarNamaColors.CardSurface).border(0.5.dp, HunarNamaColors.LightGray, RoundedCornerShape(10.dp)).padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = HunarNamaColors.JungleInk)
        Text(label, fontSize = 9.sp, color = HunarNamaColors.MidGray, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
    }
}

@Composable
private fun TransactionRow(tx: WalletTransaction) {
    val isCredit = tx.type == TransactionType.ADD || tx.type == TransactionType.EARNING
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(if (isCredit) HunarNamaColors.GrowthGreenLight else HunarNamaColors.GapRedLight),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isCredit) Icons.Outlined.ArrowDownward else Icons.Outlined.ArrowUpward,
                null, tint = if (isCredit) HunarNamaColors.GrowthGreen else HunarNamaColors.GapRed, modifier = Modifier.size(18.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(tx.title, fontWeight = FontWeight.Medium, fontSize = 13.sp, color = HunarNamaColors.Charcoal)
            Text(tx.subtitle, fontSize = 11.sp, color = HunarNamaColors.MidGray)
            Text(java.text.SimpleDateFormat("dd MMM yyyy, hh:mm a", java.util.Locale.getDefault()).format(java.util.Date(tx.timestamp)), fontSize = 10.sp, color = HunarNamaColors.MidGray)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(
                "${if (isCredit) "+" else "-"}Rs ${tx.amount}.00",
                fontWeight = FontWeight.Bold, fontSize = 13.sp,
                color = if (isCredit) HunarNamaColors.GrowthGreen else HunarNamaColors.GapRed
            )
            Text(
                tx.status.name.lowercase().replaceFirstChar { it.uppercase() },
                fontSize = 10.sp,
                color = when (tx.status) {
                    TransactionStatus.COMPLETE -> HunarNamaColors.GrowthGreen
                    TransactionStatus.PENDING -> HunarNamaColors.WarnAmber
                    TransactionStatus.FAILED -> HunarNamaColors.GapRed
                }
            )
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// Edit profile
// ═══════════════════════════════════════════════════════════════════════════════

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditProfileScreen(viewModel: MainViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val stored by viewModel.userProfile.collectAsState()
    var draft by remember(stored) { mutableStateOf(stored) }
    var newSkill by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().background(HunarNamaColors.KitabCream)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.JungleInk) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Edit Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HunarNamaColors.JungleInk)
                Text("پروفائل میں ترمیم", fontSize = 11.sp, color = HunarNamaColors.MidGray)
            }
            Icon(Icons.Outlined.Notifications, null, tint = HunarNamaColors.JungleInk)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLimeLight),
                        contentAlignment = Alignment.Center
                    ) { Icon(Icons.Outlined.Person, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(28.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(draft.fullName.ifBlank { "Your name" }, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Hunar Provider  ہنر فراہم کنندہ", fontSize = 11.sp, color = HunarNamaColors.MidGray)
                        Text(draft.areaBlock, fontSize = 11.sp, color = HunarNamaColors.MidGray)
                    }
                }
            }

            item { SectionLabel("Personal Information  ذاتی معلومات") }
            item { LabeledField("Full Name  پورا نام", draft.fullName) { draft = draft.copy(fullName = it) } }
            item { LabeledField("CNIC  شناختی کارڈ نمبر", draft.cnic) { draft = draft.copy(cnic = it) } }
            item { LabeledField("Email Address  ای میل", draft.email) { draft = draft.copy(email = it) } }
            item { LabeledField("Phone Number  فون نمبر", draft.phone) { draft = draft.copy(phone = it) } }
            item { LabeledField("Date of Birth  پیدائش کی تاریخ", draft.dateOfBirth) { draft = draft.copy(dateOfBirth = it) } }
            item { LabeledField("Gender  جنس", draft.gender) { draft = draft.copy(gender = it) } }

            item { SectionLabel("Address  پتہ") }
            item { LabeledField("House / Street  گھر / سڑک", draft.houseStreet) { draft = draft.copy(houseStreet = it) } }
            item { LabeledField("Area / Block  علاقہ / بلاک", draft.areaBlock) { draft = draft.copy(areaBlock = it) } }
            item { LabeledField("City  شہر", draft.city) { draft = draft.copy(city = it) } }
            item { LabeledField("Province  صوبہ", draft.province) { draft = draft.copy(province = it) } }
            item { LabeledField("Postal Code  پوسٹل کوڈ", draft.postalCode) { draft = draft.copy(postalCode = it) } }

            item { SectionLabel("Skills  مہارتیں") }
            item {
                Column {
                    androidx.compose.foundation.layout.FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        draft.skills.forEach { skill ->
                            Surface(color = HunarNamaColors.OnboardingLimeLight, shape = RoundedCornerShape(8.dp)) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(skill, fontSize = 11.sp, color = HunarNamaColors.JungleInk)
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.Outlined.Close, null, tint = HunarNamaColors.JungleInk,
                                        modifier = Modifier.size(12.dp).clickable {
                                            draft = draft.copy(skills = draft.skills - skill)
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = newSkill,
                            onValueChange = { newSkill = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Add Skill", fontSize = 12.sp) },
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = {
                            if (newSkill.isNotBlank()) {
                                draft = draft.copy(skills = draft.skills + newSkill.trim())
                                newSkill = ""
                            }
                        }) { Icon(Icons.Outlined.AddCircle, "Add", tint = HunarNamaColors.JungleInk) }
                    }
                }
            }

            item { SectionLabel("About Me  تعارف") }
            item {
                OutlinedTextField(
                    value = draft.aboutMe,
                    onValueChange = { draft = draft.copy(aboutMe = it) },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(10.dp)
                )
            }
            item { Spacer(Modifier.height(8.dp)) }
        }

        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) {
                Icon(Icons.Outlined.Close, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Cancel  منسوخ کریں", fontSize = 12.sp)
            }
            Button(
                onClick = {
                    viewModel.updateProfile(draft.copy(language = viewModel.selectedLanguage.value))
                    onSaved()
                },
                modifier = Modifier.weight(1f).height(48.dp),
                colors = ButtonDefaults.buttonColors(containerColor = HunarNamaColors.JungleInk),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.Outlined.Check, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Save Changes  تبدیلیاں محفوظ کریں", fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = HunarNamaColors.JungleInk)
}

@Composable
private fun LabeledField(label: String, value: String, onChange: (String) -> Unit) {
    Column {
        Text(label, fontSize = 11.sp, color = HunarNamaColors.MidGray)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = HunarNamaColors.JungleInk)
        )
    }
}
