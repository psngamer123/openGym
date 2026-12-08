package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseItem
import com.example.data.model.GymProfile
import com.example.data.model.Routine
import com.example.data.model.TrainingMode
import com.example.data.model.WeightUnit
import com.example.domain.DecodedRoutineShare
import com.example.domain.RoutineShareEngine
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineShareSheet(
    initialRoutine: Routine?,
    allRoutines: List<Routine>,
    schedule: Map<Int, List<String>>,
    trainingMode: TrainingMode,
    exerciseMap: Map<String, ExerciseItem>,
    gym: GymProfile,
    unit: WeightUnit,
    reminderHour: Int,
    reminderMinute: Int,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    // 0 = single routine, 1 = full weekly plan
    var scopeIndex by remember(initialRoutine?.id) {
        mutableIntStateOf(if (initialRoutine != null) 0 else 1)
    }
    var copiedFeedback by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    val targetRoutines = remember(scopeIndex, initialRoutine, allRoutines) {
        if (scopeIndex == 0 && initialRoutine != null) listOf(initialRoutine) else allRoutines
    }
    val shareTitle = remember(scopeIndex, initialRoutine, allRoutines, isEs) {
        if (scopeIndex == 0 && initialRoutine != null) {
            initialRoutine.name
        } else {
            if (isEs) "Plan Semanal (${allRoutines.size} rutinas)" else "Weekly Plan (${allRoutines.size} routines)"
        }
    }
    val shareCode = remember(scopeIndex, initialRoutine, allRoutines, schedule, exerciseMap) {
        if (scopeIndex == 0 && initialRoutine != null) {
            RoutineShareEngine.encodeRoutine(initialRoutine, exerciseMap)
        } else {
            RoutineShareEngine.encodePlan(allRoutines, schedule, exerciseMap)
        }
    }
    val qrBitmap = remember(shareCode) {
        runCatching { RoutineShareEngine.renderQrBitmap(shareCode, 640).asImageBitmap() }.getOrNull()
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.QrCode2, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Text(
                    text = tr("Share & Export Routine", "Compartir y Exportar Rutina"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }

            if (initialRoutine != null && allRoutines.size > 1) {
                SegmentedPillToggle(
                    options = listOf(
                        tr("This routine", "Esta rutina"),
                        tr("Full plan (${allRoutines.size})", "Plan completo (${allRoutines.size})")
                    ),
                    selectedIndex = scopeIndex,
                    onSelect = {
                        scopeIndex = it
                        copiedFeedback = false
                        statusMessage = null
                    }
                )
            }

            // QR Card preview
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderSubtle, RoundedCornerShape(18.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = shareTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (qrBitmap != null) {
                        Box(
                            modifier = Modifier
                                .size(216.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = qrBitmap,
                                contentDescription = tr("Routine QR code", "Código QR de rutina"),
                                modifier = Modifier.size(196.dp)
                            )
                        }
                    }
                    Text(
                        text = shareCode.take(44) + if (shareCode.length > 44) "…" else "",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            statusMessage?.let { msg ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = accent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        RoutineShareEngine.shareQrImage(context, shareTitle, shareCode, isEs)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("share_qr_png_button")
                ) {
                    Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Share QR", "Compartir QR"), fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cb?.setPrimaryClip(ClipData.newPlainText("openGym Routine Code", shareCode))
                        copiedFeedback = true
                        statusMessage = if (isEs) "Código OG1 copiado al portapapeles." else "OG1 code copied to clipboard."
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("copy_og1_code_button")
                ) {
                    Icon(
                        imageVector = if (copiedFeedback) Icons.Filled.Check else Icons.Filled.ContentCopy,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (copiedFeedback) tr("Copied", "Copiado") else tr("Copy code", "Copiar código"),
                        color = TextPrimary
                    )
                }
            }

            // Printable PDF & Calendar ICS exports
            Text(
                text = tr("Print & Calendar Exports", "Hoja imprimible y Calendario"),
                style = MaterialTheme.typography.labelLarge,
                color = TextSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        val ok = RoutineShareEngine.generateAndShareRoutinePdf(
                            context = context,
                            routines = targetRoutines,
                            exerciseMap = exerciseMap,
                            gym = gym,
                            unit = unit,
                            isEs = isEs
                        )
                        statusMessage = if (ok) {
                            if (isEs) "Hoja A4 PDF lista para imprimir o compartir." else "A4 PDF sheet ready to print or share."
                        } else {
                            if (isEs) "No se pudo generar el PDF." else "Could not generate PDF."
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_pdf_button")
                ) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Printable PDF", "PDF imprimible"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        val ok = RoutineShareEngine.exportAndShareIcs(
                            context = context,
                            routines = allRoutines,
                            schedule = schedule,
                            trainingMode = trainingMode,
                            exerciseMap = exerciseMap,
                            reminderHour = reminderHour,
                            reminderMinute = reminderMinute,
                            isEs = isEs
                        )
                        statusMessage = if (ok) {
                            if (isEs) "Calendario .ics listo para Google Calendar." else "Calendar .ics ready for Google Calendar."
                        } else {
                            if (isEs) "No se pudo crear el archivo .ics." else "Could not generate .ics file."
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("export_ics_button")
                ) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Calendar .ics", "Calendario .ics"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineImportSheet(
    allExercises: List<ExerciseItem>,
    onDismiss: () -> Unit,
    onImportDecoded: (DecodedRoutineShare, replaceSchedule: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var rawInput by remember { mutableStateOf("") }
    var replaceSchedule by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }

    val decodedResult = remember(rawInput, allExercises) {
        if (rawInput.isBlank()) null
        else RoutineShareEngine.decode(rawInput, allExercises)
    }

    // Zero-permission Android Photo Picker to decode a saved QR screenshot or shared QR card
    val pickQrPhotoLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val decoded = withContext(Dispatchers.IO) {
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)
                    }?.let { bmp ->
                        RoutineShareEngine.decodeQrFromBitmap(bmp)
                    }
                }.getOrNull()
            }
            if (decoded != null) {
                rawInput = decoded
                scanError = null
            } else {
                scanError = if (isEs) {
                    "No se detectó un código QR válido en esa imagen."
                } else {
                    "No valid QR code found in the selected image."
                }
            }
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
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Text(
                    text = tr("Import Shared Routine", "Importar Rutina Compartida"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }
            Text(
                text = tr(
                    "Paste an OG1:... share code or pick a QR image from your gallery.",
                    "Pega un código OG1:... o elige una imagen QR desde tu galería."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        pickQrPhotoLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("pick_qr_image_button")
                ) {
                    Icon(Icons.Filled.QrCodeScanner, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Scan QR image", "Leer imagen QR"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        val clip = cb?.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
                        if (clip.isNotBlank()) {
                            rawInput = clip.trim()
                            scanError = null
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("paste_og1_code_button")
                ) {
                    Icon(Icons.Filled.ContentPaste, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Paste code", "Pegar código"), color = TextPrimary)
                }
            }

            OutlinedTextField(
                value = rawInput,
                onValueChange = {
                    rawInput = it
                    scanError = null
                },
                label = { Text(tr("OG1:... routine code", "Código OG1:... de rutina")) },
                placeholder = { Text("OG1:H4sI...") },
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 72.dp)
                    .testTag("import_og1_input")
            )

            scanError?.let { err ->
                Text(text = err, style = MaterialTheme.typography.bodySmall, color = RoseRed)
            }

            decodedResult?.onFailure {
                Text(
                    text = tr(
                        "Invalid code. Check that you copied the full OG1:... text.",
                        "Código inválido. Verifica que hayas copiado el texto OG1:... completo."
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = RoseRed
                )
            }

            decodedResult?.getOrNull()?.let { decoded ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accentContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isEs) {
                                "Listo para importar: ${decoded.routines.size} rutina(s)"
                            } else {
                                "Ready to import: ${decoded.routines.size} routine(s)"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        decoded.routines.forEach { r ->
                            Text(
                                text = "• ${r.name} (${r.exercises.size} ${tr("exercises", "ejercicios")} · ${r.exercises.sumOf { it.sets }} ${tr("sets", "series")})",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                    }
                }

                if (decoded.schedule != null && decoded.schedule.values.any { it.isNotEmpty() }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = tr("Apply weekly schedule", "Aplicar horario semanal"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = tr("Replaces assigned weekdays with this plan", "Reemplaza los días asignados con este plan"),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = replaceSchedule,
                            onCheckedChange = { replaceSchedule = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                        )
                    }
                }

                Button(
                    onClick = {
                        onImportDecoded(decoded, replaceSchedule)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_import_og1_button")
                ) {
                    Text(
                        text = tr("Import into my Plan", "Importar a mi Plan"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
