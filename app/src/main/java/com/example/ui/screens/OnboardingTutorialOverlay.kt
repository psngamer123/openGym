package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.ViewAgenda
import androidx.compose.material.icons.filled.ViewCarousel
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.FreezePolicy
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutViewMode
import com.example.domain.StarterPlans
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.OpenGymCard
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.IceBlue
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr

/**
 * Clean 4-step first-run onboarding matching original openGym:
 * 1) Welcome + Language + Weight unit (kg / lb)
 * 2) Pick a starter plan or create your own
 * 3) Week streak & freeze policy
 * 4) Preferred workout view (One exercise per page vs Full list)
 */
@Composable
fun OnboardingTutorialOverlay(
    settings: UserSettings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectUnit: (WeightUnit) -> Unit,
    onSelectFreezePolicy: (FreezePolicy) -> Unit,
    onSelectWorkoutView: (WorkoutViewMode) -> Unit,
    onFinishWithStarterPlan: (String) -> Unit,
    onFinishAndCreateOwnPlan: () -> Unit,
    onSkip: () -> Unit
) {
    val isEs = LocalAppIsEs.current
    var step by remember { mutableIntStateOf(0) }
    var selectedStarterKey by remember { mutableStateOf("ppl") }
    var wantCustomPlan by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }

    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {}
            )
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.10f),
                        ObsidianBg,
                        ObsidianBg
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar: 4-step indicator + skip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    repeat(4) { idx ->
                        Box(
                            modifier = Modifier
                                .height(6.dp)
                                .width(if (idx == step) 28.dp else 10.dp)
                                .clip(CircleShape)
                                .background(if (idx <= step) accent else SurfaceElevated)
                        )
                    }
                }
                TextButton(
                    onClick = onSkip,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(tr("Skip", "Omitir"), color = TextSecondary)
                }
            }

            // Step content
            AnimatedContent(
                targetState = step,
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                label = "tutorial_step"
            ) { curStep ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    when (curStep) {
                        0 -> {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(accent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.FitnessCenter,
                                    contentDescription = null,
                                    tint = onAccent,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Text(
                                text = tr("Welcome to openGym", "Bienvenido a openGym"),
                                style = MaterialTheme.typography.displaySmall,
                                color = TextPrimary
                            )
                            Text(
                                text = tr(
                                    "Your private, offline-first workout planner and strength progression tracker. Everything stays on your device.",
                                    "Tu diario privado de entrenamiento y progresión de fuerza. Todo funciona sin conexión y se guarda en tu dispositivo."
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                            )
                            OpenGymCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Translate, contentDescription = null, tint = accent)
                                        Spacer(Modifier.width(8.dp))
                                        Text(tr("Language", "Idioma"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    }
                                    LanguageSelectorRow(
                                        selected = settings.language,
                                        onOpenPicker = { showLanguagePicker = true }
                                    )
                                }
                            }
                            OpenGymCard {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.MonitorWeight, contentDescription = null, tint = accent)
                                        Spacer(Modifier.width(8.dp))
                                        Text(tr("Weight unit", "Unidad de peso"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    }
                                    SegmentedPillToggle(
                                        options = listOf("kg", "lb"),
                                        selectedIndex = if (settings.unit == WeightUnit.KG) 0 else 1,
                                        onSelect = { idx ->
                                            onSelectUnit(if (idx == 0) WeightUnit.KG else WeightUnit.LB)
                                        }
                                    )
                                }
                            }
                        }

                        1 -> {
                            Text(
                                text = tr("Start with a plan", "Comienza con un plan"),
                                style = MaterialTheme.typography.headlineLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = tr(
                                    "Load a ready-to-train starter plan or create your own routine from scratch.",
                                    "Carga un plan inicial listo para entrenar o crea tu propia rutina desde cero."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            Surface(
                                onClick = { wantCustomPlan = false },
                                shape = RoundedCornerShape(18.dp),
                                color = if (!wantCustomPlan) accentContainer else SurfaceCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, if (!wantCustomPlan) accent else BorderSubtle, RoundedCornerShape(18.dp))
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tr("Load starter plan", "Cargar plan inicial"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(tr("Pick a split with pre-built exercises & progression", "Elige una división con ejercicios y progresión listos"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    if (!wantCustomPlan) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent)
                                    }
                                }
                            }

                            if (!wantCustomPlan) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    StarterPlans.all.take(5).forEach { plan ->
                                        val isPicked = selectedStarterKey == plan.key
                                        Surface(
                                            onClick = { selectedStarterKey = plan.key },
                                            shape = RoundedCornerShape(14.dp),
                                            color = SurfaceElevated,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .border(1.dp, if (isPicked) accent else BorderSubtle, RoundedCornerShape(14.dp))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(plan.localizedTitle(isEs), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                                    Text(plan.localizedSubtitle(isEs), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                                }
                                                if (isPicked) {
                                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Surface(
                                onClick = { wantCustomPlan = true },
                                shape = RoundedCornerShape(18.dp),
                                color = if (wantCustomPlan) accentContainer else SurfaceCard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, if (wantCustomPlan) accent else BorderSubtle, RoundedCornerShape(18.dp))
                            ) {
                                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.EditNote, contentDescription = null, tint = AmberAccent)
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tr("Create my own plan", "Crear mi propio plan"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                        Text(tr("Open the routine builder after finishing setup", "Abre el creador de rutinas al terminar"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                    }
                                    if (wantCustomPlan) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent)
                                    }
                                }
                            }
                        }

                        2 -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.LocalFireDepartment, contentDescription = null, tint = AmberAccent, modifier = Modifier.size(30.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(tr("Week Streak & Freezes", "Racha semanal y congelaciones"), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                            }
                            Text(
                                text = tr(
                                    "Your streak counts consecutive weeks with at least 1 workout. Choose how forgiving freeze shields should be:",
                                    "Tu racha cuenta semanas seguidas con al menos 1 entrenamiento. Elige cuántas congelaciones quieres para protegerla:"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            val policies = listOf(
                                Triple(
                                    FreezePolicy.NONE,
                                    tr("No freezes", "Sin congelaciones"),
                                    tr("Strict: miss a week and your streak resets to 0.", "Estricto: si faltas una semana, la racha vuelve a 0.")
                                ),
                                Triple(
                                    FreezePolicy.GENTLE,
                                    tr("Gentle (1 freeze)", "Suave (1 congelación)"),
                                    tr("Balanced: earn 1 freeze shield after 4 consistent weeks.", "Equilibrado: ganas 1 escudo tras 4 semanas seguidas.")
                                ),
                                Triple(
                                    FreezePolicy.GENEROUS,
                                    tr("Generous (2 freezes)", "Generosa (2 congelaciones)"),
                                    tr("Flexible: store up to 2 shields with frosty calendar protection.", "Flexible: guarda hasta 2 escudos con lavado escarchado.")
                                )
                            )
                            policies.forEach { (policy, title, desc) ->
                                val selected = settings.freezePolicy == policy
                                Surface(
                                    onClick = { onSelectFreezePolicy(policy) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) accentContainer else SurfaceCard,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, if (selected) accent else BorderSubtle, RoundedCornerShape(16.dp))
                                ) {
                                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Filled.AcUnit,
                                            contentDescription = null,
                                            tint = if (policy == FreezePolicy.NONE) TextSecondary else IceBlue
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            Text(desc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                        if (selected) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent)
                                        }
                                    }
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = tr("How do you like to log?", "¿Cómo prefieres ver el entrenamiento?"),
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = tr(
                                    "You can switch views anytime during a workout or from Settings.",
                                    "Puedes cambiar de vista en cualquier momento durante la sesión o en Configuración."
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )

                            val modes = listOf(
                                Triple(
                                    WorkoutViewMode.PAGE,
                                    Icons.Filled.ViewCarousel,
                                    tr("One exercise per page", "Un ejercicio por página") to tr("Focused card view with form demo & automatic progression hints.", "Vista enfocada con animación y sugerencias de progresión.")
                                ),
                                Triple(
                                    WorkoutViewMode.LIST,
                                    Icons.Filled.ViewAgenda,
                                    tr("Full workout list", "Lista completa del entrenamiento") to tr("See all exercises at once with quick set checkmarks.", "Ve todos los ejercicios a la vez con checks rápidos.")
                                )
                            )
                            modes.forEach { (mode, icon, pair) ->
                                val selected = settings.workoutViewMode == mode
                                Surface(
                                    onClick = { onSelectWorkoutView(mode) },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) accentContainer else SurfaceCard,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.5.dp, if (selected) accent else BorderSubtle, RoundedCornerShape(16.dp))
                                ) {
                                    Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(icon, contentDescription = null, tint = accent)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(pair.first, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            Text(pair.second, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                                        }
                                        if (selected) {
                                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = accent)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Bottom navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step-- },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(tr("Back", "Atrás"), color = TextPrimary)
                    }
                }
                Button(
                    onClick = {
                        if (step < 3) {
                            step++
                        } else {
                            if (wantCustomPlan) onFinishAndCreateOwnPlan()
                            else onFinishWithStarterPlan(selectedStarterKey)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .testTag("onboarding_next_button")
                ) {
                    Text(
                        text = if (step < 3) tr("Continue", "Continuar")
                        else if (wantCustomPlan) tr("Create my plan", "Crear mi plan")
                        else tr("Save & start", "Guardar y empezar"),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (showLanguagePicker) {
            LanguagePickerSheet(
                selected = settings.language,
                onSelect = onSelectLanguage,
                onDismiss = { showLanguagePicker = false }
            )
        }
    }
}
