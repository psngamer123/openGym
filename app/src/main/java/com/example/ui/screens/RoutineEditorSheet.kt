package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseItem
import com.example.data.model.ExerciseMode
import com.example.data.model.ProgressionPolicy
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.repository.ExerciseCatalogRepository
import com.example.domain.ExerciseLocalization
import com.example.ui.components.RoutineGlyphBadge
import com.example.ui.components.TagBadge
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineEditorSheet(
    routine: Routine,
    allExercises: List<ExerciseItem>,
    exerciseMap: Map<String, ExerciseItem>,
    onDismiss: () -> Unit,
    onSave: (Routine) -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var name by remember(routine) { mutableStateOf(routine.name) }
    var glyph by remember(routine) { mutableStateOf(routine.glyph) }
    var exercises by remember(routine) { mutableStateOf(routine.exercises) }
    var expandedAdvancedIndices by remember(routine) { mutableStateOf(setOf<Int>()) }
    var showExercisePicker by remember { mutableStateOf(false) }

    val glyphs = listOf("barbell", "pullup", "legs", "dumbbell", "figureStrength", "timer", "bolt")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(tr("Edit routine", "Editar rutina"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Button(
                    onClick = {
                        onSave(
                            routine.copy(
                                name = name.trim().ifBlank { if (isEs) "Rutina" else "Routine" },
                                glyph = glyph,
                                exercises = exercises
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(tr("Save", "Guardar"), style = MaterialTheme.typography.labelLarge)
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text(tr("Routine name", "Nombre de la rutina")) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = accent
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                glyphs.forEach { g ->
                    val selected = g == glyph
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .border(
                                width = if (selected) 2.dp else 1.dp,
                                color = if (selected) accent else BorderSubtle,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { glyph = g }
                            .padding(4.dp)
                    ) {
                        RoutineGlyphBadge(glyph = g, size = 38.dp, isActive = selected)
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                itemsIndexed(exercises) { idx, rEx ->
                    val item = exerciseMap[rEx.exerciseId]
                    val isAdvancedOpen = idx in expandedAdvancedIndices
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${idx + 1}. ${item?.let { ExerciseLocalization.exerciseName(it, isEs) } ?: rEx.exerciseId}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        rEx.supersetGroup?.let { group ->
                                            TagBadge(
                                                text = "SS $group",
                                                containerColor = IceBlueContainer,
                                                contentColor = IceBlue
                                            )
                                        }
                                        if (rEx.warmupAuto) {
                                            TagBadge(
                                                text = tr("Auto W", "Auto C"),
                                                containerColor = AmberContainer,
                                                contentColor = AmberAccent
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${item?.let { ExerciseLocalization.targetMuscle(it.tg, isEs) } ?: ""} · ${item?.let { ExerciseLocalization.equipment(it.eq, isEs) } ?: ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                if (idx > 0) {
                                    IconButton(onClick = {
                                        val next = exercises.toMutableList()
                                        val tmp = next[idx - 1]
                                        next[idx - 1] = next[idx]
                                        next[idx] = tmp
                                        exercises = next
                                    }) {
                                        Icon(Icons.Filled.ArrowUpward, contentDescription = tr("Move up", "Subir"), tint = TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                if (idx < exercises.lastIndex) {
                                    IconButton(onClick = {
                                        val next = exercises.toMutableList()
                                        val tmp = next[idx + 1]
                                        next[idx + 1] = next[idx]
                                        next[idx] = tmp
                                        exercises = next
                                    }) {
                                        Icon(Icons.Filled.ArrowDownward, contentDescription = tr("Move down", "Bajar"), tint = TextSecondary, modifier = Modifier.size(18.dp))
                                    }
                                }
                                IconButton(onClick = {
                                    exercises = exercises.toMutableList().apply { removeAt(idx) }
                                    expandedAdvancedIndices = emptySet()
                                }) {
                                    Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Remove exercise", "Quitar ejercicio"), tint = RoseRed)
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                MiniStepper(
                                    label = tr("Sets", "Series"),
                                    value = rEx.sets.toString(),
                                    onMinus = {
                                        if (rEx.sets > 1) {
                                            exercises = exercises.toMutableList().apply {
                                                this[idx] = rEx.copy(sets = rEx.sets - 1)
                                            }
                                        }
                                    },
                                    onPlus = {
                                        if (rEx.sets < 12) {
                                            exercises = exercises.toMutableList().apply {
                                                this[idx] = rEx.copy(sets = rEx.sets + 1)
                                            }
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                when (rEx.mode) {
                                    "time" -> {
                                        MiniStepper(
                                            label = tr("Sec", "Seg"),
                                            value = "${rEx.sec}s",
                                            onMinus = {
                                                if (rEx.sec > 10) {
                                                    exercises = exercises.toMutableList().apply {
                                                        this[idx] = rEx.copy(sec = rEx.sec - 5)
                                                    }
                                                }
                                            },
                                            onPlus = {
                                                exercises = exercises.toMutableList().apply {
                                                    this[idx] = rEx.copy(sec = rEx.sec + 5)
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    "cardio" -> {
                                        val mins = (rEx.sec / 60).coerceAtLeast(1)
                                        MiniStepper(
                                            label = tr("Min", "Min"),
                                            value = "${mins}m",
                                            onMinus = {
                                                if (mins > 5) {
                                                    exercises = exercises.toMutableList().apply {
                                                        this[idx] = rEx.copy(sec = (mins - 5) * 60)
                                                    }
                                                }
                                            },
                                            onPlus = {
                                                if (mins < 120) {
                                                    exercises = exercises.toMutableList().apply {
                                                        this[idx] = rEx.copy(sec = (mins + 5) * 60)
                                                    }
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    else -> {
                                        MiniStepper(
                                            label = tr("Reps", "Reps"),
                                            value = rEx.reps.toString(),
                                            onMinus = {
                                                if (rEx.reps > 1) {
                                                    exercises = exercises.toMutableList().apply {
                                                        this[idx] = rEx.copy(reps = rEx.reps - 1)
                                                    }
                                                }
                                            },
                                            onPlus = {
                                                exercises = exercises.toMutableList().apply {
                                                    this[idx] = rEx.copy(reps = rEx.reps + 1)
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ExerciseMode.entries.forEach { m ->
                                    val selected = rEx.mode == m.id
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) IceBlueContainer else SurfaceHighest)
                                            .clickable {
                                                val nextSec = if (m == ExerciseMode.CARDIO && rEx.sec < 300) 900 else if (m == ExerciseMode.TIME && rEx.sec > 300) 45 else rEx.sec
                                                val nextProg = when (m) {
                                                    ExerciseMode.TIME -> "time"
                                                    ExerciseMode.CARDIO -> "off"
                                                    ExerciseMode.REPS -> if (rEx.prog == "time") "linear" else rEx.prog
                                                }
                                                exercises = exercises.toMutableList().apply {
                                                    this[idx] = rEx.copy(mode = m.id, sec = nextSec, prog = nextProg)
                                                }
                                            }
                                            .padding(horizontal = 10.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = m.displayLabel(isEs),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (selected) IceBlue else TextSecondary
                                        )
                                    }
                                }
                            }

                            if (rEx.mode != "cardio") {
                                Spacer(Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ProgressionPolicy.entries.forEach { policy ->
                                        val selected = rEx.prog == policy.id
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (selected) accentContainer else SurfaceHighest)
                                                .clickable {
                                                    val nextMode = if (policy == ProgressionPolicy.TIME) "time" else "reps"
                                                    exercises = exercises.toMutableList().apply {
                                                        this[idx] = rEx.copy(prog = policy.id, mode = nextMode)
                                                    }
                                                }
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = policy.displayLabel(isEs),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (selected) accent else TextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(Modifier.height(6.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        expandedAdvancedIndices = if (isAdvancedOpen) {
                                            expandedAdvancedIndices - idx
                                        } else {
                                            expandedAdvancedIndices + idx
                                        }
                                    }
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = tr("Superset, warm-up, rest & notes", "Superserie, calentamiento, descanso y notas"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                                Icon(
                                    imageVector = if (isAdvancedOpen) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = tr("Toggle options", "Ver opciones"),
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            AnimatedVisibility(visible = isAdvancedOpen) {
                                Column(
                                    modifier = Modifier.padding(top = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(tr("Superset group", "Grupo de superserie"), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val groups = listOf<String?>(null, "A", "B", "C", "D")
                                        groups.forEach { grp ->
                                            val sel = rEx.supersetGroup == grp
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (sel) IceBlueContainer else SurfaceHighest)
                                                    .clickable {
                                                        exercises = exercises.toMutableList().apply {
                                                            this[idx] = rEx.copy(supersetGroup = grp)
                                                        }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(
                                                    text = grp?.let { "SS $it" } ?: tr("None", "Ninguna"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (sel) IceBlue else TextSecondary
                                                )
                                            }
                                        }
                                    }

                                    Text(tr("Rest timer", "Tiempo de descanso"), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        val restChoices = listOf<Pair<Int?, String>>(
                                            null to tr("Default", "Por defecto"),
                                            60 to "60s",
                                            90 to "90s",
                                            120 to "120s",
                                            180 to "180s"
                                        )
                                        restChoices.forEach { (secVal, label) ->
                                            val sel = rEx.restSec == secVal
                                            Box(
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (sel) accentContainer else SurfaceHighest)
                                                    .clickable {
                                                        exercises = exercises.toMutableList().apply {
                                                            this[idx] = rEx.copy(restSec = secVal)
                                                        }
                                                    }
                                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text(label, style = MaterialTheme.typography.labelSmall, color = if (sel) accent else TextSecondary)
                                            }
                                        }
                                    }

                                    if (rEx.mode == "reps") {
                                        Text(tr("Load step (kg)", "Incremento (kg)"), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            listOf(1.0, 2.5, 5.0).forEach { step ->
                                                val sel = rEx.incKg == step
                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(if (sel) accentContainer else SurfaceHighest)
                                                        .clickable {
                                                            exercises = exercises.toMutableList().apply {
                                                                this[idx] = rEx.copy(incKg = step)
                                                            }
                                                        }
                                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text("+${step}kg", style = MaterialTheme.typography.labelSmall, color = if (sel) accent else TextSecondary)
                                                }
                                            }
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            MiniStepper(
                                                label = tr("Min reps", "Reps mín"),
                                                value = rEx.repsMin.toString(),
                                                onMinus = {
                                                    if (rEx.repsMin > 1) {
                                                        exercises = exercises.toMutableList().apply {
                                                            this[idx] = rEx.copy(repsMin = rEx.repsMin - 1)
                                                        }
                                                    }
                                                },
                                                onPlus = {
                                                    if (rEx.repsMin < rEx.repsMax) {
                                                        exercises = exercises.toMutableList().apply {
                                                            this[idx] = rEx.copy(repsMin = rEx.repsMin + 1)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            MiniStepper(
                                                label = tr("Max reps", "Reps máx"),
                                                value = rEx.repsMax.toString(),
                                                onMinus = {
                                                    if (rEx.repsMax > rEx.repsMin) {
                                                        exercises = exercises.toMutableList().apply {
                                                            this[idx] = rEx.copy(repsMax = rEx.repsMax - 1)
                                                        }
                                                    }
                                                },
                                                onPlus = {
                                                    if (rEx.repsMax < 50) {
                                                        exercises = exercises.toMutableList().apply {
                                                            this[idx] = rEx.copy(repsMax = rEx.repsMax + 1)
                                                        }
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(tr("Auto warm-up ramp", "Rampa de calentamiento auto"), style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                            Switch(
                                                checked = rEx.warmupAuto,
                                                onCheckedChange = { autoW ->
                                                    exercises = exercises.toMutableList().apply {
                                                        this[idx] = rEx.copy(warmupAuto = autoW)
                                                    }
                                                },
                                                colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(tr("Bodyweight movement", "Ejercicio con peso corporal"), style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                                        Switch(
                                            checked = rEx.isBodyweight,
                                            onCheckedChange = { bw ->
                                                exercises = exercises.toMutableList().apply {
                                                    this[idx] = rEx.copy(isBodyweight = bw)
                                                }
                                            },
                                            colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                                        )
                                    }

                                    OutlinedTextField(
                                        value = rEx.note,
                                        onValueChange = { noteVal ->
                                            exercises = exercises.toMutableList().apply {
                                                this[idx] = rEx.copy(note = noteVal)
                                            }
                                        },
                                        label = { Text(tr("Cue / note", "Nota o indicación")) },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        onClick = { showExercisePicker = true },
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
                            Spacer(Modifier.width(8.dp))
                            Text(tr("Add exercise", "Añadir ejercicio"), style = MaterialTheme.typography.labelLarge, color = accent)
                        }
                    }
                }
            }
        }
    }

    if (showExercisePicker) {
        ExercisePickerModal(
            allExercises = allExercises,
            title = tr("Pick an exercise", "Elige un ejercicio"),
            onDismiss = { showExercisePicker = false },
            onSelect = { item ->
                val isTime = item.defaultMode == "time"
                exercises = exercises + RoutineExercise(
                    exerciseId = item.id,
                    sets = 3,
                    mode = item.defaultMode,
                    reps = if (isTime) 0 else 10,
                    sec = if (isTime) 45 else 45,
                    prog = if (isTime) "time" else "linear",
                    isBodyweight = item.eq.equals("body weight", ignoreCase = true),
                    isPerSide = item.isPerSide
                )
                showExercisePicker = false
            }
        )
    }
}

@Composable
private fun MiniStepper(
    label: String,
    value: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceHighest)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "−",
            style = MaterialTheme.typography.titleMedium,
            color = TextSecondary,
            modifier = Modifier
                .clickable(onClick = onMinus)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Text(
            text = "+",
            style = MaterialTheme.typography.titleMedium,
            color = accent,
            modifier = Modifier
                .clickable(onClick = onPlus)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExercisePickerModal(
    allExercises: List<ExerciseItem>,
    title: String = "Pick an exercise",
    onDismiss: () -> Unit,
    onSelect: (ExerciseItem) -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    var query by remember { mutableStateOf("") }
    var selectedBodyPart by remember { mutableStateOf<String?>(null) }

    val filtered = remember(query, selectedBodyPart, allExercises, isEs) {
        val q = query.trim().lowercase()
        val list = allExercises.filter {
            val matchBp = selectedBodyPart == null || it.bp.equals(selectedBodyPart, ignoreCase = true)
            val matchQ = q.isEmpty() ||
                it.n.contains(q, ignoreCase = true) ||
                it.bp.contains(q, ignoreCase = true) ||
                it.tg.contains(q, ignoreCase = true) ||
                it.eq.contains(q, ignoreCase = true) ||
                (isEs && (
                    ExerciseLocalization.exerciseName(it, true).contains(q, ignoreCase = true) ||
                        ExerciseLocalization.targetMuscle(it.tg, true).contains(q, ignoreCase = true) ||
                        ExerciseLocalization.equipment(it.eq, true).contains(q, ignoreCase = true)
                    ))
            matchBp && matchQ
        }
        list.take(100)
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
                .fillMaxHeight(0.86f)
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = tr("Close", "Cerrar"), tint = TextSecondary)
                }
            }
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(tr("Search ${allExercises.size} exercises...", "Buscar en ${allExercises.size} ejercicios...")) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Filled.Close, contentDescription = tr("Clear", "Limpiar"), tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    unfocusedBorderColor = BorderSubtle,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ExerciseCatalogRepository.BODY_PARTS.forEach { bp ->
                    val active = selectedBodyPart == bp
                    val label = ExerciseLocalization.bodyPart(bp, isEs)
                    Surface(
                        onClick = { selectedBodyPart = if (active) null else bp },
                        shape = CircleShape,
                        color = if (active) accent else SurfaceElevated
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) onAccent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(filtered, key = { it.id }) { item ->
                    Surface(
                        onClick = { onSelect(item) },
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceElevated,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            com.example.ui.components.ExerciseMiniDemoThumb(
                                exercise = item,
                                size = 46.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ExerciseLocalization.exerciseName(item, isEs), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(
                                    text = "${ExerciseLocalization.targetMuscle(item.tg, isEs)} · ${ExerciseLocalization.equipment(item.eq, isEs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Icon(Icons.Filled.Add, contentDescription = tr("Add", "Añadir"), tint = accent)
                        }
                    }
                }
            }
        }
    }
}
