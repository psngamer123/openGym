package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.ScreenLockPortrait
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BodyWeightEntry
import com.example.data.model.EffortScale
import com.example.data.model.ExerciseItem
import com.example.data.model.SetType
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.data.model.WorkoutViewMode
import com.example.domain.ExerciseLocalization
import com.example.domain.ExerciseMediaCatalog
import com.example.domain.ExerciseProgressionCatalog
import com.example.domain.PlateCalculator
import com.example.domain.ProgressionEngine
import com.example.domain.UnitFormatter
import com.example.ui.components.BodyMapCanvas
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.ExerciseAnimatedDemoCard
import com.example.ui.components.EffortScalePickerSheet
import com.example.ui.components.ExerciseCoachBottomBar
import com.example.ui.components.RestTimerWheelSheet
import com.example.ui.components.SeasonalHeaderOrnamentsOverlay
import com.example.ui.components.effortBadgeColor
import com.example.ui.components.FeedbackEffects
import com.example.ui.components.OpenGymCard
import com.example.ui.components.ProgressPillBar
import com.example.ui.components.SessionMuscleMapSheet
import com.example.ui.components.SetCheckCircle
import com.example.ui.components.TagBadge
import com.example.ui.components.buildLiveSessionMuscleData
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseContainer
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import com.example.ui.viewmodel.ActiveExerciseState
import com.example.ui.viewmodel.ActiveSetState
import com.example.ui.viewmodel.ActiveWorkoutState
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    workout: ActiveWorkoutState,
    settings: UserSettings,
    workouts: List<WorkoutLog>,
    bodyWeights: List<BodyWeightEntry>,
    allExercises: List<ExerciseItem>,
    exerciseMap: Map<String, ExerciseItem>,
    onMinimize: () -> Unit,
    onFinish: (String) -> Unit,
    onDiscard: () -> Unit,
    onSelectExercise: (Int) -> Unit,
    onAddExercise: (ExerciseItem) -> Unit,
    onSwapExercise: (Int, ExerciseItem, Boolean) -> Unit,
    onMoveExercise: (Int, Int) -> Unit,
    onRemoveExercise: (Int) -> Unit,
    onUpdateWeight: (Int, Int, Double?, Double?) -> Unit,
    onUpdateReps: (Int, Int, Int?, Int?) -> Unit,
    onUpdateSec: (Int, Int, Int) -> Unit,
    onUpdateCardio: (Int, Int, Int?, Double?) -> Unit,
    onUpdateEffort: (Int, Int, Double?) -> Unit,
    onToggleSetDone: (Int, Int) -> Unit,
    onAddSet: (Int, Boolean) -> Unit,
    onSetSetType: (Int, Int, SetType) -> Unit,
    onAddDropSet: (Int) -> Unit,
    onAddRestPauseSet: (Int) -> Unit,
    onGenerateWarmups: (Int) -> Unit,
    onUpdateExerciseNote: (Int, String) -> Unit,
    onToggleSupersetWithNext: (Int) -> Unit,
    onDuplicateSet: (Int, Int) -> Unit,
    onRemoveSet: (Int, Int) -> Unit,
    onAdjustRest: (Int) -> Unit,
    onSetRest: (Int) -> Unit,
    onToggleRestPause: () -> Unit,
    onSkipRest: () -> Unit,
    onSetWorkoutViewMode: (WorkoutViewMode) -> Unit
) {
    BackHandler { onMinimize() }

    val view = LocalView.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val activeGym = settings.activeGym

    var keepAwakeSession by remember(settings.keepScreenAwake) { mutableStateOf(settings.keepScreenAwake) }
    DisposableEffect(keepAwakeSession) {
        view.keepScreenOn = keepAwakeSession
        onDispose { view.keepScreenOn = false }
    }

    var showHeaderMenu by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showDiscardConfirm by remember { mutableStateOf(false) }
    var showAddExerciseModal by remember { mutableStateOf(false) }
    var showSessionMuscleMap by remember { mutableStateOf(false) }
    var swapTargetIndex by remember { mutableStateOf<Int?>(null) }
    var variationTargetIndex by remember { mutableStateOf<Int?>(null) }
    var toggledDemoIds by remember(settings.moduleFormDemos) { mutableStateOf(setOf<String>()) }
    var expandedListDemoIds by remember { mutableStateOf(setOf<String>()) }
    var effortPickerTarget by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var plateMathTargetKg by remember { mutableStateOf<Double?>(null) }
    var customRestDialog by remember { mutableStateOf(false) }
    var weightEditTarget by remember { mutableStateOf<Triple<Int, Int, Double>?>(null) }
    var repsEditTarget by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var secEditTarget by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var cardioSpeedEditTarget by remember { mutableStateOf<Triple<Int, Int, Double>?>(null) }
    var cardioMinEditTarget by remember { mutableStateOf<Triple<Int, Int, Int>?>(null) }
    var noteEditTargetIndex by remember { mutableStateOf<Int?>(null) }
    var historySheetExerciseId by remember { mutableStateOf<String?>(null) }

    val (liveMuscleStates, liveMuscleBreakdown) = remember(workout.exercises, exerciseMap) {
        buildLiveSessionMuscleData(workout.exercises, exerciseMap)
    }

    var flashVisible by remember { mutableStateOf(false) }
    LaunchedEffect(workout.restFlashSignal) {
        if (workout.restFlashSignal > 0) {
            if (settings.soundOnRestDone) {
                FeedbackEffects.playRestChime()
            }
            if (settings.hapticFeedback) {
                FeedbackEffects.hapticConfirm(view)
            }
            if (settings.flashOnRestDone) {
                flashVisible = true
                delay(650L)
                flashVisible = false
            }
        }
    }

    val currentExIdx = workout.currentExerciseIndex.coerceIn(0, (workout.exercises.size - 1).coerceAtLeast(0))
    val currentEx = workout.exercises.getOrNull(currentExIdx)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (flashVisible) accent.copy(alpha = 0.25f) else ObsidianBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        val workoutSeason = com.example.domain.SeasonalEngine.resolveSeason(settings)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
        ) {
            if (workoutSeason != com.example.data.model.ActiveSeason.NONE) {
                com.example.ui.components.SeasonalGarlandBanner(season = workoutSeason)
            }
            // Top bar matching original openGym: [v] | Title + time·sets | [📱] | [...] | [Terminar] pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    onClick = onMinimize,
                    shape = CircleShape,
                    color = SurfaceElevated,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.KeyboardArrowDown,
                            contentDescription = tr("Minimize workout", "Minimizar entrenamiento"),
                            tint = TextPrimary
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp)
                ) {
                    Text(
                        text = workout.routineName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${UnitFormatter.formatTimer(workout.elapsedSec)} · ${workout.completedSetsCount}/${workout.totalWorkSetsCount} ${tr("sets", "series")}",
                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = TextSecondary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Keep-screen-awake quick toggle (matches openGym active workout header)
                    Surface(
                        onClick = { keepAwakeSession = !keepAwakeSession },
                        shape = CircleShape,
                        color = SurfaceElevated,
                        modifier = Modifier
                            .size(40.dp)
                            .border(
                                width = if (keepAwakeSession) 1.dp else 0.dp,
                                color = if (keepAwakeSession) accent.copy(alpha = 0.45f) else BorderSubtle,
                                shape = CircleShape
                            )
                            .testTag("keep_screen_awake_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (keepAwakeSession) Icons.Filled.StayCurrentPortrait else Icons.Filled.ScreenLockPortrait,
                                contentDescription = tr("Keep screen awake", "Mantener pantalla encendida"),
                                tint = if (keepAwakeSession) TextPrimary else TextMuted,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }

                    Box {
                        Surface(
                            onClick = { showHeaderMenu = true },
                            shape = CircleShape,
                            color = SurfaceElevated,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.MoreHoriz, contentDescription = tr("Workout options", "Opciones del entreno"), tint = TextPrimary)
                            }
                        }
                        DropdownMenu(
                            expanded = showHeaderMenu,
                            onDismissRequest = { showHeaderMenu = false },
                            containerColor = SurfaceElevated
                        ) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        if (settings.workoutViewMode == WorkoutViewMode.PAGE) {
                                            tr("View as full workout list", "Ver en lista completa")
                                        } else {
                                            tr("View one exercise per page", "Ver un ejercicio por página")
                                        },
                                        color = TextPrimary
                                    )
                                },
                                onClick = {
                                    showHeaderMenu = false
                                    val next = if (settings.workoutViewMode == WorkoutViewMode.PAGE) WorkoutViewMode.LIST else WorkoutViewMode.PAGE
                                    onSetWorkoutViewMode(next)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(tr("Add exercise", "Añadir ejercicio"), color = TextPrimary) },
                                onClick = {
                                    showHeaderMenu = false
                                    showAddExerciseModal = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(tr("Start rest timer", "Iniciar descanso"), color = TextPrimary) },
                                onClick = {
                                    showHeaderMenu = false
                                    customRestDialog = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(tr("Discard workout", "Descartar entrenamiento"), color = RoseRed) },
                                onClick = {
                                    showHeaderMenu = false
                                    showDiscardConfirm = true
                                }
                            )
                        }
                    }

                    Button(
                        onClick = { showFinishDialog = true },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("finish_workout_button")
                    ) {
                        Text(tr("Finish", "Terminar"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Progress bar + clean live volume matching original openGym ("0 kg")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val progress = if (workout.totalWorkSetsCount > 0) {
                    workout.completedSetsCount.toFloat() / workout.totalWorkSetsCount
                } else 0f
                ProgressPillBar(
                    progress = progress,
                    color = accent,
                    height = 4.dp,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = UnitFormatter.formatVolume(workout.liveVolumeKg, settings.unit),
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                    color = TextSecondary,
                    maxLines = 1
                )
            }

            if (workout.isDeloadSession) {
                Spacer(Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AmberContainer.copy(alpha = 0.72f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.TrendingDown, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = tr(
                                "Deload week active · Loads scaled to ${settings.deloadPercent}%",
                                "Semana de descarga activa · Cargas al ${settings.deloadPercent}%"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberAccent
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Exercise step pills + mini muscle map
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    workout.exercises.forEachIndexed { idx, ex ->
                        val active = idx == currentExIdx
                        val allDone = ex.sets.isNotEmpty() && ex.sets.filter { !it.isWarmup }.all { it.done }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        allDone -> accentContainer
                                        active -> SurfaceHighest
                                        ex.supersetGroup != null -> IceBlueContainer.copy(alpha = 0.65f)
                                        else -> SurfaceElevated
                                    }
                                )
                                .border(
                                    width = if (active) 2.dp else 1.dp,
                                    color = when {
                                        active -> accent
                                        allDone -> accent
                                        ex.supersetGroup != null -> IceBlue
                                        else -> BorderSubtle
                                    },
                                    shape = CircleShape
                                )
                                .clickable { onSelectExercise(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ex.supersetGroup?.let { "${idx + 1}$it" } ?: "${idx + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = when {
                                    allDone -> accent
                                    ex.supersetGroup != null -> IceBlue
                                    else -> TextPrimary
                                }
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceElevated)
                            .border(1.dp, BorderSubtle, CircleShape)
                            .clickable { showAddExerciseModal = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = tr("Add exercise", "Añadir ejercicio"),
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (workout.exercises.isNotEmpty()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        onClick = { showSessionMuscleMap = true },
                        shape = RoundedCornerShape(10.dp),
                        color = SurfaceElevated,
                        modifier = Modifier
                            .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                            .testTag("open_session_muscle_map")
                    ) {
                        BodyMapCanvas(
                            muscleStates = liveMuscleStates,
                            modifier = Modifier
                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                .size(width = 50.dp, height = 38.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Main exercise content: Page mode vs Full List mode
            if (workout.exercises.isEmpty() || currentEx == null) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStatePanel(
                        icon = Icons.Filled.FitnessCenter,
                        title = tr("No exercises yet", "Sin ejercicios todavía"),
                        subtitle = tr(
                            "Add an exercise from the ${allExercises.size}-exercise library to start logging sets.",
                            "Añade un ejercicio de la biblioteca (${allExercises.size} ejercicios) para empezar."
                        ),
                        actionLabel = tr("Add exercise", "Añadir ejercicio"),
                        onAction = { showAddExerciseModal = true }
                    )
                }
            } else if (settings.workoutViewMode == WorkoutViewMode.PAGE) {
                val showFormPreview = if (settings.moduleFormDemos) {
                    currentEx.exerciseId !in toggledDemoIds
                } else {
                    currentEx.exerciseId in toggledDemoIds
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        val exItem = exerciseMap[currentEx.exerciseId] ?: ExerciseItem(
                            id = currentEx.exerciseId,
                            n = currentEx.exerciseName,
                            bp = currentEx.bodyPart,
                            tg = currentEx.targetMuscle,
                            eq = currentEx.equipment
                        )
                        val partnerIdx = currentEx.supersetGroup?.let { grp ->
                            workout.exercises.indices.firstOrNull { it != currentExIdx && workout.exercises[it].supersetGroup == grp }
                        }
                        ExerciseActiveHeader(
                            ex = currentEx,
                            exItem = exItem,
                            settings = settings,
                            showFormPreview = showFormPreview,
                            canMoveEarlier = currentExIdx > 0,
                            canMoveLater = currentExIdx < workout.exercises.lastIndex,
                            hasNextExercise = currentExIdx < workout.exercises.lastIndex,
                            isLinkedWithNext = currentEx.supersetGroup != null &&
                                workout.exercises.getOrNull(currentExIdx + 1)?.supersetGroup == currentEx.supersetGroup,
                            supersetPartnerIndex = partnerIdx,
                            onJumpToSupersetPartner = { idx -> onSelectExercise(idx) },
                            onToggleFormPreview = {
                                toggledDemoIds = if (currentEx.exerciseId in toggledDemoIds) {
                                    toggledDemoIds - currentEx.exerciseId
                                } else {
                                    toggledDemoIds + currentEx.exerciseId
                                }
                            },
                            onAdjustDifficultyClick = { variationTargetIndex = currentExIdx },
                            onSwapClick = { swapTargetIndex = currentExIdx },
                            onMoveEarlierClick = { onMoveExercise(currentExIdx, currentExIdx - 1) },
                            onMoveLaterClick = { onMoveExercise(currentExIdx, currentExIdx + 1) },
                            onRemoveExerciseClick = { onRemoveExercise(currentExIdx) },
                            onAddWarmupClick = { onAddSet(currentExIdx, true) },
                            onGenerateWarmupsClick = { onGenerateWarmups(currentExIdx) },
                            onEditNoteClick = { noteEditTargetIndex = currentExIdx },
                            onHistoryClick = { historySheetExerciseId = currentEx.exerciseId },
                            onToggleSupersetWithNext = { onToggleSupersetWithNext(currentExIdx) },
                            onPlateMathClick = { w -> plateMathTargetKg = w }
                        )
                    }

                    item {
                        ExerciseSetsCard(
                            exIdx = currentExIdx,
                            ex = currentEx,
                            settings = settings,
                            onUpdateWeight = onUpdateWeight,
                            onUpdateReps = onUpdateReps,
                            onUpdateSec = onUpdateSec,
                            onUpdateCardio = onUpdateCardio,
                            onToggleDone = { setIdx ->
                                if (settings.hapticFeedback) FeedbackEffects.hapticClick(view)
                                onToggleSetDone(currentExIdx, setIdx)
                            },
                            onWeightTap = { sIdx, w -> weightEditTarget = Triple(currentExIdx, sIdx, w) },
                            onRepsTap = { sIdx, r -> repsEditTarget = Triple(currentExIdx, sIdx, r) },
                            onSecTap = { sIdx, sec -> secEditTarget = Triple(currentExIdx, sIdx, sec) },
                            onCardioMinTap = { sIdx, sec -> cardioMinEditTarget = Triple(currentExIdx, sIdx, (sec / 60).coerceAtLeast(1)) },
                            onCardioSpeedTap = { sIdx, spd -> cardioSpeedEditTarget = Triple(currentExIdx, sIdx, spd) },
                            onEffortTap = { sIdx -> effortPickerTarget = currentExIdx to sIdx },
                            onSetTypeSelected = { sIdx, st -> onSetSetType(currentExIdx, sIdx, st) },
                            onDuplicateSet = { sIdx -> onDuplicateSet(currentExIdx, sIdx) },
                            onRemoveSet = { sIdx -> onRemoveSet(currentExIdx, sIdx) },
                            onAddSet = { isWarm -> onAddSet(currentExIdx, isWarm) },
                            onAddDropSet = { onAddDropSet(currentExIdx) },
                            onAddRestPauseSet = { onAddRestPauseSet(currentExIdx) }
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(
                                onClick = { if (currentExIdx > 0) onSelectExercise(currentExIdx - 1) },
                                enabled = currentExIdx > 0
                            ) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Prev", "Anterior"))
                            }
                            TextButton(
                                onClick = { if (currentExIdx < workout.exercises.lastIndex) onSelectExercise(currentExIdx + 1) },
                                enabled = currentExIdx < workout.exercises.lastIndex
                            ) {
                                Text(tr("Next", "Siguiente"), color = if (currentExIdx < workout.exercises.lastIndex) accent else TextMuted)
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = if (currentExIdx < workout.exercises.lastIndex) accent else TextMuted
                                )
                            }
                        }
                    }
                }
            } else {
                // Full workout list mode (all exercises in one scrollable list)
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    itemsIndexed(workout.exercises, key = { idx, ex -> "${ex.exerciseId}_$idx" }) { idx, ex ->
                        val exItem = exerciseMap[ex.exerciseId] ?: ExerciseItem(
                            id = ex.exerciseId,
                            n = ex.exerciseName,
                            bp = ex.bodyPart,
                            tg = ex.targetMuscle,
                            eq = ex.equipment
                        )
                        val showDemo = ex.exerciseId in expandedListDemoIds
                        val partnerIdx = ex.supersetGroup?.let { grp ->
                            workout.exercises.indices.firstOrNull { it != idx && workout.exercises[it].supersetGroup == grp }
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ExerciseActiveHeader(
                                ex = ex,
                                exItem = exItem,
                                settings = settings,
                                showFormPreview = showDemo,
                                canMoveEarlier = idx > 0,
                                canMoveLater = idx < workout.exercises.lastIndex,
                                hasNextExercise = idx < workout.exercises.lastIndex,
                                isLinkedWithNext = ex.supersetGroup != null &&
                                    workout.exercises.getOrNull(idx + 1)?.supersetGroup == ex.supersetGroup,
                                supersetPartnerIndex = partnerIdx,
                                onJumpToSupersetPartner = { pIdx -> onSelectExercise(pIdx) },
                                onToggleFormPreview = {
                                    expandedListDemoIds = if (showDemo) expandedListDemoIds - ex.exerciseId else expandedListDemoIds + ex.exerciseId
                                },
                                onAdjustDifficultyClick = { variationTargetIndex = idx },
                                onSwapClick = { swapTargetIndex = idx },
                                onMoveEarlierClick = { onMoveExercise(idx, idx - 1) },
                                onMoveLaterClick = { onMoveExercise(idx, idx + 1) },
                                onRemoveExerciseClick = { onRemoveExercise(idx) },
                                onAddWarmupClick = { onAddSet(idx, true) },
                                onGenerateWarmupsClick = { onGenerateWarmups(idx) },
                                onEditNoteClick = { noteEditTargetIndex = idx },
                                onHistoryClick = { historySheetExerciseId = ex.exerciseId },
                                onToggleSupersetWithNext = { onToggleSupersetWithNext(idx) },
                                onPlateMathClick = { w -> plateMathTargetKg = w }
                            )
                            ExerciseSetsCard(
                                exIdx = idx,
                                ex = ex,
                                settings = settings,
                                onUpdateWeight = onUpdateWeight,
                                onUpdateReps = onUpdateReps,
                                onUpdateSec = onUpdateSec,
                                onUpdateCardio = onUpdateCardio,
                                onToggleDone = { setIdx ->
                                    if (settings.hapticFeedback) FeedbackEffects.hapticClick(view)
                                    onSelectExercise(idx)
                                    onToggleSetDone(idx, setIdx)
                                },
                                onWeightTap = { sIdx, w -> weightEditTarget = Triple(idx, sIdx, w) },
                                onRepsTap = { sIdx, r -> repsEditTarget = Triple(idx, sIdx, r) },
                                onSecTap = { sIdx, sec -> secEditTarget = Triple(idx, sIdx, sec) },
                                onCardioMinTap = { sIdx, sec -> cardioMinEditTarget = Triple(idx, sIdx, (sec / 60).coerceAtLeast(1)) },
                                onCardioSpeedTap = { sIdx, spd -> cardioSpeedEditTarget = Triple(idx, sIdx, spd) },
                                onEffortTap = { sIdx -> effortPickerTarget = idx to sIdx },
                                onSetTypeSelected = { sIdx, st -> onSetSetType(idx, sIdx, st) },
                                onDuplicateSet = { sIdx -> onDuplicateSet(idx, sIdx) },
                                onRemoveSet = { sIdx -> onRemoveSet(idx, sIdx) },
                                onAddSet = { isWarm -> onAddSet(idx, isWarm) },
                                onAddDropSet = { onAddDropSet(idx) },
                                onAddRestPauseSet = { onAddRestPauseSet(idx) }
                            )
                        }
                    }

                    item {
                        Surface(
                            onClick = { showAddExerciseModal = true },
                            shape = RoundedCornerShape(14.dp),
                            color = accentContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = accent)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Add another exercise", "Añadir otro ejercicio"), style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }
                }
            }

            // Sticky Rest Timer Bar
            AnimatedVisibility(visible = workout.restRemainingSec > 0) {
                Surface(
                    color = SurfaceCard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSubtle)
                ) {
                    Column {
                        val restProgress = if (workout.restTotalSec > 0) {
                            workout.restRemainingSec.toFloat() / workout.restTotalSec
                        } else 0f
                        ProgressPillBar(progress = restProgress, color = accent, height = 3.dp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = UnitFormatter.formatTimer(workout.restRemainingSec.toLong()),
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = TextPrimary
                                )
                                Row(
                                    modifier = Modifier.clickable { customRestDialog = true },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(tr("Rest", "Descanso"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RestAdjustChip("− 15s") { onAdjustRest(-15) }
                                RestAdjustChip("+ 15s") { onAdjustRest(15) }
                                Surface(
                                    onClick = onToggleRestPause,
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (workout.restPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                                            contentDescription = if (workout.restPaused) tr("Resume timer", "Reanudar") else tr("Pause timer", "Pausar"),
                                            tint = TextPrimary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Button(
                                    onClick = onSkipRest,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                                ) {
                                    Text(tr("Skip", "Saltar"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            if (currentEx != null && settings.moduleHealth) {
                val coachExItem = exerciseMap[currentEx.exerciseId] ?: ExerciseItem(
                    id = currentEx.exerciseId,
                    n = currentEx.exerciseName,
                    bp = currentEx.bodyPart,
                    tg = currentEx.targetMuscle,
                    eq = currentEx.equipment,
                    defaultMode = currentEx.mode
                )
                ExerciseCoachBottomBar(
                    exercise = coachExItem,
                    mode = currentEx.mode,
                    settings = settings,
                    bodyWeights = bodyWeights,
                    allExercises = allExercises,
                    exerciseMap = exerciseMap,
                    onSwapToSafeAlternative = { alt ->
                        onSwapExercise(currentExIdx, alt, false)
                    }
                )
            }
        }

        // Non-blocking Christmas hanging ornaments framing the top left & right edges
        SeasonalHeaderOrnamentsOverlay(
            season = workoutSeason,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 600.dp)
                .padding(top = 18.dp)
        )
    }

    // Dialogs & Sheets
    if (showAddExerciseModal) {
        ExercisePickerModal(
            allExercises = allExercises,
            title = tr("Add exercise to workout", "Añadir ejercicio al entreno"),
            onDismiss = { showAddExerciseModal = false },
            onSelect = { item ->
                onAddExercise(item)
                showAddExerciseModal = false
            }
        )
    }

    swapTargetIndex?.let { idx ->
        ExercisePickerModal(
            allExercises = allExercises,
            title = tr("Swap exercise", "Cambiar ejercicio"),
            onDismiss = { swapTargetIndex = null },
            onSelect = { item ->
                onSwapExercise(idx, item, false)
                swapTargetIndex = null
            }
        )
    }

    variationTargetIndex?.let { idx ->
        val exState = workout.exercises.getOrNull(idx)
        if (exState != null) {
            val baseItem = exerciseMap[exState.exerciseId] ?: ExerciseItem(
                id = exState.exerciseId,
                n = exState.exerciseName,
                bp = exState.bodyPart,
                tg = exState.targetMuscle,
                eq = exState.equipment
            )
            val easierList = remember(baseItem.id, allExercises) {
                ExerciseProgressionCatalog.getEasierCandidates(baseItem, exerciseMap, allExercises)
            }
            val harderList = remember(baseItem.id, allExercises) {
                ExerciseProgressionCatalog.getHarderCandidates(baseItem, exerciseMap, allExercises)
            }
            var alsoUpdateRoutine by remember { mutableStateOf(workout.routineId != null) }

            ModalBottomSheet(
                onDismissRequest = { variationTargetIndex = null },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = SurfaceCard,
                contentColor = TextPrimary
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        val baseDisplayName = ExerciseLocalization.exerciseName(baseItem, isEs)
                        Text(tr("Adjust difficulty", "Ajustar dificultad"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text(
                            tr(
                                "Switch \"$baseDisplayName\" to a more accessible regression or a tougher progression.",
                                "Cambia \"$baseDisplayName\" a una variante más accesible o a una progresión más exigente."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        if (workout.routineId != null) {
                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { alsoUpdateRoutine = !alsoUpdateRoutine },
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = alsoUpdateRoutine,
                                    onCheckedChange = { alsoUpdateRoutine = it },
                                    colors = CheckboxDefaults.colors(checkedColor = accent, checkmarkColor = onAccent)
                                )
                                Text(
                                    tr("Also update this in my saved routine", "Actualizar también en mi rutina guardada"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    if (easierList.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.TrendingDown, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                                Text(tr("EASIER / REGRESSIONS", "MÁS FÁCIL / REGRESIONES"), style = MaterialTheme.typography.labelSmall, color = AmberAccent)
                            }
                        }
                        items(easierList.size) { i ->
                            val cand = easierList[i]
                            Surface(
                                onClick = {
                                    onSwapExercise(idx, cand, alsoUpdateRoutine)
                                    variationTargetIndex = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = AmberContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ExerciseLocalization.exerciseName(cand, isEs), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${ExerciseLocalization.targetMuscle(cand.tg, isEs)} · ${ExerciseLocalization.equipment(cand.eq, isEs)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Text(tr("Switch", "Cambiar"), style = MaterialTheme.typography.labelLarge, color = AmberAccent)
                                }
                            }
                        }
                    }

                    if (harderList.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.TrendingUp, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Text(tr("HARDER / PROGRESSIONS", "MÁS DIFÍCIL / PROGRESIONES"), style = MaterialTheme.typography.labelSmall, color = accent)
                            }
                        }
                        items(harderList.size) { i ->
                            val cand = harderList[i]
                            Surface(
                                onClick = {
                                    onSwapExercise(idx, cand, alsoUpdateRoutine)
                                    variationTargetIndex = null
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = SurfaceElevated,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ExerciseLocalization.exerciseName(cand, isEs), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text("${ExerciseLocalization.targetMuscle(cand.tg, isEs)} · ${ExerciseLocalization.equipment(cand.eq, isEs)}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    Text(tr("Level up", "Subir nivel"), style = MaterialTheme.typography.labelLarge, color = accent)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    effortPickerTarget?.let { (exIdx, setIdx) ->
        val curEffort = workout.exercises.getOrNull(exIdx)?.sets?.getOrNull(setIdx)?.effort
        EffortScalePickerSheet(
            effortScale = settings.effortScale,
            currentValue = curEffort,
            onSelect = { value ->
                onUpdateEffort(exIdx, setIdx, value)
                effortPickerTarget = null
            },
            onDismiss = { effortPickerTarget = null }
        )
    }

    plateMathTargetKg?.let { targetKg ->
        val curEx = workout.exercises.getOrNull(workout.currentExerciseIndex)
        val curPref = curEx?.let { settings.exercisePreferences[it.exerciseId] }
        val effectiveUnit = curPref?.unitOverride ?: settings.unit
        val breakdown = PlateCalculator.calculateForExercise(
            targetTotalKg = targetKg,
            equipment = curEx?.equipment ?: "barbell",
            preference = curPref,
            gymBarWeightKg = activeGym.barWeightKg,
            ownedPlatesKg = activeGym.ownedPlatesKg,
            unit = effectiveUnit
        ) ?: PlateCalculator.calculate(
            targetTotalKg = targetKg,
            barWeightKg = activeGym.barWeightKg,
            ownedPlatesKg = activeGym.ownedPlatesKg,
            unit = effectiveUnit
        )
        AlertDialog(
            onDismissRequest = { plateMathTargetKg = null },
            containerColor = SurfaceCard,
            title = { Text(tr("Plate loading (${activeGym.name})", "Carga de discos (${activeGym.name})"), color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "${tr("Target", "Objetivo")}: ${UnitFormatter.formatWeight(targetKg, effectiveUnit)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = accent
                    )
                    Text(
                        text = "${tr("Base weight", "Peso base")}: ${UnitFormatter.formatWeight(breakdown.barWeightKg, effectiveUnit)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                    Text(
                        text = PlateCalculator.formatCompact(breakdown, effectiveUnit, isEs),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    if (breakdown.remainderKg > 0.1) {
                        Text(
                            text = "${tr("Closest achievable", "Peso más cercano")}: ${UnitFormatter.formatWeight(breakdown.actualTotalKg, effectiveUnit)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberAccent
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { plateMathTargetKg = null }) {
                    Text(tr("Done", "Listo"), color = accent)
                }
            }
        )
    }

    weightEditTarget?.let { (exIdx, setIdx, curKg) ->
        var text by remember(curKg) {
            mutableStateOf(UnitFormatter.formatWeightNumber(curKg, settings.unit))
        }
        AlertDialog(
            onDismissRequest = { weightEditTarget = null },
            containerColor = SurfaceCard,
            title = { Text("${tr("Enter weight", "Escribir peso")} (${settings.unit.label})", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = text.toDoubleOrNull()
                    if (parsed != null && parsed >= 0.0) {
                        onUpdateWeight(exIdx, setIdx, null, UnitFormatter.fromDisplayWeight(parsed, settings.unit))
                    }
                    weightEditTarget = null
                }) {
                    Text(tr("Set", "Aplicar"), color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { weightEditTarget = null }) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }

    if (customRestDialog) {
        RestTimerWheelSheet(
            initialSeconds = if (workout.restRemainingSec > 0) workout.restRemainingSec else settings.defaultRestSec,
            onDismiss = { customRestDialog = false },
            onApply = { sec ->
                onSetRest(sec)
                customRestDialog = false
            }
        )
    }

    repsEditTarget?.let { (exIdx, setIdx, curReps) ->
        var text by remember(curReps) { mutableStateOf(curReps.toString()) }
        AlertDialog(
            onDismissRequest = { repsEditTarget = null },
            containerColor = SurfaceCard,
            title = { Text(tr("Enter reps", "Repeticiones"), color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = text.toIntOrNull()
                    if (parsed != null && parsed >= 0) {
                        onUpdateReps(exIdx, setIdx, null, parsed)
                    }
                    repsEditTarget = null
                }) {
                    Text(tr("Set", "Aplicar"), color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { repsEditTarget = null }) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }

    secEditTarget?.let { (exIdx, setIdx, curSec) ->
        var text by remember(curSec) { mutableStateOf(curSec.toString()) }
        AlertDialog(
            onDismissRequest = { secEditTarget = null },
            containerColor = SurfaceCard,
            title = { Text(tr("Enter seconds", "Segundos"), color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = text.toIntOrNull()
                    if (parsed != null && parsed > 0) {
                        val delta = parsed - curSec
                        onUpdateSec(exIdx, setIdx, delta)
                    }
                    secEditTarget = null
                }) {
                    Text(tr("Set", "Aplicar"), color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { secEditTarget = null }) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }

    if (showFinishDialog) {
        var sessionNotes by remember { mutableStateOf("") }
        val hasCompletedSets = workout.completedSetsCount > 0
        AlertDialog(
            onDismissRequest = { showFinishDialog = false },
            containerColor = SurfaceCard,
            title = {
                Text(
                    if (hasCompletedSets) tr("Finish workout?", "¿Finalizar entrenamiento?") else tr("No completed sets yet", "Sin series completadas"),
                    color = TextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (hasCompletedSets) {
                        Text(
                            text = "${workout.completedSetsCount} ${tr("completed sets", "series completadas")} · ${UnitFormatter.formatVolume(workout.liveVolumeKg, settings.unit)} ${tr("lifted", "levantados")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = accent
                        )
                        OutlinedTextField(
                            value = sessionNotes,
                            onValueChange = { sessionNotes = it },
                            label = { Text(tr("Session notes (optional)", "Notas de la sesión (opcional)")) },
                            maxLines = 3
                        )
                    } else {
                        Text(
                            text = tr(
                                "Tap the ✓ circle next to your sets to mark them done before saving, or keep training.",
                                "Pulsa el círculo ✓ junto a tus series para marcarlas como hechas antes de guardar."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            color = AmberAccent
                        )
                    }
                }
            },
            confirmButton = {
                if (hasCompletedSets) {
                    Button(
                        onClick = {
                            showFinishDialog = false
                            onFinish(sessionNotes)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                    ) {
                        Text(tr("Save workout", "Guardar entrenamiento"))
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishDialog = false }) {
                    Text(tr("Keep training", "Seguir entrenando"), color = TextSecondary)
                }
            }
        )
    }

    cardioMinEditTarget?.let { (exIdx, setIdx, curMin) ->
        var text by remember(curMin) { mutableStateOf(curMin.toString()) }
        AlertDialog(
            onDismissRequest = { cardioMinEditTarget = null },
            containerColor = SurfaceCard,
            title = { Text(tr("Cardio duration (min)", "Duración cardio (min)"), color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = text.toIntOrNull()
                    if (parsed != null && parsed > 0) {
                        onUpdateCardio(exIdx, setIdx, parsed * 60, null)
                    }
                    cardioMinEditTarget = null
                }) {
                    Text(tr("Set", "Aplicar"), color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { cardioMinEditTarget = null }) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }

    cardioSpeedEditTarget?.let { (exIdx, setIdx, curKmh) ->
        val isLb = settings.unit == WeightUnit.LB
        val initVal = if (isLb) curKmh * 0.621371 else curKmh
        var text by remember(curKmh) { mutableStateOf(String.format(Locale.US, "%.1f", initVal)) }
        AlertDialog(
            onDismissRequest = { cardioSpeedEditTarget = null },
            containerColor = SurfaceCard,
            title = { Text(if (isLb) tr("Speed (mph)", "Velocidad (mph)") else tr("Speed (km/h)", "Velocidad (km/h)"), color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val parsed = text.replace(',', '.').toDoubleOrNull()
                    if (parsed != null && parsed >= 0.0) {
                        val kmh = if (isLb) parsed / 0.621371 else parsed
                        onUpdateCardio(exIdx, setIdx, null, kmh)
                    }
                    cardioSpeedEditTarget = null
                }) {
                    Text(tr("Set", "Aplicar"), color = accent)
                }
            },
            dismissButton = {
                TextButton(onClick = { cardioSpeedEditTarget = null }) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }

    noteEditTargetIndex?.let { exIdx ->
        val ex = workout.exercises.getOrNull(exIdx)
        if (ex != null) {
            var noteText by remember(exIdx, ex.note) { mutableStateOf(ex.note) }
            AlertDialog(
                onDismissRequest = { noteEditTargetIndex = null },
                containerColor = SurfaceCard,
                title = { Text(tr("Exercise note", "Nota del ejercicio"), color = TextPrimary) },
                text = {
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        placeholder = { Text(tr("Seat height, grip width, cue...", "Altura del asiento, agarre, técnica...")) },
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onUpdateExerciseNote(exIdx, noteText)
                        noteEditTargetIndex = null
                    }) {
                        Text(tr("Save", "Guardar"), color = accent)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { noteEditTargetIndex = null }) {
                        Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                    }
                }
            )
        }
    }

    historySheetExerciseId?.let { exId ->
        val exItem = exerciseMap[exId]
        val historySessions = remember(exId, workouts) {
            workouts.mapNotNull { log ->
                val match = log.entries.firstOrNull { it.exerciseId == exId }
                if (match != null) log.dateIso to match else null
            }.take(12)
        }
        val histStats = remember(exId, workouts) {
            ProgressionEngine.historyStatsFor(exId, workouts)
        }
        ModalBottomSheet(
            onDismissRequest = { historySheetExerciseId = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = exItem?.let { ExerciseLocalization.exerciseName(it, isEs) } ?: tr("Exercise history", "Historial del ejercicio"),
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (histStats.bestWeightKg > 0.0) {
                            TagBadge(
                                text = "${tr("Best weight", "Mejor peso")}: ${UnitFormatter.formatWeight(histStats.bestWeightKg, settings.unit)}",
                                containerColor = accentContainer,
                                contentColor = accent
                            )
                        }
                        if (histStats.bestE1rmKg > 0.0) {
                            TagBadge(
                                text = "e1RM: ${UnitFormatter.formatWeight(histStats.bestE1rmKg, settings.unit)}",
                                containerColor = AmberContainer,
                                contentColor = AmberAccent
                            )
                        }
                    }
                }
                if (historySessions.isEmpty()) {
                    item {
                        Text(
                            text = tr("No past sessions logged for this exercise yet.", "Aún no hay sesiones registradas para este ejercicio."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                } else {
                    items(historySessions.size) { i ->
                        val (dateIso, entry) = historySessions[i]
                        val topE1rm = entry.sets.filter { !it.isWarmup && it.weightKg > 0 && it.reps > 0 }
                            .maxOfOrNull { ProgressionEngine.estimateE1rm(it.weightKg, it.reps) } ?: 0.0
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(dateIso, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    if (topE1rm > 0.0) {
                                        Text(
                                            "e1RM ${UnitFormatter.formatWeight(topE1rm, settings.unit)}",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = accent
                                        )
                                    }
                                }
                                entry.sets.forEachIndexed { sIdx, s ->
                                    val badge = s.setType.badge(isEs).ifBlank { if (s.isWarmup) tr("W", "C") else "${sIdx + 1}" }
                                    val txt = when (entry.mode) {
                                        "time" -> "${s.sec}s"
                                        "cardio" -> "${(s.sec / 60).coerceAtLeast(1)}m · ${String.format(Locale.US, "%.1f", s.speedKmh)} km/h"
                                        else -> "${UnitFormatter.formatWeight(s.weightKg, settings.unit)} × ${s.reps}"
                                    }
                                    Text(
                                        text = "$badge · $txt",
                                        style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                                        color = if (s.isWarmup) TextMuted else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSessionMuscleMap) {
        SessionMuscleMapSheet(
            title = tr("What this session works", "Qué trabaja esta sesión"),
            muscleStates = liveMuscleStates,
            breakdown = liveMuscleBreakdown,
            isLiveSession = true,
            onDismiss = { showSessionMuscleMap = false }
        )
    }

    if (showDiscardConfirm) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirm = false },
            containerColor = SurfaceCard,
            title = { Text(tr("Discard workout?", "¿Descartar entrenamiento?"), color = TextPrimary) },
            text = { Text(tr("Logged sets from this session won't be saved.", "Las series de esta sesión no se guardarán."), color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showDiscardConfirm = false
                    onDiscard()
                }) {
                    Text(tr("Discard", "Descartar"), color = RoseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirm = false }) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ExerciseSetsCard(
    exIdx: Int,
    ex: ActiveExerciseState,
    settings: UserSettings,
    onUpdateWeight: (Int, Int, Double?, Double?) -> Unit,
    onUpdateReps: (Int, Int, Int?, Int?) -> Unit,
    onUpdateSec: (Int, Int, Int) -> Unit,
    onUpdateCardio: (Int, Int, Int?, Double?) -> Unit,
    onToggleDone: (Int) -> Unit,
    onWeightTap: (Int, Double) -> Unit,
    onRepsTap: (Int, Int) -> Unit,
    onSecTap: (Int, Int) -> Unit,
    onCardioMinTap: (Int, Int) -> Unit,
    onCardioSpeedTap: (Int, Double) -> Unit,
    onEffortTap: (Int) -> Unit,
    onSetTypeSelected: (Int, SetType) -> Unit,
    onDuplicateSet: (Int) -> Unit,
    onRemoveSet: (Int) -> Unit,
    onAddSet: (Boolean) -> Unit,
    onAddDropSet: () -> Unit,
    onAddRestPauseSet: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val view = LocalView.current
    val isCardio = ex.mode == "cardio"
    val isTimeMode = ex.mode == "time"
    val isLb = settings.unit == WeightUnit.LB

    var activeHoldSetIdx by remember(ex.exerciseId) { mutableIntStateOf(-1) }
    var holdRemainingSec by remember(ex.exerciseId) { mutableIntStateOf(0) }
    var holdRunning by remember(ex.exerciseId) { mutableStateOf(false) }

    LaunchedEffect(holdRunning, activeHoldSetIdx) {
        while (holdRunning && holdRemainingSec > 0) {
            delay(1000L)
            holdRemainingSec = (holdRemainingSec - 1).coerceAtLeast(0)
            if (holdRemainingSec == 0) {
                holdRunning = false
                if (settings.soundOnRestDone) FeedbackEffects.playRestChime()
                if (settings.hapticFeedback) FeedbackEffects.hapticConfirm(view)
                val targetSet = ex.sets.getOrNull(activeHoldSetIdx)
                if (targetSet != null && !targetSet.done) {
                    onToggleDone(activeHoldSetIdx)
                }
                activeHoldSetIdx = -1
            }
        }
    }

    OpenGymCard {
        Column(modifier = Modifier.padding(14.dp)) {
            if (isTimeMode) {
                val nextTimedIdx = ex.sets.indexOfFirst { !it.done }.takeIf { it >= 0 } ?: 0
                val targetHoldIdx = if (activeHoldSetIdx in ex.sets.indices) activeHoldSetIdx else nextTimedIdx
                val targetHoldSec = ex.sets.getOrNull(targetHoldIdx)?.sec?.coerceAtLeast(5) ?: 30
                val displaySec = if (activeHoldSetIdx >= 0 && holdRemainingSec > 0) holdRemainingSec else targetHoldSec
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (holdRunning) accentContainer else SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .border(
                            1.dp,
                            if (holdRunning) accent.copy(alpha = 0.55f) else BorderSubtle,
                            RoundedCornerShape(14.dp)
                        )
                        .testTag("timed_hold_bar")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Timer,
                                contentDescription = null,
                                tint = if (holdRunning) accent else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = tr("Hold timer · Set ${targetHoldIdx + 1}", "Cronómetro · Serie ${targetHoldIdx + 1}"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Text(
                                    text = UnitFormatter.formatTimer(displaySec.toLong()),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    color = if (holdRunning) accent else TextPrimary
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (activeHoldSetIdx >= 0) {
                                Surface(
                                    onClick = {
                                        holdRunning = false
                                        activeHoldSetIdx = -1
                                        holdRemainingSec = 0
                                    },
                                    shape = CircleShape,
                                    color = SurfaceHighest
                                ) {
                                    Text(
                                        text = tr("Reset", "Reiniciar"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                            Surface(
                                onClick = {
                                    if (holdRunning) {
                                        holdRunning = false
                                    } else {
                                        if (activeHoldSetIdx < 0 || holdRemainingSec <= 0) {
                                            activeHoldSetIdx = targetHoldIdx
                                            holdRemainingSec = targetHoldSec
                                        }
                                        holdRunning = true
                                    }
                                },
                                shape = CircleShape,
                                color = accent
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (holdRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        tint = onAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (holdRunning) tr("Pause", "Pausa") else tr("Start", "Iniciar"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = onAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Spacer(Modifier.width(34.dp))
                Text(
                    text = when {
                        isCardio -> tr("Time (min)", "Tiempo (min)")
                        ex.isBodyweight -> "${tr("Added", "Extra")} (${settings.unit.label})"
                        else -> "${tr("Weight", "Peso")} (${settings.unit.label})"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1.35f)
                )
                Text(
                    text = when (ex.mode) {
                        "time" -> tr("Sec", "Seg")
                        "cardio" -> if (isLb) tr("Speed (mph)", "Vel (mph)") else tr("Speed (km/h)", "Vel (km/h)")
                        else -> tr("Reps", "Reps")
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1.15f)
                )
                if (!isCardio && settings.effortScale != EffortScale.OFF) {
                    Text(
                        text = settings.effortScale.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(0.8f)
                    )
                }
                Spacer(Modifier.width(42.dp))
            }

            ex.sets.forEachIndexed { setIdx, set ->
                SetRowItem(
                    setIndex = setIdx,
                    set = set,
                    mode = ex.mode,
                    unit = settings.unit,
                    effortScale = settings.effortScale,
                    onWeightStep = { deltaKg -> onUpdateWeight(exIdx, setIdx, deltaKg, null) },
                    onWeightTap = { onWeightTap(setIdx, set.weightKg) },
                    onRepsStep = { delta -> onUpdateReps(exIdx, setIdx, delta, null) },
                    onRepsTap = { onRepsTap(setIdx, set.reps) },
                    onSecStep = { delta -> onUpdateSec(exIdx, setIdx, delta) },
                    onSecTap = { onSecTap(setIdx, set.sec) },
                    onCardioMinStep = { deltaMin -> onUpdateCardio(exIdx, setIdx, (set.sec + deltaMin * 60).coerceAtLeast(60), null) },
                    onCardioMinTap = { onCardioMinTap(setIdx, set.sec) },
                    onCardioSpeedStep = { deltaKmh -> onUpdateCardio(exIdx, setIdx, null, (set.speedKmh + deltaKmh).coerceAtLeast(0.0)) },
                    onCardioSpeedTap = { onCardioSpeedTap(setIdx, set.speedKmh) },
                    onEffortTap = { onEffortTap(setIdx) },
                    onSetTypeSelected = { st -> onSetTypeSelected(setIdx, st) },
                    onToggleDone = { onToggleDone(setIdx) },
                    onDuplicate = { onDuplicateSet(setIdx) },
                    onDelete = { onRemoveSet(setIdx) }
                )

                if (isCardio && set.distanceKm > 0.0) {
                    val distText = if (isLb) {
                        String.format(Locale.US, "%.2f mi", set.distanceKm * 0.621371)
                    } else {
                        String.format(Locale.US, "%.2f km", set.distanceKm)
                    }
                    Text(
                        text = "${tr("Est. distance", "Distancia est.")}: $distText",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = IceBlue,
                        modifier = Modifier.padding(start = 36.dp, top = 4.dp)
                    )
                }

                if (set.done && set.records.any) {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 36.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.EmojiEvents,
                            contentDescription = null,
                            tint = AmberAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        val isEs = LocalAppIsEs.current
                        Text(
                            text = "${tr("Record!", "¡Récord!")} ${set.records.labels(isEs).joinToString(" · ")}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AmberAccent
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onAddSet(false) }
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = tr("Add set", "Añadir serie"),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
                if (ex.mode == "reps" && settings.classicSetButtons) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onAddSet(true) }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(tr("Warm-up", "Calentamiento"), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onAddDropSet)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.TrendingDown, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Drop set", style = MaterialTheme.typography.labelLarge, color = AmberAccent)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onAddRestPauseSet)
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Pause, contentDescription = null, tint = IceBlue, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Rest-Pause", style = MaterialTheme.typography.labelLarge, color = IceBlue)
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseActiveHeader(
    ex: ActiveExerciseState,
    exItem: ExerciseItem,
    settings: UserSettings,
    showFormPreview: Boolean,
    canMoveEarlier: Boolean,
    canMoveLater: Boolean,
    hasNextExercise: Boolean,
    isLinkedWithNext: Boolean,
    supersetPartnerIndex: Int?,
    onJumpToSupersetPartner: (Int) -> Unit,
    onToggleFormPreview: () -> Unit,
    onAdjustDifficultyClick: () -> Unit,
    onSwapClick: () -> Unit,
    onMoveEarlierClick: () -> Unit,
    onMoveLaterClick: () -> Unit,
    onRemoveExerciseClick: () -> Unit,
    onAddWarmupClick: () -> Unit,
    onGenerateWarmupsClick: () -> Unit,
    onEditNoteClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onToggleSupersetWithNext: () -> Unit,
    onPlateMathClick: (Double) -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val activeGym = settings.activeGym
    val exPref = settings.exercisePreferences[exItem.id]
    val exUnit = exPref?.unitOverride ?: settings.unit

    val localizedTitle = remember(exItem.id, exItem.n, isEs) {
        val loc = ExerciseLocalization.exerciseName(exItem, isEs)
        val en = ExerciseLocalization.exerciseName(exItem, false)
        if (isEs && !loc.equals(en, ignoreCase = true)) "$loc ($en)" else loc
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Large pure-white studio real-person exercise demo card positioned right above title
        AnimatedVisibility(visible = showFormPreview) {
            ExerciseAnimatedDemoCard(
                exercise = exItem,
                mode = ex.mode,
                height = 240.dp,
                overrideMediaPath = exPref?.customMediaPath,
                overrideMediaIsVideo = exPref?.customMediaIsVideo == true,
                onMinimizeClick = onToggleFormPreview
            )
        }

        if (!showFormPreview) {
            Surface(
                onClick = onToggleFormPreview,
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                    .testTag("expand_exercise_demo_chip")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            imageVector = Icons.Filled.Visibility,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = tr("Show exercise GIF & anatomy", "Mostrar GIF y anatomía del ejercicio"),
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            imageVector = Icons.Filled.UnfoldMore,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = tr("Expand", "Expandir"),
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = localizedTitle,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Box {
                Surface(
                    onClick = { menuOpen = true },
                    shape = CircleShape,
                    color = SurfaceElevated,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.MoreHoriz, contentDescription = tr("Exercise options", "Opciones del ejercicio"), tint = TextPrimary)
                    }
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = SurfaceElevated
                ) {
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.History, contentDescription = null, tint = IceBlue) },
                        text = { Text(tr("Exercise history & 1RM", "Historial y 1RM"), color = TextPrimary) },
                        onClick = {
                            menuOpen = false
                            onHistoryClick()
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null, tint = AmberAccent) },
                        text = { Text(tr("Edit exercise note", "Editar nota del ejercicio"), color = TextPrimary) },
                        onClick = {
                            menuOpen = false
                            onEditNoteClick()
                        }
                    )
                    if (ex.mode == "reps") {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Whatshot, contentDescription = null, tint = AmberAccent) },
                            text = { Text(tr("Generate warm-up ramp", "Generar rampa calentamiento"), color = TextPrimary) },
                            onClick = {
                                menuOpen = false
                                onGenerateWarmupsClick()
                            }
                        )
                    }
                    if (hasNextExercise) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.Link, contentDescription = null, tint = IceBlue) },
                            text = {
                                Text(
                                    if (isLinkedWithNext) tr("Unlink superset", "Desenlazar superserie")
                                    else tr("Superset with next", "Superserie con siguiente"),
                                    color = TextPrimary
                                )
                            },
                            onClick = {
                                menuOpen = false
                                onToggleSupersetWithNext()
                            }
                        )
                    }
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.TrendingDown, contentDescription = null, tint = AmberAccent) },
                        text = { Text(tr("Easier / Harder variation", "Variante más fácil / difícil"), color = TextPrimary) },
                        onClick = {
                            menuOpen = false
                            onAdjustDifficultyClick()
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = accent) },
                        text = { Text(tr("Swap any exercise", "Cambiar por otro ejercicio"), color = TextPrimary) },
                        onClick = {
                            menuOpen = false
                            onSwapClick()
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Visibility, contentDescription = null, tint = accent) },
                        text = { Text(if (showFormPreview) tr("Hide form demo", "Ocultar animación") else tr("Show form demo", "Ver animación de técnica"), color = TextPrimary) },
                        onClick = {
                            menuOpen = false
                            onToggleFormPreview()
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.PlayCircleFilled, contentDescription = null, tint = Color(0xFFFF3B30)) },
                        text = { Text(tr("Watch on YouTube", "Ver en YouTube"), color = TextPrimary) },
                        onClick = {
                            menuOpen = false
                            val url = ExerciseMediaCatalog.buildYouTubeSearchUrl(exItem, isEs)
                            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.Add, contentDescription = null, tint = TextPrimary) },
                        text = { Text(tr("Add warm-up set", "Añadir serie de calentamiento"), color = TextPrimary) },
                        onClick = {
                            menuOpen = false
                            onAddWarmupClick()
                        }
                    )
                    if (canMoveEarlier) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.ArrowUpward, contentDescription = null, tint = TextPrimary) },
                            text = { Text(tr("Move earlier", "Mover antes"), color = TextPrimary) },
                            onClick = {
                                menuOpen = false
                                onMoveEarlierClick()
                            }
                        )
                    }
                    if (canMoveLater) {
                        DropdownMenuItem(
                            leadingIcon = { Icon(Icons.Filled.ArrowDownward, contentDescription = null, tint = TextPrimary) },
                            text = { Text(tr("Move later", "Mover después"), color = TextPrimary) },
                            onClick = {
                                menuOpen = false
                                onMoveLaterClick()
                            }
                        )
                    }
                    HorizontalDivider(color = BorderSubtle)
                    DropdownMenuItem(
                        leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = RoseRed) },
                        text = { Text(tr("Remove from workout", "Quitar del entreno"), color = RoseRed) },
                        onClick = {
                            menuOpen = false
                            onRemoveExerciseClick()
                        }
                    )
                }
            }
        }

        // Clean single inline metadata row matching original openGym:
        // "Plan: 3 × 8  [Cuádriceps]  [Barra]" (+ Superset & optional Plate Math chip)
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = ex.planSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
            TagBadge(ExerciseLocalization.targetMuscle(ex.targetMuscle, isEs))
            TagBadge(ExerciseLocalization.equipment(ex.equipment, isEs))
            ex.supersetGroup?.let { grp ->
                TagBadge(
                    text = if (supersetPartnerIndex != null) "SS $grp → #${supersetPartnerIndex + 1}" else "SS $grp",
                    containerColor = IceBlueContainer,
                    contentColor = IceBlue,
                    modifier = if (supersetPartnerIndex != null) {
                        Modifier.clickable { onJumpToSupersetPartner(supersetPartnerIndex) }
                    } else Modifier
                )
            }
            if (settings.modulePlateMath) {
                val activeWeight = ex.sets.firstOrNull { !it.isWarmup }?.weightKg ?: 0.0
                if (activeWeight > 0.0) {
                    val bd = PlateCalculator.calculateForExercise(
                        targetTotalKg = activeWeight,
                        equipment = ex.equipment,
                        preference = exPref,
                        gymBarWeightKg = activeGym.barWeightKg,
                        ownedPlatesKg = activeGym.ownedPlatesKg,
                        unit = exUnit
                    )
                    if (bd != null) {
                        TagBadge(
                            text = PlateCalculator.formatCompact(bd, exUnit, isEs),
                            containerColor = accentContainer,
                            contentColor = accent,
                            modifier = Modifier.clickable { onPlateMathClick(activeWeight) }
                        )
                    }
                }
            }
        }

        if (ex.note.isNotBlank()) {
            Text(
                text = "${tr("Note", "Nota")}: ${ex.note}",
                style = MaterialTheme.typography.bodySmall,
                color = AmberAccent,
                modifier = Modifier.clickable(onClick = onEditNoteClick)
            )
        }

        val lastEntry = ex.history.lastEntry
        if (lastEntry != null) {
            val summary = lastEntry.sets.filter { it.done && !it.isWarmup }.joinToString(", ") { s ->
                val w = UnitFormatter.formatWeightNumber(s.weightKg, settings.unit)
                val eff = s.effort?.let { " (${settings.effortScale.label} $it)" } ?: ""
                when (ex.mode) {
                    "time" -> "${s.sec}s$eff"
                    "cardio" -> "${(s.sec / 60).coerceAtLeast(1)}m"
                    else -> "${w}×${s.reps}$eff"
                }
            }
            if (summary.isNotEmpty()) {
                Text(
                    text = "${tr("Last time", "Última vez")} (${ex.history.lastDateIso ?: ""}): $summary",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Progression coach hint matching original openGym: outlined lightbulb + bold headline + regular rationale
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                Icons.Outlined.Lightbulb,
                contentDescription = null,
                tint = accent,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .size(16.dp)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = accent)) {
                        append(ex.suggestion.headline)
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.Normal, color = accent.copy(alpha = 0.85f))) {
                        append(" · ${ex.suggestion.rationale}")
                    }
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun SetRowItem(
    setIndex: Int,
    set: ActiveSetState,
    mode: String,
    unit: WeightUnit,
    effortScale: EffortScale,
    onWeightStep: (Double) -> Unit,
    onWeightTap: () -> Unit,
    onRepsStep: (Int) -> Unit,
    onRepsTap: () -> Unit,
    onSecStep: (Int) -> Unit,
    onSecTap: () -> Unit,
    onCardioMinStep: (Int) -> Unit,
    onCardioMinTap: () -> Unit,
    onCardioSpeedStep: (Double) -> Unit,
    onCardioSpeedTap: () -> Unit,
    onEffortTap: () -> Unit,
    onSetTypeSelected: (SetType) -> Unit,
    onToggleDone: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var showSetMenu by remember { mutableStateOf(false) }
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val stepKg = if (unit == WeightUnit.KG) 2.5 else UnitFormatter.fromDisplayWeight(5.0, WeightUnit.LB)
    val effectiveType = if (set.isWarmup && set.setType == SetType.WORKING) SetType.WARMUP else set.setType

    val badgeBg = when {
        set.done -> accent.copy(alpha = 0.85f)
        effectiveType == SetType.DROP -> AmberContainer
        effectiveType == SetType.REST_PAUSE -> IceBlueContainer
        effectiveType == SetType.FAILURE -> RoseContainer
        effectiveType == SetType.WARMUP -> SurfaceHighest
        else -> SurfaceElevated
    }
    val badgeFg = when {
        set.done -> onAccent
        effectiveType == SetType.DROP -> AmberAccent
        effectiveType == SetType.REST_PAUSE -> IceBlue
        effectiveType == SetType.FAILURE -> RoseRed
        else -> TextSecondary
    }
    val badgeText = effectiveType.badge(isEs).ifBlank { "${setIndex + 1}" }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .clickable { showSetMenu = true },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg
                )
            }
            DropdownMenu(
                expanded = showSetMenu,
                onDismissRequest = { showSetMenu = false },
                containerColor = SurfaceElevated
            ) {
                SetType.entries.forEach { st ->
                    DropdownMenuItem(
                        text = {
                            val prefix = st.badge(isEs).takeIf { it.isNotBlank() }?.let { "[$it] " } ?: ""
                            Text(
                                text = "$prefix${st.displayLabel(isEs)}",
                                color = if (st == effectiveType) accent else TextPrimary,
                                fontWeight = if (st == effectiveType) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        onClick = {
                            showSetMenu = false
                            onSetTypeSelected(st)
                        }
                    )
                }
                HorizontalDivider(color = BorderSubtle)
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Filled.ContentCopy, contentDescription = null, tint = TextPrimary) },
                    text = { Text(tr("Duplicate set", "Duplicar serie"), color = TextPrimary) },
                    onClick = {
                        showSetMenu = false
                        onDuplicate()
                    }
                )
                DropdownMenuItem(
                    leadingIcon = { Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = RoseRed) },
                    text = { Text(tr("Delete set", "Eliminar serie"), color = RoseRed) },
                    onClick = {
                        showSetMenu = false
                        onDelete()
                    }
                )
            }
        }

        if (mode == "cardio") {
            val mins = (set.sec / 60).coerceAtLeast(1)
            val isLb = unit == WeightUnit.LB
            val speedDisplay = if (isLb) set.speedKmh * 0.621371 else set.speedKmh
            val speedStepKmh = if (isLb) 0.5 / 0.621371 else 0.5
            StepperPill(
                displayValue = "${mins}m",
                onMinus = { onCardioMinStep(-5) },
                onPlus = { onCardioMinStep(5) },
                onValueTap = onCardioMinTap,
                modifier = Modifier.weight(1.35f)
            )
            StepperPill(
                displayValue = String.format(Locale.US, "%.1f", speedDisplay),
                onMinus = { onCardioSpeedStep(-speedStepKmh) },
                onPlus = { onCardioSpeedStep(speedStepKmh) },
                onValueTap = onCardioSpeedTap,
                modifier = Modifier.weight(1.15f)
            )
        } else {
            StepperPill(
                displayValue = UnitFormatter.formatWeightNumber(set.weightKg, unit),
                onMinus = { onWeightStep(-stepKg) },
                onPlus = { onWeightStep(stepKg) },
                onValueTap = onWeightTap,
                modifier = Modifier.weight(1.35f)
            )

            if (mode == "time") {
                StepperPill(
                    displayValue = "${set.sec}s",
                    onMinus = { onSecStep(-5) },
                    onPlus = { onSecStep(5) },
                    onValueTap = onSecTap,
                    modifier = Modifier.weight(1.15f)
                )
            } else {
                StepperPill(
                    displayValue = "${set.reps}",
                    onMinus = { onRepsStep(-1) },
                    onPlus = { onRepsStep(1) },
                    onValueTap = onRepsTap,
                    modifier = Modifier.weight(1.15f)
                )
            }

            if (effortScale != EffortScale.OFF) {
                val effColor = effortBadgeColor(set.effort, effortScale, accent)
                Box(
                    modifier = Modifier
                        .weight(0.8f)
                        .height(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (set.effort != null) effColor.copy(alpha = 0.16f) else SurfaceElevated)
                        .border(
                            width = 1.dp,
                            color = if (set.effort != null) effColor.copy(alpha = 0.5f) else Color.Transparent,
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable(onClick = onEffortTap),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = set.effort?.let {
                            if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                        } ?: effortScale.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (set.effort != null) FontWeight.Bold else FontWeight.Medium,
                        color = if (set.effort != null) effColor else TextMuted
                    )
                }
            }
        }

        SetCheckCircle(checked = set.done, onClick = onToggleDone)
    }
}

@Composable
private fun StepperPill(
    displayValue: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    onValueTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(42.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onMinus),
            contentAlignment = Alignment.Center
        ) {
            Text("−", fontSize = 18.sp, color = TextSecondary)
        }
        Text(
            text = displayValue,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.SemiBold
            ),
            color = TextPrimary,
            maxLines = 1,
            modifier = Modifier
                .clickable(onClick = onValueTap)
                .padding(horizontal = 2.dp)
        )
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onPlus),
            contentAlignment = Alignment.Center
        ) {
            Text("+", fontSize = 18.sp, color = TextSecondary)
        }
    }
}

@Composable
private fun RestAdjustChip(label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = SurfaceElevated
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = TextPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}
