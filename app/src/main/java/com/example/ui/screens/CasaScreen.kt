package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.HomeExercise
import com.example.data.model.HomeWorkoutCatalog
import com.example.data.model.HomeWorkoutMode
import com.example.ui.ActiveHomeWorkoutState
import com.example.ui.CircuitPhase
import com.example.ui.RotinaMainState
import com.example.ui.components.AnimatedExercisePoseView
import com.example.ui.components.ChartPoint
import com.example.ui.components.MetricLineChart
import com.example.ui.theme.CyanContainer
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnCyanContainer
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime
import com.example.util.DateUtils

@Composable
fun CasaScreen(
    state: RotinaMainState,
    onStartHomeWorkout: (mode: HomeWorkoutMode, isCircuit: Boolean) -> Unit,
    onLogMaxRep: (HomeExercise, Int) -> Unit,
    onAskAiAdjustHome: () -> Unit
) {
    var isCircuitSelected by remember { mutableStateOf(true) }
    var selectedTrackExercise by remember {
        mutableStateOf(HomeWorkoutCatalog.trackableMaxRepExercises.first())
    }
    var maxRepInput by remember(selectedTrackExercise.key) {
        mutableIntStateOf(selectedTrackExercise.defaultReps)
    }

    val recommendedMode = state.recommendedHomeMode
    val todayIsChestShoulders = state.todayGymPlan?.isPriorityChestOrShoulders == true

    val logsForSelected = state.homeMaxReps
        .filter { it.exerciseKey == selectedTrackExercise.key }
        .sortedBy { it.timestamp }
    val latestMaxRep = logsForSelected.lastOrNull()?.reps
    val progressionUnlocked = latestMaxRep != null && latestMaxRep >= selectedTrackExercise.progressionThresholdReps

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Treino em Casa",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Sessões de 10 a 20 min • Sem equipamento • Complemento para fazer antes, depois ou em outro horário",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Smart Sync Banner with Today's Gym Focus
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = CyanContainer,
                border = BorderStroke(1.dp, CyanPulse.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = CyanPulse, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Ajuste inteligente de hoje",
                            style = MaterialTheme.typography.titleSmall,
                            color = CyanPulse
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (todayIsChestShoulders) {
                            "Hoje sua academia já foca Peito e Ombros. Recomendamos o modo Abdômen ou Queima para não sobrecarregar esses músculos!"
                        } else {
                            "Hoje sua academia não foca Peito e Ombros — ótimo momento para fazer o modo Foco Peito e Ombros ou Queima em casa!"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OnCyanContainer
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onAskAiAdjustHome,
                        border = BorderStroke(1.dp, CyanPulse),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.height(44.dp)
                    ) {
                        Text("Pedir ajuste personalizado à IA", color = CyanPulse, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Circuit toggle
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ObsidianSurface,
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Modo Circuito (40s ativo / 20s desc.)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = if (isCircuitSelected) "Timer contínuo automático entre exercícios" else "Ritmo livre por repetições + timer opcional",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = isCircuitSelected,
                        onCheckedChange = { isCircuitSelected = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = CyanPulse, checkedThumbColor = Color.Black),
                        modifier = Modifier.testTag("home_circuit_switch")
                    )
                }
            }
        }

        // 3 Session Mode Cards
        items(HomeWorkoutMode.entries, key = { it.id }) { mode ->
            val isRecommended = mode == recommendedMode
            val exercises = remember(mode) { HomeWorkoutCatalog.exercisesForMode(mode) }
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(
                    width = if (isRecommended) 1.5.dp else 1.dp,
                    color = if (isRecommended) CyanPulse else ObsidianOutline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                            if (isRecommended) {
                                Surface(
                                    color = CyanPulse,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "RECOMENDADO",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF041C28),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = mode.durationLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontFamily = JetBrainsMonoFontFamily,
                            color = CyanPulse
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = mode.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    // Preview exercise pills
                    Text(
                        text = exercises.joinToString(" • ") { it.name },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onStartHomeWorkout(mode, isCircuitSelected) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_home_mode_${mode.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRecommended) CyanPulse else ObsidianSurfaceElevated,
                            contentColor = if (isRecommended) Color(0xFF041C28) else MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Iniciar ${mode.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Max Reps Tracking + Progression + Chart
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Recorde de Repetições Máximas",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Registre quantas reps seguidas você consegue fazer para acompanhar evolução e liberar progressões.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(HomeWorkoutCatalog.trackableMaxRepExercises, key = { it.key }) { ex ->
                            val selected = ex.key == selectedTrackExercise.key
                            FilterChip(
                                selected = selected,
                                onClick = { selectedTrackExercise = ex },
                                label = { Text(ex.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = CyanPulse,
                                    selectedLabelColor = Color(0xFF041C28)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Max Rep logger row
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = ObsidianSurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { maxRepInput = (maxRepInput - 1).coerceAtLeast(1) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Filled.Remove, contentDescription = "Diminuir repetições")
                                }
                                Text(
                                    text = "$maxRepInput reps",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = CyanPulse
                                )
                                IconButton(
                                    onClick = { maxRepInput = (maxRepInput + 1).coerceAtMost(200) },
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = "Aumentar repetições")
                                }
                            }
                            Button(
                                onClick = { onLogMaxRep(selectedTrackExercise, maxRepInput) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VoltLime,
                                    contentColor = OnVoltLime
                                ),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("save_home_max_rep_button")
                            ) {
                                Text("Registrar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (progressionUnlocked) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = EmeraldContainer,
                            border = BorderStroke(1.dp, EmeraldSuccess),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = EmeraldSuccess)
                                Text(
                                    text = selectedTrackExercise.progressionAdvice,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    MetricLineChart(
                        points = logsForSelected.map {
                            ChartPoint(
                                label = DateUtils.formatEpochDayShort(it.dateEpochDay),
                                value = it.reps.toFloat()
                            )
                        },
                        lineColor = CyanPulse,
                        unitSuffix = "reps",
                        emptyMessage = "Registre suas repetições máximas de ${selectedTrackExercise.name} para ver o gráfico."
                    )
                }
            }
        }
    }
}

@Composable
fun ActiveHomeWorkoutOverlay(
    state: ActiveHomeWorkoutState,
    onToggleCircuitMode: (Boolean) -> Unit,
    onToggleTimerRunning: () -> Unit,
    onSkipStep: () -> Unit,
    onFinishWorkout: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val exercise = state.currentExercise
    val progressFraction = if (state.exercises.isEmpty()) 1f else {
        ((state.currentRound - 1) * state.exercises.size + state.currentIndex + 1).toFloat() /
            (state.totalRounds * state.exercises.size).toFloat()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Casa • ${state.mode.title}",
                        style = MaterialTheme.typography.titleLarge,
                        color = CyanPulse
                    )
                    Text(
                        text = "Volta ${state.currentRound}/${state.totalRounds} • Exercício ${state.currentIndex + 1}/${state.exercises.size}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_active_home_workout")
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Fechar treino em casa")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { progressFraction.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = CyanPulse,
                trackColor = ObsidianSurfaceElevated
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Mode switch pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.isCircuitMode,
                    onClick = { onToggleCircuitMode(true) },
                    label = { Text("Circuito 40s/20s") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPulse,
                        selectedLabelColor = Color(0xFF041C28)
                    )
                )
                FilterChip(
                    selected = !state.isCircuitMode,
                    onClick = { onToggleCircuitMode(false) },
                    label = { Text("Por Repetições") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CyanPulse,
                        selectedLabelColor = Color(0xFF041C28)
                    )
                )
            }
        }

        if (state.phase == CircuitPhase.COMPLETED) {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, EmeraldSuccess),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = EmeraldSuccess,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Sessão em Casa Concluída!",
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Excelente consistência. Salve o treino para somar na sua sequência!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        } else if (exercise != null) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    color = if (state.phase == CircuitPhase.ACTIVE) CyanPulse.copy(alpha = 0.16f) else VoltLime.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = if (state.phase == CircuitPhase.ACTIVE) "EXECUÇÃO • ${exercise.targetMuscle.uppercase()}" else "DESCANSO • PRÓXIMO",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (state.phase == CircuitPhase.ACTIVE) CyanPulse else VoltLime,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (state.isCircuitMode) "40s ativo / 20s descanso" else "Meta: ${exercise.defaultReps} repetições",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(14.dp))
                AnimatedExercisePoseView(
                    poseType = exercise.poseType,
                    accentColor = if (state.phase == CircuitPhase.ACTIVE) CyanPulse else VoltLime,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "${state.remainingSeconds}s",
                    style = MaterialTheme.typography.displaySmall,
                    fontFamily = JetBrainsMonoFontFamily,
                    color = if (state.phase == CircuitPhase.ACTIVE) CyanPulse else VoltLime
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = exercise.postureCue,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }

        // Bottom player controls
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (state.phase != CircuitPhase.COMPLETED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onToggleTimerRunning,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(54.dp)
                            .testTag("home_timer_play_pause"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CyanPulse,
                            contentColor = Color(0xFF041C28)
                        )
                    ) {
                        Icon(
                            imageVector = if (state.isTimerRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = null
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (state.isTimerRunning) "Pausar" else "Iniciar Timer",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = onSkipStep,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("home_timer_skip"),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Próximo")
                    }
                }
            }

            Button(
                onClick = onFinishWorkout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("finish_home_workout_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = OnVoltLime
                )
            ) {
                Text(
                    text = "Concluir Treino em Casa",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
