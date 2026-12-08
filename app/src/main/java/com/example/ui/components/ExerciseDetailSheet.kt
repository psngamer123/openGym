package com.example.ui.components

import android.content.Intent
import android.net.Uri
import android.widget.Toast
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseItem
import com.example.data.model.ExercisePlateLoadingMode
import com.example.data.model.ExercisePreference
import com.example.data.model.WeightUnit
import com.example.domain.ExerciseLocalization
import com.example.domain.ExerciseMediaCatalog
import com.example.domain.ExerciseProgressionCatalog
import com.example.domain.LocalMediaStore
import com.example.domain.PlateCalculator
import com.example.domain.ProgressionEngine
import com.example.domain.UnitFormatter
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.JetBrainsMonoFamily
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

private val YouTubeRed = Color(0xFFFF3B30)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailModalSheet(
    exercise: ExerciseItem,
    uiState: HomeUiState,
    onDismiss: () -> Unit,
    onSwitchExercise: (ExerciseItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onAddToPlan: (ExerciseItem) -> Unit,
    onUpdatePreference: (String, (ExercisePreference) -> ExercisePreference) -> Unit,
    onClearCustomMedia: (String) -> Unit,
    onEditCustom: (ExerciseItem) -> Unit,
    onDeleteCustom: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    val pref = uiState.settings.exercisePreferences[exercise.id] ?: ExercisePreference()
    val effectiveUnit = pref.unitOverride ?: uiState.settings.unit
    val activeGym = uiState.settings.activeGym
    val effectiveLoadingMode = PlateCalculator.resolveLoadingMode(exercise.eq, pref)
    val effectiveBaseWeightKg = PlateCalculator.resolveBaseWeightKg(exercise.eq, pref, activeGym.barWeightKg)
    val isFav = exercise.id in uiState.settings.favoriteExerciseIds

    val inPlanRoutines = remember(exercise.id, uiState.routines) {
        uiState.routines.filter { r -> r.exercises.any { it.exerciseId == exercise.id } }
    }
    val history = remember(exercise.id, uiState.workouts) {
        ProgressionEngine.historyStatsFor(exercise.id, uiState.workouts)
    }
    val recentSessions = remember(exercise.id, uiState.workouts) {
        uiState.workouts
            .sortedByDescending { it.startTimeMs }
            .mapNotNull { w ->
                val matched = w.entries.firstOrNull { it.exerciseId == exercise.id } ?: return@mapNotNull null
                val doneSets = matched.sets.filter { it.done && !it.isWarmup }
                if (doneSets.isEmpty()) null else Triple(w.dateIso, w.routineName, doneSets)
            }
            .take(5)
    }
    val variationPath = remember(exercise.id, uiState.exercises, isEs) {
        ExerciseProgressionCatalog.getVariationPath(exercise, uiState.exerciseMap, uiState.exercises, isEs)
    }

    var showEnlargedMuscleSheet by remember(exercise.id) { mutableStateOf(false) }
    var isSavingMedia by remember(exercise.id) { mutableStateOf(false) }
    var pendingCaptureFile by remember(exercise.id) { mutableStateOf<File?>(null) }
    var pendingCaptureIsVideo by remember(exercise.id) { mutableStateOf(false) }
    var baseWeightInput by remember(exercise.id, pref.baseWeightKg, effectiveUnit) {
        val displayVal = pref.baseWeightKg ?: effectiveBaseWeightKg
        mutableStateOf(UnitFormatter.formatWeightNumber(displayVal, effectiveUnit))
    }
    var personalNoteDraft by remember(exercise.id, pref.personalNote) {
        mutableStateOf(pref.personalNote)
    }

    val effectiveMediaPath = pref.customMediaPath?.takeIf { it.isNotBlank() } ?: exercise.customMediaPath
    val effectiveMediaIsVideo = pref.customMediaIsVideo || LocalMediaStore.isVideoPath(effectiveMediaPath)
    val hasCustomMedia = remember(effectiveMediaPath) {
        effectiveMediaPath?.takeIf { it.isNotBlank() }?.let { File(it).exists() } == true
    }

    val detailMuscleStates = remember(exercise.id) {
        buildMuscleStatesForExercises(listOf(exercise.tg), listOf(exercise.bp), exercise.sec)
    }
    val detailBreakdown = remember(exercise.id) {
        val primary = listOf(
            MuscleSetBreakdown(
                exercise.tg.lowercase().ifBlank { exercise.bp.lowercase() },
                workedSets = 1,
                plannedSets = 1,
                isSecondary = false
            )
        )
        val secondary = exercise.sec
            .map { it.lowercase().trim() }
            .filter { it.isNotBlank() && !it.equals(exercise.tg, ignoreCase = true) }
            .distinct()
            .map { MuscleSetBreakdown(it, workedSets = 0, plannedSets = 1, isSecondary = true) }
        primary + secondary
    }

    // Zero-permission Android Photo Picker supporting photos, GIFs, and short videos
    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingMedia = true
            scope.launch {
                val saved = LocalMediaStore.copyPickerUriDetailed(
                    context = context,
                    sourceUri = uri,
                    subDir = LocalMediaStore.DIR_CUSTOM_EXERCISE_MEDIA,
                    prefix = "ex_${exercise.id}"
                )
                if (saved != null) {
                    val oldPath = pref.customMediaPath
                    onUpdatePreference(exercise.id) { current ->
                        current.copy(
                            customMediaPath = saved.absolutePath,
                            customMediaIsVideo = saved.isVideo
                        )
                    }
                    if (!oldPath.isNullOrBlank() && oldPath != saved.absolutePath) {
                        LocalMediaStore.deleteFileQuietly(oldPath)
                    }
                }
                isSavingMedia = false
            }
        }
    }

    // Zero-permission system Camera Photo Capture via FileProvider
    val cameraPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCaptureFile
        pendingCaptureFile = null
        if (success && file != null && file.exists() && file.length() > 0L) {
            val oldPath = pref.customMediaPath
            onUpdatePreference(exercise.id) { current ->
                current.copy(customMediaPath = file.absolutePath, customMediaIsVideo = false)
            }
            if (!oldPath.isNullOrBlank() && oldPath != file.absolutePath) {
                LocalMediaStore.deleteFileQuietly(oldPath)
            }
        } else {
            LocalMediaStore.deleteFileQuietly(file?.absolutePath)
        }
    }

    // Zero-permission system Camera Video Capture via FileProvider
    val cameraVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val file = pendingCaptureFile
        pendingCaptureFile = null
        if (success && file != null && file.exists() && file.length() > 0L) {
            val oldPath = pref.customMediaPath
            onUpdatePreference(exercise.id) { current ->
                current.copy(customMediaPath = file.absolutePath, customMediaIsVideo = true)
            }
            if (!oldPath.isNullOrBlank() && oldPath != file.absolutePath) {
                LocalMediaStore.deleteFileQuietly(oldPath)
            }
        } else {
            LocalMediaStore.deleteFileQuietly(file?.absolutePath)
        }
    }

    fun launchCamera(isVideo: Boolean) {
        val created = LocalMediaStore.createCameraCaptureFile(
            context = context,
            isVideo = isVideo,
            prefix = "ex_${exercise.id}"
        )
        if (created == null) {
            Toast.makeText(
                context,
                if (isEs) "No se pudo preparar la cámara" else "Could not prepare camera",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val (file, uri) = created
        pendingCaptureFile = file
        pendingCaptureIsVideo = isVideo
        val launched = runCatching {
            if (isVideo) cameraVideoLauncher.launch(uri) else cameraPhotoLauncher.launch(uri)
        }
        if (launched.isFailure) {
            pendingCaptureFile = null
            LocalMediaStore.deleteFileQuietly(file.absolutePath)
            Toast.makeText(
                context,
                if (isEs) "No hay aplicación de cámara disponible; usa Galería" else "No camera app available; use Gallery instead",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.93f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Header: Name, Favorite, Primary + Secondary Muscles, Equipment, Interactive Body Map
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = ExerciseLocalization.exerciseName(exercise, isEs),
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                IconButton(onClick = { onToggleFavorite(exercise.id) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Star else Icons.Filled.StarBorder,
                                        contentDescription = tr("Favorite", "Favorito"),
                                        tint = if (isFav) AmberAccent else TextSecondary
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                TagBadge(
                                    ExerciseLocalization.targetMuscle(exercise.tg, isEs),
                                    containerColor = accentContainer,
                                    contentColor = accent
                                )
                                TagBadge(ExerciseLocalization.equipment(exercise.eq, isEs))
                                exercise.sec.take(3).forEach { secMuscle ->
                                    TagBadge(
                                        text = ExerciseLocalization.targetMuscle(secMuscle, isEs),
                                        containerColor = SurfaceHighest,
                                        contentColor = TextSecondary
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            onClick = { showEnlargedMuscleSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                .testTag("exercise_detail_muscle_map_button")
                        ) {
                            BodyMapCanvas(
                                muscleStates = detailMuscleStates,
                                modifier = Modifier
                                    .padding(horizontal = 4.dp, vertical = 3.dp)
                                    .size(width = 76.dp, height = 64.dp)
                            )
                        }
                    }
                }

                // 2. Real-Person White-Studio Animated Demo (or User's Photo / GIF / Video)
                item {
                    ExerciseAnimatedDemoCard(
                        exercise = exercise,
                        overrideMediaPath = effectiveMediaPath,
                        overrideMediaIsVideo = effectiveMediaIsVideo,
                        height = 248.dp
                    )
                }

                // 3. Original openGym Quick Actions: "Add to my plan" + "Watch on YouTube"
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onAddToPlan(exercise) },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("exercise_add_to_plan_button")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr("Add to my plan", "Añadir a mi plan"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    val url = ExerciseMediaCatalog.buildYouTubeSearchUrl(exercise, isEs)
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        Toast.makeText(
                                            context,
                                            if (isEs) "No se pudo abrir YouTube" else "Could not open YouTube",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("exercise_watch_youtube_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PlayCircleFilled,
                                    contentDescription = null,
                                    tint = YouTubeRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = tr("YouTube", "Ver en YouTube"),
                                    color = TextPrimary,
                                    maxLines = 1
                                )
                                Spacer(Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = null,
                                    tint = TextSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        if (inPlanRoutines.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = accent,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = tr("In your plan:", "En tu plan:"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                inPlanRoutines.forEach { routine ->
                                    TagBadge(
                                        text = routine.name,
                                        containerColor = accentContainer,
                                        contentColor = accent
                                    )
                                }
                            }
                        }
                    }
                }

                // 4. Original openGym "Take your own photo or video" card (available on EVERY exercise!)
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = tr("Take your own photo or video", "Tomar tu foto o video"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = tr(
                                            "Replace the demo with your own gym machine or form clip (private on device)",
                                            "Usa tu propia foto, GIF o video de tu máquina o técnica (solo en tu dispositivo)"
                                        ),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (hasCustomMedia) {
                                    IconButton(
                                        onClick = { onClearCustomMedia(exercise.id) },
                                        modifier = Modifier.testTag("exercise_clear_custom_media_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Restore,
                                            contentDescription = tr("Restore default demo", "Restaurar demo original"),
                                            tint = AmberAccent
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    onClick = { launchCamera(isVideo = false) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceCard,
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                        .testTag("exercise_take_photo_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.CameraAlt, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(tr("Photo", "Foto"), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                    }
                                }
                                Surface(
                                    onClick = { launchCamera(isVideo = true) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceCard,
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                        .testTag("exercise_record_video_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.Videocam, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(tr("Video", "Video"), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                                    }
                                }
                                Surface(
                                    onClick = {
                                        if (!isSavingMedia) {
                                            galleryPicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = SurfaceCard,
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                        .testTag("exercise_pick_gallery_media_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = if (isSavingMedia) tr("Saving…", "Guardando…") else tr("Gallery", "Galería"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 5. Original openGym Per-Exercise Equipment & Weight Configuration:
                //    Weight unit · Plate loading · Base weight · Stack step · Personal note
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Text(
                                    text = tr("Exercise setup", "Configuración del ejercicio"),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = TextPrimary
                                )
                            }

                            // 5a. Weight Unit ("Unidad de peso")
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = tr("Weight unit", "Unidad de peso"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                val selectedUnitIdx = when (pref.unitOverride) {
                                    null -> 0
                                    WeightUnit.KG -> 1
                                    WeightUnit.LB -> 2
                                }
                                SegmentedPillToggle(
                                    options = listOf(
                                        "${tr("Default", "Predet.")} (${uiState.settings.unit.label})",
                                        "kg",
                                        "lb"
                                    ),
                                    selectedIndex = selectedUnitIdx,
                                    onSelect = { idx ->
                                        val nextUnit = when (idx) {
                                            1 -> WeightUnit.KG
                                            2 -> WeightUnit.LB
                                            else -> null
                                        }
                                        onUpdatePreference(exercise.id) { it.copy(unitOverride = nextUnit) }
                                    }
                                )
                            }

                            // 5b. Plate Loading ("Carga de discos")
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = tr("Plate loading", "Carga de discos"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ExercisePlateLoadingMode.entries.forEach { modeOption ->
                                        val isSelected = pref.plateLoadingMode == modeOption
                                        val label = if (modeOption == ExercisePlateLoadingMode.AUTO) {
                                            "${modeOption.displayLabel(isEs)} (${effectiveLoadingMode.displayLabel(isEs)})"
                                        } else {
                                            modeOption.displayLabel(isEs)
                                        }
                                        Surface(
                                            onClick = {
                                                onUpdatePreference(exercise.id) {
                                                    it.copy(plateLoadingMode = modeOption)
                                                }
                                            },
                                            shape = CircleShape,
                                            color = if (isSelected) accentContainer else SurfaceCard,
                                            modifier = Modifier.border(
                                                1.dp,
                                                if (isSelected) accent else BorderSubtle,
                                                CircleShape
                                            )
                                        ) {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) accent else TextPrimary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            // 5c. Base Weight ("Peso base") — for Barbell, Single-side, or Weight Stack
                            if (effectiveLoadingMode == ExercisePlateLoadingMode.BARBELL ||
                                effectiveLoadingMode == ExercisePlateLoadingMode.SINGLE_SIDE ||
                                effectiveLoadingMode == ExercisePlateLoadingMode.WEIGHT_STACK
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = tr("Base weight (bar / carriage)", "Peso base (barra / carro)"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = if (effectiveBaseWeightKg <= 0.01) {
                                                tr("No bar (0)", "Sin barra (0)")
                                            } else {
                                                UnitFormatter.formatWeight(effectiveBaseWeightKg, effectiveUnit)
                                            },
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                    }

                                    val presetsKg = listOf(0.0, 10.0, 15.0, 20.0, 25.0, 45.0)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        presetsKg.forEach { presetKg ->
                                            val isSelected = kotlin.math.abs(effectiveBaseWeightKg - presetKg) < 0.25
                                            val chipText = if (presetKg == 0.0) {
                                                tr("No bar", "Sin barra")
                                            } else {
                                                UnitFormatter.formatWeight(presetKg, effectiveUnit)
                                            }
                                            Surface(
                                                onClick = {
                                                    baseWeightInput = UnitFormatter.formatWeightNumber(presetKg, effectiveUnit)
                                                    onUpdatePreference(exercise.id) {
                                                        it.copy(baseWeightKg = presetKg)
                                                    }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isSelected) accentContainer else SurfaceCard,
                                                modifier = Modifier.border(
                                                    1.dp,
                                                    if (isSelected) accent else BorderSubtle,
                                                    RoundedCornerShape(10.dp)
                                                )
                                            ) {
                                                Text(
                                                    text = chipText,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (isSelected) accent else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = baseWeightInput,
                                            onValueChange = { raw ->
                                                baseWeightInput = raw
                                                val parsed = raw.replace(",", ".").toDoubleOrNull()
                                                if (parsed != null && parsed >= 0.0) {
                                                    val asKg = UnitFormatter.fromDisplayWeight(parsed, effectiveUnit)
                                                    onUpdatePreference(exercise.id) { it.copy(baseWeightKg = asKg) }
                                                }
                                            },
                                            label = {
                                                Text("${tr("Custom base weight", "Peso base personalizado")} (${effectiveUnit.label})")
                                            },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = accent,
                                                unfocusedBorderColor = BorderSubtle,
                                                focusedContainerColor = SurfaceCard,
                                                unfocusedContainerColor = SurfaceCard,
                                                focusedTextColor = TextPrimary,
                                                unfocusedTextColor = TextPrimary
                                            ),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            // 5d. Stack Step (when Weight Stack is active)
                            if (effectiveLoadingMode == ExercisePlateLoadingMode.WEIGHT_STACK) {
                                val currentStep = pref.stackStepKg ?: 5.0
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = tr("Weight stack step", "Salto de la pila de pesas"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf(2.5, 5.0, 7.5, 10.0).forEach { stepKg ->
                                            val sel = kotlin.math.abs(currentStep - stepKg) < 0.1
                                            Surface(
                                                onClick = {
                                                    onUpdatePreference(exercise.id) { it.copy(stackStepKg = stepKg) }
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (sel) accentContainer else SurfaceCard,
                                                modifier = Modifier.border(
                                                    1.dp,
                                                    if (sel) accent else BorderSubtle,
                                                    RoundedCornerShape(10.dp)
                                                )
                                            ) {
                                                Text(
                                                    text = "+${UnitFormatter.formatWeight(stepKg, effectiveUnit)}",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = if (sel) accent else TextPrimary,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Live plate loading preview pill
                            val sampleTargetKg = when {
                                history.bestWeightKg > effectiveBaseWeightKg -> history.bestWeightKg
                                effectiveBaseWeightKg > 0.0 -> effectiveBaseWeightKg + 20.0
                                else -> 30.0
                            }
                            val sampleBreakdown = PlateCalculator.calculateForExercise(
                                targetTotalKg = sampleTargetKg,
                                equipment = exercise.eq,
                                preference = pref,
                                gymBarWeightKg = activeGym.barWeightKg,
                                ownedPlatesKg = activeGym.ownedPlatesKg,
                                unit = effectiveUnit
                            )
                            if (sampleBreakdown != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceCard,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${tr("Preview", "Ejemplo")} (${UnitFormatter.formatWeight(sampleTargetKg, effectiveUnit)})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                        Text(
                                            text = PlateCalculator.formatCompact(sampleBreakdown, effectiveUnit, isEs),
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            color = accent
                                        )
                                    }
                                }
                            }

                            // 5e. Personal Exercise Note
                            OutlinedTextField(
                                value = personalNoteDraft,
                                onValueChange = { next ->
                                    personalNoteDraft = next
                                    onUpdatePreference(exercise.id) { it.copy(personalNote = next) }
                                },
                                label = { Text(tr("Personal note (seat height, grip, cue…)", "Nota personal (asiento, agarre, técnica…)")) },
                                maxLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = accent,
                                    unfocusedBorderColor = BorderSubtle,
                                    focusedContainerColor = SurfaceCard,
                                    unfocusedContainerColor = SurfaceCard,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 6. Progression Variations Ladder
                if (variationPath.steps.size >= 2) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = variationPath.ladderTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = tr("Too hard or too easy? Tap any step to switch level:", "¿Demasiado duro o fácil? Toca un nivel:"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    variationPath.steps.forEachIndexed { idx, stepItem ->
                                        val isCurrent = stepItem.id == exercise.id
                                        val isEasier = idx < variationPath.currentIndex
                                        Surface(
                                            onClick = { if (!isCurrent) onSwitchExercise(stepItem) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = when {
                                                isCurrent -> accent
                                                isEasier -> AmberContainer
                                                else -> SurfaceHighest
                                            },
                                            modifier = Modifier.border(
                                                1.dp,
                                                if (isCurrent) accent else BorderSubtle,
                                                RoundedCornerShape(10.dp)
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (isEasier) {
                                                    Icon(Icons.Filled.ArrowDownward, contentDescription = tr("Easier", "Más fácil"), tint = AmberAccent, modifier = Modifier.size(13.dp))
                                                } else if (!isCurrent) {
                                                    Icon(Icons.Filled.ArrowUpward, contentDescription = tr("Harder", "Más difícil"), tint = accent, modifier = Modifier.size(13.dp))
                                                }
                                                Text(
                                                    text = ExerciseLocalization.exerciseName(stepItem, isEs),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = when {
                                                        isCurrent -> onAccent
                                                        isEasier -> AmberAccent
                                                        else -> TextPrimary
                                                    }
                                                )
                                            }
                                        }
                                        if (idx < variationPath.steps.lastIndex) {
                                            Icon(
                                                Icons.AutoMirrored.Filled.ArrowForward,
                                                contentDescription = null,
                                                tint = TextSecondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 7. Personal Records & Recent Session History for this Exercise
                if (history.bestWeightKg > 0.0 || history.bestE1rmKg > 0.0 || recentSessions.isNotEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(tr("Heaviest", "Máximo"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text(UnitFormatter.formatWeight(history.bestWeightKg, effectiveUnit), style = MaterialTheme.typography.titleMedium, color = accent)
                                    }
                                    Column {
                                        Text(tr("Best est. 1RM", "Mejor 1RM est."), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text(UnitFormatter.formatWeight(history.bestE1rmKg, effectiveUnit), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    }
                                    Column {
                                        Text(tr("Last logged", "Última vez"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                        Text(history.lastDateIso ?: "—", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    }
                                }
                                if (recentSessions.isNotEmpty()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = tr("Recent sessions", "Sesiones recientes"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = TextSecondary
                                        )
                                        recentSessions.forEach { (dateIso, routineName, sets) ->
                                            val summary = sets.joinToString(" · ") { s ->
                                                if (s.sec > 0 && s.reps == 0) "${s.sec}s"
                                                else "${UnitFormatter.formatWeightNumber(s.weightKg, effectiveUnit)}×${s.reps}"
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "$dateIso · $routineName",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(
                                                    text = summary,
                                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                                    color = TextPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 8. Description & Step-by-step Instructions
                exercise.desc?.let { desc ->
                    item {
                        Text(desc, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }

                if (exercise.inst.isNotEmpty()) {
                    item {
                        Text(tr("Instructions", "Instrucciones"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    items(exercise.inst.size) { idx ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Text("${idx + 1}.", style = MaterialTheme.typography.labelLarge, color = accent, modifier = Modifier.width(24.dp))
                            Text(exercise.inst[idx], style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }
                }

                // 9. Edit / Delete for custom exercises
                if (exercise.isCustom) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onEditCustom(exercise) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Edit, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Edit", "Editar"), color = TextPrimary)
                            }
                            OutlinedButton(
                                onClick = { onDeleteCustom(exercise.id) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = null, tint = RoseRed, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Delete", "Eliminar"), color = RoseRed)
                            }
                        }
                    }
                }
            }

            if (uiState.settings.moduleHealth) {
                ExerciseCoachBottomBar(
                    exercise = exercise,
                    mode = exercise.defaultMode,
                    settings = uiState.settings,
                    bodyWeights = uiState.bodyWeights,
                    allExercises = uiState.exercises,
                    exerciseMap = uiState.exerciseMap,
                    onSwapToSafeAlternative = onSwitchExercise
                )
            }
        }
    }

    if (showEnlargedMuscleSheet) {
        SessionMuscleMapSheet(
            title = ExerciseLocalization.exerciseName(exercise, isEs),
            muscleStates = detailMuscleStates,
            breakdown = detailBreakdown,
            isLiveSession = false,
            onDismiss = { showEnlargedMuscleSheet = false }
        )
    }
}
