package com.example.ui.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.ExerciseInfo
import com.example.data.catalog.PlanDay
import com.example.data.catalog.WorkoutPlanCatalog
import com.example.data.model.BodyMeasurement
import com.example.data.model.CustomExercise
import com.example.data.model.CustomFood
import com.example.data.model.DailyActivityLog
import com.example.data.model.FitnessGoal
import com.example.data.model.NutritionLog
import com.example.data.model.UiState
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutSession
import com.example.data.model.WorkoutTemplate
import com.example.data.repository.EliteFitRepository
import com.example.domain.FitnessCalculations
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EliteFitViewModel(
    private val repository: EliteFitRepository,
    private val currentUserId: String
) : ViewModel() {

    val timerHolder = WorkoutTimerStateHolder(viewModelScope)

    private val _selectedNutritionDate = MutableStateFlow(FitnessCalculations.todayDateKey())
    val selectedNutritionDate: StateFlow<String> = _selectedNutritionDate.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private fun <T> Flow<T>.toUiStateFlow(initial: UiState<T> = UiState.Loading, tag: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(tag, "Error observing stream", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to sync data"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = initial
            )

    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeProfile(currentUserId).toUiStateFlow(tag = "ProfileVM")

    val workoutsState: StateFlow<UiState<List<WorkoutSession>>> =
        repository.observeWorkouts(currentUserId).toUiStateFlow(tag = "WorkoutsVM")

    val templatesState: StateFlow<UiState<List<WorkoutTemplate>>> =
        repository.observeWorkoutTemplates(currentUserId).toUiStateFlow(tag = "TemplatesVM")

    val customExercisesState: StateFlow<UiState<List<CustomExercise>>> =
        repository.observeCustomExercises(currentUserId).toUiStateFlow(tag = "CustomExVM")

    val measurementsState: StateFlow<UiState<List<BodyMeasurement>>> =
        repository.observeMeasurements(currentUserId).toUiStateFlow(tag = "MeasurementsVM")

    val nutritionLogsState: StateFlow<UiState<List<NutritionLog>>> =
        repository.observeNutritionLogs(currentUserId).toUiStateFlow(tag = "NutritionVM")

    val customFoodsState: StateFlow<UiState<List<CustomFood>>> =
        repository.observeCustomFoods(currentUserId).toUiStateFlow(tag = "CustomFoodsVM")

    val dailyActivityLogsState: StateFlow<UiState<List<DailyActivityLog>>> =
        repository.observeDailyActivityLogs(currentUserId).toUiStateFlow(tag = "ActivityVM")

    val goalsState: StateFlow<UiState<List<FitnessGoal>>> =
        repository.observeGoals(currentUserId).toUiStateFlow(tag = "GoalsVM")

    val allExercises: StateFlow<List<ExerciseInfo>> =
        customExercisesState.map { state ->
            val custom = (state as? UiState.Success)?.data.orEmpty().map { ExerciseCatalog.fromCustom(it) }
            ExerciseCatalog.builtInExercises + custom
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), ExerciseCatalog.builtInExercises)

    val todayActivity: StateFlow<DailyActivityLog> =
        dailyActivityLogsState.map { state ->
            val today = FitnessCalculations.todayDateKey()
            val logs = (state as? UiState.Success)?.data.orEmpty()
            logs.firstOrNull { it.dateKey == today } ?: DailyActivityLog(dateKey = today)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DailyActivityLog())

    val selectedDayNutrition: StateFlow<List<NutritionLog>> =
        combine(nutritionLogsState, _selectedNutritionDate) { state, dateKey ->
            val logs = (state as? UiState.Success)?.data.orEmpty()
            logs.filter { it.dateKey == dateKey }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        val user = Firebase.auth.currentUser
        viewModelScope.launch {
            repository.ensureDefaultProfileIfNeeded(user?.displayName, user?.photoUrl?.toString())
        }
        viewModelScope.launch {
            profileState.collect { state ->
                if (state is UiState.Success && state.data != null) {
                    timerHolder.soundEnabled = state.data.soundEnabled
                    timerHolder.vibrationEnabled = state.data.vibrationEnabled
                    timerHolder.defaultRestSeconds = state.data.defaultRestSeconds.toInt()
                }
            }
        }
    }

    fun selectNutritionDate(dateKey: String) {
        _selectedNutritionDate.value = dateKey
    }

    fun startWorkoutFromPlanDay(planDay: PlanDay) {
        val exercises = WorkoutPlanCatalog.buildSessionExercisesForPlanDay(planDay, allExercises.value)
        timerHolder.startNewWorkout(title = planDay.focusTitle, exercises = exercises)
        emitToast("Started ${planDay.focusTitle}")
    }

    fun startWorkoutFromTemplate(template: WorkoutTemplate) {
        timerHolder.startNewWorkout(title = template.name, exercises = template.parsedExercises())
        emitToast("Started ${template.name}")
    }

    fun duplicateWorkout(session: WorkoutSession) {
        val cloned = session.parsedExercises().map { ex ->
            ex.copy(sets = ex.sets.map { it.copy(completed = false) })
        }
        timerHolder.startNewWorkout(title = "${session.title} (Repeat)", exercises = cloned)
        emitToast("Duplicated ${session.title} into active session")
    }

    fun finishActiveWorkout() {
        val active = timerHolder.activeWorkout.value
        if (!active.active) return
        val profile = (profileState.value as? UiState.Success)?.data
        val weightKg = profile?.currentWeightKg ?: 75.0
        val (volumeKg, totalSets) = FitnessCalculations.calculateMetricsForExercises(active.exercises)
        val muscleGroups = active.exercises.map { it.muscleGroup }.filter { it.isNotBlank() }.distinct()
            .ifEmpty { listOf("Full Body") }
        val isCardio = muscleGroups.contains("Cardio") && muscleGroups.size == 1
        val duration = active.elapsedSeconds.coerceAtLeast(60L)
        val calories = FitnessCalculations.estimateWorkoutCalories(duration, weightKg, volumeKg, isCardio)

        viewModelScope.launch {
            val result = repository.saveWorkoutSession(
                title = active.title,
                muscleGroups = muscleGroups,
                exercises = active.exercises,
                durationSeconds = duration,
                caloriesBurned = calories,
                totalVolumeKg = volumeKg,
                totalSets = totalSets,
                notes = active.notes,
                performedAtMs = System.currentTimeMillis()
            )
            if (result.isSuccess) {
                timerHolder.clearActiveWorkout()
                emitToast("Workout saved! $calories kcal burned")
            } else {
                emitToast("Failed to save workout: ${result.exceptionOrNull()?.localizedMessage}")
            }
        }
    }

    fun updateCompletedWorkout(
        session: WorkoutSession,
        newTitle: String,
        newDurationMinutes: Long,
        newCalories: Long,
        newNotes: String,
        newExercises: List<WorkoutExerciseEntry>
    ) {
        viewModelScope.launch {
            val (volumeKg, totalSets) = FitnessCalculations.calculateMetricsForExercises(newExercises)
            val groups = newExercises.map { it.muscleGroup }.filter { it.isNotBlank() }.distinct()
                .ifEmpty { session.muscleGroups.ifEmpty { listOf("Full Body") } }
            val result = repository.updateWorkoutSession(
                workoutId = session.id,
                title = newTitle,
                muscleGroups = groups,
                exercises = newExercises,
                durationSeconds = (newDurationMinutes * 60L).coerceIn(60L, 86400L),
                caloriesBurned = newCalories.coerceIn(0L, 10000L),
                totalVolumeKg = volumeKg,
                totalSets = totalSets,
                notes = newNotes,
                performedAtMs = session.performedAtMs
            )
            emitToast(if (result.isSuccess) "Workout updated" else "Update failed")
        }
    }

    fun deleteWorkout(workoutId: String) {
        viewModelScope.launch {
            val result = repository.deleteWorkoutSession(workoutId)
            emitToast(if (result.isSuccess) "Workout deleted" else "Delete failed")
        }
    }

    fun saveWorkoutTemplate(
        name: String,
        muscleGroup: String,
        scheduledDay: String,
        exercises: List<WorkoutExerciseEntry>,
        estimatedMinutes: Long
    ) {
        viewModelScope.launch {
            val res = repository.saveWorkoutTemplate(name, muscleGroup, scheduledDay, exercises, estimatedMinutes)
            emitToast(if (res.isSuccess) "Routine saved" else "Could not save routine")
        }
    }

    fun deleteWorkoutTemplate(templateId: String) {
        viewModelScope.launch {
            val res = repository.deleteWorkoutTemplate(templateId)
            if (res.isSuccess) emitToast("Routine removed")
        }
    }

    fun createCustomExercise(
        name: String,
        targetMuscle: String,
        secondaryMuscles: String,
        equipment: String,
        difficulty: String,
        instructions: String,
        sets: Long,
        reps: String
    ) {
        viewModelScope.launch {
            val res = repository.addCustomExercise(
                name, targetMuscle, secondaryMuscles, equipment, difficulty, instructions, sets, reps
            )
            emitToast(if (res.isSuccess) "Added $name to library" else "Failed to add exercise")
        }
    }

    fun logMeasurement(
        weightKg: Double,
        bodyFatPercent: Double?,
        chestCm: Double?,
        waistCm: Double?,
        armsCm: Double?,
        thighCm: Double?,
        shoulderCm: Double?,
        photoUri: String?,
        photoType: String?,
        note: String
    ) {
        viewModelScope.launch {
            val res = repository.addMeasurement(
                weightKg = weightKg,
                bodyFatPercent = bodyFatPercent,
                chestCm = chestCm,
                waistCm = waistCm,
                armsCm = armsCm,
                thighCm = thighCm,
                shoulderCm = shoulderCm,
                photoUri = photoUri,
                photoType = photoType,
                note = note
            )
            emitToast(if (res.isSuccess) "Measurement logged" else "Failed to save measurement")
        }
    }

    fun deleteMeasurement(id: String) {
        viewModelScope.launch {
            repository.deleteMeasurement(id)
        }
    }

    fun logNutrition(
        mealType: String,
        foodName: String,
        servings: Double,
        calories: Long,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ) {
        viewModelScope.launch {
            val res = repository.logNutritionEntry(
                dateKey = _selectedNutritionDate.value,
                mealType = mealType,
                foodName = foodName,
                servings = servings,
                calories = calories,
                proteinG = proteinG,
                carbsG = carbsG,
                fatG = fatG
            )
            emitToast(if (res.isSuccess) "Logged $foodName" else "Failed to log food")
        }
    }

    fun deleteNutritionLog(logId: String) {
        viewModelScope.launch {
            repository.deleteNutritionLog(logId)
        }
    }

    fun addCustomFood(
        name: String,
        servingLabel: String,
        calories: Long,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ) {
        viewModelScope.launch {
            val res = repository.addCustomFood(name, servingLabel, calories, proteinG, carbsG, fatG)
            emitToast(if (res.isSuccess) "Saved $name to food library" else "Failed to save food")
        }
    }

    fun addWaterMl(deltaMl: Long) {
        val current = todayActivity.value
        val next = (current.amountMl + deltaMl).coerceIn(0L, 20000L)
        viewModelScope.launch {
            repository.upsertDailyActivity(current.dateKey, next, current.steps)
        }
    }

    fun addSteps(deltaSteps: Long) {
        val current = todayActivity.value
        val next = (current.steps + deltaSteps).coerceIn(0L, 100000L)
        viewModelScope.launch {
            repository.upsertDailyActivity(current.dateKey, current.amountMl, next)
        }
    }

    fun setSteps(steps: Long) {
        val current = todayActivity.value
        viewModelScope.launch {
            repository.upsertDailyActivity(current.dateKey, current.amountMl, steps.coerceIn(0L, 100000L))
        }
    }

    fun addGoal(title: String, category: String, targetValue: Double, currentValue: Double, unit: String) {
        viewModelScope.launch {
            val res = repository.saveGoal(title, category, targetValue, currentValue, unit)
            emitToast(if (res.isSuccess) "Goal created" else "Failed to create goal")
        }
    }

    fun updateGoalProgress(goal: FitnessGoal, newValue: Double) {
        viewModelScope.launch {
            repository.updateGoalProgress(goal.id, newValue, goal.targetValue)
        }
    }

    fun deleteGoal(goalId: String) {
        viewModelScope.launch {
            repository.deleteGoal(goalId)
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch {
            val res = repository.saveProfile(profile)
            emitToast(if (res.isSuccess) "Profile updated" else "Could not update profile")
        }
    }

    fun updatePreferenceFields(fields: Map<String, Any>, message: String? = null) {
        viewModelScope.launch {
            val res = repository.updateProfileFields(fields)
            if (res.isSuccess && message != null) emitToast(message)
        }
    }

    fun activatePlan(planId: String, planTitle: String) {
        updatePreferenceFields(mapOf("activePlanId" to planId), "Activated $planTitle")
    }

    fun exportBackup(onReady: (String) -> Unit) {
        viewModelScope.launch {
            val profile = (profileState.value as? UiState.Success)?.data
            val workouts = (workoutsState.value as? UiState.Success)?.data.orEmpty()
            val measurements = (measurementsState.value as? UiState.Success)?.data.orEmpty()
            val nutrition = (nutritionLogsState.value as? UiState.Success)?.data.orEmpty()
            val goals = (goalsState.value as? UiState.Success)?.data.orEmpty()
            val json = repository.exportBackupJson(profile, workouts, measurements, nutrition, goals)
            onReady(json)
        }
    }

    fun restoreBackup(jsonText: String) {
        viewModelScope.launch {
            val res = repository.restoreFromBackupJson(jsonText)
            if (res.isSuccess) {
                emitToast("Restored ${res.getOrNull() ?: 0} records")
            } else {
                emitToast("Invalid backup file")
            }
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            timerHolder.clearActiveWorkout()
            val res = repository.resetAllUserData()
            emitToast(if (res.isSuccess) "All data reset to clean state" else "Reset failed")
        }
    }

    fun testSoundVibration(context: Context) {
        timerHolder.triggerAlert(context)
    }

    private fun emitToast(msg: String) {
        _toastEvents.tryEmit(msg)
    }
}
