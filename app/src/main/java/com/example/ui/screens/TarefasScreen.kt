package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.local.TaskEntity
import com.example.ui.RotinaMainState
import com.example.ui.theme.AmberFlame
import com.example.ui.theme.CyanPulse
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianSurface
import com.example.ui.theme.OnVoltLime
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoltLime
import com.example.util.DateUtils

@Composable
fun TarefasScreen(
    state: RotinaMainState,
    onOpenNewTaskSheet: () -> Unit,
    onToggleTask: (TaskEntity) -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    var categoryFilter by remember { mutableStateOf("TODAS") }
    val categories = listOf("TODAS", "SAUDE", "ESTUDO", "CASA", "PESSOAL")

    val filteredTasks = remember(state.tasks, categoryFilter) {
        if (categoryFilter == "TODAS") state.tasks
        else state.tasks.filter { it.category == categoryFilter }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tarefas & Rotina",
                        style = MaterialTheme.typography.headlineLarge
                    )
                    Text(
                        text = "Crie em até 3 toques com recorrência e lembretes",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Button(
                    onClick = onOpenNewTaskSheet,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = VoltLime,
                        contentColor = OnVoltLime
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("open_new_task_sheet_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nova", fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { cat ->
                    val label = when (cat) {
                        "TODAS" -> "Todas"
                        "SAUDE" -> "Saúde"
                        "ESTUDO" -> "Estudo"
                        "CASA" -> "Casa"
                        else -> "Pessoal"
                    }
                    FilterChip(
                        selected = categoryFilter == cat,
                        onClick = { categoryFilter = cat },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VoltLime,
                            selectedLabelColor = OnVoltLime
                        )
                    )
                }
            }
        }

        if (filteredTasks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = ObsidianSurface),
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Lista limpa por aqui",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Toque em + Nova para criar lembretes de estudo, casa, saúde ou metas pessoais.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        } else {
            items(filteredTasks, key = { it.id }) { task ->
                val priorityColor = when (task.priority) {
                    "ALTA" -> AmberFlame
                    "MEDIA" -> CyanPulse
                    else -> TextMuted
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ObsidianSurface,
                    border = BorderStroke(1.dp, ObsidianOutline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleTask(task) }
                        .testTag("task_item_${task.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                            contentDescription = "Alternar conclusão da tarefa",
                            tint = if (task.isCompleted) EmeraldSuccess else priorityColor,
                            modifier = Modifier.size(26.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium,
                                textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (task.isCompleted) TextMuted else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${DateUtils.formatEpochDayShort(task.dueDateEpochDay)} • ${task.category} • ${task.priority}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                if (task.recurrence != "UNICA") {
                                    Icon(
                                        Icons.Filled.Repeat,
                                        contentDescription = "Recorrente",
                                        tint = CyanPulse,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                if (task.reminderEnabled) {
                                    Icon(
                                        Icons.Filled.NotificationsActive,
                                        contentDescription = "Lembrete ativo",
                                        tint = VoltLime,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = { onDeleteTask(task.id) },
                            modifier = Modifier.testTag("delete_task_${task.id}")
                        ) {
                            Icon(
                                Icons.Filled.DeleteOutline,
                                contentDescription = "Excluir tarefa",
                                tint = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun QuickCreateTaskSheet(
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        dueDateEpochDay: Long,
        priority: String,
        category: String,
        recurrence: String,
        reminderEnabled: Boolean,
        reminderHour: Int,
        reminderMinute: Int
    ) -> Unit
) {
    val context = LocalContext.current
    val today = remember { DateUtils.todayEpochDay() }
    var title by remember { mutableStateOf("") }
    var dueDateEpochDay by remember { mutableLongStateOf(today) }
    var priority by remember { mutableStateOf("ALTA") }
    var category by remember { mutableStateOf("SAUDE") }
    var recurrence by remember { mutableStateOf("UNICA") }
    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderHour by remember { mutableIntStateOf(19) }

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        reminderEnabled = granted
    }

    val quickPresets = listOf("Beber 3L de água", "Dormir 8h", "Estudar 40 min", "Preparar proteína")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = ObsidianSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Nova Tarefa (até 3 toques)",
                style = MaterialTheme.typography.headlineSmall
            )

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("O que precisa fazer?") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("task_title_input")
            )

            // 1-tap quick chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(quickPresets) { preset ->
                    FilterChip(
                        selected = title == preset,
                        onClick = { title = preset },
                        label = { Text(preset) }
                    )
                }
            }

            // Data
            Text("Data", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Hoje" to today, "Amanhã" to today + 1, "Em 3 dias" to today + 3).forEach { (label, day) ->
                    FilterChip(
                        selected = dueDateEpochDay == day,
                        onClick = { dueDateEpochDay = day },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VoltLime,
                            selectedLabelColor = OnVoltLime
                        )
                    )
                }
            }

            // Categoria
            Text("Categoria", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("SAUDE" to "Saúde", "ESTUDO" to "Estudo", "CASA" to "Casa", "PESSOAL" to "Pessoal").forEach { (id, label) ->
                    FilterChip(
                        selected = category == id,
                        onClick = { category = id },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = CyanPulse,
                            selectedLabelColor = OnVoltLime
                        )
                    )
                }
            }

            // Prioridade e Recorrência
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Prioridade", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("ALTA", "MEDIA", "BAIXA").forEach { p ->
                            FilterChip(
                                selected = priority == p,
                                onClick = { priority = p },
                                label = { Text(p.lowercase().replaceFirstChar { it.uppercase() }) }
                            )
                        }
                    }
                }
            }

            Text("Recorrência", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("UNICA" to "Única", "DIARIA" to "Diária", "SEMANAL" to "Semanal").forEach { (id, label) ->
                    FilterChip(
                        selected = recurrence == id,
                        onClick = { recurrence = id },
                        label = { Text(label) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Lembrete por notificação", style = MaterialTheme.typography.titleSmall)
                    Text("Avisar às ${reminderHour}:00", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { wantEnable ->
                        if (wantEnable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) {
                                reminderEnabled = true
                            } else {
                                notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        } else {
                            reminderEnabled = wantEnable
                        }
                    }
                )
            }

            if (reminderEnabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(8, 12, 18, 21).forEach { hr ->
                        FilterChip(
                            selected = reminderHour == hr,
                            onClick = { reminderHour = hr },
                            label = { Text("${hr}h") }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onSave(title, dueDateEpochDay, priority, category, recurrence, reminderEnabled, reminderHour, 0)
                    }
                },
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_task_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VoltLime,
                    contentColor = OnVoltLime
                )
            ) {
                Text("Salvar Tarefa", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
