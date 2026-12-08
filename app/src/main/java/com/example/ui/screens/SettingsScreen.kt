package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.CURRENT_WHATS_NEW_VERSION
import com.example.data.model.DEFAULT_HOME_MODULES
import com.example.data.model.DEFAULT_STATS_MODULES
import com.example.data.model.EffortScale
import com.example.data.model.ExerciseItem
import com.example.data.model.FreezePolicy
import com.example.data.model.GymProfile
import com.example.data.model.HealthCondition
import com.example.data.model.ModulePreset
import com.example.data.model.Routine
import com.example.data.model.SeasonalThemeMode
import com.example.data.model.StreakIconStyle
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutViewMode
import com.example.domain.CsvImportResult
import com.example.domain.HealthConnectAvailability
import com.example.domain.HealthConnectBridge
import com.example.domain.RoutineShareEngine
import com.example.domain.UnitFormatter
import com.example.domain.WorkoutHistoryEditorEngine
import com.example.firebase.CloudAccountInfo
import com.example.notifications.RestTimerNotificationController
import com.example.ui.components.CloudSyncCard
import com.example.ui.components.CloudSyncUiState
import com.example.ui.components.CsvImportPreviewSheet
import com.example.ui.components.LanguagePickerSheet
import com.example.ui.components.LanguageSelectorRow
import com.example.ui.components.OpenGymCard
import com.example.ui.components.ReorderableModuleList
import com.example.ui.components.SegmentedPillToggle
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.RoseRed
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.paletteForPreset
import com.example.ui.theme.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: UserSettings,
    onUpdateSettings: ((UserSettings) -> UserSettings) -> Unit,
    onMoveHomeModule: (String, Int) -> Unit,
    onReorderHomeModule: (Int, Int) -> Unit = { _, _ -> },
    onToggleHomeModuleVisibility: (String) -> Unit,
    onResetHomeModules: () -> Unit,
    onMoveStatsModule: (String, Int) -> Unit,
    onReorderStatsModule: (Int, Int) -> Unit = { _, _ -> },
    onToggleStatsModuleVisibility: (String) -> Unit,
    onResetStatsModules: () -> Unit,
    onSelectActiveGym: (String) -> Unit,
    onSaveGymProfile: (GymProfile) -> Unit,
    onDeleteGymProfile: (String) -> Unit,
    onReopenTutorial: () -> Unit,
    onQuickLogPastWorkout: (String, String, String) -> Boolean,
    onExportJson: suspend () -> String,
    onExportCsv: suspend () -> String,
    onImportJson: suspend (String, Boolean) -> Result<Int>,
    onImportCsv: suspend (String, Boolean) -> Result<CsvImportResult>,
    onApplyModulePreset: (ModulePreset) -> Unit = {},
    onApplyJustTrainingMode: (Boolean) -> Unit = {},
    onOpenWhatsNew: () -> Unit = {},
    exercises: List<ExerciseItem> = emptyList(),
    routines: List<Routine> = emptyList(),
    schedule: Map<Int, List<String>> = emptyMap(),
    exerciseMap: Map<String, ExerciseItem> = emptyMap(),
    onCommitCsvImport: suspend (CsvImportResult) -> Unit = {},
    onSyncRemindersNow: () -> Unit = {},
    cloudAccount: CloudAccountInfo? = null,
    cloudSyncState: CloudSyncUiState = CloudSyncUiState.Idle,
    onCloudSignedIn: () -> Unit = {},
    onCloudSignedOut: () -> Unit = {},
    onPushToCloud: () -> Unit = {},
    onPullFromCloud: () -> Unit = {},
    onSetSeasonalThemeMode: (SeasonalThemeMode) -> Unit = {},
    onOpenAiCoach: () -> Unit = {},
    onResetAllData: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val accentContainer = MaterialTheme.colorScheme.primaryContainer
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val activeGym = settings.activeGym

    var settingsQuery by remember { mutableStateOf("") }
    var showGoalWeightDialog by remember { mutableStateOf(false) }
    var showLanguagePicker by remember { mutableStateOf(false) }
    var showHealthProfileDialog by remember { mutableStateOf(false) }
    var showChallengesDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var editingGym by remember { mutableStateOf<GymProfile?>(null) }
    var showCustomizeTarget by remember { mutableStateOf<String?>(null) } // "home" or "stats"
    var showQuickLogSheet by remember { mutableStateOf(false) }
    var pendingJsonImportText by remember { mutableStateOf<String?>(null) }
    var pendingCsvImportText by remember { mutableStateOf<String?>(null) }
    var dataStatusMessage by remember { mutableStateOf<String?>(null) }
    var dataStatusIsError by remember { mutableStateOf(false) }
    var hasNotifPerm by remember { mutableStateOf(RestTimerNotificationController.hasNotificationPermission(context)) }
    var pendingNotificationAction by remember { mutableStateOf<(() -> Unit)?>(null) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotifPerm = granted
        if (granted) {
            pendingNotificationAction?.invoke()
            onSyncRemindersNow()
        }
        pendingNotificationAction = null
    }

    fun requestNotificationToggle(enableAction: () -> Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !RestTimerNotificationController.hasNotificationPermission(context)) {
            pendingNotificationAction = enableAction
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotifPerm = true
            enableAction()
        }
    }

    val normalizedQuery = settingsQuery.trim().lowercase()
    fun sectionMatches(keywords: String): Boolean =
        normalizedQuery.isEmpty() || keywords.contains(normalizedQuery)

    val showSecModules = sectionMatches("modules modulos presets preajustes everything todo just training solo entrenar body cuerpo health salud motivation motivacion checkin seasonal estacional christmas navidad halloween spring primavera snow nieve advent adviento lights luces ai coach ia gemini")
    val showSec1 = sectionMatches("language idioma appearance apariencia theme tema color gradient degradado streak icon icono customize personalizar home inicio stats estadisticas")
    val showSec2 = sectionMatches("streak racha freeze congelacion calendar calendario week semana goal meta weight peso kg lb unit unidad profile perfil health salud medical medico age edad height altura challenge reto")
    val showSec3 = sectionMatches("workout entrenamiento layout vista page pagina list lista effort esfuerzo rir rpe rest descanso timer temporizador sound sonido audio haptic vibracion flash awake pantalla warmup calentamiento deload descarga")
    val showSecNotifications = sectionMatches("notification notificacion notifications notificaciones reminder recordatorio reminders recordatorios alarm alarma sunday domingo streak racha widget widgets lock screen pantalla bloqueo rest descanso")
    val showSec4 = sectionMatches("gym gimnasio plate disco barbell barra dumbbell mancuerna rack inventory inventario barcode codigo")
    val showSecCloud = sectionMatches("cloud nube google sync sincronizacion sincronizar firestore account cuenta login sesion backup respaldo")
    val showSecHealthConnect = sectionMatches("health connect salud android fit google fit sync pasos peso integracion integrations")
    val showSec5 = sectionMatches("tutorial guide guia quick log registro rapido actions acciones whats new novedades version about acerca")
    val showSec6 = sectionMatches("backup copia import importar export exportar json csv strong hevy fitnotes share compartir pdf ics calendar calendario reset reiniciar borrar delete")
    val anySectionVisible = showSecModules || showSec1 || showSec2 || showSec3 || showSecNotifications || showSec4 || showSecCloud || showSecHealthConnect || showSec5 || showSec6
    val activeModulePreset = remember(settings) { WorkoutHistoryEditorEngine.activePresetFor(settings) }

    val saveJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val payload = onExportJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(payload.toByteArray(Charsets.UTF_8))
                    }
                }
            }.onSuccess {
                dataStatusMessage = if (isEs) "Copia JSON guardada en el dispositivo." else "JSON backup saved to device."
                dataStatusIsError = false
            }.onFailure { err ->
                dataStatusMessage = "${if (isEs) "Error al guardar JSON" else "Failed to save JSON"}: ${err.message}"
                dataStatusIsError = true
            }
        }
    }

    val saveCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val csv = onExportCsv()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(csv.toByteArray(Charsets.UTF_8))
                    }
                }
            }.onSuccess {
                dataStatusMessage = if (isEs) "Entrenamientos CSV exportados." else "CSV workouts exported to file."
                dataStatusIsError = false
            }.onFailure { err ->
                dataStatusMessage = "${if (isEs) "Error al guardar CSV" else "Failed to save CSV"}: ${err.message}"
                dataStatusIsError = true
            }
        }
    }

    val openJsonLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
            }.onSuccess { text ->
                if (text.isBlank()) {
                    dataStatusMessage = if (isEs) "El archivo JSON estaba vacío." else "Selected JSON file was empty."
                    dataStatusIsError = true
                } else {
                    pendingJsonImportText = text
                }
            }.onFailure { err ->
                dataStatusMessage = "${if (isEs) "No se pudo leer el archivo" else "Could not read file"}: ${err.message}"
                dataStatusIsError = true
            }
        }
    }

    val openCsvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }.orEmpty()
                }
            }.onSuccess { text ->
                if (text.isBlank()) {
                    dataStatusMessage = if (isEs) "El archivo CSV estaba vacío." else "Selected CSV file was empty."
                    dataStatusIsError = true
                } else {
                    pendingCsvImportText = text
                }
            }.onFailure { err ->
                dataStatusMessage = "${if (isEs) "No se pudo leer el archivo" else "Could not read file"}: ${err.message}"
                dataStatusIsError = true
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .statusBarsPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = tr("Back", "Atrás"), tint = TextPrimary)
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(tr("Settings", "Configuración"), style = MaterialTheme.typography.headlineLarge, color = TextPrimary)
                }
            }

            // Live Settings Search Bar (openGym v1.4.0)
            item(key = "settings_search_bar") {
                OutlinedTextField(
                    value = settingsQuery,
                    onValueChange = { settingsQuery = it },
                    placeholder = { Text(tr("Search settings (language, plates, timer, backup...)", "Buscar ajustes (idioma, discos, descanso, copia...)")) },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (settingsQuery.isNotEmpty()) {
                            IconButton(onClick = { settingsQuery = "" }) {
                                Icon(Icons.Filled.Close, contentDescription = tr("Clear", "Limpiar"), tint = TextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = accent,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!anySectionVisible) {
                item(key = "settings_empty_search") {
                    OpenGymCard {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(tr("No settings match \"$settingsQuery\"", "Ningún ajuste coincide con \"$settingsQuery\""), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(tr("Try words like language, theme, plates, timer, backup, or health.", "Prueba palabras como idioma, tema, discos, descanso, copia o salud."), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }

            // 0. Modules & Presets Hub (matches openGym Settings -> Modules)
            if (showSecModules) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Widgets, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            Text(tr("Modules", "Módulos"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Text(
                            text = tr(
                                "Turn sections off anytime without deleting your data.",
                                "Oculta cualquier sección cuando quieras sin borrar tus datos guardados."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        // 3 One-Tap Presets: Everything / Training & Body / Just Training
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                ModulePreset.EVERYTHING to tr("Everything", "Todo"),
                                ModulePreset.TRAINING_AND_BODY to tr("Training & body", "Entreno y cuerpo"),
                                ModulePreset.JUST_TRAINING to tr("Just training", "Solo entrenar")
                            ).forEach { (preset, label) ->
                                val selected = activeModulePreset == preset
                                Surface(
                                    onClick = { onApplyModulePreset(preset) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) accentContainer else SurfaceElevated,
                                    modifier = Modifier
                                        .weight(1f)
                                        .border(
                                            1.dp,
                                            if (selected) accent else BorderSubtle,
                                            RoundedCornerShape(12.dp)
                                        )
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) accent else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                                    )
                                }
                            }
                        }

                        ModuleSwitchRow(
                            title = tr("Body", "Cuerpo"),
                            subtitle = tr("Body weight card, measurements & Body tab in Stats", "Peso corporal, medidas y pestaña Cuerpo en Estadísticas"),
                            checked = settings.moduleBody,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(moduleBody = v) } }
                        )
                        ModuleSwitchRow(
                            title = tr("Health & Safety Coach", "Salud y Seguridad"),
                            subtitle = tr("Age, injury warnings & safety bar during workouts", "Alertas por edad, dolores y barra guía al entrenar"),
                            checked = settings.moduleHealth,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(moduleHealth = v) } }
                        )
                        ModuleSwitchRow(
                            title = tr("Motivation", "Motivación"),
                            subtitle = tr("Streaks, freezes, challenges, Tile 7 & Wrapped", "Rachas, congelaciones, retos, Casilla 7 y Resumen anual"),
                            checked = settings.moduleMotivation,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(moduleMotivation = v) } }
                        )
                        ModuleSwitchRow(
                            title = tr("Gym Check-In", "Check-in de gimnasio"),
                            subtitle = tr("Attendance card & membership barcode pass", "Tarjeta de asistencia y pase con código de barras"),
                            checked = settings.moduleGymCheckIn,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(moduleGymCheckIn = v) } }
                        )
                        ModuleSwitchRow(
                            title = tr("Form demos & GIFs", "Demos y GIFs de técnica"),
                            subtitle = tr("Auto-show animated form demos during workouts", "Mostrar automáticamente las animaciones al entrenar"),
                            checked = settings.moduleFormDemos,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(moduleFormDemos = v) } }
                        )
                        ModuleSwitchRow(
                            title = tr("Plate math calculator", "Calculadora de discos"),
                            subtitle = tr("Show barbell plate breakdown chips on barbell lifts", "Mostrar desglose de discos por lado en ejercicios con barra"),
                            checked = settings.modulePlateMath,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(modulePlateMath = v) } }
                        )
                        ModuleSwitchRow(
                            title = tr("Seasonal Themes", "Temas estacionales"),
                            subtitle = tr("Christmas lights, Advent calendar, Halloween & Spring decor", "Luces navideñas, calendario de Adviento, Halloween y Primavera"),
                            checked = settings.moduleSeasonal,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(moduleSeasonal = v) } }
                        )
                        if (settings.moduleSeasonal) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SeasonalThemeMode.entries.forEach { mode ->
                                    val selected = settings.seasonalThemeMode == mode
                                    val modeLabel = when (mode) {
                                        SeasonalThemeMode.AUTO -> tr("Auto", "Auto")
                                        SeasonalThemeMode.CHRISTMAS -> tr("Christmas", "Navidad")
                                        SeasonalThemeMode.HALLOWEEN -> tr("Halloween", "Halloween")
                                        SeasonalThemeMode.SPRING -> tr("Spring", "Primavera")
                                        SeasonalThemeMode.OFF -> tr("Off", "Apagado")
                                    }
                                    Surface(
                                        onClick = { onSetSeasonalThemeMode(mode) },
                                        shape = CircleShape,
                                        color = if (selected) accentContainer else SurfaceElevated,
                                        modifier = Modifier
                                            .border(1.dp, if (selected) accent else BorderSubtle, CircleShape)
                                            .testTag("seasonal_mode_${mode.name.lowercase()}")
                                    ) {
                                        Text(
                                            text = modeLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (selected) accent else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                            ModuleSwitchRow(
                                title = tr("Shake for Snow", "Agitar para nieve"),
                                subtitle = tr("Shake your phone to trigger falling snow or petals", "Agita el teléfono para activar nieve o pétalos festivos"),
                                checked = settings.shakeForSnowEnabled,
                                onCheckedChange = { v -> onUpdateSettings { it.copy(shakeForSnowEnabled = v) } }
                            )
                        }
                        ModuleSwitchRow(
                            title = tr("AI Coach (Optional)", "Coach IA (Opcional)"),
                            subtitle = tr("Off by default. Enables Gemini plan generator & progress analysis", "Desactivado por defecto. Activa creador de planes y análisis IA"),
                            checked = settings.moduleAiCoach,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(moduleAiCoach = v) } }
                        )
                        if (settings.moduleAiCoach) {
                            OutlinedButton(
                                onClick = onOpenAiCoach,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_open_ai_coach_button")
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Open AI Coach", "Abrir Coach IA"), color = accent, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 1. Language & Appearance (Themes, Gradients, Customizer)
            if (showSec1) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Palette, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            Text(tr("Language & Appearance", "Idioma y Apariencia"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }

                        Text(tr("App language", "Idioma de la aplicación"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        LanguageSelectorRow(
                            selected = settings.language,
                            onOpenPicker = { showLanguagePicker = true }
                        )

                        Text(tr("Accent theme", "Color de acento"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            AppThemePreset.entries.forEach { preset ->
                                val pal = paletteForPreset(preset)
                                val selected = settings.themePreset == preset
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onUpdateSettings { it.copy(themePreset = preset) } }
                                        .padding(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(pal.accent)
                                            .border(
                                                width = if (selected) 3.dp else 1.dp,
                                                color = if (selected) TextPrimary else BorderSubtle,
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (selected) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = pal.onAccent, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = if (isEs) preset.labelEs else preset.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) accent else TextSecondary
                                    )
                                }
                            }
                        }

                        SettingToggleRow(
                            title = tr("Gradient card backgrounds", "Fondos degradados en tarjetas"),
                            checked = settings.gradientCards
                        ) { v ->
                            onUpdateSettings { it.copy(gradientCards = v) }
                        }

                        Text(tr("Streak icon style", "Icono de racha"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        SegmentedPillToggle(
                            options = listOf(
                                tr("Flame", "Llama"),
                                tr("Bolt", "Rayo"),
                                tr("Trophy", "Trofeo"),
                                tr("Frost", "Escarcha")
                            ),
                            selectedIndex = StreakIconStyle.entries.indexOf(settings.streakIconStyle).coerceAtLeast(0),
                            onSelect = { idx ->
                                onUpdateSettings { it.copy(streakIconStyle = StreakIconStyle.entries[idx]) }
                            }
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { showCustomizeTarget = "home" },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Customize Home", "Tarjetas Inicio"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { showCustomizeTarget = "stats" },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Customize Stats", "Tarjetas Estad."), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }

            // 2. Streaks, Calendar & Goals
            if (showSec2) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr("Streaks, Calendar & Goals", "Rachas, Calendario y Metas"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)

                        Text(tr("Streak freeze policy", "Política de congelación de racha"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        SegmentedPillToggle(
                            options = listOf(
                                tr("No freezes", "Sin congelaciones"),
                                tr("Gentle (1)", "Suave (1)"),
                                tr("Generous (2)", "Generosa (2)")
                            ),
                            selectedIndex = when (settings.freezePolicy) {
                                FreezePolicy.NONE -> 0
                                FreezePolicy.GENTLE -> 1
                                FreezePolicy.GENEROUS -> 2
                            },
                            onSelect = { idx ->
                                val policy = listOf(FreezePolicy.NONE, FreezePolicy.GENTLE, FreezePolicy.GENEROUS)[idx]
                                onUpdateSettings { it.copy(freezePolicy = policy) }
                            }
                        )

                        SettingToggleRow(
                            title = tr("Tile 7 weekly goal bar", "Casilla 7: meta semanal en Inicio"),
                            checked = settings.showTile7Goal
                        ) { v ->
                            onUpdateSettings { it.copy(showTile7Goal = v) }
                        }
                        SettingToggleRow(
                            title = tr("Frosty wash on frozen weeks", "Lavado escarchado en semanas congeladas"),
                            checked = settings.showFrostyWash
                        ) { v ->
                            onUpdateSettings { it.copy(showFrostyWash = v) }
                        }

                        SegmentedPillToggle(
                            options = listOf(tr("Kilograms (kg)", "Kilogramos (kg)"), tr("Pounds (lb)", "Libras (lb)")),
                            selectedIndex = if (settings.unit == WeightUnit.KG) 0 else 1,
                            onSelect = { idx ->
                                onUpdateSettings { it.copy(unit = if (idx == 0) WeightUnit.KG else WeightUnit.LB) }
                            }
                        )
                        SegmentedPillToggle(
                            options = listOf(tr("Week starts Mon", "Semana inicia Lunes"), tr("Week starts Sun", "Semana inicia Domingo")),
                            selectedIndex = if (settings.weekStart == 1) 0 else 1,
                            onSelect = { idx ->
                                onUpdateSettings { it.copy(weekStart = if (idx == 0) 1 else 7) }
                            }
                        )

                        Surface(
                            onClick = { showGoalWeightDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(tr("Goal body weight", "Peso corporal objetivo"), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                Text(
                                    text = settings.goalWeightKg?.let { UnitFormatter.formatWeight(it, settings.unit) } ?: tr("Not set", "Sin definir"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent
                                )
                            }
                        }
                        Surface(
                            onClick = { showChallengesDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Monthly challenge targets", "Metas de retos mensuales"), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    Text(
                                        text = "${settings.monthlyWorkoutTarget} ${tr("workouts", "entrenos")} · ${UnitFormatter.formatVolume(settings.monthlyVolumeTargetKg, settings.unit)} · ${settings.monthlyWeighInTarget} ${tr("weigh-ins", "pesajes")}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                Text(tr("Edit", "Editar"), style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                        }
                    }
                }
            }

            // 2b. Physical Profile, Safe Limits & Health Conditions
            item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.HealthAndSafety, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            Text(tr("Physical Profile & Health", "Perfil Físico, Límites y Salud"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        }
                        Text(
                            text = tr(
                                "Used to estimate safe exercise load limits by age, height & weight, and show joint or heart alerts.",
                                "Se usa para calcular tus límites seguros según peso, altura y edad, y alertar sobre rodillas, brazos, espalda o corazón."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Surface(
                            onClick = { showHealthProfileDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(tr("Age · Height · Weight", "Edad · Altura · Peso"), style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                                    val agePart = settings.ageYears?.let { "$it ${tr("yrs", "años")}" } ?: "—"
                                    val hPart = settings.heightCm?.let { "${it.toInt()} cm" } ?: "—"
                                    val wPart = settings.profileWeightKg?.let { UnitFormatter.formatWeight(it, settings.unit) } ?: "—"
                                    Text("$agePart · $hPart · $wPart", style = MaterialTheme.typography.bodySmall, color = accent)
                                }
                                Text(tr("Edit", "Editar"), style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                        }

                        Text(tr("Medical / pain alerts", "Condiciones médicas o dolores"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HealthCondition.entries.forEach { cond ->
                                val active = cond in settings.healthConditions
                                Surface(
                                    onClick = {
                                        onUpdateSettings { s ->
                                            val next = if (cond in s.healthConditions) s.healthConditions - cond else s.healthConditions + cond
                                            s.copy(healthConditions = next)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (active) accentContainer else SurfaceElevated,
                                    modifier = Modifier.border(1.dp, if (active) accent else BorderSubtle, RoundedCornerShape(12.dp))
                                ) {
                                    Text(
                                        text = cond.displayLabel(isEs),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (active) accent else TextSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Workout Layout, Audio & Haptics
            if (showSec3) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(tr("Workout, Sound & Haptics", "Entrenamiento, Audio y Háptica"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)

                        Text(tr("Workout view layout", "Vista del entrenamiento activo"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        SegmentedPillToggle(
                            options = listOf(
                                tr("One per page", "Por página"),
                                tr("Full list", "Lista completa")
                            ),
                            selectedIndex = if (settings.workoutViewMode == WorkoutViewMode.PAGE) 0 else 1,
                            onSelect = { idx ->
                                val mode = if (idx == 0) WorkoutViewMode.PAGE else WorkoutViewMode.LIST
                                onUpdateSettings { it.copy(workoutViewMode = mode) }
                            }
                        )

                        Text(tr("Effort scale", "Escala de esfuerzo"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        SegmentedPillToggle(
                            options = listOf("RIR", "RPE", tr("Off", "Apagado")),
                            selectedIndex = when (settings.effortScale) {
                                EffortScale.RIR -> 0
                                EffortScale.RPE -> 1
                                EffortScale.OFF -> 2
                            },
                            onSelect = { idx ->
                                val scale = listOf(EffortScale.RIR, EffortScale.RPE, EffortScale.OFF)[idx]
                                onUpdateSettings { it.copy(effortScale = scale) }
                            }
                        )

                        Text(tr("Default rest timer", "Descanso predeterminado"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        SegmentedPillToggle(
                            options = listOf("60s", "90s", "120s", "180s"),
                            selectedIndex = when (settings.defaultRestSec) {
                                60 -> 0
                                90 -> 1
                                120 -> 2
                                180 -> 3
                                else -> 1
                            },
                            onSelect = { idx ->
                                val sec = listOf(60, 90, 120, 180)[idx]
                                onUpdateSettings { it.copy(defaultRestSec = sec) }
                            }
                        )

                        SettingToggleRow(tr("Auto-start rest timer", "Iniciar descanso automático"), settings.autoStartRestTimer) { v ->
                            onUpdateSettings { it.copy(autoStartRestTimer = v) }
                        }
                        SettingToggleRow(tr("Play sound when rest ends", "Sonido al terminar descanso"), settings.soundOnRestDone) { v ->
                            onUpdateSettings { it.copy(soundOnRestDone = v) }
                        }
                        SettingToggleRow(tr("Haptic vibration feedback", "Vibración háptica al completar"), settings.hapticFeedback) { v ->
                            onUpdateSettings { it.copy(hapticFeedback = v) }
                        }
                        SettingToggleRow(tr("Flash screen when rest ends", "Destello al terminar descanso"), settings.flashOnRestDone) { v ->
                            onUpdateSettings { it.copy(flashOnRestDone = v) }
                        }
                        SettingToggleRow(tr("Keep screen awake during workout", "Mantener pantalla encendida"), settings.keepScreenAwake) { v ->
                            onUpdateSettings { it.copy(keepScreenAwake = v) }
                        }
                        SettingToggleRow(tr("Auto warm-up ramp on barbell lifts", "Rampa de calentamiento automática"), settings.autoWarmupRampEnabled) { v ->
                            onUpdateSettings { it.copy(autoWarmupRampEnabled = v) }
                        }
                        if (settings.autoWarmupRampEnabled) {
                            Text(tr("Warm-up ramp percentages", "Porcentajes de calentamiento"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            val presets = listOf(
                                listOf(50, 70, 85) to "50/70/85%",
                                listOf(40, 60, 80) to "40/60/80%",
                                listOf(50, 75) to "50/75%"
                            )
                            val curIdx = presets.indexOfFirst { it.first == settings.warmupRampPercents }.coerceAtLeast(0)
                            SegmentedPillToggle(
                                options = presets.map { it.second },
                                selectedIndex = curIdx,
                                onSelect = { idx ->
                                    onUpdateSettings { it.copy(warmupRampPercents = presets[idx].first) }
                                }
                            )
                        }
                        SettingToggleRow(
                            title = tr("Show quick Warm-up / Drop / Rest-Pause buttons", "Mostrar botones rápidos de Calentamiento / Drop / Rest-Pause"),
                            checked = settings.classicSetButtons
                        ) { v ->
                            onUpdateSettings { it.copy(classicSetButtons = v) }
                        }
                        SettingToggleRow(tr("Deload week mode (${settings.deloadPercent}% loads)", "Semana de descarga (${settings.deloadPercent}% carga)"), settings.deloadModeEnabled) { v ->
                            onUpdateSettings { it.copy(deloadModeEnabled = v) }
                        }
                    }
                }
            }

            // 3b. Notifications, Smart Reminders & Home Screen Widgets
            if (showSecNotifications) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            Text(
                                text = tr("Notifications, Reminders & Widgets", "Notificaciones, Recordatorios y Widgets"),
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }

                        ModuleSwitchRow(
                            title = tr("Live rest timer notification", "Notificación de descanso en vivo"),
                            subtitle = tr("Shows countdown bar with +15s and Skip on lock screen", "Muestra barra de cuenta atrás con +15s y Saltar en pantalla"),
                            checked = settings.restNotificationEnabled && hasNotifPerm,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    requestNotificationToggle {
                                        onUpdateSettings { it.copy(restNotificationEnabled = true) }
                                    }
                                } else {
                                    onUpdateSettings { it.copy(restNotificationEnabled = false) }
                                }
                            }
                        )

                        ModuleSwitchRow(
                            title = tr("Daily training reminders", "Recordatorio diario de entreno"),
                            subtitle = tr("Alerts on scheduled workout days if not logged yet", "Avisa los días con rutina si aún no has entrenado"),
                            checked = settings.workoutRemindersEnabled && hasNotifPerm,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    requestNotificationToggle {
                                        onUpdateSettings { it.copy(workoutRemindersEnabled = true) }
                                    }
                                } else {
                                    onUpdateSettings { it.copy(workoutRemindersEnabled = false) }
                                }
                            }
                        )

                        if (settings.workoutRemindersEnabled) {
                            val timeLabel = String.format("%02d:%02d", settings.reminderHour, settings.reminderMinute)
                            Text(
                                text = "${tr("Reminder time", "Hora del recordatorio")}: $timeLabel",
                                style = MaterialTheme.typography.bodySmall,
                                color = accent
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(7, 9, 12, 17, 18, 19, 20).forEach { hr ->
                                    val selected = settings.reminderHour == hr && settings.reminderMinute == 0
                                    Surface(
                                        onClick = {
                                            onUpdateSettings { it.copy(reminderHour = hr, reminderMinute = 0) }
                                        },
                                        shape = CircleShape,
                                        color = if (selected) accentContainer else SurfaceElevated,
                                        modifier = Modifier.border(
                                            1.dp,
                                            if (selected) accent else BorderSubtle,
                                            CircleShape
                                        )
                                    ) {
                                        Text(
                                            text = String.format("%02d:00", hr),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (selected) accent else TextPrimary,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                        )
                                    }
                                }
                            }
                        }

                        ModuleSwitchRow(
                            title = tr("Sunday streak rescue", "Rescate de racha los domingos"),
                            subtitle = tr("Gentle 17:00 nudge on Sunday if 0 workouts logged this week", "Aviso suave el domingo a las 17:00 si no entrenaste esta semana"),
                            checked = settings.sundayStreakRescueEnabled && hasNotifPerm,
                            onCheckedChange = { enabled ->
                                if (enabled) {
                                    requestNotificationToggle {
                                        onUpdateSettings { it.copy(sundayStreakRescueEnabled = true) }
                                    }
                                } else {
                                    onUpdateSettings { it.copy(sundayStreakRescueEnabled = false) }
                                }
                            }
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = tr("Android Home Screen Widgets (2×2 & 4×2)", "Widgets de pantalla de inicio (2×2 y 4×2)"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = tr(
                                        "Long-press your Android home screen → Widgets → openGym to add \"Streak & Check-in\" (2×2) or \"Today's Workout\" (4×2) with 1-tap Start.",
                                        "Mantén pulsada tu pantalla de inicio → Widgets → openGym para añadir \"Racha y Check-in\" (2×2) o \"Entreno de hoy\" (4×2) con inicio en 1 toque."
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 4. Gyms, Plate Inventory & Dumbbell Rack Limits
            if (showSec4) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.FitnessCenter, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                                Text(tr("Gyms & Equipment", "Gimnasios y Equipamiento"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            }
                            TextButton(onClick = {
                                editingGym = GymProfile(
                                    id = "gym_${UUID.randomUUID().toString().take(6)}",
                                    name = if (isEs) "Nuevo gimnasio" else "New Gym",
                                    barWeightKg = 20.0,
                                    ownedPlatesKg = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25),
                                    dumbbellMaxKg = 50.0,
                                    dumbbellStepKg = 2.0,
                                    checkinCode = "OG-${(1000..9999).random()}"
                                )
                            }) {
                                Icon(Icons.Filled.Add, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(tr("Add gym", "Añadir"), color = accent)
                            }
                        }

                        settings.gymProfiles.forEach { gym ->
                            val isActive = gym.id == activeGym.id
                            Surface(
                                onClick = { onSelectActiveGym(gym.id) },
                                shape = RoundedCornerShape(14.dp),
                                color = if (isActive) accentContainer else SurfaceElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (isActive) accent else BorderSubtle, RoundedCornerShape(14.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(gym.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                            if (isActive) {
                                                Text(
                                                    tr("ACTIVE", "ACTIVO"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = accent,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(2.dp))
                                        Text(
                                            text = "${tr("Bar", "Barra")} ${UnitFormatter.formatWeight(gym.barWeightKg, settings.unit)} · ${gym.ownedPlatesKg.size} ${tr("plates", "discos")} · ${tr("DB max", "Manc. máx")} ${UnitFormatter.formatWeight(gym.dumbbellMaxKg, settings.unit)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                        if (gym.checkinCode.isNotBlank()) {
                                            Text(
                                                text = "ID: ${gym.checkinCode}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted
                                            )
                                        }
                                    }
                                    IconButton(onClick = { editingGym = gym }) {
                                        Icon(Icons.Filled.Edit, contentDescription = tr("Edit gym", "Editar gimnasio"), tint = accent, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Tutorial, Quick Log & Data Backup
            if (showSec5) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr("Tutorial & Quick Actions", "Tutorial y Acciones Rápidas"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    onReopenTutorial()
                                    onBack()
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.School, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Open tutorial", "Ver tutorial"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { showQuickLogSheet = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.EditNote, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Quick log", "Registro rápido"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Surface(
                            onClick = onOpenWhatsNew,
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                    Column {
                                        Text(tr("What's New", "Novedades"), style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                        Text(
                                            text = "openGym v$CURRENT_WHATS_NEW_VERSION",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                Text(tr("View", "Ver"), style = MaterialTheme.typography.labelLarge, color = accent)
                            }
                        }
                    }
                }
            }

            // 5b. Google Cloud Sync (Optional Hybrid Local + Firestore)
            if (showSecCloud) item(key = "settings_cloud_sync") {
                CloudSyncCard(
                    account = cloudAccount,
                    lastSyncMs = settings.lastCloudSyncMs,
                    syncState = cloudSyncState,
                    onSignedIn = onCloudSignedIn,
                    onSignedOut = onCloudSignedOut,
                    onPushToCloud = onPushToCloud,
                    onPullFromCloud = onPullFromCloud
                )
            }

            // 5c. Android Health Connect Integration
            if (showSecHealthConnect) item(key = "settings_health_connect") {
                val hcAvailability = remember(context) { HealthConnectBridge.checkAvailability(context) }
                val statusLabel = when (hcAvailability) {
                    HealthConnectAvailability.BUILT_IN_SYSTEM -> tr("Built into Android (Ready)", "Integrado en Android (Listo)")
                    HealthConnectAvailability.INSTALLED_APP -> tr("Installed on device", "Instalado en el dispositivo")
                    HealthConnectAvailability.NOT_INSTALLED -> tr("Available on Google Play", "Disponible en Google Play")
                }
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.MonitorHeart, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = tr("Android Health Connect", "Android Health Connect"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = statusLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent
                                )
                            }
                        }
                        ModuleSwitchRow(
                            title = tr("Health Connect bridge", "Puente con Health Connect"),
                            subtitle = tr(
                                "Connect sessions & body metrics with Android Health Connect on your device",
                                "Conecta tus sesiones y peso corporal con Android Health Connect"
                            ),
                            checked = settings.healthConnectEnabled,
                            onCheckedChange = { v -> onUpdateSettings { it.copy(healthConnectEnabled = v) } }
                        )
                        OutlinedButton(
                            onClick = { HealthConnectBridge.openHealthConnect(context) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("open_health_connect_button")
                        ) {
                            Icon(Icons.Filled.OpenInNew, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (hcAvailability == HealthConnectAvailability.NOT_INSTALLED) {
                                    tr("Install Health Connect", "Instalar Health Connect")
                                } else {
                                    tr("Open Health Connect", "Abrir Health Connect")
                                },
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // 6. Backup, Import & Export
            if (showSec6) item {
                OpenGymCard {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(tr("Backup, Import & Export", "Copia, Importar y Exportar"), style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            tr(
                                "Everything stays on your device in SQLite (Room). Import backups or logs from openGym, Strong, Hevy, or FitNotes.",
                                "Todo se guarda localmente en tu dispositivo. Importa copias o registros de openGym, Strong, Hevy o FitNotes."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )

                        dataStatusMessage?.let { msg ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (dataStatusIsError) RoseRed.copy(alpha = 0.14f) else accentContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (dataStatusIsError) RoseRed.copy(alpha = 0.4f) else accent.copy(alpha = 0.4f),
                                        RoundedCornerShape(12.dp)
                                    )
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (dataStatusIsError) RoseRed else accent,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { openJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Import JSON", "Importar JSON"))
                            }
                            Button(
                                onClick = { openCsvLauncher.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain", "*/*")) },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = accent),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Filled.UploadFile, contentDescription = null, tint = accent)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Import CSV", "Importar CSV"))
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { saveJsonLauncher.launch("opengym-backup.json") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Save, contentDescription = null, tint = accent)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Save JSON", "Guardar JSON"), color = TextPrimary)
                            }
                            OutlinedButton(
                                onClick = { saveCsvLauncher.launch("opengym-workouts.csv") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Download, contentDescription = null, tint = accent)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Save CSV", "Guardar CSV"), color = TextPrimary)
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    scope.launch {
                                        val payload = onExportJson()
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "application/json"
                                            putExtra(Intent.EXTRA_SUBJECT, "openGym Backup (JSON)")
                                            putExtra(Intent.EXTRA_TEXT, payload)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share JSON"))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = TextPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = TextSecondary)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Share JSON", "Compartir JSON"))
                            }
                            Button(
                                onClick = {
                                    scope.launch {
                                        val csv = onExportCsv()
                                        val intent = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/csv"
                                            putExtra(Intent.EXTRA_SUBJECT, "openGym Workouts (CSV)")
                                            putExtra(Intent.EXTRA_TEXT, csv)
                                        }
                                        context.startActivity(Intent.createChooser(intent, "Share CSV"))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = TextPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.Share, contentDescription = null, tint = TextSecondary)
                                Spacer(Modifier.width(6.dp))
                                Text(tr("Share CSV", "Compartir CSV"))
                            }
                        }

                        if (routines.isNotEmpty()) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = {
                                        RoutineShareEngine.generateAndShareRoutinePdf(
                                            context = context,
                                            routines = routines,
                                            exerciseMap = exerciseMap,
                                            gym = activeGym,
                                            unit = settings.unit,
                                            isEs = isEs
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("settings_export_pdf_button")
                                ) {
                                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(tr("Printable PDF", "PDF imprimible"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = {
                                        RoutineShareEngine.exportAndShareIcs(
                                            context = context,
                                            routines = routines,
                                            schedule = schedule,
                                            trainingMode = settings.trainingMode,
                                            exerciseMap = exerciseMap,
                                            reminderHour = settings.reminderHour,
                                            reminderMinute = settings.reminderMinute,
                                            isEs = isEs
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).testTag("settings_export_ics_button")
                                ) {
                                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(tr("Calendar .ics", "Calendario .ics"), color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }

                        Surface(
                            onClick = { showResetConfirm = true },
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.RestartAlt, contentDescription = null, tint = RoseRed)
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    tr("Reset workout history & restore default plan", "Reiniciar historial y restaurar plan inicial"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = RoseRed
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }

    if (showLanguagePicker) {
        LanguagePickerSheet(
            selected = settings.language,
            onSelect = { lang -> onUpdateSettings { it.copy(language = lang) } },
            onDismiss = { showLanguagePicker = false }
        )
    }

    // Gym Profile Editor Bottom Sheet (Plate Inventory + Dumbbell Rack + Barcode ID)
    editingGym?.let { target ->
        var gymName by remember(target.id) { mutableStateOf(target.name) }
        var barKg by remember(target.id) { mutableStateOf(target.barWeightKg) }
        var plates by remember(target.id) { mutableStateOf(target.ownedPlatesKg.toSet()) }
        var dbMax by remember(target.id) { mutableStateOf(target.dumbbellMaxKg.toInt().toString()) }
        var dbStep by remember(target.id) { mutableStateOf(target.dumbbellStepKg.toString()) }
        var checkinCode by remember(target.id) { mutableStateOf(target.checkinCode) }

        val standardPlates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25, 0.5)

        ModalBottomSheet(
            onDismissRequest = { editingGym = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard,
            contentColor = TextPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(tr("Edit Gym Profile", "Editar gimnasio"), style = MaterialTheme.typography.headlineSmall, color = TextPrimary)
                    if (settings.gymProfiles.size > 1 && settings.gymProfiles.any { it.id == target.id }) {
                        IconButton(onClick = {
                            onDeleteGymProfile(target.id)
                            editingGym = null
                        }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = tr("Delete gym", "Eliminar gimnasio"), tint = RoseRed)
                        }
                    }
                }

                OutlinedTextField(
                    value = gymName,
                    onValueChange = { gymName = it },
                    label = { Text(tr("Gym name", "Nombre del gimnasio")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(tr("Barbell weight", "Peso de la barra"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                SegmentedPillToggle(
                    options = listOf("20 kg", "15 kg", "10 kg"),
                    selectedIndex = when {
                        barKg >= 19.0 -> 0
                        barKg >= 14.0 -> 1
                        else -> 2
                    },
                    onSelect = { idx -> barKg = listOf(20.0, 15.0, 10.0)[idx] }
                )

                Text(tr("Owned plates (per side / pair)", "Inventario de discos disponibles (kg)"), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    standardPlates.forEach { plateKg ->
                        val active = plates.any { kotlin.math.abs(it - plateKg) < 0.01 }
                        Surface(
                            onClick = {
                                plates = if (active) plates.filterNot { kotlin.math.abs(it - plateKg) < 0.01 }.toSet() else plates + plateKg
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) accentContainer else SurfaceElevated,
                            modifier = Modifier.border(1.dp, if (active) accent else BorderSubtle, RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = if (plateKg % 1.0 == 0.0) "${plateKg.toInt()} kg" else "$plateKg kg",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) accent else TextSecondary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = dbMax,
                        onValueChange = { dbMax = it },
                        label = { Text(tr("Dumbbell max (kg)", "Mancuerna máx (kg)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = dbStep,
                        onValueChange = { dbStep = it },
                        label = { Text(tr("DB step (kg)", "Salto mancuerna")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = checkinCode,
                    onValueChange = { checkinCode = it },
                    label = { Text(tr("Check-in member barcode ID", "Código de socio para check-in")) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val saved = target.copy(
                            name = gymName.trim().ifBlank { "Gym" },
                            barWeightKg = barKg,
                            ownedPlatesKg = plates.sortedDescending().ifEmpty { listOf(20.0, 10.0, 5.0, 2.5) },
                            dumbbellMaxKg = (dbMax.toDoubleOrNull() ?: 50.0).coerceIn(5.0, 150.0),
                            dumbbellStepKg = (dbStep.toDoubleOrNull() ?: 2.0).coerceIn(0.5, 10.0),
                            checkinCode = checkinCode.trim()
                        )
                        onSaveGymProfile(saved)
                        editingGym = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(tr("Save Gym Profile", "Guardar gimnasio"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    // Home / Stats Module Customizer Sheet
    showCustomizeTarget?.let { targetKind ->
        val isHomeTarget = targetKind == "home"
        val orderList = if (isHomeTarget) {
            (settings.homeModulesOrder + DEFAULT_HOME_MODULES).distinct()
        } else {
            (settings.statsModulesOrder + DEFAULT_STATS_MODULES).distinct()
        }
        val hiddenSet = if (isHomeTarget) settings.hiddenHomeModules else settings.hiddenStatsModules

        ModalBottomSheet(
            onDismissRequest = { showCustomizeTarget = null },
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
                    Text(
                        if (isHomeTarget) tr("Customize Home Cards", "Personalizar Inicio") else tr("Customize Stats Cards", "Personalizar Estadísticas"),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                    TextButton(onClick = {
                        if (isHomeTarget) onResetHomeModules() else onResetStatsModules()
                    }) {
                        Text(tr("Reset", "Restablecer"), color = accent)
                    }
                }
                Text(
                    text = tr("Drag handles to reorder or toggle card visibility.", "Arrastra los tiradores para reordenar u ocultar tarjetas."),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                ReorderableModuleList(
                    items = orderList,
                    hiddenIds = hiddenSet,
                    labelFor = { modId ->
                        if (isHomeTarget) {
                            when (modId) {
                                "calendar" -> tr("Mini Calendar & Tile 7", "Mini Calendario y Casilla 7")
                                "today" -> tr("Today's Workout / Rest Day", "Entreno de hoy / Día de descanso")
                                "checkin" -> tr("Gym Check-in & Member Pass", "Check-in y pase de gimnasio")
                                "weight" -> tr("Quick Body Weight", "Peso corporal rápido")
                                "streak" -> tr("Week Streak & Freezes", "Racha semanal y congelaciones")
                                "recovery" -> tr("Muscle Recovery Insight", "Recuperación muscular")
                                "challenges" -> tr("Monthly Challenges", "Retos de este mes")
                                else -> modId
                            }
                        } else {
                            when (modId) {
                                "summary" -> tr("Summary & Total Volume", "Resumen y volumen total")
                                "wrapped" -> tr("Training Wrapped", "Resumen del año")
                                "streak" -> tr("Week Streak & Level", "Racha y nivel")
                                "heatmap" -> tr("16-week Activity Heatmap", "Mapa de actividad")
                                "recent" -> tr("Recent Workouts", "Entrenamientos recientes")
                                else -> modId
                            }
                        }
                    },
                    onMoveDelta = { id, delta ->
                        if (isHomeTarget) onMoveHomeModule(id, delta) else onMoveStatsModule(id, delta)
                    },
                    onReorder = { from, to ->
                        if (isHomeTarget) onReorderHomeModule(from, to) else onReorderStatsModule(from, to)
                    },
                    onToggleVisibility = { id ->
                        if (isHomeTarget) onToggleHomeModuleVisibility(id) else onToggleStatsModuleVisibility(id)
                    }
                )
            }
        }
    }

    if (showQuickLogSheet) {
        QuickLogModalSheet(
            selectedDateIso = LocalDate.now().toString(),
            onDismiss = { showQuickLogSheet = false },
            onSave = { notes, name ->
                val ok = onQuickLogPastWorkout(notes, LocalDate.now().toString(), name)
                if (ok) {
                    showQuickLogSheet = false
                    dataStatusMessage = if (isEs) "Entrenamiento añadido al historial." else "Workout logged to history."
                    dataStatusIsError = false
                }
                ok
            }
        )
    }

    if (showGoalWeightDialog) {
        var text by remember {
            mutableStateOf(
                settings.goalWeightKg?.let { UnitFormatter.formatWeightNumber(it, settings.unit) } ?: ""
            )
        }
        AlertDialog(
            onDismissRequest = { showGoalWeightDialog = false },
            containerColor = SurfaceCard,
            title = { Text("${tr("Goal body weight", "Peso objetivo")} (${settings.unit.label})", color = TextPrimary) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val v = text.toDoubleOrNull()
                        onUpdateSettings {
                            it.copy(goalWeightKg = v?.let { d -> UnitFormatter.fromDisplayWeight(d, settings.unit) })
                        }
                        showGoalWeightDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showGoalWeightDialog = false }) { Text(tr("Cancel", "Cancelar"), color = TextSecondary) }
            }
        )
    }

    if (showHealthProfileDialog) {
        var ageStr by remember(settings.ageYears) { mutableStateOf(settings.ageYears?.toString() ?: "") }
        var heightStr by remember(settings.heightCm) { mutableStateOf(settings.heightCm?.toInt()?.toString() ?: "") }
        var weightStr by remember(settings.profileWeightKg, settings.unit) {
            mutableStateOf(settings.profileWeightKg?.let { UnitFormatter.formatWeightNumber(it, settings.unit) } ?: "")
        }
        AlertDialog(
            onDismissRequest = { showHealthProfileDialog = false },
            containerColor = SurfaceCard,
            title = { Text(tr("Physical profile", "Perfil físico"), color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageStr,
                        onValueChange = { ageStr = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(tr("Age (years)", "Edad (años)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = heightStr,
                        onValueChange = { heightStr = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(tr("Height (cm)", "Altura (cm)")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = weightStr,
                        onValueChange = { weightStr = it },
                        label = { Text("${tr("Weight", "Peso")} (${settings.unit.label})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ageVal = ageStr.toIntOrNull()?.coerceIn(6, 110)
                        val heightVal = heightStr.toDoubleOrNull()?.coerceIn(80.0, 240.0)
                        val weightKgVal = weightStr.toDoubleOrNull()?.let { UnitFormatter.fromDisplayWeight(it, settings.unit) }?.coerceIn(15.0, 300.0)
                        onUpdateSettings {
                            it.copy(
                                ageYears = ageVal,
                                heightCm = heightVal,
                                profileWeightKg = weightKgVal
                            )
                        }
                        showHealthProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showHealthProfileDialog = false }) { Text(tr("Cancel", "Cancelar"), color = TextSecondary) }
            }
        )
    }

    if (showChallengesDialog) {
        var workoutTarget by remember { mutableStateOf(settings.monthlyWorkoutTarget.toString()) }
        var volumeTarget by remember {
            mutableStateOf(UnitFormatter.toDisplayWeight(settings.monthlyVolumeTargetKg, settings.unit).toInt().toString())
        }
        var weighInTarget by remember { mutableStateOf(settings.monthlyWeighInTarget.toString()) }
        AlertDialog(
            onDismissRequest = { showChallengesDialog = false },
            containerColor = SurfaceCard,
            title = { Text(tr("Monthly challenge targets", "Metas mensuales"), color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = workoutTarget,
                        onValueChange = { workoutTarget = it },
                        label = { Text(tr("Workouts per month", "Entrenamientos por mes")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = volumeTarget,
                        onValueChange = { volumeTarget = it },
                        label = { Text("${tr("Volume target", "Meta de volumen")} (${settings.unit.label})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = weighInTarget,
                        onValueChange = { weighInTarget = it },
                        label = { Text(tr("Weigh-ins per month", "Pesajes por mes")) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val wT = workoutTarget.toIntOrNull()?.coerceIn(1, 60) ?: settings.monthlyWorkoutTarget
                        val volDisplay = volumeTarget.toDoubleOrNull()?.coerceAtLeast(100.0)
                        val volKg = volDisplay?.let { UnitFormatter.fromDisplayWeight(it, settings.unit) } ?: settings.monthlyVolumeTargetKg
                        val bwT = weighInTarget.toIntOrNull()?.coerceIn(1, 31) ?: settings.monthlyWeighInTarget
                        onUpdateSettings {
                            it.copy(
                                monthlyWorkoutTarget = wT,
                                monthlyVolumeTargetKg = volKg,
                                monthlyWeighInTarget = bwT
                            )
                        }
                        showChallengesDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(tr("Save", "Guardar"))
                }
            },
            dismissButton = {
                TextButton(onClick = { showChallengesDialog = false }) { Text(tr("Cancel", "Cancelar"), color = TextSecondary) }
            }
        )
    }

    pendingJsonImportText?.let { rawJson ->
        AlertDialog(
            onDismissRequest = { pendingJsonImportText = null },
            containerColor = SurfaceCard,
            title = { Text(tr("Import JSON backup", "Importar copia JSON"), color = TextPrimary) },
            text = {
                Text(
                    tr(
                        "Do you want to merge this backup with your current workouts and routines, or replace everything?",
                        "¿Quieres combinar esta copia con tus datos actuales o reemplazarlo todo?"
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val payload = rawJson
                        pendingJsonImportText = null
                        scope.launch {
                            onImportJson(payload, false).onSuccess { count ->
                                dataStatusMessage = if (isEs) "Copia combinada: $count elementos." else "Merged backup: $count items imported."
                                dataStatusIsError = false
                            }.onFailure { err ->
                                dataStatusMessage = "${if (isEs) "JSON inválido" else "Invalid JSON backup"}: ${err.message}"
                                dataStatusIsError = true
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = onAccent)
                ) {
                    Text(tr("Merge", "Combinar"))
                }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { pendingJsonImportText = null }) { Text(tr("Cancel", "Cancelar"), color = TextSecondary) }
                    TextButton(onClick = {
                        val payload = rawJson
                        pendingJsonImportText = null
                        scope.launch {
                            onImportJson(payload, true).onSuccess { count ->
                                dataStatusMessage = if (isEs) "Copia restaurada: $count elementos." else "Restored backup: $count items loaded."
                                dataStatusIsError = false
                            }.onFailure { err ->
                                dataStatusMessage = "${if (isEs) "JSON inválido" else "Invalid JSON backup"}: ${err.message}"
                                dataStatusIsError = true
                            }
                        }
                    }) { Text(tr("Replace all", "Reemplazar todo"), color = RoseRed) }
                }
            }
        )
    }

    pendingCsvImportText?.let { rawCsv ->
        CsvImportPreviewSheet(
            rawCsv = rawCsv,
            allExercises = exercises,
            defaultUnit = settings.unit,
            onDismiss = { pendingCsvImportText = null },
            onConfirmImport = { finalizedResult ->
                pendingCsvImportText = null
                scope.launch {
                    runCatching {
                        onCommitCsvImport(finalizedResult)
                    }.onSuccess {
                        dataStatusMessage = if (finalizedResult.bodyWeights.isNotEmpty()) {
                            if (isEs) {
                                "Importados ${finalizedResult.bodyWeights.size} pesajes · ${finalizedResult.formatDetected}"
                            } else {
                                "Imported ${finalizedResult.bodyWeights.size} weigh-ins · ${finalizedResult.formatDetected}"
                            }
                        } else {
                            if (isEs) {
                                "Importados ${finalizedResult.workouts.size} entrenos (${finalizedResult.totalSetsImported} series) · ${finalizedResult.formatDetected}"
                            } else {
                                "Imported ${finalizedResult.workouts.size} workouts (${finalizedResult.totalSetsImported} sets) · ${finalizedResult.formatDetected}"
                            }
                        }
                        dataStatusIsError = false
                    }.onFailure { err ->
                        dataStatusMessage = "${if (isEs) "Error al importar CSV" else "CSV import failed"}: ${err.message}"
                        dataStatusIsError = true
                    }
                }
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = SurfaceCard,
            title = { Text(tr("Reset all data?", "¿Reiniciar todos los datos?"), color = TextPrimary) },
            text = {
                Text(
                    tr(
                        "This deletes all logged workouts, weigh-ins, and custom exercises.",
                        "Esto eliminará tus entrenamientos, pesos y ejercicios personalizados."
                    ),
                    color = TextSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showResetConfirm = false
                    onResetAllData()
                }) {
                    Text(tr("Reset", "Reiniciar"), color = RoseRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text(tr("Cancel", "Cancelar"), color = TextSecondary) }
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
        )
    }
}

@Composable
private fun ModuleSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceElevated,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .border(
                1.dp,
                if (checked) accent.copy(alpha = 0.25f) else BorderSubtle,
                RoundedCornerShape(12.dp)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            Spacer(Modifier.width(10.dp))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
            )
        }
    }
}

