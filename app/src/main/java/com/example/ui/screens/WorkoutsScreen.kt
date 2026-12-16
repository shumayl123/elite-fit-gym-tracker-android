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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutSession
import com.example.domain.FitnessCalculations
import com.example.ui.components.EliteCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.MuscleGroupBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldSubtleTint
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavySurfaceStroke
import com.example.ui.theme.SlateWhite
import com.example.ui.viewmodel.EliteFitViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun WorkoutsScreen(
    viewModel: EliteFitViewModel,
    onOpenToolsDialog: () -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf("Tracker", "Library", "Plans", "History")

    val profileState by viewModel.profileState.collectAsState()
    val workoutsState by viewModel.workoutsState.collectAsState()
    val activeWorkout by viewModel.timerHolder.activeWorkout.collectAsState()
    val profile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()

    var showStartCustomDialog by remember { mutableStateOf(false) }
    var editingSession by remember { mutableStateOf<WorkoutSession?>(null) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sub-navigation Pills + Tools trigger
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            subTabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EliteGold,
                        selectedLabelColor = NavyAbyss,
                        containerColor = NavyCardElevated,
                        labelColor = EliteWhite
                    ),
                    modifier = Modifier.testTag("workouts_subtab_$idx")
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = onOpenToolsDialog,
                modifier = Modifier.testTag("workouts_tools_button")
            ) {
                Icon(Icons.Filled.Timer, contentDescription = "Workout tools", tint = BrightGold)
            }
        }

        when (selectedSubTab) {
            0 -> ActiveWorkoutTrackerView(
                viewModel = viewModel,
                profile = profile,
                onOpenLibrary = { selectedSubTab = 1 },
                onOpenPlans = { selectedSubTab = 2 },
                onOpenStartCustom = { showStartCustomDialog = true },
                onOpenToolsDialog = onOpenToolsDialog
            )
            1 -> ExerciseLibraryView(
                viewModel = viewModel,
                onExerciseAddedToWorkout = { selectedSubTab = 0 }
            )
            2 -> WorkoutPlansView(
                viewModel = viewModel,
                profile = profile,
                onSessionStarted = { selectedSubTab = 0 }
            )
            3 -> WorkoutHistoryView(
                workouts = workouts,
                weightUnit = profile.weightUnit,
                onDuplicate = {
                    viewModel.duplicateWorkout(it)
                    selectedSubTab = 0
                },
                onEdit = { editingSession = it },
                onDelete = { viewModel.deleteWorkout(it.id) },
                onStartFirst = { selectedSubTab = 0 }
            )
        }
    }

    if (showStartCustomDialog) {
        var title by remember { mutableStateOf("Upper Body Power") }
        AlertDialog(
            onDismissRequest = { showStartCustomDialog = false },
            containerColor = NavyCardElevated,
            title = { Text("Start Custom Workout", color = EliteWhite) },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Workout Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.timerHolder.startNewWorkout(title = title)
                        showStartCustomDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                ) { Text("Start") }
            },
            dismissButton = {
                TextButton(onClick = { showStartCustomDialog = false }) { Text("Cancel", color = SlateWhite) }
            }
        )
    }

    editingSession?.let { session ->
        EditWorkoutDialog(
            session = session,
            weightUnit = profile.weightUnit,
            onDismiss = { editingSession = null },
            onSave = { title, durationMin, calories, notes, exercises ->
                viewModel.updateCompletedWorkout(session, title, durationMin, calories, notes, exercises)
                editingSession = null
            }
        )
    }
}

@Composable
private fun ActiveWorkoutTrackerView(
    viewModel: EliteFitViewModel,
    profile: UserProfile,
    onOpenLibrary: () -> Unit,
    onOpenPlans: () -> Unit,
    onOpenStartCustom: () -> Unit,
    onOpenToolsDialog: () -> Unit
) {
    val active by viewModel.timerHolder.activeWorkout.collectAsState()
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (!active.active) {
            item {
                EliteCard(highlightGold = true) {
                    Text(
                        text = "READY TO TRAIN",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Start a Live Workout Session",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EliteWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Track sets, reps, weight, rest timers, and calories in real time.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateWhite
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onOpenStartCustom,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("start_empty_workout_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Custom Session", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onOpenPlans,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                        ) {
                            Text("Choose Plan")
                        }
                    }
                }
            }
            item {
                EmptyStateCard(
                    icon = Icons.Filled.FitnessCenter,
                    title = "No Active Workout",
                    description = "Browse our Exercise Library across 9 muscle groups or pick a structured training plan.",
                    actionLabel = "Browse Exercises",
                    onActionClick = onOpenLibrary
                )
            }
        } else {
            // Live Timer & Rest Banner
            item {
                EliteCard(highlightGold = true) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (active.paused) "PAUSED" else "LIVE SESSION",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold
                            )
                            Text(
                                text = active.title,
                                style = MaterialTheme.typography.headlineMedium,
                                color = EliteWhite
                            )
                        }
                        Text(
                            text = FitnessCalculations.formatDurationClock(active.elapsedSeconds),
                            style = MaterialTheme.typography.displayMedium,
                            color = BrightGold
                        )
                    }

                    if (active.restRunning) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = GoldContainer,
                            border = BorderStroke(1.dp, EliteGold),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Rest Countdown: ${FitnessCalculations.formatDurationClock(active.restRemainingSeconds.toLong())}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = BrightGold
                                )
                                TextButton(onClick = { viewModel.timerHolder.stopRestCountdown() }) {
                                    Text("Skip", color = EliteWhite)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.timerHolder.togglePauseWorkout() },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, NavySurfaceStroke),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                        ) {
                            Icon(
                                if (active.paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (active.paused) "Resume" else "Pause")
                        }
                        OutlinedButton(
                            onClick = {
                                viewModel.timerHolder.startRestCountdown(profile.defaultRestSeconds.toInt(), context)
                            },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Rest ${profile.defaultRestSeconds}s")
                        }
                        Button(
                            onClick = { viewModel.finishActiveWorkout() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("finish_workout_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Finish", fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = onOpenToolsDialog) {
                            Text("Open HIIT / Stopwatch", color = BrightGold)
                        }
                        TextButton(onClick = { viewModel.timerHolder.clearActiveWorkout() }) {
                            Icon(Icons.Filled.Stop, contentDescription = null, tint = SlateWhite, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Discard", color = SlateWhite)
                        }
                    }
                }
            }

            // Exercise Cards
            itemsIndexed(active.exercises) { exIdx, entry ->
                EliteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            MuscleGroupBadge(muscleGroup = entry.muscleGroup, size = 40.dp)
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(entry.exerciseName, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                                Text(
                                    "${entry.muscleGroup} • Rest ${entry.restSeconds}s",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateWhite
                                )
                            }
                        }
                        IconButton(onClick = { viewModel.timerHolder.removeExerciseAt(exIdx) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Remove exercise", tint = SlateWhite)
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    entry.sets.forEachIndexed { setIdx, set ->
                        val displayWeight = FitnessCalculations.convertWeightToDisplay(set.weightKg, profile.weightUnit)
                        var weightText by remember(exIdx, setIdx, set.weightKg, profile.weightUnit) {
                            mutableStateOf(String.format(Locale.US, "%.1f", displayWeight))
                        }
                        var repsText by remember(exIdx, setIdx, set.reps) {
                            mutableStateOf(set.reps.toString())
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "S${set.setNumber}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrightGold,
                                modifier = Modifier.width(26.dp)
                            )
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { raw ->
                                    weightText = raw
                                    val parsed = raw.toDoubleOrNull()
                                    if (parsed != null) {
                                        val kg = FitnessCalculations.convertWeightToKg(parsed, profile.weightUnit)
                                        viewModel.timerHolder.updateSet(exIdx, setIdx, kg, set.reps)
                                    }
                                },
                                label = { Text(if (profile.weightUnit == "LBS") "lbs" else "kg") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = repsText,
                                onValueChange = { raw ->
                                    repsText = raw.filter { it.isDigit() }
                                    val parsed = repsText.toLongOrNull() ?: 0L
                                    viewModel.timerHolder.updateSet(exIdx, setIdx, set.weightKg, parsed)
                                },
                                label = { Text("Reps") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.85f)
                            )
                            Surface(
                                onClick = { viewModel.timerHolder.toggleSetCompleted(exIdx, setIdx, context) },
                                shape = RoundedCornerShape(12.dp),
                                color = if (set.completed) EliteGold else NavyCardElevated,
                                border = BorderStroke(1.dp, if (set.completed) EliteGold else NavySurfaceStroke),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Check,
                                        contentDescription = "Mark set complete",
                                        tint = if (set.completed) NavyAbyss else SlateWhite
                                    )
                                }
                            }
                            if (entry.sets.size > 1) {
                                IconButton(
                                    onClick = { viewModel.timerHolder.removeSet(exIdx, setIdx) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Remove set", tint = SlateWhite, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    TextButton(onClick = { viewModel.timerHolder.addSet(exIdx) }) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = BrightGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Set", color = BrightGold)
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onOpenLibrary,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("add_exercise_to_workout_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyCardElevated, contentColor = EliteWhite),
                        border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.5f))
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = BrightGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Exercise")
                    }
                    OutlinedButton(
                        onClick = {
                            if (active.exercises.isNotEmpty()) {
                                viewModel.saveWorkoutTemplate(
                                    name = active.title,
                                    muscleGroup = active.exercises.first().muscleGroup.ifBlank { "Full Body" },
                                    scheduledDay = "",
                                    exercises = active.exercises,
                                    estimatedMinutes = (active.elapsedSeconds / 60L).coerceIn(15L, 120L)
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, NavySurfaceStroke),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, tint = BrightGold)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Routine")
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkoutHistoryView(
    workouts: List<WorkoutSession>,
    weightUnit: String,
    onDuplicate: (WorkoutSession) -> Unit,
    onEdit: (WorkoutSession) -> Unit,
    onDelete: (WorkoutSession) -> Unit,
    onStartFirst: () -> Unit
) {
    val dateFmt = remember { SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.US) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Workout History",
                subtitle = "${workouts.size} completed ${if (workouts.size == 1) "session" else "sessions"}"
            )
        }
        if (workouts.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.History,
                    title = "No Workouts Logged Yet",
                    description = "Complete your first session to build your history, streaks, and personal records.",
                    actionLabel = "Start First Workout",
                    onActionClick = onStartFirst
                )
            }
        } else {
            items(workouts, key = { it.id }) { session ->
                EliteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(session.title, style = MaterialTheme.typography.titleLarge, color = EliteWhite)
                            Text(
                                dateFmt.format(Date(session.performedAtMs)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateWhite
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = GoldSubtleTint
                        ) {
                            Text(
                                text = "${session.caloriesBurned} kcal",
                                style = MaterialTheme.typography.labelMedium,
                                color = BrightGold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "${session.durationSeconds / 60} min • ${session.totalSets} sets • Volume ${FitnessCalculations.formatWeight(session.totalVolumeKg, weightUnit, 0)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrightGold
                    )
                    if (session.notes.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(session.notes, style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onDuplicate(session) },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.5f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = BrightGold)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Duplicate")
                        }
                        OutlinedButton(
                            onClick = { onEdit(session) },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(1.dp, NavySurfaceStroke),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                        IconButton(onClick = { onDelete(session) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete workout", tint = SlateWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditWorkoutDialog(
    session: WorkoutSession,
    weightUnit: String,
    onDismiss: () -> Unit,
    onSave: (String, Long, Long, String, List<com.example.data.model.WorkoutExerciseEntry>) -> Unit
) {
    var title by remember { mutableStateOf(session.title) }
    var durationMin by remember { mutableStateOf((session.durationSeconds / 60L).coerceAtLeast(1L).toString()) }
    var calories by remember { mutableStateOf(session.caloriesBurned.toString()) }
    var notes by remember { mutableStateOf(session.notes) }
    val exercises = remember { session.parsedExercises() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text("Edit Workout Record", color = EliteWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = durationMin,
                        onValueChange = { durationMin = it.filter { c -> c.isDigit() } },
                        label = { Text("Minutes") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it.filter { c -> c.isDigit() } },
                        label = { Text("Calories") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        title,
                        durationMin.toLongOrNull() ?: 30L,
                        calories.toLongOrNull() ?: session.caloriesBurned,
                        notes,
                        exercises
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SlateWhite) }
        }
    )
}
