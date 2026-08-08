package com.hunarnama.app.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.hunarnama.app.MainViewModel
import com.hunarnama.app.data.*
import com.hunarnama.app.ui.theme.HunarNamaColors
import kotlinx.coroutines.launch

// ═══════════════════════════════════════════════════════════════════════════════
// Shared chrome
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
private fun OnboardingScaffold(
    onBack: (() -> Unit)? = null,
    onSkip: (() -> Unit)? = null,
    skipAtTop: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.KitabCream)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.Outlined.ArrowBack, "Back", tint = HunarNamaColors.JungleInk)
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }
            if (skipAtTop && onSkip != null) {
                TextButton(onClick = onSkip) {
                    Text("Skip", color = HunarNamaColors.MidGray)
                }
            } else {
                Spacer(Modifier.size(48.dp))
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 24.dp),
            content = content
        )
    }
}

@Composable
private fun OnboardingPrimaryButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = HunarNamaColors.JungleInk,
            disabledContainerColor = HunarNamaColors.JungleInk.copy(alpha = 0.4f)
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(text, color = HunarNamaColors.KitabCream, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}

@Composable
private fun OnboardingSkipText(text: String = "Baad Mein", onClick: () -> Unit) {
    TextButton(onClick = onClick) {
        Text(text, color = HunarNamaColors.MidGray)
    }
}

/** Reused from SplashScreen's dot style so the whole onboarding flow reads as one system. */
@Composable
private fun StepDots(total: Int, activeIndex: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(total) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == activeIndex) 8.dp else 6.dp)
                    .clip(CircleShape)
                    .background(
                        if (index == activeIndex) HunarNamaColors.JungleInk
                        else HunarNamaColors.OnboardingLimeDark
                    )
            )
        }
    }
}

/** Faint mohalla skyline strip used as a footer motif across the onboarding flow. */
@Composable
private fun SkylineFooter(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxWidth().height(80.dp)) {
        val w = size.width
        val h = size.height
        val groundY = h * 0.9f
        val stroke = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        val color = HunarNamaColors.JungleInk.copy(alpha = 0.35f)
        listOf(0.02f, 0.14f, 0.30f, 0.55f, 0.70f, 0.86f).forEachIndexed { i, fx ->
            val bh = h * (0.25f + (i % 3) * 0.12f)
            drawRect(
                color = color,
                topLeft = Offset(w * fx, groundY - bh),
                size = androidx.compose.ui.geometry.Size(w * 0.1f, bh),
                style = stroke
            )
        }
        drawLine(color, Offset(0f, groundY), Offset(w, groundY), 1.dp.toPx())
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 1. Welcome
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OnboardingWelcomeScreen(onNext: () -> Unit, onSkip: () -> Unit) {
    OnboardingScaffold(onSkip = onSkip, skipAtTop = false) {
        Spacer(Modifier.height(24.dp))
        Text(
            "HunarNama", fontSize = 26.sp, fontWeight = FontWeight.Bold,
            color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "ہنرنامہ", fontSize = 18.sp, color = HunarNamaColors.JungleInk,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        Text(
            "Har hunar ki qadr", fontSize = 20.sp, fontWeight = FontWeight.Bold,
            color = HunarNamaColors.GrowthGreen, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "Apna hunar register karein,\nmohalla mein kaam paayein.",
            fontSize = 13.sp, color = HunarNamaColors.MidGray, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.weight(1f))
        RegisterIllustration(modifier = Modifier.fillMaxWidth().height(180.dp))
        Spacer(Modifier.height(20.dp))
        StepDots(total = 4, activeIndex = 0)
        Spacer(Modifier.height(24.dp))
        OnboardingPrimaryButton("Agay Barhein", onClick = onNext)
        Spacer(Modifier.height(8.dp))
        OnboardingSkipText("Skip", onClick = onSkip)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun RegisterIllustration(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        SkylineFooter(modifier = Modifier.align(Alignment.BottomCenter))
        Box(
            modifier = Modifier
                .width(110.dp)
                .height(150.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(HunarNamaColors.CardSurface)
                .border(2.dp, HunarNamaColors.JungleInk, RoundedCornerShape(18.dp))
                .align(Alignment.Center),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(28.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLime),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Outlined.Person, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(16.dp))
                }
                Spacer(Modifier.height(10.dp))
                repeat(3) { i ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            if (i < 2) Icons.Outlined.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            null,
                            tint = if (i < 2) HunarNamaColors.GrowthGreen else HunarNamaColors.LightGray,
                            modifier = Modifier.size(14.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f).height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(HunarNamaColors.KitabCreamDark)
                        )
                    }
                }
            }
        }
        Box(
            modifier = Modifier
                .size(34.dp)
                .align(Alignment.BottomEnd)
                .offset(x = (-24).dp, y = (-30).dp)
                .clip(CircleShape)
                .background(HunarNamaColors.GrowthGreen),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.Check, null, tint = HunarNamaColors.White, modifier = Modifier.size(18.dp))
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 2. Language select
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OnboardingLanguageScreen(
    selected: AppLanguage,
    onSelect: (AppLanguage) -> Unit,
    onConfirm: () -> Unit,
    onBack: () -> Unit
) {
    OnboardingScaffold(onBack = onBack) {
        Spacer(Modifier.height(24.dp))
        Text(
            "Zubaan Chunein", fontSize = 22.sp, fontWeight = FontWeight.Bold,
            color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "Select Language", fontSize = 13.sp, color = HunarNamaColors.MidGray,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        AppLanguage.values().forEach { lang ->
            val isSelected = lang == selected
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(if (isSelected) HunarNamaColors.OnboardingLime else Color.Transparent)
                    .border(
                        2.dp,
                        if (isSelected) Color.Transparent else HunarNamaColors.JungleInk,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable { onSelect(lang) }
                    .padding(vertical = 18.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    lang.labelNative, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                    color = HunarNamaColors.JungleInk
                )
            }
        }
        Spacer(Modifier.weight(1f))
        SkylineFooter()
        Spacer(Modifier.height(16.dp))
        OnboardingPrimaryButton("Tasdeeq Karein", onClick = onConfirm)
        Spacer(Modifier.height(16.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 3. Registration method
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OnboardingRegisterMethodScreen(
    selected: RegistrationMethod?,
    onSelect: (RegistrationMethod) -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit
) {
    OnboardingScaffold(onBack = onBack) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Aap Kaise Register\nKarna Chahtay Hain?",
            fontSize = 21.sp, fontWeight = FontWeight.Bold, color = HunarNamaColors.JungleInk,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Choose how you want to register", fontSize = 13.sp, color = HunarNamaColors.MidGray,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(24.dp))

        RegisterMethodCard(
            title = "Awaaz Se",
            badge = "Recommended",
            subtitle = "Bol kar apna hunar register karein",
            icon = Icons.Outlined.Mic,
            isSelected = selected == RegistrationMethod.VOICE,
            onClick = { onSelect(RegistrationMethod.VOICE) }
        )
        Spacer(Modifier.height(14.dp))
        RegisterMethodCard(
            title = "Type Karein",
            badge = null,
            subtitle = "Khud likh kar maloomat dein",
            icon = Icons.Outlined.Keyboard,
            isSelected = selected == RegistrationMethod.TYPE,
            onClick = { onSelect(RegistrationMethod.TYPE) }
        )

        Spacer(Modifier.height(16.dp))
        Text(
            "Aap baad mein bhi edit kar sakte hain",
            fontSize = 12.sp, color = HunarNamaColors.MidGray,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )

        Spacer(Modifier.weight(1f))
        SkylineFooter()
        Spacer(Modifier.height(16.dp))
        OnboardingPrimaryButton("Agay Barhein", onClick = onNext, enabled = selected != null)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun RegisterMethodCard(
    title: String,
    badge: String?,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) HunarNamaColors.OnboardingLime else Color.Transparent)
            .border(
                2.dp,
                if (isSelected) Color.Transparent else HunarNamaColors.JungleInk.copy(alpha = 0.3f),
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape)
                    .background(HunarNamaColors.KitabCream.copy(alpha = 0.7f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = HunarNamaColors.JungleInk)
                    badge?.let {
                        Surface(color = HunarNamaColors.JungleInk, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                it, color = HunarNamaColors.KitabCream, fontSize = 10.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(subtitle, fontSize = 12.sp, color = HunarNamaColors.MidGray)
            }
        }
        if (isSelected) {
            Box(
                modifier = Modifier.align(Alignment.TopEnd).size(22.dp).clip(CircleShape)
                    .background(HunarNamaColors.JungleInk),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Check, null, tint = HunarNamaColors.KitabCream, modifier = Modifier.size(14.dp))
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 4. Voice intro recording (reuses WakeelVoice — same MediaRecorder path already fixed)
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OnboardingVoiceIntroScreen(viewModel: MainViewModel, onNext: () -> Unit, onBack: () -> Unit) {
    var isRecording by remember { mutableStateOf(false) }
    var elapsedSeconds by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(isRecording) {
        elapsedSeconds = 0
        while (isRecording) {
            kotlinx.coroutines.delay(1000)
            elapsedSeconds += 1
        }
    }

    OnboardingScaffold(onBack = onBack) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Apna Intro Dein", fontSize = 21.sp, fontWeight = FontWeight.Bold,
            color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "Aap apne barey mein batayein\n(naam, hunar, tajurba, rate, maujoodgi)",
            fontSize = 13.sp, color = HunarNamaColors.MidGray, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.weight(1f))

        WaveformBar(isActive = isRecording, modifier = Modifier.fillMaxWidth().height(48.dp))
        Spacer(Modifier.height(12.dp))
        Text(
            "%02d:%02d".format(elapsedSeconds / 60, elapsedSeconds % 60),
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HunarNamaColors.JungleInk,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (isRecording) "Bolna Mukammal?\nRukne ke baad hum samjhenge" else "Shuru karne ke liye neeche dabayein",
            fontSize = 12.sp, color = HunarNamaColors.MidGray, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(if (isRecording) HunarNamaColors.GapRed else HunarNamaColors.JungleInk)
                .clickable {
                    if (!isRecording) {
                        isRecording = true
                        viewModel.wakeelVoice.startRecording()
                    } else {
                        isRecording = false
                        val file = viewModel.wakeelVoice.stopRecording()
                        scope.launch {
                            if (file != null) {
                                viewModel.geminiService.extractFromVoice(file)
                            }
                            onNext()
                        }
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                if (isRecording) Icons.Outlined.Stop else Icons.Outlined.Mic,
                null, tint = HunarNamaColors.KitabCream, modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            if (isRecording) "Rukain" else "Shuru Karein",
            fontSize = 13.sp, color = HunarNamaColors.MidGray,
            modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(20.dp))
        SkylineFooter()
        Spacer(Modifier.height(8.dp))
        StepDots(total = 5, activeIndex = 3)
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun WaveformBar(isActive: Boolean, modifier: Modifier = Modifier) {
    val bars = remember { List(28) { (it * 37 % 17) + 6 } }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(HunarNamaColors.OnboardingLimeLight),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            bars.forEach { h ->
                Box(
                    modifier = Modifier
                        .width(2.5.dp)
                        .height((if (isActive) h else h / 2).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(HunarNamaColors.GrowthGreen)
                )
            }
        }
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 5. Benefits
// ═══════════════════════════════════════════════════════════════════════════════

private data class Benefit(val icon: androidx.compose.ui.graphics.vector.ImageVector, val text: String)

@Composable
fun OnboardingBenefitsScreen(onNext: () -> Unit, onSkip: () -> Unit, onBack: () -> Unit) {
    val benefits = remember {
        listOf(
            Benefit(Icons.Outlined.TrendingUp, "Apne hunar ki visibility barhain"),
            Benefit(Icons.Outlined.Assignment, "Behtar rates aur deals paayein"),
            Benefit(Icons.Outlined.Announcement, "Mohalla updates aur demand se waqif rahein"),
            Benefit(Icons.Outlined.Handshake, "Sahih connections banayen"),
            Benefit(Icons.Outlined.AccountBalanceWallet, "Zyada kamai ke mauqay haasil karein")
        )
    }
    OnboardingScaffold(onBack = onBack) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Kya Faiday Hain?", fontSize = 22.sp, fontWeight = FontWeight.Bold,
            color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "HunarNama aap ko behtar faislay\nkarne mein madad karta hai.",
            fontSize = 13.sp, color = HunarNamaColors.MidGray, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        benefits.forEach { b ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(HunarNamaColors.OnboardingLimeLight)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(34.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLime),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(b.icon, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(18.dp))
                }
                Text(b.text, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = HunarNamaColors.JungleInk)
            }
        }
        Spacer(Modifier.weight(1f))
        SkylineFooter()
        Spacer(Modifier.height(12.dp))
        StepDots(total = 5, activeIndex = 4)
        Spacer(Modifier.height(16.dp))
        OnboardingPrimaryButton("Aagay Barhein", onClick = onNext)
        Spacer(Modifier.height(8.dp))
        OnboardingSkipText("Skip", onClick = onSkip)
        Spacer(Modifier.height(8.dp))
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 6. Permissions — real runtime requests, not just visual toggles
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OnboardingPermissionsScreen(viewModel: MainViewModel, onNext: () -> Unit, onSkip: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val permissions by viewModel.onboardingPermissions.collectAsState()

    fun isGranted(permission: String) =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    // Sync with real OS state whenever this screen appears — a permission granted or
    // revoked outside the app (system settings) must not be misrepresented by stale state.
    LaunchedEffect(Unit) {
        viewModel.updatePermissions {
            it.copy(
                locationGranted = isGranted(Manifest.permission.ACCESS_FINE_LOCATION) ||
                    isGranted(Manifest.permission.ACCESS_COARSE_LOCATION),
                notificationsGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    isGranted(Manifest.permission.POST_NOTIFICATIONS) else true,
                mediaGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    isGranted(Manifest.permission.READ_MEDIA_IMAGES)
                else isGranted(Manifest.permission.READ_EXTERNAL_STORAGE),
                contactsGranted = isGranted(Manifest.permission.READ_CONTACTS)
            )
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val granted = result.values.any { it }
        viewModel.updatePermissions { it.copy(locationGranted = granted) }
    }
    val notificationsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.updatePermissions { it.copy(notificationsGranted = granted) }
    }
    val mediaLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.updatePermissions { it.copy(mediaGranted = granted) }
    }
    val contactsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.updatePermissions { it.copy(contactsGranted = granted) }
    }

    OnboardingScaffold(onBack = onBack) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Ijaazat Dein", fontSize = 22.sp, fontWeight = FontWeight.Bold,
            color = HunarNamaColors.JungleInk, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "Behtar tajurba aur relevant updates ke liye\nneechay di gayi ijaazaton ki zaroorat hai.",
            fontSize = 12.sp, color = HunarNamaColors.MidGray, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        PermissionRow(
            icon = Icons.Outlined.LocationOn,
            title = "Location Access",
            subtitle = "Aap ke ilaqay ki hunarmand aur mauqay dikhane ke liye.",
            granted = permissions.locationGranted,
            onRequest = {
                locationLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            }
        )
        PermissionRow(
            icon = Icons.Outlined.Notifications,
            title = "Notifications",
            subtitle = "Naye mauqay, updates aur zaroori alerts hasil karne ke liye.",
            granted = permissions.notificationsGranted,
            onRequest = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )
        PermissionRow(
            icon = Icons.Outlined.PermMedia,
            title = "Media Access",
            subtitle = "Profile photo upload aur documents attach karne ke liye.",
            granted = permissions.mediaGranted,
            onRequest = {
                val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                    Manifest.permission.READ_MEDIA_IMAGES else Manifest.permission.READ_EXTERNAL_STORAGE
                mediaLauncher.launch(permission)
            }
        )
        PermissionRow(
            icon = Icons.Outlined.ContactPage,
            title = "Contacts Access (Optional)",
            subtitle = "Doston ko invite karne aur connections banane ke liye.",
            granted = permissions.contactsGranted,
            onRequest = { contactsLauncher.launch(Manifest.permission.READ_CONTACTS) }
        )

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HunarNamaColors.OnboardingLimeLight)
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Outlined.Shield, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(20.dp))
            Column {
                Text("Aapka data mehfooz hai", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = HunarNamaColors.JungleInk)
                Text(
                    "Hum aapki maloomat ko kisi ke saath share nahi karte. Privacy hamari zimmedari hai.",
                    fontSize = 11.sp, color = HunarNamaColors.MidGray
                )
            }
        }

        Spacer(Modifier.weight(1f))
        SkylineFooter()
        Spacer(Modifier.height(8.dp))
        StepDots(total = 7, activeIndex = 5)
        Spacer(Modifier.height(16.dp))
        OnboardingPrimaryButton("Jaari Rakhein", onClick = onNext)
        Spacer(Modifier.height(8.dp))
        OnboardingSkipText(onClick = onSkip)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PermissionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(38.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLime),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(20.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
            Text(subtitle, fontSize = 11.sp, color = HunarNamaColors.MidGray)
        }
        Switch(
            checked = granted,
            onCheckedChange = { if (!granted) onRequest() },
            enabled = !granted,
            colors = SwitchDefaults.colors(
                checkedTrackColor = HunarNamaColors.JungleInk,
                checkedThumbColor = HunarNamaColors.KitabCream
            )
        )
    }
}

// ═══════════════════════════════════════════════════════════════════════════════
// 7. Payment method
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OnboardingPaymentMethodScreen(
    selected: PaymentMethodType,
    onSelect: (PaymentMethodType) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onBack: () -> Unit
) {
    OnboardingScaffold(onBack = onBack) {
        Spacer(Modifier.height(20.dp))
        Text(
            "Apni Pasandeeda\nPayment Method Chunein",
            fontSize = 20.sp, fontWeight = FontWeight.Bold, color = HunarNamaColors.JungleInk,
            textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        Text(
            "Aap apne hunar register karne ke liye\nkisi bhi ek tareeqe se payment kar sakte hain.",
            fontSize = 12.sp, color = HunarNamaColors.MidGray, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(18.dp))

        PaymentMethodType.values().forEach { method ->
            val isSelected = method == selected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) HunarNamaColors.OnboardingLime else HunarNamaColors.OnboardingLimeLight)
                    .clickable { onSelect(method) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(38.dp).clip(CircleShape).background(HunarNamaColors.CardSurface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(paymentMethodIcon(method), null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(method.label, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = HunarNamaColors.JungleInk)
                    Text(method.subtitle, fontSize = 11.sp, color = HunarNamaColors.MidGray)
                }
                RadioButton(
                    selected = isSelected,
                    onClick = { onSelect(method) },
                    colors = RadioButtonDefaults.colors(selectedColor = HunarNamaColors.JungleInk)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(HunarNamaColors.OnboardingLimeLight)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(Icons.Outlined.Shield, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(18.dp))
            Text(
                "Aapka data mehfooz hai — Saare payments 100% secure aur encrypted hain.",
                fontSize = 11.sp, color = HunarNamaColors.MidGray
            )
        }

        Spacer(Modifier.weight(1f))
        SkylineFooter()
        Spacer(Modifier.height(8.dp))
        StepDots(total = 7, activeIndex = 6)
        Spacer(Modifier.height(16.dp))
        OnboardingPrimaryButton("Agay Barhein", onClick = onNext)
        Spacer(Modifier.height(8.dp))
        OnboardingSkipText(onClick = onSkip)
        Spacer(Modifier.height(8.dp))
    }
}

private fun paymentMethodIcon(method: PaymentMethodType) = when (method) {
    PaymentMethodType.CARD -> Icons.Outlined.CreditCard
    PaymentMethodType.EASYPAISA -> Icons.Outlined.AccountBalanceWallet
    PaymentMethodType.JAZZCASH -> Icons.Outlined.AccountBalanceWallet
    PaymentMethodType.BANK_TRANSFER -> Icons.Outlined.AccountBalance
    PaymentMethodType.WALLET -> Icons.Outlined.Wallet
}

// ═══════════════════════════════════════════════════════════════════════════════
// 8. Complete
// ═══════════════════════════════════════════════════════════════════════════════

@Composable
fun OnboardingCompleteScreen(onFinish: () -> Unit, onLater: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(HunarNamaColors.OnboardingLimeLight)
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onLater) { Text("Skip", color = HunarNamaColors.MidGray) }
        }
        Spacer(Modifier.height(24.dp))
        Box(contentAlignment = Alignment.Center) {
            HunarNamaLogoMarkPublic(size = 84.dp)
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .align(Alignment.BottomStart)
                    .offset(x = 6.dp, y = (-4).dp)
                    .clip(CircleShape)
                    .background(HunarNamaColors.OnboardingLime),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Check, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(16.dp))
            }
        }
        Spacer(Modifier.height(20.dp))
        Text(
            "Mukammal!", fontSize = 24.sp, fontWeight = FontWeight.Bold,
            color = HunarNamaColors.GrowthGreen, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center
        )
        Text(
            "Aapka profile tayyar hai.\nAb aap mohalle mein apna hunar\nregister kar sakte hain aur behtareen mauqay hasil kar sakte hain.",
            fontSize = 13.sp, color = HunarNamaColors.MidGray, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))

        val cards = listOf(
            Icons.Outlined.PostAdd to "Hunar\nRegister Karein",
            Icons.Outlined.Search to "Mauqay\nDhoondhein",
            Icons.Outlined.NotificationsActive to "Updates\nHasil Karein",
            Icons.Outlined.Groups to "Mohalla\nSe Juden"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            cards.forEach { (icon, label) ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(HunarNamaColors.CardSurface)
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(30.dp).clip(CircleShape).background(HunarNamaColors.OnboardingLime),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(16.dp))
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(label, fontSize = 10.sp, textAlign = TextAlign.Center, color = HunarNamaColors.JungleInk)
                }
            }
        }

        Spacer(Modifier.weight(1f))
        SkylineFooter()
        Spacer(Modifier.height(12.dp))
        OnboardingPrimaryButton("Chaliye Shuru Karte Hain", onClick = onFinish)
        Spacer(Modifier.height(8.dp))
        OnboardingSkipText(onClick = onLater)
        Spacer(Modifier.height(16.dp))
    }
}

/** Small reuse of the splash logo mark at a size suitable for the completion card. */
@Composable
private fun HunarNamaLogoMarkPublic(size: androidx.compose.ui.unit.Dp) {
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(20.dp)).background(HunarNamaColors.CardSurface),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Article, null, tint = HunarNamaColors.JungleInk, modifier = Modifier.size(size * 0.5f))
    }
}
