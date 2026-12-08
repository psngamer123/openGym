package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.IceBlue
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val ExtraBodyLight = Color(0xFFB8C2D1)
private val ExtraEquipMetal = Color(0xFF334155)
private val ExtraEquipPad = Color(0xFF1E293B)

private fun DrawScope.exLimb(color: Color, start: Offset, end: Offset, width: Float, s: Float) {
    drawLine(Color(0xFF0A0D13), start, end, strokeWidth = (width + 2.6f) * s, cap = StrokeCap.Round)
    drawLine(color, start, end, strokeWidth = width * s, cap = StrokeCap.Round)
    drawCircle(color.copy(alpha = 0.9f), radius = (width * 0.45f) * s, center = start)
}

private fun DrawScope.exHead(center: Offset, s: Float, female: Boolean) {
    drawCircle(Color(0xFF0A0D13), radius = 11f * s, center = center)
    drawCircle(ExtraBodyLight, radius = 9.2f * s, center = center)
    if (female) {
        // Sleek athletic ponytail indicator
        drawCircle(ExtraBodyLight.copy(alpha = 0.85f), radius = 4.2f * s, center = Offset(center.x - 9.5f * s, center.y - 2f * s))
    }
}

private fun DrawScope.exHalo(center: Offset, accent: Color, phase: Float, s: Float) {
    drawCircle(accent.copy(alpha = 0.14f + 0.20f * phase), radius = (15f + phase * 6f) * s, center = center)
}

internal fun DrawScope.drawExtraMotionPattern(
    pattern: DemoMotionPattern,
    w: Float,
    h: Float,
    floorY: Float,
    phase: Float,
    accent: Color,
    s: Float,
    female: Boolean
) {
    val torsoW = if (female) 9.8f else 11.4f
    when (pattern) {
        DemoMotionPattern.CHILD_POSE -> {
            val ankle = Offset(w * 0.28f, floorY - 3f * s)
            val knee = Offset(w * 0.44f, floorY - 3f * s)
            val hip = Offset(w * 0.34f, floorY - h * 0.15f + phase * 4f * s)
            val shoulder = Offset(w * 0.56f, floorY - h * 0.12f + phase * 3f * s)
            val hand = Offset(w * 0.74f + phase * 8f * s, floorY - 3f * s)
            exHalo(Offset((hip.x + shoulder.x) * 0.5f, hip.y), accent, phase, s)
            exLimb(ExtraBodyLight, ankle, knee, 8.5f, s)
            exLimb(ExtraBodyLight, knee, hip, 9f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x + 8f * s, shoulder.y + 4f * s), s, female)
            exLimb(accent, shoulder, hand, 7.5f, s)
        }
        DemoMotionPattern.CAT_COW -> {
            val knee = Offset(w * 0.34f, floorY - 3f * s)
            val hand = Offset(w * 0.66f, floorY - 3f * s)
            val hip = Offset(w * 0.36f, floorY - h * 0.26f)
            val shoulder = Offset(w * 0.64f, floorY - h * 0.26f)
            val arch = (phase - 0.5f) * 2f * (h * 0.12f)
            val midBack = Offset(w * 0.50f, floorY - h * 0.26f - arch)
            exHalo(midBack, accent, phase, s)
            exLimb(ExtraBodyLight, knee, hip, 9f, s)
            exLimb(ExtraBodyLight, hand, shoulder, 8f, s)
            val spine = Path().apply {
                moveTo(hip.x, hip.y)
                quadraticBezierTo(midBack.x, midBack.y, shoulder.x, shoulder.y)
            }
            drawPath(spine, color = accent, style = Stroke(width = torsoW * s, cap = StrokeCap.Round))
            exHead(Offset(shoulder.x + 13f * s, shoulder.y - 4f * s + arch * 0.4f), s, female)
        }
        DemoMotionPattern.DOWNWARD_DOG -> {
            val foot = Offset(w * 0.26f, floorY - 2f * s)
            val hand = Offset(w * 0.72f, floorY - 2f * s)
            val hip = Offset(w * 0.48f, floorY - h * 0.48f - phase * (h * 0.05f))
            val shoulder = Offset(w * 0.60f, floorY - h * 0.24f)
            exHalo(hip, accent, phase, s)
            exLimb(accent, foot, hip, 9.5f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exLimb(ExtraBodyLight, shoulder, hand, 8f, s)
            exHead(Offset(shoulder.x - 5f * s, shoulder.y + 8f * s), s, female)
        }
        DemoMotionPattern.COBRA_STRETCH -> {
            val foot = Offset(w * 0.22f, floorY - 3f * s)
            val hip = Offset(w * 0.44f, floorY - 4f * s)
            val lift = phase * (h * 0.26f)
            val shoulder = Offset(w * 0.62f, floorY - h * 0.10f - lift)
            val hand = Offset(w * 0.64f, floorY - 3f * s)
            exHalo(Offset(w * 0.54f, floorY - h * 0.12f), accent, phase, s)
            exLimb(ExtraBodyLight, foot, hip, 9f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exLimb(ExtraBodyLight, shoulder, hand, 8f, s)
            exHead(Offset(shoulder.x + 10f * s, shoulder.y - 10f * s), s, female)
        }
        DemoMotionPattern.HAMSTRING_STRETCH -> {
            val hip = Offset(w * 0.36f, floorY - 5f * s)
            val foot = Offset(w * 0.72f, floorY - 5f * s)
            val lean = phase * 0.85
            val torsoLen = w * 0.22f
            val shoulder = Offset(hip.x + (sin(lean) * torsoLen).toFloat(), hip.y - (cos(lean) * torsoLen).toFloat())
            val hand = Offset(shoulder.x + (sin(lean) * w * 0.14f).toFloat(), shoulder.y + 8f * s)
            exHalo(Offset(w * 0.54f, floorY - 8f * s), accent, phase, s)
            exLimb(accent, hip, foot, 9.5f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exLimb(accent, shoulder, hand, 7.5f, s)
            exHead(Offset(shoulder.x + 4f * s, shoulder.y - 12f * s), s, female)
        }
        DemoMotionPattern.HIP_FLEXOR_STRETCH -> {
            val shift = phase * (w * 0.08f)
            val backFoot = Offset(w * 0.26f, floorY - 3f * s)
            val backKnee = Offset(w * 0.38f, floorY - 3f * s)
            val hip = Offset(w * 0.44f + shift, floorY - h * 0.24f)
            val frontKnee = Offset(w * 0.62f + shift * 0.6f, floorY - h * 0.22f)
            val frontFoot = Offset(w * 0.64f, floorY - 2f * s)
            val shoulder = Offset(hip.x - 2f * s, hip.y - h * 0.24f)
            exHalo(hip, accent, phase, s)
            exLimb(ExtraBodyLight, backFoot, backKnee, 8.5f, s)
            exLimb(accent, backKnee, hip, 9.5f, s)
            exLimb(ExtraBodyLight, hip, frontKnee, 9.5f, s)
            exLimb(ExtraBodyLight, frontKnee, frontFoot, 9f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x, shoulder.y - 13f * s), s, female)
        }
        DemoMotionPattern.SHOULDER_DISLOCATE -> {
            val cx = w * 0.5f
            val hipY = floorY - h * 0.34f
            val shoulderY = hipY - h * 0.24f
            val arcAngle = -0.9 + phase * 2.5
            val dx = (cos(arcAngle) * 28.0 * s).toFloat()
            val dy = (sin(arcAngle) * 28.0 * s).toFloat()
            exHalo(Offset(cx, shoulderY), accent, phase, s)
            exLimb(ExtraBodyLight, Offset(cx - 8f * s, floorY), Offset(cx, hipY), 9f, s)
            exLimb(ExtraBodyLight, Offset(cx + 8f * s, floorY), Offset(cx, hipY), 9f, s)
            exLimb(ExtraBodyLight, Offset(cx, hipY), Offset(cx, shoulderY), torsoW, s)
            exHead(Offset(cx, shoulderY - 13f * s), s, female)
            val lh = Offset(cx - 24f * s, shoulderY - dy)
            val rh = Offset(cx + 24f * s, shoulderY - dy)
            exLimb(accent, Offset(cx - 10f * s, shoulderY), lh, 7.5f, s)
            exLimb(accent, Offset(cx + 10f * s, shoulderY), rh, 7.5f, s)
            drawLine(AmberAccent, Offset(lh.x - 10f * s, lh.y), Offset(rh.x + 10f * s, rh.y), strokeWidth = 4f * s, cap = StrokeCap.Round)
        }
        DemoMotionPattern.FOAM_ROLL -> {
            val rollX = w * 0.44f + phase * (w * 0.12f)
            drawCircle(IceBlue, radius = 9f * s, center = Offset(rollX, floorY - 9f * s))
            val hip = Offset(rollX, floorY - 22f * s)
            val shoulder = Offset(rollX - w * 0.18f, floorY - h * 0.24f)
            val foot = Offset(rollX + w * 0.18f, floorY - 2f * s)
            exHalo(hip, accent, phase, s)
            exLimb(accent, shoulder, hip, torsoW, s)
            exLimb(ExtraBodyLight, hip, foot, 9f, s)
            exHead(Offset(shoulder.x - 10f * s, shoulder.y - 7f * s), s, female)
        }
        DemoMotionPattern.LANDMINE_PRESS -> {
            val pivot = Offset(w * 0.24f, floorY - 4f * s)
            drawCircle(ExtraEquipMetal, radius = 6f * s, center = pivot)
            val cx = w * 0.56f
            val hip = Offset(cx, floorY - h * 0.34f)
            val shoulder = Offset(cx, hip.y - h * 0.24f)
            val hand = Offset(cx - 14f * s - phase * 18f * s, shoulder.y - phase * (h * 0.24f))
            exHalo(shoulder, accent, phase, s)
            drawLine(AmberAccent, pivot, hand, strokeWidth = 5f * s, cap = StrokeCap.Round)
            drawCircle(AmberAccent, radius = 7.5f * s, center = hand)
            exLimb(ExtraBodyLight, Offset(cx - 8f * s, floorY), hip, 9f, s)
            exLimb(ExtraBodyLight, Offset(cx + 10f * s, floorY), hip, 9f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(cx, shoulder.y - 13f * s), s, female)
            exLimb(accent, shoulder, hand, 8f, s)
        }
        DemoMotionPattern.TURKISH_GETUP -> {
            val rise = phase * (h * 0.32f)
            val hip = Offset(w * 0.46f, floorY - 8f * s - rise * 0.7f)
            val shoulder = Offset(w * 0.40f + phase * 8f * s, floorY - 12f * s - rise - h * 0.16f)
            val kb = Offset(shoulder.x, shoulder.y - h * 0.22f)
            exHalo(shoulder, accent, phase, s)
            exLimb(ExtraBodyLight, Offset(w * 0.62f, floorY), hip, 9f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x - 6f * s, shoulder.y - 12f * s), s, female)
            exLimb(accent, shoulder, kb, 8f, s)
            drawCircle(AmberAccent, radius = 8f * s, center = kb)
        }
        DemoMotionPattern.CLEAN_AND_PRESS -> {
            val cx = w * 0.5f
            val squat = sin(phase * PI).toFloat() * (h * 0.10f)
            val hip = Offset(cx, floorY - h * 0.34f + squat)
            val shoulder = Offset(cx, hip.y - h * 0.24f)
            val barY = floorY - h * 0.18f - phase * (h * 0.62f)
            exHalo(Offset(cx, shoulder.y), accent, phase, s)
            exLimb(accent, Offset(cx - 10f * s, floorY), hip, 9.5f, s)
            exLimb(accent, Offset(cx + 10f * s, floorY), hip, 9.5f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(cx, shoulder.y - 13f * s), s, female)
            exLimb(accent, Offset(cx - 12f * s, shoulder.y), Offset(cx - 18f * s, barY), 7.5f, s)
            exLimb(accent, Offset(cx + 12f * s, shoulder.y), Offset(cx + 18f * s, barY), 7.5f, s)
            drawLine(AmberAccent, Offset(cx - 32f * s, barY), Offset(cx + 32f * s, barY), strokeWidth = 5.5f * s, cap = StrokeCap.Round)
        }
        DemoMotionPattern.FARMER_CARRY -> {
            val cx = w * 0.44f + phase * (w * 0.12f)
            val stride = sin(phase * 2.0 * PI).toFloat() * 14f * s
            val hip = Offset(cx, floorY - h * 0.34f)
            val shoulder = Offset(cx, hip.y - h * 0.24f)
            exHalo(Offset(cx, hip.y), accent, phase, s)
            exLimb(ExtraBodyLight, Offset(cx + stride, floorY), hip, 9f, s)
            exLimb(ExtraBodyLight, Offset(cx - stride, floorY), hip, 8.5f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exHead(Offset(cx, shoulder.y - 13f * s), s, female)
            val hand = Offset(cx + 4f * s, hip.y + 8f * s)
            exLimb(accent, shoulder, hand, 8f, s)
            drawRect(AmberAccent, Offset(hand.x - 10f * s, hand.y - 4f * s), Size(20f * s, 9f * s))
        }
        DemoMotionPattern.BATTLE_ROPES -> {
            val cx = w * 0.34f
            val hip = Offset(cx - 4f * s, floorY - h * 0.28f)
            val shoulder = Offset(cx + 4f * s, hip.y - h * 0.22f)
            val hand = Offset(cx + 18f * s, shoulder.y + h * 0.14f - phase * 18f * s)
            val ropePath = Path().apply {
                moveTo(hand.x, hand.y)
                cubicTo(
                    w * 0.56f, hand.y - (phase - 0.5f) * 44f * s,
                    w * 0.70f, floorY - 12f * s + (phase - 0.5f) * 34f * s,
                    w * 0.86f, floorY - 4f * s
                )
            }
            drawPath(ropePath, color = AmberAccent, style = Stroke(width = 4.5f * s, cap = StrokeCap.Round))
            exHalo(shoulder, accent, phase, s)
            exLimb(ExtraBodyLight, Offset(cx - 6f * s, floorY), hip, 9f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x + 2f * s, shoulder.y - 13f * s), s, female)
            exLimb(accent, shoulder, hand, 8f, s)
        }
        DemoMotionPattern.PISTOL_SQUAT -> {
            val ankle = Offset(w * 0.44f, floorY)
            val knee = Offset(w * 0.46f + phase * 14f * s, floorY - h * 0.22f + phase * 10f * s)
            val hip = Offset(w * 0.42f - phase * 16f * s, floorY - h * 0.42f + phase * (h * 0.24f))
            val shoulder = Offset(hip.x + 10f * s + phase * 8f * s, hip.y - h * 0.22f)
            val freeFoot = Offset(hip.x + w * 0.24f, hip.y + 4f * s)
            exHalo(Offset((knee.x + hip.x) * 0.5f, (knee.y + hip.y) * 0.5f), accent, phase, s)
            exLimb(accent, ankle, knee, 9.5f, s)
            exLimb(accent, knee, hip, 10.5f, s)
            exLimb(ExtraBodyLight, hip, freeFoot, 8.5f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x + 2f * s, shoulder.y - 13f * s), s, female)
        }
        DemoMotionPattern.BOX_JUMP -> {
            val boxX = w * 0.58f
            val boxH = h * 0.26f
            drawRect(ExtraEquipPad, Offset(boxX, floorY - boxH), Size(w * 0.22f, boxH))
            val arc = sin(phase * PI).toFloat() * (h * 0.24f)
            val footX = w * 0.34f + phase * (w * 0.32f)
            val footY = floorY - phase * boxH - arc
            val hip = Offset(footX - 4f * s, footY - h * 0.24f)
            val shoulder = Offset(footX + 4f * s, hip.y - h * 0.20f)
            exHalo(hip, accent, phase, s)
            exLimb(accent, Offset(footX, footY), hip, 9.5f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x + 2f * s, shoulder.y - 13f * s), s, female)
        }
        DemoMotionPattern.SLED_PUSH -> {
            val push = phase * (w * 0.14f)
            val sledX = w * 0.58f + push
            drawRect(AmberAccent.copy(alpha = 0.85f), Offset(sledX, floorY - h * 0.26f), Size(w * 0.14f, h * 0.26f))
            val foot = Offset(w * 0.28f + push * 0.7f, floorY)
            val hip = Offset(w * 0.38f + push, floorY - h * 0.26f)
            val shoulder = Offset(w * 0.50f + push, floorY - h * 0.36f)
            exHalo(hip, accent, phase, s)
            exLimb(accent, foot, hip, 9.5f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x + 8f * s, shoulder.y - 11f * s), s, female)
            exLimb(ExtraBodyLight, shoulder, Offset(sledX, shoulder.y + 6f * s), 8f, s)
        }
        DemoMotionPattern.PEC_DECK -> {
            val cx = w * 0.5f
            val seatY = floorY - h * 0.18f
            drawRect(ExtraEquipPad, Offset(cx - 18f * s, seatY), Size(36f * s, 8f * s))
            val shoulderY = seatY - h * 0.26f
            val spread = (1f - phase) * (w * 0.18f) + 6f * s
            exHalo(Offset(cx, shoulderY + 6f * s), accent, phase, s)
            exLimb(ExtraBodyLight, Offset(cx, seatY), Offset(cx, shoulderY), torsoW, s)
            exHead(Offset(cx, shoulderY - 13f * s), s, female)
            val lp = Offset(cx - spread, shoulderY + 4f * s)
            val rp = Offset(cx + spread, shoulderY + 4f * s)
            exLimb(accent, Offset(cx - 10f * s, shoulderY + 4f * s), lp, 8f, s)
            exLimb(accent, Offset(cx + 10f * s, shoulderY + 4f * s), rp, 8f, s)
            drawLine(AmberAccent, Offset(lp.x, lp.y - 14f * s), Offset(lp.x, lp.y + 8f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
            drawLine(AmberAccent, Offset(rp.x, rp.y - 14f * s), Offset(rp.x, rp.y + 8f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
        }
        DemoMotionPattern.WOODCHOPPER -> {
            drawLine(ExtraEquipMetal, Offset(w * 0.80f, h * 0.10f), Offset(w * 0.80f, floorY), strokeWidth = 5f * s)
            val cx = w * 0.46f
            val hip = Offset(cx, floorY - h * 0.34f)
            val shoulder = Offset(cx, hip.y - h * 0.24f)
            val hand = Offset(w * 0.64f - phase * (w * 0.30f), h * 0.24f + phase * (h * 0.34f))
            exHalo(hip, accent, phase, s)
            drawLine(IceBlue.copy(alpha = 0.75f), Offset(w * 0.80f, h * 0.16f), hand, strokeWidth = 2.5f * s)
            exLimb(ExtraBodyLight, Offset(cx - 10f * s, floorY), hip, 9f, s)
            exLimb(ExtraBodyLight, Offset(cx + 10f * s, floorY), hip, 9f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exHead(Offset(cx, shoulder.y - 13f * s), s, female)
            exLimb(accent, shoulder, hand, 8f, s)
            drawCircle(AmberAccent, radius = 5.5f * s, center = hand)
        }
        DemoMotionPattern.MUAY_THAI_KICK -> {
            // Standing Muay Thai Teep / Roundhouse Kick with high guard
            val standFoot = Offset(w * 0.36f, floorY)
            val hip = Offset(w * 0.38f, floorY - h * 0.36f)
            val leanBack = phase * (w * 0.06f)
            val shoulder = Offset(hip.x - leanBack, hip.y - h * 0.25f)
            val kickFoot = Offset(
                w * 0.46f + phase * (w * 0.28f),
                floorY - h * 0.06f - phase * (h * 0.38f)
            )
            val kickKnee = Offset(
                (hip.x + kickFoot.x) * 0.5f + (1f - phase) * 8f * s,
                (hip.y + kickFoot.y) * 0.5f - (1f - phase) * 14f * s
            )
            exHalo(kickKnee, accent, phase, s)
            exLimb(ExtraBodyLight, standFoot, hip, 9.5f, s)
            exLimb(accent, hip, kickKnee, 9.5f, s)
            exLimb(accent, kickKnee, kickFoot, 8.5f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x, shoulder.y - 13f * s), s, female)
            // Guard arms + counter swing
            exLimb(ExtraBodyLight, shoulder, Offset(shoulder.x + 14f * s, shoulder.y - 4f * s), 7.5f, s)
            exLimb(ExtraBodyLight, shoulder, Offset(shoulder.x - 10f * s - phase * 10f * s, shoulder.y + 14f * s), 7.5f, s)
        }
        DemoMotionPattern.MUAY_THAI_KNEE -> {
            // Muay Thai Clinch Knee Strike
            val standFoot = Offset(w * 0.42f, floorY)
            val hip = Offset(w * 0.44f, floorY - h * 0.36f - phase * 4f * s)
            val shoulder = Offset(hip.x - phase * 6f * s, hip.y - h * 0.24f)
            val strikeKnee = Offset(w * 0.52f + phase * (w * 0.14f), hip.y + h * 0.16f - phase * (h * 0.24f))
            val strikeFoot = Offset(strikeKnee.x - 12f * s, strikeKnee.y + h * 0.16f)
            exHalo(strikeKnee, accent, phase, s)
            exLimb(ExtraBodyLight, standFoot, hip, 9.5f, s)
            exLimb(accent, hip, strikeKnee, 9.5f, s)
            exLimb(accent, strikeKnee, strikeFoot, 8f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x + 4f * s, shoulder.y - 13f * s), s, female)
            // Clinch pull down hands
            val handTarget = Offset(w * 0.62f, shoulder.y - 6f * s + phase * 14f * s)
            exLimb(ExtraBodyLight, shoulder, handTarget, 7.5f, s)
        }
        DemoMotionPattern.SHADOWBOXING -> {
            // Jab-Cross Muay Thai / Boxing combo
            val cx = w * 0.42f
            val hip = Offset(cx, floorY - h * 0.36f)
            val shoulder = Offset(cx + phase * 6f * s, hip.y - h * 0.24f)
            val punchX = shoulder.x + 16f * s + phase * (w * 0.24f)
            val guardHand = Offset(shoulder.x + 12f * s, shoulder.y - 6f * s)
            val punchHand = Offset(punchX, shoulder.y - 2f * s)
            exHalo(punchHand, accent, phase, s)
            exLimb(ExtraBodyLight, Offset(cx - 12f * s, floorY), hip, 9f, s)
            exLimb(ExtraBodyLight, Offset(cx + 14f * s, floorY), hip, 9f, s)
            exLimb(ExtraBodyLight, hip, shoulder, torsoW, s)
            exHead(Offset(shoulder.x + 2f * s, shoulder.y - 13f * s), s, female)
            exLimb(ExtraBodyLight, shoulder, guardHand, 7.5f, s)
            exLimb(accent, shoulder, punchHand, 8f, s)
            drawCircle(accent, radius = 5.5f * s, center = punchHand)
        }
        DemoMotionPattern.HANDSTAND_PUSHUP -> {
            // Wall Handstand Push-Up
            drawLine(ExtraEquipMetal, Offset(w * 0.62f, h * 0.08f), Offset(w * 0.62f, floorY), strokeWidth = 5f * s)
            val drop = phase * (h * 0.16f)
            val hands = Offset(w * 0.48f, floorY - 3f * s)
            val shoulder = Offset(w * 0.48f, floorY - h * 0.26f + drop)
            val hip = Offset(w * 0.54f, shoulder.y - h * 0.25f)
            val feet = Offset(w * 0.60f, hip.y - h * 0.24f)
            exHalo(shoulder, accent, phase, s)
            exLimb(accent, hands, shoulder, 8.5f, s)
            exLimb(accent, shoulder, hip, torsoW, s)
            exLimb(ExtraBodyLight, hip, feet, 9f, s)
            exHead(Offset(shoulder.x, shoulder.y + 12f * s), s, female)
        }
        DemoMotionPattern.L_SIT -> {
            // Parallettes L-Sit / Hollow Core Hold
            val cx = w * 0.44f
            drawLine(ExtraEquipMetal, Offset(cx - 16f * s, floorY - 8f * s), Offset(cx + 16f * s, floorY - 8f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
            val lift = phase * 6f * s
            val hand = Offset(cx, floorY - 10f * s)
            val shoulder = Offset(cx, floorY - h * 0.42f - lift)
            val hip = Offset(cx, floorY - h * 0.18f - lift)
            val feet = Offset(cx + w * 0.28f, hip.y - phase * 6f * s)
            exHalo(hip, accent, phase, s)
            exLimb(ExtraBodyLight, hand, shoulder, 8f, s)
            exLimb(accent, shoulder, hip, torsoW, s)
            exLimb(accent, hip, feet, 9f, s)
            exHead(Offset(shoulder.x, shoulder.y - 12f * s), s, female)
        }
        DemoMotionPattern.BIRD_DOG -> {
            // Pilates Bird Dog / Opposite Arm-Leg Extension
            val knee = Offset(w * 0.42f, floorY - 3f * s)
            val hand = Offset(w * 0.62f, floorY - 3f * s)
            val hip = Offset(w * 0.42f, floorY - h * 0.26f)
            val shoulder = Offset(w * 0.62f, floorY - h * 0.26f)
            val extLeg = Offset(hip.x - phase * (w * 0.22f), hip.y + (1f - phase) * (h * 0.22f))
            val extArm = Offset(shoulder.x + phase * (w * 0.18f), shoulder.y + (1f - phase) * (h * 0.22f))
            exHalo(Offset((hip.x + shoulder.x) * 0.5f, hip.y), accent, phase, s)
            exLimb(ExtraBodyLight, knee, hip, 9f, s)
            exLimb(ExtraBodyLight, hand, shoulder, 8f, s)
            exLimb(accent, hip, shoulder, torsoW, s)
            exLimb(accent, hip, extLeg, 9f, s)
            exLimb(accent, shoulder, extArm, 7.5f, s)
            exHead(Offset(shoulder.x + 12f * s, shoulder.y - 6f * s), s, female)
        }
        DemoMotionPattern.CLAMSHELL -> {
            // Side-lying Pilates Clamshell / Glute Medius Opener
            val hip = Offset(w * 0.44f, floorY - 12f * s)
            val shoulder = Offset(w * 0.24f, floorY - 14f * s)
            val foot = Offset(w * 0.68f, floorY - 6f * s)
            val lowerKnee = Offset(w * 0.58f, floorY - 6f * s)
            val upperKnee = Offset(w * 0.57f, floorY - 10f * s - phase * (h * 0.20f))
            exHalo(hip, accent, phase, s)
            exLimb(ExtraBodyLight, shoulder, hip, torsoW, s)
            exHead(Offset(shoulder.x - 10f * s, shoulder.y - 4f * s), s, female)
            exLimb(ExtraBodyLight, hip, lowerKnee, 9f, s)
            exLimb(ExtraBodyLight, lowerKnee, foot, 8f, s)
            exLimb(accent, hip, upperKnee, 9.5f, s)
            exLimb(accent, upperKnee, foot, 8f, s)
        }
        else -> Unit
    }
}
