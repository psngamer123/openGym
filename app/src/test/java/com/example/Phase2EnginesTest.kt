package com.example

import com.example.data.model.BodyWeightEntry
import com.example.data.model.ExerciseItem
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.SetType
import com.example.data.model.WorkoutLog
import com.example.domain.MuscleFatigueEngine
import com.example.domain.MuscleRecoveryState
import com.example.domain.VolumeLandmarkZone
import com.example.ui.components.MuscleHeatState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2EnginesTest {

    @Test
    fun `muscle fatigue engine classifies fatigued recovered and detrained states accurately`() {
        val nowMs = 1_750_000_000_000L
        val hourMs = 3_600_000L

        val recentChestWorkout = WorkoutLog(
            id = "w1",
            dateIso = "2026-12-07",
            startTimeMs = nowMs - 12 * hourMs,
            endTimeMs = nowMs - 11 * hourMs,
            routineName = "Push",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "bench",
                    exerciseName = "Bench Press",
                    bodyPart = "chest",
                    targetMuscle = "pectorals",
                    equipment = "barbell",
                    sets = List(8) { LoggedSet(weightKg = 80.0, reps = 8, done = true) }
                )
            )
        )

        val recoveredBackWorkout = WorkoutLog(
            id = "w2",
            dateIso = "2026-12-04",
            startTimeMs = nowMs - 75 * hourMs,
            endTimeMs = nowMs - 74 * hourMs,
            routineName = "Pull",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "pullup",
                    exerciseName = "Pull Up",
                    bodyPart = "back",
                    targetMuscle = "lats",
                    equipment = "body weight",
                    sets = List(10) { LoggedSet(weightKg = 0.0, reps = 10, done = true) }
                )
            )
        )

        val oldLegWorkout = WorkoutLog(
            id = "w3",
            dateIso = "2026-11-20",
            startTimeMs = nowMs - 300 * hourMs,
            endTimeMs = nowMs - 299 * hourMs,
            routineName = "Legs",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "squat",
                    exerciseName = "Barbell Squat",
                    bodyPart = "upper legs",
                    targetMuscle = "quads",
                    equipment = "barbell",
                    sets = List(5) { LoggedSet(weightKg = 100.0, reps = 5, done = true) }
                )
            )
        )

        val exerciseMap = mapOf(
            "bench" to ExerciseItem("bench", "bench press", "chest", "pectorals", "barbell", sec = listOf("triceps"))
        )

        val statuses = MuscleFatigueEngine.compute(
            workouts = listOf(recentChestWorkout, recoveredBackWorkout, oldLegWorkout),
            nowMs = nowMs,
            exerciseMap = exerciseMap
        ).associateBy { it.muscleKey }

        // Pectorals trained 11h ago -> FATIGUED, 8 sets7d -> MEV_TO_MAV (MEV 6, MAV 14)
        val pecs = statuses["pectorals"]!!
        assertEquals(MuscleRecoveryState.FATIGUED, pecs.state)
        assertEquals(8, pecs.sets7d)
        assertEquals(VolumeLandmarkZone.MEV_TO_MAV, pecs.zone)

        // Triceps credited half working sets (4) from bench press -> FATIGUED, BELOW_MEV
        val triceps = statuses["triceps"]!!
        assertEquals(MuscleRecoveryState.FATIGUED, triceps.state)
        assertEquals(4, triceps.sets7d)
        assertEquals(VolumeLandmarkZone.BELOW_MEV, triceps.zone)

        // Lats trained 74h ago -> RECOVERED, 10 sets7d -> MEV_TO_MAV
        val lats = statuses["lats"]!!
        assertEquals(MuscleRecoveryState.RECOVERED, lats.state)
        assertEquals(10, lats.sets7d)
        assertEquals(100, lats.readinessPct)

        // Quads trained 299h (~12.4d) ago -> DETRAINED, 0 sets7d
        val quads = statuses["quads"]!!
        assertEquals(MuscleRecoveryState.DETRAINED, quads.state)
        assertEquals(0, quads.sets7d)

        // Body map mapping matches 3-state semantics
        val map = MuscleFatigueEngine.toBodyMapStates(statuses.values.toList(), hasAnyWorkouts = true)
        assertEquals(MuscleHeatState.RECOVERING, map["pectorals"])
        assertEquals(MuscleHeatState.PRIMARY, map["lats"])
        assertEquals(MuscleHeatState.DETRAINED, map["quads"])
    }

    @Test
    fun `warmup and undone sets are excluded from muscle fatigue volume`() {
        val nowMs = 1_750_000_000_000L
        val log = WorkoutLog(
            id = "w_warm",
            dateIso = "2026-12-07",
            startTimeMs = nowMs - 3_600_000L,
            endTimeMs = nowMs - 1_800_000L,
            routineName = "Warmup only",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "bench",
                    exerciseName = "Bench Press",
                    bodyPart = "chest",
                    targetMuscle = "pectorals",
                    equipment = "barbell",
                    sets = listOf(
                        LoggedSet(weightKg = 40.0, reps = 10, done = true, isWarmup = true, setType = SetType.WARMUP),
                        LoggedSet(weightKg = 80.0, reps = 8, done = false, isWarmup = false)
                    )
                )
            )
        )

        val pecs = MuscleFatigueEngine.compute(listOf(log), nowMs).first { it.muscleKey == "pectorals" }
        assertEquals(0, pecs.sets7d)
        assertEquals(MuscleRecoveryState.DETRAINED, pecs.state)
    }

    @Test
    fun `seven day moving average smooths daily weight fluctuations`() {
        val entries = listOf(
            BodyWeightEntry("2026-12-01", 80.0, 1L),
            BodyWeightEntry("2026-12-02", 82.0, 2L),
            BodyWeightEntry("2026-12-03", 81.0, 3L),
            BodyWeightEntry("2026-12-09", 79.0, 4L) // 8 days after Dec 1 -> window Dec 3..Dec 9 includes Dec 3 (81) & Dec 9 (79)
        )

        val avg = MuscleFatigueEngine.computeSevenDayMovingAverage(entries)
        assertEquals(4, avg.size)
        assertEquals(80.0, avg[0].second, 0.001)
        assertEquals(81.0, avg[1].second, 0.001)
        assertEquals(81.0, avg[2].second, 0.001)
        assertEquals(80.0, avg[3].second, 0.001)
        assertTrue(MuscleFatigueEngine.toBodyMapStates(emptyList(), hasAnyWorkouts = false).isEmpty())
    }
}
