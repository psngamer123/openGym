package com.example

import com.example.data.model.AppLanguage
import com.example.data.model.ExerciseItem
import com.example.data.model.FreezePolicy
import com.example.data.model.HealthCondition
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.RoutineExercise
import com.example.data.model.SetType
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.AlertSeverity
import com.example.domain.AppTranslations
import com.example.domain.DataImportParser
import com.example.domain.ExerciseHistoryStats
import com.example.domain.ExerciseLocalization
import com.example.domain.ExerciseMediaCatalog
import com.example.domain.ExerciseProgressionCatalog
import com.example.domain.ExerciseSafetyAdvisor
import com.example.domain.ExerciseSearchEngine
import com.example.domain.PlateCalculator
import com.example.domain.ProgressionEngine
import com.example.domain.ProgressionSuggestion
import com.example.domain.QuickLogParser
import com.example.domain.StarterPlans
import com.example.domain.StreakAndStatsCalculator
import com.example.domain.StrengthStandardsEngine
import com.example.domain.StrengthTier
import com.example.domain.WorkoutToolsEngine
import com.example.ui.components.DemoMotionPattern
import com.example.ui.components.MuscleHeatState
import com.example.ui.components.buildLiveSessionMuscleData
import com.example.ui.components.detectMotionPattern
import com.example.ui.viewmodel.ActiveExerciseState
import com.example.ui.viewmodel.ActiveSetState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.util.Locale

class DomainLogicTest {

    @Test
    fun plateCalculator_computesExactPlatesPerSide() {
        val breakdown = PlateCalculator.calculate(
            targetTotalKg = 100.0,
            barWeightKg = 20.0,
            ownedPlatesKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)
        )
        assertEquals(listOf(25.0, 15.0), breakdown.platesPerSideKg)
        assertEquals(100.0, breakdown.actualTotalKg, 0.01)
    }

    @Test
    fun linearProgression_advancesWeightWhenAllRepsHit() {
        val rEx = RoutineExercise(exerciseId = "0025", sets = 3, reps = 8, prog = "linear", incKg = 2.5)
        val pastLog = WorkoutLog(
            id = "w1",
            dateIso = "2026-10-20",
            startTimeMs = 1000L,
            endTimeMs = 2000L,
            routineName = "Push Day",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "0025",
                    exerciseName = "Barbell Bench Press",
                    bodyPart = "chest",
                    targetMuscle = "pectorals",
                    equipment = "barbell",
                    sets = listOf(
                        LoggedSet(weightKg = 80.0, reps = 8, done = true),
                        LoggedSet(weightKg = 80.0, reps = 8, done = true),
                        LoggedSet(weightKg = 80.0, reps = 8, done = true)
                    )
                )
            )
        )
        val history = ProgressionEngine.historyStatsFor("0025", listOf(pastLog))
        val suggestion = ProgressionEngine.computeSuggestion(rEx, history, WeightUnit.KG)
        assertEquals(82.5, suggestion.targetWeightKg, 0.01)
        assertEquals(8, suggestion.targetReps)
    }

    @Test
    fun streakWalk_earnsFreezeAfterFourConsecutiveWeeksAndSurvivesOneMissedWeek() {
        val today = LocalDate.of(2026, 10, 28) // Wednesday
        val logs = listOf(
            WorkoutLog("1", today.minusWeeks(5).toString(), 1, 2, routineName = "A"),
            WorkoutLog("2", today.minusWeeks(4).toString(), 1, 2, routineName = "A"),
            WorkoutLog("3", today.minusWeeks(3).toString(), 1, 2, routineName = "A"),
            WorkoutLog("4", today.minusWeeks(2).toString(), 1, 2, routineName = "A"),
            // Missed week 1 ago -> covered by earned freeze!
            WorkoutLog("5", today.toString(), 1, 2, routineName = "A")
        )
        val streak = StreakAndStatsCalculator.computeWeekStreak(logs, today, weekStart = 1, freezePolicy = FreezePolicy.GENEROUS)
        assertEquals(5, streak.current)
        assertEquals(0, streak.freezes)
        assertTrue(streak.thisWeekDone)
        assertTrue(streak.savedByFreezeThisStreak)
        assertTrue(4 in streak.badges)

        val noFreezeStreak = StreakAndStatsCalculator.computeWeekStreak(logs, today, weekStart = 1, freezePolicy = FreezePolicy.NONE)
        assertEquals(1, noFreezeStreak.current)
        assertEquals(0, noFreezeStreak.maxFreezes)
    }

    @Test
    fun exerciseProgressionCatalog_resolvesPushUpRegressionsAndProgressions() {
        val incline = ExerciseItem("0493", "incline push-up", "chest", "pectorals", "body weight")
        val knee = ExerciseItem("3211", "kneeling push-up (male)", "chest", "pectorals", "body weight")
        val normal = ExerciseItem("0662", "push-up", "chest", "pectorals", "body weight")
        val decline = ExerciseItem("0279", "decline push-up", "chest", "pectorals", "body weight")
        val all = listOf(incline, knee, normal, decline)
        val map = all.associateBy { it.id }

        val path = ExerciseProgressionCatalog.getVariationPath(normal, map, all)
        assertEquals("3211", path.easierOption?.id)
        assertEquals("0279", path.harderOption?.id)

        val easierList = ExerciseProgressionCatalog.getEasierCandidates(normal, map, all)
        assertTrue(easierList.any { it.id == "3211" })
        assertTrue(easierList.any { it.id == "0493" })
    }

    @Test
    fun dataImportParser_parsesCsvWorkoutsAndMatchesCatalog() {
        val csv = """
            date,routine,exercise,set_index,weight_kg,reps,sec,is_warmup
            2026-10-15,Push Day,Push-Up,1,0,15,0,false
            2026-10-15,Push Day,Barbell Bench Press,1,80.0,8,0,false
        """.trimIndent()
        val catalog = listOf(
            ExerciseItem("0662", "push-up", "chest", "pectorals", "body weight"),
            ExerciseItem("0025", "barbell bench press", "chest", "pectorals", "barbell")
        )
        val result = DataImportParser.parseCsvWorkouts(csv, catalog)
        assertEquals(1, result.workouts.size)
        assertEquals(2, result.totalSetsImported)
        assertEquals("0662", result.workouts.first().entries[0].exerciseId)
        assertEquals("0025", result.workouts.first().entries[1].exerciseId)
        assertEquals(640.0, result.workouts.first().totalVolumeKg, 0.01)
    }

    @Test
    fun timedExerciseRecord_flagsLongestHoldPr() {
        val flags = ProgressionEngine.evaluateSetRecords(
            set = LoggedSet(reps = 0, sec = 65, done = true),
            priorBest = ExerciseHistoryStats(bestSec = 50),
            sessionPriorSets = emptyList()
        )
        assertTrue(flags.isLongestHold)
    }

    @Test
    fun quickLogParser_parsesSpanishAliasesAndMultiSetNotes() {
        val catalog = listOf(
            ExerciseItem("0025", "barbell bench press", "chest", "pectorals", "barbell"),
            ExerciseItem("3211", "kneeling push-up (male)", "chest", "pectorals", "body weight"),
            ExerciseItem("0463", "front plank", "waist", "abs", "body weight", defaultMode = "time")
        )
        val log = QuickLogParser.parse(
            rawNotes = "Press banca 80x8, 75x10\nFlexiones de rodillas 3x12\nPlancha 60s, 45s",
            dateIso = "2026-11-01",
            routineName = "Rápido",
            allExercises = catalog,
            defaultUnit = WeightUnit.KG
        )
        assertNotNull(log)
        assertEquals(3, log!!.entries.size)
        assertEquals("0025", log.entries[0].exerciseId)
        assertEquals(2, log.entries[0].sets.size)
        assertEquals("3211", log.entries[1].exerciseId)
        assertEquals(3, log.entries[1].sets.size)
        assertEquals("time", log.entries[2].mode)
        assertEquals(60, log.entries[2].sets[0].sec)
    }

    @Test
    fun plateCalculator_snapsDumbbellWeightToRackStepAndMax() {
        val snapped = PlateCalculator.snapDumbbellWeight(weightKg = 23.0, dumbbellMaxKg = 40.0, dumbbellStepKg = 2.0)
        assertEquals(24.0, snapped, 0.01)
        val capped = PlateCalculator.snapDumbbellWeight(weightKg = 55.0, dumbbellMaxKg = 40.0, dumbbellStepKg = 2.5)
        assertEquals(40.0, capped, 0.01)
    }

    @Test
    fun safetyAdvisor_protectsYouthGrowthAndComputesLowWeightCap() {
        val deadlift = ExerciseItem("0032", "barbell deadlift", "upper legs", "glutes", "barbell")
        val bridge = ExerciseItem("2471", "glute bridge", "upper legs", "glutes", "body weight")
        val all = listOf(deadlift, bridge)
        val settings = UserSettings(
            ageYears = 10,
            heightCm = 140.0,
            profileWeightKg = 35.0
        )

        val guidance = ExerciseSafetyAdvisor.buildGuidance(
            exercise = deadlift,
            settings = settings,
            bodyWeights = emptyList(),
            exerciseMap = all.associateBy { it.id },
            allExercises = all,
            isEs = true
        )

        assertEquals(AlertSeverity.AVOID, guidance.highestSeverity)
        assertNotNull(guidance.safeLimit.recommendedMaxLoadKg)
        assertTrue(guidance.safeLimit.recommendedMaxLoadKg!! <= 12.5)
        assertTrue(guidance.medicalAlerts.any { "10 años" in it.title })
        assertEquals("2471", guidance.safeAlternative?.id)
    }

    @Test
    fun safetyAdvisor_flagsSeniorHeartAndKneePainWithSafeAlternative() {
        val squat = ExerciseItem("0043", "barbell full squat", "upper legs", "quads", "barbell")
        val bwSquat = ExerciseItem("1197", "bodyweight squat", "upper legs", "quads", "body weight")
        val gluteBridge = ExerciseItem("2471", "glute bridge", "upper legs", "glutes", "body weight")
        val all = listOf(squat, bwSquat, gluteBridge)
        val settings = UserSettings(
            ageYears = 80,
            heightCm = 168.0,
            profileWeightKg = 72.0,
            healthConditions = setOf(HealthCondition.HEART_CONDITION, HealthCondition.KNEE_PAIN)
        )

        val guidance = ExerciseSafetyAdvisor.buildGuidance(
            exercise = squat,
            settings = settings,
            bodyWeights = emptyList(),
            exerciseMap = all.associateBy { it.id },
            allExercises = all,
            isEs = true
        )

        assertEquals(AlertSeverity.AVOID, guidance.highestSeverity)
        assertTrue(guidance.medicalAlerts.any { it.condition == HealthCondition.HEART_CONDITION })
        assertTrue(guidance.medicalAlerts.any { it.condition == HealthCondition.KNEE_PAIN })
        assertEquals("2471", guidance.safeAlternative?.id)
    }

    @Test
    fun spanishLocalization_translatesProgressionStarterPlansAndExercises() {
        val rEx = RoutineExercise(exerciseId = "0025", sets = 3, reps = 8, prog = "linear", incKg = 2.5)
        val pastLog = WorkoutLog(
            id = "w_es",
            dateIso = "2026-10-20",
            startTimeMs = 1000L,
            endTimeMs = 2000L,
            routineName = "Empuje",
            entries = listOf(
                LoggedExercise(
                    exerciseId = "0025",
                    exerciseName = "Press de banca con barra",
                    bodyPart = "chest",
                    targetMuscle = "pectorals",
                    equipment = "barbell",
                    sets = listOf(
                        LoggedSet(weightKg = 80.0, reps = 8, done = true),
                        LoggedSet(weightKg = 80.0, reps = 8, done = true),
                        LoggedSet(weightKg = 80.0, reps = 8, done = true)
                    )
                )
            )
        )
        val history = ProgressionEngine.historyStatsFor("0025", listOf(pastLog))
        val suggestion = ProgressionEngine.computeSuggestion(rEx, history, WeightUnit.KG, isEs = true)
        assertEquals("Progresión lineal", suggestion.headline)
        assertEquals(82.5, suggestion.targetWeightKg, 0.01)

        val pushUp = ExerciseItem("0662", "push-up", "chest", "pectorals", "body weight")
        assertEquals("Flexiones clásicas", ExerciseLocalization.exerciseName(pushUp, isEs = true))
        assertEquals("Empuje, Tirón, Pierna", StarterPlans.byKey("ppl").localizedTitle(isEs = true))
    }

    @Test
    fun workoutToolsEngine_generatesWarmupRampDeloadDropSetAndSummary() {
        val ramp = WorkoutToolsEngine.generateWarmupRamp(
            workingWeightKg = 100.0,
            barWeightKg = 20.0,
            percents = listOf(50, 70, 85)
        )
        assertEquals(3, ramp.size)
        assertEquals(50.0, ramp[0].weightKg, 0.01)
        assertEquals(5, ramp[0].reps)
        assertEquals(70.0, ramp[1].weightKg, 0.01)
        assertEquals(3, ramp[1].reps)
        assertEquals(85.0, ramp[2].weightKg, 0.01)
        assertEquals(1, ramp[2].reps)

        assertEquals(80.0, WorkoutToolsEngine.applyDeloadWeight(100.0, 80), 0.01)
        assertEquals(65.0, WorkoutToolsEngine.computeDropSetWeight(80.0), 0.01)

        val log = WorkoutLog(
            id = "share_1",
            dateIso = "2026-12-07",
            startTimeMs = 0L,
            endTimeMs = 2400_000L,
            routineName = "Empuje",
            totalVolumeKg = 1450.0,
            totalSets = 3,
            entries = listOf(
                LoggedExercise(
                    exerciseId = "0025",
                    exerciseName = "Barbell Bench Press",
                    bodyPart = "chest",
                    targetMuscle = "pectorals",
                    equipment = "barbell",
                    supersetGroup = "A",
                    sets = listOf(
                        LoggedSet(weightKg = 50.0, reps = 5, done = true, isWarmup = true, setType = SetType.WARMUP),
                        LoggedSet(weightKg = 80.0, reps = 8, done = true, setType = SetType.WORKING),
                        LoggedSet(weightKg = 65.0, reps = 10, done = true, setType = SetType.DROP)
                    )
                ),
                LoggedExercise(
                    exerciseId = "run_1",
                    exerciseName = "Treadmill Run",
                    bodyPart = "cardio",
                    targetMuscle = "cardiovascular system",
                    equipment = "leverage machine",
                    mode = "cardio",
                    sets = listOf(
                        LoggedSet(sec = 1200, speedKmh = 9.0, distanceKm = 3.0, done = true)
                    )
                )
            )
        )
        val summaryEs = WorkoutToolsEngine.formatShareableSummary(log, WeightUnit.KG, isEs = true)
        assertTrue("[SS A]" in summaryEs)
        assertTrue("[C]" in summaryEs)
        assertTrue("[D]" in summaryEs)
        assertTrue("20m" in summaryEs)
        assertTrue("9.0 km/h" in summaryEs)
        assertTrue("3.00 km" in summaryEs)
    }

    @Test
    fun appTranslations_supportsAll25OpenGymLanguagesAndRtl() {
        assertTrue(AppLanguage.entries.size >= 25)
        assertTrue(AppLanguage.AR.isRtl)
        assertTrue(AppLanguage.FA.isRtl)
        assertFalse(AppLanguage.ES.isRtl)
        assertEquals(AppLanguage.PT_BR, AppTranslations.resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("pt-BR")))
        assertEquals(AppLanguage.ZH_TW, AppTranslations.resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.forLanguageTag("zh-TW")))
        assertEquals(AppLanguage.JA, AppTranslations.resolveEffectiveLanguage(AppLanguage.SYSTEM, Locale.JAPANESE))
        assertEquals("Empezar", AppTranslations.translate("Start", "Empezar", AppLanguage.ES))
        assertEquals("Configurações", AppTranslations.translate("Settings", "Configuración", AppLanguage.PT_BR))
        assertEquals("Definições", AppTranslations.translate("Settings", "Configuración", AppLanguage.PT))
        assertEquals("Démarrer", AppTranslations.translate("Start", "Empezar", AppLanguage.FR))
        assertEquals("ابدأ", AppTranslations.translate("Start", "Empezar", AppLanguage.AR))
        assertEquals("開始", AppTranslations.translate("Start", "Empezar", AppLanguage.JA))
    }

    @Test
    fun motionPatternDetector_mapsExpanded72ExerciseGifLibrary() {
        assertEquals(DemoMotionPattern.AB_WHEEL, detectMotionPattern("ab wheel rollout", "waist", "reps"))
        assertEquals(DemoMotionPattern.FACE_PULL, detectMotionPattern("cable face pull", "back", "reps"))
        assertEquals(DemoMotionPattern.BULGARIAN_SPLIT_SQUAT, detectMotionPattern("bulgarian split squat", "upper legs", "reps"))
        assertEquals(DemoMotionPattern.KETTLEBELL_SWING, detectMotionPattern("kettlebell swing", "upper legs", "reps"))
        assertEquals(DemoMotionPattern.CABLE_PUSHDOWN, detectMotionPattern("cable tricep pushdown", "upper arms", "reps"))
        assertEquals(DemoMotionPattern.BURPEE, detectMotionPattern("burpee", "cardio", "reps"))
        assertEquals(DemoMotionPattern.CYCLING, detectMotionPattern("stationary bike", "cardio", "cardio"))
        assertEquals(DemoMotionPattern.INCLINE_BENCH_PRESS, detectMotionPattern("incline barbell bench press", "chest", "reps"))
        assertEquals(DemoMotionPattern.HANGING_LEG_RAISE, detectMotionPattern("hanging leg raise", "waist", "reps"))
        assertEquals(DemoMotionPattern.CHILD_POSE, detectMotionPattern("child's pose", "back", "time"))
        assertEquals(DemoMotionPattern.CAT_COW, detectMotionPattern("cat-cow stretch", "back", "reps"))
        assertEquals(DemoMotionPattern.LANDMINE_PRESS, detectMotionPattern("landmine press", "shoulders", "reps"))
        assertEquals(DemoMotionPattern.BATTLE_ROPES, detectMotionPattern("battle ropes alternating waves", "cardio", "time"))
        assertEquals(DemoMotionPattern.WOODCHOPPER, detectMotionPattern("cable woodchopper", "waist", "reps"))
        assertEquals(DemoMotionPattern.PISTOL_SQUAT, detectMotionPattern("pistol squat", "upper legs", "reps"))
        assertTrue(DemoMotionPattern.entries.size >= 70)
    }

    @Test
    fun smartSearchEngine_expandsGymShorthandAndToleratesTypos() {
        val catalog = listOf(
            ExerciseItem("1", "romanian deadlift", "upper legs", "hamstrings", "barbell"),
            ExerciseItem("2", "barbell overhead press", "shoulders", "delts", "barbell"),
            ExerciseItem("3", "barbell full squat", "upper legs", "quads", "barbell"),
            ExerciseItem("4", "child's pose", "back", "spine", "body weight", cat = "yoga")
        )
        assertEquals("1", ExerciseSearchEngine.search("rdl", catalog, isEs = false).firstOrNull()?.id)
        assertEquals("2", ExerciseSearchEngine.search("ohp", catalog, isEs = false).firstOrNull()?.id)
        assertEquals("3", ExerciseSearchEngine.search("sqaut", catalog, isEs = false).firstOrNull()?.id)
        assertEquals("4", ExerciseSearchEngine.search("yoga", catalog, isEs = true).firstOrNull()?.id)

        val suggestions = ExerciseSearchEngine.suggestClosest("dedlift", catalog, isEs = false)
        assertTrue(suggestions.isNotEmpty())
    }

    @Test
    fun strengthStandardsEngine_evaluatesTiersAndStructuralBalance() {
        val bench = ExerciseItem("0025", "barbell bench press", "chest", "pectorals", "barbell")
        val row = ExerciseItem("0027", "barbell bent over row", "back", "upper back", "barbell")
        val squat = ExerciseItem("0043", "barbell full squat", "upper legs", "quads", "barbell")
        val deadlift = ExerciseItem("0032", "barbell deadlift", "upper legs", "glutes", "barbell")
        val map = listOf(bench, row, squat, deadlift).associateBy { it.id }

        val log = WorkoutLog(
            id = "str_1",
            dateIso = "2026-12-07",
            startTimeMs = 1L,
            endTimeMs = 2L,
            routineName = "Strength",
            entries = listOf(
                LoggedExercise("0025", bench.displayName, bench.bp, bench.tg, bench.eq, sets = listOf(LoggedSet(weightKg = 100.0, reps = 1, done = true))),
                LoggedExercise("0027", row.displayName, row.bp, row.tg, row.eq, sets = listOf(LoggedSet(weightKg = 90.0, reps = 1, done = true))),
                LoggedExercise("0043", squat.displayName, squat.bp, squat.tg, squat.eq, sets = listOf(LoggedSet(weightKg = 140.0, reps = 1, done = true))),
                LoggedExercise("0032", deadlift.displayName, deadlift.bp, deadlift.tg, deadlift.eq, sets = listOf(LoggedSet(weightKg = 170.0, reps = 1, done = true)))
            )
        )

        val profile = StrengthStandardsEngine.evaluate(listOf(log), map, bodyWeightKg = 80.0)
        assertEquals(StrengthTier.INTERMEDIATE, profile.lifts.first { it.id == "bench" }.tier)
        assertEquals(StrengthTier.ADVANCED, profile.lifts.first { it.id == "squat" }.tier)
        assertEquals(2, profile.balances.size)
        assertTrue(profile.balances.all { it.isBalanced })
    }

    @Test
    fun exerciseMediaCatalog_resolvesRealStudioFramesAndDefersSpecialtyMovesToVectorDemos() {
        val squat = ExerciseItem("0043", "barbell full squat", "upper legs", "quads", "barbell")
        val bench = ExerciseItem("0025", "barbell bench press", "chest", "pectorals", "barbell")
        val deadlift = ExerciseItem("0032", "barbell deadlift", "upper legs", "glutes", "barbell")
        val muayThai = ExerciseItem("og_muay_thai_roundhouse", "muay thai roundhouse kick", "upper legs", "glutes", "body weight")
        val pilates = ExerciseItem("og_pilates_hundred", "pilates hundred", "waist", "abs", "body weight")

        val squatMedia = ExerciseMediaCatalog.resolveMedia(squat)
        assertNotNull(squatMedia)
        assertTrue(squatMedia!!.frame0Url.contains("free-exercise-db"))
        assertTrue(squatMedia.frame1Url.endsWith("/1.jpg"))

        assertNotNull(ExerciseMediaCatalog.resolveMedia(bench))
        assertNotNull(ExerciseMediaCatalog.resolveMedia(deadlift))

        // Every exercise resolves to a verified real-person studio demo by default (no stick figures outside)
        assertNotNull(ExerciseMediaCatalog.resolveMedia(muayThai))
        assertNotNull(ExerciseMediaCatalog.resolveMedia(pilates))
    }

    @Test
    fun motionPatternDetector_mapsMuayThaiCalisthenicsAndPilatesPack() {
        assertEquals(DemoMotionPattern.MUAY_THAI_KICK, detectMotionPattern("muay thai roundhouse kick", "upper legs", "reps"))
        assertEquals(DemoMotionPattern.MUAY_THAI_KICK, detectMotionPattern("muay thai teep push kick", "upper legs", "reps"))
        assertEquals(DemoMotionPattern.MUAY_THAI_KNEE, detectMotionPattern("muay thai clinch knee strikes", "cardio", "reps"))
        assertEquals(DemoMotionPattern.SHADOWBOXING, detectMotionPattern("shadowboxing combinations", "cardio", "time"))
        assertEquals(DemoMotionPattern.HANDSTAND_PUSHUP, detectMotionPattern("wall handstand push-up", "shoulders", "reps"))
        assertEquals(DemoMotionPattern.L_SIT, detectMotionPattern("parallettes l-sit hold", "waist", "time"))
        assertEquals(DemoMotionPattern.BIRD_DOG, detectMotionPattern("bird dog", "back", "reps"))
        assertEquals(DemoMotionPattern.CLAMSHELL, detectMotionPattern("clamshell", "upper legs", "reps"))
        assertTrue(DemoMotionPattern.entries.size >= 79)

        val thaiItem = ExerciseItem("og_muay_thai_roundhouse", "muay thai roundhouse kick", "upper legs", "glutes", "body weight")
        assertEquals("Patada circular de Muay Thai", ExerciseLocalization.exerciseName(thaiItem, isEs = true))
    }

    @Test
    fun liveSessionMuscleData_separatesWorkedVsUpcomingMusclesAndCountsSets() {
        val squatItem = ExerciseItem("0043", "barbell full squat", "upper legs", "quads", "barbell", sec = listOf("glutes"))
        val curlItem = ExerciseItem("0031", "barbell curl", "upper arms", "biceps", "barbell")
        val map = listOf(squatItem, curlItem).associateBy { it.id }
        val dummySuggestion = ProgressionSuggestion(
            headline = "Linear",
            rationale = "Start",
            targetWeightKg = 80.0,
            targetReps = 8,
            targetSec = 0,
            targetSets = 3
        )
        val dummyHistory = ExerciseHistoryStats()

        val activeExercises = listOf(
            ActiveExerciseState(
                exerciseId = "0043",
                exerciseName = "Barbell Full Squat",
                bodyPart = "upper legs",
                targetMuscle = "quads",
                equipment = "barbell",
                mode = "reps",
                isBodyweight = false,
                isPerSide = false,
                restSec = 120,
                planSummary = "3 × 8",
                suggestion = dummySuggestion,
                history = dummyHistory,
                substituteIds = emptyList(),
                note = "",
                sets = listOf(
                    ActiveSetState(weightKg = 80.0, reps = 8, done = true),
                    ActiveSetState(weightKg = 80.0, reps = 8, done = false),
                    ActiveSetState(weightKg = 80.0, reps = 8, done = false)
                )
            ),
            ActiveExerciseState(
                exerciseId = "0031",
                exerciseName = "Barbell Curl",
                bodyPart = "upper arms",
                targetMuscle = "biceps",
                equipment = "barbell",
                mode = "reps",
                isBodyweight = false,
                isPerSide = false,
                restSec = 90,
                planSummary = "2 × 10",
                suggestion = dummySuggestion,
                history = dummyHistory,
                substituteIds = emptyList(),
                note = "",
                sets = listOf(
                    ActiveSetState(weightKg = 30.0, reps = 10, done = false),
                    ActiveSetState(weightKg = 30.0, reps = 10, done = false)
                )
            )
        )

        val (states, breakdown) = buildLiveSessionMuscleData(activeExercises, map)
        assertEquals(MuscleHeatState.PRIMARY, states["quads"])
        assertEquals(MuscleHeatState.UPCOMING, states["biceps"])
        val quadsRow = breakdown.first { it.muscleKey == "quads" }
        assertEquals(1, quadsRow.workedSets)
        assertEquals(3, quadsRow.plannedSets)
        val bicepsRow = breakdown.first { it.muscleKey == "biceps" }
        assertEquals(0, bicepsRow.workedSets)
        assertEquals(2, bicepsRow.plannedSets)
    }
}
