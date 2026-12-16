package com.example.ui.screens

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Scale
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.catalog.WorkoutPlanCatalog
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.domain.FitnessCalculations
import com.example.ui.components.BarChartDatum
import com.example.ui.components.EliteCard
import com.example.ui.components.GoldBarChart
import com.example.ui.components.GoldProgressRing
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
import java.util.Calendar

@Composable
fun HomeDashboardScreen(
    viewModel: EliteFitViewModel,
    onOpenWorkoutsTab: () -> Unit,
    onOpenProgressTab: () -> Unit,
    onOpenNutritionTab: () -> Unit,
    onOpenToolsDialog: () -> Unit
) {
    val profileState by viewModel.profileState.collectAsState()
    val workoutsState by viewModel.workoutsState.collectAsState()
    val measurementsState by viewModel.measurementsState.collectAsState()
    val goalsState by viewModel.goalsState.collectAsState()
    val todayActivity by viewModel.todayActivity.collectAsState()
    val activeWorkout by viewModel.timerHolder.activeWorkout.collectAsState()
    val templatesState by viewModel.templatesState.collectAsState()

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val measurements = (measurementsState as? UiState.Success)?.data.orEmpty()
    val goals = (goalsState as? UiState.Success)?.data.orEmpty()
    val templates = (templatesState as? UiState.Success)?.data.orEmpty()

    val todayKey = FitnessCalculations.todayDateKey()
    val todayWorkouts = remember(workouts, todayKey) {
        workouts.filter { FitnessCalculations.dateKeyFor(it.performedAtMs) == todayKey }
    }
    val todayCaloriesBurned = remember(todayWorkouts) { todayWorkouts.sumOf { it.caloriesBurned } }
    val todayDurationMin = remember(todayWorkouts) { (todayWorkouts.sumOf { it.durationSeconds } / 60L) }
    val todayExercisesDone = remember(todayWorkouts) {
        todayWorkouts.sumOf { it.parsedExercises().size }
    }
    val streakDays = remember(workouts) { FitnessCalculations.calculateStreakDays(workouts) }
    val latestMeasurement = measurements.firstOrNull()
    val currentWeightKg = latestMeasurement?.weightKg ?: profile.currentWeightKg
    val goalPct = remember(goals, profile, latestMeasurement) {
        FitnessCalculations.calculateGoalCompletionPercentage(goals, profile, latestMeasurement)
    }
    val weeklyStats = remember(workouts) { FitnessCalculations.last7DaysStats(workouts) }
    val activePlan = remember(profile.activePlanId) {
        WorkoutPlanCatalog.plans.firstOrNull { it.id == profile.activePlanId } ?: WorkoutPlanCatalog.plans.first()
    }
    val todayShort = FitnessCalculations.dayOfWeekShort()
    val scheduledTemplateToday = remember(templates, todayShort) {
        templates.firstOrNull { it.scheduledDay.equals(todayShort, ignoreCase = true) }
    }
    val suggestedPlanDay = remember(activePlan, workouts.size) {
        activePlan.days[workouts.size % activePlan.days.size]
    }

    var showStepsDialog by remember { mutableStateOf(false) }

    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 4..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with Avatar & Personalized Greeting
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$greeting,",
                        style = MaterialTheme.typography.bodyMedium,
                        color = BrightGold
                    )
                    Text(
                        text = profile.fullName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = EliteWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = GoldSubtleTint,
                        border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Goal: ${profile.fitnessObjective}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(NavyCardElevated)
                ) {
                    if (profile.photoUri.isNotBlank()) {
                        AsyncImage(
                            model = Uri.parse(profile.photoUri),
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.img_athlete_avatar),
                            contentDescription = "Athlete avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }

        // Today's Workout Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_workout_banner),
                    contentDescription = "Today's workout banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(190.dp)
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    NavyAbyss.copy(alpha = 0.94f),
                                    NavyAbyss.copy(alpha = 0.72f),
                                    NavyAbyss.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (activeWorkout.active) "SESSION IN PROGRESS" else "TODAY'S WORKOUT PLAN",
                        style = MaterialTheme.typography.labelMedium,
                        color = BrightGold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = when {
                            activeWorkout.active -> activeWorkout.title
                            scheduledTemplateToday != null -> scheduledTemplateToday.name
                            else -> "${activePlan.title}: ${suggestedPlanDay.focusTitle}"
                        },
                        style = MaterialTheme.typography.headlineMedium,
                        color = EliteWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = when {
                            activeWorkout.active -> "${activeWorkout.exercises.size} exercises • ${FitnessCalculations.formatDurationClock(activeWorkout.elapsedSeconds)}"
                            scheduledTemplateToday != null -> "Scheduled for $todayShort • ${scheduledTemplateToday.estimatedMinutes} min"
                            else -> "${suggestedPlanDay.muscleGroup} • ~${suggestedPlanDay.estimatedMinutes} min • ${suggestedPlanDay.exerciseIds.size} exercises"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateWhite
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (!activeWorkout.active) {
                                    if (scheduledTemplateToday != null) {
                                        viewModel.startWorkoutFromTemplate(scheduledTemplateToday)
                                    } else {
                                        viewModel.startWorkoutFromPlanDay(suggestedPlanDay)
                                    }
                                }
                                onOpenWorkoutsTab()
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EliteGold,
                                contentColor = NavyAbyss
                            ),
                            modifier = Modifier.testTag("start_todays_workout_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (activeWorkout.active) "Resume Session" else "Start Workout",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenToolsDialog,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite),
                            modifier = Modifier.testTag("dashboard_tools_button")
                        ) {
                            Icon(Icons.Filled.Timer, contentDescription = "Timers", tint = BrightGold)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Timers")
                        }
                    }
                }
            }
        }

        // Key Progress Rings Row (Goal Completion + Daily Steps)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EliteCard(
                    modifier = Modifier.weight(1f),
                    highlightGold = true,
                    onClick = onOpenProgressTab
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GoldProgressRing(
                            progress = goalPct / 100f,
                            centerText = "$goalPct%",
                            centerLabel = "Goal",
                            size = 92.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Fitness Goal", style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                        Text(
                            text = if (goals.isEmpty()) "Target weight track" else "${goals.count { it.completed }}/${goals.size} done",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateWhite
                        )
                    }
                }

                EliteCard(
                    modifier = Modifier.weight(1f),
                    onClick = { showStepsDialog = true }
                ) {
                    val stepTarget = profile.dailyStepCount.coerceAtLeast(1000L)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        GoldProgressRing(
                            progress = todayActivity.steps.toFloat() / stepTarget.toFloat(),
                            centerText = "${todayActivity.steps}",
                            centerLabel = "Steps",
                            size = 92.dp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Daily Steps", style = MaterialTheme.typography.titleMedium, color = EliteWhite)
                        Text(
                            text = "Tap to log • Goal $stepTarget",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateWhite
                        )
                    }
                }
            }
        }

        // Daily Activity Summary Grid
        item {
            SectionHeader(title = "Daily Activity Summary", subtitle = "Real-time metrics for today")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    icon = Icons.Filled.LocalFireDepartment,
                    label = "Calories Burned",
                    value = "$todayCaloriesBurned kcal",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Filled.Timer,
                    label = "Workout Time",
                    value = "${todayDurationMin} min",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    icon = Icons.Filled.FitnessCenter,
                    label = "Exercises Done",
                    value = "$todayExercisesDone",
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    icon = Icons.Filled.Whatshot,
                    label = "Active Streak",
                    value = "$streakDays ${if (streakDays == 1) "day" else "days"}",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricTile(
                    icon = Icons.Filled.Scale,
                    label = "Current Weight",
                    value = FitnessCalculations.formatWeight(currentWeightKg, profile.weightUnit),
                    modifier = Modifier.weight(1f),
                    onClick = onOpenProgressTab
                )
                MetricTile(
                    icon = Icons.Filled.WaterDrop,
                    label = "Hydration",
                    value = "${todayActivity.amountMl} / ${profile.dailyWaterTargetMl} ml",
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.addWaterMl(250L) }
                )
            }
        }

        // Weekly Workout Progress Chart
        item {
            EliteCard {
                SectionHeader(
                    title = "Weekly Workout Progress",
                    subtitle = "Sessions logged over the past 7 days",
                    actionLabel = "Analytics",
                    onActionClick = onOpenProgressTab
                )
                Spacer(modifier = Modifier.height(14.dp))
                GoldBarChart(
                    data = weeklyStats.map {
                        BarChartDatum(
                            label = it.label,
                            value = it.workoutsCount.toFloat(),
                            valueText = if (it.workoutsCount > 0) "${it.workoutsCount}" else "0"
                        )
                    }
                )
            }
        }

        // Quick Actions Row
        item {
            SectionHeader(title = "Quick Actions")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.addWaterMl(250L) },
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.5f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = BrightGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("250ml Water")
                }
                OutlinedButton(
                    onClick = onOpenNutritionTab,
                    modifier = Modifier.weight(1f),
                    border = BorderStroke(1.dp, NavySurfaceStroke),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EliteWhite)
                ) {
                    Icon(Icons.Filled.Restaurant, contentDescription = null, tint = BrightGold)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Log Meal")
                }
            }
        }
    }

    if (showStepsDialog) {
        var stepInput by remember { mutableStateOf(todayActivity.steps.toString()) }
        AlertDialog(
            onDismissRequest = { showStepsDialog = false },
            containerColor = NavyCardElevated,
            title = { Text("Update Daily Steps", color = EliteWhite) },
            text = {
                Column {
                    OutlinedTextField(
                        value = stepInput,
                        onValueChange = { stepInput = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Steps Today") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1000L, 2500L, 5000L).forEach { addVal ->
                            OutlinedButton(
                                onClick = {
                                    val next = (stepInput.toLongOrNull() ?: 0L) + addVal
                                    stepInput = next.toString()
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+$addVal", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setSteps(stepInput.toLongOrNull() ?: 0L)
                        showStepsDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showStepsDialog = false }) { Text("Cancel", color = SlateWhite) }
            }
        )
    }
}

@Composable
private fun MetricTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    EliteCard(modifier = modifier, onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(GoldSubtleTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = BrightGold, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = EliteWhite
                )
            }
        }
    }
}
