package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseItem
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.ExerciseLocalization
import com.example.domain.UnitFormatter
import com.example.domain.WeekStreakInfo
import com.example.domain.WorkoutToolsEngine
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WorkoutSummaryModal(
    workout: WorkoutLog,
    unit: WeightUnit,
    weekStreak: WeekStreakInfo? = null,
    showMotivation: Boolean = true,
    exerciseMap: Map<String, ExerciseItem> = emptyMap(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var showMuscleBreakdownSheet by remember { mutableStateOf(false) }

    val prItems = remember(workout, isEs) {
        workout.entries.flatMap { entry ->
            val hasPr = entry.sets.any { it.isPrWeight || it.isPrE1rm || it.isPrVolume }
            if (hasPr) listOf(ExerciseLocalization.exerciseNameByIdOrRaw(entry.exerciseId, entry.exerciseName, isEs)) else emptyList()
        }
    }
    val (muscleStates, muscleBreakdown) = remember(workout, exerciseMap) {
        buildCompletedWorkoutMuscleData(workout, exerciseMap)
    }
    val durationMin = (workout.durationSec / 60).coerceAtLeast(1)
    val volumeComparison = funWeightComparison(workout.totalVolumeKg, isEs)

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Celebratory trophy emblem
            Box(
                modifier = Modifier
                    .size(74.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(accent.copy(alpha = 0.35f), accentContainer)
                        )
                    )
                    .border(2.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (prItems.isNotEmpty()) Icons.Filled.EmojiEvents else Icons.Filled.Whatshot,
                    contentDescription = null,
                    tint = if (prItems.isNotEmpty()) AmberAccent else accent,
                    modifier = Modifier.size(36.dp)
                )
            }

            Text(
                text = tr("Workout Complete!", "¡Entrenamiento completado!"),
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = workout.routineName,
                style = MaterialTheme.typography.titleMedium,
                color = accent,
                textAlign = TextAlign.Center
            )

            // Streak Delta Pill
            if (showMotivation && weekStreak != null) {
                val weeks = weekStreak.current.coerceAtLeast(1)
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accentContainer,
                    modifier = Modifier.border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(999.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocalFireDepartment,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isEs) {
                                "Racha: $weeks ${if (weeks == 1) "semana" else "semanas"} · +1 sesión registrada"
                            } else {
                                "Streak: $weeks ${if (weeks == 1) "week" else "weeks"} · +1 session logged"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Key Metrics Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SummaryStatTile(
                    label = tr("Duration", "Duración"),
                    value = "${durationMin}m",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatTile(
                    label = tr("Sets", "Series"),
                    value = "${workout.totalSets}",
                    modifier = Modifier.weight(1f)
                )
                SummaryStatTile(
                    label = tr("Volume", "Volumen"),
                    value = UnitFormatter.formatVolume(workout.totalVolumeKg, unit),
                    modifier = Modifier.weight(1.25f)
                )
            }

            if (volumeComparison != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = accentContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                ) {
                    Text(
                        text = volumeComparison,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            if (prItems.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = AmberContainer.copy(alpha = 0.7f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(18.dp))
                            Text(
                                text = "${prItems.size} ${tr("Personal Records!", "¡Récords personales!")}",
                                style = MaterialTheme.typography.titleSmall,
                                color = AmberAccent
                            )
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            prItems.forEach { name ->
                                TagBadge(text = name, containerColor = SurfaceElevated, contentColor = TextPrimary)
                            }
                        }
                    }
                }
            }

            // Interactive Muscles hit visual (tappable to expand SessionMuscleMapSheet)
            if (muscleStates.isNotEmpty()) {
                Surface(
                    onClick = { showMuscleBreakdownSheet = true },
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                        .testTag("summary_muscle_map_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(tr("Muscles worked", "Músculos trabajados"), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Icon(Icons.Filled.OpenInFull, contentDescription = tr("Expand muscle map", "Ampliar mapa muscular"), tint = accent, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = workout.entries.map { ExerciseLocalization.targetMuscle(it.targetMuscle, isEs) }.distinct().take(5).joinToString(" · "),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            Text(
                                text = tr("Tap to inspect full anatomy", "Toca para abrir el mapa anatómico"),
                                style = MaterialTheme.typography.labelSmall,
                                color = accent
                            )
                        }
                        BodyMapCanvas(
                            muscleStates = muscleStates,
                            modifier = Modifier.size(width = 88.dp, height = 76.dp)
                        )
                    }
                }
            }

            // Share PNG Visual Card + Share Text + Done
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = {
                        WorkoutShareCardRenderer.shareWorkoutImageCard(
                            context = context,
                            workout = workout,
                            unit = unit,
                            accentArgb = accent.toArgb(),
                            weekStreak = weekStreak,
                            showMotivation = showMotivation,
                            isEs = isEs
                        )
                    },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.15f)
                        .height(48.dp)
                        .testTag("summary_share_image_button")
                ) {
                    Icon(Icons.Filled.Image, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Share card", "Tarjeta PNG"), color = TextPrimary, maxLines = 1)
                }
                Surface(
                    onClick = {
                        val summary = WorkoutToolsEngine.formatShareableSummary(workout, unit, isEs)
                        val share = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, workout.routineName)
                            putExtra(Intent.EXTRA_TEXT, summary)
                        }
                        context.startActivity(Intent.createChooser(share, if (isEs) "Compartir texto" else "Share text"))
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .size(48.dp)
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                        .testTag("summary_share_text_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Share,
                            contentDescription = tr("Share text summary", "Compartir resumen en texto"),
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("summary_done_button")
                ) {
                    Text(tr("Done", "Listo"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showMuscleBreakdownSheet) {
        SessionMuscleMapSheet(
            title = tr("Muscles worked in this session", "Músculos trabajados en esta sesión"),
            muscleStates = muscleStates,
            breakdown = muscleBreakdown,
            isLiveSession = true,
            onDismiss = { showMuscleBreakdownSheet = false }
        )
    }
}

private fun buildCompletedWorkoutMuscleData(
    workout: WorkoutLog,
    exerciseMap: Map<String, ExerciseItem>
): Pair<Map<String, MuscleHeatState>, List<MuscleSetBreakdown>> {
    val primarySets = linkedMapOf<String, Int>()
    val secondarySets = linkedMapOf<String, Int>()
    for (entry in workout.entries) {
        val workCount = entry.sets.count { !it.isWarmup }.coerceAtLeast(1)
        val tg = entry.targetMuscle.lowercase().ifBlank { entry.bodyPart.lowercase() }
        if (tg.isNotBlank()) {
            primarySets[tg] = (primarySets[tg] ?: 0) + workCount
        }
        exerciseMap[entry.exerciseId]?.sec?.forEach { raw ->
            val sec = raw.lowercase().trim()
            if (sec.isNotBlank() && sec != tg) {
                secondarySets[sec] = (secondarySets[sec] ?: 0) + workCount
            }
        }
    }
    val states = mutableMapOf<String, MuscleHeatState>()
    secondarySets.keys.forEach { states[it] = MuscleHeatState.SECONDARY }
    primarySets.keys.forEach { states[it] = MuscleHeatState.PRIMARY }
    val breakdown = primarySets.entries.sortedByDescending { it.value }.map { (m, c) ->
        MuscleSetBreakdown(m, workedSets = c, plannedSets = c, isSecondary = false)
    } + secondarySets.entries.filter { it.key !in primarySets }.sortedByDescending { it.value }.map { (m, c) ->
        MuscleSetBreakdown(m, workedSets = c, plannedSets = c, isSecondary = true)
    }
    return states to breakdown
}

@Composable
private fun SummaryStatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceElevated,
        modifier = modifier.border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1
            )
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

private fun funWeightComparison(volumeKg: Double, isEs: Boolean): String? {
    if (volumeKg < 150.0) return null
    return when {
        volumeKg >= 5000.0 -> {
            val elephants = String.format(Locale.US, "%.1f", volumeKg / 5000.0)
            if (isEs) "Equivalente a levantar $elephants elefantes africanos" else "Equivalent to lifting $elephants African elephants"
        }
        volumeKg >= 1300.0 -> {
            val cars = String.format(Locale.US, "%.1f", volumeKg / 1300.0)
            if (isEs) "Equivalente a levantar $cars autos compactos" else "Equivalent to lifting $cars compact cars"
        }
        volumeKg >= 400.0 -> {
            val pianos = String.format(Locale.US, "%.1f", volumeKg / 350.0)
            if (isEs) "Equivalente a levantar $pianos pianos de cola" else "Equivalent to lifting $pianos grand pianos"
        }
        else -> {
            val bikes = String.format(Locale.US, "%.1f", volumeKg / 180.0)
            if (isEs) "Equivalente a levantar $bikes motocicletas" else "Equivalent to lifting $bikes motorcycles"
        }
    }
}
