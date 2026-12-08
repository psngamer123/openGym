package com.example.ui.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.firebase.AiCoachUiState
import com.example.firebase.AiGeneratedPlan
import com.example.firebase.AiPlanRequest
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AiCoachSheet(
    aiState: AiCoachUiState,
    initialTab: Int = 0,
    onGeneratePlan: (AiPlanRequest) -> Unit,
    onAnalyzeProgress: () -> Unit,
    onApplyGeneratedPlan: (AiGeneratedPlan) -> Unit,
    onResetState: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    var activeTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    var goal by remember { mutableStateOf("Hypertrophy & Muscle") }
    var daysPerWeek by remember { mutableIntStateOf(4) }
    var experience by remember { mutableStateOf("Intermediate") }
    var equipment by remember { mutableStateOf("Full Commercial Gym") }
    var notes by remember { mutableStateOf("") }

    val goals = listOf(
        "Hypertrophy & Muscle" to tr("Hypertrophy", "Hipertrofia"),
        "Max Strength" to tr("Strength", "Fuerza"),
        "Fat Loss & Conditioning" to tr("Recomposition", "Recomposición"),
        "Athletic & Balanced" to tr("Athletic", "Atlético")
    )
    val levels = listOf(
        "Beginner" to tr("Beginner", "Principiante"),
        "Intermediate" to tr("Intermediate", "Intermedio"),
        "Advanced" to tr("Advanced", "Avanzado")
    )
    val eqPresets = listOf(
        "Full Commercial Gym" to tr("Full Gym", "Gimnasio completo"),
        "Home Dumbbells" to tr("Home Dumbbells", "Mancuernas en casa"),
        "Bodyweight Only" to tr("Bodyweight", "Peso corporal")
    )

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoAwesome,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        text = tr("AI Training Coach", "Coach IA de Entrenamiento"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            "Optional module • Generates plans from your catalog & analyzes plateaus",
                            "Módulo opcional • Crea planes con tu catálogo y analiza mesetas"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Tab switcher
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = activeTab == 0,
                    onClick = {
                        activeTab = 0
                        onResetState()
                    },
                    label = { Text(tr("Plan Generator", "Generar Plan")) },
                    leadingIcon = { Icon(Icons.Filled.AutoAwesome, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_tab_plan")
                )
                FilterChip(
                    selected = activeTab == 1,
                    onClick = {
                        activeTab = 1
                        onResetState()
                    },
                    label = { Text(tr("Progress Analyst", "Analizar Progreso")) },
                    leadingIcon = { Icon(Icons.Filled.Insights, null, Modifier.size(16.dp)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_tab_analyst")
                )
            }

            if (activeTab == 0) {
                Text(tr("Primary Goal", "Objetivo principal"), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    goals.forEach { (value, label) ->
                        FilterChip(
                            selected = goal == value,
                            onClick = { goal = value },
                            label = { Text(label) }
                        )
                    }
                }

                Text(
                    text = "${tr("Days per week:", "Días por semana:")} $daysPerWeek",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (2..6).forEach { d ->
                        FilterChip(
                            selected = daysPerWeek == d,
                            onClick = { daysPerWeek = d },
                            label = { Text("${d}d") }
                        )
                    }
                }

                Text(tr("Experience & Equipment", "Nivel y equipamiento"), style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    levels.forEach { (value, label) ->
                        FilterChip(
                            selected = experience == value,
                            onClick = { experience = value },
                            label = { Text(label) }
                        )
                    }
                }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    eqPresets.forEach { (value, label) ->
                        FilterChip(
                            selected = equipment == value,
                            onClick = { equipment = value },
                            label = { Text(label) }
                        )
                    }
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it.take(200) },
                    label = { Text(tr("Optional focus or limitations", "Enfoque o limitaciones (opcional)")) },
                    placeholder = { Text(tr("e.g., extra upper back, 45 min max", "ej., énfasis espalda, máx. 45 min")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        onGeneratePlan(
                            AiPlanRequest(
                                goal = goal,
                                daysPerWeek = daysPerWeek,
                                experience = experience,
                                equipmentPreset = equipment,
                                notes = notes.trim(),
                                isSpanish = isEs
                            )
                        )
                    },
                    enabled = aiState !is AiCoachUiState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ai_generate_plan_button")
                ) {
                    if (aiState is AiCoachUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(tr("Building custom plan…", "Creando plan personalizado…"), fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Filled.AutoAwesome, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Generate Weekly Plan", "Generar Plan Semanal"), fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = tr("Analyze Training & Plateaus", "Analizar Progreso y Mesetas"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = tr(
                                "Reviews your recent logged sessions, volume trend, streak, and health notes to recommend deloads or progression tweaks.",
                                "Revisa tus últimas sesiones registradas, tendencia de volumen, racha y notas de salud para sugerir descargas o ajustes."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                Button(
                    onClick = onAnalyzeProgress,
                    enabled = aiState !is AiCoachUiState.Loading && aiState !is AiCoachUiState.StreamingAnalysis,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("ai_analyze_progress_button")
                ) {
                    if (aiState is AiCoachUiState.Loading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(tr("Analyzing workouts…", "Analizando entrenos…"), fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Filled.Insights, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(tr("Analyze My Progress", "Analizar Mi Progreso"), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Output Area
            when (aiState) {
                is AiCoachUiState.StreamingAnalysis -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = aiState.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
                is AiCoachUiState.AnalysisSuccess -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = tr("Coach Insights", "Análisis del Coach"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            Text(
                                text = aiState.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }
                }
                is AiCoachUiState.PlanSuccess -> {
                    val plan = aiState.plan
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceElevated,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = plan.planTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accent
                            )
                            if (plan.summary.isNotBlank()) {
                                Text(
                                    text = plan.summary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            plan.routines.forEach { routine ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SurfaceCard, RoundedCornerShape(12.dp))
                                        .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = routine.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    routine.exercises.forEach { ex ->
                                        Text(
                                            text = "• ${ex.displayName} — ${ex.sets} × ${ex.reps} (${ex.restSec}s)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                            }
                            Button(
                                onClick = {
                                    onApplyGeneratedPlan(plan)
                                    onDismiss()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("ai_apply_plan_button")
                            ) {
                                Icon(Icons.Filled.Check, null, Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Save Plan to My Routines", "Guardar Plan en Mis Rutinas"), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                is AiCoachUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF3F1D24), RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0xFFF87171).copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = aiState.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFCA5A5)
                        )
                    }
                }
                else -> Unit
            }
        }
    }
}
