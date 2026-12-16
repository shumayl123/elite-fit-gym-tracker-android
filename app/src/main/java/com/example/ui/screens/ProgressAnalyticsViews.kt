package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.BodyMeasurement
import com.example.data.model.FitnessGoal
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutSession
import com.example.domain.FitnessCalculations
import com.example.ui.components.BarChartDatum
import com.example.ui.components.EliteCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldBarChart
import com.example.ui.components.GoldLineChart
import com.example.ui.components.LineChartPoint
import com.example.ui.components.SectionHeader
import com.example.ui.theme.BrightGold
import com.example.ui.theme.EliteGold
import com.example.ui.theme.EliteWhite
import com.example.ui.theme.GoldSubtleTint
import com.example.ui.theme.NavyAbyss
import com.example.ui.theme.NavyCardElevated
import com.example.ui.theme.NavyMutedSurface
import com.example.ui.theme.SlateWhite
import com.example.ui.viewmodel.EliteFitViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun FitnessAnalyticsView(
    workouts: List<WorkoutSession>,
    profile: UserProfile
) {
    var timeframe by remember { mutableIntStateOf(0) } // 0 = Weekly, 1 = Monthly
    val stats = remember(workouts, timeframe) {
        if (timeframe == 0) FitnessCalculations.last7DaysStats(workouts)
        else FitnessCalculations.last4WeeksStats(workouts)
    }
    val prs = remember(workouts) { FitnessCalculations.extractPersonalRecords(workouts) }
    var selectedPrExercise by remember(prs) { mutableStateOf(prs.firstOrNull()?.exerciseName) }

    val totalSessions = workouts.size
    val totalHours = workouts.sumOf { it.durationSeconds } / 3600.0
    val totalCalories = workouts.sumOf { it.caloriesBurned }
    val activeDaysLast30 = remember(workouts) {
        val cutoff = System.currentTimeMillis() - 30L * 86400_000L
        workouts.filter { it.performedAtMs >= cutoff }
            .map { FitnessCalculations.dateKeyFor(it.performedAtMs) }
            .distinct()
            .size
    }
    val consistencyPct = ((activeDaysLast30 / 16.0) * 100.0).toInt().coerceIn(0, 100)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(title = "Fitness Analytics", subtitle = "Performance, volume & personal records")
        }

        // Top KPI Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EliteCard(modifier = Modifier.weight(1f), highlightGold = true) {
                    Text("Total Sessions", style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                    Text("$totalSessions", style = MaterialTheme.typography.headlineLarge, color = EliteWhite)
                }
                EliteCard(modifier = Modifier.weight(1f), highlightGold = true) {
                    Text("Training Hours", style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                    Text(String.format(Locale.US, "%.1f hrs", totalHours), style = MaterialTheme.typography.headlineLarge, color = BrightGold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                EliteCard(modifier = Modifier.weight(1f)) {
                    Text("Calories Burned", style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                    Text("$totalCalories kcal", style = MaterialTheme.typography.headlineMedium, color = EliteWhite)
                }
                EliteCard(modifier = Modifier.weight(1f)) {
                    Text("30d Consistency", style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                    Text("$consistencyPct%", style = MaterialTheme.typography.headlineMedium, color = BrightGold)
                }
            }
        }

        // Performance Chart
        item {
            EliteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Calories & Volume", style = MaterialTheme.typography.titleLarge, color = EliteWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Weekly" to 0, "Monthly" to 1).forEach { (label, idx) ->
                            FilterChip(
                                selected = timeframe == idx,
                                onClick = { timeframe = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EliteGold,
                                    selectedLabelColor = NavyAbyss
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                GoldBarChart(
                    data = stats.map {
                        BarChartDatum(
                            label = it.label,
                            value = it.caloriesBurned.toFloat(),
                            valueText = if (it.caloriesBurned > 0) "${it.caloriesBurned}" else "0"
                        )
                    }
                )
            }
        }

        // Strength Progression
        item {
            if (prs.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Filled.Analytics,
                    title = "No Strength Data Yet",
                    description = "Log weighted sets during workouts to unlock strength progression curves and personal records."
                )
            } else {
                EliteCard {
                    Text("Strength Progression", style = MaterialTheme.typography.titleLarge, color = EliteWhite)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(prs.take(8)) { pr ->
                            FilterChip(
                                selected = selectedPrExercise == pr.exerciseName,
                                onClick = { selectedPrExercise = pr.exerciseName },
                                label = { Text(pr.exerciseName) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EliteGold,
                                    selectedLabelColor = NavyAbyss
                                )
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    val targetName = selectedPrExercise ?: prs.first().exerciseName
                    val dateFmt = SimpleDateFormat("MM/dd", Locale.US)
                    val series = workouts.reversed().mapNotNull { session ->
                        val match = session.parsedExercises().firstOrNull {
                            it.exerciseName.equals(targetName, ignoreCase = true)
                        }
                        val bestSetWeight = match?.sets?.maxOfOrNull { it.weightKg } ?: 0.0
                        if (bestSetWeight > 0.0) {
                            LineChartPoint(
                                label = dateFmt.format(Date(session.performedAtMs)),
                                value = FitnessCalculations.convertWeightToDisplay(bestSetWeight, profile.weightUnit).toFloat()
                            )
                        } else null
                    }
                    if (series.isNotEmpty()) {
                        GoldLineChart(
                            points = series,
                            unitSuffix = if (profile.weightUnit == "LBS") "lbs" else "kg"
                        )
                    }
                }
            }
        }

        // Personal Records Leaderboard
        if (prs.isNotEmpty()) {
            item {
                SectionHeader(title = "Personal Records (PRs)", subtitle = "Max weight & estimated 1RM")
            }
            items(prs, key = { it.exerciseName }) { pr ->
                EliteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pr.exerciseName, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                            Text("${pr.muscleGroup} • Best set: ${pr.repsAtMax} reps", style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                FitnessCalculations.formatWeight(pr.maxWeightKg, profile.weightUnit),
                                style = MaterialTheme.typography.titleLarge,
                                color = BrightGold
                            )
                            Text(
                                "e1RM ${FitnessCalculations.formatWeight(pr.estimatedOneRepMaxKg, profile.weightUnit, 0)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateWhite
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoalsAndAchievementsView(
    viewModel: EliteFitViewModel,
    goals: List<FitnessGoal>,
    workouts: List<WorkoutSession>,
    measurements: List<BodyMeasurement>,
    todayWaterMl: Long
) {
    val streak = remember(workouts) { FitnessCalculations.calculateStreakDays(workouts) }
    val badges = remember(workouts, measurements, streak, todayWaterMl) {
        FitnessCalculations.buildAchievements(workouts, measurements, streak, todayWaterMl)
    }
    var showCreateGoalDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Personal Fitness Goals",
                subtitle = "Set targets & track milestones",
                actionLabel = "+ Goal",
                onActionClick = { showCreateGoalDialog = true }
            )
        }

        if (goals.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.Flag,
                    title = "No Custom Goals Yet",
                    description = "Create targets like 'Complete 30 workouts', 'Lose 5 kg', or 'Train 5 days/week'.",
                    actionLabel = "Create Fitness Goal",
                    onActionClick = { showCreateGoalDialog = true }
                )
            }
        } else {
            items(goals, key = { it.id }) { goal ->
                val ratio = if (goal.targetValue > 0.0) (goal.currentValue / goal.targetValue).toFloat().coerceIn(0f, 1f) else 0f
                EliteCard(highlightGold = goal.completed) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.category.uppercase(), style = MaterialTheme.typography.labelMedium, color = BrightGold)
                            Text(goal.title, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                        }
                        IconButton(onClick = { viewModel.deleteGoal(goal.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete goal", tint = SlateWhite)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = BrightGold,
                        trackColor = NavyMutedSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "${String.format(Locale.US, "%.1f", goal.currentValue)} / ${String.format(Locale.US, "%.1f", goal.targetValue)} ${goal.unit}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateWhite
                        )
                        TextButton(onClick = { viewModel.updateGoalProgress(goal, goal.currentValue + 1.0) }) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = BrightGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("+1 ${goal.unit}", color = BrightGold)
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Achievement Badges",
                subtitle = "${badges.count { it.unlocked }}/${badges.size} unlocked"
            )
        }

        items(badges, key = { it.id }) { badge ->
            EliteCard(highlightGold = badge.unlocked) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(if (badge.unlocked) EliteGold else NavyMutedSurface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.EmojiEvents,
                            contentDescription = badge.title,
                            tint = if (badge.unlocked) NavyAbyss else SlateWhite
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(badge.title, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                        Text(badge.subtitle, style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (badge.unlocked) GoldSubtleTint else NavyCardElevated,
                        border = BorderStroke(1.dp, if (badge.unlocked) EliteGold else NavyMutedSurface)
                    ) {
                        Text(
                            text = if (badge.unlocked) "UNLOCKED" else badge.progressLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (badge.unlocked) BrightGold else SlateWhite,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showCreateGoalDialog) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Workouts") }
        var target by remember { mutableStateOf("30") }
        var current by remember { mutableStateOf("0") }
        var unit by remember { mutableStateOf("workouts") }

        AlertDialog(
            onDismissRequest = { showCreateGoalDialog = false },
            containerColor = NavyCardElevated,
            title = { Text("Create Fitness Goal", color = EliteWhite) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Goal Title (e.g. Complete 30 workouts)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf("Workouts", "Weight", "Consistency", "Strength", "Nutrition")) { cat ->
                            FilterChip(
                                selected = category == cat,
                                onClick = { category = cat },
                                label = { Text(cat) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = current,
                            onValueChange = { current = it },
                            label = { Text("Current") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = target,
                            onValueChange = { target = it },
                            label = { Text("Target") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit (e.g. kg, workouts, days)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            viewModel.addGoal(
                                title = title,
                                category = category,
                                targetValue = target.toDoubleOrNull() ?: 10.0,
                                currentValue = current.toDoubleOrNull() ?: 0.0,
                                unit = unit
                            )
                            showCreateGoalDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                ) { Text("Save Goal") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGoalDialog = false }) { Text("Cancel", color = SlateWhite) }
            }
        )
    }
}
