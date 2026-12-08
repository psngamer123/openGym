package com.example.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.tr

/**
 * Reusable drag-and-drop dashboard module list with tactile drag handles AND
 * accessible up/down buttons + visibility switches.
 */
@Composable
fun ReorderableModuleList(
    items: List<String>,
    hiddenIds: Set<String>,
    labelFor: @Composable (String) -> String,
    onMoveDelta: (String, Int) -> Unit,
    onReorder: (Int, Int) -> Unit,
    onToggleVisibility: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = MaterialTheme.colorScheme.primary
    val onAccent = MaterialTheme.colorScheme.onPrimary
    val density = LocalDensity.current
    val rowStepPx = with(density) { 64.dp.toPx() }

    var draggingId by remember { mutableStateOf<String?>(null) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val latestItems by rememberUpdatedState(items)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items.forEachIndexed { idx, modId ->
            val visible = modId !in hiddenIds
            val isDragging = draggingId == modId
            val label = labelFor(modId)

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SurfaceElevated,
                shadowElevation = if (isDragging) 8.dp else 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .zIndex(if (isDragging) 2f else 0f)
                    .graphicsLayer {
                        if (isDragging) {
                            translationY = dragOffsetY
                            scaleX = 1.02f
                            scaleY = 1.02f
                        }
                    }
                    .border(
                        width = if (isDragging) 1.5.dp else 1.dp,
                        color = if (isDragging) accent else BorderSubtle,
                        shape = RoundedCornerShape(14.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Tactile drag handle (48dp touch target)
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .pointerInput(modId) {
                                detectDragGestures(
                                    onDragStart = {
                                        draggingId = modId
                                        dragOffsetY = 0f
                                    },
                                    onDragEnd = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    },
                                    onDragCancel = {
                                        draggingId = null
                                        dragOffsetY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragOffsetY += dragAmount.y
                                        val curIdx = latestItems.indexOf(modId)
                                        if (curIdx >= 0) {
                                            if (dragOffsetY > rowStepPx * 0.72f && curIdx < latestItems.lastIndex) {
                                                onReorder(curIdx, curIdx + 1)
                                                dragOffsetY -= rowStepPx
                                            } else if (dragOffsetY < -rowStepPx * 0.72f && curIdx > 0) {
                                                onReorder(curIdx, curIdx - 1)
                                                dragOffsetY += rowStepPx
                                            }
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DragHandle,
                            contentDescription = tr("Drag to reorder", "Arrastrar para reordenar"),
                            tint = if (isDragging) accent else TextMuted,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (visible) TextPrimary else TextMuted,
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = { onMoveDelta(modId, -1) },
                        enabled = idx > 0,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Filled.ArrowUpward,
                            contentDescription = tr("Move up", "Subir"),
                            tint = if (idx > 0) TextPrimary else TextMuted.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    IconButton(
                        onClick = { onMoveDelta(modId, 1) },
                        enabled = idx < items.lastIndex,
                        modifier = Modifier.size(34.dp)
                    ) {
                        Icon(
                            Icons.Filled.ArrowDownward,
                            contentDescription = tr("Move down", "Bajar"),
                            tint = if (idx < items.lastIndex) TextPrimary else TextMuted.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Switch(
                        checked = visible,
                        onCheckedChange = { onToggleVisibility(modId) },
                        colors = SwitchDefaults.colors(checkedThumbColor = onAccent, checkedTrackColor = accent)
                    )
                }
            }
        }
    }
}
