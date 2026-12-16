package com.example.data.catalog

import com.example.data.model.CustomExercise

data class ExerciseInfo(
    val id: String,
    val name: String,
    val targetMuscle: String,
    val secondaryMuscles: String,
    val equipment: String,
    val difficulty: String,
    val instructions: List<String>,
    val recommendedSets: Int,
    val recommendedReps: String,
    val defaultRestSeconds: Int = 90,
    val isCustom: Boolean = false
)

object ExerciseCatalog {
    val categories = listOf(
        "All", "Chest", "Back", "Shoulders", "Biceps", "Triceps", "Legs", "Abs", "Cardio", "Full Body"
    )

    val builtInExercises: List<ExerciseInfo> = listOf(
        // Chest
        ExerciseInfo(
            id = "barbell_bench_press",
            name = "Barbell Bench Press",
            targetMuscle = "Chest",
            secondaryMuscles = "Triceps, Anterior Deltoid",
            equipment = "Barbell & Bench",
            difficulty = "Intermediate",
            instructions = listOf(
                "Lie flat on the bench with feet planted firmly on the floor.",
                "Grip the barbell slightly wider than shoulder-width and retract your shoulder blades.",
                "Lower the bar under control to your mid-chest with elbows tucked at ~45 degrees.",
                "Drive through your feet and press the bar powerfully back to full lockout."
            ),
            recommendedSets = 4,
            recommendedReps = "6-10"
        ),
        ExerciseInfo(
            id = "incline_dumbbell_press",
            name = "Incline Dumbbell Press",
            targetMuscle = "Chest",
            secondaryMuscles = "Upper Chest, Anterior Deltoid, Triceps",
            equipment = "Dumbbells & Incline Bench",
            difficulty = "Intermediate",
            instructions = listOf(
                "Set the bench to a 30-degree incline and hold dumbbells at shoulder level.",
                "Keep your chest lifted and shoulder blades squeezed together.",
                "Press both dumbbells upward until arms are extended without clanking weights.",
                "Lower slowly for 2-3 seconds to maximize upper-chest tension."
            ),
            recommendedSets = 3,
            recommendedReps = "8-12"
        ),
        ExerciseInfo(
            id = "cable_chest_fly",
            name = "Cable Chest Fly",
            targetMuscle = "Chest",
            secondaryMuscles = "Anterior Deltoid",
            equipment = "Cable Machine",
            difficulty = "Beginner",
            instructions = listOf(
                "Set pulleys to chest height and step forward into a staggered stance.",
                "Maintain a slight soft bend in your elbows throughout the motion.",
                "Bring hands together in a wide hugging arc and squeeze the pecs for 1 second.",
                "Return smoothly under control until you feel a deep chest stretch."
            ),
            recommendedSets = 3,
            recommendedReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "push_ups",
            name = "Weighted / Classic Push-Ups",
            targetMuscle = "Chest",
            secondaryMuscles = "Triceps, Core, Shoulders",
            equipment = "Bodyweight",
            difficulty = "Beginner",
            instructions = listOf(
                "Place hands slightly wider than shoulder-width with a rigid plank line.",
                "Brace your core and glutes so your hips never sag.",
                "Lower your chest toward the floor until elbows hit 90 degrees.",
                "Push the floor away explosively to return to the start."
            ),
            recommendedSets = 3,
            recommendedReps = "12-20",
            defaultRestSeconds = 60
        ),

        // Back
        ExerciseInfo(
            id = "barbell_deadlift",
            name = "Conventional Deadlift",
            targetMuscle = "Back",
            secondaryMuscles = "Hamstrings, Glutes, Traps, Forearms",
            equipment = "Barbell",
            difficulty = "Advanced",
            instructions = listOf(
                "Stand with midfoot under the barbell and grip just outside your shins.",
                "Drop hips slightly, flatten your spine, and pull slack out of the bar.",
                "Drive the floor away with your legs while keeping the bar tight to your shins.",
                "Lock hips forward at the top without hyperextending your lower back."
            ),
            recommendedSets = 4,
            recommendedReps = "5-8",
            defaultRestSeconds = 120
        ),
        ExerciseInfo(
            id = "lat_pulldown",
            name = "Wide-Grip Lat Pulldown",
            targetMuscle = "Back",
            secondaryMuscles = "Biceps, Rear Deltoid, Rhomboids",
            equipment = "Cable Machine",
            difficulty = "Beginner",
            instructions = listOf(
                "Secure your thighs under the pad and grasp the bar wider than shoulders.",
                "Lean back slightly and initiate the pull by depressing your shoulder blades.",
                "Pull the bar down to your upper sternum while driving elbows toward hips.",
                "Control the bar back up to a full overhead lat stretch."
            ),
            recommendedSets = 3,
            recommendedReps = "10-12"
        ),
        ExerciseInfo(
            id = "barbell_bent_row",
            name = "Barbell Bent-Over Row",
            targetMuscle = "Back",
            secondaryMuscles = "Lats, Rhomboids, Biceps, Lower Back",
            equipment = "Barbell",
            difficulty = "Intermediate",
            instructions = listOf(
                "Hinge at the hips to roughly a 45-degree torso angle with a neutral spine.",
                "Hold the bar at arm's length and brace your midsection tightly.",
                "Row the barbell smoothly toward your lower ribcage/navel.",
                "Pause briefly at peak contraction, then lower under full control."
            ),
            recommendedSets = 4,
            recommendedReps = "8-10"
        ),
        ExerciseInfo(
            id = "pull_ups",
            name = "Pull-Ups",
            targetMuscle = "Back",
            secondaryMuscles = "Biceps, Forearms, Core",
            equipment = "Pull-Up Bar",
            difficulty = "Intermediate",
            instructions = listOf(
                "Hang from a bar with an overhand grip slightly wider than shoulders.",
                "Engage your lats and pull your chest toward the bar.",
                "Keep legs still and avoid swinging or kipping.",
                "Lower all the way down to a full dead hang between reps."
            ),
            recommendedSets = 3,
            recommendedReps = "6-12"
        ),

        // Shoulders
        ExerciseInfo(
            id = "overhead_barbell_press",
            name = "Overhead Barbell Press",
            targetMuscle = "Shoulders",
            secondaryMuscles = "Triceps, Upper Chest, Core",
            equipment = "Barbell",
            difficulty = "Intermediate",
            instructions = listOf(
                "Unrack the bar at collarbone height with elbows slightly in front of the bar.",
                "Brace abs and glutes to lock your ribcage down.",
                "Press the bar straight overhead, moving your head slightly back then through.",
                "Lower slowly back to the clavicles."
            ),
            recommendedSets = 4,
            recommendedReps = "6-10"
        ),
        ExerciseInfo(
            id = "dumbbell_lateral_raise",
            name = "Dumbbell Lateral Raise",
            targetMuscle = "Shoulders",
            secondaryMuscles = "Upper Traps",
            equipment = "Dumbbells",
            difficulty = "Beginner",
            instructions = listOf(
                "Stand tall with dumbbells at your sides and a slight forward torso lean.",
                "Raise arms out to the sides leading with your elbows until parallel to the floor.",
                "Avoid shrugging your shoulders up toward your ears.",
                "Lower slowly to maintain constant tension on the side delts."
            ),
            recommendedSets = 4,
            recommendedReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "face_pulls",
            name = "Cable Face Pulls",
            targetMuscle = "Shoulders",
            secondaryMuscles = "Rear Delts, Mid Traps, Rotator Cuff",
            equipment = "Cable Machine & Rope",
            difficulty = "Beginner",
            instructions = listOf(
                "Set the rope attachment at upper-chest height and step back for tension.",
                "Pull the rope toward your forehead while flaring elbows high and wide.",
                "Externally rotate your hands at the end position to hit rear delts.",
                "Return smoothly without letting the weight stack slam."
            ),
            recommendedSets = 3,
            recommendedReps = "15-20",
            defaultRestSeconds = 60
        ),

        // Biceps
        ExerciseInfo(
            id = "barbell_bicep_curl",
            name = "Barbell Bicep Curl",
            targetMuscle = "Biceps",
            secondaryMuscles = "Forearms, Brachialis",
            equipment = "Barbell / EZ-Bar",
            difficulty = "Beginner",
            instructions = listOf(
                "Stand upright holding the bar with an underhand shoulder-width grip.",
                "Pin your elbows tight to your ribcage.",
                "Curl the bar upward in a smooth arc and squeeze the biceps at the top.",
                "Lower for 2-3 seconds without swinging your torso."
            ),
            recommendedSets = 3,
            recommendedReps = "8-12",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "incline_dumbbell_curl",
            name = "Incline Dumbbell Curl",
            targetMuscle = "Biceps",
            secondaryMuscles = "Brachioradialis",
            equipment = "Dumbbells & Incline Bench",
            difficulty = "Intermediate",
            instructions = listOf(
                "Sit back on a 45-degree incline bench letting arms hang straight down.",
                "Keep upper arms stationary behind your torso for a full long-head stretch.",
                "Curl both dumbbells up while supinating your wrists.",
                "Lower completely to full extension on every repetition."
            ),
            recommendedSets = 3,
            recommendedReps = "10-12",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "hammer_curls",
            name = "Dumbbell Hammer Curls",
            targetMuscle = "Biceps",
            secondaryMuscles = "Brachialis, Forearms",
            equipment = "Dumbbells",
            difficulty = "Beginner",
            instructions = listOf(
                "Hold dumbbells at your sides with palms facing your thighs (neutral grip).",
                "Curl weights upward keeping wrists straight and thumbs pointing up.",
                "Pause briefly at the top without bringing elbows forward.",
                "Lower under control."
            ),
            recommendedSets = 3,
            recommendedReps = "10-14",
            defaultRestSeconds = 60
        ),

        // Triceps
        ExerciseInfo(
            id = "tricep_rope_pushdown",
            name = "Cable Rope Pushdown",
            targetMuscle = "Triceps",
            secondaryMuscles = "Anconeus",
            equipment = "Cable Machine & Rope",
            difficulty = "Beginner",
            instructions = listOf(
                "Stand upright facing the high pulley and pin elbows to your sides.",
                "Press the rope downward and split the ends apart at the bottom.",
                "Lock out your triceps cleanly for a 1-second contraction.",
                "Allow forearms to rise just above parallel before pressing again."
            ),
            recommendedSets = 3,
            recommendedReps = "12-15",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "ez_bar_skull_crushers",
            name = "EZ-Bar Skull Crushers",
            targetMuscle = "Triceps",
            secondaryMuscles = "Forearms",
            equipment = "EZ-Bar & Bench",
            difficulty = "Intermediate",
            instructions = listOf(
                "Lie flat on a bench holding the EZ-bar straight above your shoulders.",
                "Keep upper arms angled slightly back to maintain continuous tension.",
                "Bend only at the elbows to lower the bar just behind your forehead.",
                "Extend elbows forcefully back to the starting lockout."
            ),
            recommendedSets = 3,
            recommendedReps = "8-12"
        ),
        ExerciseInfo(
            id = "parallel_bar_dips",
            name = "Tricep / Chest Dips",
            targetMuscle = "Triceps",
            secondaryMuscles = "Lower Chest, Anterior Deltoid",
            equipment = "Dip Station",
            difficulty = "Intermediate",
            instructions = listOf(
                "Support yourself on parallel bars with straight arms and depressed shoulders.",
                "Stay relatively upright to emphasize triceps (lean slightly forward for chest).",
                "Lower until upper arms are parallel to the floor.",
                "Press back up to full elbow extension."
            ),
            recommendedSets = 3,
            recommendedReps = "8-12"
        ),

        // Legs
        ExerciseInfo(
            id = "barbell_back_squat",
            name = "Barbell Back Squat",
            targetMuscle = "Legs",
            secondaryMuscles = "Glutes, Core, Lower Back",
            equipment = "Barbell & Squat Rack",
            difficulty = "Intermediate",
            instructions = listOf(
                "Rest the barbell across your upper traps/rear delts and unrack cleanly.",
                "Brace your core deeply and break simultaneously at the hips and knees.",
                "Descend until your hip crease reaches at least parallel with knees.",
                "Drive evenly through midfoot to stand tall."
            ),
            recommendedSets = 4,
            recommendedReps = "6-10",
            defaultRestSeconds = 120
        ),
        ExerciseInfo(
            id = "romanian_deadlift",
            name = "Romanian Deadlift (RDL)",
            targetMuscle = "Legs",
            secondaryMuscles = "Hamstrings, Glutes, Erector Spinae",
            equipment = "Barbell / Dumbbells",
            difficulty = "Intermediate",
            instructions = listOf(
                "Stand tall with a slight soft bend in your knees.",
                "Push your hips straight back while sliding weights down your thighs and shins.",
                "Stop as soon as your hamstrings hit maximum tension (usually mid-shin).",
                "Drive hips forward to squeeze your glutes at lockout."
            ),
            recommendedSets = 4,
            recommendedReps = "8-10"
        ),
        ExerciseInfo(
            id = "leg_press",
            name = "45-Degree Leg Press",
            targetMuscle = "Legs",
            secondaryMuscles = "Quads, Glutes",
            equipment = "Leg Press Machine",
            difficulty = "Beginner",
            instructions = listOf(
                "Place feet shoulder-width apart on the sled and release the safety catches.",
                "Lower the platform slowly until knees bend past 90 degrees without lifting hips.",
                "Press the sled back up stopping just short of harsh knee lockout."
            ),
            recommendedSets = 3,
            recommendedReps = "10-15"
        ),
        ExerciseInfo(
            id = "bulgarian_split_squat",
            name = "Bulgarian Split Squat",
            targetMuscle = "Legs",
            secondaryMuscles = "Glutes, Core",
            equipment = "Dumbbells & Bench",
            difficulty = "Intermediate",
            instructions = listOf(
                "Place the top of your rear foot on a bench behind you.",
                "Lower your back knee toward the floor while keeping your front shin stable.",
                "Drive through your front heel to stand back up."
            ),
            recommendedSets = 3,
            recommendedReps = "8-12"
        ),
        ExerciseInfo(
            id = "standing_calf_raise",
            name = "Standing Calf Raise",
            targetMuscle = "Legs",
            secondaryMuscles = "Soleus",
            equipment = "Machine / Dumbbells",
            difficulty = "Beginner",
            instructions = listOf(
                "Stand with the balls of your feet on an elevated edge.",
                "Lower your heels fully for a 2-second stretch at the bottom.",
                "Rise onto your toes as high as possible and hold for 1 second."
            ),
            recommendedSets = 4,
            recommendedReps = "12-20",
            defaultRestSeconds = 45
        ),

        // Abs
        ExerciseInfo(
            id = "hanging_leg_raise",
            name = "Hanging Leg Raises",
            targetMuscle = "Abs",
            secondaryMuscles = "Hip Flexors, Forearms",
            equipment = "Pull-Up Bar",
            difficulty = "Intermediate",
            instructions = listOf(
                "Hang from a bar with straight arms and engaged shoulders.",
                "Curl your pelvis upward as you lift legs toward parallel or higher.",
                "Lower smoothly without swinging."
            ),
            recommendedSets = 3,
            recommendedReps = "10-15",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "cable_crunch",
            name = "Kneeling Cable Crunch",
            targetMuscle = "Abs",
            secondaryMuscles = "Obliques",
            equipment = "Cable Machine & Rope",
            difficulty = "Beginner",
            instructions = listOf(
                "Kneel below a high pulley holding the rope beside your temples.",
                "Flex your spine downward bringing elbows toward thighs while keeping hips still.",
                "Pause at full ab contraction and return slowly."
            ),
            recommendedSets = 3,
            recommendedReps = "12-18",
            defaultRestSeconds = 45
        ),
        ExerciseInfo(
            id = "forearm_plank",
            name = "Weighted / RKC Forearm Plank",
            targetMuscle = "Abs",
            secondaryMuscles = "Lower Back, Shoulders, Glutes",
            equipment = "Bodyweight",
            difficulty = "Beginner",
            instructions = listOf(
                "Prop onto forearms with elbows directly beneath shoulders.",
                "Tuck pelvis slightly, squeeze glutes, and pull elbows toward toes isometrically.",
                "Hold steady breathing for 45-60 seconds per set."
            ),
            recommendedSets = 3,
            recommendedReps = "45-60s",
            defaultRestSeconds = 45
        ),

        // Cardio
        ExerciseInfo(
            id = "hiit_sprint_intervals",
            name = "HIIT Treadmill / Bike Sprints",
            targetMuscle = "Cardio",
            secondaryMuscles = "Legs, Cardiovascular System",
            equipment = "Treadmill / Assault Bike",
            difficulty = "Intermediate",
            instructions = listOf(
                "Warm up for 5 minutes at a brisk pace.",
                "Sprint at 85-95% effort for 30 seconds.",
                "Recover at slow pace for 60 seconds and repeat for 8-10 rounds."
            ),
            recommendedSets = 8,
            recommendedReps = "30s sprint",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "rowing_ergometer",
            name = "Concept2 Rowing Intervals",
            targetMuscle = "Cardio",
            secondaryMuscles = "Back, Legs, Core",
            equipment = "Rowing Machine",
            difficulty = "Beginner",
            instructions = listOf(
                "Drive first with your legs while keeping arms straight.",
                "Lean back slightly and pull handle to lower sternum.",
                "Reverse smoothly: arms, torso hinge, then bend knees."
            ),
            recommendedSets = 4,
            recommendedReps = "500m",
            defaultRestSeconds = 90
        ),
        ExerciseInfo(
            id = "jump_rope_conditioning",
            name = "Speed Jump Rope",
            targetMuscle = "Cardio",
            secondaryMuscles = "Calves, Shoulders, Coordination",
            equipment = "Jump Rope",
            difficulty = "Beginner",
            instructions = listOf(
                "Keep elbows close to your ribs and rotate the rope from your wrists.",
                "Jump just high enough (1-2 cm) for the rope to clear cleanly.",
                "Maintain steady rhythm on the balls of your feet."
            ),
            recommendedSets = 5,
            recommendedReps = "60s",
            defaultRestSeconds = 30
        ),

        // Full Body
        ExerciseInfo(
            id = "kettlebell_swings",
            name = "Kettlebell Swings",
            targetMuscle = "Full Body",
            secondaryMuscles = "Glutes, Hamstrings, Core, Back",
            equipment = "Kettlebell",
            difficulty = "Intermediate",
            instructions = listOf(
                "Hike the kettlebell between your thighs with a flat back.",
                "Snap your hips explosively forward to float the bell to chest height.",
                "Let gravity guide it back into the next hinge."
            ),
            recommendedSets = 4,
            recommendedReps = "15-20",
            defaultRestSeconds = 60
        ),
        ExerciseInfo(
            id = "dumbbell_thrusters",
            name = "Dumbbell Squat to Press (Thruster)",
            targetMuscle = "Full Body",
            secondaryMuscles = "Legs, Shoulders, Core, Triceps",
            equipment = "Dumbbells",
            difficulty = "Intermediate",
            instructions = listOf(
                "Hold dumbbells at shoulder level and squat down to parallel.",
                "Drive upward powerfully out of the squat using momentum to press overhead.",
                "Lower dumbbells back to shoulders as you descend into the next rep."
            ),
            recommendedSets = 3,
            recommendedReps = "10-12"
        ),
        ExerciseInfo(
            id = "burpee_conditioning",
            name = "Athletic Burpees",
            targetMuscle = "Full Body",
            secondaryMuscles = "Chest, Legs, Core, Cardio",
            equipment = "Bodyweight",
            difficulty = "Beginner",
            instructions = listOf(
                "Squat down and place hands firmly on the floor.",
                "Kick feet back into a plank, perform a crisp push-up, and jump feet forward.",
                "Finish with an explosive vertical jump overhead."
            ),
            recommendedSets = 3,
            recommendedReps = "12-15",
            defaultRestSeconds = 60
        )
    )

    fun fromCustom(custom: CustomExercise): ExerciseInfo = ExerciseInfo(
        id = custom.id,
        name = custom.name,
        targetMuscle = custom.targetMuscle,
        secondaryMuscles = custom.secondaryMuscles,
        equipment = custom.equipment,
        difficulty = custom.difficulty,
        instructions = custom.instructions
            .split("\n")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .ifEmpty { listOf("Perform with controlled form and full range of motion.") },
        recommendedSets = custom.recommendedSets.toInt().coerceIn(1, 20),
        recommendedReps = custom.recommendedReps,
        defaultRestSeconds = 90,
        isCustom = true
    )
}
