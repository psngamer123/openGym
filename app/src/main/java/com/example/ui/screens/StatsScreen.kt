package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Straighten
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BodyMeasurementEntry
import com.example.data.model.DEFAULT_STATS_MODULES
import com.example.data.model.ProgressPhotoAngle
import com.example.data.model.SetType
import com.example.data.model.WorkoutLog
import com.example.domain.ExerciseLocalization
import com.example.domain.MuscleFatigueEngine
import com.example.domain.MuscleRecoveryState
import com.example.domain.PlateCalculator
import com.example.domain.ProgressionEngine
import com.example.domain.StreakAndStatsCalculator
import com.example.domain.StrengthStandardsEngine
import com.example.domain.StrengthTier
import com.example.domain.UnitFormatter
import com.example.domain.WorkoutToolsEngine
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MuscleBalanceMapCard
import com.example.ui.components.MuscleFatigueMapCard
import com.example.ui.components.MuscleFatigueStatusCard
import com.example.ui.components.MuscleStrengthMapCard
import com.example.ui.components.MuscleStrengthRowCard
import com.example.ui.components.OpenGymCard
import com.example.ui.components.ProgressPhotosSection
import com.example.ui.components.ProgressPillBar
import com.example.ui.components.ReorderableModuleList
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.components.TagBadge
import com.example.ui.components.WorkoutHistoryEditorSheet
import com.example.ui.components.WorkoutShareCardRenderer
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import com.example.ui.viewmodel.HomeUiState
import java.time.LocalDate
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    uiState: HomeUiState,
    onLogBodyWeight: (String, Double, String) -> Unit,
    onDeleteBodyWeight: (String) -> Unit,
    onSaveBodyMeasurement: (BodyMeasurementEntry) -> Unit,
    onDeleteBodyMeasurement: (String) -> Unit,
    onSetGoalWeight: (Double?) -> Unit = {},
    onSaveProgressPhoto: (String, ProgressPhotoAngle, String, Double?, String) -> Unit = { _, _, _, _, _ -> },
    onDeleteProgressPhoto: (String) -> Unit = {},
    onDeleteWorkoutLog: (String) -> Unit,
    onUpdateWorkoutLog: (WorkoutLog) -> Unit = {},
    onRepeatWorkoutLog: (WorkoutLog) -> Unit,
    onMoveStatsModule: (String, Int) -> Unit,
    onReorderStatsModule: (Int, Int) -> Unit = { _, _ -> },
    onToggleStatsModuleVisibility: (String) -> Unit,
    onResetStatsModules: () -> Unit,
    onQuickLogPastWorkout: (String, String, String) -> Boolean,
    onOpenAiAnalyst: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val activeGym = uiState.settings.activeGym

    var selectedTab by remember { mutableIntStateOf(0) } // 0 Overview, 1 Body, 2 Lifts, 3 Effort
    var selectedMeasurementMetric by remember { mutableIntStateOf(0) }
    var showWeighInDialog by remember { mutableStateOf(false) }
    var showGoalWeightDialog by remember { mutableStateOf(false) }
    var showMeasurementDialog by remember { mutableStateOf(false) }
    var showWrappedSheet by remember { mutableStateOf(false) }
    var showOneRmCalc by remember { mutableStateOf(false) }
    var showCustomizeStatsSheet by remember { mutableStateOf(false) }
    var showQuickLogSheet by remember { mutableStateOf(false) }
    var selectedFatigueFilter by remember { mutableStateOf<MuscleRecoveryState?>(null) }
    var selectedFatigueBodyPart by remember { mutableStateOf<String?>(null) }
    var selectedMuscleMapMode by remember { mutableIntStateOf(1) } // 0 Balance, 1 Fatigue, 2 Strength
    val muscleStrengthSummaries = remember(uiState.workouts) {
        MuscleFatigueEngine.computeMuscleStrength(uiState.workouts)
    }
    var calcInitialWeightKg by remember { mutableStateOf(60.0) }
    var calcInitialReps by remember { mutableIntStateOf(5) }
    var calcLiftTitle by remember(isEs) { mutableStateOf(if (isEs) "Levantamiento con barra" else "Barbell Lift") }
    var selectedWorkoutDetail by remember { mutableStateOf<WorkoutLog?>(null) }
    var editingWorkoutLog by remember { mutableStateOf<WorkoutLog?>(null) }

    val totalVolumeKg = remember(uiState.workouts) { uiState.workouts.sumOf { it.totalVolumeKg } }
    val totalSets = remember(uiState.workouts) { uiState.workouts.sumOf { it.totalSets } }
    val totalDurationSec = remember(uiState.workouts) { uiState.workouts.sumOf { it.durationSec } }
    val monthPrefix = uiState.today.toString().substring(0, 7)
    val monthWorkoutsCount = remember(uiState.workouts, monthPrefix) {
        uiState.workouts.count { it.dateIso.startsWith(monthPrefix) }
    }

    val weight30dDeltaKg = remember(uiState.bodyWeights, uiState.today) {
        if (uiState.bodyWeights.size < 2) null
        else {
            val latest = uiState.bodyWeights.first().weightKg
            val cutoff = uiState.today.minusDays(30).toString()
            val baseline = uiState.bodyWeights.lastOrNull { it.dateIso >= cutoff } ?: uiState.bodyWeights.last()
            latest - baseline.weightKg
        }
    }

    val liftRecords = remember(uiState.workouts, uiState.exerciseMap) {
        val map = mutableMapOf<String, Pair<Double, Double>>()
        for (w in uiState.workouts) {
            for (e in w.entries) {
                for (s in e.sets) {
                    if (!s.done || s.isWarmup) continue
                    val e1rm = ProgressionEngine.estimateE1rm(s.weightKg, s.reps)
                    val cur = map[e.exerciseId] ?: (0.0 to 0.0)
                    map[e.exerciseId] = maxOf(cur.first, s.weightKg) to maxOf(cur.second, e1rm)
                }
            }
        }
        map.entries.mapNotNull { (id, pair) ->
            val ex = uiState.exerciseMap[id] ?: return@mapNotNull null
            Triple(ex, pair.first, pair.second)
        }.sortedByDescending { it.third }
    }

    val orderedStatsModules = remember(
        uiState.settings.statsModulesOrder,
        uiState.settings.hiddenStatsModules,
        uiState.settings.moduleMotivation
    ) {
        (uiState.settings.statsModulesOrder + DEFAULT_STATS_MODULES).distinct()
            .filter { id ->
                if (id in uiState.settings.hiddenStatsModules) return@filter false
                if (!uiState.settings.moduleMotivation && (id == "streak" || id == "wrapped")) return@filter false
                true
            }
    }

    val availableTabIds = remember(uiState.settings.moduleBody) {
        if (uiState.settings.moduleBody) listOf(0, 1, 2, 3) else listOf(0, 2, 3)
    }
    val effectiveTab = if (selectedTab in availableTabIds) selectedTab else 0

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
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(tr("Stats", "Estadísticas"), style = MaterialTheme.typography.displaySmall, color = TextPrimary)
                        Text(tr("Progress & history", "Progreso e historial"), style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            onClick = { showQuickLogSheet = true },
                            shape = CircleShape,
                            color = SurfaceCard,
                            modifier = Modifier
                                .size(42.dp)
                                .border(1.dp, BorderSubtle, CircleShape)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.EditNote, contentDescription = tr("Quick log", "Registro rápido"), tint = accent, modifier = Modifier.size(20.dp))
                            }
                        }
                        Surface(
                            onClick = {
                                calcLiftTitle = if (isEs) "1RM y Calentamiento" else "1RM & Warm-up"
                                showOneRmCalc = true
                            },
                            shape = CircleShape,
                            color = SurfaceCard,
                            modifier = Modifier
                                .size(42.dp)
                                .border(1.dp, BorderSubtle, CircleShape)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Calculate, contentDescription = tr("1RM Calculator", "Calculadora 1RM"), tint = AmberAccent, modifier = Modifier.size(20.dp))
                            }
                        }
                        if (uiState.settings.moduleBody) {
                            Surface(
                                onClick = { showMeasurementDialog = true },
                                shape = CircleShape,
                                color = SurfaceCard,
                                modifier = Modifier
                                    .size(42.dp)
                                    .border(1.dp, BorderSubtle, CircleShape)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.Straighten, contentDescription = tr("Log measurements", "Registrar medidas"), tint = TextPrimary, modifier = Modifier.size(20.dp))
                                }
                            }
                            Surface(
                                onClick = { showWeighInDialog = true },
                                shape = CircleShape,
                                color = SurfaceCard,
                                modifier = Modifier
                                    .size(42.dp)
                                    .border(1.dp, BorderSubtle, CircleShape)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Filled.MonitorWeight, contentDescription = tr("Log weigh-in", "Registrar peso"), tint = accent, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val tabOptions = availableTabIds.map { tabId ->
                        when (tabId) {
                            0 -> tr("Overview", "Resumen")
                            1 -> tr("Body", "Cuerpo")
                            2 -> tr("Lifts", "Marcas")
                            else -> tr("Effort", "Músculos")
                        }
                    }
                    SegmentedPillToggle(
                        options = tabOptions,
                        selectedIndex = availableTabIds.indexOf(effectiveTab).coerceAtLeast(0),
                        onSelect = { idx -> selectedTab = availableTabIds.getOrElse(idx) { 0 } },
                        modifier = Modifier.weight(1f)
                    )
                    if (effectiveTab == 0) {
                        Surface(
                            onClick = { showCustomizeStatsSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceCard,
                            modifier = Modifier.border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        ) {
                            Box(modifier = Modifier.padding(10.dp), contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Filled.Tune,
                                    contentDescription = tr("Customize", "Personalizar"),
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            when (effectiveTab) {
                0 -> {
                    if (uiState.settings.moduleAiCoach) {
                        item(key = "stats_ai_analyst_card") {
                            Surface(
                                onClick = onOpenAiAnalyst,
                                shape = RoundedCornerShape(18.dp),
                                color = accentContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                    .testTag("stats_ai_analyst_card")
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = onAccent)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr("AI Progress Analyst", "Analista de progreso IA"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = accent
                                        )
                                        Text(
                                            text = tr(
                                                "Review volume balance, plateaus & next-week recommendations",
                                                "Analiza volumen, estancamientos y consejos para la próxima semana"
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextPrimary
                                        )
                                    }
                                    TagBadge(tr("Analyze", "Analizar"), containerColor = accent, contentColor = onAccent)
                                }
                            }
                        }
                    }
                    orderedStatsModules.forEach { moduleId ->
                        when (moduleId) {
                            "summary" -> {
                                item(key = "stats_summary") {
                                    OpenGymCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(modifier = Modifier.fillMaxWidth()) {
                                                StatCell(tr("Workouts", "Entrenos"), "${uiState.workouts.size}", Modifier.weight(1f))
                                                StatCell(tr("This month", "Este mes"), "$monthWorkoutsCount", Modifier.weight(1f))
                                                val deltaText = weight30dDeltaKg?.let { d ->
                                                    val sign = if (d >= 0) "+" else "−"
                                                    "$sign${UnitFormatter.formatWeight(kotlin.math.abs(d), uiState.settings.unit)}"
                                                } ?: "—"
                                                StatCell(
                                                    label = tr("Weight 30d", "Peso 30d"),
                                                    value = deltaText,
                                                    valueColor = if (weight30dDeltaKg != null) accent else TextPrimary,
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            Spacer(Modifier.height(14.dp))
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(1.dp)
                                                    .background(BorderSubtle)
                                            )
                                            Spacer(Modifier.height(14.dp))
                                            Text(tr("Lifted in total", "Total levantado"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            Text(
                                                text = UnitFormatter.formatVolume(totalVolumeKg, uiState.settings.unit),
                                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFamily),
                                                color = TextPrimary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = "${uiState.workouts.size} ${tr("workouts", "entrenos")} · $totalSets ${tr("sets", "series")} · ${UnitFormatter.formatDurationSummary(totalDurationSec)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = StreakAndStatsCalculator.funWeightComparison(totalVolumeKg, isEs),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = accent
                                            )
                                        }
                                    }
                                }
                            }

                            "wrapped" -> {
                                if (uiState.workouts.isNotEmpty()) {
                                    item(key = "stats_wrapped") {
                                        Surface(
                                            onClick = { showWrappedSheet = true },
                                            shape = RoundedCornerShape(18.dp),
                                            color = accentContainer,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(40.dp)
                                                            .clip(RoundedCornerShape(12.dp))
                                                            .background(accent),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = onAccent)
                                                    }
                                                    Spacer(Modifier.width(12.dp))
                                                    Column {
                                                        Text(
                                                            "${uiState.today.year} ${tr("Training Wrapped", "Resumen del Año")}",
                                                            style = MaterialTheme.typography.titleMedium,
                                                            color = accent
                                                        )
                                                        Text(
                                                            tr("View your year review, top muscles & highlights", "Mira tu resumen anual, músculos y logros"),
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = TextPrimary
                                                        )
                                                    }
                                                }
                                                TagBadge(tr("Open", "Abrir"), containerColor = accent, contentColor = onAccent)
                                            }
                                        }
                                    }
                                }
                            }

                            "streak" -> {
                                item(key = "stats_streak") {
                                    val st = uiState.weekStreak
                                    OpenGymCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(tr("Week streak", "Racha de semana"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                                Text("${tr("Best", "Mejor")}: ${st.best}", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(
                                                        imageVector = Icons.Filled.LocalFireDepartment,
                                                        contentDescription = tr("Streak", "Racha"),
                                                        tint = AmberAccent,
                                                        modifier = Modifier.size(34.dp)
                                                    )
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(
                                                        text = "${st.current}",
                                                        style = MaterialTheme.typography.displaySmall,
                                                        color = TextPrimary
                                                    )
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    repeat(st.maxFreezes) { idx ->
                                                        val active = idx < st.freezes
                                                        Box(
                                                            modifier = Modifier
                                                                .size(32.dp)
                                                                .clip(RoundedCornerShape(8.dp))
                                                                .background(if (active) IceBlueContainer else SurfaceElevated),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Filled.AcUnit,
                                                                contentDescription = tr("Streak freeze", "Congelación"),
                                                                tint = if (active) IceBlue else TextMuted,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            Spacer(Modifier.height(6.dp))
                                            Text(
                                                text = tr(
                                                    "Weeks in a row with at least one workout.",
                                                    "Semanas seguidas con al menos un entrenamiento."
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                            Spacer(Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                listOf(4, 12, 26, 52, 104).forEach { target ->
                                                    val unlocked = target in st.badges
                                                    Surface(
                                                        shape = RoundedCornerShape(12.dp),
                                                        color = SurfaceElevated,
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .border(
                                                                1.dp,
                                                                if (unlocked) AmberAccent.copy(alpha = 0.5f) else BorderSubtle,
                                                                RoundedCornerShape(12.dp)
                                                            )
                                                    ) {
                                                        Column(
                                                            modifier = Modifier.padding(vertical = 10.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally
                                                        ) {
                                                            Icon(
                                                                imageVector = if (unlocked) Icons.Filled.EmojiEvents else Icons.Filled.Lock,
                                                                contentDescription = null,
                                                                tint = if (unlocked) AmberAccent else TextMuted,
                                                                modifier = Modifier.size(18.dp)
                                                            )
                                                            Spacer(Modifier.height(4.dp))
                                                            Text(
                                                                text = "$target",
                                                                style = MaterialTheme.typography.labelLarge,
                                                                color = if (unlocked) TextPrimary else TextMuted
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            Spacer(Modifier.height(14.dp))
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                                    Text(tr("Level", "Nivel"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                    Text("${st.level}", style = MaterialTheme.typography.headlineMedium, color = AmberAccent)
                                                }
                                                Spacer(Modifier.width(14.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        tr("${st.pointsToNextLevel} points to level ${st.level + 1}", "${st.pointsToNextLevel} puntos para nivel ${st.level + 1}"),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                    Spacer(Modifier.height(6.dp))
                                                    ProgressPillBar(progress = st.levelProgress, color = AmberAccent, height = 8.dp)
                                                }
                                            }

                                            st.nextBadge?.let { nextB ->
                                                Spacer(Modifier.height(12.dp))
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        tr("Next badge at $nextB weeks.", "Próxima insignia a las $nextB semanas."),
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                    Text("${st.current} / $nextB", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                                }
                                                Spacer(Modifier.height(6.dp))
                                                ProgressPillBar(
                                                    progress = st.current.toFloat() / nextB,
                                                    color = AmberAccent,
                                                    height = 8.dp
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            "heatmap" -> {
                                item(key = "stats_heatmap") {
                                    OpenGymCard {
                                        Column(modifier = Modifier.padding(16.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    tr("Activity heatmap (16 weeks)", "Mapa de actividad (16 semanas)"),
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = TextPrimary
                                                )
                                                if (uiState.settings.showFrostyWash && uiState.weekStreak.freezeUsedWeeks.isNotEmpty()) {
                                                    Icon(Icons.Filled.AcUnit, contentDescription = null, tint = IceBlue, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            ActivityHeatmapGrid(
                                                workouts = uiState.workouts,
                                                today = uiState.today,
                                                accent = accent,
                                                freezeWeeks = if (uiState.settings.showFrostyWash) uiState.weekStreak.freezeUsedWeeks else emptySet()
                                            )
                                        }
                                    }
                                }
                            }

                            "recent" -> {
                                item(key = "stats_recent_header") {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(tr("Recent workouts", "Entrenamientos recientes"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        TextButton(onClick = { showQuickLogSheet = true }) {
                                            Icon(Icons.Filled.EditNote, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text(tr("Quick log", "Registro rápido"), color = accent)
                                        }
                                    }
                                }
                                if (uiState.workouts.isEmpty()) {
                                    item(key = "stats_recent_empty") {
                                        EmptyStatePanel(
                                            icon = Icons.Filled.History,
                                            title = tr("No workouts logged yet", "Sin entrenamientos aún"),
                                            subtitle = tr(
                                                "Finish a session from Home or Start, or use Quick log to add past sessions.",
                                                "Completa una sesión desde Inicio o usa Registro rápido para anotar días pasados."
                                            )
                                        )
                                    }
                                } else {
                                    items(uiState.workouts.take(20), key = { it.id }) { log ->
                                        OpenGymCard {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { selectedWorkoutDetail = log }
                                                    .padding(14.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(40.dp)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(accentContainer),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                                }
                                                Spacer(Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(log.routineName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                                    Text(
                                                        text = "${log.dateIso} · ${log.totalSets} ${tr("sets", "series")} · ${UnitFormatter.formatDurationSummary(log.durationSec)}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                }
                                                Text(
                                                    text = UnitFormatter.formatVolume(log.totalVolumeKg, uiState.settings.unit),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = accent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { showWeighInDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Log weight", "Registrar peso"))
                            }
                            OutlinedButton(
                                onClick = { showMeasurementDialog = true },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Straighten, contentDescription = null, tint = accent)
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Measure", "Medidas"), color = TextPrimary)
                            }
                        }
                    }

                    if (uiState.bodyWeights.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Filled.MonitorWeight,
                                title = tr("No weigh-ins yet", "Sin registros de peso"),
                                subtitle = tr(
                                    "Log your weight to track 7-day moving averages against your goal.",
                                    "Registra tu peso para seguir tu media móvil de 7 días frente a tu objetivo."
                                )
                            )
                        }
                    } else {
                        item {
                            val chartEntries = remember(uiState.bodyWeights) {
                                uiState.bodyWeights.take(45).reversed()
                            }
                            val movingAvg = remember(chartEntries) {
                                MuscleFatigueEngine.computeSevenDayMovingAverage(chartEntries)
                            }
                            OpenGymCard {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(tr("Latest weight", "Último peso"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                            Text(
                                                text = UnitFormatter.formatWeight(uiState.bodyWeights.first().weightKg, uiState.settings.unit),
                                                style = MaterialTheme.typography.headlineLarge,
                                                color = accent
                                            )
                                            movingAvg.lastOrNull()?.let { (_, avgKg) ->
                                                Text(
                                                    text = "${tr("7d avg", "Media 7d")}: ${UnitFormatter.formatWeight(avgKg, uiState.settings.unit)}",
                                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                                    color = IceBlue
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = { showGoalWeightDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (uiState.settings.goalWeightKg != null) AmberContainer else SurfaceElevated,
                                            modifier = Modifier
                                                .border(
                                                    1.dp,
                                                    if (uiState.settings.goalWeightKg != null) AmberAccent.copy(alpha = 0.5f) else BorderSubtle,
                                                    RoundedCornerShape(12.dp)
                                                )
                                                .testTag("goal_weight_chip")
                                        ) {
                                            Column(
                                                horizontalAlignment = Alignment.End,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(Icons.Filled.Flag, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(14.dp))
                                                    Text(tr("Goal", "Objetivo"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                                }
                                                Text(
                                                    text = uiState.settings.goalWeightKg?.let {
                                                        UnitFormatter.formatWeight(it, uiState.settings.unit)
                                                    } ?: tr("Set goal", "Fijar meta"),
                                                    style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                    color = AmberAccent
                                                )
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        ChartLegendDot(label = tr("Daily", "Diario"), color = accent)
                                        ChartLegendDot(label = tr("7d Trend", "Tendencia 7d"), color = IceBlue)
                                        if (uiState.settings.goalWeightKg != null) {
                                            ChartLegendDot(label = tr("Goal", "Objetivo"), color = AmberAccent)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    BodyWeightChart(
                                        entries = chartEntries,
                                        movingAvgValues = movingAvg.map { it.second },
                                        goalWeightKg = uiState.settings.goalWeightKg,
                                        accentColor = accent,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(165.dp)
                                    )
                                }
                            }
                        }

                        items(uiState.bodyWeights.take(15), key = { it.dateIso }) { entry ->
                            OpenGymCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(UnitFormatter.formatWeight(entry.weightKg, uiState.settings.unit), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(entry.dateIso, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    IconButton(onClick = { onDeleteBodyWeight(entry.dateIso) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Delete weigh-in", "Eliminar peso"), tint = TextMuted)
                                    }
                                }
                            }
                        }
                    }

                    // Progress Photos Gallery + Before/After Comparison Slider
                    item(key = "progress_photos_card") {
                        ProgressPhotosSection(
                            photos = uiState.progressPhotos,
                            todayIso = uiState.today.toString(),
                            latestWeightKg = uiState.bodyWeights.firstOrNull()?.weightKg,
                            unit = uiState.settings.unit,
                            onSavePhoto = onSaveProgressPhoto,
                            onDeletePhoto = onDeleteProgressPhoto
                        )
                    }

                    if (uiState.bodyMeasurements.isNotEmpty()) {
                        item {
                            Text(tr("Measurements", "Medidas corporales"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        if (uiState.bodyMeasurements.size >= 2) {
                            item {
                                val metricDefs = listOf(
                                    Triple(tr("Waist", "Cintura"), "cm") { m: BodyMeasurementEntry -> m.waistCm },
                                    Triple(tr("Chest", "Pecho"), "cm") { m: BodyMeasurementEntry -> m.chestCm },
                                    Triple(tr("Shoulders", "Hombros"), "cm") { m: BodyMeasurementEntry -> m.shouldersCm },
                                    Triple(tr("Arms", "Brazos"), "cm") { m: BodyMeasurementEntry -> m.armsCm },
                                    Triple(tr("Forearms", "Antebrazos"), "cm") { m: BodyMeasurementEntry -> m.forearmsCm },
                                    Triple(tr("Neck", "Cuello"), "cm") { m: BodyMeasurementEntry -> m.neckCm },
                                    Triple(tr("Hips", "Cadera"), "cm") { m: BodyMeasurementEntry -> m.hipsCm },
                                    Triple(tr("Thighs", "Muslos"), "cm") { m: BodyMeasurementEntry -> m.thighsCm },
                                    Triple(tr("Calves", "Gemelos"), "cm") { m: BodyMeasurementEntry -> m.calvesCm },
                                    Triple(tr("Body fat", "% Grasa"), "%") { m: BodyMeasurementEntry -> m.bodyFatPct }
                                )
                                val activeMetric = metricDefs[selectedMeasurementMetric.coerceIn(metricDefs.indices)]
                                val points = uiState.bodyMeasurements.reversed().mapNotNull { entry ->
                                    activeMetric.third(entry)?.let { entry.dateIso to it }
                                }
                                OpenGymCard {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            metricDefs.forEachIndexed { idx, (label, _, _) ->
                                                val sel = idx == selectedMeasurementMetric
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (sel) accentContainer else SurfaceElevated)
                                                        .clickable { selectedMeasurementMetric = idx }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(label, style = MaterialTheme.typography.labelMedium, color = if (sel) accent else TextSecondary)
                                                }
                                            }
                                        }
                                        if (points.size >= 2) {
                                            val delta = points.last().second - points.first().second
                                            val sign = if (delta >= 0) "+" else "−"
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${String.format(Locale.US, "%.1f", points.last().second)} ${activeMetric.second}",
                                                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                                                    color = IceBlue
                                                )
                                                Text(
                                                    text = "$sign${String.format(Locale.US, "%.1f", kotlin.math.abs(delta))} ${activeMetric.second}",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                                    color = accent
                                                )
                                            }
                                            MeasurementTrendChart(
                                                values = points.map { it.second },
                                                lineColor = IceBlue,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(110.dp)
                                            )
                                        } else {
                                            Text(
                                                text = tr("Log at least 2 entries for this metric to draw its trend.", "Registra al menos 2 entradas de esta medida para ver su tendencia."),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        items(uiState.bodyMeasurements.take(15), key = { "m_${it.dateIso}" }) { m ->
                            val parts = listOfNotNull(
                                m.waistCm?.let { "${tr("Waist", "Cintura")} ${it}cm" },
                                m.chestCm?.let { "${tr("Chest", "Pecho")} ${it}cm" },
                                m.shouldersCm?.let { "${tr("Shoulders", "Hombros")} ${it}cm" },
                                m.armsCm?.let { "${tr("Arms", "Brazos")} ${it}cm" },
                                m.forearmsCm?.let { "${tr("Forearms", "Antebrazos")} ${it}cm" },
                                m.neckCm?.let { "${tr("Neck", "Cuello")} ${it}cm" },
                                m.hipsCm?.let { "${tr("Hips", "Cadera")} ${it}cm" },
                                m.thighsCm?.let { "${tr("Thighs", "Muslos")} ${it}cm" },
                                m.calvesCm?.let { "${tr("Calves", "Gemelos")} ${it}cm" },
                                m.bodyFatPct?.let { "${tr("BF", "Grasa")} ${it}%" }
                            )
                            OpenGymCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(m.dateIso, style = MaterialTheme.typography.labelLarge, color = accent)
                                        Text(
                                            text = if (parts.isEmpty()) tr("Logged entry", "Registro") else parts.joinToString(" · "),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = TextPrimary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteBodyMeasurement(m.dateIso) }) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Delete measurement", "Eliminar medida"), tint = TextMuted)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        OutlinedButton(
                            onClick = {
                                calcLiftTitle = if (isEs) "Calculadora 1RM y Calentamiento" else "1RM & Warm-up Calculator"
                                showOneRmCalc = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Calculate, contentDescription = null, tint = accent)
                            Spacer(Modifier.width(8.dp))
                            Text(tr("Open 1RM & Warm-up Ramp Calculator", "Abrir calculadora 1RM y calentamiento"), color = TextPrimary)
                        }
                    }

                    // openGym Strength Levels & Structural Balance Card
                    item(key = "strength_levels_card") {
                        val refBw = uiState.bodyWeights.firstOrNull()?.weightKg
                            ?: uiState.settings.profileWeightKg
                            ?: 75.0
                        val strengthProfile = remember(uiState.workouts, uiState.exerciseMap, refBw) {
                            StrengthStandardsEngine.evaluate(uiState.workouts, uiState.exerciseMap, refBw)
                        }
                        OpenGymCard(accentGlow = accent) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr("Strength levels", "Niveles de fuerza"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "${tr("Based on", "Basado en")} ${UnitFormatter.formatWeight(strengthProfile.bodyWeightKg, uiState.settings.unit)} ${tr("body weight", "peso corporal")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    TagBadge(
                                        text = strengthProfile.overallTier.label(isEs),
                                        containerColor = if (strengthProfile.overallTier == StrengthTier.UNRATED) SurfaceElevated else accentContainer,
                                        contentColor = if (strengthProfile.overallTier == StrengthTier.UNRATED) TextSecondary else accent
                                    )
                                }

                                strengthProfile.lifts.forEach { lift ->
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isEs) lift.nameEs else lift.nameEn,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = TextPrimary
                                            )
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (lift.bestE1rmKg > 0.0) {
                                                    Text(
                                                        text = String.format(Locale.US, "%.2fx %s", lift.bwRatio, tr("BW", "PC")),
                                                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                                        color = accent
                                                    )
                                                }
                                                Text(
                                                    text = lift.tier.label(isEs),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (lift.tier == StrengthTier.UNRATED) TextMuted else AmberAccent
                                                )
                                            }
                                        }
                                        ProgressPillBar(
                                            progress = if (lift.tier == StrengthTier.UNRATED) 0f else (lift.tier.rankIndex / 5f).coerceIn(0.12f, 1f),
                                            color = if (lift.tier == StrengthTier.ELITE) AmberAccent else accent,
                                            height = 6.dp
                                        )
                                    }
                                }

                                if (strengthProfile.balances.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = tr("Structural balance", "Balance estructural"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary
                                        )
                                        strengthProfile.balances.forEach { bal ->
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = SurfaceElevated,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .border(
                                                        1.dp,
                                                        if (bal.isBalanced) accent.copy(alpha = 0.35f) else AmberAccent.copy(alpha = 0.45f),
                                                        RoundedCornerShape(12.dp)
                                                    )
                                            ) {
                                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(
                                                            text = if (isEs) bal.titleEs else bal.titleEn,
                                                            style = MaterialTheme.typography.labelLarge,
                                                            color = TextPrimary
                                                        )
                                                        Text(
                                                            text = bal.ratioLabel,
                                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                                            color = if (bal.isBalanced) accent else AmberAccent
                                                        )
                                                    }
                                                    Text(
                                                        text = if (isEs) bal.adviceEs else bal.adviceEn,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = TextSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (liftRecords.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Filled.EmojiEvents,
                                title = tr("No lift records yet", "Sin marcas todavía"),
                                subtitle = tr(
                                    "Estimated 1RMs (Epley) and % bodyweight ratios appear automatically after your first logged sets.",
                                    "Tus 1RM estimados (Epley) y porcentaje respecto a tu peso corporal aparecerán aquí."
                                )
                            )
                        }
                    } else {
                        val latestBw = uiState.bodyWeights.firstOrNull()?.weightKg
                        items(liftRecords, key = { it.first.id }) { (ex, bestW, e1rm) ->
                            OpenGymCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            calcLiftTitle = ExerciseLocalization.exerciseName(ex, isEs)
                                            calcInitialWeightKg = bestW.coerceAtLeast(20.0)
                                            calcInitialReps = 5
                                            showOneRmCalc = true
                                        }
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(ExerciseLocalization.exerciseName(ex, isEs), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(
                                            text = "${tr("Heaviest", "Máximo")} ${UnitFormatter.formatWeight(bestW, uiState.settings.unit)} · ${tr("Tap for % & warm-up", "Toca para % y calentamiento")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "e1RM ${UnitFormatter.formatWeight(e1rm, uiState.settings.unit)}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = accent
                                        )
                                        if (latestBw != null && latestBw > 0.0) {
                                            val pct = ((e1rm / latestBw) * 100.0).roundToInt()
                                            Text("$pct% ${tr("BW", "PC")}", style = MaterialTheme.typography.bodySmall, color = AmberAccent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item(key = "muscle_map_mode_switcher") {
                        SegmentedPillToggle(
                            options = listOf(
                                tr("Balance", "Balance"),
                                tr("Fatigue", "Fatiga"),
                                tr("Strength", "Fuerza")
                            ),
                            selectedIndex = selectedMuscleMapMode,
                            onSelect = { idx -> selectedMuscleMapMode = idx },
                            modifier = Modifier.testTag("muscle_map_mode_toggle")
                        )
                    }

                    when (selectedMuscleMapMode) {
                        0 -> {
                            item(key = "muscle_balance_map") {
                                MuscleBalanceMapCard(
                                    statuses = uiState.muscleFatigueStatuses,
                                    hasAnyWorkouts = uiState.workouts.isNotEmpty(),
                                    selectedBodyPart = selectedFatigueBodyPart,
                                    onSelectBodyPart = { selectedFatigueBodyPart = it }
                                )
                            }
                            val balanceList = uiState.muscleFatigueStatuses
                                .filter { st ->
                                    selectedFatigueBodyPart == null || st.bodyPart.equals(selectedFatigueBodyPart, ignoreCase = true)
                                }
                                .sortedByDescending { it.sets7d }
                            if (uiState.workouts.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Filled.FitnessCenter,
                                        title = tr("No muscle volume yet", "Sin volumen muscular"),
                                        subtitle = tr(
                                            "Log a workout to see weekly Push / Pull / Legs balance and MEV/MAV landmarks.",
                                            "Registra un entreno para ver tu balance semanal Empuje / Tirón / Pierna y metas MEV/MAV."
                                        )
                                    )
                                }
                            } else {
                                items(balanceList, key = { "balance_${it.muscleKey}" }) { st ->
                                    MuscleFatigueStatusCard(status = st)
                                }
                            }
                        }

                        1 -> {
                            item(key = "muscle_fatigue_map") {
                                MuscleFatigueMapCard(
                                    statuses = uiState.muscleFatigueStatuses,
                                    hasAnyWorkouts = uiState.workouts.isNotEmpty(),
                                    selectedFilterState = selectedFatigueFilter,
                                    selectedBodyPart = selectedFatigueBodyPart,
                                    onSelectFilterState = { selectedFatigueFilter = it },
                                    onSelectBodyPart = { selectedFatigueBodyPart = it }
                                )
                            }

                            val filteredStatuses = uiState.muscleFatigueStatuses.filter { st ->
                                (selectedFatigueFilter == null || st.state == selectedFatigueFilter) &&
                                    (selectedFatigueBodyPart == null || st.bodyPart.equals(selectedFatigueBodyPart, ignoreCase = true))
                            }

                            if (uiState.workouts.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Filled.FitnessCenter,
                                        title = tr("No muscle data yet", "Sin datos musculares"),
                                        subtitle = tr(
                                            "Log a workout to see 3-state recovery (fatigued, ready, detrained) and weekly MEV/MAV set landmarks.",
                                            "Registra un entreno para ver la recuperación en 3 estados (fatigado, listo, sin entrenar) y tus series MEV/MAV."
                                        )
                                    )
                                }
                            } else if (filteredStatuses.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Filled.FitnessCenter,
                                        title = tr("No muscles match this filter", "Sin músculos en este filtro"),
                                        subtitle = tr(
                                            "Tap the active state pill or body region to view all muscles.",
                                            "Toca el filtro activo para volver a ver todos los músculos."
                                        )
                                    )
                                }
                            } else {
                                items(filteredStatuses, key = { "fatigue_${it.muscleKey}" }) { st ->
                                    MuscleFatigueStatusCard(status = st)
                                }
                            }
                        }

                        else -> {
                            item(key = "muscle_strength_map") {
                                MuscleStrengthMapCard(
                                    strengths = muscleStrengthSummaries,
                                    selectedBodyPart = selectedFatigueBodyPart,
                                    onSelectBodyPart = { selectedFatigueBodyPart = it }
                                )
                            }
                            val filteredStrengths = muscleStrengthSummaries.filter { s ->
                                selectedFatigueBodyPart == null || s.bodyPart.equals(selectedFatigueBodyPart, ignoreCase = true)
                            }
                            if (uiState.workouts.isEmpty()) {
                                item {
                                    EmptyStatePanel(
                                        icon = Icons.Filled.FitnessCenter,
                                        title = tr("No strength records yet", "Sin marcas de fuerza"),
                                        subtitle = tr(
                                            "Log weighted sets to see best e1RM strength tiers across every muscle group.",
                                            "Registra series con peso para ver tu 1RM estimado por cada grupo muscular."
                                        )
                                    )
                                }
                            } else {
                                items(filteredStrengths, key = { "strength_${it.muscleKey}" }) { s ->
                                    MuscleStrengthRowCard(summary = s, unit = uiState.settings.unit)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(92.dp)) }
        }
    }

    // Customize Stats Modules Sheet
    if (showCustomizeStatsSheet) {
        val allOrder = remember(uiState.settings.statsModulesOrder) {
            (uiState.settings.statsModulesOrder + DEFAULT_STATS_MODULES).distinct()
        }
        ModalBottomSheet(
            onDismissRequest = { showCustomizeStatsSheet = false },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Customize Stats", "Personalizar Estadísticas"), style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    TextButton(onClick = onResetStatsModules) {
                        Text(tr("Reset", "Restablecer"), color = accent)
                    }
                }
                Text(
                    tr("Drag handles to reorder or hide Overview cards.", "Arrastra los tiradores para reordenar u ocultar tarjetas."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                ReorderableModuleList(
                    items = allOrder,
                    hiddenIds = uiState.settings.hiddenStatsModules,
                    labelFor = { modId -> statsModuleLabel(modId, isEs) },
                    onMoveDelta = onMoveStatsModule,
                    onReorder = onReorderStatsModule,
                    onToggleVisibility = onToggleStatsModuleVisibility
                )
            }
        }
    }

    if (showQuickLogSheet) {
        QuickLogModalSheet(
            selectedDateIso = uiState.today.toString(),
            onDismiss = { showQuickLogSheet = false },
            onSave = { notes, name ->
                val ok = onQuickLogPastWorkout(notes, uiState.today.toString(), name)
                if (ok) showQuickLogSheet = false
                ok
            }
        )
    }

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
            title = { Text("${tr("Log body weight", "Registrar peso corporal")} (${uiState.settings.unit.label})", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    label = { Text(tr("Weight for today", "Peso de hoy")) },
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

    if (showGoalWeightDialog) {
        var goalText by remember(uiState.settings.goalWeightKg, uiState.settings.unit) {
            mutableStateOf(
                uiState.settings.goalWeightKg?.let {
                    UnitFormatter.formatWeightNumber(it, uiState.settings.unit)
                } ?: ""
            )
        }
        AlertDialog(
            onDismissRequest = { showGoalWeightDialog = false },
            containerColor = SurfaceCard,
            title = { Text("${tr("Goal weight", "Peso objetivo")} (${uiState.settings.unit.label})", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = goalText,
                    onValueChange = { goalText = it },
                    label = { Text(tr("Target weight", "Peso meta")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSetGoalWeight(goalText.toDoubleOrNull())
                        showGoalWeightDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                Row {
                    if (uiState.settings.goalWeightKg != null) {
                        TextButton(onClick = {
                            onSetGoalWeight(null)
                            showGoalWeightDialog = false
                        }) {
                            Text(tr("Clear", "Quitar"), color = RoseRed)
                        }
                    }
                    TextButton(onClick = { showGoalWeightDialog = false }) {
                        Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                    }
                }
            }
        )
    }

    if (showMeasurementDialog) {
        var waist by remember { mutableStateOf("") }
        var chest by remember { mutableStateOf("") }
        var shoulders by remember { mutableStateOf("") }
        var arms by remember { mutableStateOf("") }
        var forearms by remember { mutableStateOf("") }
        var neck by remember { mutableStateOf("") }
        var hips by remember { mutableStateOf("") }
        var thighs by remember { mutableStateOf("") }
        var calves by remember { mutableStateOf("") }
        var bf by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showMeasurementDialog = false },
            containerColor = SurfaceCard,
            title = { Text(tr("Body measurements", "Medidas corporales"), color = TextPrimary) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = waist, onValueChange = { waist = it }, label = { Text(tr("Waist (cm)", "Cintura")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = chest, onValueChange = { chest = it }, label = { Text(tr("Chest (cm)", "Pecho")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = shoulders, onValueChange = { shoulders = it }, label = { Text(tr("Shoulders", "Hombros")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = neck, onValueChange = { neck = it }, label = { Text(tr("Neck (cm)", "Cuello")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = arms, onValueChange = { arms = it }, label = { Text(tr("Arms (cm)", "Brazos")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = forearms, onValueChange = { forearms = it }, label = { Text(tr("Forearms", "Antebrazos")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = hips, onValueChange = { hips = it }, label = { Text(tr("Hips (cm)", "Cadera")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = thighs, onValueChange = { thighs = it }, label = { Text(tr("Thighs (cm)", "Muslos")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = calves, onValueChange = { calves = it }, label = { Text(tr("Calves (cm)", "Gemelos")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = bf, onValueChange = { bf = it }, label = { Text(tr("Body fat %", "% Grasa")) }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveBodyMeasurement(
                            BodyMeasurementEntry(
                                dateIso = uiState.today.toString(),
                                waistCm = waist.toDoubleOrNull(),
                                chestCm = chest.toDoubleOrNull(),
                                armsCm = arms.toDoubleOrNull(),
                                thighsCm = thighs.toDoubleOrNull(),
                                neckCm = neck.toDoubleOrNull(),
                                shouldersCm = shoulders.toDoubleOrNull(),
                                forearmsCm = forearms.toDoubleOrNull(),
                                hipsCm = hips.toDoubleOrNull(),
                                calvesCm = calves.toDoubleOrNull(),
                                bodyFatPct = bf.toDoubleOrNull()
                            )
                        )
                        showMeasurementDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showMeasurementDialog = false }) { Text(tr("Cancel", "Cancelar"), color = TextSecondary) }
            }
        )
    }

    selectedWorkoutDetail?.let { log ->
        ModalBottomSheet(
            onDismissRequest = { selectedWorkoutDetail = null },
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
                            Text(log.routineName, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            Text(
                                "${log.dateIso} · ${UnitFormatter.formatVolume(log.totalVolumeKg, uiState.settings.unit)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = accent
                            )
                        }
                        IconButton(onClick = {
                            onDeleteWorkoutLog(log.id)
                            selectedWorkoutDetail = null
                        }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Delete workout", "Eliminar entrenamiento"), tint = RoseRed)
                        }
                    }
                    if (log.notes.isNotBlank()) {
                        Spacer(Modifier.height(6.dp))
                        Text(log.notes, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                selectedWorkoutDetail = null
                                onRepeatWorkoutLog(log)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1.1f)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Repeat", "Repetir"), maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                editingWorkoutLog = log
                                selectedWorkoutDetail = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_past_workout_button")
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Edit", "Editar"), color = TextPrimary, maxLines = 1)
                        }
                        Surface(
                            onClick = {
                                WorkoutShareCardRenderer.shareWorkoutImageCard(
                                    context = context,
                                    workout = log,
                                    unit = uiState.settings.unit,
                                    accentArgb = accent.toArgb(),
                                    weekStreak = uiState.weekStreak,
                                    showMotivation = uiState.settings.moduleMotivation,
                                    isEs = isEs
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .size(44.dp)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Image, contentDescription = tr("Share PNG card", "Compartir tarjeta PNG"), tint = accent, modifier = Modifier.size(19.dp))
                            }
                        }
                        Surface(
                            onClick = {
                                val summary = WorkoutToolsEngine.formatShareableSummary(log, uiState.settings.unit, isEs)
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, log.routineName)
                                    putExtra(Intent.EXTRA_TEXT, summary)
                                }
                                context.startActivity(
                                    Intent.createChooser(shareIntent, if (isEs) "Compartir resumen" else "Share summary")
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .size(44.dp)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Share, contentDescription = tr("Share text", "Compartir texto"), tint = TextPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
                items(log.entries) { entry ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    ExerciseLocalization.exerciseNameByIdOrRaw(entry.exerciseId, entry.exerciseName, isEs),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                entry.supersetGroup?.let { grp ->
                                    TagBadge("SS $grp", containerColor = IceBlueContainer, contentColor = IceBlue)
                                }
                            }
                            if (entry.note.isNotBlank()) {
                                Text(entry.note, style = MaterialTheme.typography.bodySmall, color = AmberAccent)
                            }
                            Spacer(Modifier.height(4.dp))
                            entry.sets.forEachIndexed { i, s ->
                                val badge = when {
                                    s.isWarmup || s.setType == SetType.WARMUP -> if (isEs) "[C] " else "[W] "
                                    s.setType != SetType.WORKING -> "[${s.setType.badge(isEs)}] "
                                    else -> ""
                                }
                                val detail = when (entry.mode) {
                                    "time" -> "${s.sec}s"
                                    "cardio" -> {
                                        val mins = (s.sec / 60).coerceAtLeast(1)
                                        val spd = if (s.speedKmh > 0.0) " · ${String.format(Locale.US, "%.1f", s.speedKmh)} km/h" else ""
                                        val dst = if (s.distanceKm > 0.0) " (${String.format(Locale.US, "%.2f", s.distanceKm)} km)" else ""
                                        "${mins}m$spd$dst"
                                    }
                                    else -> "${UnitFormatter.formatWeight(s.weightKg, uiState.settings.unit)} × ${s.reps}"
                                }
                                Text("${tr("Set", "Serie")} ${i + 1}: $badge$detail", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }
            }
        }
    }

    editingWorkoutLog?.let { targetLog ->
        WorkoutHistoryEditorSheet(
            workout = targetLog,
            unit = uiState.settings.unit,
            effortScale = uiState.settings.effortScale,
            allExercises = uiState.exercises,
            onDismiss = { editingWorkoutLog = null },
            onSave = { updated ->
                onUpdateWorkoutLog(updated)
                editingWorkoutLog = null
            }
        )
    }

    if (showOneRmCalc) {
        var weightText by remember(calcInitialWeightKg, uiState.settings.unit) {
            mutableStateOf(UnitFormatter.formatWeightNumber(calcInitialWeightKg, uiState.settings.unit))
        }
        var repsText by remember(calcInitialReps) { mutableStateOf(calcInitialReps.toString()) }
        val inputWKg = UnitFormatter.fromDisplayWeight(weightText.toDoubleOrNull() ?: 0.0, uiState.settings.unit)
        val inputReps = (repsText.toIntOrNull() ?: 1).coerceIn(1, 30)
        val e1rmKg = ProgressionEngine.estimateE1rm(inputWKg, inputReps)

        ModalBottomSheet(
            onDismissRequest = { showOneRmCalc = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(calcLiftTitle, style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    Text(
                        tr("Estimate 1RM, training percentages & barbell warm-up ramp", "Estima tu 1RM, porcentajes y rampa de calentamiento"),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("${tr("Weight", "Peso")} (${uiState.settings.unit.label})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = repsText,
                            onValueChange = { repsText = it },
                            label = { Text(tr("Reps", "Reps")) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = accentContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(tr("Estimated 1RM (Epley)", "1RM Estimado (Epley)"), style = MaterialTheme.typography.labelMedium, color = accent)
                            Text(
                                text = UnitFormatter.formatWeight(e1rmKg, uiState.settings.unit),
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = TextPrimary
                            )
                        }
                    }
                }
                item {
                    Text("${tr("Warm-up Ramp", "Calentamiento")} (${activeGym.name})", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                }
                items(
                    listOf(
                        Triple(0.50, 5, if (isEs) "Preparación ligera" else "Light prep"),
                        Triple(0.65, 4, if (isEs) "Activar técnica" else "Groove pattern"),
                        Triple(0.75, 3, if (isEs) "Aproximación" else "Primer"),
                        Triple(0.85, 2, if (isEs) "Potenciación" else "Potentiation"),
                        Triple(0.92, 1, if (isEs) "Última aproximación" else "Top single")
                    )
                ) { (pct, reps, note) ->
                    val rawTarget = (inputWKg * pct).coerceAtLeast(activeGym.barWeightKg)
                    val breakdown = PlateCalculator.calculate(
                        targetTotalKg = rawTarget,
                        barWeightKg = activeGym.barWeightKg,
                        ownedPlatesKg = activeGym.ownedPlatesKg
                    )
                    val platesTxt = if (breakdown.isBarOnly) tr("Bar only", "Solo barra")
                    else breakdown.platesPerSideKg.joinToString("+") { UnitFormatter.formatWeightNumber(it, uiState.settings.unit) } + tr("/side", "/lado")
                    Surface(shape = RoundedCornerShape(12.dp), color = SurfaceElevated, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("${(pct * 100).toInt()}% · $note", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                Text(platesTxt, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text(
                                "${UnitFormatter.formatWeight(breakdown.actualTotalKg, uiState.settings.unit)} × $reps",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = accent
                            )
                        }
                    }
                }
                item {
                    Text(tr("Training Percentages of e1RM", "Porcentajes de tu 1RM"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Spacer(Modifier.height(6.dp))
                    val pctRows = listOf(100 to "1RM", 95 to "~2RM", 90 to "~4RM", 85 to "~6RM", 80 to "~8RM", 75 to "~10RM", 70 to "~12RM")
                    pctRows.forEach { (pct, repLabel) ->
                        val wKg = e1rmKg * (pct / 100.0)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("$pct% ($repLabel)", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            Text(UnitFormatter.formatWeight(wKg, uiState.settings.unit), style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily), color = TextPrimary)
                        }
                    }
                }
            }
        }
    }

    if (showWrappedSheet) {
        val yearStr = uiState.today.year.toString()
        val yearLogs = remember(uiState.workouts, yearStr) {
            uiState.workouts.filter { it.dateIso.startsWith(yearStr) }.ifEmpty { uiState.workouts }
        }
        val yVolume = remember(yearLogs) { yearLogs.sumOf { it.totalVolumeKg } }
        val ySets = remember(yearLogs) { yearLogs.sumOf { it.totalSets } }
        val yDur = remember(yearLogs) { yearLogs.sumOf { it.durationSec } }
        val favRoutine = remember(yearLogs) {
            yearLogs.groupingBy { it.routineName }.eachCount().maxByOrNull { it.value }?.let { "${it.key} (${it.value}×)" } ?: "—"
        }
        val favExercise = remember(yearLogs, isEs) {
            yearLogs.flatMap { it.entries }
                .groupingBy { ExerciseLocalization.exerciseNameByIdOrRaw(it.exerciseId, it.exerciseName, isEs) }
                .eachCount()
                .maxByOrNull { it.value }
                ?.let { "${it.key} (${it.value})" } ?: "—"
        }
        val topMuscle = remember(yearLogs, isEs) {
            yearLogs.flatMap { it.entries }
                .groupingBy { it.targetMuscle }
                .fold(0) { acc, e -> acc + e.sets.count { s -> !s.isWarmup } }
                .maxByOrNull { it.value }
                ?.let { "${ExerciseLocalization.targetMuscle(it.key, isEs)} (${it.value})" } ?: "—"
        }

        ModalBottomSheet(
            onDismissRequest = { showWrappedSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent)
                    Spacer(Modifier.width(8.dp))
                    Text("${uiState.today.year} ${tr("Training Wrapped", "Resumen del Año")}", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                }
                Text(StreakAndStatsCalculator.funWeightComparison(yVolume, isEs), style = MaterialTheme.typography.titleMedium, color = accent)

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(shape = RoundedCornerShape(14.dp), color = SurfaceElevated, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(tr("Workouts", "Entrenos"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text("${yearLogs.size}", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        }
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = SurfaceElevated, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(tr("Total Sets", "Series"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text("$ySets", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        }
                    }
                    Surface(shape = RoundedCornerShape(14.dp), color = SurfaceElevated, modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(tr("Time", "Tiempo"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(UnitFormatter.formatDurationSummary(yDur), style = MaterialTheme.typography.headlineSmall, color = accent)
                        }
                    }
                }

                Surface(shape = RoundedCornerShape(14.dp), color = SurfaceElevated, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        WrappedStatRow(tr("Total Volume", "Volumen total"), UnitFormatter.formatVolume(yVolume, uiState.settings.unit))
                        WrappedStatRow(tr("Favorite Routine", "Rutina favorita"), favRoutine)
                        WrappedStatRow(tr("Most Trained Exercise", "Ejercicio principal"), favExercise)
                        WrappedStatRow(tr("Top Muscle Group", "Músculo principal"), topMuscle)
                        WrappedStatRow(tr("Best Week Streak", "Mejor racha"), "${uiState.weekStreak.best} ${tr("weeks", "semanas")} (${tr("Level", "Nivel")} ${uiState.weekStreak.level})")
                    }
                }
            }
        }
    }
}

private fun statsModuleLabel(id: String, isEs: Boolean): String = when (id) {
    "summary" -> if (isEs) "Resumen y volumen total" else "Summary & total volume"
    "wrapped" -> if (isEs) "Resumen del año (Wrapped)" else "Training Wrapped"
    "streak" -> if (isEs) "Racha semanal y nivel" else "Week streak & level"
    "heatmap" -> if (isEs) "Mapa de actividad (16 semanas)" else "Activity heatmap (16w)"
    "recent" -> if (isEs) "Entrenamientos recientes" else "Recent workouts"
    else -> id
}

@Composable
private fun WrappedStatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun StatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = TextPrimary
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(Modifier.height(4.dp))
        Text(value, style = MaterialTheme.typography.headlineMedium, color = valueColor, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun ActivityHeatmapGrid(
    workouts: List<WorkoutLog>,
    today: LocalDate,
    accent: Color,
    freezeWeeks: Set<LocalDate> = emptySet()
) {
    val countByDate = remember(workouts) { workouts.groupingBy { it.dateIso }.eachCount() }
    val startMonday = remember(today) {
        StreakAndStatsCalculator.weekKeyOf(today.minusWeeks(15), 1)
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        for (week in 0 until 16) {
            val weekStartDate = startMonday.plusWeeks(week.toLong())
            val isFrozenWeek = weekStartDate in freezeWeeks
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                for (day in 0 until 7) {
                    val date = weekStartDate.plusDays(day.toLong())
                    val count = countByDate[date.toString()] ?: 0
                    val color = when {
                        date.isAfter(today) -> Color.Transparent
                        count >= 2 -> accent
                        count == 1 -> accent.copy(alpha = 0.65f)
                        isFrozenWeek -> IceBlue.copy(alpha = 0.28f)
                        else -> SurfaceHighest
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartLegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

@Composable
private fun BodyWeightChart(
    entries: List<com.example.data.model.BodyWeightEntry>,
    movingAvgValues: List<Double>,
    goalWeightKg: Double?,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (entries.size < 2) return@Canvas
        val allValues = buildList {
            entries.forEach { add(it.weightKg) }
            movingAvgValues.forEach { add(it) }
            if (goalWeightKg != null) add(goalWeightKg)
        }
        val minW = allValues.min() - 1.0
        val maxW = allValues.max() + 1.0
        val span = (maxW - minW).coerceAtLeast(1.0)

        // Subtle horizontal grid lines
        for (i in 0..2) {
            val gy = size.height * (i / 2f)
            drawLine(
                color = BorderSubtle.copy(alpha = 0.45f),
                start = Offset(0f, gy),
                end = Offset(size.width, gy),
                strokeWidth = 1.5f
            )
        }

        // Dashed Goal Weight reference line
        if (goalWeightKg != null) {
            val gy = size.height - ((goalWeightKg - minW) / span).toFloat() * size.height
            drawLine(
                color = AmberAccent.copy(alpha = 0.85f),
                start = Offset(0f, gy),
                end = Offset(size.width, gy),
                strokeWidth = 3.5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
            )
        }

        // Raw weigh-ins connector + dots
        val rawPath = Path()
        entries.forEachIndexed { idx, item ->
            val x = (idx.toFloat() / (entries.size - 1)) * size.width
            val y = size.height - ((item.weightKg - minW) / span).toFloat() * size.height
            if (idx == 0) rawPath.moveTo(x, y) else rawPath.lineTo(x, y)
        }
        drawPath(
            path = rawPath,
            color = accentColor.copy(alpha = 0.5f),
            style = Stroke(width = 3.5f, cap = StrokeCap.Round)
        )
        entries.forEachIndexed { idx, item ->
            val x = (idx.toFloat() / (entries.size - 1)) * size.width
            val y = size.height - ((item.weightKg - minW) / span).toFloat() * size.height
            drawCircle(color = accentColor, radius = 5.5f, center = Offset(x, y))
        }

        // 7-day moving average smooth trend curve
        if (movingAvgValues.size == entries.size) {
            val trendPath = Path()
            movingAvgValues.forEachIndexed { idx, avgKg ->
                val x = (idx.toFloat() / (entries.size - 1)) * size.width
                val y = size.height - ((avgKg - minW) / span).toFloat() * size.height
                if (idx == 0) {
                    trendPath.moveTo(x, y)
                } else {
                    val prevX = ((idx - 1).toFloat() / (entries.size - 1)) * size.width
                    val prevY = size.height - ((movingAvgValues[idx - 1] - minW) / span).toFloat() * size.height
                    val midX = (prevX + x) / 2f
                    trendPath.cubicTo(midX, prevY, midX, y, x, y)
                }
            }
            drawPath(
                path = trendPath,
                color = IceBlue,
                style = Stroke(width = 6f, cap = StrokeCap.Round)
            )
        }
    }
}

@Composable
private fun MeasurementTrendChart(
    values: List<Double>,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minV = values.min() - 1.0
        val maxV = values.max() + 1.0
        val span = (maxV - minV).coerceAtLeast(1.0)
        val path = Path()
        values.forEachIndexed { idx, value ->
            val x = (idx.toFloat() / (values.size - 1)) * size.width
            val y = size.height - ((value - minV) / span).toFloat() * size.height
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = lineColor,
            style = Stroke(width = 5f, cap = StrokeCap.Round)
        )
        values.forEachIndexed { idx, value ->
            val x = (idx.toFloat() / (values.size - 1)) * size.width
            val y = size.height - ((value - minV) / span).toFloat() * size.height
            drawCircle(color = lineColor, radius = 6f, center = Offset(x, y))
        }
    }
}
