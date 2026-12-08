package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.BodyWeightEntry
import com.example.data.model.ExerciseItem
import com.example.data.model.UserSettings
import com.example.domain.AlertSeverity
import com.example.domain.ExerciseGuidance
import com.example.domain.ExerciseLocalization
import com.example.domain.ExerciseSafetyAdvisor
import com.example.domain.UnitFormatter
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseCoachBottomBar(
    exercise: ExerciseItem,
    mode: String = exercise.defaultMode,
    settings: UserSettings,
    bodyWeights: List<BodyWeightEntry>,
    allExercises: List<ExerciseItem>,
    exerciseMap: Map<String, ExerciseItem>,
    onSwapToSafeAlternative: ((ExerciseItem) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    val guidance = remember(
        exercise.id,
        settings.ageYears,
        settings.heightCm,
        settings.profileWeightKg,
        settings.healthConditions,
        settings.unit,
        bodyWeights.firstOrNull()?.weightKg,
        isEs
    ) {
        ExerciseSafetyAdvisor.buildGuidance(
            exercise = exercise,
            settings = settings,
            bodyWeights = bodyWeights,
            exerciseMap = exerciseMap,
            allExercises = allExercises,
            isEs = isEs
        )
    }

    var expanded by remember(exercise.id) { mutableStateOf(false) }

    val statusColor = when (guidance.highestSeverity) {
        AlertSeverity.AVOID -> RoseRed
        AlertSeverity.CAUTION -> AmberAccent
        AlertSeverity.INFO -> accent
    }

    val limitChip = guidance.safeLimit.recommendedMaxLoadKg?.let { kg ->
        "${tr("Limit", "Límite")}: ~${UnitFormatter.formatWeight(kg, settings.unit)}"
    } ?: if (guidance.safeLimit.hasCompleteProfile) {
        guidance.safeLimit.profileSummary
    } else {
        tr("Set age/height", "Pon edad/altura")
    }

    Surface(
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        color = SurfaceCard,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp))
            .pointerInput(exercise.id) {
                detectVerticalDragGestures { _, dragAmount ->
                    if (dragAmount < -18f) {
                        expanded = true
                    }
                }
            }
            .clickable { expanded = true }
            .testTag("exercise_coach_bottom_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Drag pill indicator
            Box(
                modifier = Modifier
                    .width(38.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(statusColor.copy(alpha = 0.55f))
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (guidance.highestSeverity != AlertSeverity.INFO) Icons.Filled.WarningAmber else Icons.Filled.HealthAndSafety,
                        contentDescription = null,
                        tint = statusColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        val headline = when (guidance.highestSeverity) {
                            AlertSeverity.AVOID -> guidance.medicalAlerts.firstOrNull()?.title ?: tr("Avoid / Adjust", "Evitar / Ajustar")
                            AlertSeverity.CAUTION -> guidance.medicalAlerts.firstOrNull()?.title ?: tr("Caution & Guide", "Precaución y Guía")
                            AlertSeverity.INFO -> tr("Benefits · How-To · Safe Limit", "En qué ayuda · Cómo hacerlo · Límite")
                        }
                        Text(
                            text = headline,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$limitChip · ${tr("Swipe up", "Desliza ↑")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = accentContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(tr("Guide", "Guía"), style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                        Icon(Icons.Filled.KeyboardArrowUp, contentDescription = tr("Expand guide", "Abrir guía"), tint = accent, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }

    if (expanded) {
        ModalBottomSheet(
            onDismissRequest = { expanded = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            ExerciseCoachSheetContent(
                exercise = exercise,
                mode = mode,
                guidance = guidance,
                isEs = isEs,
                onSwapToSafeAlternative = onSwapToSafeAlternative?.let { swap ->
                    { alt ->
                        expanded = false
                        swap(alt)
                    }
                }
            )
        }
    }
}

@Composable
fun ExerciseCoachSheetContent(
    exercise: ExerciseItem,
    mode: String,
    guidance: ExerciseGuidance,
    isEs: Boolean,
    onSwapToSafeAlternative: ((ExerciseItem) -> Unit)? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = ExerciseLocalization.exerciseName(exercise, isEs),
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            Text(
                text = "${ExerciseLocalization.targetMuscle(exercise.tg, isEs)} · ${ExerciseLocalization.equipment(exercise.eq, isEs)}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }

        // Animated technique preview
        item {
            ExerciseAnimatedDemoCard(exercise = exercise, mode = mode)
        }

        // Medical / Age / Joint Alert Cards
        if (guidance.medicalAlerts.isNotEmpty()) {
            guidance.medicalAlerts.forEach { alert ->
                item {
                    val isAvoid = alert.severity == AlertSeverity.AVOID
                    val alertColor = if (isAvoid) RoseRed else AmberAccent
                    val bgColor = if (isAvoid) RoseRed.copy(alpha = 0.14f) else AmberContainer.copy(alpha = 0.65f)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = bgColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, alertColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.WarningAmber, contentDescription = null, tint = alertColor, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isAvoid) "${tr("AVOID / MODIFY", "EVITAR / ADAPTAR")} · ${alert.title}" else alert.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = alertColor
                                )
                            }
                            Text(alert.detail, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                        }
                    }
                }
            }
        }

        // 1-Tap Safer Alternative / Regression button
        guidance.safeAlternative?.let { alt ->
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberAccent.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                tr("Safer / easier option", "Opción más segura / accesible"),
                                style = MaterialTheme.typography.labelSmall,
                                color = AmberAccent,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = ExerciseLocalization.exerciseName(alt, isEs),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        if (onSwapToSafeAlternative != null) {
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = { onSwapToSafeAlternative(alt) },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Switch", "Cambiar"), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Safe Limit Card (Calculated from Age + Height + Weight)
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = accentContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Speed, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Text(
                            text = tr("Personalized Safe Limit", "Límite Seguro Personalizado"),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                    }
                    Text(
                        text = guidance.safeLimit.profileSummary,
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = guidance.safeLimit.loadGuidance,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "${tr("Suggested zone", "Zona recomendada")}: ${guidance.safeLimit.repsAndIntensity}",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                    Text(
                        text = guidance.safeLimit.recoveryNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Benefits Card ("¿En qué ayuda?")
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Text(tr("How it helps", "¿En qué ayuda?"), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    Text(guidance.benefits, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                }
            }
        }

        // How-To Form Steps & Breathing Card ("Cómo hacerlo bien")
        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                        Text(tr("How to do it safely", "Cómo hacerlo paso a paso"), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                    }
                    guidance.howToSteps.forEachIndexed { idx, stepText ->
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(SurfaceHighest),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(stepText, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f))
                        }
                    }
                    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Air, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(16.dp))
                        Text(
                            text = guidance.breathingCue,
                            style = MaterialTheme.typography.bodySmall,
                            color = AmberAccent
                        )
                    }
                }
            }
        }
    }
}
