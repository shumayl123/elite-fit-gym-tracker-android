package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MonitorWeight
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.BodyMeasurement
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.domain.FitnessCalculations
import com.example.ui.components.EliteCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GoldLineChart
import com.example.ui.components.LineChartPoint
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    viewModel: EliteFitViewModel
) {
    var selectedSubTab by remember { mutableIntStateOf(0) }
    val subTabs = listOf("Body", "Analytics", "Goals")

    val profileState by viewModel.profileState.collectAsState()
    val measurementsState by viewModel.measurementsState.collectAsState()
    val workoutsState by viewModel.workoutsState.collectAsState()
    val goalsState by viewModel.goalsState.collectAsState()
    val todayActivity by viewModel.todayActivity.collectAsState()

    val profile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val measurements = (measurementsState as? UiState.Success)?.data.orEmpty()
    val workouts = (workoutsState as? UiState.Success)?.data.orEmpty()
    val goals = (goalsState as? UiState.Success)?.data.orEmpty()

    var showLogMeasurementDialog by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subTabs.forEachIndexed { idx, label ->
                FilterChip(
                    selected = selectedSubTab == idx,
                    onClick = { selectedSubTab = idx },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = EliteGold,
                        selectedLabelColor = NavyAbyss,
                        containerColor = NavyCardElevated,
                        labelColor = EliteWhite
                    ),
                    modifier = Modifier.testTag("progress_subtab_$idx")
                )
            }
        }

        when (selectedSubTab) {
            0 -> BodyTransformationView(
                profile = profile,
                measurements = measurements,
                onLogClick = { showLogMeasurementDialog = true },
                onDeleteMeasurement = { viewModel.deleteMeasurement(it) }
            )
            1 -> FitnessAnalyticsView(
                workouts = workouts,
                profile = profile
            )
            2 -> GoalsAndAchievementsView(
                viewModel = viewModel,
                goals = goals,
                workouts = workouts,
                measurements = measurements,
                todayWaterMl = todayActivity.amountMl
            )
        }
    }

    if (showLogMeasurementDialog) {
        LogMeasurementDialog(
            profile = profile,
            latest = measurements.firstOrNull(),
            onDismiss = { showLogMeasurementDialog = false },
            onSave = { weightKg, bodyFat, chest, waist, arms, thigh, shoulder, photoUri, photoType, note ->
                viewModel.logMeasurement(weightKg, bodyFat, chest, waist, arms, thigh, shoulder, photoUri, photoType, note)
                showLogMeasurementDialog = false
            }
        )
    }
}

@Composable
private fun BodyTransformationView(
    profile: UserProfile,
    measurements: List<BodyMeasurement>,
    onLogClick: () -> Unit,
    onDeleteMeasurement: (String) -> Unit
) {
    val latest = measurements.firstOrNull()
    val currentWeightKg = latest?.weightKg ?: profile.currentWeightKg
    val bmi = FitnessCalculations.calculateBmi(currentWeightKg, profile.heightCm)
    val bmiLabel = FitnessCalculations.bmiCategory(bmi)
    val dateFmt = remember { SimpleDateFormat("MMM dd", Locale.US) }

    val beforePhoto = remember(measurements) {
        measurements.lastOrNull { it.photoUri.isNotBlank() && it.photoType == "BEFORE" }
            ?: measurements.lastOrNull { it.photoUri.isNotBlank() }
    }
    val afterPhoto = remember(measurements) {
        measurements.firstOrNull { it.photoUri.isNotBlank() && it.photoType == "AFTER" }
            ?: measurements.firstOrNull { it.photoUri.isNotBlank() && it.id != beforePhoto?.id }
    }

    var chartWindowWeeks by remember { mutableIntStateOf(0) } // 0 = Weekly, 1 = Monthly

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            SectionHeader(
                title = "Body Transformation",
                subtitle = "Weight, BMI, circumferences & photos",
                actionLabel = "+ Log",
                onActionClick = onLogClick
            )
        }

        // Key Body Metrics Card
        item {
            EliteCard(highlightGold = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Current Weight", style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                        Text(
                            FitnessCalculations.formatWeight(currentWeightKg, profile.weightUnit),
                            style = MaterialTheme.typography.headlineMedium,
                            color = EliteWhite
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Target", style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                        Text(
                            FitnessCalculations.formatWeight(profile.targetWeightKg, profile.weightUnit),
                            style = MaterialTheme.typography.headlineMedium,
                            color = BrightGold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("BMI • $bmiLabel", style = MaterialTheme.typography.labelMedium, color = SlateWhite)
                        Text(
                            String.format(Locale.US, "%.1f", bmi),
                            style = MaterialTheme.typography.headlineMedium,
                            color = EliteWhite
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val deltaKg = currentWeightKg - profile.targetWeightKg
                Text(
                    text = if (kotlin.math.abs(deltaKg) < 0.2) "Target weight achieved!"
                    else "${FitnessCalculations.formatWeight(kotlin.math.abs(deltaKg), profile.weightUnit)} ${if (deltaKg > 0) "above" else "below"} target • Height ${FitnessCalculations.formatHeight(profile.heightCm, profile.heightUnit)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = BrightGold
                )

                if (latest != null && (latest.bodyFatPercent != null || latest.waistCm != null || latest.chestCm != null)) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        latest.bodyFatPercent?.let { Text("BF: ${String.format(Locale.US, "%.1f", it)}%", style = MaterialTheme.typography.labelMedium, color = EliteWhite) }
                        latest.chestCm?.let { Text("Chest: ${it.toInt()}cm", style = MaterialTheme.typography.labelMedium, color = SlateWhite) }
                        latest.waistCm?.let { Text("Waist: ${it.toInt()}cm", style = MaterialTheme.typography.labelMedium, color = SlateWhite) }
                        latest.armsCm?.let { Text("Arms: ${it.toInt()}cm", style = MaterialTheme.typography.labelMedium, color = SlateWhite) }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        latest.thighCm?.let { Text("Thigh: ${it.toInt()}cm", style = MaterialTheme.typography.labelMedium, color = SlateWhite) }
                        latest.shoulderCm?.let { Text("Shoulders: ${it.toInt()}cm", style = MaterialTheme.typography.labelMedium, color = SlateWhite) }
                    }
                }
            }
        }

        // Weight History Line Chart
        item {
            EliteCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Weight Progress", style = MaterialTheme.typography.titleLarge, color = EliteWhite)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("7d" to 0, "30d" to 1).forEach { (label, idx) ->
                            FilterChip(
                                selected = chartWindowWeeks == idx,
                                onClick = { chartWindowWeeks = idx },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = EliteGold,
                                    selectedLabelColor = NavyAbyss
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val now = System.currentTimeMillis()
                val cutoff = if (chartWindowWeeks == 0) now - 7L * 86400_000L else now - 30L * 86400_000L
                val chartMeasurements = measurements.filter { it.recordedAtMs >= cutoff }.reversed()
                    .ifEmpty { measurements.take(10).reversed() }
                if (chartMeasurements.isEmpty()) {
                    Text(
                        "Log your first weight entry to visualize your transformation curve.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateWhite
                    )
                } else {
                    val unitLabel = if (profile.weightUnit == "LBS") "lbs" else "kg"
                    GoldLineChart(
                        points = chartMeasurements.map { m ->
                            LineChartPoint(
                                label = dateFmt.format(Date(m.recordedAtMs)),
                                value = FitnessCalculations.convertWeightToDisplay(m.weightKg, profile.weightUnit).toFloat()
                            )
                        },
                        unitSuffix = unitLabel
                    )
                }
            }
        }

        // Before & After Photos
        item {
            EliteCard {
                SectionHeader(
                    title = "Before & After Photos",
                    subtitle = "Private transformation snapshots",
                    actionLabel = "Add Photo",
                    onActionClick = onLogClick
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (beforePhoto == null && afterPhoto == null) {
                    Text(
                        "Tap 'Add Photo' when logging a measurement to compare Before & After progress safely using Android Photo Picker.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateWhite
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        TransformationPhotoBox(
                            label = "BEFORE",
                            photoUri = beforePhoto?.photoUri,
                            weightText = beforePhoto?.let { FitnessCalculations.formatWeight(it.weightKg, profile.weightUnit) },
                            modifier = Modifier.weight(1f)
                        )
                        TransformationPhotoBox(
                            label = "AFTER / LATEST",
                            photoUri = afterPhoto?.photoUri,
                            weightText = afterPhoto?.let { FitnessCalculations.formatWeight(it.weightKg, profile.weightUnit) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Measurement History
        item {
            SectionHeader(title = "Measurement History", subtitle = "${measurements.size} entries")
        }
        if (measurements.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Filled.MonitorWeight,
                    title = "No Measurements Recorded",
                    description = "Track weight, body fat, chest, waist, arms, thighs, and shoulders over time.",
                    actionLabel = "Log First Measurement",
                    onActionClick = onLogClick
                )
            }
        } else {
            items(measurements, key = { it.id }) { m ->
                EliteCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                FitnessCalculations.formatWeight(m.weightKg, profile.weightUnit),
                                style = MaterialTheme.typography.titleMedium,
                                color = EliteWhite
                            )
                            Text(
                                dateFmt.format(Date(m.recordedAtMs)) + (m.bodyFatPercent?.let { " • ${String.format(Locale.US, "%.1f", it)}% BF" } ?: ""),
                                style = MaterialTheme.typography.bodyMedium,
                                color = BrightGold
                            )
                            if (m.note.isNotBlank()) {
                                Text(m.note, style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                            }
                        }
                        IconButton(onClick = { onDeleteMeasurement(m.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete measurement", tint = SlateWhite)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransformationPhotoBox(
    label: String,
    photoUri: String?,
    weightText: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(NavyCardElevated),
            contentAlignment = Alignment.Center
        ) {
            if (!photoUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(photoUri),
                    contentDescription = "$label transformation photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = SlateWhite, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, color = BrightGold)
        if (weightText != null) {
            Text(weightText, style = MaterialTheme.typography.labelSmall, color = SlateWhite)
        }
    }
}

@Composable
private fun LogMeasurementDialog(
    profile: UserProfile,
    latest: BodyMeasurement?,
    onDismiss: () -> Unit,
    onSave: (Double, Double?, Double?, Double?, Double?, Double?, Double?, String?, String?, String) -> Unit
) {
    val context = LocalContext.current
    val initialWeightDisp = FitnessCalculations.convertWeightToDisplay(latest?.weightKg ?: profile.currentWeightKg, profile.weightUnit)
    var weightInput by remember { mutableStateOf(String.format(Locale.US, "%.1f", initialWeightDisp)) }
    var bodyFatInput by remember { mutableStateOf(latest?.bodyFatPercent?.toString() ?: "") }
    var chestInput by remember { mutableStateOf(latest?.chestCm?.toString() ?: "") }
    var waistInput by remember { mutableStateOf(latest?.waistCm?.toString() ?: "") }
    var armsInput by remember { mutableStateOf(latest?.armsCm?.toString() ?: "") }
    var thighInput by remember { mutableStateOf(latest?.thighCm?.toString() ?: "") }
    var shoulderInput by remember { mutableStateOf(latest?.shoulderCm?.toString() ?: "") }
    var note by remember { mutableStateOf("") }
    var pickedPhotoUri by remember { mutableStateOf<String?>(null) }
    var photoType by remember { mutableStateOf("PROGRESS") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { /* Temporary URI grant still works in session */ }
            pickedPhotoUri = it.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text("Log Body Measurement", color = EliteWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Weight (${if (profile.weightUnit == "LBS") "lbs" else "kg"})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = bodyFatInput,
                        onValueChange = { bodyFatInput = it },
                        label = { Text("Body Fat %") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = chestInput,
                        onValueChange = { chestInput = it },
                        label = { Text("Chest cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = waistInput,
                        onValueChange = { waistInput = it },
                        label = { Text("Waist cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = armsInput,
                        onValueChange = { armsInput = it },
                        label = { Text("Arms cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = thighInput,
                        onValueChange = { thighInput = it },
                        label = { Text("Thigh cm") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = shoulderInput,
                    onValueChange = { shoulderInput = it },
                    label = { Text("Shoulders cm") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Progress Note") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("BEFORE", "PROGRESS", "AFTER").forEach { t ->
                        FilterChip(
                            selected = photoType == t,
                            onClick = { photoType = t },
                            label = { Text(t, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, tint = BrightGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (pickedPhotoUri == null) "Attach Progress Photo" else "Photo Selected ✓",
                        color = EliteWhite
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val wDisp = weightInput.toDoubleOrNull() ?: initialWeightDisp
                    val wKg = FitnessCalculations.convertWeightToKg(wDisp, profile.weightUnit)
                    onSave(
                        wKg,
                        bodyFatInput.toDoubleOrNull(),
                        chestInput.toDoubleOrNull(),
                        waistInput.toDoubleOrNull(),
                        armsInput.toDoubleOrNull(),
                        thighInput.toDoubleOrNull(),
                        shoulderInput.toDoubleOrNull(),
                        pickedPhotoUri,
                        if (pickedPhotoUri != null) photoType else null,
                        note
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
