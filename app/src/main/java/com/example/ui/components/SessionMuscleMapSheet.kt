package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseItem
import com.example.data.model.Routine
import com.example.domain.ExerciseLocalization
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import com.example.ui.viewmodel.ActiveExerciseState

data class MuscleSetBreakdown(
    val muscleKey: String,
    val workedSets: Int,
    val plannedSets: Int,
    val isSecondary: Boolean = false
)

/**
 * Interactive expandable anatomical body map modal matching openGym's
 * "What this session works" / "Qué trabaja esta sesión" bottom sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SessionMuscleMapSheet(
    title: String,
    muscleStates: Map<String, MuscleHeatState>,
    breakdown: List<MuscleSetBreakdown>,
    isLiveSession: Boolean = true,
    onDismiss: () -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val upcomingColor = Color(0xFF4E6232)
    val sheetDarkBg = Color(0xFF121417)
    var showAll by remember { mutableStateOf(false) }

    val primaryRows = remember(breakdown) { breakdown.filter { !it.isSecondary } }
    val secondaryRows = remember(breakdown) { breakdown.filter { it.isSecondary } }
    val visibleRows = remember(primaryRows, secondaryRows, showAll) {
        if (showAll) primaryRows + secondaryRows else primaryRows.take(6)
    }
    val hasMore = (primaryRows.size > 6) || secondaryRows.isNotEmpty()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = sheetDarkBg,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar: Title + "Done" / "Listo"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onDismiss) {
                    Text(
                        text = tr("Done", "Listo"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                }
            }

            // Large High-Detail Anatomical Body Map
            BodyMapCanvas(
                muscleStates = muscleStates,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
            )

            // Legend row matching openGym ("Ya trabajado" · "Aún por venir") with rounded square chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(accent)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (isLiveSession) tr("Already worked", "Ya trabajado") else tr("Primary muscle", "Músculo principal"),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.width(18.dp))
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(upcomingColor)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = if (isLiveSession) tr("Still to come", "Aún por venir") else tr("Secondary", "Secundario"),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Spacer(Modifier.height(2.dp))

            // Muscle breakdown progress list
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                visibleRows.forEach { row ->
                    val progress = if (row.plannedSets > 0) {
                        (row.workedSets.toFloat() / row.plannedSets).coerceIn(0f, 1f)
                    } else 0f
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = ExerciseLocalization.targetMuscle(row.muscleKey, isEs),
                            style = MaterialTheme.typography.titleMedium,
                            color = if (row.isSecondary) TextSecondary else TextPrimary,
                            modifier = Modifier.weight(1.35f)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(SurfaceHighest)
                        ) {
                            if (progress > 0f) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(if (row.isSecondary) upcomingColor else accent)
                                )
                            }
                        }
                        Text(
                            text = if (isLiveSession) "${row.workedSets}/${row.plannedSets}" else "${row.plannedSets} ${tr("sets", "ser.")}",
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                            color = if (row.workedSets > 0) accent else TextSecondary
                        )
                    }
                }
            }

            // Expand / collapse button ("Mostrar más ∨")
            if (hasMore) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .clickable { showAll = !showAll }
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (showAll) tr("Show less", "Mostrar menos") else tr("Show more", "Mostrar más"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = accent
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = if (showAll) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

/**
 * Computes live Worked vs Upcoming muscle states and per-muscle set counts for an active workout.
 */
fun buildLiveSessionMuscleData(
    exercises: List<ActiveExerciseState>,
    exerciseMap: Map<String, ExerciseItem>
): Pair<Map<String, MuscleHeatState>, List<MuscleSetBreakdown>> {
    val plannedPrimary = linkedMapOf<String, Int>()
    val workedPrimary = linkedMapOf<String, Int>()
    val plannedSecondary = linkedMapOf<String, Int>()
    val workedSecondary = linkedMapOf<String, Int>()

    for (ex in exercises) {
        val workSets = ex.sets.filter { !it.isWarmup }
        val total = workSets.size.coerceAtLeast(1)
        val done = workSets.count { it.done }
        val tg = ex.targetMuscle.lowercase().ifBlank { ex.bodyPart.lowercase() }
        if (tg.isNotBlank()) {
            plannedPrimary[tg] = (plannedPrimary[tg] ?: 0) + total
            workedPrimary[tg] = (workedPrimary[tg] ?: 0) + done
        }
        val catalogItem = exerciseMap[ex.exerciseId]
        catalogItem?.sec?.forEach { secRaw ->
            val sec = secRaw.lowercase().trim()
            if (sec.isNotBlank() && sec != tg) {
                plannedSecondary[sec] = (plannedSecondary[sec] ?: 0) + total
                workedSecondary[sec] = (workedSecondary[sec] ?: 0) + done
            }
        }
    }

    val states = mutableMapOf<String, MuscleHeatState>()
    for ((m, total) in plannedSecondary) {
        if (m !in plannedPrimary) {
            val done = workedSecondary[m] ?: 0
            states[m] = if (done > 0) MuscleHeatState.PRIMARY else MuscleHeatState.UPCOMING
        }
    }
    for ((m, _) in plannedPrimary) {
        val done = workedPrimary[m] ?: 0
        states[m] = if (done > 0) MuscleHeatState.PRIMARY else MuscleHeatState.UPCOMING
    }

    val primaryList = plannedPrimary.entries
        .sortedByDescending { it.value }
        .map { (m, total) ->
            MuscleSetBreakdown(
                muscleKey = m,
                workedSets = workedPrimary[m] ?: 0,
                plannedSets = total,
                isSecondary = false
            )
        }
    val secondaryList = plannedSecondary.entries
        .filter { it.key !in plannedPrimary }
        .sortedByDescending { it.value }
        .map { (m, total) ->
            MuscleSetBreakdown(
                muscleKey = m,
                workedSets = workedSecondary[m] ?: 0,
                plannedSets = total,
                isSecondary = true
            )
        }

    return states to (primaryList + secondaryList)
}

/**
 * Computes muscle heat states & planned sets breakdown for one or more Routines (Home/Plan preview).
 */
fun buildRoutineMuscleData(
    routines: List<Routine>,
    exerciseMap: Map<String, ExerciseItem>
): Pair<Map<String, MuscleHeatState>, List<MuscleSetBreakdown>> {
    val plannedPrimary = linkedMapOf<String, Int>()
    val plannedSecondary = linkedMapOf<String, Int>()

    for (r in routines) {
        for (re in r.exercises) {
            val item = exerciseMap[re.exerciseId] ?: continue
            val tg = item.tg.lowercase().ifBlank { item.bp.lowercase() }
            if (tg.isNotBlank()) {
                plannedPrimary[tg] = (plannedPrimary[tg] ?: 0) + re.sets.coerceAtLeast(1)
            }
            item.sec.forEach { secRaw ->
                val sec = secRaw.lowercase().trim()
                if (sec.isNotBlank() && sec != tg) {
                    plannedSecondary[sec] = (plannedSecondary[sec] ?: 0) + re.sets.coerceAtLeast(1)
                }
            }
        }
    }

    val states = mutableMapOf<String, MuscleHeatState>()
    plannedSecondary.keys.forEach { states[it] = MuscleHeatState.UPCOMING }
    plannedPrimary.keys.forEach { states[it] = MuscleHeatState.PRIMARY }

    val list = plannedPrimary.entries.sortedByDescending { it.value }.map { (m, s) ->
        MuscleSetBreakdown(m, workedSets = 0, plannedSets = s, isSecondary = false)
    } + plannedSecondary.entries.filter { it.key !in plannedPrimary }.sortedByDescending { it.value }.map { (m, s) ->
        MuscleSetBreakdown(m, workedSets = 0, plannedSets = s, isSecondary = true)
    }
    return states to list
}
