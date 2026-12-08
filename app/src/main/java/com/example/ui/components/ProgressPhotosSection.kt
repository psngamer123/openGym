package com.example.ui.components

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.ProgressPhotoAngle
import com.example.data.model.ProgressPhotoEntry
import com.example.data.model.WeightUnit
import com.example.domain.LocalMediaStore
import com.example.domain.UnitFormatter
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.roundToInt

/**
 * Progress Photos gallery + Before/After interactive comparison slider under Stats -> Body.
 * Uses Android's zero-permission Photo Picker (ActivityResultContracts.PickVisualMedia)
 * and copies selected photos into private app storage.
 */
@Composable
fun ProgressPhotosSection(
    photos: List<ProgressPhotoEntry>,
    todayIso: String,
    latestWeightKg: Double?,
    unit: WeightUnit,
    onSavePhoto: (dateIso: String, angle: ProgressPhotoAngle, filePath: String, displayWeight: Double?, notes: String) -> Unit,
    onDeletePhoto: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val scope = rememberCoroutineScope()

    var selectedAngleFilter by remember { mutableStateOf<ProgressPhotoAngle?>(null) }
    var pendingUri by remember { mutableStateOf<Uri?>(null) }
    var viewingPhoto by remember { mutableStateOf<ProgressPhotoEntry?>(null) }
    var showCompareDialog by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingUri = uri
        }
    }

    val filteredPhotos = remember(photos, selectedAngleFilter) {
        if (selectedAngleFilter == null) photos else photos.filter { it.angle == selectedAngleFilter }
    }

    OpenGymCard(modifier = modifier.testTag("progress_photos_section")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Progress photos", "Fotos de progreso"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            "Stored privately on your device · Compare over time",
                            "Guardadas en privado en tu dispositivo · Compara tu evolución"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("add_progress_photo_button")
                ) {
                    Icon(Icons.Filled.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Add photo", "Añadir foto"), maxLines = 1)
                }

                if (photos.size >= 2) {
                    OutlinedButton(
                        onClick = { showCompareDialog = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("compare_before_after_button")
                    ) {
                        Icon(Icons.Filled.Compare, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(tr("Before / After", "Antes / Después"), color = TextPrimary, maxLines = 1)
                    }
                }
            }

            if (photos.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AngleFilterPill(
                        label = "${tr("All", "Todas")} (${photos.size})",
                        selected = selectedAngleFilter == null,
                        onClick = { selectedAngleFilter = null }
                    )
                    ProgressPhotoAngle.entries.forEach { angle ->
                        val count = photos.count { it.angle == angle }
                        AngleFilterPill(
                            label = "${angle.displayLabel(isEs)} ($count)",
                            selected = selectedAngleFilter == angle,
                            onClick = {
                                selectedAngleFilter = if (selectedAngleFilter == angle) null else angle
                            }
                        )
                    }
                }
            }

            if (filteredPhotos.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PhotoLibrary,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (photos.isEmpty()) {
                                tr(
                                    "Add front, side, or back check-in photos to unlock the interactive Before/After slider.",
                                    "Añade fotos de frente, perfil o espalda para activar el comparador Antes/Después."
                                )
                            } else {
                                tr("No photos in this angle yet.", "Aún no hay fotos en este ángulo.")
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                // 3-column thumbnail grid (chunked rows inside LazyColumn item)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    filteredPhotos.chunked(3).forEach { rowPhotos ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowPhotos.forEach { photo ->
                                ProgressPhotoThumb(
                                    photo = photo,
                                    unit = unit,
                                    onClick = { viewingPhoto = photo },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(3 - rowPhotos.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Add Progress Photo metadata dialog after Photo Picker returns a URI
    pendingUri?.let { uri ->
        var chosenAngle by remember(uri) { mutableStateOf(ProgressPhotoAngle.FRONT) }
        var weightText by remember(uri, latestWeightKg, unit) {
            mutableStateOf(
                latestWeightKg?.let { UnitFormatter.formatWeightNumber(it, unit) } ?: ""
            )
        }
        var noteText by remember(uri) { mutableStateOf("") }
        var isSaving by remember(uri) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { if (!isSaving) pendingUri = null },
            containerColor = SurfaceCard,
            title = { Text(tr("Save progress photo", "Guardar foto de progreso"), color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(uri).build(),
                        contentDescription = tr("Selected progress photo", "Foto de progreso seleccionada"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceElevated)
                    )
                    Text(tr("Pose / angle", "Ángulo"), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ProgressPhotoAngle.entries.forEach { angle ->
                            val sel = chosenAngle == angle
                            Surface(
                                onClick = { chosenAngle = angle },
                                shape = RoundedCornerShape(10.dp),
                                color = if (sel) accentContainer else SurfaceElevated,
                                modifier = Modifier
                                    .weight(1f)
                                    .border(
                                        1.dp,
                                        if (sel) accent else BorderSubtle,
                                        RoundedCornerShape(10.dp)
                                    )
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                ) {
                                    Text(
                                        text = angle.displayLabel(isEs),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (sel) accent else TextPrimary
                                    )
                                }
                            }
                        }
                    }
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { weightText = it },
                        label = { Text("${tr("Weight (optional)", "Peso (opcional)")} (${unit.label})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        label = { Text(tr("Note (optional)", "Nota (opcional)")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    enabled = !isSaving,
                    onClick = {
                        isSaving = true
                        scope.launch {
                            val copiedPath = LocalMediaStore.copyPickerUriToPrivateStorage(
                                context = context,
                                sourceUri = uri,
                                subDir = LocalMediaStore.DIR_PROGRESS_PHOTOS,
                                prefix = chosenAngle.name.lowercase()
                            )
                            if (copiedPath != null) {
                                onSavePhoto(
                                    todayIso,
                                    chosenAngle,
                                    copiedPath,
                                    weightText.toDoubleOrNull(),
                                    noteText
                                )
                            }
                            isSaving = false
                            pendingUri = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(if (isSaving) tr("Saving…", "Guardando…") else tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSaving,
                    onClick = { pendingUri = null }
                ) {
                    Text(tr("Cancel", "Cancelar"), color = TextSecondary)
                }
            }
        )
    }

    // Fullscreen photo detail viewer
    viewingPhoto?.let { photo ->
        Dialog(
            onDismissRequest = { viewingPhoto = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = SurfaceCard,
                modifier = Modifier
                    .fillMaxWidth(0.94f)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${photo.angle.displayLabel(isEs)} · ${photo.dateIso}",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            photo.weightKg?.let { w ->
                                Text(
                                    text = UnitFormatter.formatWeight(w, unit),
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = accent
                                )
                            }
                        }
                        Row {
                            IconButton(
                                onClick = {
                                    onDeletePhoto(photo.id)
                                    viewingPhoto = null
                                }
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Delete photo", "Eliminar foto"), tint = RoseRed)
                            }
                            IconButton(onClick = { viewingPhoto = null }) {
                                Icon(Icons.Filled.Close, contentDescription = tr("Close", "Cerrar"), tint = TextSecondary)
                            }
                        }
                    }

                    AsyncImage(
                        model = ImageRequest.Builder(context).data(File(photo.filePath)).build(),
                        contentDescription = "${photo.angle.displayLabel(isEs)} ${photo.dateIso}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(360.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.Black)
                    )

                    if (photo.notes.isNotBlank()) {
                        Text(photo.notes, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                    }
                }
            }
        }
    }

    // Interactive Before / After Draggable Slider Dialog
    if (showCompareDialog && photos.size >= 2) {
        BeforeAfterCompareDialog(
            photos = filteredPhotos.ifEmpty { photos }.let { if (it.size >= 2) it else photos },
            unit = unit,
            onDismiss = { showCompareDialog = false }
        )
    }
}

@Composable
private fun AngleFilterPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) accentContainer else SurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else TextSecondary
        )
    }
}

@Composable
private fun ProgressPhotoThumb(
    photo: ProgressPhotoEntry,
    unit: WeightUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .aspectRatio(0.76f)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context).data(File(photo.filePath)).build(),
            contentDescription = "${photo.angle.displayLabel(isEs)} ${photo.dateIso}",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(5.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black.copy(alpha = 0.65f))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        ) {
            Text(
                text = photo.angle.displayLabel(isEs),
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1
            )
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color.Black.copy(alpha = 0.68f))
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Text(
                text = photo.dateIso.takeLast(5),
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = Color.White,
                maxLines = 1
            )
            photo.weightKg?.let { w ->
                Text(
                    text = UnitFormatter.formatWeight(w, unit),
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BeforeAfterCompareDialog(
    photos: List<ProgressPhotoEntry>,
    unit: WeightUnit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val density = LocalDensity.current

    // Ordered oldest -> newest for intuitive Before -> After selection
    val ordered = remember(photos) { photos.sortedBy { it.timestampMs } }
    var beforeIdx by remember(ordered) { mutableIntStateOf(0) }
    var afterIdx by remember(ordered) { mutableIntStateOf(ordered.lastIndex) }
    var splitFraction by remember { mutableFloatStateOf(0.5f) }
    var stageWidthPx by remember { mutableIntStateOf(1) }

    val beforePhoto = ordered[beforeIdx.coerceIn(ordered.indices)]
    val afterPhoto = ordered[afterIdx.coerceIn(ordered.indices)]

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCard,
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
                .testTag("before_after_dialog")
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = tr("Before / After Comparison", "Comparador Antes / Después"),
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = tr("Drag the center handle horizontally to compare", "Arrastra el deslizador horizontal para comparar"),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = tr("Close", "Cerrar"), tint = TextSecondary)
                    }
                }

                // Interactive split stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(350.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black)
                        .onSizeChanged { stageWidthPx = it.width.coerceAtLeast(1) }
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, dragAmount ->
                                change.consume()
                                val delta = dragAmount / stageWidthPx.toFloat()
                                splitFraction = (splitFraction + delta).coerceIn(0.05f, 0.95f)
                            }
                        }
                        .testTag("before_after_slider_stage")
                ) {
                    // Right / bottom layer: AFTER photo
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(File(afterPhoto.filePath)).build(),
                        contentDescription = tr("After photo", "Foto después"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Left / top clipped layer: BEFORE photo
                    AsyncImage(
                        model = ImageRequest.Builder(context).data(File(beforePhoto.filePath)).build(),
                        contentDescription = tr("Before photo", "Foto antes"),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                clipRect(right = size.width * splitFraction) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                    )

                    // Vertical split line
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val x = size.width * splitFraction
                        drawLine(
                            color = Color.White,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 4f
                        )
                    }

                    // Draggable handle pill centered on the divider
                    val handleSizePx = with(density) { 40.dp.toPx() }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .offset {
                                IntOffset(
                                    x = (stageWidthPx * splitFraction - handleSizePx / 2f).roundToInt(),
                                    y = 0
                                )
                            }
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .border(2.dp, Color.White, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SwapHoriz,
                            contentDescription = tr("Drag to compare", "Arrastra para comparar"),
                            tint = onAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    // Corner date + weight badges
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)) {
                            Text(tr("BEFORE", "ANTES"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = beforePhoto.dateIso,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = Color.White
                            )
                            beforePhoto.weightKg?.let { w ->
                                Text(
                                    text = UnitFormatter.formatWeight(w, unit),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = accent
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.72f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(tr("AFTER", "DESPUÉS"), style = MaterialTheme.typography.labelSmall, color = accent)
                            Text(
                                text = afterPhoto.dateIso,
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                color = Color.White
                            )
                            afterPhoto.weightKg?.let { w ->
                                Text(
                                    text = UnitFormatter.formatWeight(w, unit),
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                    color = accent
                                )
                            }
                        }
                    }
                }

                // Quick cycle selectors when > 2 photos exist
                if (ordered.size > 2) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { beforeIdx = (beforeIdx + 1) % ordered.size },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "${tr("Before", "Antes")}: ${beforePhoto.dateIso.takeLast(5)}",
                                color = TextPrimary,
                                maxLines = 1
                            )
                        }
                        OutlinedButton(
                            onClick = { afterIdx = (afterIdx + 1) % ordered.size },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                "${tr("After", "Después")}: ${afterPhoto.dateIso.takeLast(5)}",
                                color = accent,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
