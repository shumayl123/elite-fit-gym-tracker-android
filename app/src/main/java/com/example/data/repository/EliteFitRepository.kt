package com.example.data.repository

import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.BodyMeasurement
import com.example.data.model.CustomExercise
import com.example.data.model.CustomFood
import com.example.data.model.DailyActivityLog
import com.example.data.model.FitnessGoal
import com.example.data.model.NutritionLog
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutSession
import com.example.data.model.WorkoutTemplate
import com.example.domain.FitnessCalculations
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class EliteFitRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun <T> Flow<T>.logAndRethrow(uid: String, operationType: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, operationType, path)
            }
            throw error
        }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.GET, path)
        )
    }

    fun observeWorkouts(userId: String): Flow<List<WorkoutSession>> = flow {
        val path = "users/$userId/workouts"
        emitAll(
            db.collection("users").document(userId).collection("workouts")
                .orderBy("performedAtMs", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WorkoutSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeWorkoutTemplates(userId: String): Flow<List<WorkoutTemplate>> = flow {
        val path = "users/$userId/workoutTemplates"
        emitAll(
            db.collection("users").document(userId).collection("workoutTemplates")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(WorkoutTemplate::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeCustomExercises(userId: String): Flow<List<CustomExercise>> = flow {
        val path = "users/$userId/customExercises"
        emitAll(
            db.collection("users").document(userId).collection("customExercises")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CustomExercise::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeMeasurements(userId: String): Flow<List<BodyMeasurement>> = flow {
        val path = "users/$userId/measurements"
        emitAll(
            db.collection("users").document(userId).collection("measurements")
                .orderBy("recordedAtMs", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(BodyMeasurement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeNutritionLogs(userId: String): Flow<List<NutritionLog>> = flow {
        val path = "users/$userId/nutritionLogs"
        emitAll(
            db.collection("users").document(userId).collection("nutritionLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(NutritionLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeCustomFoods(userId: String): Flow<List<CustomFood>> = flow {
        val path = "users/$userId/customFoods"
        emitAll(
            db.collection("users").document(userId).collection("customFoods")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(CustomFood::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeDailyActivityLogs(userId: String): Flow<List<DailyActivityLog>> = flow {
        val path = "users/$userId/waterLogs"
        emitAll(
            db.collection("users").document(userId).collection("waterLogs")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DailyActivityLog::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    fun observeGoals(userId: String): Flow<List<FitnessGoal>> = flow {
        val path = "users/$userId/goals"
        emitAll(
            db.collection("users").document(userId).collection("goals")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(FitnessGoal::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .logAndRethrow(userId, OperationType.LIST, path)
        )
    }

    suspend fun ensureDefaultProfileIfNeeded(displayName: String?, photoUrl: String?): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("users").document(uid)
        return try {
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val defaultProfile = UserProfile(
                    userId = uid,
                    fullName = displayName?.takeIf { it.isNotBlank() } ?: "Elite Athlete",
                    photoUri = photoUrl.orEmpty()
                )
                docRef.set(defaultProfile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun saveProfile(profile: UserProfile): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(profile.toUpdateMap()).await()
            } else {
                docRef.set(profile.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(fields: Map<String, Any>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val payload = fields.toMutableMap().apply {
                put("updatedAt", FieldValue.serverTimestamp())
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveWorkoutSession(
        title: String,
        muscleGroups: List<String>,
        exercises: List<WorkoutExerciseEntry>,
        durationSeconds: Long,
        caloriesBurned: Long,
        totalVolumeKg: Double,
        totalSets: Long,
        notes: String,
        performedAtMs: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document()
            docPath = docRef.path
            val payload = WorkoutSession.createPayload(
                uid = uid,
                title = title,
                muscleGroups = muscleGroups,
                exercises = exercises,
                durationSeconds = durationSeconds,
                caloriesBurned = caloriesBurned,
                totalVolumeKg = totalVolumeKg,
                totalSets = totalSets,
                notes = notes,
                performedAtMs = performedAtMs
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateWorkoutSession(
        workoutId: String,
        title: String,
        muscleGroups: List<String>,
        exercises: List<WorkoutExerciseEntry>,
        durationSeconds: Long,
        caloriesBurned: Long,
        totalVolumeKg: Double,
        totalSets: Long,
        notes: String,
        performedAtMs: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            require(workoutId.isNotBlank()) { "Workout ID must not be blank" }
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            docPath = docRef.path
            val payload = WorkoutSession.updatePayload(
                title = title,
                muscleGroups = muscleGroups,
                exercises = exercises,
                durationSeconds = durationSeconds,
                caloriesBurned = caloriesBurned,
                totalVolumeKg = totalVolumeKg,
                totalSets = totalSets,
                notes = notes,
                performedAtMs = performedAtMs
            )
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkoutSession(workoutId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workouts/$workoutId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workouts").document(workoutId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveWorkoutTemplate(
        name: String,
        muscleGroup: String,
        scheduledDay: String,
        exercises: List<WorkoutExerciseEntry>,
        estimatedMinutes: Long
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workoutTemplates"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workoutTemplates").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "name" to name.trim().ifBlank { "Custom Routine" }.take(100),
                "muscleGroup" to muscleGroup.take(40),
                "exercises" to exercises.take(40).map { it.toMap() },
                "estimatedMinutes" to estimatedMinutes.coerceIn(5L, 300L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (scheduledDay.isNotBlank()) payload["scheduledDay"] = scheduledDay.take(20)
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkoutTemplate(templateId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/workoutTemplates/$templateId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("workoutTemplates").document(templateId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomExercise(
        name: String,
        targetMuscle: String,
        secondaryMuscles: String,
        equipment: String,
        difficulty: String,
        instructions: String,
        recommendedSets: Long,
        recommendedReps: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customExercises"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("customExercises").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to name.trim().take(100),
                "targetMuscle" to targetMuscle.take(40),
                "secondaryMuscles" to secondaryMuscles.trim().take(120),
                "equipment" to equipment.trim().ifBlank { "Bodyweight" }.take(60),
                "difficulty" to difficulty,
                "instructions" to instructions.trim().take(1000),
                "recommendedSets" to recommendedSets.coerceIn(1L, 20L),
                "recommendedReps" to recommendedReps.trim().ifBlank { "8-12" }.take(30),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addMeasurement(
        weightKg: Double,
        bodyFatPercent: Double?,
        chestCm: Double?,
        waistCm: Double?,
        armsCm: Double?,
        thighCm: Double?,
        shoulderCm: Double?,
        photoUri: String?,
        photoType: String?,
        note: String,
        recordedAtMs: Long = System.currentTimeMillis()
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/measurements"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("measurements").document()
            docPath = docRef.path
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "weightKg" to weightKg.coerceIn(25.0, 350.0),
                "recordedAtMs" to recordedAtMs.coerceAtLeast(1L),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            bodyFatPercent?.let { payload["bodyFatPercent"] = it.coerceIn(2.0, 75.0) }
            chestCm?.let { payload["chestCm"] = it.coerceIn(40.0, 250.0) }
            waistCm?.let { payload["waistCm"] = it.coerceIn(35.0, 250.0) }
            armsCm?.let { payload["armsCm"] = it.coerceIn(15.0, 100.0) }
            thighCm?.let { payload["thighCm"] = it.coerceIn(25.0, 150.0) }
            shoulderCm?.let { payload["shoulderCm"] = it.coerceIn(60.0, 250.0) }
            if (!photoUri.isNullOrBlank()) payload["photoUri"] = photoUri.take(500)
            if (!photoType.isNullOrBlank()) payload["photoType"] = photoType
            if (note.isNotBlank()) payload["note"] = note.trim().take(300)

            docRef.set(payload).await()
            // Sync latest weight on user profile too
            db.collection("users").document(uid)
                .update(mapOf("currentWeightKg" to weightKg.coerceIn(25.0, 350.0), "updatedAt" to FieldValue.serverTimestamp()))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMeasurement(measurementId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/measurements/$measurementId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("measurements").document(measurementId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun logNutritionEntry(
        dateKey: String,
        mealType: String,
        foodName: String,
        servings: Double,
        calories: Long,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/nutritionLogs"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("nutritionLogs").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "dateKey" to dateKey.take(10),
                "mealType" to mealType,
                "foodName" to foodName.trim().take(100),
                "servings" to servings.coerceIn(0.1, 50.0),
                "calories" to calories.coerceIn(0L, 10000L),
                "proteinG" to proteinG.coerceIn(0.0, 500.0),
                "carbsG" to carbsG.coerceIn(0.0, 1000.0),
                "fatG" to fatG.coerceIn(0.0, 500.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteNutritionLog(logId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/nutritionLogs/$logId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("nutritionLogs").document(logId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addCustomFood(
        name: String,
        servingLabel: String,
        calories: Long,
        proteinG: Double,
        carbsG: Double,
        fatG: Double
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/customFoods"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("customFoods").document()
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "name" to name.trim().take(100),
                "servingLabel" to servingLabel.trim().ifBlank { "1 serving" }.take(60),
                "calories" to calories.coerceIn(0L, 5000L),
                "proteinG" to proteinG.coerceIn(0.0, 300.0),
                "carbsG" to carbsG.coerceIn(0.0, 500.0),
                "fatG" to fatG.coerceIn(0.0, 300.0),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun upsertDailyActivity(dateKey: String, amountMl: Long, steps: Long): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/waterLogs/$dateKey"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("waterLogs").document(dateKey)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            val clampedWater = amountMl.coerceIn(0L, 20000L)
            val clampedSteps = steps.coerceIn(0L, 100000L)
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "amountMl" to clampedWater,
                        "steps" to clampedSteps,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "amountMl" to clampedWater,
                        "steps" to clampedSteps,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveGoal(
        title: String,
        category: String,
        targetValue: Double,
        currentValue: Double,
        unit: String
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("goals").document()
            docPath = docRef.path
            val clampedTarget = targetValue.coerceIn(0.1, 100000.0)
            val clampedCurrent = currentValue.coerceIn(0.0, 100000.0)
            val payload = mapOf(
                "userId" to uid,
                "title" to title.trim().take(100),
                "category" to category,
                "targetValue" to clampedTarget,
                "currentValue" to clampedCurrent,
                "unit" to unit.trim().ifBlank { "units" }.take(30),
                "completed" to (clampedCurrent >= clampedTarget),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateGoalProgress(goalId: String, currentValue: Double, targetValue: Double): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path
            val clampedCurrent = currentValue.coerceIn(0.0, 100000.0)
            docRef.update(
                mapOf(
                    "currentValue" to clampedCurrent,
                    "completed" to (clampedCurrent >= targetValue),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteGoal(goalId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/goals/$goalId"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid).collection("goals").document(goalId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun exportBackupJson(
        profile: UserProfile?,
        workouts: List<WorkoutSession>,
        measurements: List<BodyMeasurement>,
        nutritionLogs: List<NutritionLog>,
        goals: List<FitnessGoal>
    ): String {
        val root = JSONObject().apply {
            put("app", "Elite Fit")
            put("exportedAt", FitnessCalculations.todayDateKey())
            put("profile", JSONObject().apply {
                put("fullName", profile?.fullName ?: "Elite Athlete")
                put("age", profile?.age ?: 26)
                put("heightCm", profile?.heightCm ?: 175.0)
                put("currentWeightKg", profile?.currentWeightKg ?: 75.0)
                put("targetWeightKg", profile?.targetWeightKg ?: 72.0)
                put("fitnessObjective", profile?.fitnessObjective ?: "Build Muscle")
                put("dailyCalorieTarget", profile?.dailyCalorieTarget ?: 2400)
            })
            put("workouts", JSONArray(workouts.map { w ->
                JSONObject().apply {
                    put("title", w.title)
                    put("durationSeconds", w.durationSeconds)
                    put("caloriesBurned", w.caloriesBurned)
                    put("totalVolumeKg", w.totalVolumeKg)
                    put("totalSets", w.totalSets)
                    put("performedAtMs", w.performedAtMs)
                }
            }))
            put("measurements", JSONArray(measurements.map { m ->
                JSONObject().apply {
                    put("weightKg", m.weightKg)
                    put("recordedAtMs", m.recordedAtMs)
                    m.bodyFatPercent?.let { put("bodyFatPercent", it) }
                    m.waistCm?.let { put("waistCm", it) }
                }
            }))
            put("nutritionCount", nutritionLogs.size)
            put("goalsCount", goals.size)
        }
        return root.toString(2)
    }

    suspend fun restoreFromBackupJson(jsonText: String): Result<Int> {
        return try {
            val root = JSONObject(jsonText)
            var restoredCount = 0
            root.optJSONObject("profile")?.let { p ->
                updateProfileFields(
                    mapOf(
                        "fullName" to p.optString("fullName", "Elite Athlete").take(80),
                        "age" to p.optLong("age", 26L).coerceIn(10L, 120L),
                        "heightCm" to p.optDouble("heightCm", 175.0).coerceIn(80.0, 260.0),
                        "currentWeightKg" to p.optDouble("currentWeightKg", 75.0).coerceIn(25.0, 350.0),
                        "targetWeightKg" to p.optDouble("targetWeightKg", 72.0).coerceIn(25.0, 350.0),
                        "fitnessObjective" to p.optString("fitnessObjective", "Build Muscle").take(60),
                        "dailyCalorieTarget" to p.optLong("dailyCalorieTarget", 2400L).coerceIn(800L, 8000L)
                    )
                )
                restoredCount++
            }
            val workoutsArr = root.optJSONArray("workouts")
            if (workoutsArr != null) {
                for (i in 0 until workoutsArr.length().coerceAtMost(50)) {
                    val w = workoutsArr.getJSONObject(i)
                    saveWorkoutSession(
                        title = w.optString("title", "Restored Workout"),
                        muscleGroups = listOf("Full Body"),
                        exercises = emptyList(),
                        durationSeconds = w.optLong("durationSeconds", 1800L),
                        caloriesBurned = w.optLong("caloriesBurned", 250L),
                        totalVolumeKg = w.optDouble("totalVolumeKg", 0.0),
                        totalSets = w.optLong("totalSets", 0L),
                        notes = "Restored from backup",
                        performedAtMs = w.optLong("performedAtMs", System.currentTimeMillis())
                    )
                    restoredCount++
                }
            }
            Result.success(restoredCount)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resetAllUserData(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val userRef = db.collection("users").document(uid)
            docPath = userRef.path
            val subcollections = listOf(
                "workouts", "workoutTemplates", "customExercises",
                "measurements", "nutritionLogs", "customFoods", "waterLogs", "goals"
            )
            for (sub in subcollections) {
                val docs = userRef.collection(sub).get().await()
                for (doc in docs.documents) {
                    doc.reference.delete().await()
                }
            }
            val resetProfile = UserProfile(
                userId = uid,
                fullName = auth.currentUser?.displayName ?: "Elite Athlete"
            )
            userRef.update(resetProfile.toUpdateMap()).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
