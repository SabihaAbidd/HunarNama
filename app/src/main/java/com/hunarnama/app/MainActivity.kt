package com.hunarnama.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.hunarnama.app.data.RegistrationMethod
import com.hunarnama.app.ui.screens.*
import com.hunarnama.app.ui.theme.HunarNamaTheme

// ── Navigation routes ─────────────────────────────────────────────────────────
object Routes {
    const val SPLASH        = "splash"

    // Onboarding
    const val ONBOARD_WELCOME         = "onboard_welcome"
    const val ONBOARD_LANGUAGE        = "onboard_language"
    const val ONBOARD_REGISTER_METHOD = "onboard_register_method"
    const val ONBOARD_VOICE_INTRO     = "onboard_voice_intro"
    const val ONBOARD_BENEFITS        = "onboard_benefits"
    const val ONBOARD_PERMISSIONS     = "onboard_permissions"
    const val ONBOARD_PAYMENT         = "onboard_payment"
    const val ONBOARD_COMPLETE        = "onboard_complete"

    // Main tabs
    const val DASHBOARD      = "dashboard"
    const val MAUQAY         = "mauqay"
    const val MAUQAY_DETAIL  = "mauqay_detail/{opportunityId}"
    const val REGISTER       = "register"
    const val MESSAGES       = "messages"
    const val MESSAGE_DETAIL = "message_detail/{conversationId}"
    const val PROFILE        = "profile"

    // Secondary
    const val EDIT_PROFILE          = "edit_profile"
    const val WORKER_PUBLIC_PROFILE = "worker_public_profile"
    const val WALLET                = "wallet"
    const val DEMAND                = "demand"
    const val WORKER_DETAIL         = "worker_detail/{workerId}"
    const val WAKEEL_LOG            = "wakeel_log"
    const val MATCH                 = "match"

    fun mauqayDetail(id: String) = "mauqay_detail/$id"
    fun messageDetail(id: String) = "message_detail/$id"
    fun workerDetail(workerId: String) = "worker_detail/$workerId"
}

private val MAIN_TAB_ROUTES = setOf(
    Routes.DASHBOARD, Routes.MAUQAY, Routes.MAUQAY_DETAIL,
    Routes.REGISTER, Routes.MESSAGES, Routes.MESSAGE_DETAIL,
    Routes.PROFILE, Routes.WALLET
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HunarNamaTheme {
                HunarNamaApp()
            }
        }
    }
}

@Composable
fun HunarNamaApp() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel()
    val agentLog by viewModel.wakeelAgent.actionLog.collectAsState()
    var splashHandled by remember { mutableStateOf(false) }

    val bottomNavItems = listOf(
        Triple(Routes.DASHBOARD, Icons.Outlined.Home,            "Dashboard"),
        Triple(Routes.MAUQAY,    Icons.Outlined.Search,          "Mauqay"),
        Triple(Routes.REGISTER,  Icons.Outlined.AddCircle,       "Hunar Register"),
        Triple(Routes.MESSAGES,  Icons.Outlined.Chat, "Messages"),
        Triple(Routes.PROFILE,   Icons.Outlined.Person,          "Profile")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute != null && MAIN_TAB_ROUTES.any {
        currentRoute == it || currentRoute.substringBefore("/") == it.substringBefore("/")
    }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomNavItems.forEach { (route, icon, label) ->
                        val selected = navBackStackEntry?.destination
                            ?.hierarchy?.any { it.route == route } == true

                        NavigationBarItem(
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (route == Routes.MESSAGES) {
                                            val unread = viewModel.conversations.collectAsState().value.sumOf { it.unreadCount }
                                            if (unread > 0) Badge { Text("$unread") }
                                        }
                                    }
                                ) { Icon(icon, contentDescription = label) }
                            },
                            label = { Text(label, fontSize = 10.sp) },
                            selected = selected,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onEnter = {
                        if (!splashHandled) {
                            splashHandled = true
                            val next = if (viewModel.onboardingComplete.value) Routes.DASHBOARD else Routes.ONBOARD_WELCOME
                            navController.navigate(next) { popUpTo(Routes.SPLASH) { inclusive = true } }
                        }
                    }
                )
            }

            // ── Onboarding ──────────────────────────────────────────────────
            composable(Routes.ONBOARD_WELCOME) {
                OnboardingWelcomeScreen(
                    onNext = { navController.navigate(Routes.ONBOARD_LANGUAGE) },
                    onSkip = {
                        viewModel.completeOnboarding()
                        navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    }
                )
            }
            composable(Routes.ONBOARD_LANGUAGE) {
                val language by viewModel.selectedLanguage.collectAsState()
                OnboardingLanguageScreen(
                    selected = language,
                    onSelect = { viewModel.setLanguage(it) },
                    onConfirm = { navController.navigate(Routes.ONBOARD_REGISTER_METHOD) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ONBOARD_REGISTER_METHOD) {
                val method by viewModel.registrationMethod.collectAsState()
                OnboardingRegisterMethodScreen(
                    selected = method,
                    onSelect = { viewModel.setRegistrationMethod(it) },
                    onNext = {
                        if (method == RegistrationMethod.VOICE) navController.navigate(Routes.ONBOARD_VOICE_INTRO)
                        else navController.navigate(Routes.ONBOARD_BENEFITS)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ONBOARD_VOICE_INTRO) {
                OnboardingVoiceIntroScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.ONBOARD_BENEFITS) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ONBOARD_BENEFITS) {
                OnboardingBenefitsScreen(
                    onNext = { navController.navigate(Routes.ONBOARD_PERMISSIONS) },
                    onSkip = { navController.navigate(Routes.ONBOARD_PERMISSIONS) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ONBOARD_PERMISSIONS) {
                OnboardingPermissionsScreen(
                    viewModel = viewModel,
                    onNext = { navController.navigate(Routes.ONBOARD_PAYMENT) },
                    onSkip = { navController.navigate(Routes.ONBOARD_PAYMENT) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ONBOARD_PAYMENT) {
                val method by viewModel.selectedPaymentMethod.collectAsState()
                OnboardingPaymentMethodScreen(
                    selected = method,
                    onSelect = { viewModel.setPaymentMethod(it) },
                    onNext = { navController.navigate(Routes.ONBOARD_COMPLETE) },
                    onSkip = { navController.navigate(Routes.ONBOARD_COMPLETE) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Routes.ONBOARD_COMPLETE) {
                OnboardingCompleteScreen(
                    onFinish = {
                        viewModel.completeOnboarding()
                        navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    },
                    onLater = {
                        viewModel.completeOnboarding()
                        navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.SPLASH) { inclusive = true } }
                    }
                )
            }

            // ── Main tabs ───────────────────────────────────────────────────
            composable(Routes.DASHBOARD) {
                SkillMapScreen(
                    viewModel = viewModel,
                    onWorkerClick = { workerId -> navController.navigate(Routes.workerDetail(workerId)) },
                    onMatchFound = { navController.navigate(Routes.MATCH) },
                    onOpenDemand = { navController.navigate(Routes.DEMAND) },
                    onOpenWakeelLog = { navController.navigate(Routes.WAKEEL_LOG) }
                )
            }

            composable(Routes.MAUQAY) {
                MauqayListScreen(
                    viewModel = viewModel,
                    onOpportunityClick = { id -> navController.navigate(Routes.mauqayDetail(id)) },
                    onNotificationsClick = { navController.navigate(Routes.MESSAGES) },
                    onAddOpportunity = { navController.navigate(Routes.DEMAND) }
                )
            }
            composable(Routes.MAUQAY_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("opportunityId") ?: return@composable
                MauqayDetailScreen(
                    opportunityId = id,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onApplied = { },
                    onMessagePoster = { navController.navigate(Routes.MESSAGES) }
                )
            }

            composable(Routes.REGISTER) {
                RegisterScreen(
                    viewModel = viewModel,
                    onRegistered = {
                        navController.navigate(Routes.DASHBOARD) { popUpTo(Routes.DASHBOARD) { inclusive = true } }
                    }
                )
            }

            composable(Routes.MESSAGES) {
                MessagesListScreen(
                    viewModel = viewModel,
                    onConversationClick = { id -> navController.navigate(Routes.messageDetail(id)) },
                    onNotificationsClick = { }
                )
            }
            composable(Routes.MESSAGE_DETAIL) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("conversationId") ?: return@composable
                MessageDetailScreen(
                    conversationId = id,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.PROFILE) {
                MeraProfileScreen(
                    viewModel = viewModel,
                    onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                    onViewPublicProfile = { navController.navigate(Routes.WORKER_PUBLIC_PROFILE) },
                    onNotificationsClick = { navController.navigate(Routes.MESSAGES) },
                    onLogout = { }
                )
            }

            // ── Secondary ───────────────────────────────────────────────────
            composable(Routes.EDIT_PROFILE) {
                EditProfileScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
            composable(Routes.WORKER_PUBLIC_PROFILE) {
                WorkerPublicProfileScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onEditProfile = { navController.navigate(Routes.EDIT_PROFILE) },
                    onOpenWallet = { navController.navigate(Routes.WALLET) }
                )
            }
            composable(Routes.WALLET) {
                WalletScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() },
                    onNotificationsClick = { navController.navigate(Routes.MESSAGES) }
                )
            }

            composable(Routes.WORKER_DETAIL) { backStackEntry ->
                val workerId = backStackEntry.arguments?.getString("workerId") ?: ""
                WorkerDetailScreen(
                    workerId = workerId,
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.DEMAND) {
                DemandScreen(
                    viewModel = viewModel,
                    onPosted = { navController.popBackStack() }
                )
            }

            composable(Routes.WAKEEL_LOG) {
                WakeelLogScreen(viewModel = viewModel)
            }

            composable(Routes.MATCH) {
                MatchScreen(
                    viewModel = viewModel,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
