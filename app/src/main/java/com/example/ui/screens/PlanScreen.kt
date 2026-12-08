package com.example.ui.screens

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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Routine
import com.example.data.model.TrainingMode
import com.example.domain.DecodedRoutineShare
import com.example.domain.ExerciseLocalization
import com.example.domain.StarterPlans
import com.example.ui.components.BodyMapCanvas
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.OpenGymCard
import com.example.ui.components.RoutineGlyphBadge
import com.example.ui.components.RoutineImportSheet
import com.example.ui.components.RoutineShareSheet
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.components.SessionMuscleMapSheet
import com.example.ui.components.TagBadge
import com.example.ui.components.buildMuscleStatesForExercises
import com.example.ui.components.buildRoutineMuscleData
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.LocalAppLocale
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import com.example.ui.viewmodel.HomeUiState
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(
    uiState: HomeUiState,
    onSetTrainingMode: (TrainingMode) -> Unit,
    onSetScheduleDay: (Int, List<String>) -> Unit,
    onUpdateRotationOrder: (List<String>) -> Unit,
    onApplyStarterPlan: (String) -> Unit,
    onSaveRoutine: (Routine) -> Unit,
    onDuplicateRoutine: (Routine) -> Unit,
    onDeleteRoutine: (String) -> Unit,
    onStartRoutine: (Routine) -> Unit,
    onSetDeloadSettings: (Boolean, Int, Boolean) -> Unit,
    onSetRoutineFolder: (String, String) -> Unit = { _, _ -> },
    onImportSharedRoutines: (DecodedRoutineShare, Boolean) -> Unit = { _, _ -> },
    onOpenAiPlanGenerator: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val locale = LocalAppLocale.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Schedule, 1 = Routines
    var selectedFolderFilter by remember { mutableStateOf<String?>(null) }
    var folderPickerRoutine by remember { mutableStateOf<Routine?>(null) }
    var dayPickerTarget by remember { mutableStateOf<Int?>(null) }
    var showStarterPlansSheet by remember { mutableStateOf(false) }
    var editingRoutine by remember { mutableStateOf<Routine?>(null) }
    var deleteConfirmRoutine by remember { mutableStateOf<Routine?>(null) }
    var muscleMapPreview by remember { mutableStateOf<Pair<String, List<Routine>>?>(null) }
    var shareSheetTarget by remember { mutableStateOf<Pair<Boolean, Routine?>?>(null) }
    var showImportRoutineSheet by remember { mutableStateOf(false) }

    val routineFoldersMap = uiState.settings.routineFolders
    val availableFolders = remember(routineFoldersMap, uiState.routines) {
        val routineIds = uiState.routines.mapTo(HashSet()) { it.id }
        routineFoldersMap
            .filterKeys { it in routineIds }
            .values
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }
    val filteredRoutines = remember(uiState.routines, routineFoldersMap, selectedFolderFilter) {
        if (selectedFolderFilter == null) uiState.routines
        else uiState.routines.filter { routineFoldersMap[it.id] == selectedFolderFilter }
    }

    val orderedWeekdays = remember(uiState.settings.weekStart) {
        if (uiState.settings.weekStart == 7) listOf(7, 1, 2, 3, 4, 5, 6)
        else listOf(1, 2, 3, 4, 5, 6, 7)
    }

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
                        Text(
                            text = tr("Plan", "Plan"),
                            style = MaterialTheme.typography.displaySmall,
                            color = TextPrimary
                        )
                        Text(
                            text = tr("Your weekly routine", "Tu rutina semanal"),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                    Surface(
                        onClick = { showStarterPlansSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = accentContainer,
                        modifier = Modifier
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                            .testTag("starter_plans_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr("Starter Plans", "Planes iniciales"),
                                style = MaterialTheme.typography.labelLarge,
                                color = accent
                            )
                        }
                    }
                }
            }

            item {
                SegmentedPillToggle(
                    options = listOf(tr("Schedule", "Horario"), tr("Routines", "Rutinas")),
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { shareSheetTarget = true to null },
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceCard,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                            .testTag("share_plan_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.QrCode2, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr("Share / PDF / .ics", "QR · PDF · .ics"),
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        onClick = { showImportRoutineSheet = true },
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceCard,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                            .testTag("import_routine_qr_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = tr("Import QR / Code", "Importar QR / OG1"),
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (uiState.settings.moduleAiCoach) {
                item(key = "plan_ai_generator_card") {
                    Surface(
                        onClick = onOpenAiPlanGenerator,
                        shape = RoundedCornerShape(16.dp),
                        color = accentContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                            .testTag("plan_ai_generator_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = onAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("AI Weekly Plan Generator", "Generador de plan semanal IA"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = accent
                                )
                                Text(
                                    text = tr(
                                        "Create a custom split matched to your equipment & goals",
                                        "Crea una rutina a medida con tus objetivos y equipamiento"
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                            TagBadge(tr("Generate", "Crear"), containerColor = accent, contentColor = onAccent)
                        }
                    }
                }
            }

            if (selectedTab == 0) {
                item {
                    OpenGymCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(AmberAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Repeat,
                                        contentDescription = null,
                                        tint = onAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = tr("How you train", "Cómo entrenas"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            SegmentedPillToggle(
                                options = listOf(tr("Fixed Week", "Semana fija"), tr("Rotation", "Rotación")),
                                selectedIndex = if (uiState.settings.trainingMode == TrainingMode.FIXED_WEEK) 0 else 1,
                                onSelect = { idx ->
                                    onSetTrainingMode(
                                        if (idx == 0) TrainingMode.FIXED_WEEK else TrainingMode.ROTATION
                                    )
                                }
                            )
                        }
                    }
                }

                // Planned Deload Week Card
                item {
                    val deloadOn = uiState.settings.deloadModeEnabled
                    OpenGymCard(accentGlow = if (deloadOn) AmberAccent else accent) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(if (deloadOn) AmberContainer else SurfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.TrendingDown,
                                            contentDescription = null,
                                            tint = AmberAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(tr("Deload Week", "Semana de descarga"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(
                                            text = tr("Lighten loads & volume to recover", "Reduce cargas y volumen para recuperar"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Switch(
                                    checked = deloadOn,
                                    onCheckedChange = { enabled ->
                                        onSetDeloadSettings(enabled, uiState.settings.deloadPercent, uiState.settings.deloadReduceSets)
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = AmberAccent)
                                )
                            }
                            if (deloadOn) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(70, 80, 85).forEach { pct ->
                                        val sel = uiState.settings.deloadPercent == pct
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(if (sel) AmberContainer else SurfaceHighest)
                                                .clickable {
                                                    onSetDeloadSettings(true, pct, uiState.settings.deloadReduceSets)
                                                }
                                                .padding(vertical = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "$pct% ${tr("load", "carga")}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (sel) AmberAccent else TextSecondary
                                            )
                                        }
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = tr("Trim 1 working set per exercise", "Reducir 1 serie por ejercicio"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextPrimary
                                    )
                                    Switch(
                                        checked = uiState.settings.deloadReduceSets,
                                        onCheckedChange = { reduce ->
                                            onSetDeloadSettings(true, uiState.settings.deloadPercent, reduce)
                                        },
                                        colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = AmberAccent)
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.settings.trainingMode == TrainingMode.FIXED_WEEK) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = tr(
                                    "The same routines on the same weekdays, every week.",
                                    "Las mismas rutinas en los mismos días, cada semana."
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = tr("This week", "Esta semana"),
                                style = MaterialTheme.typography.labelLarge,
                                color = TextSecondary
                            )
                        }
                    }

                    items(orderedWeekdays, key = { it }) { weekday ->
                        val dayObj = DayOfWeek.of(weekday)
                        val shortLabel = dayObj.getDisplayName(TextStyle.SHORT, locale).take(2).uppercase()
                        val isToday = uiState.today.dayOfWeek.value == weekday
                        val assignedIds = uiState.schedule[weekday] ?: emptyList()
                        val dayRoutines = assignedIds.mapNotNull { id ->
                            uiState.routines.firstOrNull { it.id == id }
                        }
                        val firstRoutine = dayRoutines.firstOrNull()

                        OpenGymCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { dayPickerTarget = weekday }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = shortLabel,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isToday) accent else TextSecondary,
                                    modifier = Modifier.width(34.dp)
                                )
                                if (firstRoutine != null) {
                                    RoutineGlyphBadge(glyph = firstRoutine.glyph, size = 40.dp, isActive = true)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = dayRoutines.joinToString(" + ") { it.name },
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${dayRoutines.sumOf { it.exercises.size }} ${tr("exercises", "ejercicios")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    val targets = dayRoutines.flatMap { r -> r.exercises.mapNotNull { uiState.exerciseMap[it.exerciseId]?.tg } }
                                    val parts = dayRoutines.flatMap { r -> r.exercises.mapNotNull { uiState.exerciseMap[it.exerciseId]?.bp } }
                                    Surface(
                                        onClick = {
                                            muscleMapPreview = dayRoutines.joinToString(" + ") { it.name } to dayRoutines
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        color = SurfaceElevated,
                                        modifier = Modifier.border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                                    ) {
                                        BodyMapCanvas(
                                            muscleStates = buildMuscleStatesForExercises(targets, parts),
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                .size(width = 54.dp, height = 42.dp)
                                        )
                                    }
                                } else {
                                    RoutineGlyphBadge(glyph = "rest", size = 40.dp, isActive = false)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = tr("Rest day", "Día de descanso"),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = tr("Tap to plan something", "Toca para asignar una rutina"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Spacer(Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = tr("Edit day", "Editar día"),
                                    tint = TextMuted
                                )
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = tr(
                                "Sessions run in order (A → B → C). Whichever is next waits for you regardless of the weekday.",
                                "Las sesiones siguen un orden (A → B → C). La siguiente te espera sin importar el día."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    val rotList = uiState.settings.rotationRoutineIds.mapNotNull { id ->
                        uiState.routines.firstOrNull { it.id == id }
                    }
                    if (rotList.isEmpty()) {
                        item {
                            EmptyStatePanel(
                                icon = Icons.Filled.Repeat,
                                title = tr("Empty rotation", "Rotación vacía"),
                                subtitle = tr("Add your routines below or load a Starter Plan.", "Crea rutinas o carga un plan inicial."),
                                actionLabel = tr("Browse Starter Plans", "Ver planes iniciales"),
                                onAction = { showStarterPlansSheet = true }
                            )
                        }
                    } else {
                        val nextIdx = uiState.settings.rotationIndex.mod(rotList.size)
                        itemsIndexed(rotList) { idx, routine ->
                            val isNext = idx == nextIdx
                            OpenGymCard {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RoutineGlyphBadge(glyph = routine.glyph, isActive = true)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = routine.name,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = TextPrimary
                                            )
                                            if (isNext) {
                                                Spacer(Modifier.width(8.dp))
                                                TagBadge(
                                                    text = tr("Up next", "Siguiente"),
                                                    containerColor = accentContainer,
                                                    contentColor = accent
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${routine.exercises.size} ${tr("exercises", "ejercicios")}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                    if (idx > 0) {
                                        IconButton(onClick = {
                                            val mutable = rotList.map { it.id }.toMutableList()
                                            val tmp = mutable[idx - 1]
                                            mutable[idx - 1] = mutable[idx]
                                            mutable[idx] = tmp
                                            onUpdateRotationOrder(mutable)
                                        }) {
                                            Icon(Icons.Filled.ArrowUpward, contentDescription = tr("Move up", "Subir"), tint = TextSecondary)
                                        }
                                    }
                                    if (idx < rotList.lastIndex) {
                                        IconButton(onClick = {
                                            val mutable = rotList.map { it.id }.toMutableList()
                                            val tmp = mutable[idx + 1]
                                            mutable[idx + 1] = mutable[idx]
                                            mutable[idx] = tmp
                                            onUpdateRotationOrder(mutable)
                                        }) {
                                            Icon(Icons.Filled.ArrowDownward, contentDescription = tr("Move down", "Bajar"), tint = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                item {
                    Button(
                        onClick = {
                            editingRoutine = Routine(
                                id = "r_${UUID.randomUUID().toString().take(8)}",
                                name = if (isEs) "Nueva rutina" else "New Routine",
                                glyph = "barbell",
                                exercises = emptyList(),
                                sortOrder = uiState.routines.size
                            )
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = onAccent
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("create_routine_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Create routine", "Crear rutina"), style = MaterialTheme.typography.labelLarge)
                    }
                }

                if (availableFolders.isNotEmpty()) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val allActive = selectedFolderFilter == null
                            Surface(
                                onClick = { selectedFolderFilter = null },
                                shape = CircleShape,
                                color = if (allActive) accent else SurfaceCard,
                                modifier = Modifier.border(1.dp, if (allActive) accent else BorderSubtle, CircleShape)
                            ) {
                                Text(
                                    text = "${tr("All", "Todas")} (${uiState.routines.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (allActive) onAccent else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp)
                                )
                            }
                            availableFolders.forEach { folder ->
                                val active = selectedFolderFilter == folder
                                Surface(
                                    onClick = { selectedFolderFilter = if (active) null else folder },
                                    shape = CircleShape,
                                    color = if (active) accent else SurfaceCard,
                                    modifier = Modifier.border(1.dp, if (active) accent else BorderSubtle, CircleShape)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.FolderOpen,
                                            contentDescription = null,
                                            tint = if (active) onAccent else accent,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = folder,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (active) onAccent else TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                items(filteredRoutines, key = { it.id }) { routine ->
                    val targets = routine.exercises.mapNotNull { uiState.exerciseMap[it.exerciseId]?.tg }
                    val parts = routine.exercises.mapNotNull { uiState.exerciseMap[it.exerciseId]?.bp }
                    val folderName = routineFoldersMap[routine.id]
                    OpenGymCard {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RoutineGlyphBadge(glyph = routine.glyph, isActive = true)
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = routine.name,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (!folderName.isNullOrBlank()) {
                                            TagBadge(
                                                text = folderName,
                                                containerColor = AmberContainer,
                                                contentColor = AmberAccent
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${routine.exercises.size} ${tr("exercises", "ejercicios")} · ${routine.exercises.sumOf { it.sets }} ${tr("sets", "series")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Surface(
                                    onClick = { muscleMapPreview = routine.name to listOf(routine) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated,
                                    modifier = Modifier.border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                                ) {
                                    BodyMapCanvas(
                                        muscleStates = buildMuscleStatesForExercises(targets, parts),
                                        modifier = Modifier
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                            .size(width = 56.dp, height = 44.dp)
                                    )
                                }
                            }
                            if (routine.exercises.isNotEmpty()) {
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = routine.exercises.joinToString(" · ") {
                                        uiState.exerciseMap[it.exerciseId]?.let { item -> ExerciseLocalization.exerciseName(item, isEs) }
                                            ?: it.exerciseId
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { onStartRoutine(routine) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = accentContainer,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Start", "Empezar"), style = MaterialTheme.typography.labelLarge, color = accent)
                                    }
                                }
                                Surface(
                                    onClick = { editingRoutine = routine },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(tr("Edit", "Editar"), style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                                    }
                                }
                                Surface(
                                    onClick = { folderPickerRoutine = routine },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (!folderName.isNullOrBlank()) AmberContainer else SurfaceElevated,
                                    modifier = Modifier.width(42.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.FolderOpen,
                                            contentDescription = tr("Assign folder", "Asignar carpeta"),
                                            tint = if (!folderName.isNullOrBlank()) AmberAccent else TextSecondary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                                Surface(
                                    onClick = { shareSheetTarget = true to routine },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated,
                                    modifier = Modifier.width(42.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.QrCode2, contentDescription = tr("Share routine QR", "Compartir rutina QR"), tint = accent, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Surface(
                                    onClick = { onDuplicateRoutine(routine) },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated,
                                    modifier = Modifier.width(42.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = tr("Duplicate routine", "Duplicar rutina"), tint = TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                Surface(
                                    onClick = { deleteConfirmRoutine = routine },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated,
                                    modifier = Modifier.width(42.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 9.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Delete routine", "Eliminar rutina"), tint = RoseRed, modifier = Modifier.size(18.dp))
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

    // Weekday assignment bottom sheet (supports multiple routines per day or Rest Day)
    dayPickerTarget?.let { weekday ->
        val dayName = DayOfWeek.of(weekday).getDisplayName(TextStyle.FULL, locale).replaceFirstChar { it.uppercase() }
        val currentIds = uiState.schedule[weekday] ?: emptyList()
        ModalBottomSheet(
            onDismissRequest = { dayPickerTarget = null },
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
                Text(
                    text = dayName,
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = tr("Tap routines to assign (multi-select allowed) or mark as rest day.", "Elige una o varias rutinas para este día, o descanso."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(4.dp))
                Surface(
                    onClick = {
                        onSetScheduleDay(weekday, emptyList())
                        dayPickerTarget = null
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (currentIds.isEmpty()) accentContainer else SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoutineGlyphBadge(glyph = "rest", isActive = false)
                        Spacer(Modifier.width(12.dp))
                        Text(tr("Rest day", "Día de descanso"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                }
                uiState.routines.forEach { routine ->
                    val selected = routine.id in currentIds
                    Surface(
                        onClick = {
                            val nextIds = if (selected) currentIds - routine.id else currentIds + routine.id
                            onSetScheduleDay(weekday, nextIds)
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accentContainer else SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RoutineGlyphBadge(glyph = routine.glyph, isActive = true)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(routine.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${routine.exercises.size} ${tr("exercises", "ejercicios")}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            if (selected) {
                                TagBadge(tr("Selected", "Elegida"), containerColor = accent, contentColor = onAccent)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStarterPlansSheet) {
        StarterPlansSheet(
            onDismiss = { showStarterPlansSheet = false },
            onSelectPlan = { key ->
                onApplyStarterPlan(key)
                showStarterPlansSheet = false
            }
        )
    }

    editingRoutine?.let { target ->
        RoutineEditorSheet(
            routine = target,
            allExercises = uiState.exercises,
            exerciseMap = uiState.exerciseMap,
            onDismiss = { editingRoutine = null },
            onSave = { saved ->
                onSaveRoutine(saved)
                editingRoutine = null
            }
        )
    }

    folderPickerRoutine?.let { target ->
        var customFolder by remember(target.id) { mutableStateOf(routineFoldersMap[target.id].orEmpty()) }
        val presets = if (isEs) {
            listOf("Fuerza", "Hipertrofia", "Casa", "Movilidad", "Cardio")
        } else {
            listOf("Strength", "Hypertrophy", "Home", "Mobility", "Cardio")
        }
        AlertDialog(
            onDismissRequest = { folderPickerRoutine = null },
            containerColor = SurfaceCard,
            title = { Text(tr("Routine folder", "Carpeta de rutina"), color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = tr("Group routines into folders like Strength, Home, or Mobility.", "Agrupa rutinas en carpetas como Fuerza, Casa o Movilidad."),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        presets.forEach { preset ->
                            val sel = customFolder.equals(preset, ignoreCase = true)
                            Surface(
                                onClick = { customFolder = preset },
                                shape = CircleShape,
                                color = if (sel) accentContainer else SurfaceElevated,
                                modifier = Modifier.border(1.dp, if (sel) accent else BorderSubtle, CircleShape)
                            ) {
                                Text(
                                    text = preset,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (sel) accent else TextPrimary,
                                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = customFolder,
                        onValueChange = { customFolder = it },
                        label = { Text(tr("Folder name", "Nombre de carpeta")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSetRoutineFolder(target.id, customFolder.trim())
                    folderPickerRoutine = null
                }) {
                    Text(tr("Save", "Guardar"), color = accent)
                }
            },
            dismissButton = {
                Row {
                    if (!routineFoldersMap[target.id].isNullOrBlank()) {
                        TextButton(onClick = {
                            onSetRoutineFolder(target.id, "")
                            if (selectedFolderFilter == routineFoldersMap[target.id]) {
                                selectedFolderFilter = null
                            }
                            folderPickerRoutine = null
                        }) {
                            Text(tr("Remove", "Quitar"), color = RoseRed)
                        }
                    }
                    TextButton(onClick = { folderPickerRoutine = null }) {
                        Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                    }
                }
            }
        )
    }

    muscleMapPreview?.let { (label, previewRoutines) ->
        val (states, breakdown) = remember(previewRoutines, uiState.exerciseMap) {
            buildRoutineMuscleData(previewRoutines, uiState.exerciseMap)
        }
        SessionMuscleMapSheet(
            title = label,
            muscleStates = states,
            breakdown = breakdown,
            isLiveSession = false,
            onDismiss = { muscleMapPreview = null }
        )
    }

    deleteConfirmRoutine?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteConfirmRoutine = null },
            containerColor = SurfaceCard,
            title = { Text("${tr("Delete", "¿Eliminar")} \"${target.name}\"?", color = TextPrimary) },
            text = {
                Text(
                    tr(
                        "This removes the routine from your plan and schedule. Past logged workouts stay intact.",
                        "Esto quita la rutina de tu plan. Tu historial de entrenamientos no se borra."
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteRoutine(target.id)
                    deleteConfirmRoutine = null
                }) {
                    Text(tr("Delete", "Eliminar"), color = RoseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmRoutine = null }) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }

    shareSheetTarget?.let { (_, routineTarget) ->
        RoutineShareSheet(
            initialRoutine = routineTarget,
            allRoutines = uiState.routines,
            schedule = uiState.schedule,
            trainingMode = uiState.settings.trainingMode,
            exerciseMap = uiState.exerciseMap,
            gym = uiState.settings.activeGym,
            unit = uiState.settings.unit,
            reminderHour = uiState.settings.reminderHour,
            reminderMinute = uiState.settings.reminderMinute,
            onDismiss = { shareSheetTarget = null }
        )
    }

    if (showImportRoutineSheet) {
        RoutineImportSheet(
            allExercises = uiState.exercises,
            onDismiss = { showImportRoutineSheet = false },
            onImportDecoded = { decoded, replaceSchedule ->
                onImportSharedRoutines(decoded, replaceSchedule)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StarterPlansSheet(
    onDismiss: () -> Unit,
    onSelectPlan: (String) -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
                Text(tr("Starter plans", "Planes iniciales"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(
                    tr(
                        "Loads as ordinary, editable routines and sets your weekly schedule.",
                        "Carga rutinas editables y organiza tu horario semanal."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            item {
                Spacer(Modifier.height(4.dp))
                Text(tr("GYM SPLITS", "DIVISIONES DE GIMNASIO"), style = MaterialTheme.typography.labelSmall, color = accent)
            }
            items(StarterPlans.all.filter { !it.isAwayPlan }) { plan ->
                StarterPlanRow(plan.localizedTitle(isEs), plan.localizedSubtitle(isEs), plan.routines.firstOrNull()?.glyph ?: "barbell") {
                    onSelectPlan(plan.key)
                }
            }
            item {
                Spacer(Modifier.height(6.dp))
                Text(tr("AWAY FROM THE GYM", "FUERA DEL GIMNASIO"), style = MaterialTheme.typography.labelSmall, color = AmberAccent)
            }
            items(StarterPlans.all.filter { it.isAwayPlan }) { plan ->
                StarterPlanRow(plan.localizedTitle(isEs), plan.localizedSubtitle(isEs), plan.routines.firstOrNull()?.glyph ?: "figureStrength") {
                    onSelectPlan(plan.key)
                }
            }
        }
    }
}

@Composable
private fun StarterPlanRow(
    title: String,
    subtitle: String,
    glyph: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceElevated,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RoutineGlyphBadge(glyph = glyph, isActive = true)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextMuted)
        }
    }
}
