package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "Elite Athlete",
    val photoUri: String = "",
    val age: Long = 26L,
    val gender: String = "Prefer not to say",
    val heightCm: Double = 175.0,
    val currentWeightKg: Double = 75.0,
    val targetWeightKg: Double = 72.0,
    val fitnessExperience: String = "Intermediate",
    val activityLevel: String = "Moderate",
    val fitnessObjective: String = "Build Muscle",
    val preferredWorkoutDays: List<String> = listOf("Mon", "Wed", "Fri", "Sat"),
    val weightUnit: String = "KG",
    val heightUnit: String = "CM",
    val dailyCalorieTarget: Long = 2400L,
    val dailyStepCount: Long = 10000L,
    val dailyWaterTargetMl: Long = 3000L,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val defaultRestSeconds: Long = 90L,
    val notifyWorkouts: Boolean = true,
    val notifyWater: Boolean = true,
    val notifyMeals: Boolean = false,
    val notifyActivity: Boolean = true,
    val notifyWeight: Boolean = false,
    val notifyGoals: Boolean = true,
    val activePlanId: String = "muscle_building",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> {
        val base = mutableMapOf<String, Any>(
            "userId" to uid,
            "fullName" to fullName.trim().ifBlank { "Elite Athlete" }.take(80),
            "age" to age.coerceIn(10L, 120L),
            "gender" to gender,
            "heightCm" to heightCm.coerceIn(80.0, 260.0),
            "currentWeightKg" to currentWeightKg.coerceIn(25.0, 350.0),
            "targetWeightKg" to targetWeightKg.coerceIn(25.0, 350.0),
            "fitnessExperience" to fitnessExperience,
            "activityLevel" to activityLevel,
            "fitnessObjective" to fitnessObjective.take(60),
            "preferredWorkoutDays" to preferredWorkoutDays.take(7),
            "weightUnit" to if (weightUnit == "LBS") "LBS" else "KG",
            "heightUnit" to if (heightUnit == "FT_IN") "FT_IN" else "CM",
            "dailyCalorieTarget" to dailyCalorieTarget.coerceIn(800L, 8000L),
            "dailyStepCount" to dailyStepCount.coerceIn(0L, 100000L),
            "dailyWaterTargetMl" to dailyWaterTargetMl.coerceIn(500L, 10000L),
            "soundEnabled" to soundEnabled,
            "vibrationEnabled" to vibrationEnabled,
            "defaultRestSeconds" to defaultRestSeconds.coerceIn(15L, 600L),
            "notifyWorkouts" to notifyWorkouts,
            "notifyWater" to notifyWater,
            "notifyMeals" to notifyMeals,
            "notifyActivity" to notifyActivity,
            "notifyWeight" to notifyWeight,
            "notifyGoals" to notifyGoals,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (photoUri.isNotBlank()) base["photoUri"] = photoUri.take(500)
        if (activePlanId.isNotBlank()) base["activePlanId"] = activePlanId.take(128)
        return base
    }

    fun toUpdateMap(): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "fullName" to fullName.trim().ifBlank { "Elite Athlete" }.take(80),
            "photoUri" to photoUri.take(500),
            "age" to age.coerceIn(10L, 120L),
            "gender" to gender,
            "heightCm" to heightCm.coerceIn(80.0, 260.0),
            "currentWeightKg" to currentWeightKg.coerceIn(25.0, 350.0),
            "targetWeightKg" to targetWeightKg.coerceIn(25.0, 350.0),
            "fitnessExperience" to fitnessExperience,
            "activityLevel" to activityLevel,
            "fitnessObjective" to fitnessObjective.take(60),
            "preferredWorkoutDays" to preferredWorkoutDays.take(7),
            "weightUnit" to if (weightUnit == "LBS") "LBS" else "KG",
            "heightUnit" to if (heightUnit == "FT_IN") "FT_IN" else "CM",
            "dailyCalorieTarget" to dailyCalorieTarget.coerceIn(800L, 8000L),
            "dailyStepCount" to dailyStepCount.coerceIn(0L, 100000L),
            "dailyWaterTargetMl" to dailyWaterTargetMl.coerceIn(500L, 10000L),
            "soundEnabled" to soundEnabled,
            "vibrationEnabled" to vibrationEnabled,
            "defaultRestSeconds" to defaultRestSeconds.coerceIn(15L, 600L),
            "notifyWorkouts" to notifyWorkouts,
            "notifyWater" to notifyWater,
            "notifyMeals" to notifyMeals,
            "notifyActivity" to notifyActivity,
            "notifyWeight" to notifyWeight,
            "notifyGoals" to notifyGoals,
            "activePlanId" to activePlanId.take(128),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        return map
    }
}

@Keep
@IgnoreExtraProperties
data class ExerciseSetEntry(
    val setNumber: Long = 1L,
    val reps: Long = 10L,
    val weightKg: Double = 20.0,
    val completed: Boolean = false
) {
    fun toMap(): Map<String, Any> = mapOf(
        "setNumber" to setNumber,
        "reps" to reps,
        "weightKg" to weightKg,
        "completed" to completed
    )

    companion object {
        fun fromMap(map: Map<*, *>): ExerciseSetEntry = ExerciseSetEntry(
            setNumber = (map["setNumber"] as? Number)?.toLong() ?: 1L,
            reps = (map["reps"] as? Number)?.toLong() ?: 0L,
            weightKg = (map["weightKg"] as? Number)?.toDouble() ?: 0.0,
            completed = (map["completed"] as? Boolean) ?: false
        )
    }
}

@Keep
@IgnoreExtraProperties
data class WorkoutExerciseEntry(
    val exerciseId: String = "",
    val exerciseName: String = "",
    val muscleGroup: String = "",
    val restSeconds: Long = 90L,
    val sets: List<ExerciseSetEntry> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "exerciseId" to exerciseId,
        "exerciseName" to exerciseName,
        "muscleGroup" to muscleGroup,
        "restSeconds" to restSeconds,
        "sets" to sets.map { it.toMap() }
    )

    companion object {
        fun fromMap(map: Map<*, *>): WorkoutExerciseEntry {
            val rawSets = (map["sets"] as? List<*>) ?: emptyList<Any>()
            return WorkoutExerciseEntry(
                exerciseId = map["exerciseId"] as? String ?: "",
                exerciseName = map["exerciseName"] as? String ?: "",
                muscleGroup = map["muscleGroup"] as? String ?: "",
                restSeconds = (map["restSeconds"] as? Number)?.toLong() ?: 90L,
                sets = rawSets.mapNotNull { it as? Map<*, *> }.map { ExerciseSetEntry.fromMap(it) }
            )
        }
    }
}

@Keep
@IgnoreExtraProperties
data class WorkoutSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val muscleGroups: List<String> = emptyList(),
    val exercises: List<Map<String, Any>> = emptyList(),
    val durationSeconds: Long = 0L,
    val caloriesBurned: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val totalSets: Long = 0L,
    val notes: String = "",
    val performedAtMs: Long = System.currentTimeMillis(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedExercises(): List<WorkoutExerciseEntry> =
        exercises.map { WorkoutExerciseEntry.fromMap(it) }

    companion object {
        fun createPayload(
            uid: String,
            title: String,
            muscleGroups: List<String>,
            exercises: List<WorkoutExerciseEntry>,
            durationSeconds: Long,
            caloriesBurned: Long,
            totalVolumeKg: Double,
            totalSets: Long,
            notes: String,
            performedAtMs: Long
        ): Map<String, Any> {
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "title" to title.trim().ifBlank { "Elite Workout" }.take(100),
                "muscleGroups" to muscleGroups.distinct().take(10),
                "exercises" to exercises.take(40).map { it.toMap() },
                "durationSeconds" to durationSeconds.coerceIn(0L, 86400L),
                "caloriesBurned" to caloriesBurned.coerceIn(0L, 10000L),
                "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 500000.0),
                "totalSets" to totalSets.coerceIn(0L, 500L),
                "performedAtMs" to performedAtMs.coerceAtLeast(1L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (notes.isNotBlank()) payload["notes"] = notes.take(500)
            return payload
        }

        fun updatePayload(
            title: String,
            muscleGroups: List<String>,
            exercises: List<WorkoutExerciseEntry>,
            durationSeconds: Long,
            caloriesBurned: Long,
            totalVolumeKg: Double,
            totalSets: Long,
            notes: String,
            performedAtMs: Long
        ): Map<String, Any> = mapOf(
            "title" to title.trim().ifBlank { "Elite Workout" }.take(100),
            "muscleGroups" to muscleGroups.distinct().take(10),
            "exercises" to exercises.take(40).map { it.toMap() },
            "durationSeconds" to durationSeconds.coerceIn(0L, 86400L),
            "caloriesBurned" to caloriesBurned.coerceIn(0L, 10000L),
            "totalVolumeKg" to totalVolumeKg.coerceIn(0.0, 500000.0),
            "totalSets" to totalSets.coerceIn(0L, 500L),
            "notes" to notes.take(500),
            "performedAtMs" to performedAtMs.coerceAtLeast(1L),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }
}

@Keep
@IgnoreExtraProperties
data class WorkoutTemplate(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val muscleGroup: String = "Full Body",
    val scheduledDay: String = "",
    val exercises: List<Map<String, Any>> = emptyList(),
    val estimatedMinutes: Long = 45L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun parsedExercises(): List<WorkoutExerciseEntry> =
        exercises.map { WorkoutExerciseEntry.fromMap(it) }
}

@Keep
@IgnoreExtraProperties
data class CustomExercise(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val targetMuscle: String = "Chest",
    val secondaryMuscles: String = "",
    val equipment: String = "Barbell",
    val difficulty: String = "Intermediate",
    val instructions: String = "",
    val recommendedSets: Long = 3L,
    val recommendedReps: String = "8-12",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BodyMeasurement(
    @DocumentId val id: String = "",
    val userId: String = "",
    val weightKg: Double = 75.0,
    val bodyFatPercent: Double? = null,
    val chestCm: Double? = null,
    val waistCm: Double? = null,
    val armsCm: Double? = null,
    val thighCm: Double? = null,
    val shoulderCm: Double? = null,
    val photoUri: String = "",
    val photoType: String = "PROGRESS",
    val recordedAtMs: Long = System.currentTimeMillis(),
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NutritionLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val mealType: String = "Breakfast",
    val foodName: String = "",
    val servings: Double = 1.0,
    val calories: Long = 0L,
    val proteinG: Double = 0.0,
    val carbsG: Double = 0.0,
    val fatG: Double = 0.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomFood(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val servingLabel: String = "1 serving",
    val calories: Long = 200L,
    val proteinG: Double = 10.0,
    val carbsG: Double = 20.0,
    val fatG: Double = 8.0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyActivityLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val amountMl: Long = 0L,
    val steps: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FitnessGoal(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val category: String = "Workouts",
    val targetValue: Double = 30.0,
    val currentValue: Double = 0.0,
    val unit: String = "workouts",
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)
