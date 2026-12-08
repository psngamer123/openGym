package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.BodyMeasurementEntry
import com.example.data.model.BodyWeightEntry
import com.example.data.model.DEFAULT_HOME_MODULES
import com.example.data.model.DEFAULT_STATS_MODULES
import com.example.data.model.EffortScale
import com.example.data.model.ExerciseItem
import com.example.data.model.ExercisePreference
import com.example.data.model.FreezePolicy
import com.example.data.model.GymProfile
import com.example.data.model.CURRENT_WHATS_NEW_VERSION
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.ModulePreset
import com.example.data.model.ProgressPhotoAngle
import com.example.data.model.ProgressPhotoEntry
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.SeasonalThemeMode
import com.example.data.model.SetType
import com.example.data.model.TrainingMode
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutViewMode
import com.example.data.repository.ExerciseCatalogRepository
import com.example.data.repository.GymRepository
import com.example.domain.ChallengeProgress
import com.example.domain.CsvImportResult
import com.example.domain.DataImportParser
import com.example.domain.DecodedRoutineShare
import com.example.domain.ExerciseHistoryStats
import com.example.domain.LocalMediaStore
import com.example.domain.MuscleFatigueEngine
import com.example.domain.MuscleFatigueStatus
import com.example.domain.MuscleSummary
import com.example.domain.PlateCalculator
import com.example.domain.ProgressionEngine
import com.example.domain.ProgressionSuggestion
import com.example.domain.QuickLogParser
import com.example.domain.RecoveryInsight
import com.example.domain.SetRecordFlags
import com.example.domain.StreakAndStatsCalculator
import com.example.domain.WeekStreakInfo
import com.example.domain.WorkoutHistoryEditorEngine
import com.example.domain.WorkoutToolsEngine
import com.example.firebase.AiCoachRepository
import com.example.firebase.AiCoachUiState
import com.example.firebase.AiGeneratedPlan
import com.example.firebase.AiPlanRequest
import com.example.firebase.CloudAccountInfo
import com.example.firebase.CloudSyncRepository
import com.example.firebase.authStateFlow
import com.example.firebase.toCloudAccountInfo
import com.example.notifications.RestTimerActionBus
import com.example.notifications.RestTimerCommand
import com.example.notifications.RestTimerNotificationController
import com.example.notifications.WorkoutReminderScheduler
import com.example.ui.components.CloudSyncUiState
import com.example.widget.WidgetSnapshot
import com.example.widget.WidgetStateStore
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale
import java.util.UUID

data class ActiveSetState(
    val id: String = UUID.randomUUID().toString(),
    val weightKg: Double = 0.0,
    val reps: Int = 10,
    val sec: Int = 45,
    val speedKmh: Double = 0.0,
    val distanceKm: Double = 0.0,
    val effort: Double? = null,
    val done: Boolean = false,
    val isWarmup: Boolean = false,
    val setType: SetType = SetType.WORKING,
    val records: SetRecordFlags = SetRecordFlags()
)

data class ActiveExerciseState(
    val exerciseId: String,
    val exerciseName: String,
    val bodyPart: String,
    val targetMuscle: String,
    val equipment: String,
    val mode: String,
    val isBodyweight: Boolean,
    val isPerSide: Boolean,
    val restSec: Int?,
    val planSummary: String,
    val suggestion: ProgressionSuggestion,
    val history: ExerciseHistoryStats,
    val substituteIds: List<String>,
    val note: String,
    val supersetGroup: String? = null,
    val sets: List<ActiveSetState>
)

data class ActiveWorkoutState(
    val routineId: String?,
    val routineName: String,
    val startTimeMs: Long,
    val elapsedSec: Long = 0L,
    val exercises: List<ActiveExerciseState> = emptyList(),
    val currentExerciseIndex: Int = 0,
    val restRemainingSec: Int = 0,
    val restTotalSec: Int = 0,
    val restPaused: Boolean = false,
    val restFlashSignal: Int = 0,
    val isDeloadSession: Boolean = false,
    val showSummaryBanner: String? = null
) {
    val completedSetsCount: Int
        get() = exercises.sumOf { ex -> ex.sets.count { it.done && !it.isWarmup } }

    val totalWorkSetsCount: Int
        get() = exercises.sumOf { ex -> ex.sets.count { !it.isWarmup } }

    val liveVolumeKg: Double
        get() = exercises.sumOf { ex ->
            ex.sets.filter { it.done && !it.isWarmup }.sumOf { it.weightKg * it.reps }
        }
}

data class HomeUiState(
    val today: LocalDate = LocalDate.now(),
    val selectedWeekOffset: Int = 0,
    val selectedDate: LocalDate = LocalDate.now(),
    val routines: List<Routine> = emptyList(),
    val schedule: Map<Int, List<String>> = emptyMap(),
    val workouts: List<WorkoutLog> = emptyList(),
    val bodyWeights: List<BodyWeightEntry> = emptyList(),
    val bodyMeasurements: List<BodyMeasurementEntry> = emptyList(),
    val progressPhotos: List<ProgressPhotoEntry> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val exercises: List<ExerciseItem> = emptyList(),
    val exerciseMap: Map<String, ExerciseItem> = emptyMap(),
    val weekStreak: WeekStreakInfo = StreakAndStatsCalculator.computeWeekStreak(emptyList(), LocalDate.now(), 1),
    val challenges: List<ChallengeProgress> = emptyList(),
    val muscleSummaries: List<MuscleSummary> = emptyList(),
    val muscleFatigueStatuses: List<MuscleFatigueStatus> = emptyList(),
    val recoveryInsight: RecoveryInsight? = null,
    val recoveryDismissed: Boolean = false,
    val challengesDismissed: Boolean = false,
    val isCatalogReady: Boolean = false,
    val hasLoadedSettings: Boolean = false
)

class MainViewModel(
    private val appContext: Context,
    private val gymRepository: GymRepository,
    private val catalogRepository: ExerciseCatalogRepository
) : ViewModel() {

    private val selectedWeekOffset = MutableStateFlow(0)
    private val selectedDate = MutableStateFlow(LocalDate.now())
    private val recoveryDismissed = MutableStateFlow(false)
    private val challengesDismissed = MutableStateFlow(false)

    private val _activeWorkout = MutableStateFlow<ActiveWorkoutState?>(null)
    val activeWorkout: StateFlow<ActiveWorkoutState?> = _activeWorkout.asStateFlow()

    private val _isWorkoutSheetOpen = MutableStateFlow(false)
    val isWorkoutSheetOpen: StateFlow<Boolean> = _isWorkoutSheetOpen.asStateFlow()

    private val _lastCompletedWorkout = MutableStateFlow<WorkoutLog?>(null)
    val lastCompletedWorkout: StateFlow<WorkoutLog?> = _lastCompletedWorkout.asStateFlow()

    private val cloudSyncRepository by lazy { CloudSyncRepository(appContext) }
    private val aiCoachRepository by lazy { AiCoachRepository() }

    private val _cloudAccount = MutableStateFlow<CloudAccountInfo?>(
        runCatching { Firebase.auth.currentUser?.toCloudAccountInfo() }.getOrNull()
    )
    val cloudAccount: StateFlow<CloudAccountInfo?> = _cloudAccount.asStateFlow()

    private val _cloudSyncState = MutableStateFlow<CloudSyncUiState>(CloudSyncUiState.Idle)
    val cloudSyncState: StateFlow<CloudSyncUiState> = _cloudSyncState.asStateFlow()

    private val _aiCoachState = MutableStateFlow<AiCoachUiState>(AiCoachUiState.Idle)
    val aiCoachState: StateFlow<AiCoachUiState> = _aiCoachState.asStateFlow()

    fun dismissCompletedWorkoutSummary() {
        _lastCompletedWorkout.value = null
    }

    private var tickerJob: Job? = null
    private var lastSyncedReminderKey: String? = null

    private val baseDataFlow = combine(
        gymRepository.routines,
        gymRepository.schedule,
        gymRepository.workoutLogs,
        gymRepository.bodyWeights,
        gymRepository.bodyMeasurements,
        gymRepository.progressPhotos
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        BaseDataTuple(
            routines = arr[0] as List<Routine>,
            schedule = arr[1] as Map<Int, List<String>>,
            workouts = arr[2] as List<WorkoutLog>,
            weights = arr[3] as List<BodyWeightEntry>,
            measurements = arr[4] as List<BodyMeasurementEntry>,
            progressPhotos = arr[5] as List<ProgressPhotoEntry>
        )
    }

    private val metaFlow = combine(
        gymRepository.settings,
        catalogRepository.allExercises,
        selectedWeekOffset,
        selectedDate,
        recoveryDismissed,
        challengesDismissed
    ) { arr ->
        @Suppress("UNCHECKED_CAST")
        MetaTuple(
            settings = arr[0] as UserSettings,
            exercises = arr[1] as List<ExerciseItem>,
            weekOffset = arr[2] as Int,
            selectedDate = arr[3] as LocalDate,
            recoveryDismissed = arr[4] as Boolean,
            challengesDismissed = arr[5] as Boolean
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(baseDataFlow, metaFlow) { base, meta ->
        val today = LocalDate.now()
        val nowMs = System.currentTimeMillis()
        val exMap = meta.exercises.associateBy { it.id }
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(meta.settings.language)
        val streak = StreakAndStatsCalculator.computeWeekStreak(
            workouts = base.workouts,
            today = today,
            weekStart = meta.settings.weekStart,
            freezePolicy = meta.settings.freezePolicy
        )
        val challenges = StreakAndStatsCalculator.computeMonthlyChallenges(
            workouts = base.workouts,
            bodyWeights = base.weights,
            settings = meta.settings,
            today = today,
            isEs = isEs
        )
        val muscles = StreakAndStatsCalculator.computeMuscleSummaries(base.workouts, today)
        val fatigueStatuses = MuscleFatigueEngine.compute(
            workouts = base.workouts,
            nowMs = nowMs,
            exerciseMap = exMap
        )

        val todayRoutineIds = resolveTodayRoutineIds(base.routines, base.schedule, meta.settings, today)
        val todayRoutines = todayRoutineIds.mapNotNull { id -> base.routines.firstOrNull { it.id == id } }
        val todayBodyParts = todayRoutines.flatMap { r ->
            r.exercises.mapNotNull { exMap[it.exerciseId]?.bp?.lowercase() }
        }.toSet()

        val recovery = StreakAndStatsCalculator.computeRecoveryInsight(
            workouts = base.workouts,
            today = today,
            todayRoutineBodyParts = todayBodyParts,
            isEs = isEs
        )

        HomeUiState(
            today = today,
            selectedWeekOffset = meta.weekOffset,
            selectedDate = meta.selectedDate,
            routines = base.routines,
            schedule = base.schedule,
            workouts = base.workouts,
            bodyWeights = base.weights,
            bodyMeasurements = base.measurements,
            progressPhotos = base.progressPhotos,
            settings = meta.settings,
            exercises = meta.exercises,
            exerciseMap = exMap,
            weekStreak = streak,
            challenges = challenges,
            muscleSummaries = muscles,
            muscleFatigueStatuses = fatigueStatuses,
            recoveryInsight = recovery,
            recoveryDismissed = meta.recoveryDismissed,
            challengesDismissed = meta.challengesDismissed,
            isCatalogReady = meta.exercises.isNotEmpty(),
            hasLoadedSettings = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    init {
        viewModelScope.launch {
            runCatching {
                Firebase.auth.authStateFlow().collect { user ->
                    _cloudAccount.value = user?.toCloudAccountInfo()
                }
            }
        }
        viewModelScope.launch {
            runCatching { catalogRepository.ensureLoaded() }
            runCatching { gymRepository.ensureStarterPlanIfNeeded() }
        }
        // Listen for lock-screen / notification shade rest timer button actions (+15s, Skip)
        viewModelScope.launch {
            RestTimerActionBus.commands.collect { cmd ->
                when (cmd) {
                    RestTimerCommand.ADD_15_SEC -> adjustRestTimer(15)
                    RestTimerCommand.SKIP -> skipRestTimer()
                }
            }
        }
        // Keep Home Screen widgets and scheduled reminders synced with current state
        viewModelScope.launch {
            uiState.collect { state ->
                if (!state.isCatalogReady && state.routines.isEmpty()) return@collect
                runCatching {
                    val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
                    val todayIds = resolveTodayRoutineIds(state.routines, state.schedule, state.settings, state.today)
                    val todayRoutines = todayIds.mapNotNull { id -> state.routines.firstOrNull { it.id == id } }
                    val first = todayRoutines.firstOrNull()
                    val title = first?.let { todayRoutines.joinToString(" + ") { r -> r.name } }
                        ?: if (isEs) "Día de descanso" else "Rest day"
                    val subtitle = if (first != null) {
                        val exCount = todayRoutines.sumOf { it.exercises.size }
                        val setCount = todayRoutines.sumOf { r -> r.exercises.sumOf { it.sets } }
                        if (isEs) "$exCount ejercicios · $setCount series" else "$exCount exercises · $setCount sets"
                    } else {
                        if (isEs) "Recupera o elige una rutina en openGym" else "Recover or pick a routine in openGym"
                    }
                    WidgetStateStore.save(
                        appContext,
                        WidgetSnapshot(
                            streakWeeks = state.weekStreak.current,
                            freezesLeft = state.weekStreak.freezes,
                            checkedInToday = state.today.toString() in state.settings.checkinDates,
                            todayDateIso = state.today.toString(),
                            todayRoutineId = first?.id,
                            todayRoutineName = title,
                            todayRoutineSubtitle = subtitle,
                            isEs = isEs
                        )
                    )
                    WidgetStateStore.refreshAllWidgets(appContext)

                    val reminderKey = "${state.settings.workoutRemindersEnabled}|${state.settings.reminderHour}|${state.settings.reminderMinute}|${state.settings.sundayStreakRescueEnabled}"
                    if (reminderKey != lastSyncedReminderKey) {
                        lastSyncedReminderKey = reminderKey
                        WorkoutReminderScheduler.syncReminders(appContext, state.settings)
                    }
                }
            }
        }
    }

    fun resolveTodayRoutineIds(
        routines: List<Routine>,
        schedule: Map<Int, List<String>>,
        settings: UserSettings,
        date: LocalDate
    ): List<String> {
        settings.scheduleOverrides[date.toString()]?.let { overrideIds ->
            return overrideIds.filter { id -> routines.any { it.id == id } }
        }
        return if (settings.trainingMode == TrainingMode.ROTATION) {
            val seq = settings.rotationRoutineIds.filter { id -> routines.any { it.id == id } }
            if (seq.isEmpty()) emptyList()
            else listOf(seq[settings.rotationIndex.mod(seq.size)])
        } else {
            schedule[date.dayOfWeek.value] ?: emptyList()
        }
    }

    fun shiftWeek(delta: Int) {
        selectedWeekOffset.update { it + delta }
    }

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
    }

    fun dismissRecovery() {
        recoveryDismissed.value = true
    }

    fun dismissChallenges() {
        challengesDismissed.value = true
    }

    // ---- Active Workout Engine ----

    fun startRoutineWorkout(routine: Routine) {
        val state = uiState.value
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
        val activeExercises = routine.exercises.mapNotNull { rEx ->
            buildActiveExercise(rEx, state.exerciseMap, state.workouts, state.settings.unit, isEs)
        }
        _activeWorkout.value = ActiveWorkoutState(
            routineId = routine.id,
            routineName = routine.name,
            startTimeMs = System.currentTimeMillis(),
            exercises = activeExercises,
            isDeloadSession = state.settings.deloadModeEnabled
        )
        _isWorkoutSheetOpen.value = true
        ensureTickerRunning()
    }

    fun startQuickEmptyWorkout() {
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(uiState.value.settings.language)
        _activeWorkout.value = ActiveWorkoutState(
            routineId = null,
            routineName = if (isEs) "Entreno rápido" else "Quick Workout",
            startTimeMs = System.currentTimeMillis(),
            exercises = emptyList()
        )
        _isWorkoutSheetOpen.value = true
        ensureTickerRunning()
    }

    fun repeatWorkoutLog(log: WorkoutLog) {
        val state = uiState.value
        val activeExercises = log.entries.mapIndexedNotNull { idx, entry ->
            val rEx = RoutineExercise(
                exerciseId = entry.exerciseId,
                sets = entry.sets.count { !it.isWarmup }.coerceAtLeast(1),
                mode = entry.mode,
                reps = entry.sets.firstOrNull { !it.isWarmup }?.reps?.coerceAtLeast(1) ?: 10,
                sec = entry.sets.firstOrNull { !it.isWarmup }?.sec?.coerceAtLeast(10) ?: 45,
                isBodyweight = entry.isBodyweight,
                supersetGroup = entry.supersetGroup
            )
            val fallbackItem = state.exerciseMap[entry.exerciseId] ?: ExerciseItem(
                id = entry.exerciseId,
                n = entry.exerciseName,
                bp = entry.bodyPart,
                tg = entry.targetMuscle,
                eq = entry.equipment
            )
            val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
            buildActiveExercise(
                rEx,
                state.exerciseMap + (fallbackItem.id to fallbackItem),
                state.workouts,
                state.settings.unit,
                isEs
            )
        }
        _activeWorkout.value = ActiveWorkoutState(
            routineId = log.routineId,
            routineName = log.routineName,
            startTimeMs = System.currentTimeMillis(),
            exercises = activeExercises,
            isDeloadSession = state.settings.deloadModeEnabled
        )
        _isWorkoutSheetOpen.value = true
        ensureTickerRunning()
    }

    fun openWorkoutSheet() {
        if (_activeWorkout.value != null) {
            _isWorkoutSheetOpen.value = true
        }
    }

    fun minimizeWorkoutSheet() {
        _isWorkoutSheetOpen.value = false
    }

    fun discardActiveWorkout() {
        _activeWorkout.value = null
        _isWorkoutSheetOpen.value = false
        tickerJob?.cancel()
        tickerJob = null
        RestTimerNotificationController.cancelRestNotification(appContext)
    }

    fun handleExternalLaunchIntent(openActiveWorkout: Boolean, startRoutineId: String?) {
        if (openActiveWorkout && _activeWorkout.value != null) {
            _isWorkoutSheetOpen.value = true
            return
        }
        if (!startRoutineId.isNullOrBlank()) {
            viewModelScope.launch {
                // Wait briefly for initial catalog + routines to load on cold start
                val state = uiState.first { it.isCatalogReady && it.routines.isNotEmpty() }
                if (_activeWorkout.value != null) {
                    _isWorkoutSheetOpen.value = true
                } else {
                    val target = state.routines.firstOrNull { it.id == startRoutineId }
                    if (target != null) {
                        startRoutineWorkout(target)
                    }
                }
            }
        }
    }

    private fun buildActiveExercise(
        rEx: RoutineExercise,
        exMap: Map<String, ExerciseItem>,
        workouts: List<WorkoutLog>,
        unit: WeightUnit,
        isEs: Boolean = false
    ): ActiveExerciseState? {
        val item = exMap[rEx.exerciseId] ?: return null
        val settings = uiState.value.settings
        val history = ProgressionEngine.historyStatsFor(rEx.exerciseId, workouts)
        val rawSuggestion = ProgressionEngine.computeSuggestion(rEx, history, unit, isEs)
        val activeGym = settings.activeGym
        var targetWeightKg = if (item.eq.equals("dumbbell", ignoreCase = true) && rawSuggestion.targetWeightKg > 0.0) {
            PlateCalculator.snapDumbbellWeight(
                weightKg = rawSuggestion.targetWeightKg,
                dumbbellMaxKg = activeGym.dumbbellMaxKg,
                dumbbellStepKg = activeGym.dumbbellStepKg
            )
        } else rawSuggestion.targetWeightKg

        var count = rawSuggestion.targetSets.coerceAtLeast(1)
        if (settings.deloadModeEnabled && rEx.mode == "reps") {
            targetWeightKg = WorkoutToolsEngine.applyDeloadWeight(targetWeightKg, settings.deloadPercent)
            if (settings.deloadReduceSets && count > 1) {
                count -= 1
            }
        }

        val suggestion = rawSuggestion.copy(
            targetWeightKg = targetWeightKg,
            targetSets = count
        )

        val isCardio = rEx.mode == "cardio"
        val cardioSec = if (rEx.sec >= 60) rEx.sec else 900
        val defaultSpeed = 8.0

        val workingSets = List(count) {
            if (isCardio) {
                ActiveSetState(
                    weightKg = 0.0,
                    reps = 0,
                    sec = cardioSec,
                    speedKmh = defaultSpeed,
                    distanceKm = defaultSpeed * (cardioSec / 3600.0),
                    done = false,
                    isWarmup = false,
                    setType = SetType.WORKING
                )
            } else {
                ActiveSetState(
                    weightKg = suggestion.targetWeightKg,
                    reps = suggestion.targetReps,
                    sec = suggestion.targetSec,
                    done = false,
                    isWarmup = false,
                    setType = SetType.WORKING
                )
            }
        }

        val warmupSets = if ((rEx.warmupAuto || settings.autoWarmupRampEnabled) &&
            rEx.mode == "reps" &&
            suggestion.targetWeightKg > activeGym.barWeightKg + 2.5
        ) {
            WorkoutToolsEngine.generateWarmupRamp(
                workingWeightKg = suggestion.targetWeightKg,
                barWeightKg = activeGym.barWeightKg,
                percents = settings.warmupRampPercents
            ).map { step ->
                ActiveSetState(
                    weightKg = step.weightKg,
                    reps = step.reps,
                    sec = 0,
                    done = false,
                    isWarmup = true,
                    setType = SetType.WARMUP
                )
            }
        } else {
            emptyList()
        }

        val planSummary = when (rEx.mode) {
            "time" -> "Plan: ${rEx.sets} × ${rEx.sec}s"
            "cardio" -> "Plan: ${rEx.sets} × ${(cardioSec / 60).coerceAtLeast(1)} min"
            else -> "Plan: ${rEx.sets} × ${rEx.reps}"
        }
        return ActiveExerciseState(
            exerciseId = item.id,
            exerciseName = com.example.domain.ExerciseLocalization.exerciseName(item, isEs),
            bodyPart = item.bp,
            targetMuscle = item.tg,
            equipment = item.eq,
            mode = rEx.mode,
            isBodyweight = rEx.isBodyweight || item.eq.equals("body weight", ignoreCase = true),
            isPerSide = rEx.isPerSide,
            restSec = rEx.restSec,
            planSummary = planSummary,
            suggestion = suggestion,
            history = history,
            substituteIds = rEx.substituteIds,
            note = rEx.note.ifBlank { settings.exercisePreferences[item.id]?.personalNote.orEmpty() },
            supersetGroup = rEx.supersetGroup,
            sets = warmupSets + workingSets
        )
    }

    fun selectWorkoutExercise(index: Int) {
        _activeWorkout.update { cur ->
            cur?.copy(currentExerciseIndex = index.coerceIn(0, (cur.exercises.size - 1).coerceAtLeast(0)))
        }
    }

    fun addExerciseToActiveWorkout(item: ExerciseItem) {
        val state = uiState.value
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
        val isTime = item.defaultMode == "time"
        val rEx = RoutineExercise(
            exerciseId = item.id,
            sets = 3,
            mode = item.defaultMode,
            reps = if (isTime) 0 else 10,
            sec = if (isTime) 45 else 45,
            prog = if (isTime) "time" else "linear",
            isBodyweight = item.eq.equals("body weight", ignoreCase = true),
            isPerSide = item.isPerSide
        )
        val activeEx = buildActiveExercise(rEx, state.exerciseMap + (item.id to item), state.workouts, state.settings.unit, isEs)
            ?: return
        _activeWorkout.update { cur ->
            if (cur == null) return@update null
            val nextList = cur.exercises + activeEx
            cur.copy(exercises = nextList, currentExerciseIndex = nextList.lastIndex)
        }
    }

    fun swapActiveExercise(exerciseIndex: Int, replacement: ExerciseItem, alsoUpdateRoutine: Boolean = false) {
        val state = uiState.value
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
        val curWorkout = _activeWorkout.value ?: return
        if (exerciseIndex !in curWorkout.exercises.indices) return
        val old = curWorkout.exercises[exerciseIndex]
        val rEx = RoutineExercise(
            exerciseId = replacement.id,
            sets = old.sets.count { !it.isWarmup }.coerceAtLeast(1),
            mode = old.mode,
            reps = old.suggestion.targetReps.coerceAtLeast(1),
            sec = old.suggestion.targetSec.coerceAtLeast(10),
            isBodyweight = replacement.eq.equals("body weight", ignoreCase = true),
            isPerSide = replacement.isPerSide || old.isPerSide,
            restSec = old.restSec
        )
        val built = buildActiveExercise(
            rEx,
            state.exerciseMap + (replacement.id to replacement),
            state.workouts,
            state.settings.unit,
            isEs
        ) ?: return
        _activeWorkout.update { cur ->
            if (cur == null || exerciseIndex !in cur.exercises.indices) return@update cur
            val next = cur.exercises.toMutableList().apply { this[exerciseIndex] = built }
            cur.copy(exercises = next)
        }
        if (alsoUpdateRoutine && curWorkout.routineId != null) {
            val routine = state.routines.firstOrNull { it.id == curWorkout.routineId }
            if (routine != null) {
                val updatedExList = routine.exercises.map {
                    if (it.exerciseId == old.exerciseId) it.copy(
                        exerciseId = replacement.id,
                        isBodyweight = replacement.eq.equals("body weight", ignoreCase = true)
                    ) else it
                }
                saveRoutine(routine.copy(exercises = updatedExList))
            }
        }
    }

    fun moveActiveExercise(fromIndex: Int, toIndex: Int) {
        _activeWorkout.update { cur ->
            if (cur == null) return@update null
            if (fromIndex !in cur.exercises.indices || toIndex !in cur.exercises.indices || fromIndex == toIndex) {
                return@update cur
            }
            val list = cur.exercises.toMutableList()
            val item = list.removeAt(fromIndex)
            list.add(toIndex, item)
            cur.copy(exercises = list, currentExerciseIndex = toIndex)
        }
    }

    fun removeActiveExercise(index: Int) {
        _activeWorkout.update { cur ->
            if (cur == null || index !in cur.exercises.indices) return@update cur
            val list = cur.exercises.toMutableList().apply { removeAt(index) }
            val nextIdx = cur.currentExerciseIndex.coerceIn(0, (list.size - 1).coerceAtLeast(0))
            cur.copy(exercises = list, currentExerciseIndex = nextIdx)
        }
    }

    fun updateSetWeight(exIndex: Int, setIndex: Int, deltaKg: Double? = null, exactKg: Double? = null) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val set = ex.sets.getOrNull(setIndex) ?: return@update cur
            val newW = (exactKg ?: (set.weightKg + (deltaKg ?: 0.0))).coerceAtLeast(0.0)
            updateSetAt(cur, exIndex, setIndex) { it.copy(weightKg = newW) }
        }
    }

    fun updateSetReps(exIndex: Int, setIndex: Int, delta: Int? = null, exact: Int? = null) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val set = ex.sets.getOrNull(setIndex) ?: return@update cur
            val newR = (exact ?: (set.reps + (delta ?: 0))).coerceIn(0, 200)
            updateSetAt(cur, exIndex, setIndex) { it.copy(reps = newR) }
        }
    }

    fun updateSetSec(exIndex: Int, setIndex: Int, delta: Int) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val set = ex.sets.getOrNull(setIndex) ?: return@update cur
            val newS = (set.sec + delta).coerceIn(5, 3600)
            updateSetAt(cur, exIndex, setIndex) { it.copy(sec = newS) }
        }
    }

    fun updateSetEffort(exIndex: Int, setIndex: Int, effort: Double?) {
        _activeWorkout.update { cur ->
            updateSetAt(cur ?: return@update null, exIndex, setIndex) { it.copy(effort = effort) }
        }
    }

    fun toggleSetDone(exIndex: Int, setIndex: Int) {
        val settings = uiState.value.settings
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val targetSet = ex.sets.getOrNull(setIndex) ?: return@update cur
            val nextDone = !targetSet.done
            val priorSessionSets = ex.sets.take(setIndex).map {
                LoggedSet(weightKg = it.weightKg, reps = it.reps, sec = it.sec, effort = it.effort, done = it.done, isWarmup = it.isWarmup)
            }
            val updatedSet = targetSet.copy(done = nextDone)
            val records = if (nextDone) {
                ProgressionEngine.evaluateSetRecords(
                    LoggedSet(
                        weightKg = updatedSet.weightKg,
                        reps = updatedSet.reps,
                        sec = updatedSet.sec,
                        effort = updatedSet.effort,
                        done = updatedSet.done,
                        isWarmup = updatedSet.isWarmup
                    ),
                    ex.history,
                    priorSessionSets
                )
            } else {
                SetRecordFlags()
            }
            val nextState = updateSetAt(cur, exIndex, setIndex) {
                updatedSet.copy(records = records)
            }
            if (nextDone && settings.autoStartRestTimer) {
                val restSec = ex.restSec ?: settings.defaultRestSec
                if (restSec > 0) {
                    nextState.copy(
                        restRemainingSec = restSec,
                        restTotalSec = restSec,
                        restPaused = false
                    )
                } else nextState
            } else {
                nextState
            }
        }
        syncRestNotification(_activeWorkout.value, justFinished = false)
    }

    fun addSet(exIndex: Int, isWarmup: Boolean = false) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val template = ex.sets.lastOrNull()
            val newSet = ActiveSetState(
                weightKg = if (isWarmup) ((template?.weightKg ?: 20.0) * 0.5) else (template?.weightKg ?: ex.suggestion.targetWeightKg),
                reps = template?.reps ?: ex.suggestion.targetReps,
                sec = template?.sec ?: ex.suggestion.targetSec,
                speedKmh = template?.speedKmh ?: if (ex.mode == "cardio") 8.0 else 0.0,
                distanceKm = template?.distanceKm ?: if (ex.mode == "cardio") 8.0 * ((template?.sec ?: 900) / 3600.0) else 0.0,
                isWarmup = isWarmup,
                setType = if (isWarmup) SetType.WARMUP else SetType.WORKING,
                done = false
            )
            val nextExercises = cur.exercises.toMutableList()
            nextExercises[exIndex] = ex.copy(sets = ex.sets + newSet)
            cur.copy(exercises = nextExercises)
        }
    }

    fun setSetType(exIndex: Int, setIndex: Int, setType: SetType) {
        _activeWorkout.update { cur ->
            updateSetAt(cur ?: return@update null, exIndex, setIndex) { s ->
                s.copy(
                    setType = setType,
                    isWarmup = setType == SetType.WARMUP
                )
            }
        }
    }

    fun addDropSet(exIndex: Int) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val template = ex.sets.lastOrNull { !it.isWarmup } ?: ex.sets.lastOrNull()
            val prevWeight = template?.weightKg ?: ex.suggestion.targetWeightKg
            val dropWeight = WorkoutToolsEngine.computeDropSetWeight(prevWeight)
            val newSet = ActiveSetState(
                weightKg = dropWeight,
                reps = template?.reps ?: ex.suggestion.targetReps,
                sec = template?.sec ?: ex.suggestion.targetSec,
                isWarmup = false,
                setType = SetType.DROP,
                done = false
            )
            val nextExercises = cur.exercises.toMutableList().apply { this[exIndex] = ex.copy(sets = ex.sets + newSet) }
            cur.copy(exercises = nextExercises)
        }
    }

    fun addRestPauseSet(exIndex: Int) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val template = ex.sets.lastOrNull { !it.isWarmup } ?: ex.sets.lastOrNull()
            val newSet = ActiveSetState(
                weightKg = template?.weightKg ?: ex.suggestion.targetWeightKg,
                reps = ((template?.reps ?: 8) / 2).coerceAtLeast(3),
                sec = template?.sec ?: ex.suggestion.targetSec,
                isWarmup = false,
                setType = SetType.REST_PAUSE,
                done = false
            )
            val nextExercises = cur.exercises.toMutableList().apply { this[exIndex] = ex.copy(sets = ex.sets + newSet) }
            cur.copy(exercises = nextExercises)
        }
    }

    fun generateWarmupSetsForExercise(exIndex: Int) {
        val settings = uiState.value.settings
        val activeGym = settings.activeGym
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val workingWeight = ex.sets.firstOrNull { !it.isWarmup }?.weightKg ?: ex.suggestion.targetWeightKg
            val ramp = WorkoutToolsEngine.generateWarmupRamp(
                workingWeightKg = workingWeight,
                barWeightKg = activeGym.barWeightKg,
                percents = settings.warmupRampPercents
            )
            if (ramp.isEmpty()) return@update cur
            val existingNonUncompletedWarmups = ex.sets.filterNot { it.isWarmup && !it.done }
            val newWarmups = ramp.map { step ->
                ActiveSetState(
                    weightKg = step.weightKg,
                    reps = step.reps,
                    sec = 0,
                    isWarmup = true,
                    setType = SetType.WARMUP,
                    done = false
                )
            }
            val nextExercises = cur.exercises.toMutableList().apply {
                this[exIndex] = ex.copy(sets = newWarmups + existingNonUncompletedWarmups)
            }
            cur.copy(exercises = nextExercises)
        }
    }

    fun updateSetCardio(exIndex: Int, setIndex: Int, sec: Int? = null, speedKmh: Double? = null) {
        _activeWorkout.update { cur ->
            updateSetAt(cur ?: return@update null, exIndex, setIndex) { s ->
                val nextSec = (sec ?: s.sec).coerceIn(30, 14400)
                val nextSpeed = (speedKmh ?: s.speedKmh).coerceIn(0.0, 45.0)
                val nextDist = nextSpeed * (nextSec / 3600.0)
                s.copy(sec = nextSec, speedKmh = nextSpeed, distanceKm = nextDist)
            }
        }
    }

    fun updateActiveExerciseNote(exIndex: Int, note: String) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val nextExercises = cur.exercises.toMutableList().apply {
                this[exIndex] = ex.copy(note = note.trim())
            }
            cur.copy(exercises = nextExercises)
        }
    }

    fun toggleSupersetWithNext(exIndex: Int) {
        _activeWorkout.update { cur ->
            if (cur == null || exIndex !in cur.exercises.indices || exIndex + 1 !in cur.exercises.indices) {
                return@update cur
            }
            val current = cur.exercises[exIndex]
            val next = cur.exercises[exIndex + 1]
            val nextExercises = cur.exercises.toMutableList()
            if (current.supersetGroup != null && current.supersetGroup == next.supersetGroup) {
                nextExercises[exIndex] = current.copy(supersetGroup = null)
                nextExercises[exIndex + 1] = next.copy(supersetGroup = null)
            } else {
                val used = cur.exercises.mapNotNull { it.supersetGroup }.toSet()
                val label = current.supersetGroup
                    ?: listOf("A", "B", "C", "D", "E", "F").firstOrNull { it !in used }
                    ?: "A"
                nextExercises[exIndex] = current.copy(supersetGroup = label)
                nextExercises[exIndex + 1] = next.copy(supersetGroup = label)
            }
            cur.copy(exercises = nextExercises)
        }
    }

    fun duplicateSet(exIndex: Int, setIndex: Int) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            val source = ex.sets.getOrNull(setIndex) ?: return@update cur
            val copy = source.copy(id = UUID.randomUUID().toString(), done = false, records = SetRecordFlags())
            val nextSets = ex.sets.toMutableList().apply { add(setIndex + 1, copy) }
            val nextExercises = cur.exercises.toMutableList().apply { this[exIndex] = ex.copy(sets = nextSets) }
            cur.copy(exercises = nextExercises)
        }
    }

    fun removeSet(exIndex: Int, setIndex: Int) {
        _activeWorkout.update { cur ->
            val ex = cur?.exercises?.getOrNull(exIndex) ?: return@update cur
            if (ex.sets.size <= 1) return@update cur
            val nextSets = ex.sets.toMutableList().apply { removeAt(setIndex) }
            val nextExercises = cur.exercises.toMutableList().apply { this[exIndex] = ex.copy(sets = nextSets) }
            cur.copy(exercises = nextExercises)
        }
    }

    fun adjustRestTimer(deltaSec: Int) {
        _activeWorkout.update { cur ->
            if (cur == null) return@update null
            val next = (cur.restRemainingSec + deltaSec).coerceAtLeast(0)
            cur.copy(
                restRemainingSec = next,
                restTotalSec = maxOf(cur.restTotalSec, next)
            )
        }
        syncRestNotification(_activeWorkout.value, justFinished = false)
    }

    fun setRestTimer(seconds: Int) {
        _activeWorkout.update { cur ->
            cur?.copy(
                restRemainingSec = seconds,
                restTotalSec = seconds,
                restPaused = false
            )
        }
        syncRestNotification(_activeWorkout.value, justFinished = false)
    }

    fun toggleRestPause() {
        _activeWorkout.update { cur -> cur?.copy(restPaused = !cur.restPaused) }
        syncRestNotification(_activeWorkout.value, justFinished = false)
    }

    fun skipRestTimer() {
        _activeWorkout.update { cur -> cur?.copy(restRemainingSec = 0, restTotalSec = 0, restPaused = false) }
        RestTimerNotificationController.cancelRestNotification(appContext)
    }

    private fun syncRestNotification(state: ActiveWorkoutState?, justFinished: Boolean) {
        val settings = uiState.value.settings
        if (!settings.restNotificationEnabled) {
            RestTimerNotificationController.cancelRestNotification(appContext)
            return
        }
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(settings.language)
        if (state == null) {
            RestTimerNotificationController.cancelRestNotification(appContext)
            return
        }
        val curExName = state.exercises.getOrNull(state.currentExerciseIndex)?.exerciseName ?: state.routineName
        if (justFinished) {
            RestTimerNotificationController.showRestDoneNotification(appContext, curExName, isEs)
        } else if (state.restRemainingSec > 0) {
            RestTimerNotificationController.showOrUpdateRestNotification(
                context = appContext,
                remainingSec = state.restRemainingSec,
                totalSec = state.restTotalSec.coerceAtLeast(state.restRemainingSec),
                exerciseName = curExName,
                routineName = state.routineName,
                paused = state.restPaused,
                isEs = isEs
            )
        } else {
            RestTimerNotificationController.cancelRestNotification(appContext)
        }
    }

    private fun updateSetAt(
        state: ActiveWorkoutState,
        exIndex: Int,
        setIndex: Int,
        transform: (ActiveSetState) -> ActiveSetState
    ): ActiveWorkoutState {
        val ex = state.exercises.getOrNull(exIndex) ?: return state
        val set = ex.sets.getOrNull(setIndex) ?: return state
        val nextSets = ex.sets.toMutableList().apply { this[setIndex] = transform(set) }
        val nextExercises = state.exercises.toMutableList().apply { this[exIndex] = ex.copy(sets = nextSets) }
        return state.copy(exercises = nextExercises)
    }

    private fun ensureTickerRunning() {
        if (tickerJob?.isActive == true) return
        tickerJob = viewModelScope.launch {
            while (_activeWorkout.value != null) {
                delay(1000L)
                var restFinishedNow = false
                _activeWorkout.update { cur ->
                    if (cur == null) return@update null
                    val nextElapsed = (System.currentTimeMillis() - cur.startTimeMs) / 1000L
                    val nextRest = if (cur.restRemainingSec > 0 && !cur.restPaused) {
                        cur.restRemainingSec - 1
                    } else cur.restRemainingSec
                    val flashInc = if (cur.restRemainingSec == 1 && nextRest == 0) 1 else 0
                    if (flashInc > 0) restFinishedNow = true
                    cur.copy(
                        elapsedSec = nextElapsed,
                        restRemainingSec = nextRest,
                        restFlashSignal = cur.restFlashSignal + flashInc
                    )
                }
                val latest = _activeWorkout.value
                if (restFinishedNow || (latest != null && latest.restRemainingSec > 0)) {
                    syncRestNotification(latest, justFinished = restFinishedNow)
                }
            }
        }
    }

    fun finishAndSaveWorkout(notes: String = "", onSaved: () -> Unit = {}) {
        val cur = _activeWorkout.value ?: return
        val loggedEntries = cur.exercises.mapNotNull { ex ->
            val completedOrAny = ex.sets.filter { it.done }
            if (completedOrAny.isEmpty()) return@mapNotNull null
            LoggedExercise(
                exerciseId = ex.exerciseId,
                exerciseName = ex.exerciseName,
                bodyPart = ex.bodyPart,
                targetMuscle = ex.targetMuscle,
                equipment = ex.equipment,
                mode = ex.mode,
                isBodyweight = ex.isBodyweight,
                note = ex.note,
                supersetGroup = ex.supersetGroup,
                sets = completedOrAny.map { s ->
                    LoggedSet(
                        weightKg = s.weightKg,
                        reps = s.reps,
                        sec = s.sec,
                        speedKmh = s.speedKmh,
                        distanceKm = s.distanceKm,
                        effort = s.effort,
                        done = true,
                        isWarmup = s.isWarmup || s.setType == SetType.WARMUP,
                        setType = s.setType,
                        isPrWeight = s.records.isHeaviestYet,
                        isPrE1rm = s.records.isBestE1rm,
                        isPrVolume = s.records.isBiggestSet
                    )
                }
            )
        }
        val nowMs = System.currentTimeMillis()
        val totalVol = loggedEntries.sumOf { e ->
            e.sets.filter { !it.isWarmup }.sumOf { it.weightKg * it.reps }
        }
        val totalSets = loggedEntries.sumOf { e -> e.sets.count { !it.isWarmup } }

        viewModelScope.launch {
            if (loggedEntries.isNotEmpty()) {
                val savedLog = WorkoutLog(
                    id = UUID.randomUUID().toString(),
                    dateIso = LocalDate.now().toString(),
                    startTimeMs = cur.startTimeMs,
                    endTimeMs = nowMs,
                    routineId = cur.routineId,
                    routineName = cur.routineName,
                    entries = loggedEntries,
                    totalVolumeKg = totalVol,
                    totalSets = totalSets,
                    notes = notes
                )
                gymRepository.saveWorkoutLog(savedLog)
                _lastCompletedWorkout.value = savedLog
                if (uiState.value.settings.trainingMode == TrainingMode.ROTATION && cur.routineId != null) {
                    gymRepository.updateSettings { s ->
                        s.copy(rotationIndex = s.rotationIndex + 1)
                    }
                }
            }
            discardActiveWorkout()
            onSaved()
        }
    }

    // ---- Plan & Routine CRUD ----

    fun applyStarterPlan(planKey: String) {
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(uiState.value.settings.language)
        viewModelScope.launch {
            gymRepository.applyStarterPlan(planKey, isEs)
        }
    }

    fun saveRoutine(routine: Routine) {
        viewModelScope.launch {
            gymRepository.saveRoutine(routine)
        }
    }

    fun duplicateRoutine(routine: Routine) {
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(uiState.value.settings.language)
        viewModelScope.launch {
            val copy = routine.copy(
                id = "r_${UUID.randomUUID().toString().take(8)}",
                name = "${routine.name} (${if (isEs) "Copia" else "Copy"})",
                sortOrder = uiState.value.routines.size
            )
            gymRepository.saveRoutine(copy)
        }
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            gymRepository.deleteRoutine(routineId)
        }
    }

    fun setScheduleDay(weekday: Int, routineIds: List<String>) {
        viewModelScope.launch {
            gymRepository.setScheduleDay(weekday, routineIds)
        }
    }

    fun setTrainingMode(mode: TrainingMode) {
        viewModelScope.launch {
            gymRepository.updateSettings { it.copy(trainingMode = mode) }
        }
    }

    fun updateRotationOrder(ids: List<String>) {
        viewModelScope.launch {
            gymRepository.updateSettings { it.copy(rotationRoutineIds = ids, rotationIndex = 0) }
        }
    }

    fun shiftScheduledDay(fromDate: LocalDate, toDate: LocalDate) {
        if (fromDate == toDate) return
        val state = uiState.value
        val fromIds = resolveTodayRoutineIds(state.routines, state.schedule, state.settings, fromDate)
        val cutoff = LocalDate.now().minusDays(30)
        updateSettings { s ->
            val pruned = s.scheduleOverrides.filterKeys { key ->
                runCatching { !LocalDate.parse(key).isBefore(cutoff) }.getOrDefault(false)
            }.toMutableMap()
            pruned[fromDate.toString()] = emptyList()
            pruned[toDate.toString()] = fromIds
            s.copy(scheduleOverrides = pruned)
        }
    }

    fun clearScheduleOverride(date: LocalDate) {
        updateSettings { s ->
            s.copy(scheduleOverrides = s.scheduleOverrides - date.toString())
        }
    }

    fun setDeloadSettings(enabled: Boolean, percent: Int, reduceSets: Boolean) {
        updateSettings { s ->
            s.copy(
                deloadModeEnabled = enabled,
                deloadPercent = percent.coerceIn(50, 95),
                deloadReduceSets = reduceSets
            )
        }
    }

    // ---- Body, Custom Exercises, History, Settings ----

    fun logBodyWeight(dateIso: String, displayWeight: Double, note: String = "") {
        val unit = uiState.value.settings.unit
        val kg = com.example.domain.UnitFormatter.fromDisplayWeight(displayWeight, unit)
        viewModelScope.launch {
            gymRepository.saveBodyWeight(dateIso, kg, note)
        }
    }

    fun deleteBodyWeight(dateIso: String) {
        viewModelScope.launch {
            gymRepository.deleteBodyWeight(dateIso)
        }
    }

    fun saveBodyMeasurement(entry: BodyMeasurementEntry) {
        viewModelScope.launch {
            gymRepository.saveBodyMeasurement(entry)
        }
    }

    fun deleteBodyMeasurement(dateIso: String) {
        viewModelScope.launch {
            gymRepository.deleteBodyMeasurement(dateIso)
        }
    }

    fun setGoalWeightDisplay(displayWeight: Double?) {
        val unit = uiState.value.settings.unit
        val kg = displayWeight?.takeIf { it > 0.0 }?.let {
            com.example.domain.UnitFormatter.fromDisplayWeight(it, unit)
        }
        updateSettings { it.copy(goalWeightKg = kg) }
    }

    fun saveProgressPhoto(
        dateIso: String,
        angle: ProgressPhotoAngle,
        filePath: String,
        displayWeight: Double?,
        notes: String
    ) {
        val unit = uiState.value.settings.unit
        val weightKg = displayWeight?.takeIf { it > 0.0 }?.let {
            com.example.domain.UnitFormatter.fromDisplayWeight(it, unit)
        }
        viewModelScope.launch {
            gymRepository.saveProgressPhoto(
                dateIso = dateIso,
                angle = angle,
                filePath = filePath,
                weightKg = weightKg,
                notes = notes
            )
        }
    }

    fun deleteProgressPhoto(id: String) {
        viewModelScope.launch {
            gymRepository.deleteProgressPhoto(id)
        }
    }

    fun deleteWorkoutLog(id: String) {
        viewModelScope.launch {
            gymRepository.deleteWorkoutLog(id)
        }
    }

    fun updateWorkoutLog(edited: WorkoutLog) {
        val allWorkouts = uiState.value.workouts
        val recalculated = WorkoutHistoryEditorEngine.recalculateEditedWorkout(edited, allWorkouts)
        viewModelScope.launch {
            gymRepository.saveWorkoutLog(recalculated)
        }
    }

    fun saveCustomExercise(
        existingId: String? = null,
        name: String,
        bodyPart: String,
        targetMuscle: String,
        equipment: String,
        description: String,
        isBodyweight: Boolean,
        mode: String = "reps",
        isPerSide: Boolean = false,
        easierId: String? = null,
        harderId: String? = null,
        customMediaPath: String? = null
    ) {
        viewModelScope.launch {
            gymRepository.saveCustomExercise(
                existingId = existingId,
                name = name,
                bodyPart = bodyPart,
                targetMuscle = targetMuscle,
                equipment = equipment,
                description = description,
                isBodyweight = isBodyweight,
                mode = mode,
                isPerSide = isPerSide,
                easierId = easierId,
                harderId = harderId,
                customMediaPath = customMediaPath
            )
        }
    }

    fun deleteCustomExercise(id: String) {
        viewModelScope.launch {
            gymRepository.deleteCustomExercise(id)
        }
    }

    fun updateSettings(transform: (UserSettings) -> UserSettings) {
        viewModelScope.launch {
            gymRepository.updateSettings(transform)
        }
    }

    fun setLanguage(language: AppLanguage) {
        updateSettings { it.copy(language = language) }
    }

    fun setThemePreset(preset: AppThemePreset) {
        updateSettings { it.copy(themePreset = preset) }
    }

    fun setFreezePolicy(policy: FreezePolicy) {
        updateSettings { it.copy(freezePolicy = policy) }
    }

    fun setWorkoutViewMode(mode: WorkoutViewMode) {
        updateSettings { it.copy(workoutViewMode = mode) }
    }

    fun completeTutorial(applyStarterKey: String? = null) {
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(uiState.value.settings.language)
        viewModelScope.launch {
            if (applyStarterKey != null) {
                gymRepository.applyStarterPlan(applyStarterKey, isEs)
            }
            gymRepository.updateSettings {
                it.copy(
                    hasSeenTutorial = true,
                    lastSeenWhatsNewVersion = CURRENT_WHATS_NEW_VERSION
                )
            }
        }
    }

    fun setHealthProfile(
        ageYears: Int?,
        heightCm: Double?,
        profileWeightKg: Double?,
        healthConditions: Set<com.example.data.model.HealthCondition>
    ) {
        updateSettings {
            it.copy(
                ageYears = ageYears,
                heightCm = heightCm,
                profileWeightKg = profileWeightKg,
                healthConditions = healthConditions
            )
        }
    }

    fun reopenTutorial() {
        updateSettings { it.copy(hasSeenTutorial = false) }
    }

    fun toggleCheckIn(dateIso: String = LocalDate.now().toString()) {
        updateSettings { s ->
            val next = if (dateIso in s.checkinDates) s.checkinDates - dateIso else s.checkinDates + dateIso
            s.copy(checkinDates = next)
        }
    }

    fun moveHomeModule(moduleId: String, delta: Int) {
        updateSettings { s ->
            val list = (s.homeModulesOrder + DEFAULT_HOME_MODULES).distinct().toMutableList()
            val idx = list.indexOf(moduleId)
            val target = idx + delta
            if (idx in list.indices && target in list.indices) {
                val item = list.removeAt(idx)
                list.add(target, item)
            }
            s.copy(homeModulesOrder = list)
        }
    }

    fun reorderHomeModule(fromIndex: Int, toIndex: Int) {
        updateSettings { s ->
            val list = (s.homeModulesOrder + DEFAULT_HOME_MODULES).distinct()
            s.copy(homeModulesOrder = WorkoutHistoryEditorEngine.reorderList(list, fromIndex, toIndex))
        }
    }

    fun toggleHomeModuleVisibility(moduleId: String) {
        updateSettings { s ->
            val next = if (moduleId in s.hiddenHomeModules) s.hiddenHomeModules - moduleId else s.hiddenHomeModules + moduleId
            s.copy(hiddenHomeModules = next)
        }
    }

    fun resetHomeModules() {
        updateSettings { it.copy(homeModulesOrder = DEFAULT_HOME_MODULES, hiddenHomeModules = emptySet()) }
    }

    fun moveStatsModule(moduleId: String, delta: Int) {
        updateSettings { s ->
            val list = (s.statsModulesOrder + DEFAULT_STATS_MODULES).distinct().toMutableList()
            val idx = list.indexOf(moduleId)
            val target = idx + delta
            if (idx in list.indices && target in list.indices) {
                val item = list.removeAt(idx)
                list.add(target, item)
            }
            s.copy(statsModulesOrder = list)
        }
    }

    fun reorderStatsModule(fromIndex: Int, toIndex: Int) {
        updateSettings { s ->
            val list = (s.statsModulesOrder + DEFAULT_STATS_MODULES).distinct()
            s.copy(statsModulesOrder = WorkoutHistoryEditorEngine.reorderList(list, fromIndex, toIndex))
        }
    }

    fun toggleStatsModuleVisibility(moduleId: String) {
        updateSettings { s ->
            val next = if (moduleId in s.hiddenStatsModules) s.hiddenStatsModules - moduleId else s.hiddenStatsModules + moduleId
            s.copy(hiddenStatsModules = next)
        }
    }

    fun resetStatsModules() {
        updateSettings { it.copy(statsModulesOrder = DEFAULT_STATS_MODULES, hiddenStatsModules = emptySet()) }
    }

    fun selectActiveGym(gymId: String) {
        updateSettings { s ->
            val gym = s.gymProfiles.firstOrNull { it.id == gymId } ?: return@updateSettings s
            s.copy(
                activeGymId = gym.id,
                barWeightKg = gym.barWeightKg,
                ownedPlatesKg = gym.ownedPlatesKg,
                checkinMemberCode = gym.checkinCode.ifBlank { s.checkinMemberCode }
            )
        }
    }

    fun saveGymProfile(profile: GymProfile) {
        updateSettings { s ->
            val existingIdx = s.gymProfiles.indexOfFirst { it.id == profile.id }
            val nextList = if (existingIdx >= 0) {
                s.gymProfiles.toMutableList().apply { this[existingIdx] = profile }
            } else {
                s.gymProfiles + profile
            }
            val isActive = profile.id == s.activeGymId || existingIdx < 0
            s.copy(
                gymProfiles = nextList,
                activeGymId = if (isActive) profile.id else s.activeGymId,
                barWeightKg = if (isActive) profile.barWeightKg else s.barWeightKg,
                ownedPlatesKg = if (isActive) profile.ownedPlatesKg else s.ownedPlatesKg,
                checkinMemberCode = if (isActive && profile.checkinCode.isNotBlank()) profile.checkinCode else s.checkinMemberCode
            )
        }
    }

    fun deleteGymProfile(gymId: String) {
        updateSettings { s ->
            if (s.gymProfiles.size <= 1) return@updateSettings s
            val filtered = s.gymProfiles.filterNot { it.id == gymId }
            val nextActive = if (s.activeGymId == gymId) filtered.first() else s.activeGym
            s.copy(
                gymProfiles = filtered,
                activeGymId = nextActive.id,
                barWeightKg = nextActive.barWeightKg,
                ownedPlatesKg = nextActive.ownedPlatesKg
            )
        }
    }

    fun quickLogWorkout(rawNotes: String, dateIso: String, routineName: String): Boolean {
        val state = uiState.value
        val log = QuickLogParser.parse(
            rawNotes = rawNotes,
            dateIso = dateIso,
            routineName = routineName,
            allExercises = state.exercises,
            defaultUnit = state.settings.unit
        ) ?: return false
        viewModelScope.launch {
            gymRepository.saveWorkoutLog(log)
        }
        return true
    }

    fun toggleFavoriteExercise(exerciseId: String) {
        updateSettings { s ->
            val next = if (exerciseId in s.favoriteExerciseIds) {
                s.favoriteExerciseIds - exerciseId
            } else {
                s.favoriteExerciseIds + exerciseId
            }
            s.copy(favoriteExerciseIds = next)
        }
    }

    fun updateExercisePreference(exerciseId: String, transform: (ExercisePreference) -> ExercisePreference) {
        updateSettings { s ->
            val current = s.exercisePreferences[exerciseId] ?: ExercisePreference()
            val updated = transform(current)
            val nextMap = s.exercisePreferences.toMutableMap()
            val isDefault = updated == ExercisePreference()
            if (isDefault) nextMap.remove(exerciseId) else nextMap[exerciseId] = updated
            s.copy(exercisePreferences = nextMap)
        }
    }

    fun clearExerciseCustomMedia(exerciseId: String) {
        val oldPath = uiState.value.settings.exercisePreferences[exerciseId]?.customMediaPath
        updateExercisePreference(exerciseId) {
            it.copy(customMediaPath = null, customMediaIsVideo = false)
        }
        LocalMediaStore.deleteFileQuietly(oldPath)
    }

    fun setRoutineFolder(routineId: String, folder: String) {
        val clean = folder.trim()
        updateSettings { s ->
            val next = s.routineFolders.toMutableMap()
            if (clean.isEmpty()) next.remove(routineId) else next[routineId] = clean
            s.copy(routineFolders = next)
        }
    }

    fun applyModulePreset(preset: ModulePreset) {
        updateSettings { s -> WorkoutHistoryEditorEngine.applyModulePreset(s, preset) }
    }

    fun applyJustTrainingMode(enabled: Boolean) {
        applyModulePreset(if (enabled) ModulePreset.JUST_TRAINING else ModulePreset.EVERYTHING)
    }

    fun markWhatsNewSeen() {
        updateSettings { it.copy(lastSeenWhatsNewVersion = CURRENT_WHATS_NEW_VERSION) }
    }

    fun resetAllData() {
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(uiState.value.settings.language)
        viewModelScope.launch {
            gymRepository.resetAllData(isEs)
        }
    }

    suspend fun importJsonBackup(rawJson: String, replaceExisting: Boolean): Result<Int> = runCatching {
        gymRepository.importJsonBackup(rawJson, replaceExisting)
    }

    suspend fun importCsvWorkouts(csvText: String, assumePounds: Boolean): Result<CsvImportResult> = runCatching {
        val result = DataImportParser.parseCsvWorkouts(csvText, uiState.value.exercises, assumePounds)
        commitCsvImportResult(result)
        result
    }

    suspend fun commitCsvImportResult(result: CsvImportResult) {
        if (result.workouts.isNotEmpty()) {
            gymRepository.importWorkoutLogs(result.workouts)
        }
        result.bodyWeights.forEach { bw ->
            gymRepository.saveBodyWeight(bw.dateIso, bw.weightKg, bw.note)
        }
    }

    fun importDecodedRoutines(decoded: DecodedRoutineShare, replaceSchedule: Boolean) {
        viewModelScope.launch {
            val baseOrder = uiState.value.routines.size
            decoded.routines.forEachIndexed { idx, r ->
                gymRepository.saveRoutine(r.copy(sortOrder = baseOrder + idx))
            }
            if (replaceSchedule && decoded.schedule != null) {
                for (day in 1..7) {
                    gymRepository.setScheduleDay(day, decoded.schedule[day].orEmpty())
                }
            }
        }
    }

    fun syncRemindersNow() {
        WorkoutReminderScheduler.syncReminders(appContext, uiState.value.settings)
    }

    // ---- Phase 5: Seasonal Engine & Advent Calendar ----

    fun openAdventDay(day: Int) {
        if (day !in 1..24) return
        updateSettings { s ->
            s.copy(adventOpenedDays = s.adventOpenedDays + day)
        }
    }

    fun setSeasonalThemeMode(mode: SeasonalThemeMode) {
        updateSettings { s ->
            s.copy(
                seasonalThemeMode = mode,
                moduleSeasonal = mode != SeasonalThemeMode.OFF
            )
        }
    }

    // ---- Phase 6: Hybrid Google Cloud Sync (Firestore) ----

    fun refreshCloudAccount() {
        _cloudAccount.value = runCatching { Firebase.auth.currentUser?.toCloudAccountInfo() }.getOrNull()
    }

    fun onCloudSignedOut() {
        _cloudAccount.value = null
        _cloudSyncState.value = CloudSyncUiState.Idle
    }

    fun pushLocalDataToCloud() {
        val state = uiState.value
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
        if (_cloudAccount.value == null) {
            _cloudSyncState.value = CloudSyncUiState.Error(
                if (isEs) "Inicia sesión con Google primero para sincronizar."
                else "Please sign in with Google first to sync."
            )
            return
        }
        viewModelScope.launch {
            _cloudSyncState.value = CloudSyncUiState.Syncing
            val result = cloudSyncRepository.pushLocalDataToCloud(
                settings = state.settings,
                routines = state.routines,
                schedule = state.schedule,
                workouts = state.workouts,
                bodyWeights = state.bodyWeights,
                measurements = state.bodyMeasurements
            )
            result.onSuccess { summary ->
                updateSettings { it.copy(lastCloudSyncMs = summary.syncedAtMs) }
                _cloudSyncState.value = CloudSyncUiState.Success(
                    if (isEs) {
                        "Sincronizado: ${summary.routinesCount} rutinas, ${summary.workoutsCount} entrenos y ${summary.bodyWeightsCount} registros de peso."
                    } else {
                        "Synced ${summary.routinesCount} routines, ${summary.workoutsCount} workouts & ${summary.bodyWeightsCount} weigh-ins."
                    }
                )
            }.onFailure { err ->
                _cloudSyncState.value = CloudSyncUiState.Error(
                    err.localizedMessage ?: if (isEs) "Error al sincronizar con Firestore." else "Failed to sync with Firestore."
                )
            }
        }
    }

    fun pullCloudDataAndMerge() {
        val state = uiState.value
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
        if (_cloudAccount.value == null) {
            _cloudSyncState.value = CloudSyncUiState.Error(
                if (isEs) "Inicia sesión con Google primero para restaurar."
                else "Please sign in with Google first to restore."
            )
            return
        }
        viewModelScope.launch {
            _cloudSyncState.value = CloudSyncUiState.Syncing
            val result = cloudSyncRepository.pullCloudData()
            result.onSuccess { snap ->
                snap.profileSettingsPatch?.let { patch ->
                    gymRepository.updateSettings { current ->
                        patch(current).copy(lastCloudSyncMs = snap.pulledAtMs)
                    }
                } ?: gymRepository.updateSettings { it.copy(lastCloudSyncMs = snap.pulledAtMs) }

                snap.routines.forEach { routine ->
                    gymRepository.saveRoutine(routine)
                }
                if (snap.schedule.isNotEmpty()) {
                    snap.schedule.forEach { (day0To6, ids) ->
                        val weekday1To7 = if (day0To6 == 0) 1 else (day0To6 + 1).coerceIn(1, 7)
                        gymRepository.setScheduleDay(weekday1To7, ids)
                    }
                }
                if (snap.workouts.isNotEmpty()) {
                    gymRepository.importWorkoutLogs(snap.workouts)
                }
                snap.bodyWeights.forEach { bw ->
                    gymRepository.saveBodyWeight(bw.dateIso, bw.weightKg, bw.note)
                }
                snap.measurements.forEach { meas ->
                    gymRepository.saveBodyMeasurement(meas)
                }

                _cloudSyncState.value = CloudSyncUiState.Success(
                    if (isEs) {
                        "Restaurado: ${snap.routines.size} rutinas, ${snap.workouts.size} entrenos y ${snap.bodyWeights.size} pesos."
                    } else {
                        "Restored ${snap.routines.size} routines, ${snap.workouts.size} workouts & ${snap.bodyWeights.size} weigh-ins."
                    }
                )
            }.onFailure { err ->
                _cloudSyncState.value = CloudSyncUiState.Error(
                    err.localizedMessage ?: if (isEs) "Error al descargar desde la nube." else "Failed to restore from cloud."
                )
            }
        }
    }

    // ---- Phase 6: Optional AI Coach (Firebase AI Logic) ----

    fun resetAiCoachState() {
        _aiCoachState.value = AiCoachUiState.Idle
    }

    fun generateAiWeeklyPlan(request: AiPlanRequest) {
        val state = uiState.value
        val isEs = request.isSpanish
        viewModelScope.launch {
            _aiCoachState.value = AiCoachUiState.Loading
            try {
                val plan = aiCoachRepository.generateWeeklyPlan(
                    request = request,
                    catalog = state.exercises,
                    settings = state.settings
                )
                _aiCoachState.value = AiCoachUiState.PlanSuccess(plan)
            } catch (e: TimeoutCancellationException) {
                android.util.Log.e("MainViewModel", "AI plan generation timed out", e)
                _aiCoachState.value = AiCoachUiState.Error(
                    if (isEs) "La generación tardó demasiado. Inténtalo de nuevo."
                    else "Plan generation timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MainViewModel", "AI plan generation failed", e)
                _aiCoachState.value = AiCoachUiState.Error(
                    e.localizedMessage ?: if (isEs) "No se pudo generar el plan." else "Failed to generate plan."
                )
            }
        }
    }

    fun analyzeProgressWithAi() {
        val state = uiState.value
        val isEs = com.example.domain.ExerciseSafetyAdvisor.isSpanishActive(state.settings.language)
        viewModelScope.launch {
            _aiCoachState.value = AiCoachUiState.Loading
            try {
                val fullText = aiCoachRepository.streamProgressAnalysis(
                    workouts = state.workouts,
                    settings = state.settings,
                    weekStreak = state.weekStreak.current,
                    isSpanish = isEs,
                    onChunk = { partial ->
                        _aiCoachState.value = AiCoachUiState.StreamingAnalysis(partial)
                    }
                )
                _aiCoachState.value = AiCoachUiState.AnalysisSuccess(fullText)
            } catch (e: TimeoutCancellationException) {
                android.util.Log.e("MainViewModel", "AI progress analysis timed out", e)
                _aiCoachState.value = AiCoachUiState.Error(
                    if (isEs) "El análisis tardó demasiado. Inténtalo de nuevo."
                    else "Analysis timed out. Please try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("MainViewModel", "AI progress analysis failed", e)
                _aiCoachState.value = AiCoachUiState.Error(
                    e.localizedMessage ?: if (isEs) "No se pudo analizar el progreso." else "Failed to analyze progress."
                )
            }
        }
    }

    fun applyAiGeneratedPlan(plan: AiGeneratedPlan) {
        val state = uiState.value
        viewModelScope.launch {
            val (newRoutines, schedule0To6) = plan.toDomainRoutines(state.exerciseMap)
            val baseOrder = state.routines.size
            newRoutines.forEachIndexed { idx, routine ->
                gymRepository.saveRoutine(routine.copy(sortOrder = baseOrder + idx))
            }
            for (day0To6 in 0..6) {
                val weekday1To7 = (day0To6 + 1).coerceIn(1, 7)
                val ids = schedule0To6[day0To6].orEmpty()
                if (ids.isNotEmpty()) {
                    gymRepository.setScheduleDay(weekday1To7, ids)
                }
            }
        }
    }

    suspend fun exportJson(): String = gymRepository.exportJson()
    suspend fun exportCsv(): String = gymRepository.exportWorkoutsCsv()

    private data class BaseDataTuple(
        val routines: List<Routine>,
        val schedule: Map<Int, List<String>>,
        val workouts: List<WorkoutLog>,
        val weights: List<BodyWeightEntry>,
        val measurements: List<BodyMeasurementEntry>,
        val progressPhotos: List<ProgressPhotoEntry>
    )

    private data class MetaTuple(
        val settings: UserSettings,
        val exercises: List<ExerciseItem>,
        val weekOffset: Int,
        val selectedDate: LocalDate,
        val recoveryDismissed: Boolean,
        val challengesDismissed: Boolean
    )

    class Factory(
        private val appContext: Context,
        private val gymRepository: GymRepository,
        private val catalogRepository: ExerciseCatalogRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(appContext, gymRepository, catalogRepository) as T
        }
    }
}
