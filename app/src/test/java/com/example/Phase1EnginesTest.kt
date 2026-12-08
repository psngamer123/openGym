package com.example

import com.example.data.model.EffortScale
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.ModulePreset
import com.example.data.model.SetType
import com.example.data.model.UserSettings
import com.example.data.model.WorkoutLog
import com.example.domain.EffortSeverity
import com.example.domain.WorkoutHistoryEditorEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1EnginesTest {

    @Test
    fun recalculateEditedWorkout_updatesVolumeSetsAndPrFlags() {
        val earlier = WorkoutLog(
            id = "w1",
            dateIso = "2026-01-01",
            startTimeMs = 1_000_000L,
            endTimeMs = 2_800_000L,
            routineName = "Push A",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "bench",
                    exerciseName = "Bench Press",
                    bodyPart = "chest",
                    targetMuscle = "pectorals",
                    equipment = "barbell",
                    sets = listOf(
                        LoggedSet(weightKg = 80.0, reps = 8, done = true, setType = SetType.WORKING)
                    )
                )
            ),
            totalVolumeKg = 640.0,
            totalSets = 1
        )

        val edited = WorkoutLog(
            id = "w2",
            dateIso = "2026-01-05",
            startTimeMs = 5_000_000L,
            endTimeMs = 8_000_000L,
            routineName = "Push A Edited",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "bench",
                    exerciseName = "Bench Press",
                    bodyPart = "chest",
                    targetMuscle = "pectorals",
                    equipment = "barbell",
                    sets = listOf(
                        LoggedSet(weightKg = 40.0, reps = 10, done = true, setType = SetType.WARMUP),
                        LoggedSet(weightKg = 85.0, reps = 8, done = true, setType = SetType.WORKING),
                        LoggedSet(weightKg = 85.0, reps = 6, done = true, setType = SetType.WORKING)
                    )
                )
            )
        )

        val result = WorkoutHistoryEditorEngine.recalculateEditedWorkout(edited, listOf(earlier, edited))
        assertEquals(2, result.totalSets)
        assertEquals(85.0 * 8 + 85.0 * 6, result.totalVolumeKg, 0.01)
        val sets = result.entries.first().sets
        assertTrue(sets[0].isWarmup)
        assertFalse(sets[0].isPrWeight)
        assertTrue(sets[1].isPrWeight) // 85kg > previous 80kg
    }

    @Test
    fun modulePresets_applyAndDetectAccurately() {
        val base = UserSettings()
        val everything = WorkoutHistoryEditorEngine.applyModulePreset(base, ModulePreset.EVERYTHING)
        assertEquals(ModulePreset.EVERYTHING, WorkoutHistoryEditorEngine.activePresetFor(everything))

        val trainingBody = WorkoutHistoryEditorEngine.applyModulePreset(base, ModulePreset.TRAINING_AND_BODY)
        assertTrue(trainingBody.moduleBody)
        assertTrue(trainingBody.moduleHealth)
        assertFalse(trainingBody.moduleMotivation)
        assertFalse(trainingBody.moduleGymCheckIn)
        assertEquals(ModulePreset.TRAINING_AND_BODY, WorkoutHistoryEditorEngine.activePresetFor(trainingBody))

        val justTrain = WorkoutHistoryEditorEngine.applyModulePreset(base, ModulePreset.JUST_TRAINING)
        assertFalse(justTrain.moduleBody)
        assertFalse(justTrain.moduleHealth)
        assertFalse(justTrain.moduleMotivation)
        assertFalse(justTrain.moduleGymCheckIn)
        assertEquals(ModulePreset.JUST_TRAINING, WorkoutHistoryEditorEngine.activePresetFor(justTrain))
    }

    @Test
    fun reorderList_swapsIndicesSafely() {
        val list = listOf("calendar", "today", "checkin", "weight")
        val moved = WorkoutHistoryEditorEngine.reorderList(list, 3, 1)
        assertEquals(listOf("calendar", "weight", "today", "checkin"), moved)
        assertEquals(list, WorkoutHistoryEditorEngine.reorderList(list, -1, 2))
    }

    @Test
    fun effortScaleDescriptors_mapSeveritiesCorrectly() {
        val rirOpts = WorkoutHistoryEditorEngine.effortOptionsFor(EffortScale.RIR)
        val rpeOpts = WorkoutHistoryEditorEngine.effortOptionsFor(EffortScale.RPE)
        assertEquals(5, rirOpts.size)
        assertEquals(5, rpeOpts.size)
        assertEquals(EffortSeverity.MAX, WorkoutHistoryEditorEngine.severityForEffort(0.0, EffortScale.RIR))
        assertEquals(EffortSeverity.HARD, WorkoutHistoryEditorEngine.severityForEffort(2.0, EffortScale.RIR))
        assertEquals(EffortSeverity.MAX, WorkoutHistoryEditorEngine.severityForEffort(10.0, EffortScale.RPE))
        assertEquals(EffortSeverity.LIGHT, WorkoutHistoryEditorEngine.severityForEffort(6.0, EffortScale.RPE))
    }
}
