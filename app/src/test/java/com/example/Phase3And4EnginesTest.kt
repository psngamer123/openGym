package com.example

import com.example.data.model.ExerciseItem
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.SetType
import com.example.data.model.TrainingMode
import com.example.domain.DataImportParser
import com.example.domain.RoutineShareEngine
import com.example.notifications.WorkoutReminderScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class Phase3And4EnginesTest {

    private val sampleCatalog = listOf(
        ExerciseItem(id = "barbell_bench_press", n = "Barbell Bench Press", bp = "chest", tg = "pectorals", eq = "barbell"),
        ExerciseItem(id = "barbell_full_squat", n = "Barbell Full Squat", bp = "upper legs", tg = "quads", eq = "barbell"),
        ExerciseItem(id = "pull_up", n = "Pull Up", bp = "back", tg = "lats", eq = "body weight"),
        ExerciseItem(id = "plank", n = "Plank", bp = "waist", tg = "abs", eq = "body weight")
    )

    @Test
    fun `OG1 routine share round-trips single routine and full weekly plan`() {
        val exMap = sampleCatalog.associateBy { it.id }
        val rA = Routine(
            id = "r_a",
            name = "Push Day",
            glyph = "barbell",
            exercises = listOf(
                RoutineExercise(
                    exerciseId = "barbell_bench_press",
                    sets = 4,
                    reps = 8,
                    restSec = 120,
                    prog = "double",
                    repsMin = 6,
                    repsMax = 10,
                    supersetGroup = "A"
                )
            )
        )
        val rB = Routine(
            id = "r_b",
            name = "Legs & Core",
            glyph = "flame",
            exercises = listOf(
                RoutineExercise(exerciseId = "barbell_full_squat", sets = 3, reps = 5, restSec = 180),
                RoutineExercise(exerciseId = "plank", sets = 3, mode = "time", sec = 60, prog = "time")
            )
        )

        val singleCode = RoutineShareEngine.encodeRoutine(rA, exMap)
        assertTrue(singleCode.startsWith(RoutineShareEngine.CODE_PREFIX))
        val singleDecoded = RoutineShareEngine.decode(singleCode, sampleCatalog).getOrThrow()
        assertEquals(1, singleDecoded.routines.size)
        assertEquals("Push Day", singleDecoded.routines.first().name)
        assertEquals("A", singleDecoded.routines.first().exercises.first().supersetGroup)
        assertEquals(120, singleDecoded.routines.first().exercises.first().restSec)

        val planCode = RoutineShareEngine.encodePlan(
            routines = listOf(rA, rB),
            schedule = mapOf(1 to listOf("r_a"), 3 to listOf("r_b")),
            exerciseMap = exMap
        )
        val planDecoded = RoutineShareEngine.decode(planCode, sampleCatalog).getOrThrow()
        assertEquals(2, planDecoded.routines.size)
        assertNotNull(planDecoded.schedule)
        assertEquals(1, planDecoded.schedule!![1]?.size)
        assertEquals(1, planDecoded.schedule!![3]?.size)

        val matrix = RoutineShareEngine.encodeQrMatrix(singleCode)
        assertTrue(matrix.size >= 21)
        assertTrue(matrix.modules.any { it })
    }

    @Test
    fun `ICS calendar export produces valid RFC 5545 VCALENDAR with RRULE and VALARM`() {
        val exMap = sampleCatalog.associateBy { it.id }
        val rA = Routine(
            id = "r_a",
            name = "Full Body A",
            exercises = listOf(RoutineExercise(exerciseId = "barbell_bench_press", sets = 3, reps = 8))
        )
        val ics = RoutineShareEngine.generateScheduleIcs(
            routines = listOf(rA),
            schedule = mapOf(1 to listOf("r_a"), 4 to listOf("r_a")),
            trainingMode = TrainingMode.FIXED_WEEK,
            exerciseMap = exMap,
            reminderHour = 18,
            reminderMinute = 30,
            isEs = true,
            startDate = LocalDate.of(2026, 12, 7),
            weeksCount = 6
        )
        assertTrue(ics.contains("BEGIN:VCALENDAR"))
        assertTrue(ics.contains("BEGIN:VEVENT"))
        assertTrue(ics.contains("RRULE:FREQ=WEEKLY;COUNT=6;BYDAY=MO"))
        assertTrue(ics.contains("RRULE:FREQ=WEEKLY;COUNT=6;BYDAY=TH"))
        assertTrue(ics.contains("BEGIN:VALARM"))
        assertTrue(ics.contains("END:VCALENDAR"))
    }

    @Test
    fun `Strong, Hevy, FitNotes, and Body Weight CSV parsers handle supersets, RPE, units, and manual mapping`() {
        val strongCsv = """
            Date,Workout Name,Duration,Exercise Name,Set Order,Weight,Reps,RPE,Workout Notes
            2026-11-10 18:00:00,Upper A,1h 15m,Barbell Bench Press,W,40,10,6,Great session
            2026-11-10 18:00:00,Upper A,1h 15m,Barbell Bench Press,1,80,8,8.5,Great session
            2026-11-10 18:00:00,Upper A,1h 15m,Barbell Bench Press,D,60,12,9.5,Great session
        """.trimIndent()
        val strongPreview = DataImportParser.previewCsvImport(strongCsv, sampleCatalog, assumePoundsIfGeneric = false)
        assertEquals("Strong CSV", strongPreview.formatDetected)
        assertEquals(1, strongPreview.workouts.size)
        val sets = strongPreview.workouts.first().entries.first().sets
        assertEquals(SetType.WARMUP, sets[0].setType)
        assertEquals(SetType.WORKING, sets[1].setType)
        assertEquals(SetType.DROP, sets[2].setType)
        assertEquals(8.5, sets[1].effort!!, 0.01)

        val hevyCsv = """
            title,start_time,end_time,description,exercise_title,superset_id,set_index,set_type,weight_lbs,reps,rpe
            Push Power,"24 Nov 2024, 18:30","24 Nov 2024, 19:30",Heavy day,Weird Mystery Bench,0,0,failure,220,5,10
        """.trimIndent()
        val hevyPreview = DataImportParser.previewCsvImport(hevyCsv, sampleCatalog, assumePoundsIfGeneric = false)
        assertEquals("Hevy CSV", hevyPreview.formatDetected)
        assertEquals(1, hevyPreview.unmatchedExercises.size)
        assertEquals("A", hevyPreview.workouts.first().entries.first().supersetGroup)
        assertEquals(SetType.FAILURE, hevyPreview.workouts.first().entries.first().sets.first().setType)
        assertTrue(hevyPreview.workouts.first().entries.first().sets.first().weightKg in 99.0..100.5)

        val mapped = DataImportParser.applyExerciseMapping(
            hevyPreview,
            mapOf("Weird Mystery Bench" to sampleCatalog.first())
        )
        assertEquals("barbell_bench_press", mapped.workouts.first().entries.first().exerciseId)

        val fitNotesCsv = """
            Date,Exercise,Category,Weight,Weight Unit,Reps,Distance,Time,Comment
            2026-11-12,Plank,Abs,0,kgs,0,0,01:15,Core burn
        """.trimIndent()
        val fnPreview = DataImportParser.previewCsvImport(fitNotesCsv, sampleCatalog, assumePoundsIfGeneric = false)
        assertEquals("FitNotes CSV", fnPreview.formatDetected)
        assertEquals(75, fnPreview.workouts.first().entries.first().sets.first().sec)
        assertEquals("time", fnPreview.workouts.first().entries.first().mode)

        val bwCsv = """
            Date,Weight,Unit,Note
            2026-11-01,78.4,kg,Morning
            2026-11-08,176.37,lb,Morning lb
        """.trimIndent()
        val bwPreview = DataImportParser.previewCsvImport(bwCsv, sampleCatalog, assumePoundsIfGeneric = false)
        assertEquals("Body Weight CSV", bwPreview.formatDetected)
        assertEquals(2, bwPreview.bodyWeights.size)
        assertEquals(78.4, bwPreview.bodyWeights[0].weightKg, 0.05)
        assertEquals(80.0, bwPreview.bodyWeights[1].weightKg, 0.1)
    }

    @Test
    fun `WorkoutReminderScheduler computes exact next daily and Sunday 17h triggers`() {
        val zone = ZoneId.of("UTC")
        // Monday 2026-12-07 at 10:00 UTC
        val mondayMorning = LocalDateTime.of(2026, 12, 7, 10, 0)
        val sameDayMs = WorkoutReminderScheduler.computeNextTriggerMillis(18, 0, null, mondayMorning, zone)
        val sameDayDt = Instant.ofEpochMilli(sameDayMs).atZone(zone).toLocalDateTime()
        assertEquals(LocalDateTime.of(2026, 12, 7, 18, 0), sameDayDt)

        val nextDayMs = WorkoutReminderScheduler.computeNextTriggerMillis(8, 30, null, mondayMorning, zone)
        val nextDayDt = Instant.ofEpochMilli(nextDayMs).atZone(zone).toLocalDateTime()
        assertEquals(LocalDateTime.of(2026, 12, 8, 8, 30), nextDayDt)

        val sundayMs = WorkoutReminderScheduler.computeNextTriggerMillis(17, 0, DayOfWeek.SUNDAY, mondayMorning, zone)
        val sundayDt = Instant.ofEpochMilli(sundayMs).atZone(zone).toLocalDateTime()
        assertEquals(DayOfWeek.SUNDAY, sundayDt.dayOfWeek)
        assertEquals(LocalDateTime.of(2026, 12, 13, 17, 0), sundayDt)
    }
}
