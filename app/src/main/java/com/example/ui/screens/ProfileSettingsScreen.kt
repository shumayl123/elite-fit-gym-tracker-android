package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Restore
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.signOut
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.domain.FitnessCalculations
import com.example.notifications.ReminderScheduler
import com.example.ui.components.EliteCard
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
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.Locale

@Composable
fun ProfileSettingsScreen(
    viewModel: EliteFitViewModel
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val profileState by viewModel.profileState.collectAsState()
    val profile = (profileState as? UiState.Success)?.data ?: UserProfile()
    val userEmail = Firebase.auth.currentUser?.email ?: "Signed in with Google"

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }
    var privacyPublicSummary by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { }
            viewModel.updatePreferenceFields(mapOf("photoUri" to it.toString()), "Profile photo updated")
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            ReminderScheduler.showSmartReminder(
                context,
                "Elite Fit Reminders Active",
                "You'll receive timely workout, hydration, and goal reminders."
            )
        }
    }

    val restoreLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val content = context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
            if (!content.isNullOrBlank()) {
                viewModel.restoreBackup(content)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header Card
        item {
            EliteCard(highlightGold = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(NavyCardElevated)
                            .clickable {
                                avatarPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                    ) {
                        if (profile.photoUri.isNotBlank()) {
                            AsyncImage(
                                model = Uri.parse(profile.photoUri),
                                contentDescription = "Athlete avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Image(
                                painter = painterResource(id = R.drawable.img_athlete_avatar),
                                contentDescription = "Default athlete avatar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(EliteGold),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = "Change photo", tint = NavyAbyss, modifier = Modifier.size(14.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(profile.fullName, style = MaterialTheme.typography.headlineMedium, color = EliteWhite)
                        Text(userEmail, style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "${profile.fitnessExperience} • ${profile.fitnessObjective}",
                            style = MaterialTheme.typography.labelMedium,
                            color = BrightGold
                        )
                    }
                    IconButton(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier.testTag("edit_profile_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit profile", tint = BrightGold)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProfileStat("Age", "${profile.age} yrs")
                    ProfileStat("Height", FitnessCalculations.formatHeight(profile.heightCm, profile.heightUnit))
                    ProfileStat("Weight", FitnessCalculations.formatWeight(profile.currentWeightKg, profile.weightUnit))
                    ProfileStat("Activity", profile.activityLevel)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Preferred Days: ${profile.preferredWorkoutDays.joinToString(", ").ifBlank { "Flexible" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateWhite
                )
            }
        }

        // Units & Targets
        item {
            SectionHeader(title = "Units & Daily Targets")
            Spacer(modifier = Modifier.height(8.dp))
            EliteCard {
                Text("Weight Unit", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("KG" to "Kilograms (KG)", "LBS" to "Pounds (LBS)").forEach { (unit, label) ->
                        FilterChip(
                            selected = profile.weightUnit == unit,
                            onClick = { viewModel.updatePreferenceFields(mapOf("weightUnit" to unit), "Weight unit: $unit") },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EliteGold, selectedLabelColor = NavyAbyss)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text("Height Unit", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("CM" to "Centimeters (CM)", "FT_IN" to "Feet & Inches").forEach { (unit, label) ->
                        FilterChip(
                            selected = profile.heightUnit == unit,
                            onClick = { viewModel.updatePreferenceFields(mapOf("heightUnit" to unit), "Height unit updated") },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EliteGold, selectedLabelColor = NavyAbyss)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    "Calorie Target: ${profile.dailyCalorieTarget} kcal • Water Target: ${profile.dailyWaterTargetMl} ml",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateWhite
                )
            }
        }

        // Workout & Sound Preferences
        item {
            SectionHeader(title = "Workout Preferences")
            Spacer(modifier = Modifier.height(8.dp))
            EliteCard {
                SettingToggleRow(
                    title = "Timer Sound Alerts",
                    subtitle = "Audio cue when rest or HIIT intervals finish",
                    checked = profile.soundEnabled,
                    onCheckedChange = { viewModel.updatePreferenceFields(mapOf("soundEnabled" to it)) }
                )
                SettingToggleRow(
                    title = "Vibration Feedback",
                    subtitle = "Haptic pulse on timer completion",
                    checked = profile.vibrationEnabled,
                    onCheckedChange = { viewModel.updatePreferenceFields(mapOf("vibrationEnabled" to it)) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text("Default Rest Timer: ${profile.defaultRestSeconds}s", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(45L, 60L, 90L, 120L).forEach { sec ->
                        FilterChip(
                            selected = profile.defaultRestSeconds == sec,
                            onClick = { viewModel.updatePreferenceFields(mapOf("defaultRestSeconds" to sec)) },
                            label = { Text("${sec}s") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EliteGold, selectedLabelColor = NavyAbyss)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { viewModel.testSoundVibration(context) },
                    border = BorderStroke(1.dp, NavySurfaceStroke)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null, tint = BrightGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Test Timer Alert", color = EliteWhite)
                }
            }
        }

        // Smart Notifications
        item {
            SectionHeader(title = "Smart Notifications", subtitle = "Customizable reminders")
            Spacer(modifier = Modifier.height(8.dp))
            EliteCard {
                fun toggleNotification(field: String, enabled: Boolean) {
                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !ReminderScheduler.hasNotificationPermission(context)
                    ) {
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                    viewModel.updatePreferenceFields(mapOf(field to enabled))
                }
                SettingToggleRow("Scheduled Workouts", "Remind on preferred training days", profile.notifyWorkouts) {
                    toggleNotification("notifyWorkouts", it)
                }
                SettingToggleRow("Water Intake", "Hydration check-in reminders", profile.notifyWater) {
                    toggleNotification("notifyWater", it)
                }
                SettingToggleRow("Meal Tracking", "Log breakfast, lunch & dinner macros", profile.notifyMeals) {
                    toggleNotification("notifyMeals", it)
                }
                SettingToggleRow("Daily Activity", "Step goal & movement nudges", profile.notifyActivity) {
                    toggleNotification("notifyActivity", it)
                }
                SettingToggleRow("Weight Measurement", "Weekly weigh-in check-in", profile.notifyWeight) {
                    toggleNotification("notifyWeight", it)
                }
                SettingToggleRow("Fitness Goals", "Milestone & streak celebrations", profile.notifyGoals) {
                    toggleNotification("notifyGoals", it)
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !ReminderScheduler.hasNotificationPermission(context)
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            ReminderScheduler.showSmartReminder(
                                context,
                                "Elite Fit Training Reminder",
                                "Time to train smarter! Your scheduled session is ready."
                            )
                        }
                    },
                    border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = BrightGold)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Send Test Reminder", color = EliteWhite)
                }
            }
        }

        // Data, Privacy & Account Management
        item {
            SectionHeader(title = "Backup, Privacy & Account")
            Spacer(modifier = Modifier.height(8.dp))
            EliteCard {
                SettingToggleRow(
                    title = "Private Athlete Profile",
                    subtitle = "Keep transformation metrics strictly personal",
                    checked = !privacyPublicSummary,
                    onCheckedChange = { privacyPublicSummary = !it }
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            viewModel.exportBackup { json ->
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Elite Fit Backup & Workout History")
                                    putExtra(Intent.EXTRA_TEXT, json)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Export Elite Fit Data"))
                            }
                        },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Filled.Backup, contentDescription = null, tint = BrightGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Export Data", color = EliteWhite)
                    }
                    OutlinedButton(
                        onClick = { restoreLauncher.launch(arrayOf("application/json", "text/plain")) },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, NavySurfaceStroke)
                    ) {
                        Icon(Icons.Filled.Restore, contentDescription = null, tint = BrightGold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Restore", color = EliteWhite)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        signOut(credentialManager = credentialManager, scope = scope)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("sign_out_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyCardElevated, contentColor = EliteWhite),
                    border = BorderStroke(1.dp, EliteGold.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = BrightGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign Out", fontWeight = FontWeight.SemiBold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { showResetConfirmDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, BrightGold.copy(alpha = 0.5f))
                ) {
                    Icon(Icons.Filled.DeleteForever, contentDescription = null, tint = BrightGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reset Application Data", color = BrightGold)
                }
            }
        }
    }

    if (showEditProfileDialog) {
        EditProfileDialog(
            profile = profile,
            onDismiss = { showEditProfileDialog = false },
            onSave = { updated ->
                viewModel.saveProfile(updated)
                showEditProfileDialog = false
            }
        )
    }

    if (showResetConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            containerColor = NavyCardElevated,
            title = { Text("Reset All Data?", color = EliteWhite) },
            text = {
                Text(
                    "This permanently deletes your logged workouts, measurements, nutrition diary, and goals from your cloud account.",
                    color = SlateWhite
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetAllData()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
                ) { Text("Reset Everything", fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirmDialog = false }) { Text("Cancel", color = SlateWhite) }
            }
        )
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = SlateWhite)
        Text(value, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = EliteWhite)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SlateWhite)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = NavyAbyss,
                checkedTrackColor = EliteGold,
                uncheckedThumbColor = SlateWhite,
                uncheckedTrackColor = NavyCardElevated
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditProfileDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (UserProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var age by remember { mutableStateOf(profile.age.toString()) }
    var gender by remember { mutableStateOf(profile.gender) }
    var heightCm by remember { mutableStateOf(profile.heightCm.toInt().toString()) }
    var weightDisplay by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.1f",
                FitnessCalculations.convertWeightToDisplay(profile.currentWeightKg, profile.weightUnit)
            )
        )
    }
    var targetDisplay by remember {
        mutableStateOf(
            String.format(
                Locale.US,
                "%.1f",
                FitnessCalculations.convertWeightToDisplay(profile.targetWeightKg, profile.weightUnit)
            )
        )
    }
    var experience by remember { mutableStateOf(profile.fitnessExperience) }
    var activity by remember { mutableStateOf(profile.activityLevel) }
    var objective by remember { mutableStateOf(profile.fitnessObjective) }
    var calorieTarget by remember { mutableStateOf(profile.dailyCalorieTarget.toString()) }
    var waterTarget by remember { mutableStateOf(profile.dailyWaterTargetMl.toString()) }
    val selectedDays = remember { mutableStateListOf<String>().apply { addAll(profile.preferredWorkoutDays) } }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NavyCardElevated,
        title = { Text("Edit Athlete Profile", color = EliteWhite) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = age, onValueChange = { age = it.filter { c -> c.isDigit() } }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = heightCm, onValueChange = { heightCm = it.filter { c -> c.isDigit() } }, label = { Text("Height (cm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weightDisplay, onValueChange = { weightDisplay = it }, label = { Text("Weight (${profile.weightUnit})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = targetDisplay, onValueChange = { targetDisplay = it }, label = { Text("Target (${profile.weightUnit})") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = calorieTarget, onValueChange = { calorieTarget = it.filter { c -> c.isDigit() } }, label = { Text("Daily kcal") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = waterTarget, onValueChange = { waterTarget = it.filter { c -> c.isDigit() } }, label = { Text("Water ml") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
                }

                Text("Gender", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Male", "Female", "Other", "Prefer not to say").forEach { g ->
                        FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                    }
                }

                Text("Experience", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Beginner", "Intermediate", "Advanced").forEach { exp ->
                        FilterChip(selected = experience == exp, onClick = { experience = exp }, label = { Text(exp) })
                    }
                }

                Text("Activity Level", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Sedentary", "Light", "Moderate", "Active", "Athlete").forEach { lvl ->
                        FilterChip(selected = activity == lvl, onClick = { activity = lvl }, label = { Text(lvl) })
                    }
                }

                Text("Objective", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Build Muscle", "Lose Fat", "Increase Strength", "General Fitness").forEach { obj ->
                        FilterChip(selected = objective == obj, onClick = { objective = obj }, label = { Text(obj) })
                    }
                }

                Text("Preferred Workout Days", style = MaterialTheme.typography.labelMedium, color = BrightGold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { day ->
                        val sel = selectedDays.contains(day)
                        FilterChip(
                            selected = sel,
                            onClick = { if (sel) selectedDays.remove(day) else selectedDays.add(day) },
                            label = { Text(day) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val wKg = FitnessCalculations.convertWeightToKg(
                        weightDisplay.toDoubleOrNull() ?: profile.currentWeightKg,
                        profile.weightUnit
                    )
                    val tKg = FitnessCalculations.convertWeightToKg(
                        targetDisplay.toDoubleOrNull() ?: profile.targetWeightKg,
                        profile.weightUnit
                    )
                    onSave(
                        profile.copy(
                            fullName = fullName.ifBlank { "Elite Athlete" },
                            age = (age.toLongOrNull() ?: profile.age).coerceIn(10L, 120L),
                            gender = gender,
                            heightCm = (heightCm.toDoubleOrNull() ?: profile.heightCm).coerceIn(80.0, 260.0),
                            currentWeightKg = wKg.coerceIn(25.0, 350.0),
                            targetWeightKg = tKg.coerceIn(25.0, 350.0),
                            fitnessExperience = experience,
                            activityLevel = activity,
                            fitnessObjective = objective,
                            dailyCalorieTarget = (calorieTarget.toLongOrNull() ?: profile.dailyCalorieTarget).coerceIn(800L, 8000L),
                            dailyWaterTargetMl = (waterTarget.toLongOrNull() ?: profile.dailyWaterTargetMl).coerceIn(500L, 10000L),
                            preferredWorkoutDays = selectedDays.toList()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = EliteGold, contentColor = NavyAbyss)
            ) { Text("Save Profile", fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = SlateWhite) }
        }
    )
}
