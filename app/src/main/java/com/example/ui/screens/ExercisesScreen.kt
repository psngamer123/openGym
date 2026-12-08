package com.example.ui.screens

import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Stairs
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.ImageRequest
import com.example.data.model.ExerciseItem
import com.example.data.model.ExercisePreference
import com.example.data.model.Routine
import com.example.data.repository.ExerciseCatalogRepository
import com.example.domain.ExerciseLocalization
import com.example.domain.ExerciseSearchEngine
import com.example.domain.LocalMediaStore
import com.example.domain.ProgressionEngine
import com.example.domain.UnitFormatter
import com.example.ui.components.BodyMapCanvas
import com.example.ui.components.ExerciseDetailModalSheet
import com.example.ui.components.ExerciseGridDemoThumb
import com.example.ui.components.ExerciseMiniDemoThumb
import com.example.ui.components.MuscleHeatState
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.components.TagBadge
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import com.example.ui.viewmodel.HomeUiState
import kotlinx.coroutines.launch
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisesScreen(
    uiState: HomeUiState,
    onSaveCustomExercise: (
        existingId: String?,
        name: String,
        bodyPart: String,
        targetMuscle: String,
        equipment: String,
        description: String,
        isBodyweight: Boolean,
        mode: String,
        isPerSide: Boolean,
        easierId: String?,
        harderId: String?,
        customMediaPath: String?
    ) -> Unit,
    onDeleteCustomExercise: (String) -> Unit,
    onToggleFavoriteExercise: (String) -> Unit = {},
    onUpdateExercisePreference: (String, (ExercisePreference) -> ExercisePreference) -> Unit = { _, _ -> },
    onClearExerciseCustomMedia: (String) -> Unit = {},
    onAddExerciseToRoutine: (Routine, ExerciseItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var query by remember { mutableStateOf("") }
    var selectedBodyPart by remember { mutableStateOf<String?>(null) }
    var selectedEquipment by remember { mutableStateOf<Set<String>>(emptySet()) }
    var favoritesOnly by remember { mutableStateOf(false) }
    var bodyweightOnly by remember { mutableStateOf(false) }
    var mobilityOnly by remember { mutableStateOf(false) }
    var displayLimit by remember { mutableIntStateOf(150) }
    var isGridView by remember { mutableStateOf(false) }
    var editingCustomTarget by remember { mutableStateOf<ExerciseItem?>(null) }
    var showCreateSheet by remember { mutableStateOf(false) }
    var showByMuscleSheet by remember { mutableStateOf(false) }
    var showLaddersSheet by remember { mutableStateOf(false) }
    var showEquipmentFilterSheet by remember { mutableStateOf(false) }
    var detailExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    var addToRoutineExercise by remember { mutableStateOf<ExerciseItem?>(null) }
    val favoriteIds = uiState.settings.favoriteExerciseIds

    // Single shared 60fps animation phase for every visible mini GIF thumbnail
    val thumbTransition = rememberInfiniteTransition(label = "exerciseListThumbs")
    val sharedThumbPhase by thumbTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sharedThumbPhase"
    )

    val bestE1rmById = remember(uiState.workouts) {
        val map = mutableMapOf<String, Double>()
        for (w in uiState.workouts) {
            for (e in w.entries) {
                for (s in e.sets) {
                    if (!s.done || s.isWarmup) continue
                    val e1rm = ProgressionEngine.estimateE1rm(s.weightKg, s.reps)
                    val cur = map[e.exerciseId] ?: 0.0
                    if (e1rm > cur) map[e.exerciseId] = e1rm
                }
            }
        }
        map
    }

    val filteredExercises = remember(query, selectedBodyPart, selectedEquipment, favoritesOnly, bodyweightOnly, mobilityOnly, favoriteIds, uiState.exercises, isEs) {
        val searched = if (query.isBlank()) {
            uiState.exercises
        } else {
            ExerciseSearchEngine.search(query, uiState.exercises, isEs)
        }
        searched.filter { ex ->
            val matchBp = selectedBodyPart == null || ex.bp.equals(selectedBodyPart, true)
            val matchEq = selectedEquipment.isEmpty() || ex.eq.lowercase() in selectedEquipment
            val matchFav = !favoritesOnly || ex.id in favoriteIds
            val matchBw = !bodyweightOnly || ex.eq.equals("body weight", ignoreCase = true)
            val matchMob = !mobilityOnly || ex.cat in setOf("stretching", "mobility", "yoga") ||
                ex.n.contains("stretch", true) || ex.n.contains("pose", true) ||
                ex.n.contains("yoga", true) || ex.n.contains("foam roll", true) ||
                ex.n.contains("cat-cow", true) || ex.n.contains("dislocate", true)
            matchBp && matchEq && matchFav && matchBw && matchMob
        }
    }
    val didYouMeanSuggestions = remember(query, filteredExercises.isEmpty(), uiState.exercises, isEs) {
        if (filteredExercises.isEmpty() && query.trim().length >= 2) {
            ExerciseSearchEngine.suggestClosest(query, uiState.exercises, isEs)
        } else {
            emptyList()
        }
    }
    val visibleExercises = remember(filteredExercises, displayLimit) {
        filteredExercises.take(displayLimit)
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(14.dp))
            Text(
                text = tr("Exercises", "Ejercicios"),
                style = MaterialTheme.typography.displaySmall,
                color = TextPrimary
            )
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { showByMuscleSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    color = accentContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.AccessibilityNew, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("By muscle", "Por músculo"), style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                }
                Surface(
                    onClick = { showLaddersSheet = true },
                    shape = RoundedCornerShape(12.dp),
                    color = accentContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Stairs, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Ladders", "Progresiones"), style = MaterialTheme.typography.labelLarge, color = accent)
                    }
                }
                Surface(
                    onClick = {
                        favoritesOnly = !favoritesOnly
                        displayLimit = 150
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (favoritesOnly) AmberContainer else SurfaceCard,
                    modifier = Modifier
                        .border(1.dp, if (favoritesOnly) AmberAccent else BorderSubtle, RoundedCornerShape(12.dp))
                        .testTag("filter_favorites")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            if (favoritesOnly) Icons.Filled.Star else Icons.Filled.StarBorder,
                            contentDescription = null,
                            tint = if (favoritesOnly) AmberAccent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = if (favoriteIds.isNotEmpty()) "${tr("Favorites", "Favoritos")} (${favoriteIds.size})" else tr("Favorites", "Favoritos"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (favoritesOnly) AmberAccent else TextPrimary
                        )
                    }
                }
                Surface(
                    onClick = {
                        bodyweightOnly = !bodyweightOnly
                        displayLimit = 150
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (bodyweightOnly) accentContainer else SurfaceCard,
                    modifier = Modifier
                        .border(1.dp, if (bodyweightOnly) accent else BorderSubtle, RoundedCornerShape(12.dp))
                        .testTag("filter_bodyweight")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = tr("Bodyweight", "Peso corporal"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (bodyweightOnly) accent else TextPrimary
                        )
                    }
                }
                Surface(
                    onClick = {
                        mobilityOnly = !mobilityOnly
                        displayLimit = 150
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (mobilityOnly) accentContainer else SurfaceCard,
                    modifier = Modifier
                        .border(1.dp, if (mobilityOnly) accent else BorderSubtle, RoundedCornerShape(12.dp))
                        .testTag("filter_mobility")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Filled.SelfImprovement,
                            contentDescription = null,
                            tint = if (mobilityOnly) accent else TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = tr("Mobility & Yoga", "Movilidad y Yoga"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (mobilityOnly) accent else TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                text = "${uiState.exercises.size} ${tr("exercises", "ejercicios")}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        displayLimit = 150
                    },
                    placeholder = { Text(tr("Search (RDL, OHP, yoga, bench...)", "Buscar (PM, press, yoga, bíceps...)")) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (query.isNotEmpty() || selectedBodyPart != null || selectedEquipment.isNotEmpty() || mobilityOnly) {
                                TagBadge(
                                    text = "${filteredExercises.size}",
                                    containerColor = SurfaceHighest,
                                    contentColor = TextPrimary
                                )
                                IconButton(onClick = {
                                    query = ""
                                    selectedBodyPart = null
                                    selectedEquipment = emptySet()
                                    mobilityOnly = false
                                    favoritesOnly = false
                                    bodyweightOnly = false
                                    displayLimit = 150
                                }) {
                                    Icon(Icons.Filled.Close, contentDescription = tr("Clear search", "Limpiar búsqueda"), tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("exercises_search_input")
                )

                Surface(
                    onClick = { isGridView = !isGridView },
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    modifier = Modifier
                        .size(54.dp)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGridView) Icons.Filled.ViewList else Icons.Filled.GridView,
                            contentDescription = tr("Toggle layout", "Cambiar vista"),
                            tint = TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    onClick = { showEquipmentFilterSheet = true },
                    shape = CircleShape,
                    color = if (selectedEquipment.isNotEmpty()) accentContainer else SurfaceCard,
                    modifier = Modifier.border(
                        1.dp,
                        if (selectedEquipment.isNotEmpty()) accent else BorderSubtle,
                        CircleShape
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Tune, contentDescription = null, tint = if (selectedEquipment.isNotEmpty()) accent else TextPrimary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (selectedEquipment.isEmpty()) tr("Filters", "Filtros") else "${tr("Filters", "Filtros")} (${selectedEquipment.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selectedEquipment.isEmpty()) TextPrimary else accent
                        )
                    }
                }

                ExerciseCatalogRepository.BODY_PARTS.forEach { bp ->
                    val active = selectedBodyPart == bp
                    val label = ExerciseLocalization.bodyPart(bp, isEs)
                    Surface(
                        onClick = {
                            selectedBodyPart = if (active) null else bp
                            displayLimit = 150
                        },
                        shape = CircleShape,
                        color = if (active) accent else SurfaceCard,
                        modifier = Modifier.border(1.dp, if (active) accent else BorderSubtle, CircleShape)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) onAccent else TextPrimary,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            if (isGridView) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(visibleExercises, key = { it.id }) { ex ->
                        val e1rm = bestE1rmById[ex.id]
                        val exPref = uiState.settings.exercisePreferences[ex.id]
                        val exUnit = exPref?.unitOverride ?: uiState.settings.unit
                        val isFav = ex.id in favoriteIds
                        Surface(
                            onClick = { detailExercise = ex },
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Box(modifier = Modifier.fillMaxWidth()) {
                                    ExerciseGridDemoThumb(
                                        exercise = ex,
                                        height = 128.dp,
                                        sharedPhase = sharedThumbPhase,
                                        customMediaPath = exPref?.customMediaPath,
                                        customMediaIsVideo = exPref?.customMediaIsVideo == true
                                    )
                                    Surface(
                                        onClick = { onToggleFavoriteExercise(ex.id) },
                                        shape = CircleShape,
                                        color = Color.Black.copy(alpha = 0.56f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(30.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                                                contentDescription = tr("Favorite", "Favorito"),
                                                tint = if (isFav) AmberAccent else Color.White,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                    if (e1rm != null) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomStart)
                                                .padding(6.dp)
                                        ) {
                                            TagBadge(
                                                text = UnitFormatter.formatWeight(e1rm, exUnit),
                                                containerColor = Color.Black.copy(alpha = 0.72f),
                                                contentColor = accent
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = ExerciseLocalization.exerciseName(ex, isEs),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = "${ExerciseLocalization.targetMuscle(ex.tg, isEs)} · ${ExerciseLocalization.equipment(ex.eq, isEs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    if (filteredExercises.size > visibleExercises.size) {
                        item(span = { GridItemSpan(2) }) {
                            OutlinedButton(
                                onClick = { displayLimit += 150 },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${tr("Load more", "Cargar más")} (${visibleExercises.size} / ${filteredExercises.size})",
                                    color = accent
                                )
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Surface(
                            onClick = {
                                editingCustomTarget = null
                                showCreateSheet = true
                            },
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
                                .testTag("create_custom_exercise_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(accentContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = null, tint = accent)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Create your own exercise", "Crear ejercicio personalizado"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        tr("Muscle, equipment, timed/reps & easier/harder variations", "Músculo, equipo, tiempo/reps y variantes más fáciles o difíciles"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Icon(Icons.Filled.Add, contentDescription = null, tint = accent)
                            }
                        }
                    }

                    if (filteredExercises.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SurfaceCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = tr("No matching exercises found", "No se encontraron ejercicios"),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    if (didYouMeanSuggestions.isNotEmpty()) {
                                        Text(
                                            text = tr("Did you mean?", "¿Quisiste decir?"),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            didYouMeanSuggestions.forEach { suggestion ->
                                                Surface(
                                                    onClick = { query = suggestion },
                                                    shape = CircleShape,
                                                    color = accentContainer,
                                                    modifier = Modifier.border(1.dp, accent.copy(alpha = 0.45f), CircleShape)
                                                ) {
                                                    Text(
                                                        text = suggestion,
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = accent,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else {
                                        Text(
                                            text = tr("Try shorter terms (like RDL, OHP, bench, yoga) or clear filters.", "Prueba términos cortos (como PM, press, yoga, bíceps) o limpia los filtros."),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(visibleExercises, key = { it.id }) { ex ->
                        val e1rm = bestE1rmById[ex.id]
                        val exPref = uiState.settings.exercisePreferences[ex.id]
                        val exUnit = exPref?.unitOverride ?: uiState.settings.unit
                        Surface(
                            onClick = { detailExercise = ex },
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceCard,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseMiniDemoThumb(
                                    exercise = ex,
                                    size = 58.dp,
                                    sharedPhase = sharedThumbPhase,
                                    customMediaPath = exPref?.customMediaPath,
                                    customMediaIsVideo = exPref?.customMediaIsVideo == true
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = ExerciseLocalization.exerciseName(ex, isEs),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        if (ex.isCustom) {
                                            TagBadge(tr("Custom", "Propio"), containerColor = accentContainer, contentColor = accent)
                                        }
                                    }
                                    Text(
                                        text = "${ExerciseLocalization.targetMuscle(ex.tg, isEs)} · ${ExerciseLocalization.equipment(ex.eq, isEs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (e1rm != null) {
                                    Spacer(Modifier.width(4.dp))
                                    TagBadge(
                                        text = UnitFormatter.formatWeightNumber(e1rm, exUnit),
                                        containerColor = accentContainer,
                                        contentColor = accent
                                    )
                                }
                                val isFav = ex.id in favoriteIds
                                IconButton(
                                    onClick = { onToggleFavoriteExercise(ex.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                                        contentDescription = tr("Favorite", "Favorito"),
                                        tint = if (isFav) AmberAccent else TextSecondary,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceElevated)
                                        .clickable { addToRoutineExercise = ex },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Add, contentDescription = tr("Add to my plan", "Añadir a mi plan"), tint = TextSecondary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    if (filteredExercises.size > visibleExercises.size) {
                        item {
                            OutlinedButton(
                                onClick = { displayLimit += 150 },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    "${tr("Load more", "Cargar más")} (${visibleExercises.size} / ${filteredExercises.size})",
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    detailExercise?.let { ex ->
        ExerciseDetailModalSheet(
            exercise = ex,
            uiState = uiState,
            onDismiss = { detailExercise = null },
            onSwitchExercise = { next -> detailExercise = next },
            onToggleFavorite = onToggleFavoriteExercise,
            onAddToPlan = { target ->
                detailExercise = null
                addToRoutineExercise = target
            },
            onUpdatePreference = onUpdateExercisePreference,
            onClearCustomMedia = onClearExerciseCustomMedia,
            onEditCustom = { target ->
                editingCustomTarget = target
                detailExercise = null
                showCreateSheet = true
            },
            onDeleteCustom = { id ->
                onDeleteCustomExercise(id)
                detailExercise = null
            }
        )
    }

    addToRoutineExercise?.let { ex ->
        ModalBottomSheet(
            onDismissRequest = { addToRoutineExercise = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("${tr("Add to my plan", "Añadir a mi plan")}: \"${ExerciseLocalization.exerciseName(ex, isEs)}\"", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                uiState.routines.forEach { routine ->
                    Surface(
                        onClick = {
                            onAddExerciseToRoutine(routine, ex)
                            addToRoutineExercise = null
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(routine.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text("${routine.exercises.size} ${tr("exercises", "ejercicios")}", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Icon(Icons.Filled.Add, contentDescription = null, tint = accent)
                        }
                    }
                }
            }
        }
    }

    if (showByMuscleSheet) {
        val highlighted = remember(selectedBodyPart) {
            if (selectedBodyPart != null) mapOf(selectedBodyPart!! to MuscleHeatState.PRIMARY)
            else emptyMap()
        }
        ModalBottomSheet(
            onDismissRequest = { showByMuscleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(tr("Tap a muscle group", "Toca un grupo muscular"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(tr("Filters the exercise library to that region", "Filtra la biblioteca por esa zona"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(16.dp))
                BodyMapCanvas(
                    muscleStates = highlighted,
                    onBodyPartTap = { bp ->
                        selectedBodyPart = bp
                        displayLimit = 150
                        showByMuscleSheet = false
                    },
                    modifier = Modifier.size(width = 260.dp, height = 280.dp)
                )
            }
        }
    }

    if (showLaddersSheet) {
        val ranked = remember(bestE1rmById, uiState.exerciseMap) {
            bestE1rmById.entries
                .mapNotNull { (id, e1rm) -> uiState.exerciseMap[id]?.let { it to e1rm } }
                .sortedByDescending { it.second }
                .take(25)
        }
        ModalBottomSheet(
            onDismissRequest = { showLaddersSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(tr("Strength Ladders", "Ranking de Fuerza"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    Text(tr("Your top estimated 1RMs across logged exercises", "Tus mejores 1RM estimados"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                if (ranked.isEmpty()) {
                    item {
                        Text(
                            tr("Log workouts to unlock your strength ladders.", "Registra entrenamientos para desbloquear tu ranking."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            modifier = Modifier.padding(vertical = 20.dp)
                        )
                    }
                } else {
                    items(ranked.size) { idx ->
                        val (item, e1rm) = ranked[idx]
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("#${idx + 1}", style = MaterialTheme.typography.titleMedium, color = accent, modifier = Modifier.width(34.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ExerciseLocalization.exerciseName(item, isEs), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(ExerciseLocalization.targetMuscle(item.tg, isEs), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                }
                                Text(
                                    text = UnitFormatter.formatWeight(e1rm, uiState.settings.unit),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEquipmentFilterSheet) {
        val equipmentList = remember(uiState.exercises) {
            uiState.exercises.map { it.eq.lowercase() }.distinct().sorted()
        }
        ModalBottomSheet(
            onDismissRequest = { showEquipmentFilterSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.75f)
                    .padding(horizontal = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Equipment filter", "Filtrar por equipo"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                    if (selectedEquipment.isNotEmpty()) {
                        Text(
                            text = tr("Clear all", "Limpiar"),
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            modifier = Modifier.clickable {
                                selectedEquipment = emptySet()
                                displayLimit = 150
                            }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(equipmentList) { eq ->
                        val checked = eq in selectedEquipment
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    selectedEquipment = if (checked) selectedEquipment - eq else selectedEquipment + eq
                                    displayLimit = 150
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = {
                                    selectedEquipment = if (checked) selectedEquipment - eq else selectedEquipment + eq
                                    displayLimit = 150
                                },
                                colors = CheckboxDefaults.colors(checkedColor = accent, checkmarkColor = onAccent)
                            )
                            Text(
                                text = ExerciseLocalization.equipment(eq, isEs),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateSheet) {
        CustomExerciseEditorSheet(
            existing = editingCustomTarget,
            allExercises = uiState.exercises,
            exerciseMap = uiState.exerciseMap,
            onDismiss = { showCreateSheet = false },
            onSave = { name, bp, tg, eq, desc, isBw, mode, isPerSide, easierId, harderId, customMediaPath ->
                onSaveCustomExercise(
                    editingCustomTarget?.id,
                    name,
                    bp,
                    tg,
                    eq,
                    desc,
                    isBw,
                    mode,
                    isPerSide,
                    easierId,
                    harderId,
                    customMediaPath
                )
                showCreateSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CustomExerciseEditorSheet(
    existing: ExerciseItem?,
    allExercises: List<ExerciseItem>,
    exerciseMap: Map<String, ExerciseItem>,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        bodyPart: String,
        targetMuscle: String,
        equipment: String,
        description: String,
        isBodyweight: Boolean,
        mode: String,
        isPerSide: Boolean,
        easierId: String?,
        harderId: String?,
        customMediaPath: String?
    ) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    val gifImageLoader = remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .build()
    }

    var name by remember(existing) { mutableStateOf(existing?.n ?: "") }
    var bodyPart by remember(existing) { mutableStateOf(existing?.bp ?: "chest") }
    var target by remember(existing) { mutableStateOf(existing?.tg ?: "pectorals") }
    var equipment by remember(existing) { mutableStateOf(existing?.eq ?: "body weight") }
    var desc by remember(existing) { mutableStateOf(existing?.desc ?: "") }
    var isBw by remember(existing) { mutableStateOf(existing?.eq?.equals("body weight", true) ?: true) }
    var mode by remember(existing) { mutableStateOf(existing?.defaultMode ?: "reps") }
    var isPerSide by remember(existing) { mutableStateOf(existing?.isPerSide ?: false) }
    var easierId by remember(existing) { mutableStateOf(existing?.easierId) }
    var harderId by remember(existing) { mutableStateOf(existing?.harderId) }
    var customMediaPath by remember(existing) { mutableStateOf(existing?.customMediaPath) }
    var isCopyingMedia by remember { mutableStateOf(false) }
    var pickingLinkKind by remember { mutableStateOf<String?>(null) }

    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isCopyingMedia = true
            scope.launch {
                val copied = LocalMediaStore.copyPickerUriToPrivateStorage(
                    context = context,
                    sourceUri = uri,
                    subDir = LocalMediaStore.DIR_CUSTOM_EXERCISE_MEDIA,
                    prefix = "ex"
                )
                if (copied != null) {
                    customMediaPath = copied
                }
                isCopyingMedia = false
            }
        }
    }

    val quickMuscles = listOf("pectorals", "lats", "upper back", "quads", "hamstrings", "glutes", "front delts", "biceps", "triceps", "abs")
    val quickEquip = listOf("body weight", "dumbbell", "barbell", "kettlebell", "cable", "band", "leverage machine")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (existing == null) tr("Create custom exercise", "Crear ejercicio personalizado") else tr("Edit custom exercise", "Editar ejercicio"),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(tr("Exercise name", "Nombre del ejercicio")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Text(tr("Body part", "Zona corporal"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExerciseCatalogRepository.BODY_PARTS.forEach { bp ->
                    val sel = bp == bodyPart
                    Surface(
                        onClick = { bodyPart = bp },
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) accentContainer else SurfaceElevated
                    ) {
                        Text(
                            text = ExerciseLocalization.bodyPart(bp, isEs),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (sel) accent else TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Text(tr("Target muscle", "Músculo objetivo"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickMuscles.forEach { m ->
                    val sel = m.equals(target, ignoreCase = true)
                    Surface(
                        onClick = { target = m },
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) accentContainer else SurfaceElevated
                    ) {
                        Text(
                            text = ExerciseLocalization.targetMuscle(m, isEs),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) accent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            OutlinedTextField(
                value = target,
                onValueChange = { target = it },
                label = { Text(tr("Target muscle", "Músculo objetivo")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(tr("Equipment", "Equipo"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickEquip.forEach { eq ->
                    val sel = eq.equals(equipment, ignoreCase = true)
                    Surface(
                        onClick = {
                            equipment = eq
                            if (eq == "body weight") isBw = true
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (sel) accentContainer else SurfaceElevated
                    ) {
                        Text(
                            text = ExerciseLocalization.equipment(eq, isEs),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (sel) accent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            OutlinedTextField(
                value = equipment,
                onValueChange = { equipment = it },
                label = { Text(tr("Equipment", "Equipo")) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(tr("Tracking mode", "Modo de registro"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            SegmentedPillToggle(
                options = listOf(tr("Weight & Reps", "Peso y Reps"), tr("Timed Hold", "Por tiempo")),
                selectedIndex = if (mode == "time") 1 else 0,
                onSelect = { idx -> mode = if (idx == 1) "time" else "reps" }
            )

            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text(tr("Notes / form cues (optional)", "Notas / técnica (opcional)")) },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("Bodyweight exercise", "Ejercicio con peso corporal"), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Switch(
                    checked = isBw,
                    onCheckedChange = { isBw = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("Unilateral / Per side", "Unilateral / Por lado"), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Switch(
                    checked = isPerSide,
                    onCheckedChange = { isPerSide = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                )
            }

            Text(tr("Progression links (optional)", "Vínculos de progresión (opcional)"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    onClick = { pickingLinkKind = "easier" },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(tr("Easier step", "Nivel más fácil"), style = MaterialTheme.typography.labelSmall, color = AmberAccent)
                        Text(
                            text = easierId?.let { exerciseMap[it]?.let { item -> ExerciseLocalization.exerciseName(item, isEs) } } ?: tr("Tap to pick", "Toca para elegir"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Surface(
                    onClick = { pickingLinkKind = "harder" },
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(tr("Harder step", "Nivel más difícil"), style = MaterialTheme.typography.labelSmall, color = accent)
                        Text(
                            text = harderId?.let { exerciseMap[it]?.let { item -> ExerciseLocalization.exerciseName(item, isEs) } } ?: tr("Tap to pick", "Toca para elegir"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(tr("Demo photo or GIF (optional)", "Foto o GIF de demostración (opcional)"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            val previewFile = remember(customMediaPath) {
                customMediaPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
            }
            if (previewFile != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(previewFile).build(),
                        imageLoader = gifImageLoader,
                        contentDescription = tr("Custom exercise media preview", "Vista previa del ejercicio"),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp)
                    )
                    IconButton(
                        onClick = { customMediaPath = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.65f))
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr("Remove media", "Quitar imagen"),
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    mediaPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !isCopyingMedia,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_custom_exercise_media_button")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = when {
                        isCopyingMedia -> tr("Importing media…", "Importando archivo…")
                        previewFile != null -> tr("Change photo / GIF", "Cambiar foto / GIF")
                        else -> tr("Attach photo or animated GIF", "Adjuntar foto o GIF animado")
                    },
                    color = TextPrimary
                )
            }

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(name, bodyPart, target, equipment, desc, isBw, mode, isPerSide, easierId, harderId, customMediaPath)
                    }
                },
                enabled = name.isNotBlank() && !isCopyingMedia,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (existing == null) tr("Save exercise", "Guardar ejercicio") else tr("Update exercise", "Actualizar ejercicio"))
            }
        }
    }

    pickingLinkKind?.let { kind ->
        ExercisePickerModal(
            allExercises = allExercises,
            title = if (kind == "easier") tr("Pick easier variation", "Elegir variante más fácil") else tr("Pick harder variation", "Elegir variante más difícil"),
            onDismiss = { pickingLinkKind = null },
            onSelect = { chosen ->
                if (kind == "easier") easierId = chosen.id else harderId = chosen.id
                pickingLinkKind = null
            }
        )
    }
}
