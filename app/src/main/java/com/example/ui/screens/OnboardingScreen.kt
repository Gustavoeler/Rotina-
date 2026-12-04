package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Remove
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfileEntity
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.ObsidianSurfaceElevated
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
    initialProfile: UserProfileEntity,
    onFinish: (weightKg: Float, trainingDaysCsv: String, equipment: String) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var weightKg by remember(initialProfile.weightKg) { mutableFloatStateOf(initialProfile.weightKg) }
    var selectedDays by remember(initialProfile.trainingDaysCsv) {
        mutableStateOf(initialProfile.trainingDaysCsv.split(",").filter { it.isNotBlank() }.toSet())
    }
    var selectedEquipment by remember(initialProfile.availableEquipment) {
        mutableStateOf(initialProfile.availableEquipment)
    }

    val allDays = listOf("SEG", "TER", "QUA", "QUI", "SEX", "SAB", "DOM")
    val equipmentOptions = listOf(
        "Academia completa",
        "Academia básica + halteres",
        "Halteres e peso corporal",
        "Apenas peso corporal (casa)"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(VoltLime),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FitnessCenter,
                            contentDescription = null,
                            tint = OnVoltLime
                        )
                    }
                    Column {
                        Text(
                            text = "Rotina+",
                            style = MaterialTheme.typography.headlineSmall,
                            color = VoltLime
                        )
                        Text(
                            text = "Passo $step de 3 • Perfil pré-configurado",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { step / 3f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = VoltLime,
                    trackColor = ObsidianSurfaceElevated
                )

                Spacer(modifier = Modifier.height(24.dp))

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "SEU PLANO BASE",
                            style = MaterialTheme.typography.labelSmall,
                            color = VoltLime
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "175,5 cm • ~11 meses de treino • Prioridade: Peito e Ombros • Objetivo: emagrecer gradualmente e ganhar músculo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                AnimatedContent(targetState = step, label = "onboarding_step") { currentStep ->
                    when (currentStep) {
                        1 -> {
                            Column {
                                Text(
                                    text = "Confirme seu peso atual",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Usaremos como ponto de partida nos seus gráficos de evolução a cada 2 semanas.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                                    border = BorderStroke(1.dp, ObsidianOutline),
                                    shape = RoundedCornerShape(24.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(20.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        IconButton(
                                            onClick = { weightKg = (weightKg - 0.5f).coerceAtLeast(40f) },
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(ObsidianSurfaceElevated)
                                                .testTag("onboarding_weight_minus")
                                        ) {
                                            Icon(Icons.Filled.Remove, contentDescription = "Diminuir peso")
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = String.format(Locale("pt", "BR"), "%.1f", weightKg),
                                                style = MaterialTheme.typography.displaySmall,
                                                fontFamily = JetBrainsMonoFontFamily,
                                                color = VoltLime
                                            )
                                            Text(
                                                text = "kg",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextSecondary
                                            )
                                        }
                                        IconButton(
                                            onClick = { weightKg = (weightKg + 0.5f).coerceAtMost(200f) },
                                            modifier = Modifier
                                                .size(56.dp)
                                                .clip(CircleShape)
                                                .background(ObsidianSurfaceElevated)
                                                .testTag("onboarding_weight_plus")
                                        ) {
                                            Icon(Icons.Filled.Add, contentDescription = "Aumentar peso")
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Column {
                                Text(
                                    text = "Quais dias você treina?",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Peito e ombros aparecem 2x na semana com variação de estímulos.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(24.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    allDays.forEach { day ->
                                        val isSelected = day in selectedDays
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = {
                                                selectedDays = if (isSelected && selectedDays.size > 1) {
                                                    selectedDays - day
                                                } else {
                                                    selectedDays + day
                                                }
                                            },
                                            label = {
                                                Text(
                                                    text = day,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                                                )
                                            },
                                            leadingIcon = if (isSelected) {
                                                { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp)) }
                                            } else null,
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = VoltLime,
                                                selectedLabelColor = OnVoltLime,
                                                selectedLeadingIconColor = OnVoltLime
                                            ),
                                            modifier = Modifier.testTag("onboarding_day_$day")
                                        )
                                    }
                                }
                            }
                        }

                        else -> {
                            Column {
                                Text(
                                    text = "Equipamentos disponíveis",
                                    style = MaterialTheme.typography.headlineMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Você sempre terá o modo Casa sem equipamento para dias corridos ou treino extra.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                                Spacer(modifier = Modifier.height(20.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    equipmentOptions.forEach { option ->
                                        val isSelected = selectedEquipment == option
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = if (isSelected) VoltLime.copy(alpha = 0.14f) else ObsidianSurface,
                                            border = BorderStroke(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) VoltLime else ObsidianOutline
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { selectedEquipment = option }
                                                .testTag("onboarding_equip_${option.take(8)}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 16.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = option,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = if (isSelected) VoltLime else MaterialTheme.colorScheme.onSurface
                                                )
                                                if (isSelected) {
                                                    Icon(Icons.Filled.Check, contentDescription = null, tint = VoltLime)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (step > 1) {
                    OutlinedButton(
                        onClick = { step-- },
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Text("Voltar", style = MaterialTheme.typography.titleMedium)
                    }
                }
                Button(
                    onClick = {
                        if (step < 3) {
                            step++
                        } else {
                            val csv = allDays.filter { it in selectedDays }.joinToString(",")
                            onFinish(weightKg, csv, selectedEquipment)
                        }
                    },
                    modifier = Modifier
                        .weight(2f)
                        .height(56.dp)
                        .testTag("onboarding_next_button"),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = OnVoltLime
                    )
                ) {
                    Text(
                        text = if (step < 3) "Continuar" else "Começar Rotina+",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                }
            }
        }
    }
}
