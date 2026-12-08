package com.example.ui.components

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.widget.VideoView
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloseFullscreen
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.ImageLoader
import coil.compose.AsyncImage
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.ExerciseItem
import com.example.domain.ExerciseLocalization
import com.example.domain.ExerciseMediaCatalog
import com.example.domain.LocalMediaStore
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalAppIsEs
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.tr
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private val AnatomicalCrimson = Color(0xFFC62828)
private val StudioWhite = Color(0xFFFFFFFF)
private val StudioPlaceholderBg = Color(0xFFF3F5F8)
private val FloatingPillBg = Color(0xFF474C54).copy(alpha = 0.78f)
private val FloatingPillBgDark = Color(0xFF1A1E26).copy(alpha = 0.84f)

@Composable
internal fun rememberGifImageLoader(): ImageLoader {
    val context = LocalContext.current
    return remember(context) {
        ImageLoader.Builder(context)
            .components {
                if (Build.VERSION.SDK_INT >= 28) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .crossfade(false)
            .build()
    }
}

@Composable
private fun rememberVideoFirstFrame(path: String?): Bitmap? {
    var bitmap by remember(path) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(path) {
        if (path.isNullOrBlank()) {
            bitmap = null
            return@LaunchedEffect
        }
        bitmap = withContext(Dispatchers.IO) {
            runCatching {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(path)
                    retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } finally {
                    runCatching { retriever.release() }
                }
            }.getOrNull()
        }
    }
    return bitmap
}

@Composable
private fun LocalExerciseVideoPlayer(
    videoFile: File,
    paused: Boolean,
    modifier: Modifier = Modifier
) {
    var videoViewRef by remember { mutableStateOf<VideoView?>(null) }

    LaunchedEffect(paused, videoViewRef) {
        val vv = videoViewRef ?: return@LaunchedEffect
        runCatching {
            if (paused) {
                if (vv.isPlaying) vv.pause()
            } else {
                if (!vv.isPlaying) vv.start()
            }
        }
    }

    DisposableEffect(videoFile.absolutePath) {
        onDispose {
            runCatching { videoViewRef?.stopPlayback() }
        }
    }

    AndroidView(
        factory = { ctx ->
            VideoView(ctx).apply {
                setVideoURI(Uri.fromFile(videoFile))
                setOnPreparedListener { mp ->
                    mp.isLooping = true
                    runCatching { mp.setVolume(0f, 0f) }
                    if (!paused) start()
                }
                videoViewRef = this
            }
        },
        update = { vv ->
            videoViewRef = vv
        },
        modifier = modifier
    )
}

/**
 * White-studio animated real-person exercise demonstration card modeled after openGym:
 * - Shows user's own photo, GIF, or looping video if attached to this exercise.
 * - Otherwise loads real public-domain studio people performing the movement (2-frame
 *   start -> peak animation via Coil, disk + memory cached).
 * - Tap anywhere to pause/resume, double-tap or tap expand for fullscreen pinch-to-zoom.
 * - Falls back to anatomical canvas only if offline & image fails to load, or if the user
 *   explicitly chooses "Anatomía" inside the fullscreen modal.
 */
@Composable
fun ExerciseAnimatedDemoCard(
    exercise: ExerciseItem,
    mode: String = exercise.defaultMode,
    height: Dp = 236.dp,
    overrideMediaPath: String? = null,
    overrideMediaIsVideo: Boolean = false,
    onMinimizeClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEs = LocalAppIsEs.current
    val accent = MaterialTheme.colorScheme.primary
    val imageLoader = rememberGifImageLoader()

    var speedIdx by remember { mutableIntStateOf(1) } // 0 = 0.5x, 1 = 1x, 2 = 1.5x
    var paused by remember { mutableStateOf(false) }
    var femaleSilhouette by remember { mutableStateOf(false) }
    var frozenPhase by remember { mutableFloatStateOf(0.5f) }
    var fullscreenOpen by remember { mutableStateOf(false) }

    val effectiveMediaPath = overrideMediaPath?.takeIf { it.isNotBlank() } ?: exercise.customMediaPath
    val customMediaFile = remember(effectiveMediaPath) {
        effectiveMediaPath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }
    val customIsVideo = remember(effectiveMediaPath, overrideMediaIsVideo) {
        overrideMediaIsVideo || LocalMediaStore.isVideoPath(effectiveMediaPath)
    }
    val mediaFrames = remember(exercise.id, exercise.n, exercise.eq, exercise.bp, exercise.tg) {
        ExerciseMediaCatalog.resolveMedia(exercise, allowBodyPartFallback = true)
    }

    var preferVector by remember(exercise.id, effectiveMediaPath) { mutableStateOf(false) }
    var frame0Loaded by remember(exercise.id) { mutableStateOf(false) }
    var frame1Loaded by remember(exercise.id) { mutableStateOf(false) }
    var frameLoadFailed by remember(exercise.id) { mutableStateOf(false) }

    val showCustomMedia = customMediaFile != null && !preferVector
    val showCustomVideo = showCustomMedia && customIsVideo
    val showCustomImage = showCustomMedia && !customIsVideo
    val showPhotoSequence = !showCustomMedia && mediaFrames != null && !preferVector && !frameLoadFailed
    val showVectorFallback = preferVector || (!showCustomMedia && (!showPhotoSequence || frameLoadFailed))

    val speedLabel = when (speedIdx) {
        0 -> "0.5x"
        2 -> "1.5x"
        else -> "1x"
    }
    val durationMs = when (speedIdx) {
        0 -> 2150
        2 -> 780
        else -> 1150
    }

    val pattern = remember(exercise.n, exercise.bp, mode) {
        detectMotionPattern(exercise.n, exercise.bp, mode)
    }
    val transition = rememberInfiniteTransition(label = "exercise_demo_${exercise.id}")
    val animatedPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "demo_phase"
    )
    val phase = if (paused) frozenPhase else animatedPhase
    val cue = phaseCueFor(pattern)

    // Smooth binary-with-micro-crossfade for 2-frame real-person studio procedure
    val frame1Alpha = when {
        phase < 0.42f -> 0f
        phase > 0.58f -> 1f
        else -> (phase - 0.42f) / 0.16f
    }

    val customReq = remember(customMediaFile?.absolutePath, customIsVideo) {
        if (customMediaFile != null && !customIsVideo) {
            ImageRequest.Builder(context)
                .data(customMediaFile)
                .diskCachePolicy(CachePolicy.DISABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        } else null
    }
    val req0 = remember(mediaFrames?.frame0Url) {
        mediaFrames?.let {
            ImageRequest.Builder(context)
                .data(it.frame0Url)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }
    val req1 = remember(mediaFrames?.frame1Url) {
        mediaFrames?.let {
            ImageRequest.Builder(context)
                .data(it.frame1Url)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(22.dp))
            .background(StudioWhite)
            .border(1.dp, BorderSubtle, RoundedCornerShape(22.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = {
                        if (!paused) frozenPhase = animatedPhase
                        paused = !paused
                    },
                    onDoubleTap = {
                        fullscreenOpen = true
                    }
                )
            }
    ) {
        // Subtle clean loading state while real-person photo loads (no stick figures flashing!)
        if (showPhotoSequence && !frame0Loaded) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(StudioPlaceholderBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = Color(0xFFB5BDC9),
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Anatomical vector canvas ONLY when offline error or user explicitly selected Anatomy view
        if (showVectorFallback) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 18.dp, bottom = 36.dp, start = 14.dp, end = 14.dp)
            ) {
                val w = size.width
                val h = size.height
                val floorY = h * 0.86f
                drawStudioStage(w, h, floorY, AnatomicalCrimson, compact = false, lightStudio = true)
                drawMotionPattern(
                    pattern = pattern,
                    w = w,
                    h = h,
                    floorY = floorY,
                    phase = phase,
                    accent = AnatomicalCrimson,
                    strokeScale = 1.12f,
                    female = femaleSilhouette
                )
            }
        }

        // User's own attached or recorded video
        if (showCustomVideo && customMediaFile != null) {
            LocalExerciseVideoPlayer(
                videoFile = customMediaFile,
                paused = paused,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            )
            Surface(
                shape = CircleShape,
                color = FloatingPillBgDark,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                    Text(
                        text = tr("Your video", "Tu video"),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }
        }

        // User's own attached or captured photo / GIF
        if (showCustomImage && customReq != null) {
            AsyncImage(
                model = customReq,
                imageLoader = imageLoader,
                contentDescription = ExerciseLocalization.exerciseName(exercise, isEs),
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 8.dp, horizontal = 10.dp)
            )
        }

        // Real-person studio exercise demonstration sequence (2-frame animated procedure)
        if (showPhotoSequence && req0 != null && req1 != null) {
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = req0,
                    imageLoader = imageLoader,
                    contentDescription = ExerciseLocalization.exerciseName(exercise, isEs),
                    contentScale = ContentScale.Fit,
                    onSuccess = { frame0Loaded = true },
                    onError = { frameLoadFailed = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                )
                AsyncImage(
                    model = req1,
                    imageLoader = imageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    onSuccess = { frame1Loaded = true },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(vertical = 8.dp, horizontal = 12.dp)
                        .alpha(if (frame1Loaded) frame1Alpha else 0f)
                )
            }
        }

        // Top-right fullscreen zoom button
        Surface(
            onClick = { fullscreenOpen = true },
            shape = CircleShape,
            color = FloatingPillBg.copy(alpha = 0.58f),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Fullscreen,
                contentDescription = tr("Zoom & expand", "Agrandar imagen"),
                tint = Color.White,
                modifier = Modifier
                    .padding(6.dp)
                    .size(17.dp)
            )
        }

        // Bottom-left floating pill: "Minimizar" (in workout) or "Agrandar" (in details)
        Surface(
            onClick = {
                if (onMinimizeClick != null) onMinimizeClick() else fullscreenOpen = true
            },
            shape = CircleShape,
            color = FloatingPillBg,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (onMinimizeClick != null) Icons.Filled.CloseFullscreen else Icons.Filled.OpenInFull,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (onMinimizeClick != null) tr("Minimize", "Minimizar") else tr("Expand", "Agrandar"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }

        // Bottom-right floating pill: "|| toca para pausar" / "▶ toca para reanudar"
        Surface(
            onClick = {
                if (!paused) frozenPhase = animatedPhase
                paused = !paused
            },
            shape = CircleShape,
            color = FloatingPillBg,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = if (paused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (paused) tr("tap to resume", "toca para reanudar") else tr("tap to pause", "toca para pausar"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }

    // Fullscreen Pinch-to-Zoom & Pan Modal
    if (fullscreenOpen) {
        var zoomScale by remember { mutableFloatStateOf(1f) }
        var zoomOffset by remember { mutableStateOf(Offset.Zero) }

        Dialog(
            onDismissRequest = { fullscreenOpen = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = SurfaceCard,
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ExerciseLocalization.exerciseName(exercise, isEs),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${ExerciseLocalization.targetMuscle(exercise.tg, isEs)} · ${ExerciseLocalization.equipment(exercise.eq, isEs)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        IconButton(onClick = { fullscreenOpen = false }) {
                            Icon(Icons.Filled.Close, contentDescription = tr("Close", "Cerrar"), tint = TextSecondary)
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(330.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(StudioWhite)
                            .border(1.dp, BorderSubtle, RoundedCornerShape(20.dp))
                            .pointerInput(Unit) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val nextScale = (zoomScale * zoom).coerceIn(1f, 3f)
                                    zoomScale = nextScale
                                    zoomOffset = if (nextScale <= 1.02f) {
                                        Offset.Zero
                                    } else {
                                        val maxPan = 160f * (nextScale - 1f)
                                        Offset(
                                            (zoomOffset.x + pan.x).coerceIn(-maxPan, maxPan),
                                            (zoomOffset.y + pan.y).coerceIn(-maxPan, maxPan)
                                        )
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        zoomScale = if (zoomScale > 1.2f) 1f else 2f
                                        zoomOffset = Offset.Zero
                                    },
                                    onTap = {
                                        if (!paused) frozenPhase = animatedPhase
                                        paused = !paused
                                    }
                                )
                            }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer(
                                    scaleX = zoomScale,
                                    scaleY = zoomScale,
                                    translationX = zoomOffset.x,
                                    translationY = zoomOffset.y
                                )
                        ) {
                            if (showVectorFallback) {
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(16.dp)
                                ) {
                                    val w = size.width
                                    val h = size.height
                                    val floorY = h * 0.86f
                                    drawStudioStage(w, h, floorY, AnatomicalCrimson, compact = false, lightStudio = true)
                                    drawMotionPattern(
                                        pattern = pattern,
                                        w = w,
                                        h = h,
                                        floorY = floorY,
                                        phase = phase,
                                        accent = AnatomicalCrimson,
                                        strokeScale = 1.38f,
                                        female = femaleSilhouette
                                    )
                                }
                            }
                            if (showCustomVideo && customMediaFile != null) {
                                LocalExerciseVideoPlayer(
                                    videoFile = customMediaFile,
                                    paused = paused,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color.Black)
                                )
                            }
                            if (showCustomImage && customReq != null) {
                                AsyncImage(
                                    model = customReq,
                                    imageLoader = imageLoader,
                                    contentDescription = ExerciseLocalization.exerciseName(exercise, isEs),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                )
                            }
                            if (showPhotoSequence && req0 != null && req1 != null) {
                                AsyncImage(
                                    model = req0,
                                    imageLoader = imageLoader,
                                    contentDescription = ExerciseLocalization.exerciseName(exercise, isEs),
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                )
                                AsyncImage(
                                    model = req1,
                                    imageLoader = imageLoader,
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(10.dp)
                                        .alpha(if (frame1Loaded) frame1Alpha else 0f)
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = FloatingPillBgDark,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Text(
                                    text = if (zoomScale > 1.05f) "${String.format(java.util.Locale.US, "%.1f", zoomScale)}x" else tr("Pinch to zoom", "Pellizca para zoom"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }

                    Text(cue, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (customMediaFile != null || (mediaFrames != null && !frameLoadFailed)) {
                                Surface(
                                    onClick = { preferVector = !preferVector },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated
                                ) {
                                    Text(
                                        text = if (preferVector) tr("Real Demo", "Demo Real") else tr("Anatomy", "Anatomía"),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                            if (showVectorFallback) {
                                Surface(
                                    onClick = { femaleSilhouette = !femaleSilhouette },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SurfaceElevated
                                ) {
                                    Text(
                                        text = if (femaleSilhouette) "F" else "M",
                                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                onClick = {
                                    if (!paused) frozenPhase = animatedPhase
                                    paused = !paused
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceElevated
                            ) {
                                Text(
                                    text = if (paused) tr("Play", "Reproducir") else tr("Pause", "Pausar"),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                            Surface(
                                onClick = { speedIdx = (speedIdx + 1) % 3 },
                                shape = RoundedCornerShape(10.dp),
                                color = SurfaceElevated
                            ) {
                                Text(
                                    text = speedLabel,
                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFamily),
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Real-person white-studio exercise thumbnail for Exercises list rows (NO stick figures!).
 * Shows the user's custom photo/GIF/video if attached, otherwise animates the verified
 * real-person 2-frame studio demonstration smoothly using the list's shared animation phase.
 */
@Composable
fun ExerciseMiniDemoThumb(
    exercise: ExerciseItem,
    size: Dp = 56.dp,
    sharedPhase: Float? = null,
    customMediaPath: String? = null,
    customMediaIsVideo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val accent = MaterialTheme.colorScheme.primary
    val imageLoader = rememberGifImageLoader()

    val effectivePath = customMediaPath?.takeIf { it.isNotBlank() } ?: exercise.customMediaPath
    val customFile = remember(effectivePath) {
        effectivePath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }
    val isVideo = remember(effectivePath, customMediaIsVideo) {
        customMediaIsVideo || LocalMediaStore.isVideoPath(effectivePath)
    }
    val videoThumb = if (customFile != null && isVideo) rememberVideoFirstFrame(customFile.absolutePath) else null

    val mediaFrames = remember(exercise.id, exercise.n, exercise.eq, exercise.bp, exercise.tg) {
        ExerciseMediaCatalog.resolveMedia(exercise, allowBodyPartFallback = true)
    }
    var frame1Ready by remember(exercise.id) { mutableStateOf(false) }

    val frame1Alpha = if (sharedPhase != null) {
        when {
            sharedPhase < 0.44f -> 0f
            sharedPhase > 0.56f -> 1f
            else -> (sharedPhase - 0.44f) / 0.12f
        }
    } else 0f

    val req0 = remember(mediaFrames?.frame0Url) {
        mediaFrames?.let {
            ImageRequest.Builder(context)
                .data(it.frame0Url)
                .size(220)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }
    val req1 = remember(mediaFrames?.frame1Url) {
        mediaFrames?.let {
            ImageRequest.Builder(context)
                .data(it.frame1Url)
                .size(220)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(13.dp))
            .background(StudioWhite)
            .border(
                1.dp,
                if (customFile != null || exercise.isCustom) accent.copy(alpha = 0.55f) else BorderSubtle,
                RoundedCornerShape(13.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        when {
            customFile != null && isVideo -> {
                if (videoThumb != null) {
                    Image(
                        bitmap = videoThumb.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF14171F)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(3.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
            customFile != null -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(customFile)
                        .size(220)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            req0 != null -> {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = Color(0xFFD0D7E2),
                    modifier = Modifier.size(20.dp)
                )
                AsyncImage(
                    model = req0,
                    imageLoader = imageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                if (req1 != null && sharedPhase != null) {
                    AsyncImage(
                        model = req1,
                        imageLoader = imageLoader,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        onSuccess = { frame1Ready = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(if (frame1Ready) frame1Alpha else 0f)
                    )
                }
            }
            else -> {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = Color(0xFF9EA7B4),
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

/**
 * Large square studio preview cube for Exercises Grid View ("cubo" like original openGym),
 * rendering real-person animated studio frames or the user's own photo/GIF/video.
 */
@Composable
fun ExerciseGridDemoThumb(
    exercise: ExerciseItem,
    height: Dp = 132.dp,
    sharedPhase: Float? = null,
    customMediaPath: String? = null,
    customMediaIsVideo: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = rememberGifImageLoader()

    val effectivePath = customMediaPath?.takeIf { it.isNotBlank() } ?: exercise.customMediaPath
    val customFile = remember(effectivePath) {
        effectivePath?.takeIf { it.isNotBlank() }?.let { File(it) }?.takeIf { it.exists() }
    }
    val isVideo = remember(effectivePath, customMediaIsVideo) {
        customMediaIsVideo || LocalMediaStore.isVideoPath(effectivePath)
    }
    val videoThumb = if (customFile != null && isVideo) rememberVideoFirstFrame(customFile.absolutePath) else null

    val mediaFrames = remember(exercise.id, exercise.n, exercise.eq, exercise.bp, exercise.tg) {
        ExerciseMediaCatalog.resolveMedia(exercise, allowBodyPartFallback = true)
    }
    var frame1Ready by remember(exercise.id) { mutableStateOf(false) }

    val frame1Alpha = if (sharedPhase != null) {
        when {
            sharedPhase < 0.44f -> 0f
            sharedPhase > 0.56f -> 1f
            else -> (sharedPhase - 0.44f) / 0.12f
        }
    } else 0f

    val req0 = remember(mediaFrames?.frame0Url) {
        mediaFrames?.let {
            ImageRequest.Builder(context)
                .data(it.frame0Url)
                .size(360)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }
    val req1 = remember(mediaFrames?.frame1Url) {
        mediaFrames?.let {
            ImageRequest.Builder(context)
                .data(it.frame1Url)
                .size(360)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .build()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(14.dp))
            .background(StudioWhite)
            .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        when {
            customFile != null && isVideo -> {
                if (videoThumb != null) {
                    Image(
                        bitmap = videoThumb.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF14171F)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Videocam, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
            customFile != null -> {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(customFile)
                        .size(360)
                        .build(),
                    imageLoader = imageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
            }
            req0 != null -> {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = Color(0xFFD0D7E2),
                    modifier = Modifier.size(28.dp)
                )
                AsyncImage(
                    model = req0,
                    imageLoader = imageLoader,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(4.dp)
                )
                if (req1 != null && sharedPhase != null) {
                    AsyncImage(
                        model = req1,
                        imageLoader = imageLoader,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        onSuccess = { frame1Ready = true },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(4.dp)
                            .alpha(if (frame1Ready) frame1Alpha else 0f)
                    )
                }
            }
            else -> {
                Icon(
                    imageVector = Icons.Filled.FitnessCenter,
                    contentDescription = null,
                    tint = Color(0xFF9EA7B4),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
private fun phaseCueFor(pattern: DemoMotionPattern): String = when (pattern) {
    DemoMotionPattern.WALL_PUSHUP -> tr("Hands on wall · gentle elbow bend", "Manos en pared · empuje suave")
    DemoMotionPattern.KNEE_PUSHUP -> tr("Knees anchored · chest to floor", "Rodillas apoyadas · pecho al suelo")
    DemoMotionPattern.INCLINE_PUSHUP -> tr("Hands elevated · controlled tempo", "Manos elevadas · ritmo controlado")
    DemoMotionPattern.PUSHUP -> tr("Rigid plank · full lockout", "Cuerpo en tabla · empuje completo")
    DemoMotionPattern.DECLINE_PUSHUP -> tr("Feet elevated · upper chest drive", "Pies elevados · foco pectoral alto")
    DemoMotionPattern.BENCH_PRESS -> tr("Touch chest · press evenly", "Baja al pecho · empuja firme")
    DemoMotionPattern.INCLINE_BENCH_PRESS -> tr("Incline bench · upper pec press", "Banco inclinado · foco pecho alto")
    DemoMotionPattern.CHEST_FLY -> tr("Soft elbows · squeeze pecs", "Codos suaves · junta al centro")
    DemoMotionPattern.CABLE_CROSSOVER -> tr("Constant tension · cross hands", "Tensión continua · cruza al frente")
    DemoMotionPattern.PLANK -> tr("Isometric brace · breathe steady", "Abdomen firme · respira continuo")
    DemoMotionPattern.SIDE_PLANK -> tr("Hips high · straight lateral line", "Cadera alta · línea lateral firme")
    DemoMotionPattern.CRUNCH -> tr("Ribs to pelvis · exhale up", "Eleva hombros · suelta aire arriba")
    DemoMotionPattern.HANGING_LEG_RAISE -> tr("Control swing · curl pelvis", "Sin balanceo · eleva pelvis")
    DemoMotionPattern.RUSSIAN_TWIST -> tr("Rotate torso · brace core", "Gira el torso · abdomen activo")
    DemoMotionPattern.BICYCLE_CRUNCH -> tr("Elbow to opposite knee · smooth", "Codo a rodilla opuesta · fluido")
    DemoMotionPattern.AB_WHEEL -> tr("Roll out controlled · neutral back", "Extiende controlado · espalda neutra")
    DemoMotionPattern.MOUNTAIN_CLIMBER -> tr("Drive knees fast · hips low", "Rodillas al pecho · cadera estable")
    DemoMotionPattern.PULLUP -> tr("Full hang · chest to bar", "Cuelga completo · pecho a barra")
    DemoMotionPattern.LAT_PULLDOWN -> tr("Elbows to ribs · squeeze lats", "Codos a costillas · activa dorsal")
    DemoMotionPattern.ROW -> tr("Neutral back · pull elbows back", "Espalda neutra · codos atrás")
    DemoMotionPattern.SEATED_CABLE_ROW -> tr("Tall chest · squeeze shoulder blades", "Pecho alto · junta escápulas")
    DemoMotionPattern.INVERTED_ROW -> tr("Rigid body · chest to bar", "Cuerpo recto · pecho a la barra")
    DemoMotionPattern.FACE_PULL -> tr("Pull to brow · external rotation", "Tira a la frente · rota hombros")
    DemoMotionPattern.SHRUG -> tr("Lift traps straight up · pause", "Sube hombros recto · pausa arriba")
    DemoMotionPattern.BACK_EXTENSION -> tr("Hinge at hips · squeeze glutes", "Bisagra en cadera · glúteo firme")
    DemoMotionPattern.SQUAT -> tr("Knees track toes · drive tall", "Cadera atrás · empuja con planta")
    DemoMotionPattern.SUMO_SQUAT -> tr("Wide stance · knees pushed out", "Postura amplia · rodillas afuera")
    DemoMotionPattern.LUNGE -> tr("Vertical torso · drop back knee", "Torso erguido · baja rodilla atrás")
    DemoMotionPattern.BULGARIAN_SPLIT_SQUAT -> tr("Rear foot elevated · deep drive", "Pie trasero elevado · baja profundo")
    DemoMotionPattern.LEG_PRESS -> tr("Full range · don't lock knees", "Rango completo · sin bloquear rodillas")
    DemoMotionPattern.LEG_EXTENSION -> tr("Squeeze quads at top · slow down", "Aprieta cuádriceps · baja lento")
    DemoMotionPattern.LEG_CURL -> tr("Curl heels to glutes · control", "Talones al glúteo · baja suave")
    DemoMotionPattern.HIP_THRUST -> tr("Drive heels · full glute squeeze", "Empuja talones · aprieta glúteo")
    DemoMotionPattern.DEADLIFT -> tr("Neutral spine · hinge & stand", "Espalda recta · empuje de cadera")
    DemoMotionPattern.KETTLEBELL_SWING -> tr("Explosive hip snap · float bell", "Golpe de cadera · brazos relajados")
    DemoMotionPattern.CALF_RAISE -> tr("Full stretch · pause on toes", "Estira abajo · pausa de puntillas")
    DemoMotionPattern.OVERHEAD_PRESS -> tr("Brace core · press overhead", "Abdomen firme · empuja arriba")
    DemoMotionPattern.ARNOLD_PRESS -> tr("Rotate palms · press overhead", "Gira palmas al empujar arriba")
    DemoMotionPattern.LATERAL_RAISE -> tr("Lead elbows · shoulder height", "Eleva hasta altura de hombros")
    DemoMotionPattern.FRONT_RAISE -> tr("Smooth lift · no body swing", "Elevación controlada sin impulso")
    DemoMotionPattern.UPRIGHT_ROW -> tr("Elbows lead · chest height", "Codos guían hasta altura pecho")
    DemoMotionPattern.DIP -> tr("Controlled descent · press tall", "Baja controlado · empuja arriba")
    DemoMotionPattern.CURL -> tr("Pinned elbows · full squeeze", "Codos quietos · flexión completa")
    DemoMotionPattern.HAMMER_CURL -> tr("Neutral grip · control lowering", "Agarre neutro · bajada lenta")
    DemoMotionPattern.PREACHER_CURL -> tr("Arms locked on pad · strict curl", "Brazos apoyados · curl estricto")
    DemoMotionPattern.TRICEP_EXTENSION -> tr("Elbows fixed · clean lockout", "Codos fijos · extiende completo")
    DemoMotionPattern.CABLE_PUSHDOWN -> tr("Lock elbows at ribs · extend down", "Codos pegados · extiende abajo")
    DemoMotionPattern.SKULLCRUSHER -> tr("Lower to forehead · extend up", "Baja hacia frente · extiende arriba")
    DemoMotionPattern.CARDIO_JUMP -> tr("Soft landing · steady rhythm", "Aterrizaje suave · ritmo constante")
    DemoMotionPattern.BURPEE -> tr("Plank, snap feet, jump tall", "Plancha, recoge pies y salta")
    DemoMotionPattern.JUMP_ROPE -> tr("Light hops · wrists turn rope", "Saltos cortos · gira muñecas")
    DemoMotionPattern.RUNNING_TREADMILL -> tr("Midfoot strike · steady cadence", "Pisada media · cadencia constante")
    DemoMotionPattern.CYCLING -> tr("Smooth cadence · tall posture", "Pedaleo fluido · postura erguida")
    DemoMotionPattern.ROWING_ERG -> tr("Legs, hips, then arms pull", "Piernas, cadera y luego brazos")
    DemoMotionPattern.CHILD_POSE -> tr("Hips to heels · deep slow breath", "Cadera a talones · respira profundo")
    DemoMotionPattern.CAT_COW -> tr("Arch and round spine smoothly", "Arquea y redondea la espalda")
    DemoMotionPattern.DOWNWARD_DOG -> tr("Hips high · press heels down", "Cadera arriba · baja los talones")
    DemoMotionPattern.COBRA_STRETCH -> tr("Lift chest · shoulders relaxed", "Eleva pecho · hombros relajados")
    DemoMotionPattern.HAMSTRING_STRETCH -> tr("Hinge from hips · long spine", "Inclina desde cadera · sin rebote")
    DemoMotionPattern.HIP_FLEXOR_STRETCH -> tr("Tuck pelvis · shift hips forward", "Activa glúteo · adelanta cadera")
    DemoMotionPattern.SHOULDER_DISLOCATE -> tr("Wide grip · slow overhead arc", "Agarre amplio · arco controlado")
    DemoMotionPattern.FOAM_ROLL -> tr("Roll slowly · pause on tight spots", "Rueda lento · pausa en puntos tensos")
    DemoMotionPattern.LANDMINE_PRESS -> tr("Brace core · press on arc", "Abdomen firme · empuja en arco")
    DemoMotionPattern.TURKISH_GETUP -> tr("Eyes on weight · locked arm", "Mira la pesa · brazo extendido")
    DemoMotionPattern.CLEAN_AND_PRESS -> tr("Explosive pull · drive overhead", "Tirón explosivo · empuje arriba")
    DemoMotionPattern.FARMER_CARRY -> tr("Tall posture · crisp steady steps", "Postura alta · pasos firmes")
    DemoMotionPattern.BATTLE_ROPES -> tr("Athletic stance · steady waves", "Base firme · ondas constantes")
    DemoMotionPattern.PISTOL_SQUAT -> tr("Balance full foot · deep control", "Equilibrio total · baja profundo")
    DemoMotionPattern.BOX_JUMP -> tr("Explode up · land soft on box", "Salta explosivo · aterriza suave")
    DemoMotionPattern.SLED_PUSH -> tr("Forward lean · powerful leg drive", "Inclina el cuerpo · empuje fuerte")
    DemoMotionPattern.PEC_DECK -> tr("Squeeze elbows together · slow open", "Junta brazos · abre controlado")
    DemoMotionPattern.WOODCHOPPER -> tr("Rotate core · keep arms long", "Rota el core · brazos estirados")
    DemoMotionPattern.MUAY_THAI_KICK -> tr("Pivot standing foot · whip hip through", "Pivota pie base · gira la cadera")
    DemoMotionPattern.MUAY_THAI_KNEE -> tr("Drive knee forward · pull guard tight", "Impulsa rodilla al frente · guardia alta")
    DemoMotionPattern.SHADOWBOXING -> tr("Snap punches · protect chin at all times", "Golpes rápidos · protege el mentón")
    DemoMotionPattern.HANDSTAND_PUSHUP -> tr("Tight core · lower head to mat", "Core compacto · baja controlado")
    DemoMotionPattern.L_SIT -> tr("Depress shoulders · lock knees straight", "Empuja hombros abajo · piernas rectas")
    DemoMotionPattern.BIRD_DOG -> tr("Extend opposite arm & leg · flat hips", "Extiende brazo y pierna opuestos")
    DemoMotionPattern.CLAMSHELL -> tr("Feet together · open top knee smoothly", "Pies juntos · abre rodilla con control")
}
