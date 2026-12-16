package com.example.data.catalog

import com.example.data.model.ExerciseSetEntry
import com.example.data.model.WorkoutExerciseEntry

data class PlanDay(
    val dayLabel: String,
    val focusTitle: String,
    val muscleGroup: String,
    val exerciseIds: List<String>,
    val estimatedMinutes: Int
)

data class WorkoutPlanInfo(
    val id: String,
    val title: String,
    val category: String,
    val level: String,
    val environment: String,
    val daysPerWeek: Int,
    val summary: String,
    val days: List<PlanDay>
)

object WorkoutPlanCatalog {
    val plans: List<WorkoutPlanInfo> = listOf(
        WorkoutPlanInfo(
            id = "beginner_foundation",
            title = "Beginner Foundation",
            category = "Beginner",
            level = "Beginner",
            environment = "Gym",
            daysPerWeek = 3,
            summary = "Full-body compound strength and machine fundamentals 3 days a week.",
            days = listOf(
                PlanDay("Day 1", "Full Body Strength A", "Full Body", listOf("barbell_back_squat", "push_ups", "lat_pulldown", "forearm_plank"), 45),
                PlanDay("Day 2", "Full Body Strength B", "Full Body", listOf("romanian_deadlift", "incline_dumbbell_press", "dumbbell_lateral_raise", "barbell_bicep_curl"), 45),
                PlanDay("Day 3", "Full Body Conditioning", "Full Body", listOf("leg_press", "cable_chest_fly", "tricep_rope_pushdown", "rowing_ergometer"), 45)
            )
        ),
        WorkoutPlanInfo(
            id = "intermediate_ppl",
            title = "Intermediate Push / Pull / Legs",
            category = "Intermediate",
            level = "Intermediate",
            environment = "Gym",
            daysPerWeek = 4,
            summary = "Balanced hypertrophy split maximizing weekly volume and recovery.",
            days = listOf(
                PlanDay("Day 1", "Push — Chest, Shoulders, Triceps", "Chest", listOf("barbell_bench_press", "incline_dumbbell_press", "dumbbell_lateral_raise", "tricep_rope_pushdown"), 55),
                PlanDay("Day 2", "Pull — Back, Rear Delts, Biceps", "Back", listOf("barbell_bent_row", "lat_pulldown", "face_pulls", "incline_dumbbell_curl"), 55),
                PlanDay("Day 3", "Legs & Core", "Legs", listOf("barbell_back_squat", "romanian_deadlift", "bulgarian_split_squat", "hanging_leg_raise"), 60),
                PlanDay("Day 4", "Upper Power & Arms", "Shoulders", listOf("overhead_barbell_press", "pull_ups", "ez_bar_skull_crushers", "hammer_curls"), 50)
            )
        ),
        WorkoutPlanInfo(
            id = "advanced_athlete",
            title = "Advanced Hypertrophy & Power",
            category = "Advanced",
            level = "Advanced",
            environment = "Gym",
            daysPerWeek = 5,
            summary = "High-intensity 5-day specialization split for experienced lifters.",
            days = listOf(
                PlanDay("Day 1", "Heavy Chest & Triceps", "Chest", listOf("barbell_bench_press", "incline_dumbbell_press", "cable_chest_fly", "parallel_bar_dips", "ez_bar_skull_crushers"), 65),
                PlanDay("Day 2", "Heavy Back & Biceps", "Back", listOf("barbell_deadlift", "pull_ups", "barbell_bent_row", "barbell_bicep_curl", "hammer_curls"), 65),
                PlanDay("Day 3", "Quad & Posterior Chain", "Legs", listOf("barbell_back_squat", "romanian_deadlift", "leg_press", "standing_calf_raise"), 65),
                PlanDay("Day 4", "Delts & Core Sculpt", "Shoulders", listOf("overhead_barbell_press", "dumbbell_lateral_raise", "face_pulls", "cable_crunch", "hanging_leg_raise"), 55),
                PlanDay("Day 5", "Metabolic Conditioning", "Full Body", listOf("kettlebell_swings", "dumbbell_thrusters", "hiit_sprint_intervals"), 45)
            )
        ),
        WorkoutPlanInfo(
            id = "muscle_building",
            title = "Elite Muscle Building",
            category = "Muscle Building",
            level = "Intermediate",
            environment = "Gym",
            daysPerWeek = 4,
            summary = "Progressive overload hypertrophy program focused on lean mass gain.",
            days = listOf(
                PlanDay("Day 1", "Upper Chest & Back", "Chest", listOf("incline_dumbbell_press", "barbell_bent_row", "cable_chest_fly", "lat_pulldown", "dumbbell_lateral_raise"), 60),
                PlanDay("Day 2", "Lower Body Mass", "Legs", listOf("barbell_back_squat", "romanian_deadlift", "leg_press", "standing_calf_raise"), 60),
                PlanDay("Day 3", "Arms & Shoulders Pump", "Biceps", listOf("overhead_barbell_press", "incline_dumbbell_curl", "ez_bar_skull_crushers", "hammer_curls", "tricep_rope_pushdown"), 50),
                PlanDay("Day 4", "Posterior & Core", "Back", listOf("barbell_deadlift", "pull_ups", "bulgarian_split_squat", "cable_crunch"), 55)
            )
        ),
        WorkoutPlanInfo(
            id = "fat_loss",
            title = "Shred & Fat Loss Protocol",
            category = "Fat Loss",
            level = "Intermediate",
            environment = "Gym / Hybrid",
            daysPerWeek = 4,
            summary = "High-output resistance circuits paired with HIIT finishers to Torch calories.",
            days = listOf(
                PlanDay("Day 1", "Upper Metabolic Circuit", "Full Body", listOf("incline_dumbbell_press", "lat_pulldown", "dumbbell_thrusters", "jump_rope_conditioning"), 45),
                PlanDay("Day 2", "Lower & Core Burn", "Legs", listOf("bulgarian_split_squat", "kettlebell_swings", "hanging_leg_raise", "hiit_sprint_intervals"), 45),
                PlanDay("Day 3", "Push-Pull Conditioning", "Full Body", listOf("push_ups", "pull_ups", "burpee_conditioning", "rowing_ergometer"), 40),
                PlanDay("Day 4", "Total Body Shred", "Cardio", listOf("kettlebell_swings", "forearm_plank", "hiit_sprint_intervals", "jump_rope_conditioning"), 40)
            )
        ),
        WorkoutPlanInfo(
            id = "strength_training",
            title = "Pure Strength 5x5",
            category = "Strength Training",
            level = "Intermediate",
            environment = "Gym",
            daysPerWeek = 3,
            summary = "Barbell-centered maximal strength cycle targeting Squat, Bench, Deadlift & OHP.",
            days = listOf(
                PlanDay("Day 1", "Squat & Bench Focus", "Legs", listOf("barbell_back_squat", "barbell_bench_press", "barbell_bent_row"), 60),
                PlanDay("Day 2", "Deadlift & Overhead Press", "Back", listOf("barbell_deadlift", "overhead_barbell_press", "pull_ups"), 60),
                PlanDay("Day 3", "Heavy Compound Volume", "Full Body", listOf("barbell_back_squat", "barbell_bench_press", "romanian_deadlift", "face_pulls"), 60)
            )
        ),
        WorkoutPlanInfo(
            id = "home_workout",
            title = "Home Dumbbell & Bodyweight",
            category = "Home Workout",
            level = "Beginner",
            environment = "Home",
            daysPerWeek = 4,
            summary = "Zero-machine home transformation plan using bodyweight and dumbbells.",
            days = listOf(
                PlanDay("Day 1", "Home Upper Push & Core", "Chest", listOf("push_ups", "dumbbell_lateral_raise", "forearm_plank", "burpee_conditioning"), 35),
                PlanDay("Day 2", "Home Legs & Glutes", "Legs", listOf("bulgarian_split_squat", "romanian_deadlift", "kettlebell_swings"), 35),
                PlanDay("Day 3", "Home Arms & Conditioning", "Biceps", listOf("hammer_curls", "dumbbell_thrusters", "jump_rope_conditioning"), 35),
                PlanDay("Day 4", "Full Body Home Sweat", "Full Body", listOf("push_ups", "bulgarian_split_squat", "burpee_conditioning", "forearm_plank"), 35)
            )
        ),
        WorkoutPlanInfo(
            id = "gym_complete",
            title = "Executive Gym Split",
            category = "Gym Workout",
            level = "Intermediate",
            environment = "Gym",
            daysPerWeek = 4,
            summary = "Structured commercial gym routine optimizing machines, cables, and free weights.",
            days = listOf(
                PlanDay("Day 1", "Chest & Arms", "Chest", listOf("barbell_bench_press", "cable_chest_fly", "barbell_bicep_curl", "tricep_rope_pushdown"), 55),
                PlanDay("Day 2", "Back & Shoulders", "Back", listOf("lat_pulldown", "barbell_bent_row", "dumbbell_lateral_raise", "face_pulls"), 55),
                PlanDay("Day 3", "Legs & Abs", "Legs", listOf("leg_press", "romanian_deadlift", "standing_calf_raise", "cable_crunch"), 50),
                PlanDay("Day 4", "Athletic Conditioning", "Cardio", listOf("rowing_ergometer", "kettlebell_swings", "hiit_sprint_intervals"), 40)
            )
        )
    )

    fun buildSessionExercisesForPlanDay(
        day: PlanDay,
        allExercises: List<ExerciseInfo>
    ): List<WorkoutExerciseEntry> {
        val byId = allExercises.associateBy { it.id }
        return day.exerciseIds.mapNotNull { id ->
            byId[id]?.let { info ->
                val defaultReps = info.recommendedReps.substringBefore("-").filter { it.isDigit() }.toLongOrNull() ?: 10L
                val defaultWeight = if (info.equipment.contains("Bodyweight", ignoreCase = true)) 0.0 else 20.0
                WorkoutExerciseEntry(
                    exerciseId = info.id,
                    exerciseName = info.name,
                    muscleGroup = info.targetMuscle,
                    restSeconds = info.defaultRestSeconds.toLong(),
                    sets = (1..info.recommendedSets).map { idx ->
                        ExerciseSetEntry(
                            setNumber = idx.toLong(),
                            reps = defaultReps,
                            weightKg = defaultWeight,
                            completed = false
                        )
                    }
                )
            }
        }
    }
}
