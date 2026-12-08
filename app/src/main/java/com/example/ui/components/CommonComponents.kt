package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.LocalGradientCards
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.SurfaceHighest
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

fun routineGlyphIcon(glyph: String): ImageVector {
    return when (glyph) {
        "barbell" -> Icons.Filled.FitnessCenter
        "pullup" -> Icons.Filled.SportsGymnastics
        "legs" -> Icons.AutoMirrored.Filled.DirectionsRun
        "dumbbell" -> Icons.Filled.FitnessCenter
        "figureStrength" -> Icons.Filled.AccessibilityNew
        "timer" -> Icons.Filled.Timer
        "bolt" -> Icons.Filled.Bolt
        else -> Icons.Filled.FitnessCenter
    }
}

@Composable
fun RoutineGlyphBadge(
    glyph: String,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    isActive: Boolean = true
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(12.dp))
            .background(if (isActive) accent else SurfaceElevated),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isActive) routineGlyphIcon(glyph) else Icons.Filled.NightsStay,
            contentDescription = glyph,
            tint = if (isActive) onAccent else TextSecondary,
            modifier = Modifier.size(size * 0.54f)
        )
    }
}

@Composable
fun OpenGymCard(
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceCard,
    accentGlow: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit
) {
    val useGradient = LocalGradientCards.current
    val shape = RoundedCornerShape(20.dp)
    val bgModifier = if (useGradient) {
        Modifier.background(
            Brush.linearGradient(
                colors = listOf(
                    accentGlow.copy(alpha = 0.08f),
                    containerColor,
                    SurfaceElevated.copy(alpha = 0.72f)
                )
            )
        )
    } else {
        Modifier.background(containerColor)
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            .clip(shape)
            .then(bgModifier)
            .border(1.dp, BorderSubtle, shape),
        shape = shape,
        color = Color.Transparent
    ) {
        content()
    }
}

@Composable
fun SegmentedPillToggle(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        options.forEachIndexed { idx, label ->
            val selected = idx == selectedIndex
            val bgColor by animateColorAsState(
                targetValue = if (selected) SurfaceHighest else Color.Transparent,
                label = "seg_bg"
            )
            val txtColor by animateColorAsState(
                targetValue = if (selected) TextPrimary else TextSecondary,
                label = "seg_txt"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bgColor)
                    .clickable { onSelect(idx) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = txtColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ProgressPillBar(
    progress: Float,
    color: Color,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "bar"
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(SurfaceHighest)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animated)
                .height(height)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun TagBadge(
    text: String,
    modifier: Modifier = Modifier,
    containerColor: Color = SurfaceElevated,
    contentColor: Color = TextSecondary
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(containerColor)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SetCheckCircle(
    checked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale by animateFloatAsState(
        targetValue = if (checked) 1.06f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "check_scale"
    )
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val bg by animateColorAsState(
        targetValue = if (checked) accent.copy(alpha = 0.90f) else Color.Transparent,
        label = "check_bg"
    )
    val borderCol by animateColorAsState(
        targetValue = if (checked) accent else SurfaceHighest,
        label = "check_border"
    )
    Box(
        modifier = modifier
            .size(38.dp)
            .scale(scale)
            .clip(CircleShape)
            .background(bg)
            .border(
                width = 2.dp,
                color = borderCol,
                shape = CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Filled.Check,
                contentDescription = "Completed set",
                tint = onAccent,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun EmptyStatePanel(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    OpenGymCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(SurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(26.dp)
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
            if (actionLabel != null && onAction != null) {
                Spacer(Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(accent)
                        .clickable(onClick = onAction)
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = onAccent
                    )
                }
            }
        }
    }
}
