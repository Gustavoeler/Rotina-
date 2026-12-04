package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ui.RotinaMainState
import com.example.ui.components.ChartPoint
import com.example.ui.components.MetricLineChart
import com.example.ui.theme.AmberFlame
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSuccess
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
fun ProgressoScreen(
    state: RotinaMainState,
    onAddMeasurement: (weightKg: Float, chestCm: Float, shouldersCm: Float, armCm: Float, waistCm: Float) -> Unit
) {
    var showAddSheet by remember { mutableStateOf(false) }
    val latest = state.measurements.lastOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Progresso & Medidas",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = if (state.daysUntilNextMeasurement == 0) {
                            "Check-in de 2 semanas disponível hoje"
                        } else {
                            "Próxima medição recomendada em ${state.daysUntilNextMeasurement} dias"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = { showAddSheet = true },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = OnVoltLime
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_measurement_sheet_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Medir", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Weekly workouts summary cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryStatCard(
                    label = "Academia / sem",
                    value = "${state.weeklySessionsCount}",
                    accent = VoltLime,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = "Casa / sem",
                    value = "${state.weeklyHomeSessionsCount}",
                    accent = CyanPulse,
                    modifier = Modifier.weight(1f)
                )
                SummaryStatCard(
                    label = "Sequência",
                    value = "${state.streakDays}d",
                    accent = AmberFlame,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Latest measurements grid
        if (latest != null) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.MonitorWeight, contentDescription = null, tint = VoltLime)
                            Text(
                                text = "Último Registro (${DateUtils.formatEpochDayShort(latest.dateEpochDay)})",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MeasureBadge("Peso", "${latest.weightKg} kg", VoltLime)
                            MeasureBadge("Peito", "${latest.chestCm} cm", CyanPulse)
                            MeasureBadge("Ombro", "${latest.shouldersCm} cm", CyanPulse)
                            MeasureBadge("Braço", "${latest.armCm} cm", TextSecondary)
                            MeasureBadge("Cintura", "${latest.waistCm} cm", AmberFlame)
                        }
                    }
                }
            }
        }

        // Weight chart
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Evolução do Peso (kg)",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MetricLineChart(
                        points = state.measurements.map {
                            ChartPoint(DateUtils.formatEpochDayShort(it.dateEpochDay), it.weightKg)
                        },
                        lineColor = VoltLime,
                        unitSuffix = "kg",
                        emptyMessage = "Registre seu peso a cada 2 semanas para acompanhar a perda gradual."
                    )
                }
            }
        }

        // Chest & Waist chart cards
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                border = BorderStroke(1.dp, ObsidianOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Peito (cm) — Meta de Hipertrofia",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MetricLineChart(
                        points = state.measurements.map {
                            ChartPoint(DateUtils.formatEpochDayShort(it.dateEpochDay), it.chestCm)
                        },
                        lineColor = CyanPulse,
                        unitSuffix = "cm",
                        emptyMessage = "Adicione sua medida de peito para visualizar o ganho."
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Cintura (cm) — Perda Gradual de Gordura",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    MetricLineChart(
                        points = state.measurements.map {
                            ChartPoint(DateUtils.formatEpochDayShort(it.dateEpochDay), it.waistCm)
                        },
                        lineColor = AmberFlame,
                        unitSuffix = "cm",
                        emptyMessage = "Adicione sua medida de cintura para acompanhar a redução."
                    )
                }
            }
        }

        // Achievements
        item {
            Text(
                text = "Conquistas",
                style = MaterialTheme.typography.headlineSmall
            )
        }

        items(state.achievements, key = { it.id }) { ach ->
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (ach.unlocked) ObsidianSurfaceElevated else ObsidianSurface,
                border = BorderStroke(
                    1.dp,
                    if (ach.unlocked) EmeraldSuccess else ObsidianOutline
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (ach.unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (ach.unlocked) VoltLime else TextMuted,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = ach.title,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (ach.unlocked) MaterialTheme.colorScheme.onSurface else TextMuted
                        )
                        Text(
                            text = ach.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        var weightText by remember { mutableStateOf((latest?.weightKg ?: state.profile.weightKg).toString()) }
        var chestText by remember { mutableStateOf((latest?.chestCm ?: 102f).toString()) }
        var shouldersText by remember { mutableStateOf((latest?.shouldersCm ?: 118f).toString()) }
        var armText by remember { mutableStateOf((latest?.armCm ?: 38f).toString()) }
        var waistText by remember { mutableStateOf((latest?.waistCm ?: 90f).toString()) }

        ModalBottomSheet(
            onDismissRequest = { showAddSheet = false },
            containerColor = ObsidianSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Registrar Peso e Medidas",
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(
                    text = "Recomendado a cada 2 semanas, em jejum pela manhã.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberField("Peso (kg)", weightText, { weightText = it }, Modifier.weight(1f))
                    NumberField("Cintura (cm)", waistText, { waistText = it }, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NumberField("Peito (cm)", chestText, { chestText = it }, Modifier.weight(1f))
                    NumberField("Ombro (cm)", shouldersText, { shouldersText = it }, Modifier.weight(1f))
                }
                NumberField("Braço (cm)", armText, { armText = it }, Modifier.fillMaxWidth())

                Button(
                    onClick = {
                        val w = weightText.replace(",", ".").toFloatOrNull() ?: 86f
                        val c = chestText.replace(",", ".").toFloatOrNull() ?: 102f
                        val s = shouldersText.replace(",", ".").toFloatOrNull() ?: 118f
                        val a = armText.replace(",", ".").toFloatOrNull() ?: 38f
                        val wa = waistText.replace(",", ".").toFloatOrNull() ?: 90f
                        onAddMeasurement(w, c, s, a, wa)
                        showAddSheet = false
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_measurement_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = OnVoltLime
                    )
                ) {
                    Text("Salvar Medidas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun NumberField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = modifier
    )
}

@Composable
private fun SummaryStatCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
        border = BorderStroke(1.dp, ObsidianOutline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontFamily = JetBrainsMonoFontFamily,
                color = accent
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary
            )
        }
    }
}

@Composable
private fun MeasureBadge(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            fontFamily = JetBrainsMonoFontFamily,
            color = accent
        )
    }
}
