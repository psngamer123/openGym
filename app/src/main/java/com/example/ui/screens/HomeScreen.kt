package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.DEFAULT_HOME_MODULES
import com.example.data.model.FreezePolicy
import com.example.data.model.Routine
import com.example.data.model.StreakIconStyle
import com.example.data.model.TrainingMode
import com.example.domain.StreakAndStatsCalculator
import com.example.domain.UnitFormatter
import com.example.ui.components.BodyMapCanvas
import com.example.ui.components.CheckInBarcodeCanvas
import com.example.ui.components.OpenGymCard
import com.example.ui.components.ProgressPillBar
import com.example.ui.components.ReorderableModuleList
import com.example.ui.components.RoutineGlyphBadge
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.components.SessionMuscleMapSheet
import com.example.ui.components.TagBadge
import com.example.ui.components.buildMuscleStatesForExercises
import com.example.ui.components.buildRoutineMuscleData
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.LocalAppLocale
import com.example.ui.theme.OnLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.HomeUiState
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: HomeUiState,
    activeWorkout: ActiveWorkoutState?,
    onShiftWeek: (Int) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onStartRoutine: (Routine) -> Unit,
    onStartQuickWorkout: () -> Unit,
    onResumeActiveWorkout: () -> Unit,
    onDismissRecovery: () -> Unit,
    onDismissChallenges: () -> Unit,
    onToggleCheckIn: () -> Unit,
    onLogBodyWeight: (String, Double, String) -> Unit,
    onSetFreezePolicy: (FreezePolicy) -> Unit,
    onMoveHomeModule: (String, Int) -> Unit,
    onReorderHomeModule: (Int, Int) -> Unit = { _, _ -> },
    onToggleHomeModuleVisibility: (String) -> Unit,
    onResetHomeModules: () -> Unit,
    onToggleTile7Goal: (Boolean) -> Unit,
    onToggleFrostyWash: (Boolean) -> Unit,
    onQuickLogPastWorkout: (String, String, String) -> Boolean,
    onShiftScheduledDay: (LocalDate, LocalDate) -> Unit,
    onClearScheduleOverride: (LocalDate) -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenAdventCalendar: () -> Unit = {},
    onTriggerSnow: () -> Unit = {},
    onOpenAiCoach: (Int) -> Unit = {},
    onNavigateToPlan: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val locale = LocalAppLocale.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var showWorkoutChooser by remember { mutableStateOf(false) }
    var showCustomizeSheet by remember { mutableStateOf(false) }
    var showCheckInPassDialog by remember { mutableStateOf(false) }
    var showWeighInDialog by remember { mutableStateOf(false) }
    var showQuickLogSheet by remember { mutableStateOf(false) }
    var showMiniMonthGrid by remember { mutableStateOf(false) }
    var showRescheduleSheet by remember { mutableStateOf(false) }
    var showFreezePolicyDialog by remember { mutableStateOf(false) }
    var muscleMapPreviewRoutine by remember { mutableStateOf<Routine?>(null) }

    val dateFormatter = remember(locale, isEs) {
        if (isEs) DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", locale)
        else DateTimeFormatter.ofPattern("EEEE d MMMM", locale)
    }
    val monthFormatter = remember(locale) { DateTimeFormatter.ofPattern("MMMM yyyy", locale) }

    val weekStartDate = remember(uiState.today, uiState.selectedWeekOffset, uiState.settings.weekStart) {
        StreakAndStatsCalculator.weekKeyOf(
            uiState.today.plusWeeks(uiState.selectedWeekOffset.toLong()),
            uiState.settings.weekStart
        )
    }
    val weekDates = remember(weekStartDate) {
        (0L..6L).map { weekStartDate.plusDays(it) }
    }
    val workoutsCountByDate = remember(uiState.workouts) {
        uiState.workouts.groupingBy { it.dateIso }.eachCount()
    }
    val workoutDatesSet = workoutsCountByDate.keys

    val selectedDateIso = uiState.selectedDate.toString()
    val isSelectedDateOverridden = selectedDateIso in uiState.settings.scheduleOverrides
    val selectedRoutineIds = remember(
        uiState.selectedDate,
        uiState.routines,
        uiState.schedule,
        uiState.settings
    ) {
        uiState.settings.scheduleOverrides[selectedDateIso]?.let { overrideIds ->
            return@remember overrideIds.filter { id -> uiState.routines.any { it.id == id } }
        }
        if (uiState.settings.trainingMode == TrainingMode.ROTATION) {
            val seq = uiState.settings.rotationRoutineIds.filter { id -> uiState.routines.any { it.id == id } }
            if (seq.isEmpty()) emptyList()
            else listOf(seq[uiState.settings.rotationIndex.mod(seq.size)])
        } else {
            uiState.schedule[uiState.selectedDate.dayOfWeek.value] ?: emptyList()
        }
    }
    val selectedRoutines = remember(selectedRoutineIds, uiState.routines) {
        selectedRoutineIds.mapNotNull { id -> uiState.routines.firstOrNull { it.id == id } }
    }

    val plannedDaysThisWeek = remember(weekDates, uiState.schedule, uiState.settings.trainingMode, uiState.settings.rotationRoutineIds) {
        if (uiState.settings.trainingMode == TrainingMode.ROTATION) {
            uiState.settings.rotationRoutineIds.size.coerceAtMost(7)
        } else {
            weekDates.count { (uiState.schedule[it.dayOfWeek.value] ?: emptyList()).isNotEmpty() }
        }
    }
    val completedDaysThisWeek = remember(weekDates, workoutDatesSet) {
        weekDates.count { it.toString() in workoutDatesSet }
    }
    val leftThisWeek = (plannedDaysThisWeek - completedDaysThisWeek).coerceAtLeast(0)

    val orderedModules = remember(
        uiState.settings.homeModulesOrder,
        uiState.settings.hiddenHomeModules,
        uiState.settings.moduleBody,
        uiState.settings.moduleGymCheckIn,
        uiState.settings.moduleMotivation
    ) {
        (uiState.settings.homeModulesOrder + DEFAULT_HOME_MODULES)
            .distinct()
            .filter { id ->
                if (id in uiState.settings.hiddenHomeModules) return@filter false
                when (id) {
                    "weight" -> uiState.settings.moduleBody
                    "checkin" -> uiState.settings.moduleGymCheckIn
                    "streak", "challenges", "recovery" -> uiState.settings.moduleMotivation
                    else -> true
                }
            }
    }

    val isWeekFreezeCovered = uiState.settings.moduleMotivation &&
        uiState.settings.showFrostyWash &&
        (weekStartDate in uiState.weekStreak.freezeUsedWeeks)

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val resolvedSeason = com.example.domain.SeasonalEngine.resolveSeason(uiState.settings, uiState.today)
            if (resolvedSeason != com.example.data.model.ActiveSeason.NONE) {
                item(key = "home_seasonal_garland") {
                    com.example.ui.components.SeasonalGarlandBanner(season = resolvedSeason)
                }
            }
            // Top bar with Customize ("Personalizar") and Settings
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "openGym",
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = uiState.today.format(dateFormatter).replaceFirstChar { it.uppercase() },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            onClick = { showCustomizeSheet = true },
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceCard,
                            modifier = Modifier
                                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                .testTag("customize_home_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Customize", "Personalizar"), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                            }
                        }
                        Surface(
                            onClick = onNavigateToSettings,
                            shape = CircleShape,
                            color = SurfaceCard,
                            modifier = Modifier
                                .size(44.dp)
                                .border(1.dp, BorderSubtle, CircleShape)
                                .testTag("settings_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = tr("Settings", "Configuración"),
                                    tint = TextPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (com.example.domain.SeasonalEngine.shouldShowAdventCalendar(uiState.settings, uiState.today)) {
                item(key = "home_advent_calendar") {
                    com.example.ui.components.AdventCalendarHomeCard(
                        settings = uiState.settings,
                        today = uiState.today,
                        onOpenSheet = onOpenAdventCalendar,
                        onTriggerSnow = onTriggerSnow
                    )
                }
            }

            if (uiState.settings.moduleAiCoach) {
                item(key = "home_ai_coach_card") {
                    Surface(
                        onClick = { onOpenAiCoach(1) },
                        shape = RoundedCornerShape(18.dp),
                        color = SurfaceCard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                            .testTag("home_ai_coach_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("AI Training Coach", "Coach IA de Entrenamiento"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = tr("Generate custom plans or analyze plateaus", "Crea planes a medida o analiza tu progreso"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = tr("Open", "Abrir"),
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                        }
                    }
                }
            }

            // Show empty-plan setup banner only when user has no routines yet
            if (uiState.routines.isEmpty()) {
                item {
                    OpenGymCard(accentGlow = accent) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(tr("Ready to train", "Listo para empezar"), style = MaterialTheme.typography.titleMedium, color = accent)
                                TextButton(onClick = onOpenTutorial) {
                                    Text(tr("Tutorial", "Ver tutorial"), color = TextSecondary)
                                }
                            }
                            Text(
                                text = tr(
                                    "Load a ready-made starter plan, build your own routine, or quick-log a past workout.",
                                    "Carga un plan inicial, crea tu propio plan o registra rápido un entrenamiento pasado."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = onNavigateToPlan,
                                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Starter plan", "Cargar plan inicial"), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onNavigateToPlan,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.EditNote, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("My own plan", "Crear mi plan"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // Active workout resume banner if minimized
            if (activeWorkout != null) {
                item {
                    Surface(
                        onClick = onResumeActiveWorkout,
                        shape = RoundedCornerShape(16.dp),
                        color = accentContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accent)
                                Spacer(Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "${tr("In progress", "En curso")} · ${activeWorkout.routineName}",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = accent
                                    )
                                    Text(
                                        text = "${UnitFormatter.formatTimer(activeWorkout.elapsedSec)} · ${activeWorkout.completedSetsCount}/${activeWorkout.totalWorkSetsCount} ${tr("sets", "series")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                            Text(tr("Resume", "Reanudar"), style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                    }
                }
            }

            // Modular customizable Home cards
            items(orderedModules, key = { it }) { moduleId ->
                when (moduleId) {
                    "calendar" -> {
                        OpenGymCard(
                            accentGlow = if (isWeekFreezeCovered) IceBlue else accent
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .animateContentSize(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = { onShiftWeek(-1) }) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = tr("Previous week", "Semana anterior"), tint = TextSecondary)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { showMiniMonthGrid = !showMiniMonthGrid }
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        val weekLabel = when (uiState.selectedWeekOffset) {
                                            0 -> tr("This week", "Esta semana")
                                            -1 -> tr("Last week", "Semana pasada")
                                            1 -> tr("Next week", "Próxima semana")
                                            else -> "${weekDates.first().dayOfMonth} ${weekDates.first().month.getDisplayName(TextStyle.SHORT, locale)}"
                                        }
                                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(weekLabel, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        if (isWeekFreezeCovered) {
                                            Spacer(Modifier.width(6.dp))
                                            TagBadge(tr("Frost", "Escarcha"), containerColor = IceBlueContainer, contentColor = IceBlue)
                                        }
                                    }
                                    IconButton(onClick = { onShiftWeek(1) }) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = tr("Next week", "Siguiente semana"), tint = TextSecondary)
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                // 7-day strip with frosty wash & multiple workout dots
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isWeekFreezeCovered) IceBlueContainer.copy(alpha = 0.55f) else Color.Transparent)
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    weekDates.forEach { date ->
                                        val isToday = date == uiState.today
                                        val isSelected = date == uiState.selectedDate
                                        val dayIso = date.toString()
                                        val dayWorkoutCount = workoutsCountByDate[dayIso] ?: 0
                                        val isCheckedIn = dayIso in uiState.settings.checkinDates
                                        val hasPlan = uiState.settings.scheduleOverrides[dayIso]?.isNotEmpty()
                                            ?: if (uiState.settings.trainingMode == TrainingMode.FIXED_WEEK) {
                                                (uiState.schedule[date.dayOfWeek.value] ?: emptyList()).isNotEmpty()
                                            } else false

                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onSelectDate(date) }
                                                .padding(vertical = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = date.dayOfWeek.getDisplayName(TextStyle.SHORT, locale).take(2).uppercase(),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isToday) accent else TextSecondary
                                            )
                                            Spacer(Modifier.height(6.dp))
                                            Box(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            isToday -> accent
                                                            isSelected -> SurfaceHighest
                                                            else -> Color.Transparent
                                                        }
                                                    )
                                                    .border(
                                                        width = if (isSelected && !isToday) 1.dp else 0.dp,
                                                        color = if (isSelected && !isToday) accent else Color.Transparent,
                                                        shape = CircleShape
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = date.dayOfMonth.toString(),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isToday) onAccent else TextPrimary
                                                )
                                            }
                                            Spacer(Modifier.height(5.dp))
                                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                                                when {
                                                    dayWorkoutCount >= 2 -> {
                                                        repeat(2) {
                                                            Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                                                        }
                                                    }
                                                    dayWorkoutCount == 1 -> {
                                                        Box(Modifier.size(6.dp).clip(CircleShape).background(accent))
                                                    }
                                                    hasPlan -> {
                                                        Box(Modifier.size(6.dp).clip(CircleShape).background(TextMuted))
                                                    }
                                                    else -> {
                                                        Box(Modifier.size(6.dp))
                                                    }
                                                }
                                                if (isCheckedIn) {
                                                    Box(Modifier.size(5.dp).clip(CircleShape).background(IceBlue))
                                                }
                                            }
                                        }
                                    }
                                }

                                // Expandable Mini Month Calendar
                                AnimatedVisibility(visible = showMiniMonthGrid) {
                                    MiniMonthCalendarGrid(
                                        selectedDate = uiState.selectedDate,
                                        today = uiState.today,
                                        workoutDates = workoutDatesSet,
                                        checkinDates = uiState.settings.checkinDates,
                                        freezeWeeks = if (uiState.settings.showFrostyWash) uiState.weekStreak.freezeUsedWeeks else emptySet(),
                                        weekStart = uiState.settings.weekStart,
                                        onSelectDate = onSelectDate
                                    )
                                }

                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = when {
                                        plannedDaysThisWeek == 0 -> tr("No sessions scheduled this week · Tap calendar to expand", "Sin sesiones fijas esta semana · Toca el calendario para ampliar")
                                        isEs -> "Quedan $leftThisWeek de $plannedDaysThisWeek esta semana"
                                        else -> "$leftThisWeek of $plannedDaysThisWeek left this week"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    modifier = Modifier.align(Alignment.CenterHorizontally)
                                )

                                // Compact Tile 7 indicator matching original openGym
                                if (uiState.settings.showTile7Goal) {
                                    val activeWeekDays = remember(weekDates, workoutDatesSet, uiState.settings.checkinDates) {
                                        weekDates.count { it.toString() in workoutDatesSet || it.toString() in uiState.settings.checkinDates }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        repeat(7) { idx ->
                                            val filled = idx < activeWeekDays
                                            val isSeventh = idx == 6
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(5.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        when {
                                                            filled -> accent
                                                            isSeventh -> accent.copy(alpha = 0.25f)
                                                            else -> SurfaceHighest
                                                        }
                                                    )
                                            )
                                        }
                                    }
                                    if (activeWeekDays >= 6) {
                                        Spacer(Modifier.height(6.dp))
                                        Text(
                                            text = if (activeWeekDays >= 7) {
                                                tr("Tile 7 complete!", "¡Casilla 7 completada!")
                                            } else {
                                                tr("Tile 7 is waiting for you!", "¡La casilla 7 te está esperando!")
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = accent,
                                            modifier = Modifier.align(Alignment.CenterHorizontally)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    "today" -> {
                        OpenGymCard {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                if (uiState.settings.deloadModeEnabled || isSelectedDateOverridden) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            if (uiState.settings.deloadModeEnabled) {
                                                TagBadge(
                                                    text = tr("Deload ${uiState.settings.deloadPercent}%", "Descarga ${uiState.settings.deloadPercent}%"),
                                                    containerColor = AmberContainer,
                                                    contentColor = AmberAccent
                                                )
                                            }
                                            if (isSelectedDateOverridden) {
                                                TagBadge(
                                                    text = tr("Rescheduled", "Reprogramado"),
                                                    containerColor = IceBlueContainer,
                                                    contentColor = IceBlue
                                                )
                                            }
                                        }
                                        if (isSelectedDateOverridden) {
                                            Text(
                                                text = tr("Restore", "Restaurar"),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = accent,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onClearScheduleOverride(uiState.selectedDate) }
                                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }

                                if (selectedRoutines.isNotEmpty()) {
                                    selectedRoutines.forEach { selectedRoutine ->
                                        val targets = selectedRoutine.exercises.mapNotNull { uiState.exerciseMap[it.exerciseId]?.tg }
                                        val parts = selectedRoutine.exercises.mapNotNull { uiState.exerciseMap[it.exerciseId]?.bp }
                                        val muscleMap = remember(selectedRoutine, uiState.exerciseMap) {
                                            buildMuscleStatesForExercises(targets, parts)
                                        }
                                        val dayTag = when {
                                            uiState.settings.trainingMode == TrainingMode.ROTATION -> tr("Up next", "Siguiente")
                                            uiState.selectedDate == uiState.today -> tr("Today", "Hoy")
                                            else -> uiState.selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase() }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = SurfaceElevated,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RoutineGlyphBadge(glyph = selectedRoutine.glyph, size = 42.dp, isActive = true)
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                        Text(dayTag, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                                        if (uiState.selectedDate.toString() in workoutDatesSet) {
                                                            TagBadge(tr("Done ✓", "Hecho ✓"), containerColor = accentContainer, contentColor = accent)
                                                        }
                                                    }
                                                    Text(
                                                        text = selectedRoutine.name,
                                                        style = MaterialTheme.typography.titleLarge,
                                                        color = TextPrimary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Surface(
                                                    onClick = { muscleMapPreviewRoutine = selectedRoutine },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = SurfaceCard,
                                                    modifier = Modifier
                                                        .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                                                        .testTag("home_muscle_map_button")
                                                ) {
                                                    BodyMapCanvas(
                                                        muscleStates = muscleMap,
                                                        modifier = Modifier
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                            .size(width = 56.dp, height = 44.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(10.dp))
                                                Button(
                                                    onClick = { onStartRoutine(selectedRoutine) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = accent.copy(alpha = 0.2f), contentColor = accent),
                                                    shape = RoundedCornerShape(12.dp),
                                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                                    modifier = Modifier.testTag("home_start_button")
                                                ) {
                                                    Text(tr("Start", "Empezar"), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    val nextScheduled = findNextScheduledRoutine(uiState, locale, isEs)
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = SurfaceElevated,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onNavigateToPlan() }
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            RoutineGlyphBadge(glyph = "rest", size = 42.dp, isActive = false)
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (uiState.selectedDate == uiState.today) tr("Today · Rest day", "Hoy · Día de descanso") else tr("Rest day", "Día de descanso"),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextPrimary
                                                )
                                                Text(
                                                    text = nextScheduled ?: tr("Tap Plan to schedule routines", "Toca Plan para programar tus rutinas"),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showWorkoutChooser = true }
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Other", "Otro"), style = MaterialTheme.typography.labelMedium, color = TextSecondary, maxLines = 1)
                                    }
                                    if (selectedRoutines.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { showRescheduleSheet = true }
                                                .padding(vertical = 8.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(Icons.Filled.EventRepeat, contentDescription = null, tint = IceBlue, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(tr("Move day", "Mover día"), style = MaterialTheme.typography.labelMedium, color = IceBlue, maxLines = 1)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { showQuickLogSheet = true }
                                            .padding(vertical = 8.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.EditNote, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Quick Log", "Rápido"), style = MaterialTheme.typography.labelMedium, color = accent, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    "checkin" -> {
                        val todayIso = uiState.today.toString()
                        val checkedToday = todayIso in uiState.settings.checkinDates
                        val monthPrefix = todayIso.substring(0, 7)
                        val monthCount = uiState.settings.checkinDates.count { it.startsWith(monthPrefix) }
                        val activeGym = uiState.settings.activeGym
                        val memberCode = activeGym.checkinCode.ifBlank { uiState.settings.checkinMemberCode }

                        OpenGymCard(accentGlow = if (checkedToday) accent else IceBlue) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (checkedToday) accentContainer else SurfaceElevated)
                                            .clickable { showCheckInPassDialog = true },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.QrCode2, contentDescription = tr("Member pass", "Pase de socio"), tint = if (checkedToday) accent else TextPrimary)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "${tr("Check-in", "Check-in")} · ${activeGym.name}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (memberCode.isNotBlank()) {
                                                "$monthCount ${tr("this month · Tap QR for pass", "este mes · Toca QR para pase")}"
                                            } else {
                                                "$monthCount ${tr("visits this month", "visitas este mes")}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Button(
                                    onClick = onToggleCheckIn,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (checkedToday) accentContainer else accent,
                                        contentColor = if (checkedToday) accent else onAccent
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (checkedToday) Icons.Filled.CheckCircle else Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (checkedToday) tr("Checked in", "Hecho") else tr("Check in", "Check-in"))
                                }
                            }
                        }
                    }

                    "weight" -> {
                        val latest = uiState.bodyWeights.firstOrNull()
                        val deltaKg = remember(uiState.bodyWeights, uiState.today) {
                            if (uiState.bodyWeights.size < 2) null
                            else {
                                val cutoff = uiState.today.minusDays(30).toString()
                                val base = uiState.bodyWeights.lastOrNull { it.dateIso >= cutoff } ?: uiState.bodyWeights.last()
                                uiState.bodyWeights.first().weightKg - base.weightKg
                            }
                        }
                        OpenGymCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SurfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.MonitorWeight, contentDescription = null, tint = accent)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(tr("Body weight", "Peso corporal"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Text(
                                            text = latest?.let { UnitFormatter.formatWeight(it.weightKg, uiState.settings.unit) } ?: "—",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary
                                        )
                                        deltaKg?.let { d ->
                                            val sign = if (d >= 0) "+" else "−"
                                            Text(
                                                text = "$sign${UnitFormatter.formatWeight(kotlin.math.abs(d), uiState.settings.unit)} (30d)",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = accent
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = { showWeighInDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = accent),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(tr("Log", "Registrar"))
                                }
                            }
                        }
                    }

                    "streak" -> {
                        val st = uiState.weekStreak
                        val streakIcon = when (uiState.settings.streakIconStyle) {
                            StreakIconStyle.FLAME -> Icons.Filled.LocalFireDepartment
                            StreakIconStyle.BOLT -> Icons.Filled.Bolt
                            StreakIconStyle.TROPHY -> Icons.Filled.EmojiEvents
                            StreakIconStyle.SNOW_FLAME -> Icons.Filled.AcUnit
                        }
                        val policyLabel = when (uiState.settings.freezePolicy) {
                            FreezePolicy.NONE -> tr("No freezes", "Sin congelaciones")
                            FreezePolicy.GENTLE -> tr("Gentle", "Suave")
                            FreezePolicy.GENEROUS -> tr("Generous", "Generosa")
                        }
                        OpenGymCard(
                            accentGlow = AmberAccent,
                            modifier = Modifier.clickable { showFreezePolicyDialog = true }
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(streakIcon, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(28.dp))
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text(tr("Week streak", "Racha semanal"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            Text(
                                                text = "${st.current} ${if (st.current == 1) tr("week", "semana") else tr("weeks", "semanas")}",
                                                style = MaterialTheme.typography.titleLarge,
                                                color = TextPrimary
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        if (st.savedByFreezeThisStreak) {
                                            TagBadge(tr("Saved", "Guardado"), containerColor = IceBlueContainer, contentColor = IceBlue)
                                        } else {
                                            Text("${tr("Best", "Mejor")}: ${st.best}", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                                        }
                                        if (st.maxFreezes > 0) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                repeat(st.maxFreezes) { idx ->
                                                    val active = idx < st.freezes
                                                    Icon(
                                                        Icons.Filled.AcUnit,
                                                        contentDescription = null,
                                                        tint = if (active) IceBlue else TextMuted,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                                Spacer(Modifier.width(2.dp))
                                                Text(policyLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                            }
                                        } else {
                                            Text(policyLabel, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "recovery" -> {
                        AnimatedVisibility(visible = uiState.recoveryInsight != null && !uiState.recoveryDismissed) {
                            val insight = uiState.recoveryInsight ?: return@AnimatedVisibility
                            OpenGymCard(accentGlow = accent) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.AccessibilityNew, contentDescription = tr("Recovery", "Recuperación"), tint = onAccent, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tr("Recovery", "Recuperación"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        Spacer(Modifier.height(2.dp))
                                        Text(insight.headline, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Spacer(Modifier.height(4.dp))
                                        Text(insight.subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = onDismissRecovery) {
                                        Icon(Icons.Filled.Close, contentDescription = tr("Dismiss", "Cerrar"), tint = TextMuted, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    "challenges" -> {
                        AnimatedVisibility(visible = !uiState.challengesDismissed && uiState.challenges.isNotEmpty()) {
                            val doneCount = uiState.challenges.count { it.completed }
                            OpenGymCard(accentGlow = AmberAccent) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(AmberAccent),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Filled.TrackChanges, contentDescription = null, tint = OnLime, modifier = Modifier.size(22.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${uiState.today.format(monthFormatter).replaceFirstChar { it.uppercase() }} · $doneCount/${uiState.challenges.size}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            Text(tr("This month's challenges", "Retos de este mes"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        }
                                        IconButton(onClick = onDismissChallenges) {
                                            Icon(Icons.Filled.Close, contentDescription = tr("Dismiss", "Cerrar"), tint = TextMuted, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    uiState.challenges.forEachIndexed { idx, ch ->
                                        val icon = when {
                                            ch.completed -> Icons.Filled.Check
                                            ch.id == "weighins" -> Icons.Filled.MonitorWeight
                                            else -> Icons.Filled.FitnessCenter
                                        }
                                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .background(if (ch.completed) accentContainer else SurfaceElevated),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(icon, contentDescription = null, tint = if (ch.completed) accent else TextSecondary, modifier = Modifier.size(18.dp))
                                            }
                                            Spacer(Modifier.width(12.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(ch.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = "${if (ch.completed) "✓ " else ""}${ch.currentLabel} / ${ch.targetLabel}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (ch.completed) accent else TextSecondary
                                                    )
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                ProgressPillBar(progress = ch.progress, color = if (ch.completed) accent else AmberAccent, height = 8.dp)
                                            }
                                        }
                                        if (idx < uiState.challenges.lastIndex) Spacer(Modifier.height(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(92.dp)) }
        }
    }

    // Choose a different workout sheet
    if (showWorkoutChooser) {
        ModalBottomSheet(
            onDismissRequest = { showWorkoutChooser = false },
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
                Text(tr("Pick any routine or start an open session.", "Elige cualquier rutina o inicia una sesión libre."), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(4.dp))
                Surface(
                    onClick = {
                        showWorkoutChooser = false
                        onStartQuickWorkout()
                    },
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        RoutineGlyphBadge(glyph = "bolt", isActive = true)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(tr("Empty / Quick Workout", "Entreno libre / rápido"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(tr("Add any exercise as you go", "Añade ejercicios sobre la marcha"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accent)
                    }
                }
                uiState.routines.forEach { routine ->
                    Surface(
                        onClick = {
                            showWorkoutChooser = false
                            onStartRoutine(routine)
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            RoutineGlyphBadge(glyph = routine.glyph, isActive = true)
                            Spacer(Modifier.width(12.dp))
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

    // Customize Home Sheet ("Personalizar")
    if (showCustomizeSheet) {
        val allOrdered = (uiState.settings.homeModulesOrder + DEFAULT_HOME_MODULES).distinct()
        ModalBottomSheet(
            onDismissRequest = { showCustomizeSheet = false },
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(tr("Customize Home", "Personalizar Inicio"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(tr("Reorder or hide modules anytime", "Reordena u oculta tarjetas en cualquier momento"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        TextButton(onClick = onResetHomeModules) {
                            Text(tr("Reset", "Restaurar"), color = accent)
                        }
                    }
                }
                item {
                    ReorderableModuleList(
                        items = allOrdered,
                        hiddenIds = uiState.settings.hiddenHomeModules,
                        labelFor = { modId ->
                            when (modId) {
                                "calendar" -> tr("Mini Calendar & Tile 7", "Mini Calendario y Casilla 7")
                                "today" -> tr("Today's Workout / Rest Day", "Entreno de hoy / Día de descanso")
                                "checkin" -> tr("Gym Check-in & Member Pass", "Check-in y pase de gimnasio")
                                "weight" -> tr("Quick Body Weight", "Peso corporal rápido")
                                "streak" -> tr("Week Streak & Freezes", "Racha semanal y congelaciones")
                                "recovery" -> tr("Muscle Recovery Insight", "Recuperación muscular")
                                "challenges" -> tr("Monthly Challenges", "Retos de este mes")
                                else -> modId
                            }
                        },
                        onMoveDelta = onMoveHomeModule,
                        onReorder = onReorderHomeModule,
                        onToggleVisibility = onToggleHomeModuleVisibility
                    )
                }
                item {
                    Surface(shape = RoundedCornerShape(14.dp), color = SurfaceElevated, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(tr("Show Tile 7 weekly goal", "Mostrar Casilla 7 semanal"), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Switch(
                                    checked = uiState.settings.showTile7Goal,
                                    onCheckedChange = onToggleTile7Goal,
                                    colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(tr("Frosty wash on freeze weeks", "Lavado escarchado en congelaciones"), style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Switch(
                                    checked = uiState.settings.showFrostyWash,
                                    onCheckedChange = onToggleFrostyWash,
                                    colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Member Check-in Barcode Pass Dialog
    if (showCheckInPassDialog) {
        val activeGym = uiState.settings.activeGym
        val code = activeGym.checkinCode.ifBlank { uiState.settings.checkinMemberCode }
        AlertDialog(
            onDismissRequest = { showCheckInPassDialog = false },
            containerColor = SurfaceCard,
            title = { Text("${tr("Gym Pass", "Pase de gimnasio")} · ${activeGym.name}", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CheckInBarcodeCanvas(code = code.ifBlank { "OPENGYM-${activeGym.id.uppercase()}" })
                    Text(
                        text = tr(
                            "Edit your membership ID in Settings → Gyms & Equipment.",
                            "Edita tu código de socio en Configuración → Gimnasios y equipo."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onToggleCheckIn()
                        showCheckInPassDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    val checkedToday = uiState.today.toString() in uiState.settings.checkinDates
                    Text(if (checkedToday) tr("Undo check-in", "Quitar check-in") else tr("Check in today", "Hacer check-in"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCheckInPassDialog = false }) { Text(tr("Close", "Cerrar"), color = TextSecondary) }
            }
        )
    }

    // Quick Weigh-In Dialog
    if (showWeighInDialog) {
        var text by remember {
            mutableStateOf(
                uiState.bodyWeights.firstOrNull()?.let {
                    UnitFormatter.formatWeightNumber(it.weightKg, uiState.settings.unit)
                } ?: ""
            )
        }
        AlertDialog(
            onDismissRequest = { showWeighInDialog = false },
            containerColor = SurfaceCard,
            title = { Text("${tr("Log body weight", "Registrar peso")} (${uiState.settings.unit.label})", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(tr("Today's weight", "Peso de hoy")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = text.toDoubleOrNull()
                        if (v != null && v > 0.0) {
                            onLogBodyWeight(uiState.today.toString(), v, "")
                            showWeighInDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showWeighInDialog = false }) { Text(tr("Cancel", "Cancelar"), color = TextSecondary) }
            }
        )
    }

    // Quick Log Sheet ("One exercise per line")
    if (showQuickLogSheet) {
        var notesText by remember { mutableStateOf("") }
        var routineTitle by remember { mutableStateOf(if (isEs) "Registro rápido" else "Quick Log") }
        var dateText by remember { mutableStateOf(uiState.selectedDate.toString()) }
        var parseError by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { showQuickLogSheet = false },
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
                Text(tr("Quick Log Past Workout", "Registro rápido (uno por línea)"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    text = tr(
                        "Type one exercise per line: e.g. \"Bench Press 80x8, 80x8\" or \"Push-Up 3x12\" or \"Plank 60s, 60s\"",
                        "Escribe un ejercicio por línea: ej. \"Press banca 80x8, 80x8\", \"Flexiones de rodillas 3x12\" o \"Plancha 60s, 45s\""
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = routineTitle,
                        onValueChange = { routineTitle = it },
                        label = { Text(tr("Workout name", "Nombre")) },
                        singleLine = true,
                        modifier = Modifier.weight(1.3f)
                    )
                    OutlinedTextField(
                        value = dateText,
                        onValueChange = { dateText = it },
                        label = { Text(tr("Date (YYYY-MM-DD)", "Fecha")) },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = notesText,
                    onValueChange = {
                        notesText = it
                        parseError = false
                    },
                    label = { Text(tr("Workout lines", "Líneas del entrenamiento")) },
                    placeholder = { Text("Press banca 80x8, 80x8, 75x10\nFlexiones 15, 12, 10") },
                    minLines = 4,
                    maxLines = 8,
                    modifier = Modifier.fillMaxWidth()
                )
                if (parseError) {
                    Text(
                        tr("Could not parse any exercises. Write at least one line.", "No se pudo interpretar ningún ejercicio."),
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberAccent
                    )
                }
                Button(
                    onClick = {
                        val ok = onQuickLogPastWorkout(notesText, dateText.trim(), routineTitle.trim())
                        if (ok) showQuickLogSheet = false else parseError = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(tr("Save Workout", "Guardar entrenamiento"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Reschedule / Calendar Day Shifting Sheet
    if (showRescheduleSheet) {
        val options = listOf(1L, 2L, 3L).map { offset ->
            val target = uiState.selectedDate.plusDays(offset)
            val label = when (offset) {
                1L -> tr("Move to tomorrow", "Mover a mañana")
                else -> tr("Move +$offset days", "Mover +$offset días")
            }
            val dateDesc = target.format(dateFormatter).replaceFirstChar { it.uppercase() }
            Triple(target, label, dateDesc)
        }
        ModalBottomSheet(
            onDismissRequest = { showRescheduleSheet = false },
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
                Text(tr("Move scheduled workout", "Mover entrenamiento del día"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    text = tr(
                        "Shift this session to another date without changing your weekly routine.",
                        "Cambia esta sesión a otro día sin modificar tu horario semanal base."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                options.forEach { (targetDate, label, dateDesc) ->
                    Surface(
                        onClick = {
                            onShiftScheduledDay(uiState.selectedDate, targetDate)
                            showRescheduleSheet = false
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(label, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(dateDesc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Icon(Icons.Filled.EventRepeat, contentDescription = null, tint = IceBlue)
                        }
                    }
                }
            }
        }
    }

    muscleMapPreviewRoutine?.let { targetRoutine ->
        val (states, breakdown) = remember(targetRoutine, uiState.exerciseMap) {
            buildRoutineMuscleData(listOf(targetRoutine), uiState.exerciseMap)
        }
        SessionMuscleMapSheet(
            title = targetRoutine.name,
            muscleStates = states,
            breakdown = breakdown,
            isLiveSession = false,
            onDismiss = { muscleMapPreviewRoutine = null }
        )
    }

    if (showFreezePolicyDialog) {
        AlertDialog(
            onDismissRequest = { showFreezePolicyDialog = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextSecondary,
            title = { Text(tr("Streak Freeze Policy", "Política de congelación")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr(
                            "Freeze shields protect your week streak when you miss a week.",
                            "Las congelaciones protegen tu racha semanal si faltas una semana."
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    SegmentedPillToggle(
                        options = listOf(
                            tr("None", "Sin"),
                            tr("Gentle", "Suave"),
                            tr("Generous", "Generosa")
                        ),
                        selectedIndex = when (uiState.settings.freezePolicy) {
                            FreezePolicy.NONE -> 0
                            FreezePolicy.GENTLE -> 1
                            FreezePolicy.GENEROUS -> 2
                        },
                        onSelect = { idx ->
                            onSetFreezePolicy(
                                when (idx) {
                                    0 -> FreezePolicy.NONE
                                    1 -> FreezePolicy.GENTLE
                                    else -> FreezePolicy.GENEROUS
                                }
                            )
                        }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showFreezePolicyDialog = false }) {
                    Text(tr("Done", "Listo"), color = accent)
                }
            }
        )
    }
}

@Composable
private fun MiniMonthCalendarGrid(
    selectedDate: LocalDate,
    today: LocalDate,
    workoutDates: Set<String>,
    checkinDates: Set<String>,
    freezeWeeks: Set<LocalDate>,
    weekStart: Int,
    onSelectDate: (LocalDate) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val locale = LocalAppLocale.current
    val ym = remember(selectedDate) { YearMonth.from(selectedDate) }
    val firstOfMonth = ym.atDay(1)
    val startOffset = if (weekStart == 7) firstOfMonth.dayOfWeek.value % 7 else firstOfMonth.dayOfWeek.value - 1
    val totalDays = ym.lengthOfMonth()
    val cells = startOffset + totalDays
    val rows = (cells + 6) / 7

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", locale)).replaceFirstChar { it.uppercase() },
            style = MaterialTheme.typography.labelLarge,
            color = TextPrimary,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        for (r in 0 until rows) {
            val rowFirstDate = firstOfMonth.plusDays((r * 7 - startOffset).toLong())
            val rowWeekKey = StreakAndStatsCalculator.weekKeyOf(rowFirstDate, weekStart)
            val isFrostRow = rowWeekKey in freezeWeeks
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (isFrostRow) IceBlueContainer.copy(alpha = 0.45f) else Color.Transparent),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                for (c in 0 until 7) {
                    val dayNum = r * 7 + c - startOffset + 1
                    if (dayNum in 1..totalDays) {
                        val date = ym.atDay(dayNum)
                        val iso = date.toString()
                        val hasW = iso in workoutDates
                        val hasCheckin = iso in checkinDates
                        val isToday = date == today
                        val isSelected = date == selectedDate
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(
                                    when {
                                        isToday -> accent
                                        hasW -> accent.copy(alpha = 0.22f)
                                        isSelected -> SurfaceHighest
                                        else -> Color.Transparent
                                    }
                                )
                                .clickable { onSelectDate(date) },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$dayNum",
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isToday -> onAccent
                                    hasW -> accent
                                    hasCheckin -> IceBlue
                                    else -> TextSecondary
                                }
                            )
                        }
                    } else {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private fun findNextScheduledRoutine(uiState: HomeUiState, locale: java.util.Locale, isEs: Boolean): String? {
    for (offset in 1L..7L) {
        val candidate = uiState.selectedDate.plusDays(offset)
        val ids = uiState.settings.scheduleOverrides[candidate.toString()]
            ?: (uiState.schedule[candidate.dayOfWeek.value] ?: emptyList())
        val r = ids.firstOrNull()?.let { id -> uiState.routines.firstOrNull { it.id == id } }
        if (r != null) {
            val dayName = candidate.dayOfWeek.getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase() }
            return if (isEs) "Siguiente: ${r.name} el $dayName" else "Next up: ${r.name} on $dayName"
        }
    }
    return null
}
