package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickLogModalSheet(
    selectedDateIso: String,
    onDismiss: () -> Unit,
    onSave: (notes: String, routineName: String) -> Boolean
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    var routineTitle by remember { mutableStateOf("") }
    var notesText by remember { mutableStateOf("") }
    var parseError by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                tr("Quick log workout", "Registro rápido de entreno"),
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )
            Text(
                tr(
                    "Type one exercise per line (e.g. \"Bench Press 80x8, 80x8\" or \"Plank 60s, 45s\").",
                    "Escribe un ejercicio por línea (ej. \"Press banca 80x8, 80x8\" o \"Plancha 60s, 45s\")."
                ),
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = routineTitle,
                    onValueChange = { routineTitle = it },
                    label = { Text(tr("Session name", "Nombre de sesión")) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = selectedDateIso,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(tr("Date", "Fecha")) },
                    singleLine = true,
                    modifier = Modifier.weight(0.9f)
                )
            }
            OutlinedTextField(
                value = notesText,
                onValueChange = {
                    notesText = it
                    parseError = false
                },
                label = { Text(tr("Workout lines", "Líneas del entrenamiento")) },
                placeholder = { Text("Press banca 80x8, 80x8, 75x10\nFlexiones 15, 12, 10") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )
            if (parseError) {
                Text(
                    tr("Could not parse any exercises. Write at least one line.", "No se pudo interpretar ningún ejercicio."),
                    style = MaterialTheme.typography.bodySmall,
                    color = AmberAccent
                )
            }
            Button(
                onClick = {
                    val ok = onSave(notesText, routineTitle.trim())
                    if (!ok) parseError = true
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr("Save Workout", "Guardar entrenamiento"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
