package com.example.domain

import com.example.data.model.BodyMeasurement
import com.example.data.model.FitnessGoal
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutSession
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

data class PersonalRecord(
    val exerciseName: String,
    val muscleGroup: String,
    val maxWeightKg: Double,
    val repsAtMax: Long,
    val estimatedOneRepMaxKg: Double,
    val achievedAtMs: Long
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val subtitle: String,
    val unlocked: Boolean,
    val progressLabel: String
)

data class DayStat(
    val label: String,
    val dateKey: String,
    val workoutsCount: Int,
    val caloriesBurned: Int,
    val durationMinutes: Int,
    val volumeKg: Double
)

object FitnessCalculations {
    private val dateKeyFormatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun todayDateKey(nowMs: Long = System.currentTimeMillis()): String =
        dateKeyFormatter.format(Date(nowMs))

    fun dateKeyFor(epochMs: Long): String =
        dateKeyFormatter.format(Date(epochMs))

    fun dayOfWeekShort(nowMs: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Mon"
            Calendar.TUESDAY -> "Tue"
            Calendar.WEDNESDAY -> "Wed"
            Calendar.THURSDAY -> "Thu"
            Calendar.FRIDAY -> "Fri"
            Calendar.SATURDAY -> "Sat"
            else -> "Sun"
        }
    }

    fun calculateBmi(weightKg: Double, heightCm: Double): Double {
        if (heightCm <= 0.0) return 0.0
        val heightM = heightCm / 100.0
        return (weightKg / (heightM * heightM)).coerceIn(5.0, 90.0)
    }

    fun bmiCategory(bmi: Double): String = when {
        bmi <= 0.0 -> "Not Set"
        bmi < 18.5 -> "Underweight"
        bmi < 25.0 -> "Optimal"
        bmi < 30.0 -> "Overweight"
        else -> "Obese"
    }

    fun formatWeight(weightKg: Double, weightUnit: String, decimals: Int = 1): String {
        val value = if (weightUnit == "LBS") weightKg * 2.20462262 else weightKg
        val unitLabel = if (weightUnit == "LBS") "lbs" else "kg"
        return String.format(Locale.US, "%.${decimals}f %s", value, unitLabel)
    }

    fun convertWeightToDisplay(weightKg: Double, weightUnit: String): Double =
        if (weightUnit == "LBS") weightKg * 2.20462262 else weightKg

    fun convertWeightToKg(displayValue: Double, weightUnit: String): Double =
        if (weightUnit == "LBS") displayValue / 2.20462262 else displayValue

    fun formatHeight(heightCm: Double, heightUnit: String): String {
        if (heightUnit == "FT_IN") {
            val totalInches = (heightCm / 2.54).roundToInt()
            val feet = totalInches / 12
            val inches = totalInches % 12
            return "${feet}'${inches}\""
        }
        return "${heightCm.roundToInt()} cm"
    }

    fun estimateWorkoutCalories(
        durationSeconds: Long,
        weightKg: Double,
        totalVolumeKg: Double,
        isCardio: Boolean
    ): Long {
        val hours = (durationSeconds / 3600.0).coerceAtLeast(0.05)
        val met = if (isCardio) 8.5 else 5.8
        val baseCalories = met * weightKg.coerceIn(40.0, 200.0) * hours
        val volumeBonus = (totalVolumeKg / 250.0).coerceAtMost(280.0)
        return (baseCalories + volumeBonus).roundToInt().toLong().coerceAtLeast(15L)
    }

    fun calculateMetricsForExercises(exercises: List<WorkoutExerciseEntry>): Pair<Double, Long> {
        var volumeKg = 0.0
        var totalSets = 0L
        exercises.forEach { ex ->
            ex.sets.forEach { set ->
                if (set.completed || set.reps > 0) {
                    totalSets += 1
                    volumeKg += (set.weightKg * set.reps).coerceAtLeast(0.0)
                }
            }
        }
        return volumeKg to totalSets
    }

    fun calculateStreakDays(workouts: List<WorkoutSession>, nowMs: Long = System.currentTimeMillis()): Int {
        if (workouts.isEmpty()) return 0
        val workoutDays = workouts.map { dateKeyFor(it.performedAtMs) }.toSet()
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val todayKey = dateKeyFormatter.format(cal.time)
        if (!workoutDays.contains(todayKey)) {
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        var streak = 0
        while (workoutDays.contains(dateKeyFormatter.format(cal.time))) {
            streak += 1
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun calculateGoalCompletionPercentage(
        goals: List<FitnessGoal>,
        profile: UserProfile?,
        latestMeasurement: BodyMeasurement?
    ): Int {
        if (goals.isNotEmpty()) {
            val avg = goals.map { goal ->
                if (goal.completed) 1.0
                else if (goal.targetValue <= 0.0) 0.0
                else (goal.currentValue / goal.targetValue).coerceIn(0.0, 1.0)
            }.average()
            return (avg * 100).roundToInt().coerceIn(0, 100)
        }
        if (profile != null) {
            val current = latestMeasurement?.weightKg ?: profile.currentWeightKg
            val target = profile.targetWeightKg
            val diff = kotlin.math.abs(current - target)
            return ((1.0 - (diff / 25.0)).coerceIn(0.0, 1.0) * 100).roundToInt()
        }
        return 0
    }

    fun extractPersonalRecords(workouts: List<WorkoutSession>): List<PersonalRecord> {
        val bestByExercise = mutableMapOf<String, PersonalRecord>()
        workouts.forEach { session ->
            session.parsedExercises().forEach { entry ->
                entry.sets.forEach { set ->
                    if (set.weightKg > 0.0 && set.reps > 0L) {
                        val e1rm = set.weightKg * (1.0 + set.reps / 30.0)
                        val key = entry.exerciseName.trim().lowercase(Locale.US)
                        val existing = bestByExercise[key]
                        if (existing == null || set.weightKg > existing.maxWeightKg ||
                            (set.weightKg == existing.maxWeightKg && e1rm > existing.estimatedOneRepMaxKg)
                        ) {
                            bestByExercise[key] = PersonalRecord(
                                exerciseName = entry.exerciseName,
                                muscleGroup = entry.muscleGroup,
                                maxWeightKg = set.weightKg,
                                repsAtMax = set.reps,
                                estimatedOneRepMaxKg = e1rm,
                                achievedAtMs = session.performedAtMs
                            )
                        }
                    }
                }
            }
        }
        return bestByExercise.values.sortedByDescending { it.maxWeightKg }
    }

    fun last7DaysStats(workouts: List<WorkoutSession>, nowMs: Long = System.currentTimeMillis()): List<DayStat> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            add(Calendar.DAY_OF_YEAR, -6)
        }
        val dayLabelFmt = SimpleDateFormat("EEE", Locale.US)
        val byDate = workouts.groupBy { dateKeyFor(it.performedAtMs) }
        return (0 until 7).map {
            val key = dateKeyFormatter.format(cal.time)
            val label = dayLabelFmt.format(cal.time)
            val daySessions = byDate[key].orEmpty()
            val stat = DayStat(
                label = label,
                dateKey = key,
                workoutsCount = daySessions.size,
                caloriesBurned = daySessions.sumOf { s -> s.caloriesBurned.toInt() },
                durationMinutes = (daySessions.sumOf { s -> s.durationSeconds } / 60L).toInt(),
                volumeKg = daySessions.sumOf { s -> s.totalVolumeKg }
            )
            cal.add(Calendar.DAY_OF_YEAR, 1)
            stat
        }
    }

    fun last4WeeksStats(workouts: List<WorkoutSession>, nowMs: Long = System.currentTimeMillis()): List<DayStat> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMs
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        val weekMs = 7L * 24L * 3600L * 1000L
        val endMs = cal.timeInMillis
        return (3 downTo 0).map { weeksAgo ->
            val windowEnd = endMs - weeksAgo * weekMs
            val windowStart = windowEnd - weekMs
            val inWeek = workouts.filter { it.performedAtMs in windowStart..windowEnd }
            DayStat(
                label = if (weeksAgo == 0) "This Wk" else "-${weeksAgo}w",
                dateKey = "W-$weeksAgo",
                workoutsCount = inWeek.size,
                caloriesBurned = inWeek.sumOf { it.caloriesBurned.toInt() },
                durationMinutes = (inWeek.sumOf { it.durationSeconds } / 60L).toInt(),
                volumeKg = inWeek.sumOf { it.totalVolumeKg }
            )
        }
    }

    fun buildAchievements(
        workouts: List<WorkoutSession>,
        measurements: List<BodyMeasurement>,
        streakDays: Int,
        todayWaterMl: Long
    ): List<AchievementBadge> {
        val totalWorkouts = workouts.size
        val totalVolume = workouts.sumOf { it.totalVolumeKg }
        return listOf(
            AchievementBadge(
                id = "first_session",
                title = "First Blood",
                subtitle = "Complete your very first workout",
                unlocked = totalWorkouts >= 1,
                progressLabel = "${totalWorkouts.coerceAtMost(1)}/1"
            ),
            AchievementBadge(
                id = "ten_club",
                title = "Iron Consistency",
                subtitle = "Complete 10 logged sessions",
                unlocked = totalWorkouts >= 10,
                progressLabel = "${totalWorkouts.coerceAtMost(10)}/10"
            ),
            AchievementBadge(
                id = "thirty_elite",
                title = "Elite 30 Club",
                subtitle = "Complete 30 workouts",
                unlocked = totalWorkouts >= 30,
                progressLabel = "${totalWorkouts.coerceAtMost(30)}/30"
            ),
            AchievementBadge(
                id = "streak_7",
                title = "Unstoppable Week",
                subtitle = "Achieve a 7-day active streak",
                unlocked = streakDays >= 7,
                progressLabel = "${streakDays.coerceAtMost(7)}/7d"
            ),
            AchievementBadge(
                id = "volume_10k",
                title = "10-Ton Titan",
                subtitle = "Lift 10,000 kg cumulative volume",
                unlocked = totalVolume >= 10000.0,
                progressLabel = "${totalVolume.toInt().coerceAtMost(10000)}/10k"
            ),
            AchievementBadge(
                id = "tracker_pro",
                title = "Body Sculptor",
                subtitle = "Log 3+ body measurements",
                unlocked = measurements.size >= 3,
                progressLabel = "${measurements.size.coerceAtMost(3)}/3"
            ),
            AchievementBadge(
                id = "hydration_hero",
                title = "Hydration Pro",
                subtitle = "Reach 2,500 ml water in a day",
                unlocked = todayWaterMl >= 2500L,
                progressLabel = "${todayWaterMl.coerceAtMost(2500)}/2500ml"
            )
        )
    }

    fun formatDurationClock(totalSeconds: Long): String {
        val hrs = totalSeconds / 3600L
        val mins = (totalSeconds % 3600L) / 60L
        val secs = totalSeconds % 60L
        return if (hrs > 0) {
            String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
        } else {
            String.format(Locale.US, "%02d:%02d", mins, secs)
        }
    }
}
