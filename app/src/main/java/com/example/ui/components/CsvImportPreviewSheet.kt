package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ExerciseItem
import com.example.data.model.WeightUnit
import com.example.domain.CsvImportResult
import com.example.domain.DataImportParser
import com.example.domain.ExerciseLocalization
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CsvImportPreviewSheet(
    rawCsv: String,
    allExercises: List<ExerciseItem>,
    defaultUnit: WeightUnit,
    onDismiss: () -> Unit,
    onConfirmImport: (CsvImportResult) -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    var assumePounds by remember(defaultUnit) { mutableStateOf(defaultUnit == WeightUnit.LB) }
    val preview = remember(rawCsv, allExercises, assumePounds) {
        DataImportParser.previewCsvImport(rawCsv, allExercises, assumePounds)
    }
    val manualMapping = remember(rawCsv) { mutableStateMapOf<String, ExerciseItem?>() }

    val hasData = preview.workouts.isNotEmpty() || preview.bodyWeights.isNotEmpty()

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
                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = accent, modifier = Modifier.size(22.dp))
                Text(
                    text = tr("CSV Import Preview", "Vista previa de importación CSV"),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
            }

            // Detected format & summary
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (hasData) accentContainer else RoseRed.copy(alpha = 0.14f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (hasData) accent.copy(alpha = 0.4f) else RoseRed.copy(alpha = 0.4f),
                        RoundedCornerShape(14.dp)
                    )
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (hasData) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                            contentDescription = null,
                            tint = if (hasData) accent else RoseRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = preview.formatDetected,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (hasData) accent else RoseRed
                        )
                    }
                    if (preview.bodyWeights.isNotEmpty()) {
                        Text(
                            text = if (isEs) {
                                "${preview.bodyWeights.size} registros de peso corporal detectados."
                            } else {
                                "${preview.bodyWeights.size} body weight entries detected."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    } else if (preview.workouts.isNotEmpty()) {
                        Text(
                            text = if (isEs) {
                                "${preview.workouts.size} entrenamientos · ${preview.totalSets} series · ${preview.matchedExerciseCount} ejercicios reconocidos"
                            } else {
                                "${preview.workouts.size} workouts · ${preview.totalSets} sets · ${preview.matchedExerciseCount} catalog matches"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary
                        )
                    } else {
                        Text(
                            text = tr(
                                "No valid workouts or weigh-ins were detected in this CSV.",
                                "No se detectaron entrenamientos ni pesos válidos en este CSV."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = RoseRed
                        )
                    }
                }
            }

            // Unit selector for generic "Weight" columns
            Text(
                text = tr(
                    "Default unit for generic Weight columns (Strong / FitNotes):",
                    "Unidad si el CSV usa una columna genérica de Peso:"
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            SegmentedPillToggle(
                options = listOf(tr("Kilograms (kg)", "Kilogramos (kg)"), tr("Pounds (lb)", "Libras (lb)")),
                selectedIndex = if (assumePounds) 1 else 0,
                onSelect = { assumePounds = (it == 1) }
            )

            // Interactive mapper for unknown exercises
            if (preview.unmatchedExercises.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = AmberContainer.copy(alpha = 0.45f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, AmberAccent.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = if (isEs) {
                                "${preview.unmatchedExercises.size} ejercicio(s) sin coincidencia exacta — elige un equivalente o déjalo como está:"
                            } else {
                                "${preview.unmatchedExercises.size} unmatched exercise(s) — tap a catalog match or keep original:"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = AmberAccent
                        )

                        preview.unmatchedExercises.take(12).forEach { candidate ->
                            val chosen = manualMapping[candidate.rawName]
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "${candidate.rawName} (${candidate.occurrenceCount}×)",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    val keepSelected = chosen == null
                                    Surface(
                                        onClick = { manualMapping.remove(candidate.rawName) },
                                        shape = CircleShape,
                                        color = if (keepSelected) accent else SurfaceElevated,
                                        modifier = Modifier.border(
                                            1.dp,
                                            if (keepSelected) accent else BorderSubtle,
                                            CircleShape
                                        )
                                    ) {
                                        Text(
                                            text = tr("Keep original", "Dejar original"),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (keepSelected) onAccent else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    candidate.suggestions.forEach { sug ->
                                        val sel = chosen?.id == sug.id
                                        Surface(
                                            onClick = { manualMapping[candidate.rawName] = sug },
                                            shape = CircleShape,
                                            color = if (sel) accent else SurfaceElevated,
                                            modifier = Modifier.border(
                                                1.dp,
                                                if (sel) accent else BorderSubtle,
                                                CircleShape
                                            )
                                        ) {
                                            Text(
                                                text = ExerciseLocalization.exerciseName(sug, isEs),
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (sel) onAccent else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    val finalized = DataImportParser.applyExerciseMapping(preview, manualMapping.toMap())
                    onConfirmImport(finalized)
                    onDismiss()
                },
                enabled = hasData,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("confirm_csv_import_button")
            ) {
                Text(
                    text = if (preview.bodyWeights.isNotEmpty()) {
                        if (isEs) "Importar ${preview.bodyWeights.size} pesajes" else "Import ${preview.bodyWeights.size} weigh-ins"
                    } else {
                        if (isEs) "Importar ${preview.workouts.size} entrenamientos" else "Import ${preview.workouts.size} workouts"
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
