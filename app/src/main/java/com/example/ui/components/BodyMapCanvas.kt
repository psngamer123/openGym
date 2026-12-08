package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.IceBlue

enum class MuscleHeatState {
    NONE,
    UPCOMING,    // Planned in session, not worked yet (olive green — "Aún por venir")
    SECONDARY,   // Secondary / synergist muscle
    PRIMARY,     // Active / primary worked muscle (bright lime — "Ya trabajado")
    RECOVERING,  // Fatigued (<72h)
    DETRAINED    // Needs attention (>10d)
}

/**
 * High-detail anatomical Front + Back muscle vector diagram modeled after openGym's
 * interactive muscle map. Draws sculpted anatomical muscle bellies with crisp dark
 * outline separations, realistic hands/knees/feet, and supports mini-thumbnail mode,
 * full-size interactive mode, and live session progress coloring (Worked vs Upcoming).
 */
@Composable
fun BodyMapCanvas(
    muscleStates: Map<String, MuscleHeatState>,
    modifier: Modifier = Modifier,
    onBodyPartTap: ((String) -> Unit)? = null
) {
    val accent = MaterialTheme.colorScheme.primary
    val upcomingColor = Color(0xFF556B34)
    val neutralMuscle = Color(0xFF42474F)
    val neutralJoint = Color(0xFF343940)
    val headFill = Color(0xFF5B616A)
    val outlineColor = Color(0xFF0E1116)

    fun colorFor(vararg keys: String): Color {
        var best = MuscleHeatState.NONE
        for (k in keys) {
            val state = muscleStates[k.lowercase()] ?: MuscleHeatState.NONE
            if (state == MuscleHeatState.PRIMARY) return accent
            if (state == MuscleHeatState.RECOVERING && best != MuscleHeatState.PRIMARY) best = state
            if (state == MuscleHeatState.UPCOMING && best !in setOf(MuscleHeatState.PRIMARY, MuscleHeatState.RECOVERING)) best = state
            if (state == MuscleHeatState.DETRAINED && best !in setOf(MuscleHeatState.PRIMARY, MuscleHeatState.RECOVERING, MuscleHeatState.UPCOMING)) best = state
            if (state == MuscleHeatState.SECONDARY && best == MuscleHeatState.NONE) best = state
        }
        return when (best) {
            MuscleHeatState.PRIMARY -> accent
            MuscleHeatState.UPCOMING -> upcomingColor
            MuscleHeatState.RECOVERING -> AmberAccent
            MuscleHeatState.DETRAINED -> IceBlue.copy(alpha = 0.72f)
            MuscleHeatState.SECONDARY -> upcomingColor.copy(alpha = 0.82f)
            MuscleHeatState.NONE -> neutralMuscle
        }
    }

    val tapModifier = if (onBodyPartTap != null) {
        Modifier.pointerInput(onBodyPartTap) {
            detectTapGestures { offset ->
                val w = size.width.toFloat()
                val h = size.height.toFloat()
                val isFront = offset.x < w * 0.5f
                val localX = if (isFront) offset.x / (w * 0.5f) else (offset.x - w * 0.5f) / (w * 0.5f)
                val y = offset.y / h
                val tapped = when {
                    y < 0.16f -> "neck"
                    y < 0.28f && (localX < 0.30f || localX > 0.70f) -> "shoulders"
                    y < 0.31f -> if (isFront) "chest" else "back"
                    y < 0.46f && (localX < 0.26f || localX > 0.74f) -> "upper arms"
                    y < 0.49f -> if (isFront) "waist" else "back"
                    y < 0.60f && (localX < 0.24f || localX > 0.76f) -> "lower arms"
                    y < 0.76f -> "upper legs"
                    else -> "lower legs"
                }
                onBodyPartTap(tapped)
            }
        }
    } else {
        Modifier
    }

    Canvas(modifier = modifier.then(tapModifier)) {
        val w = size.width
        val h = size.height
        val figW = w * 0.47f
        val gap = w * 0.06f
        val strokeW = (figW * 0.011f).coerceIn(0.6f, 2.2f)
        val strokeStyle = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)

        fun DrawScope.drawPoly(
            cx: Float,
            pts: List<Pair<Float, Float>>,
            fill: Color,
            mirror: Boolean = false
        ) {
            val path = Path()
            pts.forEachIndexed { idx, (nx, ny) ->
                val px = cx + (if (mirror) -nx else nx) * figW
                val py = ny * h
                if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(path, color = fill)
            drawPath(path, color = outlineColor, style = strokeStyle)
        }

        fun DrawScope.drawSymPoly(cx: Float, pts: List<Pair<Float, Float>>, fill: Color) {
            drawPoly(cx, pts, fill, mirror = false)
            drawPoly(cx, pts, fill, mirror = true)
        }

        fun DrawScope.drawCenterPoly(cx: Float, pts: List<Pair<Float, Float>>, fill: Color) {
            val full = buildList {
                addAll(pts)
                for (i in pts.lastIndex downTo 0) {
                    val (nx, ny) = pts[i]
                    if (nx != 0f) add(-nx to ny)
                }
            }
            drawPoly(cx, full, fill, mirror = false)
        }

        fun DrawScope.drawHeadAndNeck(cx: Float, isFront: Boolean) {
            // Neck base / sternocleidomastoid
            val neckCol = colorFor("neck", "levator scapulae")
            drawCenterPoly(
                cx,
                listOf(0f to 0.125f, 0.055f to 0.13f, 0.068f to 0.175f, 0f to 0.188f),
                if (neckCol == neutralMuscle) neutralJoint else neckCol
            )
            // Sculpted Head silhouette
            drawCenterPoly(
                cx,
                listOf(
                    0f to 0.025f,
                    0.055f to 0.030f,
                    0.082f to 0.058f,
                    0.080f to 0.095f,
                    0.062f to 0.125f,
                    0.034f to 0.143f,
                    0f to 0.148f
                ),
                headFill
            )
            if (isFront) {
                // Subtle neck V-tendon lines
                drawLine(
                    color = outlineColor,
                    start = Offset(cx - 0.042f * figW, 0.148f * h),
                    end = Offset(cx, 0.184f * h),
                    strokeWidth = strokeW * 0.85f
                )
                drawLine(
                    color = outlineColor,
                    start = Offset(cx + 0.042f * figW, 0.148f * h),
                    end = Offset(cx, 0.184f * h),
                    strokeWidth = strokeW * 0.85f
                )
            }
        }

        fun DrawScope.drawHandsAndFeet(cx: Float) {
            // Splayed hands
            drawSymPoly(
                cx,
                listOf(
                    0.355f to 0.505f,
                    0.415f to 0.505f,
                    0.458f to 0.545f,
                    0.445f to 0.558f,
                    0.415f to 0.538f,
                    0.425f to 0.585f,
                    0.405f to 0.592f,
                    0.388f to 0.562f,
                    0.380f to 0.596f,
                    0.362f to 0.592f,
                    0.355f to 0.552f,
                    0.335f to 0.578f,
                    0.322f to 0.568f,
                    0.340f to 0.525f
                ),
                headFill
            )
            // Feet
            drawSymPoly(
                cx,
                listOf(
                    0.075f to 0.930f,
                    0.135f to 0.928f,
                    0.162f to 0.962f,
                    0.150f to 0.976f,
                    0.070f to 0.974f,
                    0.062f to 0.952f
                ),
                headFill
            )
        }

        fun DrawScope.drawFrontFigure(originX: Float) {
            val cx = originX + figW * 0.5f

            // Upper trapezius slope visible from front
            val trapCol = colorFor("traps", "upper back", "neck")
            drawSymPoly(
                cx,
                listOf(
                    0.056f to 0.152f,
                    0.165f to 0.184f,
                    0.150f to 0.205f,
                    0.062f to 0.188f
                ),
                trapCol
            )

            drawHeadAndNeck(cx, isFront = true)

            // Anterior & lateral deltoids
            val deltCol = colorFor("shoulders", "delts", "front delts", "side delts")
            drawSymPoly(
                cx,
                listOf(
                    0.152f to 0.185f,
                    0.232f to 0.194f,
                    0.278f to 0.232f,
                    0.270f to 0.295f,
                    0.215f to 0.304f,
                    0.175f to 0.264f
                ),
                deltCol
            )

            // Sculpted Pectorals (Left & Right fan shape)
            val pecCol = colorFor("chest", "pectorals")
            drawSymPoly(
                cx,
                listOf(
                    0.008f to 0.192f,
                    0.148f to 0.190f,
                    0.188f to 0.245f,
                    0.168f to 0.305f,
                    0.078f to 0.312f,
                    0.008f to 0.292f
                ),
                pecCol
            )

            // Serratus anterior / side ribs
            val serrCol = colorFor("serratus anterior", "obliques", "waist", "chest")
            drawSymPoly(
                cx,
                listOf(
                    0.168f to 0.298f,
                    0.198f to 0.302f,
                    0.176f to 0.372f,
                    0.146f to 0.360f
                ),
                serrCol
            )

            // External obliques
            val obliqCol = colorFor("obliques", "waist", "abs")
            drawSymPoly(
                cx,
                listOf(
                    0.100f to 0.315f,
                    0.152f to 0.315f,
                    0.166f to 0.380f,
                    0.162f to 0.455f,
                    0.105f to 0.488f,
                    0.088f to 0.415f
                ),
                obliqCol
            )

            // 6-Pack Rectus Abdominis (3 pairs + lower V)
            val absCol = colorFor("abs", "abdominals", "waist", "core")
            val abTiers = listOf(
                0.310f to 0.355f,
                0.358f to 0.402f,
                0.405f to 0.448f,
                0.451f to 0.505f
            )
            abTiers.forEachIndexed { idx, (yTop, yBot) ->
                val outerTop = if (idx == 3) 0.084f else 0.090f
                val outerBot = if (idx == 3) 0.048f else 0.086f
                drawSymPoly(
                    cx,
                    listOf(
                        0.007f to yTop,
                        outerTop to (yTop + 0.004f),
                        outerBot to (yBot - 0.004f),
                        0.007f to yBot
                    ),
                    absCol
                )
            }

            // Biceps (inner belly + outer brachialis)
            val biCol = colorFor("biceps", "upper arms")
            drawSymPoly(
                cx,
                listOf(
                    0.200f to 0.296f,
                    0.268f to 0.294f,
                    0.312f to 0.382f,
                    0.278f to 0.404f,
                    0.228f to 0.392f
                ),
                biCol
            )

            // Forearms
            val faCol = colorFor("forearms", "lower arms")
            drawSymPoly(
                cx,
                listOf(
                    0.252f to 0.398f,
                    0.318f to 0.386f,
                    0.382f to 0.450f,
                    0.412f to 0.505f,
                    0.355f to 0.508f,
                    0.312f to 0.460f
                ),
                faCol
            )

            // Pelvic / Hip flexor transition
            val hipCol = colorFor("hip flexors", "glutes", "abductors", "upper legs")
            drawSymPoly(
                cx,
                listOf(
                    0.008f to 0.505f,
                    0.105f to 0.486f,
                    0.172f to 0.462f,
                    0.195f to 0.530f,
                    0.130f to 0.545f,
                    0.015f to 0.538f
                ),
                if (hipCol == neutralMuscle) neutralJoint else hipCol
            )

            // Quadriceps (3 distinct anatomical bellies per leg!)
            val quadCol = colorFor("quads", "quadriceps", "upper legs")
            val addCol = colorFor("adductors", "quads", "upper legs")
            // Vastus lateralis (outer sweep)
            drawSymPoly(
                cx,
                listOf(
                    0.155f to 0.510f,
                    0.205f to 0.535f,
                    0.222f to 0.625f,
                    0.196f to 0.712f,
                    0.148f to 0.715f,
                    0.145f to 0.610f
                ),
                quadCol
            )
            // Rectus femoris (central thigh)
            drawSymPoly(
                cx,
                listOf(
                    0.095f to 0.525f,
                    0.155f to 0.515f,
                    0.152f to 0.710f,
                    0.105f to 0.718f,
                    0.088f to 0.620f
                ),
                quadCol
            )
            // Adductors & vastus medialis teardrop (inner thigh)
            drawSymPoly(
                cx,
                listOf(
                    0.020f to 0.538f,
                    0.095f to 0.528f,
                    0.105f to 0.718f,
                    0.068f to 0.712f,
                    0.045f to 0.630f
                ),
                addCol
            )

            // Kneecap / Patella
            drawSymPoly(
                cx,
                listOf(
                    0.075f to 0.718f,
                    0.158f to 0.716f,
                    0.152f to 0.764f,
                    0.082f to 0.764f
                ),
                neutralJoint
            )

            // Calves / Tibialis anterior (Front lower legs)
            val calfCol = colorFor("calves", "lower legs", "shins")
            drawSymPoly(
                cx,
                listOf(
                    0.082f to 0.765f,
                    0.152f to 0.765f,
                    0.178f to 0.835f,
                    0.140f to 0.930f,
                    0.078f to 0.930f,
                    0.068f to 0.842f
                ),
                calfCol
            )

            drawHandsAndFeet(cx)
        }

        fun DrawScope.drawBackFigure(originX: Float) {
            val cx = originX + figW * 0.5f

            drawHeadAndNeck(cx, isFront = false)

            // Diamond Trapezius (Upper + Mid + Lower)
            val trapCol = colorFor("traps", "trapezius", "upper back", "back")
            drawCenterPoly(
                cx,
                listOf(
                    0f to 0.148f,
                    0.062f to 0.152f,
                    0.165f to 0.188f,
                    0.112f to 0.258f,
                    0.056f to 0.340f,
                    0f to 0.365f
                ),
                trapCol
            )

            // Rear Deltoids
            val rearDeltCol = colorFor("rear delts", "shoulders", "delts", "side delts")
            drawSymPoly(
                cx,
                listOf(
                    0.155f to 0.186f,
                    0.236f to 0.194f,
                    0.280f to 0.238f,
                    0.268f to 0.294f,
                    0.206f to 0.298f,
                    0.165f to 0.254f
                ),
                rearDeltCol
            )

            // Infraspinatus / Rhomboids / Upper Back
            val upperBackCol = colorFor("upper back", "rhomboids", "back", "rear delts")
            drawSymPoly(
                cx,
                listOf(
                    0.112f to 0.258f,
                    0.168f to 0.246f,
                    0.205f to 0.296f,
                    0.175f to 0.328f,
                    0.072f to 0.312f
                ),
                upperBackCol
            )

            // Sweeping Latissimus Dorsi (Lats wings)
            val latCol = colorFor("lats", "back", "upper back")
            drawSymPoly(
                cx,
                listOf(
                    0.056f to 0.318f,
                    0.192f to 0.304f,
                    0.188f to 0.382f,
                    0.148f to 0.445f,
                    0.052f to 0.432f
                ),
                latCol
            )

            // Lower Back / Erector Spinae / Spine
            val spineCol = colorFor("spine", "lower back", "back")
            drawCenterPoly(
                cx,
                listOf(
                    0f to 0.365f,
                    0.055f to 0.360f,
                    0.072f to 0.445f,
                    0.052f to 0.488f,
                    0f to 0.495f
                ),
                spineCol
            )

            // Triceps (Lateral + Long head)
            val triCol = colorFor("triceps", "upper arms")
            drawSymPoly(
                cx,
                listOf(
                    0.205f to 0.295f,
                    0.270f to 0.292f,
                    0.315f to 0.382f,
                    0.276f to 0.404f,
                    0.230f to 0.388f
                ),
                triCol
            )

            // Forearms (Posterior extensors)
            val faCol = colorFor("forearms", "lower arms")
            drawSymPoly(
                cx,
                listOf(
                    0.252f to 0.398f,
                    0.318f to 0.386f,
                    0.382f to 0.450f,
                    0.412f to 0.505f,
                    0.355f to 0.508f,
                    0.312f to 0.460f
                ),
                faCol
            )

            // Glutes (Gluteus maximus & medius)
            val gluteCol = colorFor("glutes", "abductors", "upper legs")
            drawSymPoly(
                cx,
                listOf(
                    0.008f to 0.478f,
                    0.128f to 0.452f,
                    0.192f to 0.492f,
                    0.196f to 0.576f,
                    0.122f to 0.598f,
                    0.010f to 0.575f
                ),
                gluteCol
            )

            // Hamstrings (Outer Biceps Femoris + Inner Semitendinosus)
            val hamCol = colorFor("hamstrings", "upper legs")
            // Outer hamstring
            drawSymPoly(
                cx,
                listOf(
                    0.118f to 0.588f,
                    0.195f to 0.576f,
                    0.202f to 0.665f,
                    0.165f to 0.742f,
                    0.115f to 0.740f
                ),
                hamCol
            )
            // Inner hamstring
            drawSymPoly(
                cx,
                listOf(
                    0.028f to 0.578f,
                    0.118f to 0.588f,
                    0.115f to 0.740f,
                    0.068f to 0.736f,
                    0.042f to 0.655f
                ),
                hamCol
            )

            // Gastrocnemius (Twin-head Calves) + Soleus
            val calfCol = colorFor("calves", "lower legs")
            // Lateral calf head
            drawSymPoly(
                cx,
                listOf(
                    0.118f to 0.746f,
                    0.166f to 0.746f,
                    0.184f to 0.822f,
                    0.145f to 0.892f,
                    0.115f to 0.875f
                ),
                calfCol
            )
            // Medial calf head
            drawSymPoly(
                cx,
                listOf(
                    0.070f to 0.746f,
                    0.118f to 0.746f,
                    0.115f to 0.875f,
                    0.085f to 0.888f,
                    0.062f to 0.818f
                ),
                calfCol
            )
            // Achilles / lower ankle
            drawSymPoly(
                cx,
                listOf(
                    0.085f to 0.878f,
                    0.145f to 0.878f,
                    0.135f to 0.930f,
                    0.078f to 0.930f
                ),
                neutralJoint
            )

            drawHandsAndFeet(cx)
        }

        drawFrontFigure(0f)
        drawBackFigure(figW + gap)
    }
}

fun buildMuscleStatesForExercises(
    targets: List<String>,
    bodyParts: List<String>,
    secondaryMuscles: List<String> = emptyList()
): Map<String, MuscleHeatState> {
    val map = mutableMapOf<String, MuscleHeatState>()
    for (s in secondaryMuscles) {
        if (s.isNotBlank()) map[s.lowercase()] = MuscleHeatState.SECONDARY
    }
    for (t in targets) {
        if (t.isNotBlank()) map[t.lowercase()] = MuscleHeatState.PRIMARY
    }
    for (bp in bodyParts) {
        if (bp.isNotBlank() && bp.lowercase() !in map) {
            map[bp.lowercase()] = MuscleHeatState.PRIMARY
        }
    }
    return map
}
