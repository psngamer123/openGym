package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.WeightUnit
import com.example.domain.ExerciseLocalization
import com.example.domain.MuscleFatigueEngine
import com.example.domain.MuscleFatigueStatus
import com.example.domain.MuscleRecoveryState
import com.example.domain.MuscleStrengthSummary
import com.example.domain.UnitFormatter
import com.example.domain.VolumeLandmarkZone
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.IceBlueContainer
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr

@Composable
fun MuscleFatigueMapCard(
    statuses: List<MuscleFatigueStatus>,
    hasAnyWorkouts: Boolean,
    selectedFilterState: MuscleRecoveryState?,
    selectedBodyPart: String?,
    onSelectFilterState: (MuscleRecoveryState?) -> Unit,
    onSelectBodyPart: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer

    val fatiguedCount = remember(statuses) { statuses.count { it.state == MuscleRecoveryState.FATIGUED } }
    val recoveredCount = remember(statuses) { statuses.count { it.state == MuscleRecoveryState.RECOVERED } }
    val detrainedCount = remember(statuses) { statuses.count { it.state == MuscleRecoveryState.DETRAINED } }

    val heatMap = remember(statuses, hasAnyWorkouts, selectedFilterState) {
        val subset = if (selectedFilterState == null) statuses else statuses.filter { it.state == selectedFilterState }
        MuscleFatigueEngine.toBodyMapStates(subset, hasAnyWorkouts)
    }

    OpenGymCard(modifier = modifier.testTag("muscle_fatigue_map_card")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Muscle fatigue & recovery", "Fatiga y recuperación muscular"),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            "Tap a body region or filter by recovery state",
                            "Toca una zona del cuerpo o filtra por estado"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // 3-State interactive summary pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FatigueLegendChip(
                    label = tr("Fatigued <48h", "Fatigado <48h"),
                    count = fatiguedCount,
                    dotColor = AmberAccent,
                    containerColor = AmberContainer,
                    selected = selectedFilterState == MuscleRecoveryState.FATIGUED,
                    onClick = {
                        onSelectFilterState(
                            if (selectedFilterState == MuscleRecoveryState.FATIGUED) null else MuscleRecoveryState.FATIGUED
                        )
                    },
                    modifier = Modifier.testTag("fatigue_filter_fatigued")
                )
                FatigueLegendChip(
                    label = tr("Ready 2–10d", "Listo 2–10d"),
                    count = recoveredCount,
                    dotColor = accent,
                    containerColor = accentContainer,
                    selected = selectedFilterState == MuscleRecoveryState.RECOVERED,
                    onClick = {
                        onSelectFilterState(
                            if (selectedFilterState == MuscleRecoveryState.RECOVERED) null else MuscleRecoveryState.RECOVERED
                        )
                    },
                    modifier = Modifier.testTag("fatigue_filter_recovered")
                )
                FatigueLegendChip(
                    label = tr("Detrained >10d", "Sin entrenar >10d"),
                    count = detrainedCount,
                    dotColor = IceBlue,
                    containerColor = IceBlueContainer,
                    selected = selectedFilterState == MuscleRecoveryState.DETRAINED,
                    onClick = {
                        onSelectFilterState(
                            if (selectedFilterState == MuscleRecoveryState.DETRAINED) null else MuscleRecoveryState.DETRAINED
                        )
                    },
                    modifier = Modifier.testTag("fatigue_filter_detrained")
                )
            }

            BodyMapCanvas(
                muscleStates = heatMap,
                onBodyPartTap = { tappedBp ->
                    onSelectBodyPart(if (selectedBodyPart == tappedBp) null else tappedBp)
                },
                modifier = Modifier
                    .size(width = 246.dp, height = 256.dp)
                    .testTag("fatigue_body_map_canvas")
            )

            if (selectedBodyPart != null) {
                Surface(
                    onClick = { onSelectBodyPart(null) },
                    shape = CircleShape,
                    color = accentContainer,
                    modifier = Modifier.border(1.dp, accent.copy(alpha = 0.4f), CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${tr("Region", "Zona")}: ${ExerciseLocalization.bodyPart(selectedBodyPart, isEs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr("Clear region filter", "Quitar filtro de zona"),
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FatigueLegendChip(
    label: String,
    count: Int,
    dotColor: Color,
    containerColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) containerColor else SurfaceElevated,
        modifier = modifier.border(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) dotColor else BorderSubtle,
            shape = RoundedCornerShape(12.dp)
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) dotColor else TextPrimary
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily),
                fontWeight = FontWeight.Bold,
                color = dotColor
            )
        }
    }
}

@Composable
fun MuscleFatigueStatusCard(
    status: MuscleFatigueStatus,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer

    val (stateLabel, stateColor, stateBg) = when (status.state) {
        MuscleRecoveryState.FATIGUED -> Triple(
            tr("Fatigued", "Fatigado"),
            AmberAccent,
            AmberContainer
        )
        MuscleRecoveryState.RECOVERED -> Triple(
            tr("Ready", "Listo"),
            accent,
            accentContainer
        )
        MuscleRecoveryState.DETRAINED -> Triple(
            tr("Detrained", "Sin entrenar"),
            IceBlue,
            IceBlueContainer
        )
    }

    val recencyLabel = when (val h = status.hoursSinceLastTrained) {
        null -> tr("Not trained yet", "Aún sin entrenar")
        0 -> tr("Just trained (<1h)", "Recién entrenado (<1h)")
        in 1..47 -> tr("${h}h ago · Recovering", "Hace ${h}h · Recuperando")
        else -> {
            val d = h / 24
            if (d >= 10) tr("${d}d ago · Needs stimulus", "Hace ${d}d · Requiere estímulo")
            else tr("${d}d ago · Recovered", "Hace ${d}d · Recuperado")
        }
    }

    val zoneColor = when (status.zone) {
        VolumeLandmarkZone.BELOW_MEV -> TextSecondary
        VolumeLandmarkZone.MEV_TO_MAV -> accent
        VolumeLandmarkZone.MAV_TO_MRV -> AmberAccent
        VolumeLandmarkZone.ABOVE_MRV -> RoseRed
    }

    val progress = (status.sets7d.toFloat() / status.mrvSets.coerceAtLeast(1)).coerceIn(0f, 1f)

    OpenGymCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = ExerciseLocalization.targetMuscle(status.muscleKey, isEs),
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        TagBadge(
                            text = stateLabel,
                            containerColor = stateBg,
                            contentColor = stateColor
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = recencyLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = stateColor
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${status.sets7d} ${tr("sets", "series")}",
                        style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = zoneColor
                    )
                    Text(
                        text = "${status.readinessPct}% ${tr("ready", "listo")}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = TextMuted
                    )
                }
            }

            // Volume landmark bar (0 -> MEV -> MAV -> MRV)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(SurfaceHighest)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .height(7.dp)
                            .clip(CircleShape)
                            .background(zoneColor)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "MEV ${status.mevSets} · MAV ${status.mavSets} · MRV ${status.mrvSets}",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = TextMuted
                    )
                    Text(
                        text = status.zone.label(isEs),
                        style = MaterialTheme.typography.labelSmall,
                        color = zoneColor
                    )
                }
            }
        }
    }
}

/**
 * Balance mode of openGym's 3-mode Stats Muscle Map:
 * highlights weekly set volume balance (MEV/MAV) + Push / Pull / Legs distribution.
 */
@Composable
fun MuscleBalanceMapCard(
    statuses: List<MuscleFatigueStatus>,
    hasAnyWorkouts: Boolean,
    selectedBodyPart: String?,
    onSelectBodyPart: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val upcomingColor = Color(0xFF4E6232)

    val heatMap = remember(statuses, hasAnyWorkouts) {
        MuscleFatigueEngine.toBalanceBodyMapStates(statuses, hasAnyWorkouts)
    }
    val (pushSets, pullSets, lowerSets) = remember(statuses) {
        MuscleFatigueEngine.computePushPullLowerSummary(statuses)
    }
    val totalSplit = (pushSets + pullSets + lowerSets).coerceAtLeast(1)

    OpenGymCard(modifier = modifier.testTag("muscle_balance_map_card")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("Weekly volume balance", "Balance de volumen semanal"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = tr(
                        "7-day sets vs minimum effective volume (MEV) & Push / Pull / Legs ratio",
                        "Series de los últimos 7 días frente al volumen mínimo efectivo (MEV)"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            // Legend row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(accent))
                    Text(tr("Optimal (≥MEV)", "Óptimo (≥MEV)"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(upcomingColor))
                    Text(tr("Low (<MEV)", "Bajo (<MEV)"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(IceBlue))
                    Text(tr("0 sets", "0 series"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }

            BodyMapCanvas(
                muscleStates = heatMap,
                onBodyPartTap = { tappedBp ->
                    onSelectBodyPart(if (selectedBodyPart == tappedBp) null else tappedBp)
                },
                modifier = Modifier
                    .size(width = 246.dp, height = 256.dp)
                    .testTag("balance_body_map_canvas")
            )

            // Push / Pull / Legs weekly balance pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    Triple(tr("Push", "Empuje"), pushSets, accent),
                    Triple(tr("Pull", "Tirón"), pullSets, IceBlue),
                    Triple(tr("Legs", "Pierna"), lowerSets, AmberAccent)
                ).forEach { (label, sets, color) ->
                    val pct = if (pushSets + pullSets + lowerSets > 0) (sets * 100 / totalSplit) else 0
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        modifier = Modifier
                            .weight(1f)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            Text(
                                text = "$sets ${tr("sets", "ser.")}",
                                style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFamily),
                                fontWeight = FontWeight.Bold,
                                color = color
                            )
                            Text(
                                text = "$pct%",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            if (selectedBodyPart != null) {
                Surface(
                    onClick = { onSelectBodyPart(null) },
                    shape = CircleShape,
                    color = accentContainer,
                    modifier = Modifier.border(1.dp, accent.copy(alpha = 0.4f), CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${tr("Region", "Zona")}: ${ExerciseLocalization.bodyPart(selectedBodyPart, isEs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr("Clear region filter", "Quitar filtro de zona"),
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Strength mode of openGym's 3-mode Stats Muscle Map:
 * highlights relative strength tiers (best e1RM per muscle group) & days since trained.
 */
@Composable
fun MuscleStrengthMapCard(
    strengths: List<MuscleStrengthSummary>,
    selectedBodyPart: String?,
    onSelectBodyPart: (String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val upcomingColor = Color(0xFF4E6232)

    val heatMap = remember(strengths) {
        MuscleFatigueEngine.toStrengthBodyMapStates(strengths)
    }

    OpenGymCard(modifier = modifier.testTag("muscle_strength_map_card")) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = tr("Muscle strength map", "Mapa de fuerza muscular"),
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
                Text(
                    text = tr(
                        "Best estimated 1RM per muscle group & days since last trained",
                        "Mejor 1RM estimado por músculo y días desde tu último entreno"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(accent))
                    Text(tr("Strongest", "Más fuerte"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(upcomingColor))
                    Text(tr("Building", "En progreso"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Box(Modifier.size(9.dp).clip(RoundedCornerShape(3.dp)).background(AmberAccent))
                    Text(tr("Baseline", "Base"), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }

            BodyMapCanvas(
                muscleStates = heatMap,
                onBodyPartTap = { tappedBp ->
                    onSelectBodyPart(if (selectedBodyPart == tappedBp) null else tappedBp)
                },
                modifier = Modifier
                    .size(width = 246.dp, height = 256.dp)
                    .testTag("strength_body_map_canvas")
            )

            if (selectedBodyPart != null) {
                Surface(
                    onClick = { onSelectBodyPart(null) },
                    shape = CircleShape,
                    color = accentContainer,
                    modifier = Modifier.border(1.dp, accent.copy(alpha = 0.4f), CircleShape)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${tr("Region", "Zona")}: ${ExerciseLocalization.bodyPart(selectedBodyPart, isEs)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent
                        )
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = tr("Clear region filter", "Quitar filtro de zona"),
                            tint = accent,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MuscleStrengthRowCard(
    summary: MuscleStrengthSummary,
    unit: WeightUnit,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer

    val tierColor = when (summary.tier) {
        3 -> accent
        2 -> IceBlue
        1 -> AmberAccent
        else -> TextMuted
    }
    val daysLabel = when (val d = summary.daysSinceTrained) {
        null -> tr("Not trained yet", "Sin entrenar aún")
        0 -> tr("Trained today", "Entrenado hoy")
        1 -> tr("1 day ago", "Hace 1 día")
        else -> tr("$d days ago", "Hace $d días")
    }

    OpenGymCard(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = ExerciseLocalization.targetMuscle(summary.muscleKey, isEs),
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary
                    )
                    if (summary.sets30d > 0) {
                        TagBadge(
                            text = "${summary.sets30d} ${tr("sets / 30d", "ser. / 30d")}",
                            containerColor = accentContainer,
                            contentColor = accent
                        )
                    }
                }
                if (summary.bestLiftName.isNotBlank()) {
                    Text(
                        text = "${tr("Best lift", "Mejor ejercicio")}: ${summary.bestLiftName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Text(
                    text = daysLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (summary.bestE1rmKg > 0.0) UnitFormatter.formatWeight(summary.bestE1rmKg, unit) else "—",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.Bold,
                    color = tierColor
                )
                Text(
                    text = tr("est. 1RM", "1RM est."),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}
