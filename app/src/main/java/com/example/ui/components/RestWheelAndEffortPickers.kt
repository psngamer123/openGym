package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.EffortScale
import com.example.domain.EffortSeverity
import com.example.domain.UnitFormatter
import com.example.domain.WorkoutHistoryEditorEngine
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

private val CoralEffortColor = Color(0xFFFB923C)

fun effortSeverityColor(severity: EffortSeverity, limeAccent: Color): Color = when (severity) {
    EffortSeverity.MAX -> RoseRed
    EffortSeverity.VERY_HARD -> CoralEffortColor
    EffortSeverity.HARD -> AmberAccent
    EffortSeverity.SOLID -> limeAccent
    EffortSeverity.LIGHT -> IceBlue
}

fun effortBadgeColor(value: Double?, scale: EffortScale, limeAccent: Color): Color {
    if (value == null) return TextMuted
    val severity = WorkoutHistoryEditorEngine.severityForEffort(value, scale)
    return effortSeverityColor(severity, limeAccent)
}

/**
 * 15-minute Rest Timer Wheel Modal with dual scrollable Minutes (0..15) and Seconds (00..55)
 * wheels plus quick preset pills.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RestTimerWheelSheet(
    initialSeconds: Int,
    onDismiss: () -> Unit,
    onApply: (Int) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    val clamped = initialSeconds.coerceIn(15, 900)
    var selectedMin by remember { mutableIntStateOf(clamped / 60) }
    var selectedSec by remember { mutableIntStateOf(((clamped % 60) / 5) * 5) }

    val minutesList = remember { (0..15).toList() }
    val secondsList = remember { (0..55 step 5).toList() }
    val totalSelectedSec = (selectedMin * 60 + selectedSec).coerceIn(5, 900)
    val quickPresets = listOf(45, 60, 90, 120, 180, 300)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = SurfaceCard,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Timer, contentDescription = null, tint = accent)
                    Text(
                        text = tr("Rest Timer (up to 15 min)", "Descanso (hasta 15 min)"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
                Text(
                    text = UnitFormatter.formatTimer(totalSelectedSec.toLong()),
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }

            // Dual Scroll Wheel Picker
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WheelNumberColumn(
                    label = tr("Minutes", "Minutos"),
                    values = minutesList,
                    selected = selectedMin,
                    formatValue = { "%02d".format(it) },
                    onSelect = { m ->
                        selectedMin = m
                        if (m == 15) selectedSec = 0
                    },
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = ":",
                    style = MaterialTheme.typography.headlineLarge.copy(fontFamily = JetBrainsMonoFamily),
                    color = TextSecondary
                )
                WheelNumberColumn(
                    label = tr("Seconds", "Segundos"),
                    values = secondsList,
                    selected = selectedSec,
                    formatValue = { "%02d".format(it) },
                    onSelect = { s ->
                        selectedSec = if (selectedMin == 15) 0 else s
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Quick Presets Row
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPresets.forEach { sec ->
                    val active = totalSelectedSec == sec
                    Surface(
                        onClick = {
                            selectedMin = sec / 60
                            selectedSec = sec % 60
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) accentContainer else SurfaceElevated,
                        modifier = Modifier.border(
                            1.dp,
                            if (active) accent else BorderSubtle,
                            RoundedCornerShape(10.dp)
                        )
                    ) {
                        Text(
                            text = UnitFormatter.formatTimer(sec.toLong()),
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                            color = if (active) accent else TextPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onApply(totalSelectedSec)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("rest_wheel_apply_button")
            ) {
                Text(
                    text = "${tr("Start", "Iniciar")} ${UnitFormatter.formatTimer(totalSelectedSec.toLong())}",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WheelNumberColumn(
    label: String,
    values: List<Int>,
    selected: Int,
    formatValue: (Int) -> String,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val listState = rememberLazyListState()

    LaunchedEffect(selected) {
        val idx = values.indexOf(selected).coerceAtLeast(0)
        listState.animateScrollToItem((idx - 1).coerceAtLeast(0))
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = SurfaceElevated,
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
        ) {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(values, key = { it }) { v ->
                    val isSel = v == selected
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) accentContainer else Color.Transparent)
                            .border(
                                width = if (isSel) 1.dp else 0.dp,
                                color = if (isSel) accent else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable { onSelect(v) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = formatValue(v),
                            style = MaterialTheme.typography.titleLarge.copy(fontFamily = JetBrainsMonoFamily),
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSel) accent else TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

/**
 * Color-coded descriptive RPE/RIR Effort Scale Picker Bottom Sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EffortScalePickerSheet(
    effortScale: EffortScale,
    currentValue: Double?,
    onSelect: (Double?) -> Unit,
    onDismiss: () -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val options = remember(effortScale) { WorkoutHistoryEditorEngine.effortOptionsFor(effortScale) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = tr("Rate set effort (${effortScale.label})", "Esfuerzo de la serie (${effortScale.label})"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = if (effortScale == EffortScale.RIR) {
                            tr("Reps in Reserve — how many clean reps were left", "Repeticiones en reserva — cuántas reps limpias te quedaban")
                        } else {
                            tr("Rate of Perceived Exertion — 6 light to 10 failure", "Esfuerzo percibido — de 6 ligero a 10 fallo muscular")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            options.forEach { opt ->
                val color = effortSeverityColor(opt.severity, accent)
                val selected = currentValue != null && kotlin.math.abs(currentValue - opt.value) < 0.2
                Surface(
                    onClick = {
                        onSelect(opt.value)
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) color.copy(alpha = 0.18f) else SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) color else BorderSubtle,
                            shape = RoundedCornerShape(14.dp)
                        )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = color.copy(alpha = 0.18f)
                        ) {
                            Text(
                                text = opt.badge,
                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                fontWeight = FontWeight.Bold,
                                color = color,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = opt.title(isEs),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = opt.subtitle(isEs),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            TextButton(
                onClick = {
                    onSelect(null)
                    onDismiss()
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text(tr("Clear rating", "Quitar valoración"), color = TextSecondary)
            }
        }
    }
}
