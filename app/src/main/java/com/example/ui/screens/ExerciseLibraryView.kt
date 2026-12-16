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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.window.Dialog
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.ExerciseInfo
import com.example.ui.components.EliteCard
import com.example.ui.components.MuscleGroupBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldSubtleTint
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.SlateWhite
import com.example.ui.viewmodel.EliteFitViewModel

@Composable
fun ExerciseLibraryView(
    viewModel: EliteFitViewModel,
    onExerciseAddedToWorkout: () -> Unit
) {
    val exercises by viewModel.allExercises.collectAsState()
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var selectedDifficulty by remember { mutableStateOf("All") }
    var inspectingExercise by remember { mutableStateOf<ExerciseInfo?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    val filtered = remember(exercises, searchQuery, selectedCategory, selectedDifficulty) {
        exercises.filter { ex ->
            val matchesSearch = searchQuery.isBlank() ||
                ex.name.contains(searchQuery, ignoreCase = true) ||
                ex.equipment.contains(searchQuery, ignoreCase = true) ||
                ex.targetMuscle.contains(searchQuery, ignoreCase = true)
            val matchesCategory = selectedCategory == "All" || ex.targetMuscle.equals(selectedCategory, ignoreCase = true)
            val matchesDifficulty = selectedDifficulty == "All" || ex.difficulty.equals(selectedDifficulty, ignoreCase = true)
            matchesSearch && matchesCategory && matchesDifficulty
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Exercise Library",
                subtitle = "${filtered.size} movements with form guidance",
                actionLabel = "+ Custom",
                onActionClick = { showCreateDialog = true }
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search exercise, muscle, or equipment...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = BrightGold) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("exercise_search_input")
            )
        }

        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExerciseCatalog.categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EliteGold,
                            selectedLabelColor = NavyAbyss,
                            containerColor = NavyCardElevated,
                            labelColor = EliteWhite
                        )
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Beginner", "Intermediate", "Advanced")) { level ->
                    FilterChip(
                        selected = selectedDifficulty == level,
                        onClick = { selectedDifficulty = level },
                        label = { Text(if (level == "All") "All Levels" else level) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GoldSubtleTint,
                            selectedLabelColor = BrightGold,
                            containerColor = NavyCard,
                            labelColor = SlateWhite
                        )
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { ex ->
            EliteCard(onClick = { inspectingExercise = ex }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MuscleGroupBadge(muscleGroup = ex.targetMuscle, size = 46.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ex.name, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                        Text(
                            "${ex.targetMuscle} • ${ex.equipment} • ${ex.difficulty}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateWhite
                        )
                        Text(
                            "Recommended: ${ex.recommendedSets} sets × ${ex.recommendedReps}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )
                    }
                    IconButton(
                        onClick = {
                            viewModel.timerHolder.addExerciseToWorkout(ex)
                            onExerciseAddedToWorkout()
                        }
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Add to workout", tint = BrightGold)
                    }
                }
            }
        }
    }

    inspectingExercise?.let { ex ->
        Dialog(onDismissRequest = { inspectingExercise = null }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = NavyCard,
                border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .padding(20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            MuscleGroupBadge(muscleGroup = ex.targetMuscle, size = 48.dp)
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(ex.name, style = MaterialTheme.typography.titleLarge, color = EliteWhite)
                                Text("${ex.targetMuscle} • ${ex.difficulty}", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                            }
                        }
                        IconButton(onClick = { inspectingExercise = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "Close", tint = SlateWhite)
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Secondary Muscles: ${ex.secondaryMuscles.ifBlank { "Core Stabilizers" }}", style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                    Text("Equipment: ${ex.equipment}", style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                    Text("Prescription: ${ex.recommendedSets} sets × ${ex.recommendedReps} reps", style = MaterialTheme.typography.bodyMedium, color = BrightGold)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Form & Execution", style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    ex.instructions.forEachIndexed { idx, step ->
                        Text(
                            text = "${idx + 1}. $step",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateWhite,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            viewModel.timerHolder.addExerciseToWorkout(ex)
                            inspectingExercise = null
                            onExerciseAddedToWorkout()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add to Active Workout", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateCustomExerciseDialog(
            onDismiss = { showCreateDialog = false },
            onCreate = { name, muscle, secondary, equip, diff, instr, sets, reps ->
                viewModel.createCustomExercise(name, muscle, secondary, equip, diff, instr, sets, reps)
                showCreateDialog = false
            }
        )
    }
}

@Composable
private fun CreateCustomExerciseDialog(
    onDismiss: () -> Unit,
    onCreate: (String, String, String, String, String, String, Long, String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var targetMuscle by remember { mutableStateOf("Chest") }
    var secondary by remember { mutableStateOf("") }
    var equipment by remember { mutableStateOf("Dumbbells") }
    var difficulty by remember { mutableStateOf("Intermediate") }
    var instructions by remember { mutableStateOf("") }
    var sets by remember { mutableStateOf("3") }
    var reps by remember { mutableStateOf("8-12") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text("Create Custom Exercise", color = EliteWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Exercise Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExerciseCatalog.categories.drop(1)) { cat ->
                        FilterChip(
                            selected = targetMuscle == cat,
                            onClick = { targetMuscle = cat },
                            label = { Text(cat) }
                        )
                    }
                }
                OutlinedTextField(
                    value = equipment,
                    onValueChange = { equipment = it },
                    label = { Text("Equipment") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = secondary,
                    onValueChange = { secondary = it },
                    label = { Text("Secondary Muscles") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = sets,
                        onValueChange = { sets = it.filter { c -> c.isDigit() } },
                        label = { Text("Sets") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = reps,
                        onValueChange = { reps = it },
                        label = { Text("Reps") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = instructions,
                    onValueChange = { instructions = it },
                    label = { Text("Instructions") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(
                            name, targetMuscle, secondary, equipment, difficulty,
                            instructions, sets.toLongOrNull() ?: 3L, reps
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SlateWhite) }
        }
    )
}
