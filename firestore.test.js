const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, now) {
  return {
    userId: uid,
    fullName: "Alice Mercer",
    age: 28,
    gender: "Female",
    heightCm: 168.0,
    currentWeightKg: 64.0,
    targetWeightKg: 61.0,
    fitnessExperience: "Intermediate",
    activityLevel: "Moderate",
    fitnessObjective: "Build Muscle",
    preferredWorkoutDays: ["Mon", "Wed", "Fri"],
    weightUnit: "KG",
    heightUnit: "CM",
    dailyCalorieTarget: 2100,
    dailyStepCount: 10000,
    dailyWaterTargetMl: 2800,
    soundEnabled: true,
    vibrationEnabled: true,
    defaultRestSeconds: 90,
    notifyWorkouts: true,
    notifyWater: true,
    notifyMeals: false,
    notifyActivity: true,
    notifyWeight: false,
    notifyGoals: true,
    activePlanId: "muscle_building",
    createdAt: now,
    updatedAt: now,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user cannot read or write any user collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, past)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("measurements").get());
});

test("Owner can create and partially update UserProfile; rejects invalid bounds or ghost fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  // Partial update mirroring Kotlin updateProfileFields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      weightUnit: "LBS",
      dailyCalorieTarget: 2300,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyCalorieTarget: 2400,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create, list, update, and delete WorkoutSession; rejects @DocumentId id key", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const workoutsRef = aliceDb.collection("users").doc(ALICE_UID).collection("workouts");

  await assertSucceeds(
    workoutsRef.doc("w_1").set({
      userId: ALICE_UID,
      title: "Push Power",
      muscleGroups: ["Chest", "Shoulders"],
      exercises: [
        {
          exerciseId: "barbell_bench_press",
          exerciseName: "Barbell Bench Press",
          muscleGroup: "Chest",
          restSeconds: 90,
          sets: [{ setNumber: 1, reps: 8, weightKg: 80.0, completed: true }],
        },
      ],
      durationSeconds: 2700,
      caloriesBurned: 360,
      totalVolumeKg: 640.0,
      totalSets: 1,
      performedAtMs: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  // Ordered list query mirroring EliteFitRepository.observeWorkouts
  await assertSucceeds(workoutsRef.orderBy("performedAtMs", "desc").get());

  // Partial edit mirroring updateWorkoutSession
  await assertSucceeds(
    workoutsRef.doc("w_1").update({
      title: "Heavy Push Power",
      durationSeconds: 3000,
      caloriesBurned: 410,
      totalVolumeKg: 640.0,
      totalSets: 1,
      notes: "Felt strong on top set",
      performedAtMs: Date.now() - 4000,
      muscleGroups: ["Chest", "Shoulders"],
      exercises: [],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject storing `@DocumentId` id field inside document data
  await assertFails(
    workoutsRef.doc("w_bad").set({
      id: "w_bad",
      userId: ALICE_UID,
      title: "Bad Payload",
      muscleGroups: ["Chest"],
      exercises: [],
      durationSeconds: 600,
      caloriesBurned: 100,
      totalVolumeKg: 0.0,
      totalSets: 0,
      performedAtMs: Date.now() - 5000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(workoutsRef.doc("w_1").delete());
});

test("Owner can create and query measurements, nutritionLogs, waterLogs, goals, templates, customFoods & customExercises", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);
  const userDoc = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(
    userDoc.collection("measurements").doc("m_1").set({
      userId: ALICE_UID,
      weightKg: 64.2,
      bodyFatPercent: 18.5,
      waistCm: 72.0,
      recordedAtMs: Date.now() - 2000,
      note: "Morning fasted",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(userDoc.collection("measurements").orderBy("recordedAtMs", "desc").get());

  await assertSucceeds(
    userDoc.collection("nutritionLogs").doc("n_1").set({
      userId: ALICE_UID,
      dateKey: "2026-12-15",
      mealType: "Breakfast",
      foodName: "Oatmeal & Whey",
      servings: 1.0,
      calories: 352,
      proteinG: 35.2,
      carbsG: 42.0,
      fatG: 4.6,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(userDoc.collection("nutritionLogs").get());

  await assertSucceeds(
    userDoc.collection("waterLogs").doc("2026-12-15").set({
      userId: ALICE_UID,
      dateKey: "2026-12-15",
      amountMl: 2000,
      steps: 8500,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    userDoc.collection("waterLogs").doc("2026-12-15").update({
      amountMl: 2250,
      steps: 9000,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    userDoc.collection("goals").doc("g_1").set({
      userId: ALICE_UID,
      title: "Complete 30 workouts",
      category: "Workouts",
      targetValue: 30.0,
      currentValue: 5.0,
      unit: "workouts",
      completed: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    userDoc.collection("customExercises").doc("ce_1").set({
      userId: ALICE_UID,
      name: "Paused Squat",
      targetMuscle: "Legs",
      secondaryMuscles: "Glutes, Core",
      equipment: "Barbell",
      difficulty: "Intermediate",
      instructions: "Pause 2 seconds at bottom",
      recommendedSets: 4,
      recommendedReps: "5-8",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    userDoc.collection("customFoods").doc("cf_1").set({
      userId: ALICE_UID,
      name: "Overnight Oats",
      servingLabel: "1 jar",
      calories: 420,
      proteinG: 28.0,
      carbsG: 52.0,
      fatG: 10.0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    userDoc.collection("workoutTemplates").doc("wt_1").set({
      userId: ALICE_UID,
      name: "Monday Push",
      muscleGroup: "Chest",
      scheduledDay: "Mon",
      exercises: [],
      estimatedMinutes: 50,
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Cross-user isolation: Bob cannot read or write Alice's data", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const past = new Date(Date.now() - 5000);
    await ctx.firestore().collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, past));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceDoc = bobDb.collection("users").doc(ALICE_UID);

  await assertFails(aliceDoc.get());
  await assertFails(aliceDoc.update({ fullName: "Hijacked", updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDoc.collection("workouts").get());
  await assertFails(aliceDoc.collection("measurements").get());
  await assertFails(aliceDoc.collection("nutritionLogs").get());
  await assertFails(aliceDoc.collection("goals").get());
});
