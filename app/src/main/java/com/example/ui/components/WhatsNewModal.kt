package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CURRENT_WHATS_NEW_VERSION
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr

private data class WhatsNewFeature(
    val icon: ImageVector,
    val titleEn: String,
    val titleEs: String,
    val descEn: String,
    val descEs: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsNewModal(
    onDismiss: () -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary

    val features = listOf(
        WhatsNewFeature(
            icon = Icons.Filled.AutoAwesome,
            titleEn = "Seasonal Engine, Shake-for-Snow & Advent",
            titleEs = "Temas Estacionales, Nieve al Agitar y Adviento",
            descEn = "Twinkling Christmas lights, Halloween & Spring themes, shake-to-snow sensor particles, and a 24-day December Advent Calendar.",
            descEs = "Luces navideñas animadas, temas Halloween y Primavera, nieve al agitar el móvil y Calendario de Adviento de 24 días."
        ),
        WhatsNewFeature(
            icon = Icons.Filled.Tune,
            titleEn = "Google Cloud Sync & Optional AI Coach",
            titleEs = "Sincronización Google Cloud y Coach IA Opcional",
            descEn = "Local-first with optional Google Sign-In Firestore sync (photos stay private on-device) and an optional Gemini AI Coach in Settings → Modules.",
            descEs = "100% local con sincronización opcional en Google/Firestore (fotos privadas en el móvil) y Coach IA opcional en Ajustes → Módulos."
        ),
        WhatsNewFeature(
            icon = Icons.Filled.Timer,
            titleEn = "Live Rest Notifications, Reminders & Widgets",
            titleEs = "Notificaciones de Descanso, Recordatorios y Widgets",
            descEn = "Control rest timers (+15s / Skip) from the lock screen, schedule daily reminders & Sunday streak rescue, and pin 2 native Home widgets.",
            descEs = "Controla descansos (+15s / Saltar) desde la pantalla de bloqueo, programa avisos diarios y fija 2 widgets nativos en tu inicio."
        ),
        WhatsNewFeature(
            icon = Icons.Filled.Image,
            titleEn = "QR Sharing, A4 PDF, .ics & Strong/Hevy Import",
            titleEs = "Compartir QR, PDF A4, .ics e Importador Strong/Hevy",
            descEn = "Share routines via QR or OG1 codes, print A4 routine sheets, export .ics calendars, and import CSVs with interactive exercise mapping.",
            descEs = "Comparte rutinas por QR o código OG1, imprime hojas PDF A4, exporta calendarios .ics e importa CSVs de Strong, Hevy y FitNotes."
        ),
        WhatsNewFeature(
            icon = Icons.Filled.Edit,
            titleEn = "Body Measurements, Progress Photos & Health Connect",
            titleEs = "Medidas Corporales, Fotos de Progreso y Health Connect",
            descEn = "Track 10 body metrics, compare private before/after photos, edit past workouts, and connect Android Health Connect from Settings.",
            descEs = "Registra 10 medidas corporales, compara fotos privadas antes/después, edita entrenos pasados y abre Android Health Connect."
        )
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accentContainer)
                        .border(1.5.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
                }
                Column {
                    Text(
                        text = tr("What's New in openGym", "Novedades en openGym"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = "v$CURRENT_WHATS_NEW_VERSION",
                        style = MaterialTheme.typography.labelLarge,
                        color = accent
                    )
                }
            }

            Spacer(Modifier.height(2.dp))

            features.forEachIndexed { idx, item ->
                val tint = when (idx % 3) {
                    0 -> accent
                    1 -> IceBlue
                    else -> AmberAccent
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tint.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(item.icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = tr(item.titleEn, item.titleEs),
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = tr(item.descEn, item.descEs),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(4.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("whats_new_got_it_button")
            ) {
                Text(tr("Got it, let's train!", "¡Entendido, a entrenar!"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
