package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActiveSeason
import com.example.data.model.UserSettings
import com.example.domain.AdventDayItem
import com.example.domain.SeasonalEngine
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.tr
import kotlinx.coroutines.delay
import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

@Composable
private fun isReducedMotionEnabled(): Boolean {
    val context = LocalContext.current
    return remember(context) {
        runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            ) == 0f
        }.getOrDefault(false)
    }
}

/**
 * Top festive garland bar matching openGym v1.4.6 "The Christmas One" (plus Halloween & Spring modes).
 */
@Composable
fun SeasonalGarlandBanner(
    season: ActiveSeason,
    modifier: Modifier = Modifier
) {
    if (season == ActiveSeason.NONE) return
    val reducedMotion = isReducedMotionEnabled()

    val phase = if (reducedMotion) {
        0.5f
    } else {
        val transition = rememberInfiniteTransition(label = "seasonal_garland")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2.0 * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "bulb_phase"
        )
        anim
    }

    val bulbColors = remember(season) {
        when (season) {
            ActiveSeason.CHRISTMAS -> listOf(
                Color(0xFFFF4D6D), // Crimson
                Color(0xFFFFD166), // Warm Gold
                Color(0xFF4CC9F0), // Ice Cyan
                Color(0xFF52E58F), // Pine Green
                Color(0xFFFF9F1C)  // Warm Amber
            )
            ActiveSeason.HALLOWEEN -> listOf(
                Color(0xFFFF6B00), // Pumpkin
                Color(0xFFA855F7), // Witch Violet
                Color(0xFF84CC16), // Ghost Lime
                Color(0xFFF59E0B)  // Candle Amber
            )
            ActiveSeason.SPRING -> listOf(
                Color(0xFFF9A8D4), // Cherry Blossom
                Color(0xFFFDE047), // Sun Yellow
                Color(0xFF86EFAC), // Mint Leaf
                Color(0xFF93C5FD)  // Sky Blue
            )
            ActiveSeason.NONE -> emptyList()
        }
    }

    val wireColor = when (season) {
        ActiveSeason.CHRISTMAS -> Color(0xFF284B34)
        ActiveSeason.HALLOWEEN -> Color(0xFF3F2E56)
        ActiveSeason.SPRING -> Color(0xFF365E3F)
        ActiveSeason.NONE -> Color.Transparent
    }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(22.dp)
    ) {
        val w = size.width
        val h = size.height
        val bulbCount = 12
        val step = w / (bulbCount + 1)

        // Draped garland wire
        val wirePath = Path().apply {
            moveTo(0f, 3.dp.toPx())
            val scallops = 4
            val segW = w / scallops
            for (i in 0 until scallops) {
                val x0 = i * segW
                val xMid = x0 + segW / 2f
                val x1 = x0 + segW
                quadraticTo(xMid, h * 0.68f, x1, 3.dp.toPx())
            }
        }
        drawPath(
            path = wirePath,
            color = wireColor,
            style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round)
        )

        // Hanging glowing bulbs along the wire
        for (i in 0 until bulbCount) {
            val x = step * (i + 1)
            val normInScallop = ((x / (w / 4f)) % 1f)
            val sag = sin(normInScallop * PI).toFloat() * (h * 0.42f)
            val y = 4.dp.toPx() + sag
            val color = bulbColors[i % bulbColors.size]
            val twinkle = 0.55f + 0.45f * sin(phase + i * 0.85f)

            // Soft radial glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        color.copy(alpha = 0.52f * twinkle),
                        Color.Transparent
                    ),
                    center = Offset(x, y + 3.dp.toPx()),
                    radius = 11.dp.toPx()
                ),
                radius = 11.dp.toPx(),
                center = Offset(x, y + 3.dp.toPx())
            )
            // Bulb cap
            drawCircle(
                color = Color(0xFF1E293B),
                radius = 1.7.dp.toPx(),
                center = Offset(x, y)
            )
            // Bulb glass
            drawCircle(
                color = color.copy(alpha = 0.80f + 0.20f * twinkle),
                radius = 3.0.dp.toPx(),
                center = Offset(x, y + 3.dp.toPx())
            )
        }

        // Subtle top-edge hanging ornaments for Christmas
        if (season == ActiveSeason.CHRISTMAS) {
            val leftX = 7.dp.toPx()
            drawLine(
                color = Color(0xFF94A3B8).copy(alpha = 0.55f),
                start = Offset(leftX, 2.dp.toPx()),
                end = Offset(leftX, h - 2.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
            drawCircle(
                color = Color(0xFFDC2626),
                radius = 3.2.dp.toPx(),
                center = Offset(leftX, h - 3.dp.toPx())
            )
            val rightX = w - 7.dp.toPx()
            drawLine(
                color = Color(0xFF94A3B8).copy(alpha = 0.55f),
                start = Offset(rightX, 2.dp.toPx()),
                end = Offset(rightX, h - 2.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
            drawCircle(
                color = Color(0xFFF59E0B),
                radius = 3.2.dp.toPx(),
                center = Offset(rightX, h - 3.dp.toPx())
            )
        }
    }
}

/**
 * Non-blocking Christmas hanging side ornaments framing the active workout header
 * (left: red bauble + candy cane; right: mini pine tree + gold bauble), matching openGym screenshots.
 */
@Composable
fun SeasonalHeaderOrnamentsOverlay(
    season: ActiveSeason,
    modifier: Modifier = Modifier
) {
    if (season != ActiveSeason.CHRISTMAS) return
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(92.dp)
    ) {
        val w = size.width
        val leftX = 7.dp.toPx()
        val rightX = w - 7.dp.toPx()
        val stringColor = Color(0xFF94A3B8).copy(alpha = 0.45f)

        // Left: hanging red bauble
        drawLine(stringColor, Offset(leftX, 0f), Offset(leftX, 24.dp.toPx()), strokeWidth = 1.dp.toPx())
        drawCircle(Color(0xFFD97706), radius = 1.8.dp.toPx(), center = Offset(leftX, 24.dp.toPx()))
        drawCircle(Color(0xFFDC2626), radius = 4.2.dp.toPx(), center = Offset(leftX, 29.dp.toPx()))
        drawCircle(Color.White.copy(alpha = 0.45f), radius = 1.2.dp.toPx(), center = Offset(leftX - 1.3.dp.toPx(), 27.6.dp.toPx()))

        // Left lower: hanging candy cane hook
        drawLine(stringColor, Offset(leftX, 34.dp.toPx()), Offset(leftX, 56.dp.toPx()), strokeWidth = 0.9.dp.toPx())
        val canePath = Path().apply {
            moveTo(leftX + 3.dp.toPx(), 61.dp.toPx())
            quadraticTo(leftX + 3.dp.toPx(), 55.dp.toPx(), leftX - 1.5.dp.toPx(), 56.dp.toPx())
            lineTo(leftX - 1.5.dp.toPx(), 74.dp.toPx())
        }
        drawPath(canePath, Color(0xFFEF4444), style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round))
        drawLine(Color.White, Offset(leftX - 1.5.dp.toPx(), 61.dp.toPx()), Offset(leftX - 1.5.dp.toPx(), 64.dp.toPx()), strokeWidth = 2.2.dp.toPx())
        drawLine(Color.White, Offset(leftX - 1.5.dp.toPx(), 68.dp.toPx()), Offset(leftX - 1.5.dp.toPx(), 71.dp.toPx()), strokeWidth = 2.2.dp.toPx())

        // Right upper: mini pine tree
        drawLine(stringColor, Offset(rightX, 0f), Offset(rightX, 14.dp.toPx()), strokeWidth = 1.dp.toPx())
        val treePath = Path().apply {
            moveTo(rightX, 14.dp.toPx())
            lineTo(rightX - 4.5.dp.toPx(), 25.dp.toPx())
            lineTo(rightX + 4.5.dp.toPx(), 25.dp.toPx())
            close()
        }
        drawPath(treePath, Color(0xFF22C55E))
        drawCircle(Color(0xFFFACC15), radius = 1.2.dp.toPx(), center = Offset(rightX, 14.dp.toPx()))

        // Right lower: hanging gold bauble
        drawLine(stringColor, Offset(rightX, 26.dp.toPx()), Offset(rightX, 58.dp.toPx()), strokeWidth = 0.9.dp.toPx())
        drawCircle(Color(0xFFCA8A04), radius = 4.2.dp.toPx(), center = Offset(rightX, 62.dp.toPx()))
        drawCircle(Color(0xFFFDE047).copy(alpha = 0.55f), radius = 1.3.dp.toPx(), center = Offset(rightX - 1.2.dp.toPx(), 60.5.dp.toPx()))
    }
}

private data class SeasonalParticle(
    val xFraction: Float,
    val yStart: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmp: Float,
    val swayPhase: Float,
    val color: Color
)

/**
 * Fullscreen non-blocking particle overlay triggered by shaking the device (or tapping the snow button).
 * Uses real Android SensorManager (TYPE_ACCELEROMETER) and respects reduced motion.
 */
@Composable
fun ShakeForSnowOverlay(
    season: ActiveSeason,
    shakeEnabled: Boolean,
    manualTriggerNonce: Int,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val reducedMotion = isReducedMotionEnabled()
    var burstId by remember { mutableLongStateOf(0L) }
    var isActive by remember { mutableStateOf(false) }

    LaunchedEffect(manualTriggerNonce) {
        if (manualTriggerNonce > 0 && season != ActiveSeason.NONE && !reducedMotion) {
            burstId = System.currentTimeMillis()
            isActive = true
        }
    }

    DisposableEffect(context, season, shakeEnabled, reducedMotion) {
        if (!shakeEnabled || season == ActiveSeason.NONE || reducedMotion) {
            return@DisposableEffect onDispose { }
        }
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (sensorManager == null || accelerometer == null) {
            return@DisposableEffect onDispose { }
        }

        var lastShakeMs = 0L
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                val now = System.currentTimeMillis()
                if (gForce > 2.15f && now - lastShakeMs > 1800L) {
                    lastShakeMs = now
                    burstId = now
                    isActive = true
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }
        sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    LaunchedEffect(burstId) {
        if (burstId > 0L) {
            isActive = true
            delay(6500L)
            isActive = false
        }
    }

    if (!isActive || season == ActiveSeason.NONE || reducedMotion) return

    val particles = remember(burstId, season) {
        val rng = Random(burstId)
        val palette = when (season) {
            ActiveSeason.CHRISTMAS -> listOf(Color.White, Color(0xFFE0F2FE), Color(0xFFBAE6FD))
            ActiveSeason.HALLOWEEN -> listOf(Color(0xFFFF7A00), Color(0xFFA855F7), Color(0xFFFDE047))
            ActiveSeason.SPRING -> listOf(Color(0xFFFBCFE8), Color(0xFFF9A8D4), Color(0xFFFDE68A))
            ActiveSeason.NONE -> listOf(Color.White)
        }
        List(44) {
            SeasonalParticle(
                xFraction = rng.nextFloat(),
                yStart = -rng.nextFloat() * 0.65f,
                speed = 0.14f + rng.nextFloat() * 0.20f,
                radiusDp = 2.2f + rng.nextFloat() * 3.8f,
                swayAmp = 8f + rng.nextFloat() * 18f,
                swayPhase = rng.nextFloat() * 6.28f,
                color = palette[rng.nextInt(palette.size)]
            )
        }
    }

    var elapsedSec by remember(burstId) { mutableStateOf(0f) }
    LaunchedEffect(burstId) {
        var startNanos = 0L
        while (isActive) {
            withFrameNanos { frameNanos ->
                if (startNanos == 0L) startNanos = frameNanos
                elapsedSec = (frameNanos - startNanos) / 1_000_000_000f
            }
        }
    }

    val fadeAlpha = when {
        elapsedSec < 0.35f -> (elapsedSec / 0.35f).coerceIn(0f, 1f)
        elapsedSec > 5.3f -> ((6.5f - elapsedSec) / 1.2f).coerceIn(0f, 1f)
        else -> 1f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val yFrac = (p.yStart + elapsedSec * p.speed) % 1.15f
            if (yFrac in -0.05f..1.05f) {
                val sway = sin(elapsedSec * 2.1f + p.swayPhase) * p.swayAmp.dp.toPx()
                val x = (p.xFraction * w + sway).coerceIn(0f, w)
                val y = yFrac * h
                drawCircle(
                    color = p.color.copy(alpha = 0.78f * fadeAlpha),
                    radius = p.radiusDp.dp.toPx(),
                    center = Offset(x, y)
                )
            }
        }
    }
}

/**
 * Compact Advent Calendar Home Card (visible in December / Christmas seasonal mode).
 */
@Composable
fun AdventCalendarHomeCard(
    settings: UserSettings,
    today: LocalDate,
    onOpenSheet: () -> Unit,
    onTriggerSnow: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val openedCount = settings.adventOpenedDays.size
    val unlockedUpTo = if (settings.seasonalThemeMode == com.example.data.model.SeasonalThemeMode.CHRISTMAS && today.monthValue != 12) {
        24
    } else {
        today.dayOfMonth.coerceIn(1, 24)
    }

    Surface(
        onClick = onOpenSheet,
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .testTag("advent_calendar_home_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF2B1721),
                            SurfaceCard,
                            Color(0xFF142724)
                        )
                    )
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFEF4444).copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CardGiftcard,
                    contentDescription = tr("Advent Calendar", "Calendario de Adviento"),
                    tint = Color(0xFFFFD166),
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tr("December Advent Calendar", "Calendario de Adviento"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = tr(
                        "$openedCount / 24 opened • Day $unlockedUpTo ready",
                        "$openedCount / 24 abiertos • Día $unlockedUpTo disponible"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
            Surface(
                onClick = onTriggerSnow,
                shape = CircleShape,
                color = SurfaceElevated,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("trigger_snow_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.AcUnit,
                        contentDescription = tr("Make it snow", "Hacer nevar"),
                        tint = Color(0xFF7DD3FC),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdventCalendarSheet(
    settings: UserSettings,
    today: LocalDate,
    onOpenDay: (Int) -> Unit,
    onTriggerSnow: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    var selectedItem by remember { mutableStateOf<AdventDayItem?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = tr("Advent Calendar 1–24", "Calendario de Adviento 1–24"),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = tr(
                            "Open a daily training micro-challenge. Shake phone for snow!",
                            "Abre un micro-reto diario. ¡Agita el móvil para ver nieve!"
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
                Surface(
                    onClick = onTriggerSnow,
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF0EA5E9).copy(alpha = 0.16f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AcUnit,
                            contentDescription = tr("Snow", "Nieve"),
                            tint = Color(0xFF7DD3FC),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = tr("Snow", "Nieve"),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFF7DD3FC),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            selectedItem?.let { item ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(text = item.emoji, fontSize = 22.sp)
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${tr("Day", "Día")} ${item.day} — ${if (isEs) item.titleEs else item.titleEn}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = if (isEs) item.challengeEs else item.challengeEn,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "${tr("Badge unlocked:", "Insignia desbloqueada:")} ${if (isEs) item.rewardBadgeEs else item.rewardBadgeEn}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accent
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SeasonalEngine.adventDays, key = { it.day }) { item ->
                    val opened = item.day in settings.adventOpenedDays
                    val unlockable = SeasonalEngine.isAdventDoorUnlockable(item.day, settings, today)
                    val bg = when {
                        opened -> accent.copy(alpha = 0.18f)
                        unlockable -> SurfaceElevated
                        else -> Color(0xFF141821)
                    }
                    val borderColor = when {
                        selectedItem?.day == item.day -> accent
                        opened -> accent.copy(alpha = 0.45f)
                        unlockable -> Color(0xFFFFD166).copy(alpha = 0.45f)
                        else -> BorderSubtle
                    }
                    Box(
                        modifier = Modifier
                            .height(64.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg)
                            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                            .clickable(enabled = unlockable || opened) {
                                if (!opened) onOpenDay(item.day)
                                selectedItem = item
                            }
                            .testTag("advent_day_${item.day}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (opened) {
                                Text(text = item.emoji, fontSize = 18.sp)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${item.day}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = accent
                                    )
                                    Spacer(Modifier.width(2.dp))
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = accent,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            } else if (unlockable) {
                                Text(
                                    text = "${item.day}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFD166),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = tr("Open", "Abrir"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = tr("Locked", "Bloqueado"),
                                    tint = TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${item.day}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = MaterialTheme.colorScheme.onPrimary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(tr("Done", "Listo"), fontWeight = FontWeight.Bold)
            }
        }
    }
}
