package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.EffortScale
import com.example.data.model.ExerciseItem
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.ExerciseLocalization
import com.example.domain.UnitFormatter
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutHistoryEditorSheet(
    workout: WorkoutLog,
    unit: WeightUnit,
    effortScale: EffortScale,
    allExercises: List<ExerciseItem>,
    onDismiss: () -> Unit,
    onSave: (WorkoutLog) -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var routineName by remember(workout.id) { mutableStateOf(workout.routineName) }
    var dateIso by remember(workout.id) { mutableStateOf(workout.dateIso) }
    var durationMinText by remember(workout.id) {
        mutableStateOf((workout.durationSec / 60).coerceAtLeast(1).toString())
    }
    var notes by remember(workout.id) { mutableStateOf(workout.notes) }
    var entries by remember(workout.id) { mutableStateOf(workout.entries) }
    var showAddExercisePicker by remember { mutableStateOf(false) }

    val liveVolumeKg = remember(entries) {
        entries.sumOf { ex ->
            ex.sets.filter { it.done && !it.isWarmup }.sumOf { it.weightKg * it.reps }
        }
    }
    val liveWorkSets = remember(entries) {
        entries.sumOf { ex -> ex.sets.count { it.done && !it.isWarmup } }
    }

    fun shiftDate(days: Long) {
        val parsed = runCatching { LocalDate.parse(dateIso) }.getOrElse { LocalDate.now() }
        dateIso = parsed.plusDays(days).toString()
    }

    fun updateSet(exIdx: Int, setIdx: Int, transform: (LoggedSet) -> LoggedSet) {
        val next = entries.toMutableList()
        val ex = next.getOrNull(exIdx) ?: return
        val sets = ex.sets.toMutableList()
        val s = sets.getOrNull(setIdx) ?: return
        sets[setIdx] = transform(s)
        next[exIdx] = ex.copy(sets = sets)
        entries = next
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 18.dp),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = tr("Edit past workout", "Editar entrenamiento"),
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "$liveWorkSets ${tr("sets", "series")} · ${UnitFormatter.formatVolume(liveVolumeKg, unit)}",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = accent
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = tr("Close", "Cerrar"), tint = TextSecondary)
                    }
                }
            }

            // Metadata card: Title, Date, Duration, Notes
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
                        OutlinedTextField(
                            value = routineName,
                            onValueChange = { routineName = it },
                            label = { Text(tr("Workout name", "Nombre de la sesión")) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("history_editor_name_input")
                        )

                        // Date stepper + duration
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SurfaceCard,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    IconButton(onClick = { shiftDate(-1) }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Filled.ChevronLeft, contentDescription = tr("Previous day", "Día anterior"), tint = TextPrimary)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                        Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = accent, modifier = Modifier.size(14.dp))
                                        Text(
                                            text = dateIso,
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                            color = TextPrimary
                                        )
                                    }
                                    IconButton(onClick = { shiftDate(1) }, modifier = Modifier.size(36.dp)) {
                                        Icon(Icons.Filled.ChevronRight, contentDescription = tr("Next day", "Día siguiente"), tint = TextPrimary)
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = durationMinText,
                                onValueChange = { durationMinText = it.filter { ch -> ch.isDigit() }.take(3) },
                                label = { Text(tr("Min", "Min")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                modifier = Modifier.weight(0.75f)
                            )
                        }

                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            label = { Text(tr("Session notes", "Notas de la sesión")) },
                            maxLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Exercise cards
            itemsIndexed(entries, key = { idx, ex -> "${ex.exerciseId}_$idx" }) { exIdx, entry ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = ExerciseLocalization.exerciseNameByIdOrRaw(entry.exerciseId, entry.exerciseName, isEs),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    entries = entries.toMutableList().apply { removeAt(exIdx) }
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Remove exercise", "Quitar ejercicio"), tint = RoseRed, modifier = Modifier.size(18.dp))
                            }
                        }

                        entry.sets.forEachIndexed { setIdx, set ->
                            val displayWeight = UnitFormatter.formatWeightNumber(set.weightKg, unit)
                            var weightText by remember(exIdx, setIdx, set.weightKg) { mutableStateOf(displayWeight) }
                            var repsText by remember(exIdx, setIdx, set.reps, set.sec, entry.mode) {
                                mutableStateOf(if (entry.mode == "time") set.sec.toString() else set.reps.toString())
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                // Cycle SetType pill (Working -> Warmup -> Drop -> Failure)
                                val typeColor = when (set.setType) {
                                    SetType.WARMUP -> AmberAccent
                                    SetType.DROP -> IceBlue
                                    SetType.FAILURE -> RoseRed
                                    SetType.REST_PAUSE -> accent
                                    SetType.WORKING -> TextSecondary
                                }
                                Surface(
                                    onClick = {
                                        val allTypes = SetType.entries
                                        val nextType = allTypes[(allTypes.indexOf(set.setType) + 1) % allTypes.size]
                                        updateSet(exIdx, setIdx) {
                                            it.copy(setType = nextType, isWarmup = nextType == SetType.WARMUP)
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = SurfaceCard,
                                    modifier = Modifier
                                        .size(width = 36.dp, height = 44.dp)
                                        .border(1.dp, typeColor.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        val badge = set.setType.badge(isEs).ifBlank { "${setIdx + 1}" }
                                        Text(
                                            text = badge,
                                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                            color = typeColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = weightText,
                                    onValueChange = { raw ->
                                        weightText = raw
                                        raw.replace(',', '.').toDoubleOrNull()?.let { v ->
                                            val kg = UnitFormatter.fromDisplayWeight(v.coerceAtLeast(0.0), unit)
                                            updateSet(exIdx, setIdx) { it.copy(weightKg = kg) }
                                        }
                                    },
                                    label = { Text(unit.label, style = MaterialTheme.typography.labelSmall) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )

                                OutlinedTextField(
                                    value = repsText,
                                    onValueChange = { raw ->
                                        repsText = raw.filter { it.isDigit() }.take(4)
                                        repsText.toIntOrNull()?.let { n ->
                                            updateSet(exIdx, setIdx) {
                                                if (entry.mode == "time") it.copy(sec = n) else it.copy(reps = n)
                                            }
                                        }
                                    },
                                    label = { Text(if (entry.mode == "time") "seg" else "reps", style = MaterialTheme.typography.labelSmall) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(0.85f)
                                )

                                if (effortScale != EffortScale.OFF) {
                                    val effText = set.effort?.let {
                                        if (it % 1.0 == 0.0) it.toInt().toString() else it.toString()
                                    } ?: "—"
                                    val effColor = effortBadgeColor(set.effort, effortScale, accent)
                                    Surface(
                                        onClick = {
                                            val cycle = if (effortScale == EffortScale.RIR) {
                                                listOf(null, 0.0, 1.0, 2.0, 3.0, 4.0)
                                            } else {
                                                listOf(null, 10.0, 9.0, 8.0, 7.0, 6.0)
                                            }
                                            val curIdx = cycle.indexOfFirst { it == set.effort }
                                            val nextVal = cycle[(curIdx + 1) % cycle.size]
                                            updateSet(exIdx, setIdx) { it.copy(effort = nextVal) }
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (set.effort != null) effColor.copy(alpha = 0.16f) else SurfaceCard,
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 44.dp)
                                            .border(1.dp, if (set.effort != null) effColor.copy(alpha = 0.55f) else BorderSubtle, RoundedCornerShape(8.dp))
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = effText,
                                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                                                color = if (set.effort != null) effColor else TextMuted,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                IconButton(
                                    onClick = {
                                        if (entry.sets.size > 1) {
                                            val next = entries.toMutableList()
                                            val sets = entry.sets.toMutableList().apply { removeAt(setIdx) }
                                            next[exIdx] = entry.copy(sets = sets)
                                            entries = next
                                        }
                                    },
                                    enabled = entry.sets.size > 1,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Close,
                                        contentDescription = tr("Remove set", "Quitar serie"),
                                        tint = if (entry.sets.size > 1) TextSecondary else TextMuted.copy(alpha = 0.3f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        TextButton(
                            onClick = {
                                val template = entry.sets.lastOrNull() ?: LoggedSet(reps = 10, done = true)
                                val next = entries.toMutableList()
                                next[exIdx] = entry.copy(sets = entry.sets + template.copy(done = true, isPrWeight = false, isPrE1rm = false, isPrVolume = false))
                                entries = next
                            },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(tr("Add set", "Añadir serie"), color = accent)
                        }
                    }
                }
            }

            // Add another exercise button
            item {
                OutlinedButton(
                    onClick = { showAddExercisePicker = true },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("history_editor_add_exercise_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Add exercise to workout", "Añadir ejercicio a esta sesión"), color = TextPrimary)
                }
            }

            // Save button
            item {
                Button(
                    onClick = {
                        val validDate = runCatching { LocalDate.parse(dateIso).toString() }.getOrElse { workout.dateIso }
                        val durationMin = (durationMinText.toLongOrNull() ?: 30L).coerceIn(1L, 600L)
                        val updated = workout.copy(
                            routineName = routineName.trim().ifBlank { workout.routineName },
                            dateIso = validDate,
                            endTimeMs = workout.startTimeMs + durationMin * 60_000L,
                            notes = notes.trim(),
                            entries = entries
                        )
                        onSave(updated)
                    },
                    enabled = entries.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("history_editor_save_button")
                ) {
                    Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Save changes & recalculate PRs", "Guardar cambios y recalcular PRs"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Inline quick exercise picker modal
    if (showAddExercisePicker) {
        var query by remember { mutableStateOf("") }
        val filtered = remember(query, allExercises, isEs) {
            val q = query.trim().lowercase()
            if (q.isEmpty()) allExercises.take(40)
            else allExercises.filter { ex ->
                ex.displayName.lowercase().contains(q) ||
                    ExerciseLocalization.exerciseName(ex, isEs).lowercase().contains(q) ||
                    ex.tg.lowercase().contains(q) ||
                    ex.bp.lowercase().contains(q)
            }.take(40)
        }
        ModalBottomSheet(
            onDismissRequest = { showAddExercisePicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 520.dp)
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(tr("Pick exercise", "Elegir ejercicio"), style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(tr("Search exercises…", "Buscar ejercicio…")) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(filtered, key = { _, ex -> ex.id }) { _, item ->
                        Surface(
                            onClick = {
                                val newEntry = LoggedExercise(
                                    exerciseId = item.id,
                                    exerciseName = ExerciseLocalization.exerciseName(item, isEs),
                                    bodyPart = item.bp,
                                    targetMuscle = item.tg,
                                    equipment = item.eq,
                                    mode = item.defaultMode,
                                    isBodyweight = item.eq.equals("body weight", ignoreCase = true),
                                    sets = listOf(
                                        LoggedSet(weightKg = 0.0, reps = 10, sec = 45, done = true, setType = SetType.WORKING)
                                    )
                                )
                                entries = entries + newEntry
                                showAddExercisePicker = false
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ExerciseLocalization.exerciseName(item, isEs), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text(
                                        "${ExerciseLocalization.targetMuscle(item.tg, isEs)} · ${ExerciseLocalization.equipment(item.eq, isEs)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Icon(Icons.Filled.Add, contentDescription = null, tint = accent)
                            }
                        }
                    }
                }
            }
        }
    }
}
