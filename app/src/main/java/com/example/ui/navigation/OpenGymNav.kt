package com.example.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.model.CURRENT_WHATS_NEW_VERSION
import com.example.data.model.RoutineExercise
import com.example.domain.SeasonalEngine
import com.example.ui.components.AdventCalendarSheet
import com.example.ui.components.AiCoachSheet
import com.example.ui.components.RoutineGlyphBadge
import com.example.ui.components.ShakeForSnowOverlay
import com.example.ui.components.WhatsNewModal
import com.example.ui.components.WorkoutSummaryModal
import com.example.ui.screens.ActiveWorkoutScreen
import com.example.ui.screens.ExercisesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OnboardingTutorialOverlay
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import com.example.ui.viewmodel.MainViewModel
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object PlanRoute
@Serializable object StatsRoute
@Serializable object ExercisesRoute
@Serializable object SettingsRoute

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OpenGymRoot(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeWorkout by viewModel.activeWorkout.collectAsStateWithLifecycle()
    val isWorkoutOpen by viewModel.isWorkoutSheetOpen.collectAsStateWithLifecycle()
    val lastCompletedWorkout by viewModel.lastCompletedWorkout.collectAsStateWithLifecycle()
    val cloudAccount by viewModel.cloudAccount.collectAsStateWithLifecycle()
    val cloudSyncState by viewModel.cloudSyncState.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
    val accent = MaterialTheme.colorScheme.primary
    val activeSeason = remember(uiState.settings.moduleSeasonal, uiState.settings.seasonalThemeMode, uiState.today) {
        SeasonalEngine.resolveSeason(uiState.settings, uiState.today)
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val isSettings = currentDest?.hasRoute<SettingsRoute>() == true

    var showStartChooser by remember { mutableStateOf(false) }
    var showWhatsNewManual by remember { mutableStateOf(false) }
    var showAdventCalendar by remember { mutableStateOf(false) }
    var aiCoachInitialTab by remember { mutableStateOf<Int?>(null) }
    var snowTriggerNonce by remember { mutableStateOf(0) }

    fun navigateTopLevel(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showTutorial = uiState.hasLoadedSettings && uiState.isCatalogReady && !uiState.settings.hasSeenTutorial

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Scaffold(
            containerColor = ObsidianBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isSettings) {
                    OpenGymBottomBar(
                        isHome = currentDest?.hasRoute<HomeRoute>() == true,
                        isPlan = currentDest?.hasRoute<PlanRoute>() == true,
                        isStats = currentDest?.hasRoute<StatsRoute>() == true,
                        isExercises = currentDest?.hasRoute<ExercisesRoute>() == true,
                        hasActiveWorkout = activeWorkout != null,
                        onSelectHome = { navigateTopLevel(HomeRoute) },
                        onSelectPlan = { navigateTopLevel(PlanRoute) },
                        onCenterStart = {
                            if (activeWorkout != null) {
                                viewModel.openWorkoutSheet()
                            } else {
                                val todayIds = viewModel.resolveTodayRoutineIds(
                                    uiState.routines,
                                    uiState.schedule,
                                    uiState.settings,
                                    uiState.today
                                )
                                val todayRoutine = todayIds.firstOrNull()?.let { id ->
                                    uiState.routines.firstOrNull { it.id == id }
                                }
                                if (todayRoutine != null) {
                                    viewModel.startRoutineWorkout(todayRoutine)
                                } else {
                                    showStartChooser = true
                                }
                            }
                        },
                        onSelectStats = { navigateTopLevel(StatsRoute) },
                        onSelectExercises = { navigateTopLevel(ExercisesRoute) }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = HomeRoute,
                enterTransition = { fadeIn(animationSpec = tween(180)) },
                exitTransition = { fadeOut(animationSpec = tween(150)) },
                popEnterTransition = { fadeIn(animationSpec = tween(180)) },
                popExitTransition = { fadeOut(animationSpec = tween(150)) },
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(bottom = innerPadding.calculateBottomPadding())
            ) {
                composable<HomeRoute> {
                    HomeScreen(
                        uiState = uiState,
                        activeWorkout = activeWorkout,
                        onShiftWeek = viewModel::shiftWeek,
                        onSelectDate = viewModel::selectDate,
                        onStartRoutine = viewModel::startRoutineWorkout,
                        onStartQuickWorkout = viewModel::startQuickEmptyWorkout,
                        onResumeActiveWorkout = viewModel::openWorkoutSheet,
                        onDismissRecovery = viewModel::dismissRecovery,
                        onDismissChallenges = viewModel::dismissChallenges,
                        onToggleCheckIn = { viewModel.toggleCheckIn(uiState.selectedDate.toString()) },
                        onLogBodyWeight = viewModel::logBodyWeight,
                        onSetFreezePolicy = viewModel::setFreezePolicy,
                        onMoveHomeModule = viewModel::moveHomeModule,
                        onReorderHomeModule = viewModel::reorderHomeModule,
                        onToggleHomeModuleVisibility = viewModel::toggleHomeModuleVisibility,
                        onResetHomeModules = viewModel::resetHomeModules,
                        onToggleTile7Goal = { enabled ->
                            viewModel.updateSettings { it.copy(showTile7Goal = enabled) }
                        },
                        onToggleFrostyWash = { enabled ->
                            viewModel.updateSettings { it.copy(showFrostyWash = enabled) }
                        },
                        onQuickLogPastWorkout = viewModel::quickLogWorkout,
                        onShiftScheduledDay = viewModel::shiftScheduledDay,
                        onClearScheduleOverride = viewModel::clearScheduleOverride,
                        onOpenTutorial = viewModel::reopenTutorial,
                        onOpenAdventCalendar = { showAdventCalendar = true },
                        onTriggerSnow = { snowTriggerNonce += 1 },
                        onOpenAiCoach = { tab ->
                            viewModel.resetAiCoachState()
                            aiCoachInitialTab = tab
                        },
                        onNavigateToPlan = { navigateTopLevel(PlanRoute) },
                        onNavigateToSettings = { navController.navigate(SettingsRoute) }
                    )
                }
                composable<PlanRoute> {
                    PlanScreen(
                        uiState = uiState,
                        onSetTrainingMode = viewModel::setTrainingMode,
                        onSetScheduleDay = viewModel::setScheduleDay,
                        onUpdateRotationOrder = viewModel::updateRotationOrder,
                        onApplyStarterPlan = viewModel::applyStarterPlan,
                        onSaveRoutine = viewModel::saveRoutine,
                        onDuplicateRoutine = viewModel::duplicateRoutine,
                        onDeleteRoutine = viewModel::deleteRoutine,
                        onStartRoutine = viewModel::startRoutineWorkout,
                        onSetDeloadSettings = viewModel::setDeloadSettings,
                        onSetRoutineFolder = viewModel::setRoutineFolder,
                        onImportSharedRoutines = viewModel::importDecodedRoutines,
                        onOpenAiPlanGenerator = {
                            viewModel.resetAiCoachState()
                            aiCoachInitialTab = 0
                        }
                    )
                }
                composable<StatsRoute> {
                    StatsScreen(
                        uiState = uiState,
                        onLogBodyWeight = viewModel::logBodyWeight,
                        onDeleteBodyWeight = viewModel::deleteBodyWeight,
                        onSaveBodyMeasurement = viewModel::saveBodyMeasurement,
                        onDeleteBodyMeasurement = viewModel::deleteBodyMeasurement,
                        onSetGoalWeight = viewModel::setGoalWeightDisplay,
                        onSaveProgressPhoto = viewModel::saveProgressPhoto,
                        onDeleteProgressPhoto = viewModel::deleteProgressPhoto,
                        onDeleteWorkoutLog = viewModel::deleteWorkoutLog,
                        onUpdateWorkoutLog = viewModel::updateWorkoutLog,
                        onRepeatWorkoutLog = { log -> viewModel.repeatWorkoutLog(log) },
                        onMoveStatsModule = viewModel::moveStatsModule,
                        onReorderStatsModule = viewModel::reorderStatsModule,
                        onToggleStatsModuleVisibility = viewModel::toggleStatsModuleVisibility,
                        onResetStatsModules = viewModel::resetStatsModules,
                        onQuickLogPastWorkout = viewModel::quickLogWorkout,
                        onOpenAiAnalyst = {
                            viewModel.resetAiCoachState()
                            aiCoachInitialTab = 1
                        }
                    )
                }
                composable<ExercisesRoute> {
                    ExercisesScreen(
                        uiState = uiState,
                        onSaveCustomExercise = viewModel::saveCustomExercise,
                        onDeleteCustomExercise = viewModel::deleteCustomExercise,
                        onToggleFavoriteExercise = viewModel::toggleFavoriteExercise,
                        onUpdateExercisePreference = viewModel::updateExercisePreference,
                        onClearExerciseCustomMedia = viewModel::clearExerciseCustomMedia,
                        onAddExerciseToRoutine = { routine, item ->
                            val isTime = item.defaultMode == "time"
                            val updated = routine.copy(
                                exercises = routine.exercises + RoutineExercise(
                                    exerciseId = item.id,
                                    sets = 3,
                                    mode = item.defaultMode,
                                    reps = if (isTime) 0 else 10,
                                    sec = if (isTime) 45 else 45,
                                    prog = if (isTime) "time" else "linear",
                                    isBodyweight = item.eq.equals("body weight", ignoreCase = true),
                                    isPerSide = item.isPerSide
                                )
                            )
                            viewModel.saveRoutine(updated)
                        }
                    )
                }
                composable<SettingsRoute> {
                    SettingsScreen(
                        settings = uiState.settings,
                        onUpdateSettings = viewModel::updateSettings,
                        onMoveHomeModule = viewModel::moveHomeModule,
                        onReorderHomeModule = viewModel::reorderHomeModule,
                        onToggleHomeModuleVisibility = viewModel::toggleHomeModuleVisibility,
                        onResetHomeModules = viewModel::resetHomeModules,
                        onMoveStatsModule = viewModel::moveStatsModule,
                        onReorderStatsModule = viewModel::reorderStatsModule,
                        onToggleStatsModuleVisibility = viewModel::toggleStatsModuleVisibility,
                        onResetStatsModules = viewModel::resetStatsModules,
                        onSelectActiveGym = viewModel::selectActiveGym,
                        onSaveGymProfile = viewModel::saveGymProfile,
                        onDeleteGymProfile = viewModel::deleteGymProfile,
                        onReopenTutorial = viewModel::reopenTutorial,
                        onQuickLogPastWorkout = viewModel::quickLogWorkout,
                        onExportJson = viewModel::exportJson,
                        onExportCsv = viewModel::exportCsv,
                        onImportJson = viewModel::importJsonBackup,
                        onImportCsv = viewModel::importCsvWorkouts,
                        onResetAllData = viewModel::resetAllData,
                        onApplyModulePreset = viewModel::applyModulePreset,
                        onApplyJustTrainingMode = viewModel::applyJustTrainingMode,
                        onOpenWhatsNew = { showWhatsNewManual = true },
                        exercises = uiState.exercises,
                        routines = uiState.routines,
                        schedule = uiState.schedule,
                        exerciseMap = uiState.exerciseMap,
                        onCommitCsvImport = viewModel::commitCsvImportResult,
                        onSyncRemindersNow = viewModel::syncRemindersNow,
                        cloudAccount = cloudAccount,
                        cloudSyncState = cloudSyncState,
                        onCloudSignedIn = viewModel::refreshCloudAccount,
                        onCloudSignedOut = viewModel::onCloudSignedOut,
                        onPushToCloud = viewModel::pushLocalDataToCloud,
                        onPullFromCloud = viewModel::pullCloudDataAndMerge,
                        onSetSeasonalThemeMode = viewModel::setSeasonalThemeMode,
                        onOpenAiCoach = {
                            viewModel.resetAiCoachState()
                            aiCoachInitialTab = 0
                        },
                        onBack = { navController.popBackStack() }
                    )
                }
        }
        }

        // Fullscreen Active Workout Sheet overlay
        AnimatedVisibility(
            visible = !showTutorial && isWorkoutOpen && activeWorkout != null,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it })
        ) {
            activeWorkout?.let { workout ->
                ActiveWorkoutScreen(
                    workout = workout,
                    settings = uiState.settings,
                    workouts = uiState.workouts,
                    bodyWeights = uiState.bodyWeights,
                    allExercises = uiState.exercises,
                    exerciseMap = uiState.exerciseMap,
                    onMinimize = viewModel::minimizeWorkoutSheet,
                    onFinish = { notes ->
                        viewModel.finishAndSaveWorkout(notes) {
                            navigateTopLevel(StatsRoute)
                        }
                    },
                    onDiscard = viewModel::discardActiveWorkout,
                    onSelectExercise = viewModel::selectWorkoutExercise,
                    onAddExercise = viewModel::addExerciseToActiveWorkout,
                    onSwapExercise = viewModel::swapActiveExercise,
                    onMoveExercise = viewModel::moveActiveExercise,
                    onRemoveExercise = viewModel::removeActiveExercise,
                    onUpdateWeight = viewModel::updateSetWeight,
                    onUpdateReps = viewModel::updateSetReps,
                    onUpdateSec = viewModel::updateSetSec,
                    onUpdateCardio = viewModel::updateSetCardio,
                    onUpdateEffort = viewModel::updateSetEffort,
                    onToggleSetDone = viewModel::toggleSetDone,
                    onAddSet = viewModel::addSet,
                    onSetSetType = viewModel::setSetType,
                    onAddDropSet = viewModel::addDropSet,
                    onAddRestPauseSet = viewModel::addRestPauseSet,
                    onGenerateWarmups = viewModel::generateWarmupSetsForExercise,
                    onUpdateExerciseNote = viewModel::updateActiveExerciseNote,
                    onToggleSupersetWithNext = viewModel::toggleSupersetWithNext,
                    onDuplicateSet = viewModel::duplicateSet,
                    onRemoveSet = viewModel::removeSet,
                    onAdjustRest = viewModel::adjustRestTimer,
                    onSetRest = viewModel::setRestTimer,
                    onToggleRestPause = viewModel::toggleRestPause,
                    onSkipRest = viewModel::skipRestTimer,
                    onSetWorkoutViewMode = viewModel::setWorkoutViewMode
                )
            }
        }

        // Interactive First-Run / Relaunchable Tutorial Overlay (renders exclusively when active)
        AnimatedVisibility(
            visible = showTutorial,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            OnboardingTutorialOverlay(
                settings = uiState.settings,
                onSelectLanguage = viewModel::setLanguage,
                onSelectUnit = { unit -> viewModel.updateSettings { it.copy(unit = unit) } },
                onSelectFreezePolicy = viewModel::setFreezePolicy,
                onSelectWorkoutView = viewModel::setWorkoutViewMode,
                onFinishWithStarterPlan = { key ->
                    viewModel.completeTutorial(applyStarterKey = key)
                },
                onFinishAndCreateOwnPlan = {
                    viewModel.completeTutorial(applyStarterKey = null)
                    navigateTopLevel(PlanRoute)
                },
                onSkip = {
                    viewModel.completeTutorial(applyStarterKey = null)
                }
            )
        }

        // Non-blocking Shake-for-Snow / Seasonal Particle Overlay
        ShakeForSnowOverlay(
            season = activeSeason,
            shakeEnabled = uiState.settings.shakeForSnowEnabled && !showTutorial,
            manualTriggerNonce = snowTriggerNonce
        )
    }

    if (showStartChooser) {
        ModalBottomSheet(
            onDismissRequest = { showStartChooser = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(tr("Start a workout", "Empezar entrenamiento"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Surface(
                    onClick = {
                        showStartChooser = false
                        viewModel.startQuickEmptyWorkout()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoutineGlyphBadge(glyph = "bolt", isActive = true)
                        Spacer(Modifier.size(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("Empty / Quick Workout", "Entreno libre / rápido"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(tr("Add exercises on the fly", "Añade ejercicios sobre la marcha"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accent)
                    }
                }
                uiState.routines.forEach { routine ->
                    Surface(
                        onClick = {
                            showStartChooser = false
                            viewModel.startRoutineWorkout(routine)
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            RoutineGlyphBadge(glyph = routine.glyph, isActive = true)
                            Spacer(Modifier.size(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(routine.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${routine.exercises.size} ${tr("exercises", "ejercicios")}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accent)
                        }
                    }
                }
            }
        }
    }

    // Post-workout Celebration & Shareable Visual Summary Modal (fixed: rendered outside showStartChooser!)
    lastCompletedWorkout?.let { completed ->
        WorkoutSummaryModal(
            workout = completed,
            unit = uiState.settings.unit,
            weekStreak = uiState.weekStreak,
            showMotivation = uiState.settings.moduleMotivation,
            exerciseMap = uiState.exerciseMap,
            onDismiss = viewModel::dismissCompletedWorkoutSummary
        )
    }

    // In-App "What's New" Modal (opened manually from Settings -> About, matching original openGym)
    if (showWhatsNewManual) {
        WhatsNewModal(
            onDismiss = {
                showWhatsNewManual = false
                if (uiState.settings.lastSeenWhatsNewVersion != CURRENT_WHATS_NEW_VERSION) {
                    viewModel.markWhatsNewSeen()
                }
            }
        )
    }

    if (showAdventCalendar) {
        AdventCalendarSheet(
            settings = uiState.settings,
            today = uiState.today,
            onOpenDay = viewModel::openAdventDay,
            onTriggerSnow = { snowTriggerNonce += 1 },
            onDismiss = { showAdventCalendar = false }
        )
    }

    aiCoachInitialTab?.let { tab ->
        AiCoachSheet(
            aiState = aiCoachState,
            initialTab = tab,
            onGeneratePlan = viewModel::generateAiWeeklyPlan,
            onAnalyzeProgress = viewModel::analyzeProgressWithAi,
            onApplyGeneratedPlan = viewModel::applyAiGeneratedPlan,
            onResetState = viewModel::resetAiCoachState,
            onDismiss = { aiCoachInitialTab = null }
        )
    }
}

@Composable
private fun OpenGymBottomBar(
    isHome: Boolean,
    isPlan: Boolean,
    isStats: Boolean,
    isExercises: Boolean,
    hasActiveWorkout: Boolean,
    onSelectHome: () -> Unit,
    onSelectPlan: () -> Unit,
    onCenterStart: () -> Unit,
    onSelectStats: () -> Unit,
    onSelectExercises: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // Crisp OLED bottom dock matching original openGym
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .background(Color(0xFF0A0B0E))
                .drawBehind {
                    drawLine(
                        color = BorderSubtle,
                        start = Offset(0f, 0.5f),
                        end = Offset(size.width, 0.5f),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                .navigationBarsPadding()
                .height(66.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.Bottom
        ) {
            BottomNavTab(
                label = tr("Home", "Inicio"),
                selected = isHome,
                filledIcon = Icons.Filled.Home,
                outlinedIcon = Icons.Outlined.Home,
                onClick = onSelectHome,
                modifier = Modifier
                    .weight(1f)
                    .height(66.dp)
                    .testTag("nav_home")
            )
            BottomNavTab(
                label = tr("Plan", "Plan"),
                selected = isPlan,
                filledIcon = Icons.Filled.CalendarToday,
                outlinedIcon = Icons.Outlined.CalendarToday,
                onClick = onSelectPlan,
                modifier = Modifier
                    .weight(1f)
                    .height(66.dp)
                    .testTag("nav_plan")
            )
            Column(
                modifier = Modifier
                    .weight(1.05f)
                    .padding(bottom = 5.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCenterStart
                    )
                    .testTag("nav_start"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(ObsidianBg)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = if (hasActiveWorkout) tr("Resume", "Reanudar") else tr("Start", "Empezar"),
                            tint = onAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
                Text(
                    text = if (hasActiveWorkout) tr("Resume", "Reanudar") else tr("Start", "Empezar"),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accent,
                    maxLines = 1
                )
            }
            BottomNavTab(
                label = tr("Stats", "Estad."),
                selected = isStats,
                filledIcon = Icons.Filled.BarChart,
                outlinedIcon = Icons.Outlined.BarChart,
                onClick = onSelectStats,
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .testTag("nav_stats")
            )
            BottomNavTab(
                label = tr("Exercises", "Ejercicios"),
                selected = isExercises,
                filledIcon = Icons.Filled.FitnessCenter,
                outlinedIcon = Icons.Outlined.FitnessCenter,
                onClick = onSelectExercises,
                modifier = Modifier
                    .weight(1f)
                    .height(68.dp)
                    .testTag("nav_exercises")
            )
        }
    }
}

@Composable
private fun BottomNavTab(
    label: String,
    selected: Boolean,
    filledIcon: ImageVector,
    outlinedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val pillColor by animateColorAsState(
        targetValue = if (selected) accentContainer else Color.Transparent,
        animationSpec = tween(220),
        label = "nav_pill_color"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) accent else TextSecondary,
        animationSpec = tween(200),
        label = "nav_content_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "nav_icon_scale"
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(pillColor)
                .padding(horizontal = 14.dp, vertical = 5.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) filledIcon else outlinedIcon,
                contentDescription = label,
                tint = contentColor,
                modifier = Modifier
                    .size(21.dp)
                    .scale(iconScale)
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            maxLines = 1
        )
    }
}
