package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.GymDayPlanEntity
import com.example.data.local.GymExerciseEntity
import com.example.ui.RotinaMainState
import com.example.ui.components.ChartPoint
import com.example.ui.components.MetricLineChart
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime
import com.example.util.DateUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreinoScreen(
    state: RotinaMainState,
    onStartWorkout: (GymDayPlanEntity) -> Unit
) {
    var selectedDayOfWeek by remember(state.todayDayOfWeek) {
        mutableIntStateOf(state.todayDayOfWeek)
    }
    var historyExercise by remember { mutableStateOf<GymExerciseEntity?>(null) }

    val selectedPlan = state.dayPlans.find { it.dayOfWeek == selectedDayOfWeek }
    val exercises = state.allExercises
        .filter { it.dayOfWeek == selectedDayOfWeek }
        .sortedBy { it.orderIndex }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Plano Semanal de Academia",
                    style = MaterialTheme.typography.headlineLarge
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Ênfase Peito & Ombros (2x/sem) • Manutenção de Pernas, Braços e Costas • Sem antebraço direto",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Weekly day selector
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.dayPlans, key = { it.dayOfWeek }) { plan ->
                    val isSelected = plan.dayOfWeek == selectedDayOfWeek
                    val isToday = plan.dayOfWeek == state.todayDayOfWeek
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = when {
                            isSelected -> VoltLime
                            plan.isPriorityChestOrShoulders -> VoltLime.copy(alpha = 0.14f)
                            else -> ObsidianSurface
                        },
                        border = BorderStroke(
                            1.dp,
                            when {
                                isSelected -> VoltLime
                                isToday -> CyanPulse
                                else -> ObsidianOutline
                            }
                        ),
                        modifier = Modifier
                            .clickable { selectedDayOfWeek = plan.dayOfWeek }
                            .testTag("gym_day_chip_${plan.dayCode}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = plan.dayCode,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) OnVoltLime else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (plan.isPriorityChestOrShoulders) "Foco" else if (plan.isRestDay) "Off" else "Manut.",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) OnVoltLime else if (plan.isPriorityChestOrShoulders) VoltLime else TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Day Plan Summary Card
        if (selectedPlan != null) {
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(
                        1.dp,
                        if (selectedPlan.isPriorityChestOrShoulders) VoltLime.copy(alpha = 0.55f) else ObsidianOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = DateUtils.dayFullNameForMon1(selectedPlan.dayOfWeek),
                                style = MaterialTheme.typography.labelMedium,
                                color = VoltLime
                            )
                            if (selectedPlan.isPriorityChestOrShoulders) {
                                Surface(
                                    color = VoltLime.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = VoltLime, modifier = Modifier.size(14.dp))
                                        Text("PRIORIDADE", style = MaterialTheme.typography.labelSmall, color = VoltLime)
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = selectedPlan.title,
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedPlan.focusSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )

                        if (!selectedPlan.isRestDay) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { onStartWorkout(selectedPlan) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("start_selected_gym_workout"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = VoltLime,
                                    contentColor = OnVoltLime
                                )
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Começar Treino (${selectedPlan.estimatedMinutes} min)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        if (exercises.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            text = "Dia de recuperação e crescimento",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Aproveite para dormir ~8h, bater a meta de proteínas e manter hidratação. Se quiser se movimentar leve, use o modo Queima na aba Casa.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(exercises, key = { it.id }) { ex ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        color = if (ex.isPriority) VoltLime.copy(alpha = 0.16f) else ObsidianSurfaceElevated,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(
                                            text = ex.muscleGroup.uppercase(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (ex.isPriority) VoltLime else TextSecondary,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                    Text(
                                        text = "${ex.sets} × ${ex.repMin}-${ex.repMax} reps",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = TextSecondary
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (ex.currentWeightKg > 0f) {
                                    Text(
                                        text = "${formatWeight(ex.currentWeightKg)} kg",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = VoltLime
                                    )
                                }
                                IconButton(
                                    onClick = { historyExercise = ex },
                                    modifier = Modifier.testTag("exercise_history_${ex.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ShowChart,
                                        contentDescription = "Ver histórico e gráfico de carga de ${ex.name}",
                                        tint = CyanPulse
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = ex.postureTip,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    // Exercise Load History & Evolution Chart Modal
    historyExercise?.let { exercise ->
        val logsForExercise = state.setLogs
            .filter { it.exerciseName == exercise.name }
            .sortedBy { it.timestamp }
        val points = logsForExercise
            .groupBy { it.sessionDateEpochDay }
            .entries
            .sortedBy { it.key }
            .map { (day, dayLogs) ->
                val maxLoad = dayLogs.maxOf { it.weightKg }
                ChartPoint(label = DateUtils.formatEpochDayShort(day), value = maxLoad)
            }

        ModalBottomSheet(
            onDismissRequest = { historyExercise = null },
            containerColor = ObsidianSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = exercise.name,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Evolução de carga (${exercise.muscleGroup})",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(16.dp))
                MetricLineChart(
                    points = points,
                    lineColor = VoltLime,
                    unitSuffix = "kg",
                    emptyMessage = "Conclua séries deste exercício para gerar o gráfico de evolução."
                )
                Spacer(modifier = Modifier.height(16.dp))
                if (logsForExercise.isNotEmpty()) {
                    Text(
                        text = "Últimos registros",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    logsForExercise.takeLast(6).reversed().forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "${DateUtils.formatEpochDayShort(log.sessionDateEpochDay)} • Série ${log.setNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${formatWeight(log.weightKg)} kg × ${log.reps} reps",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = VoltLime
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

private fun formatWeight(w: Float): String {
    return if (w % 1f == 0f) w.toInt().toString() else String.format(java.util.Locale("pt", "BR"), "%.1f", w)
}
