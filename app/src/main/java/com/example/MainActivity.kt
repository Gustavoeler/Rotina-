package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ShowChart
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.ui.RotinaViewModel
import com.example.ui.screens.ActiveGymWorkoutOverlay
import com.example.ui.screens.ActiveHomeWorkoutOverlay
import com.example.ui.screens.AiCoachSheet
import com.example.ui.screens.CasaScreen
import com.example.ui.screens.HojeScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProgressoScreen
import com.example.ui.screens.QuickCreateTaskSheet
import com.example.ui.screens.TarefasScreen
import com.example.ui.screens.TreinoScreen
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.RotinaTheme
import com.example.ui.theme.TextMuted
import com.example.ui.theme.VoltLime

const val ROUTE_HOJE = "hoje"
const val ROUTE_TREINO = "treino"
const val ROUTE_CASA = "casa"
const val ROUTE_TAREFAS = "tarefas"
const val ROUTE_PROGRESSO = "progresso"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            RotinaTheme {
                RotinaAppRoot()
            }
        }
    }
}

@Composable
fun RotinaAppRoot(
    viewModel: RotinaViewModel = viewModel()
) {
    val mainState by viewModel.mainState.collectAsStateWithLifecycle()
    val activeGymWorkout by viewModel.activeGymWorkout.collectAsStateWithLifecycle()
    val activeHomeWorkout by viewModel.activeHomeWorkout.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val aiStreamState by viewModel.aiStreamState.collectAsStateWithLifecycle()

    var showNewTaskSheet by remember { mutableStateOf(false) }
    var showAiCoachSheet by remember { mutableStateOf(false) }
    var aiPrefill by remember { mutableStateOf<String?>(null) }

    if (!mainState.isLoaded) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ObsidianBg),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = VoltLime)
        }
        return
    }

    if (!mainState.profile.onboardingCompleted) {
        OnboardingScreen(
            initialProfile = mainState.profile,
            onFinish = { weight, daysCsv, equipment ->
                viewModel.completeOnboarding(weight, daysCsv, equipment)
            }
        )
        return
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: ROUTE_HOJE

    val destinations = remember {
        listOf(
            NavDestinationItem(ROUTE_HOJE, R.string.nav_today, Icons.Filled.Today, Icons.Outlined.Today),
            NavDestinationItem(ROUTE_TREINO, R.string.nav_gym, Icons.Filled.FitnessCenter, Icons.Outlined.FitnessCenter),
            NavDestinationItem(ROUTE_CASA, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
            NavDestinationItem(ROUTE_TAREFAS, R.string.nav_tasks, Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
            NavDestinationItem(ROUTE_PROGRESSO, R.string.nav_progress, Icons.Filled.ShowChart, Icons.Outlined.ShowChart)
        )
    }

    fun navigateToTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 680.dp

            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = ObsidianBg,
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useNavRail) {
                        NavigationBar(
                            containerColor = ObsidianSurface,
                            tonalElevation = 0.dp
                        ) {
                            destinations.forEach { item ->
                                val selected = currentRoute == item.route
                                val label = stringResource(item.labelRes)
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = OnVoltLime,
                                        selectedTextColor = VoltLime,
                                        indicatorColor = VoltLime,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("nav_${item.route}")
                                )
                            }
                        }
                    }
                },
                floatingActionButton = {
                    ExtendedFloatingActionButton(
                        onClick = {
                            aiPrefill = null
                            showAiCoachSheet = true
                        },
                        containerColor = VoltLime,
                        contentColor = OnVoltLime,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("floating_ai_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = stringResource(R.string.ai_assistant_cd),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("IA", fontWeight = FontWeight.Bold)
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useNavRail) {
                        NavigationRail(
                            containerColor = ObsidianSurface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            destinations.forEach { item ->
                                val selected = currentRoute == item.route
                                val label = stringResource(item.labelRes)
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateToTab(item.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = label
                                        )
                                    },
                                    label = { Text(label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = OnVoltLime,
                                        selectedTextColor = VoltLime,
                                        indicatorColor = VoltLime,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted
                                    ),
                                    modifier = Modifier.testTag("rail_${item.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOJE,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(ObsidianBg)
                    ) {
                        composable(ROUTE_HOJE) {
                            HojeScreen(
                                state = mainState,
                                onStartGymWorkout = { plan -> viewModel.startGymWorkout(plan) },
                                onOpenHomeWorkoutTab = { navigateToTab(ROUTE_CASA) },
                                onStartHomeWorkout = { mode -> viewModel.startHomeWorkout(mode, isCircuitMode = true) },
                                onToggleHomeDone = { mode -> viewModel.quickToggleTodayHomeDone(mode) },
                                onToggleTask = { task -> viewModel.toggleTask(task) },
                                onQuickAddTask = { showNewTaskSheet = true },
                                onOpenProgressTab = { navigateToTab(ROUTE_PROGRESSO) }
                            )
                        }
                        composable(ROUTE_TREINO) {
                            TreinoScreen(
                                state = mainState,
                                onStartWorkout = { plan -> viewModel.startGymWorkout(plan) }
                            )
                        }
                        composable(ROUTE_CASA) {
                            CasaScreen(
                                state = mainState,
                                onStartHomeWorkout = { mode, isCircuit ->
                                    viewModel.startHomeWorkout(mode, isCircuit)
                                },
                                onLogMaxRep = { ex, reps -> viewModel.logHomeMaxRep(ex, reps) },
                                onAskAiAdjustHome = {
                                    aiPrefill = "Ajuste meu treino em casa de hoje considerando meu treino de academia."
                                    showAiCoachSheet = true
                                }
                            )
                        }
                        composable(ROUTE_TAREFAS) {
                            TarefasScreen(
                                state = mainState,
                                onOpenNewTaskSheet = { showNewTaskSheet = true },
                                onToggleTask = { task -> viewModel.toggleTask(task) },
                                onDeleteTask = { id -> viewModel.deleteTask(id) }
                            )
                        }
                        composable(ROUTE_PROGRESSO) {
                            ProgressoScreen(
                                state = mainState,
                                onAddMeasurement = { w, c, s, a, wa ->
                                    viewModel.addMeasurement(w, c, s, a, wa)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Fullscreen Active Gym Workout Overlay
        activeGymWorkout?.let { activeGym ->
            ActiveGymWorkoutOverlay(
                state = activeGym,
                onAdjustWeight = { exId, setNum, delta -> viewModel.adjustSetWeight(exId, setNum, delta) },
                onAdjustReps = { exId, setNum, delta -> viewModel.adjustSetReps(exId, setNum, delta) },
                onToggleSetDone = { exId, setNum -> viewModel.toggleSetDone(exId, setNum) },
                onApplyProgression = { exId -> viewModel.applyProgressionIncrease(exId) },
                onAdjustRest = { delta -> viewModel.adjustRestTimer(delta) },
                onSkipRest = { viewModel.skipRestTimer() },
                onFinishWorkout = { viewModel.finishGymWorkout() },
                onDismiss = { viewModel.dismissActiveGymWorkout() }
            )
        }

        // Fullscreen Active Home Workout Overlay
        activeHomeWorkout?.let { activeHome ->
            ActiveHomeWorkoutOverlay(
                state = activeHome,
                onToggleCircuitMode = { isCircuit -> viewModel.toggleHomeCircuitMode(isCircuit) },
                onToggleTimerRunning = { viewModel.toggleHomeTimerRunning() },
                onSkipStep = { viewModel.skipHomeStep() },
                onFinishWorkout = { viewModel.finishActiveHomeWorkout() },
                onDismiss = { viewModel.dismissActiveHomeWorkout() }
            )
        }
    }

    if (showNewTaskSheet) {
        QuickCreateTaskSheet(
            onDismiss = { showNewTaskSheet = false },
            onSave = { title, due, priority, category, recurrence, remEnabled, remHour, remMin ->
                viewModel.createTask(
                    title = title,
                    dueDateEpochDay = due,
                    priority = priority,
                    category = category,
                    recurrence = recurrence,
                    reminderEnabled = remEnabled,
                    reminderHour = remHour,
                    reminderMinute = remMin
                )
                showNewTaskSheet = false
            }
        )
    }

    if (showAiCoachSheet) {
        AiCoachSheet(
            messages = chatMessages,
            streamState = aiStreamState,
            initialPrefill = aiPrefill,
            onSendMessage = { msg -> viewModel.sendAiMessage(msg) },
            onClearError = { viewModel.clearAiError() },
            onDismiss = { showAiCoachSheet = false }
        )
    }
}
