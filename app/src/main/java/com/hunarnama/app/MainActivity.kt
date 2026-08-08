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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.hunarnama.app.ui.screens.*
import com.hunarnama.app.ui.theme.HunarNamaTheme

// ── Navigation routes ─────────────────────────────────────────────────────────
object Routes {
    const val SPLASH       = "splash"
    const val SKILL_MAP    = "skill_map"
    const val REGISTER     = "register"
    const val DEMAND       = "demand"
    const val WORKER_DETAIL = "worker_detail/{workerId}"
    const val WAKEEL_LOG   = "wakeel_log"
    const val MATCH        = "match"

    fun workerDetail(workerId: String) = "worker_detail/$workerId"
}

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

    // Bottom nav items
    val bottomNavItems = listOf(
        Triple(Routes.SKILL_MAP, Icons.Outlined.GridView,       "Mohalla"),
        Triple(Routes.REGISTER,  Icons.Outlined.RecordVoiceOver,"Register"),
        Triple(Routes.DEMAND,    Icons.Outlined.AddCircleOutline,"Need"),
        Triple(Routes.WAKEEL_LOG,Icons.Outlined.AutoAwesome,    "Wakeel")
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute != Routes.SPLASH

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    bottomNavItems.forEach { (route, icon, label) ->
                        val selected = navBackStackEntry?.destination
                            ?.hierarchy?.any { it.route == route } == true

                        NavigationBarItem(
                            icon = {
                                BadgedBox(
                                    badge = {
                                        // Show unread count badge on Wakeel tab
                                        if (route == Routes.WAKEEL_LOG) {
                                            val unread = agentLog.count { !it.isRead }
                                            if (unread > 0) Badge { Text("$unread") }
                                        }
                                    }
                                ) { Icon(icon, contentDescription = label) }
                            },
                            label = { Text(label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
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
                        navController.navigate(Routes.SKILL_MAP) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.SKILL_MAP) {
                SkillMapScreen(
                    viewModel = viewModel,
                    onWorkerClick = { workerId ->
                        navController.navigate(Routes.workerDetail(workerId))
                    },
                    onMatchFound = {
                        navController.navigate(Routes.MATCH)
                    }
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

            composable(Routes.REGISTER) {
                RegisterScreen(
                    viewModel = viewModel,
                    onRegistered = {
                        navController.navigate(Routes.SKILL_MAP) {
                            popUpTo(Routes.SKILL_MAP) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.DEMAND) {
                DemandScreen(
                    viewModel = viewModel,
                    onPosted = {
                        navController.navigate(Routes.SKILL_MAP) {
                            popUpTo(Routes.SKILL_MAP) { inclusive = true }
                        }
                    }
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
