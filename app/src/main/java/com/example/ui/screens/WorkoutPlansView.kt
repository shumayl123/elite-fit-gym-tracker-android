package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.PlanDay
import com.example.data.catalog.WorkoutPlanCatalog
import com.example.data.catalog.WorkoutPlanInfo
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.ui.components.EliteCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldSubtleTint
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavySurfaceStroke
import com.example.ui.theme.SlateWhite
import com.example.ui.viewmodel.EliteFitViewModel

@Composable
fun WorkoutPlansView(
    viewModel: EliteFitViewModel,
    profile: UserProfile,
    onSessionStarted: () -> Unit
) {
    val templatesState by viewModel.templatesState.collectAsState()
    val allExercises by viewModel.allExercises.collectAsState()
    val templates = (templatesState as? UiState.Success)?.data.orEmpty()

    var inspectingPlan by remember { mutableStateOf<WorkoutPlanInfo?>(null) }
    var showCreateRoutineDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Custom Weekly Schedule Planner
        item {
            SectionHeader(
                title = "Custom Weekly Planner",
                subtitle = "Assign your custom splits to specific days",
                actionLabel = "+ New Routine",
                onActionClick = { showCreateRoutineDialog = true }
            )
        }

        if (templates.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.CalendarMonth,
                    title = "No Custom Scheduled Routines",
                    description = "Build your own weekly workout schedule or pick from our curated programs below.",
                    actionLabel = "Create Custom Routine",
                    onActionClick = { showCreateRoutineDialog = true }
                )
            }
        } else {
            items(templates, key = { it.id }) { tmpl ->
                EliteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            if (tmpl.scheduledDay.isNotBlank()) {
                                Text(tmpl.scheduledDay.uppercase(), style = MaterialTheme.typography.labelMedium, color = BrightGold)
                            }
                            Text(tmpl.name, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                            Text(
                                "${tmpl.muscleGroup} • ${tmpl.exercises.size} exercises • ~${tmpl.estimatedMinutes} min",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateWhite
                            )
                        }
                        IconButton(onClick = { viewModel.deleteWorkoutTemplate(tmpl.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete routine", tint = SlateWhite)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            viewModel.startWorkoutFromTemplate(tmpl)
                            onSessionStarted()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Start Routine", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Personalized Curated Plans
        item {
            Spacer(modifier = Modifier.height(6.dp))
            SectionHeader(
                title = "Personalized Workout Plans",
                subtitle = "Beginner, Intermediate, Advanced, Fat Loss, Strength & Home"
            )
        }

        items(WorkoutPlanCatalog.plans, key = { it.id }) { plan ->
            val isActive = profile.activePlanId == plan.id
            EliteCard(highlightGold = isActive, onClick = { inspectingPlan = plan }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${plan.level} • ${plan.environment} • ${plan.daysPerWeek} days/wk", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                        Text(plan.title, style = MaterialTheme.typography.titleLarge, color = EliteWhite)
                    }
                    if (isActive) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = EliteGold
                        ) {
                            Text(
                                text = "ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                color = NavyAbyss,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(plan.summary, style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { inspectingPlan = plan },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, NavySurfaceStroke),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                    ) {
                        Text("View Split (${plan.days.size}d)")
                    }
                    Button(
                        onClick = { viewModel.activatePlan(plan.id, plan.title) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isActive) GoldSubtleTint else EliteGold,
                            contentColor = if (isActive) BrightGold else NavyAbyss
                        )
                    ) {
                        if (isActive) Icon(Icons.Filled.Check, contentDescription = null)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isActive) "Active Plan" else "Activate")
                    }
                }
            }
        }
    }

    inspectingPlan?.let { plan ->
        PlanDetailDialog(
            plan = plan,
            onDismiss = { inspectingPlan = null },
            onStartDay = { day ->
                viewModel.startWorkoutFromPlanDay(day)
                inspectingPlan = null
                onSessionStarted()
            }
        )
    }

    if (showCreateRoutineDialog) {
        CreateCustomRoutineDialog(
            allExercises = allExercises,
            onDismiss = { showCreateRoutineDialog = false },
            onSave = { name, muscle, day, chosenIds ->
                val chosenExercises = WorkoutPlanCatalog.buildSessionExercisesForPlanDay(
                    PlanDay(day, name, muscle, chosenIds, 45),
                    allExercises
                )
                viewModel.saveWorkoutTemplate(name, muscle, day, chosenExercises, (chosenExercises.size * 12L).coerceIn(15L, 120L))
                showCreateRoutineDialog = false
            }
        )
    }
}

@Composable
private fun PlanDetailDialog(
    plan: WorkoutPlanInfo,
    onDismiss: () -> Unit,
    onStartDay: (PlanDay) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text(plan.title, color = EliteWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(plan.summary, style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                plan.days.forEach { day ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NavyAbyss,
                        border = BorderStroke(1.dp, NavySurfaceStroke),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("${day.dayLabel} — ${day.focusTitle}", style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                            Text("${day.muscleGroup} • ~${day.estimatedMinutes} min • ${day.exerciseIds.size} exercises", style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = { onStartDay(day) },
                                colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Start ${day.dayLabel}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = BrightGold) }
        }
    )
}

@Composable
private fun CreateCustomRoutineDialog(
    allExercises: List<com.example.data.catalog.ExerciseInfo>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, List<String>) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var muscleGroup by remember { mutableStateOf("Full Body") }
    var scheduledDay by remember { mutableStateOf("Mon") }
    val selectedIds = remember { mutableStateListOf<String>() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text("Create Weekly Routine", color = EliteWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Routine Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Schedule Day", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")) { day ->
                        FilterChip(
                            selected = scheduledDay == day,
                            onClick = { scheduledDay = day },
                            label = { Text(day) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EliteGold,
                                selectedLabelColor = NavyAbyss
                            )
                        )
                    }
                }
                Text("Primary Muscle Group", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExerciseCatalog.categories.drop(1)) { cat ->
                        FilterChip(
                            selected = muscleGroup == cat,
                            onClick = { muscleGroup = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                Text("Select Exercises (${selectedIds.size})", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                allExercises.take(16).forEach { ex ->
                    val checked = selectedIds.contains(ex.id)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { isChecked ->
                                if (isChecked) selectedIds.add(ex.id) else selectedIds.remove(ex.id)
                            }
                        )
                        Text(ex.name, style = MaterialTheme.typography.bodyMedium, color = EliteWhite)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank() && selectedIds.isNotEmpty()) {
                        onSave(name, muscleGroup, scheduledDay, selectedIds.toList())
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
            ) { Text("Save Routine") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SlateWhite) }
        }
    )
}
