const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_opengym_1";
const BOB_UID = "bob_opengym_2";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function validProfile(uid, ts) {
  return {
    userId: uid,
    displayName: "Alice",
    unit: "kg",
    language: "es",
    theme: "DARK",
    accentColor: "LIME",
    restTimerSec: 90,
    weeklyGoal: 4,
    seasonalThemeMode: "AUTO",
    adventOpenedDays: [1, 2],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validRoutine(uid, ts) {
  return {
    userId: uid,
    name: "Full Body A",
    description: "Strength basics",
    sortOrder: 0,
    exercises: [
      {
        exerciseId: "barbell-full-squat",
        sets: 3,
        reps: "8",
        restSec: 120,
        notes: "",
      },
    ],
    createdAt: ts,
    updatedAt: ts,
  };
}

function validWorkout(uid, ts) {
  return {
    userId: uid,
    routineId: "full-body-a",
    routineName: "Full Body A",
    dateIso: "2026-12-08",
    startedAtMs: 1765180000000,
    durationSec: 2700,
    totalVolume: 4850.5,
    completedSets: 16,
    mood: 5,
    notes: "Felt strong",
    exercises: [
      {
        exerciseId: "barbell-full-squat",
        sets: [{ weight: 80.0, reps: 8, completed: true }],
      },
    ],
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated users cannot read or write any openGym collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("profile").doc("settings").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routines")
      .doc("routine_1")
      .set(validRoutine(ALICE_UID, now))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("workouts").get()
  );
});

test("Owner can create, update, list, and delete profile, routines, schedule, workouts, weights, and measurements", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  // Profile
  const profileRef = aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("settings");
  await assertSucceeds(profileRef.set(validProfile(ALICE_UID, created)));
  await assertSucceeds(
    profileRef.update({
      seasonalThemeMode: "CHRISTMAS",
      adventOpenedDays: [1, 2, 3],
      updatedAt: updated,
    })
  );
  await assertSucceeds(profileRef.get());

  // Routine
  const routineRef = aliceDb.collection("users").doc(ALICE_UID).collection("routines").doc("routine_1");
  await assertSucceeds(routineRef.set(validRoutine(ALICE_UID, created)));
  await assertSucceeds(routineRef.update({ name: "Full Body A+", updatedAt: updated }));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("routines").get());

  // Schedule
  const schedRef = aliceDb.collection("users").doc(ALICE_UID).collection("schedule").doc("day_0");
  await assertSucceeds(
    schedRef.set({
      userId: ALICE_UID,
      dayOfWeek: 0,
      routineId: "routine_1",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(schedRef.update({ routineId: "", updatedAt: updated }));

  // Workout
  const workoutRef = aliceDb.collection("users").doc(ALICE_UID).collection("workouts").doc("wk_1");
  await assertSucceeds(workoutRef.set(validWorkout(ALICE_UID, created)));
  await assertSucceeds(workoutRef.update({ notes: "Updated note", mood: 4, updatedAt: updated }));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("workouts").get());

  // Body Weight
  const bwRef = aliceDb.collection("users").doc(ALICE_UID).collection("bodyWeights").doc("2026-12-08");
  await assertSucceeds(
    bwRef.set({
      userId: ALICE_UID,
      dateIso: "2026-12-08",
      weightKg: 74.5,
      note: "Morning",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(bwRef.update({ weightKg: 74.2, updatedAt: updated }));

  // Body Measurements
  const measRef = aliceDb.collection("users").doc(ALICE_UID).collection("measurements").doc("2026-12-08");
  await assertSucceeds(
    measRef.set({
      userId: ALICE_UID,
      dateIso: "2026-12-08",
      metrics: { waist: 79.0, chest: 102.5, leftBicep: 36.5 },
      note: "Relaxed",
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(measRef.delete());
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).collection("routines").doc("routine_1").set(validRoutine(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("workouts").doc("wk_1").set(validWorkout(ALICE_UID, created));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("routines").doc("routine_1").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("routines").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("routines").doc("routine_1").update({
      name: "Hijacked",
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("workouts").doc("wk_1").delete()
  );
});

test("Shadow fields, immutable mutations, invalid bounds, and future timestamps are rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const future = new Date(Date.now() + 60000);

  // Shadow/extra key ("id" or "isAdmin")
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routines")
      .doc("routine_shadow")
      .set({ ...validRoutine(ALICE_UID, created), id: "routine_shadow" })
  );
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("profile")
      .doc("settings")
      .set({ ...validProfile(ALICE_UID, created), isAdmin: true })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("routines")
      .doc("routine_future")
      .set(validRoutine(ALICE_UID, future))
  );

  // Out-of-bounds body weight rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("bodyWeights")
      .doc("2026-12-08")
      .set({
        userId: ALICE_UID,
        dateIso: "2026-12-08",
        weightKg: 9999,
        note: "",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Immutable createdAt mutation rejected on update
  const routineRef = aliceDb.collection("users").doc(ALICE_UID).collection("routines").doc("routine_imm");
  await assertSucceeds(routineRef.set(validRoutine(ALICE_UID, created)));
  await assertFails(
    routineRef.update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
