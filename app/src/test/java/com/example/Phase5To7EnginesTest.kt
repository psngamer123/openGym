package com.example

import com.example.data.model.ActiveSeason
import com.example.data.model.EffortScale
import com.example.data.model.ExerciseItem
import com.example.data.model.LoggedSet
import com.example.data.model.SeasonalThemeMode
import com.example.data.model.UserSettings
import com.example.data.model.LoggedExercise
import com.example.data.model.WorkoutLog
import com.example.domain.MuscleFatigueEngine
import com.example.domain.SeasonalEngine
import com.example.firebase.AiGeneratedExercise
import com.example.firebase.AiGeneratedPlan
import com.example.firebase.AiGeneratedRoutine
import com.example.ui.components.MuscleHeatState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class Phase5To7EnginesTest {

    @Test
    fun `default UserSettings matches openGym parity defaults`() {
        val defaults = UserSettings()
        assertFalse(defaults.moduleAiCoach)
        assertTrue(defaults.moduleSeasonal)
        assertTrue(defaults.shakeForSnowEnabled)
        assertEquals(SeasonalThemeMode.AUTO, defaults.seasonalThemeMode)
        assertFalse(defaults.healthConnectEnabled)
        assertEquals(EffortScale.OFF, defaults.effortScale)
        assertFalse(defaults.gradientCards)
        assertTrue(defaults.modulePlateMath)
        assertTrue(defaults.moduleFormDemos)
        assertFalse(defaults.classicSetButtons)
    }

    @Test
    fun `SeasonalEngine resolves calendar seasons accurately in AUTO mode`() {
        val autoSettings = UserSettings(moduleSeasonal = true, seasonalThemeMode = SeasonalThemeMode.AUTO)

        assertEquals(ActiveSeason.CHRISTMAS, SeasonalEngine.resolveSeason(autoSettings, LocalDate.of(2026, 12, 15)))
        assertEquals(ActiveSeason.CHRISTMAS, SeasonalEngine.resolveSeason(autoSettings, LocalDate.of(2026, 1, 5)))
        assertEquals(ActiveSeason.NONE, SeasonalEngine.resolveSeason(autoSettings, LocalDate.of(2026, 1, 10)))
        assertEquals(ActiveSeason.HALLOWEEN, SeasonalEngine.resolveSeason(autoSettings, LocalDate.of(2026, 10, 28)))
        assertEquals(ActiveSeason.NONE, SeasonalEngine.resolveSeason(autoSettings, LocalDate.of(2026, 10, 5)))
        assertEquals(ActiveSeason.SPRING, SeasonalEngine.resolveSeason(autoSettings, LocalDate.of(2026, 4, 12)))
        assertEquals(ActiveSeason.NONE, SeasonalEngine.resolveSeason(autoSettings, LocalDate.of(2026, 7, 20)))
    }

    @Test
    fun `SeasonalEngine respects forced seasonal modes and master module toggle`() {
        val july = LocalDate.of(2026, 7, 15)
        val dec = LocalDate.of(2026, 12, 20)

        assertEquals(
            ActiveSeason.CHRISTMAS,
            SeasonalEngine.resolveSeason(UserSettings(moduleSeasonal = true, seasonalThemeMode = SeasonalThemeMode.CHRISTMAS), july)
        )
        assertEquals(
            ActiveSeason.HALLOWEEN,
            SeasonalEngine.resolveSeason(UserSettings(moduleSeasonal = true, seasonalThemeMode = SeasonalThemeMode.HALLOWEEN), july)
        )
        assertEquals(
            ActiveSeason.SPRING,
            SeasonalEngine.resolveSeason(UserSettings(moduleSeasonal = true, seasonalThemeMode = SeasonalThemeMode.SPRING), dec)
        )
        assertEquals(
            ActiveSeason.NONE,
            SeasonalEngine.resolveSeason(UserSettings(moduleSeasonal = true, seasonalThemeMode = SeasonalThemeMode.OFF), dec)
        )
        assertEquals(
            ActiveSeason.NONE,
            SeasonalEngine.resolveSeason(UserSettings(moduleSeasonal = false, seasonalThemeMode = SeasonalThemeMode.CHRISTMAS), dec)
        )
    }

    @Test
    fun `Advent calendar has 24 unique doors and enforces December day unlock rules`() {
        assertEquals(24, SeasonalEngine.adventDays.size)
        assertEquals((1..24).toList(), SeasonalEngine.adventDays.map { it.day })

        val autoSettings = UserSettings(moduleSeasonal = true, seasonalThemeMode = SeasonalThemeMode.AUTO)
        val dec10 = LocalDate.of(2026, 12, 10)
        assertTrue(SeasonalEngine.shouldShowAdventCalendar(autoSettings, dec10))
        assertTrue(SeasonalEngine.isAdventDoorUnlockable(1, autoSettings, dec10))
        assertTrue(SeasonalEngine.isAdventDoorUnlockable(10, autoSettings, dec10))
        assertFalse(SeasonalEngine.isAdventDoorUnlockable(11, autoSettings, dec10))
        assertFalse(SeasonalEngine.isAdventDoorUnlockable(25, autoSettings, dec10))

        // Forced Christmas mode outside December unlocks all 24 doors for preview/use
        val forcedChristmas = UserSettings(moduleSeasonal = true, seasonalThemeMode = SeasonalThemeMode.CHRISTMAS)
        val august = LocalDate.of(2026, 8, 12)
        assertTrue(SeasonalEngine.shouldShowAdventCalendar(forcedChristmas, august))
        assertTrue(SeasonalEngine.isAdventDoorUnlockable(24, forcedChristmas, august))
    }

    @Test
    fun `AiGeneratedPlan maps routines, clamps values, and builds 0-to-6 weekday schedule`() {
        val catalog = mapOf(
            "bench_press" to ExerciseItem(id = "bench_press", n = "Bench Press", bp = "chest", tg = "pectorals", eq = "barbell"),
            "plank" to ExerciseItem(id = "plank", n = "Plank", bp = "waist", tg = "abs", eq = "body weight", defaultMode = "time")
        )
        val plan = AiGeneratedPlan(
            planTitle = "Upper / Core",
            summary = "Balanced 2-day plan",
            routines = listOf(
                AiGeneratedRoutine(
                    name = "Upper A",
                    dayOfWeek = 0,
                    glyph = "barbell",
                    exercises = listOf(
                        AiGeneratedExercise("bench_press", "Bench Press", sets = 12, reps = 8, restSec = 900, note = "RIR 2"),
                        AiGeneratedExercise("plank", "Plank", sets = 0, reps = 1, restSec = 10, note = "Brace core")
                    )
                )
            )
        )

        val (routines, schedule) = plan.toDomainRoutines(catalog)
        assertEquals(1, routines.size)
        val routine = routines.first()
        assertEquals("Upper A", routine.name)
        assertEquals(listOf(routine.id), schedule[0])

        val bench = routine.exercises[0]
        assertEquals(8, bench.sets) // clamped max 8
        assertEquals(300, bench.restSec) // clamped max 300
        assertEquals("reps", bench.mode)
        assertFalse(bench.isBodyweight)

        val plank = routine.exercises[1]
        assertEquals(1, plank.sets) // clamped min 1
        assertEquals(30, plank.restSec) // clamped min 30
        assertEquals("time", plank.mode)
        assertEquals("time", plank.prog)
        assertTrue(plank.isBodyweight)
    }

    @Test
    fun `MuscleFatigueEngine 3-mode balance and strength heatmaps compute accurately`() {
        val nowMs = 1_750_000_000_000L
        val recentMs = nowMs - (12L * 3_600_000L) // 12h ago
        val logs = listOf(
            WorkoutLog(
                id = "w1",
                dateIso = "2026-12-08",
                routineName = "Full Body A",
                startTimeMs = recentMs - 2_400_000L,
                endTimeMs = recentMs,
                entries = listOf(
                    LoggedExercise(
                        exerciseId = "squat",
                        exerciseName = "Barbell Squat",
                        bodyPart = "upper legs",
                        targetMuscle = "quads",
                        equipment = "barbell",
                        sets = List(6) { LoggedSet(weightKg = 100.0, reps = 8, done = true) }
                    ),
                    LoggedExercise(
                        exerciseId = "bench",
                        exerciseName = "Bench Press",
                        bodyPart = "chest",
                        targetMuscle = "pectorals",
                        equipment = "barbell",
                        sets = List(4) { LoggedSet(weightKg = 80.0, reps = 8, done = true) }
                    ),
                    LoggedExercise(
                        exerciseId = "row",
                        exerciseName = "Barbell Row",
                        bodyPart = "back",
                        targetMuscle = "lats",
                        equipment = "barbell",
                        sets = List(6) { LoggedSet(weightKg = 70.0, reps = 10, done = true) }
                    )
                )
            )
        )

        val fatigue = MuscleFatigueEngine.compute(logs, nowMs = nowMs)
        val balanceStates = MuscleFatigueEngine.toBalanceBodyMapStates(fatigue, hasAnyWorkouts = true)
        assertEquals(MuscleHeatState.PRIMARY, balanceStates["quads"])       // 6 sets >= MEV 6
        assertEquals(MuscleHeatState.UPCOMING, balanceStates["pectorals"])  // 4 sets < MEV 6
        assertEquals(MuscleHeatState.DETRAINED, balanceStates["calves"])    // 0 sets

        val (push, pull, legs) = MuscleFatigueEngine.computePushPullLowerSummary(fatigue)
        assertEquals(4, push)
        assertEquals(6, pull)
        assertEquals(6, legs)

        val strengths = MuscleFatigueEngine.computeMuscleStrength(logs, nowMs = nowMs)
        val top = strengths.first()
        assertEquals("quads", top.muscleKey)
        assertEquals("Barbell Squat", top.bestLiftName)
        assertEquals(3, top.tier)
        assertTrue(top.bestE1rmKg > 120.0)

        val strengthMap = MuscleFatigueEngine.toStrengthBodyMapStates(strengths)
        assertEquals(MuscleHeatState.PRIMARY, strengthMap["quads"])
        assertEquals(MuscleHeatState.PRIMARY, strengthMap["pectorals"])
    }
}
