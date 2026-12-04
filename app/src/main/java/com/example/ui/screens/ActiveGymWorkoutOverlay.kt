package com.example.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.ActiveGymWorkoutState
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime

@Composable
fun ActiveGymWorkoutOverlay(
    state: ActiveGymWorkoutState,
    onAdjustWeight: (exerciseId: Int, setNumber: Int, deltaKg: Float) -> Unit,
    onAdjustReps: (exerciseId: Int, setNumber: Int, deltaReps: Int) -> Unit,
    onToggleSetDone: (exerciseId: Int, setNumber: Int) -> Unit,
    onApplyProgression: (exerciseId: Int) -> Unit,
    onAdjustRest: (deltaSeconds: Int) -> Unit,
    onSkipRest: () -> Unit,
    onFinishWorkout: () -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    val context = LocalContext.current
    LaunchedEffect(state.restJustFinishedTick) {
        if (state.restJustFinishedTick > 0) {
            vibrateBriefly(context)
        }
    }

    val totalSets = state.exercises.sumOf { it.sets.size }.coerceAtLeast(1)
    val doneSets = state.exercises.sumOf { ex -> ex.sets.count { it.isDone } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = state.dayPlan.title,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "$doneSets de $totalSets séries concluídas",
                    style = MaterialTheme.typography.bodySmall,
                    color = VoltLime
                )
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("close_active_gym_workout")
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Fechar treino ativo")
            }
        }

        LinearProgressIndicator(
            progress = { doneSets.toFloat() / totalSets.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp),
            color = VoltLime,
            trackColor = ObsidianSurfaceElevated
        )

        // Automatic Rest Timer Banner
        if (state.isRestRunning) {
            Surface(
                color = VoltLime.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, VoltLime),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Timer, contentDescription = null, tint = VoltLime)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Descanso automático", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = "${state.restRemainingSeconds}s",
                                style = MaterialTheme.typography.headlineSmall,
                                fontFamily = JetBrainsMonoFontFamily,
                                color = VoltLime
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = { onAdjustRest(-15) },
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(44.dp)
                        ) { Text("-15s") }
                        OutlinedButton(
                            onClick = { onAdjustRest(15) },
                            contentPadding = PaddingValues(horizontal = 10.dp),
                            modifier = Modifier.height(44.dp)
                        ) { Text("+15s") }
                        TextButton(
                            onClick = onSkipRest,
                            modifier = Modifier.height(44.dp)
                        ) { Text("Pular", color = VoltLime) }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            items(state.exercises, key = { it.exercise.id }) { exUi ->
                val ex = exUi.exercise
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(
                        1.dp,
                        if (exUi.allSetsDone) EmeraldSuccess else ObsidianOutline
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${ex.muscleGroup.uppercase()} • Alvo ${ex.repMin}-${ex.repMax} reps • ${ex.restSeconds}s desc.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ex.isPriority) VoltLime else TextSecondary
                                )
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Progression suggestion when user hits top of rep range
                        if (exUi.hitTopReps && ex.currentWeightKg > 0f && !exUi.progressionApplied) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = EmeraldContainer,
                                border = BorderStroke(1.dp, EmeraldSuccess),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Filled.TrendingUp,
                                            contentDescription = null,
                                            tint = EmeraldSuccess,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Bateu ${ex.repMax} reps! Sugestão: subir +2,5 kg.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Button(
                                        onClick = { onApplyProgression(ex.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = EmeraldSuccess,
                                            contentColor = OnVoltLime
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.height(44.dp)
                                    ) {
                                        Text("+2,5 kg", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        exUi.sets.forEach { setUi ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (setUi.isDone) EmeraldSuccess.copy(alpha = 0.12f) else ObsidianSurfaceElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "S${setUi.setNumber}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontFamily = JetBrainsMonoFontFamily,
                                        color = TextSecondary
                                    )

                                    // Weight adjuster
                                    if (ex.currentWeightKg > 0f) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(
                                                onClick = { onAdjustWeight(ex.id, setUi.setNumber, -2.5f) },
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Icon(Icons.Filled.Remove, contentDescription = "Diminuir carga", modifier = Modifier.size(16.dp))
                                            }
                                            Text(
                                                text = "${formatKg(setUi.weightKg)}kg",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontFamily = JetBrainsMonoFontFamily
                                            )
                                            IconButton(
                                                onClick = { onAdjustWeight(ex.id, setUi.setNumber, 2.5f) },
                                                modifier = Modifier.size(44.dp)
                                            ) {
                                                Icon(Icons.Filled.Add, contentDescription = "Aumentar carga", modifier = Modifier.size(16.dp))
                                            }
                                        }
                                    }

                                    // Reps adjuster
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onAdjustReps(ex.id, setUi.setNumber, -1) },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Diminuir reps", modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            text = "${setUi.reps}r",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontFamily = JetBrainsMonoFontFamily
                                        )
                                        IconButton(
                                            onClick = { onAdjustReps(ex.id, setUi.setNumber, 1) },
                                            modifier = Modifier.size(44.dp)
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Aumentar reps", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Button(
                                        onClick = { onToggleSetDone(ex.id, setUi.setNumber) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (setUi.isDone) EmeraldSuccess else VoltLime,
                                            contentColor = OnVoltLime
                                        ),
                                        contentPadding = PaddingValues(horizontal = 12.dp),
                                        modifier = Modifier
                                            .height(44.dp)
                                            .testTag("set_done_${ex.id}_${setUi.setNumber}")
                                    ) {
                                        Icon(Icons.Filled.Check, contentDescription = "Marcar série feita", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = ObsidianSurface,
            border = BorderStroke(1.dp, ObsidianOutline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = onFinishWorkout,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(56.dp)
                    .testTag("finish_gym_workout_button"),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = OnVoltLime
                )
            ) {
                Text(
                    text = "Concluir e Salvar Treino ($doneSets/$totalSets séries)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun formatKg(value: Float): String {
    return if (value % 1f == 0f) value.toInt().toString()
    else String.format(java.util.Locale("pt", "BR"), "%.1f", value)
}

@Suppress("DEPRECATION")
private fun vibrateBriefly(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(VibrationEffect.createOneShot(250, VibrationEffect.DEFAULT_AMPLITUDE))
    } else {
        vibrator.vibrate(250)
    }
}
