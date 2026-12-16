package com.example

import com.example.data.model.ExerciseSetEntry
import com.example.data.model.WorkoutExerciseEntry
import com.example.data.model.WorkoutSession
import com.example.domain.FitnessCalculations
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FitnessCalculationsTest {

    @Test
    fun bmiCalculationAndCategoryAreAccurate() {
        val bmi = FitnessCalculations.calculateBmi(weightKg = 75.0, heightCm = 175.0)
        assertEquals(24.49, bmi, 0.05)
        assertEquals("Optimal", FitnessCalculations.bmiCategory(bmi))
    }

    @Test
    fun unitConversionRoundTripIsConsistent() {
        val lbs = FitnessCalculations.convertWeightToDisplay(100.0, "LBS")
        assertEquals(220.46, lbs, 0.1)
        val backToKg = FitnessCalculations.convertWeightToKg(lbs, "LBS")
        assertEquals(100.0, backToKg, 0.01)
    }

    @Test
    fun workoutMetricsAndPersonalRecordsExtractProperly() {
        val session = WorkoutSession(
            id = "s1",
            title = "Chest Day",
            exercises = listOf(
                WorkoutExerciseEntry(
                    exerciseId = "bench",
                    exerciseName = "Barbell Bench Press",
                    muscleGroup = "Chest",
                    sets = listOf(
                        ExerciseSetEntry(1, reps = 10, weightKg = 80.0, completed = true),
                        ExerciseSetEntry(2, reps = 5, weightKg = 100.0, completed = true)
                    )
                ).toMap()
            ),
            performedAtMs = System.currentTimeMillis()
        )
        val (vol, sets) = FitnessCalculations.calculateMetricsForExercises(session.parsedExercises())
        assertEquals(1300.0, vol, 0.01)
        assertEquals(2L, sets)

        val prs = FitnessCalculations.extractPersonalRecords(listOf(session))
        assertEquals(1, prs.size)
        assertEquals(100.0, prs.first().maxWeightKg, 0.01)
        assertTrue(prs.first().estimatedOneRepMaxKg > 115.0)
    }

    @Test
    fun streakCalculationCountsConsecutiveDays() {
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L
        val sessions = listOf(
            WorkoutSession(id = "1", performedAtMs = now),
            WorkoutSession(id = "2", performedAtMs = now - dayMs),
            WorkoutSession(id = "3", performedAtMs = now - 2 * dayMs)
        )
        assertEquals(3, FitnessCalculations.calculateStreakDays(sessions, now))
    }
}
