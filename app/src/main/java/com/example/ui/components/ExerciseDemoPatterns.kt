package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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

enum class DemoMotionPattern {
    // Chest & Push
    WALL_PUSHUP,
    KNEE_PUSHUP,
    INCLINE_PUSHUP,
    PUSHUP,
    DECLINE_PUSHUP,
    BENCH_PRESS,
    INCLINE_BENCH_PRESS,
    CHEST_FLY,
    CABLE_CROSSOVER,
    // Back & Pull
    PULLUP,
    LAT_PULLDOWN,
    ROW,
    SEATED_CABLE_ROW,
    INVERTED_ROW,
    FACE_PULL,
    SHRUG,
    BACK_EXTENSION,
    // Legs & Glutes
    SQUAT,
    SUMO_SQUAT,
    LUNGE,
    BULGARIAN_SPLIT_SQUAT,
    LEG_PRESS,
    LEG_EXTENSION,
    LEG_CURL,
    HIP_THRUST,
    DEADLIFT,
    KETTLEBELL_SWING,
    CALF_RAISE,
    // Shoulders
    OVERHEAD_PRESS,
    ARNOLD_PRESS,
    LATERAL_RAISE,
    FRONT_RAISE,
    UPRIGHT_ROW,
    // Arms
    DIP,
    CURL,
    HAMMER_CURL,
    PREACHER_CURL,
    TRICEP_EXTENSION,
    CABLE_PUSHDOWN,
    SKULLCRUSHER,
    // Core
    PLANK,
    SIDE_PLANK,
    CRUNCH,
    HANGING_LEG_RAISE,
    RUSSIAN_TWIST,
    BICYCLE_CRUNCH,
    AB_WHEEL,
    MOUNTAIN_CLIMBER,
    // Cardio
    CARDIO_JUMP,
    BURPEE,
    JUMP_ROPE,
    RUNNING_TREADMILL,
    CYCLING,
    ROWING_ERG,
    // Stretching, Mobility & Yoga
    CHILD_POSE,
    CAT_COW,
    DOWNWARD_DOG,
    COBRA_STRETCH,
    HAMSTRING_STRETCH,
    HIP_FLEXOR_STRETCH,
    SHOULDER_DISLOCATE,
    FOAM_ROLL,
    // Kettlebell, Landmine, Olympic & Specialized
    LANDMINE_PRESS,
    TURKISH_GETUP,
    CLEAN_AND_PRESS,
    FARMER_CARRY,
    BATTLE_ROPES,
    PISTOL_SQUAT,
    BOX_JUMP,
    SLED_PUSH,
    PEC_DECK,
    WOODCHOPPER,
    // Muay Thai / Combat, Calisthenics & Pilates
    MUAY_THAI_KICK,
    MUAY_THAI_KNEE,
    SHADOWBOXING,
    HANDSTAND_PUSHUP,
    L_SIT,
    BIRD_DOG,
    CLAMSHELL
}

fun detectMotionPattern(exerciseName: String, bodyPart: String, mode: String): DemoMotionPattern {
    val n = exerciseName.lowercase()
    val bp = bodyPart.lowercase()
    return when {
        // Stretching, Yoga & Mobility
        "child" in n && "pose" in n -> DemoMotionPattern.CHILD_POSE
        "cat" in n && "cow" in n -> DemoMotionPattern.CAT_COW
        "downward" in n && "dog" in n -> DemoMotionPattern.DOWNWARD_DOG
        "cobra" in n || "sphinx" in n -> DemoMotionPattern.COBRA_STRETCH
        "hamstring" in n && "stretch" in n -> DemoMotionPattern.HAMSTRING_STRETCH
        ("hip flexor" in n || "pigeon" in n || "world's greatest" in n) -> DemoMotionPattern.HIP_FLEXOR_STRETCH
        "dislocate" in n || ("shoulder" in n && ("mobility" in n || "stretch" in n || "pass" in n)) -> DemoMotionPattern.SHOULDER_DISLOCATE
        "foam roll" in n || "myofascial" in n -> DemoMotionPattern.FOAM_ROLL
        "stretch" in n -> DemoMotionPattern.HAMSTRING_STRETCH

        // Kettlebell, Landmine, Olympic & Specialized
        "landmine" in n -> DemoMotionPattern.LANDMINE_PRESS
        "turkish" in n && "get" in n -> DemoMotionPattern.TURKISH_GETUP
        "clean" in n || "snatch" in n || "thruster" in n -> DemoMotionPattern.CLEAN_AND_PRESS
        "farmer" in n || "suitcase carry" in n -> DemoMotionPattern.FARMER_CARRY
        "battle rope" in n -> DemoMotionPattern.BATTLE_ROPES
        "pistol" in n -> DemoMotionPattern.PISTOL_SQUAT
        "box jump" in n -> DemoMotionPattern.BOX_JUMP
        "sled" in n || "prowler" in n -> DemoMotionPattern.SLED_PUSH
        "pec deck" in n || "butterfly" in n -> DemoMotionPattern.PEC_DECK
        "woodchop" in n || "pallof" in n -> DemoMotionPattern.WOODCHOPPER

        // Muay Thai / Combat Conditioning, Calisthenics & Pilates
        "roundhouse" in n || "teep" in n || ("muay thai" in n && "kick" in n) || "front kick" in n -> DemoMotionPattern.MUAY_THAI_KICK
        "clinch" in n || ("thai" in n && "knee" in n) || "knee strike" in n -> DemoMotionPattern.MUAY_THAI_KNEE
        "shadowbox" in n || "heavy bag" in n || "elbow strike" in n || "muay thai" in n || "boxing" in n -> DemoMotionPattern.SHADOWBOXING
        "handstand" in n -> DemoMotionPattern.HANDSTAND_PUSHUP
        "l-sit" in n || "l sit" in n || "dragon flag" in n || "front lever" in n || "hollow" in n -> DemoMotionPattern.L_SIT
        "bird dog" in n || "pilates hundred" in n || "dead bug" in n -> DemoMotionPattern.BIRD_DOG
        "clamshell" in n || "90/90" in n || "glute kickback" in n -> DemoMotionPattern.CLAMSHELL

        // Push-ups
        "wall" in n && "push" in n -> DemoMotionPattern.WALL_PUSHUP
        ("knee" in n || "kneeling" in n) && "push" in n -> DemoMotionPattern.KNEE_PUSHUP
        "incline" in n && "push" in n -> DemoMotionPattern.INCLINE_PUSHUP
        "decline" in n && "push" in n -> DemoMotionPattern.DECLINE_PUSHUP
        "push-up" in n || "push up" in n || "pushup" in n -> DemoMotionPattern.PUSHUP

        // Chest
        "crossover" in n || ("cable" in n && "fly" in n) -> DemoMotionPattern.CABLE_CROSSOVER
        "fly" in n -> DemoMotionPattern.CHEST_FLY
        "incline" in n && ("bench" in n || "press" in n) -> DemoMotionPattern.INCLINE_BENCH_PRESS
        "bench press" in n || "chest press" in n || "floor press" in n -> DemoMotionPattern.BENCH_PRESS

        // Core
        "ab wheel" in n || "wheel roller" in n || "rollout" in n -> DemoMotionPattern.AB_WHEEL
        "mountain climber" in n -> DemoMotionPattern.MOUNTAIN_CLIMBER
        "bicycle" in n || "air bike" in n -> DemoMotionPattern.BICYCLE_CRUNCH
        "russian twist" in n || "twist" in n || "side bend" in n -> DemoMotionPattern.RUSSIAN_TWIST
        "hanging" in n && ("leg raise" in n || "knee raise" in n || "toes to bar" in n) -> DemoMotionPattern.HANGING_LEG_RAISE
        "side plank" in n -> DemoMotionPattern.SIDE_PLANK
        "plank" in n || "dead bug" in n || "hollow" in n -> DemoMotionPattern.PLANK
        "crunch" in n || "sit-up" in n || "sit up" in n || "leg raise" in n || "heel toucher" in n || "v-up" in n -> DemoMotionPattern.CRUNCH

        // Back
        "face pull" in n -> DemoMotionPattern.FACE_PULL
        "shrug" in n -> DemoMotionPattern.SHRUG
        "back extension" in n || "hyperextension" in n || "superman" in n -> DemoMotionPattern.BACK_EXTENSION
        "inverted row" in n || "australian" in n -> DemoMotionPattern.INVERTED_ROW
        "seated" in n && ("row" in n || "cable row" in n) -> DemoMotionPattern.SEATED_CABLE_ROW
        "pulldown" in n -> DemoMotionPattern.LAT_PULLDOWN
        "pull-up" in n || "pull up" in n || "chin-up" in n || "chin up" in n || "muscle-up" in n -> DemoMotionPattern.PULLUP
        "rowing" in n || "ergometer" in n -> DemoMotionPattern.ROWING_ERG
        "row" in n && "upright" in n -> DemoMotionPattern.UPRIGHT_ROW
        "row" in n -> DemoMotionPattern.ROW

        // Cardio
        "burpee" in n -> DemoMotionPattern.BURPEE
        "jump rope" in n || "skipping" in n -> DemoMotionPattern.JUMP_ROPE
        "bike" in n || "cycling" in n || "spin" in n -> DemoMotionPattern.CYCLING
        "run" in n || "sprint" in n || "jog" in n || "treadmill" in n || "walk" in n || "elliptical" in n || "stair" in n -> DemoMotionPattern.RUNNING_TREADMILL
        "jump" in n || "jack" in n || "high knee" in n -> DemoMotionPattern.CARDIO_JUMP

        // Legs
        "kettlebell swing" in n || "kb swing" in n -> DemoMotionPattern.KETTLEBELL_SWING
        "leg press" in n || "hack squat" in n -> DemoMotionPattern.LEG_PRESS
        "leg extension" in n -> DemoMotionPattern.LEG_EXTENSION
        "leg curl" in n || "hamstring curl" in n || "nordic" in n -> DemoMotionPattern.LEG_CURL
        "bulgarian" in n -> DemoMotionPattern.BULGARIAN_SPLIT_SQUAT
        "sumo" in n && "squat" in n -> DemoMotionPattern.SUMO_SQUAT
        "bridge" in n || "hip thrust" in n || "glute" in n -> DemoMotionPattern.HIP_THRUST
        "calf" in n -> DemoMotionPattern.CALF_RAISE
        "lunge" in n || "split squat" in n || "step-up" in n || "step up" in n -> DemoMotionPattern.LUNGE
        "squat" in n -> DemoMotionPattern.SQUAT
        "deadlift" in n || "rdl" in n || "good morning" in n -> DemoMotionPattern.DEADLIFT

        // Shoulders
        "arnold" in n -> DemoMotionPattern.ARNOLD_PRESS
        "front raise" in n -> DemoMotionPattern.FRONT_RAISE
        "lateral raise" in n || "rear delt" in n || "reverse fly" in n -> DemoMotionPattern.LATERAL_RAISE
        "shoulder press" in n || "overhead" in n || "military" in n || "pike" in n -> DemoMotionPattern.OVERHEAD_PRESS

        // Arms
        "dip" in n -> DemoMotionPattern.DIP
        "pushdown" in n || "pressdown" in n -> DemoMotionPattern.CABLE_PUSHDOWN
        "skullcrusher" in n || "skull crusher" in n || "lying tricep" in n -> DemoMotionPattern.SKULLCRUSHER
        "tricep" in n || "kickback" in n -> DemoMotionPattern.TRICEP_EXTENSION
        "preacher" in n || "concentration" in n -> DemoMotionPattern.PREACHER_CURL
        "hammer" in n && "curl" in n -> DemoMotionPattern.HAMMER_CURL
        "curl" in n -> DemoMotionPattern.CURL

        // Fallbacks by mode & bodyPart
        mode == "cardio" -> DemoMotionPattern.RUNNING_TREADMILL
        mode == "time" -> DemoMotionPattern.PLANK
        bp == "chest" -> DemoMotionPattern.BENCH_PRESS
        bp == "back" -> DemoMotionPattern.ROW
        bp == "upper legs" -> DemoMotionPattern.SQUAT
        bp == "lower legs" -> DemoMotionPattern.CALF_RAISE
        bp == "shoulders" -> DemoMotionPattern.OVERHEAD_PRESS
        bp == "upper arms" || bp == "lower arms" -> DemoMotionPattern.CURL
        bp == "waist" -> DemoMotionPattern.CRUNCH
        bp == "cardio" -> DemoMotionPattern.CARDIO_JUMP
        else -> DemoMotionPattern.SQUAT
    }
}

fun DrawScope.drawStudioStage(
    w: Float,
    h: Float,
    floorY: Float,
    accent: Color,
    compact: Boolean = false,
    lightStudio: Boolean = true
) {
    if (lightStudio) {
        // Subtle studio radial vignette + clean floor contact shadow on pure white card
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFCBD5E1).copy(alpha = if (compact) 0.16f else 0.14f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.52f),
                radius = w * 0.50f
            ),
            radius = w * 0.50f,
            center = Offset(w * 0.5f, h * 0.52f)
        )
        if (!compact) {
            drawOval(
                color = Color(0xFF0F172A).copy(alpha = 0.12f),
                topLeft = Offset(w * 0.25f, floorY - 3f),
                size = Size(w * 0.50f, 8f)
            )
        }
        drawLine(
            color = Color(0xFFE2E8F0),
            start = Offset(w * 0.10f, floorY),
            end = Offset(w * 0.90f, floorY),
            strokeWidth = if (compact) 1.6f else 2.2f,
            cap = StrokeCap.Round
        )
    } else {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = if (compact) 0.14f else 0.12f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.45f),
                radius = w * 0.48f
            ),
            radius = w * 0.48f,
            center = Offset(w * 0.5f, h * 0.45f)
        )
        if (!compact) {
            val gridColor = Color(0xFF232935)
            for (i in 1..4) {
                val y = h * (i * 0.16f)
                if (y < floorY - 4f) {
                    drawLine(gridColor, Offset(w * 0.08f, y), Offset(w * 0.92f, y), strokeWidth = 1f)
                }
            }
            drawOval(
                color = Color.Black.copy(alpha = 0.34f),
                topLeft = Offset(w * 0.28f, floorY - 3f),
                size = Size(w * 0.44f, 8f)
            )
        }
        drawLine(
            color = Color(0xFF323A48),
            start = Offset(w * 0.08f, floorY),
            end = Offset(w * 0.92f, floorY),
            strokeWidth = if (compact) 2f else 3f,
            cap = StrokeCap.Round
        )
    }
}

fun DrawScope.drawMotionPattern(
    pattern: DemoMotionPattern,
    w: Float,
    h: Float,
    floorY: Float,
    phase: Float,
    accent: Color,
    strokeScale: Float = 1f,
    female: Boolean = false
) {
    val s = if (female) strokeScale * 0.94f else strokeScale
    when (pattern) {
        DemoMotionPattern.WALL_PUSHUP -> drawWallPushup(w, h, floorY, phase, accent, s)
        DemoMotionPattern.KNEE_PUSHUP -> drawPushup(w, h, floorY, phase, kneesDown = true, incline = false, decline = false, accent = accent, s = s)
        DemoMotionPattern.INCLINE_PUSHUP -> drawPushup(w, h, floorY, phase, kneesDown = false, incline = true, decline = false, accent = accent, s = s)
        DemoMotionPattern.PUSHUP -> drawPushup(w, h, floorY, phase, kneesDown = false, incline = false, decline = false, accent = accent, s = s)
        DemoMotionPattern.DECLINE_PUSHUP -> drawPushup(w, h, floorY, phase, kneesDown = false, incline = false, decline = true, accent = accent, s = s)
        DemoMotionPattern.BENCH_PRESS -> drawBenchPress(w, h, floorY, phase, incline = false, accent = accent, s = s)
        DemoMotionPattern.INCLINE_BENCH_PRESS -> drawBenchPress(w, h, floorY, phase, incline = true, accent = accent, s = s)
        DemoMotionPattern.CHEST_FLY -> drawChestFly(w, h, floorY, phase, cable = false, accent = accent, s = s)
        DemoMotionPattern.CABLE_CROSSOVER -> drawChestFly(w, h, floorY, phase, cable = true, accent = accent, s = s)
        DemoMotionPattern.PLANK -> drawPlank(w, h, floorY, phase, side = false, accent = accent, s = s)
        DemoMotionPattern.SIDE_PLANK -> drawPlank(w, h, floorY, phase, side = true, accent = accent, s = s)
        DemoMotionPattern.CRUNCH -> drawCrunch(w, h, floorY, phase, accent, s)
        DemoMotionPattern.HANGING_LEG_RAISE -> drawHangingLegRaise(w, h, floorY, phase, accent, s)
        DemoMotionPattern.RUSSIAN_TWIST -> drawRussianTwist(w, h, floorY, phase, accent, s)
        DemoMotionPattern.BICYCLE_CRUNCH -> drawBicycleCrunch(w, h, floorY, phase, accent, s)
        DemoMotionPattern.AB_WHEEL -> drawAbWheel(w, h, floorY, phase, accent, s)
        DemoMotionPattern.MOUNTAIN_CLIMBER -> drawMountainClimber(w, h, floorY, phase, accent, s)
        DemoMotionPattern.PULLUP -> drawPullup(w, h, floorY, phase, accent, s)
        DemoMotionPattern.LAT_PULLDOWN -> drawLatPulldown(w, h, floorY, phase, accent, s)
        DemoMotionPattern.ROW -> drawRow(w, h, floorY, phase, accent, s)
        DemoMotionPattern.SEATED_CABLE_ROW -> drawSeatedCableRow(w, h, floorY, phase, accent, s)
        DemoMotionPattern.INVERTED_ROW -> drawInvertedRow(w, h, floorY, phase, accent, s)
        DemoMotionPattern.FACE_PULL -> drawFacePull(w, h, floorY, phase, accent, s)
        DemoMotionPattern.SHRUG -> drawShrug(w, h, floorY, phase, accent, s)
        DemoMotionPattern.BACK_EXTENSION -> drawBackExtension(w, h, floorY, phase, accent, s)
        DemoMotionPattern.SQUAT -> drawSquat(w, h, floorY, phase, sumo = false, accent = accent, s = s)
        DemoMotionPattern.SUMO_SQUAT -> drawSquat(w, h, floorY, phase, sumo = true, accent = accent, s = s)
        DemoMotionPattern.LUNGE -> drawLunge(w, h, floorY, phase, bulgarian = false, accent = accent, s = s)
        DemoMotionPattern.BULGARIAN_SPLIT_SQUAT -> drawLunge(w, h, floorY, phase, bulgarian = true, accent = accent, s = s)
        DemoMotionPattern.LEG_PRESS -> drawLegPress(w, h, floorY, phase, accent, s)
        DemoMotionPattern.LEG_EXTENSION -> drawLegExtension(w, h, floorY, phase, accent, s)
        DemoMotionPattern.LEG_CURL -> drawLegCurl(w, h, floorY, phase, accent, s)
        DemoMotionPattern.HIP_THRUST -> drawHipThrust(w, h, floorY, phase, accent, s)
        DemoMotionPattern.DEADLIFT -> drawDeadlift(w, h, floorY, phase, accent, s)
        DemoMotionPattern.KETTLEBELL_SWING -> drawKettlebellSwing(w, h, floorY, phase, accent, s)
        DemoMotionPattern.CALF_RAISE -> drawCalfRaise(w, h, floorY, phase, accent, s)
        DemoMotionPattern.OVERHEAD_PRESS -> drawOverheadPress(w, h, floorY, phase, arnold = false, accent = accent, s = s)
        DemoMotionPattern.ARNOLD_PRESS -> drawOverheadPress(w, h, floorY, phase, arnold = true, accent = accent, s = s)
        DemoMotionPattern.LATERAL_RAISE -> drawLateralRaise(w, h, floorY, phase, accent, s)
        DemoMotionPattern.FRONT_RAISE -> drawFrontRaise(w, h, floorY, phase, accent, s)
        DemoMotionPattern.UPRIGHT_ROW -> drawUprightRow(w, h, floorY, phase, accent, s)
        DemoMotionPattern.DIP -> drawDip(w, h, floorY, phase, accent, s)
        DemoMotionPattern.CURL -> drawCurl(w, h, floorY, phase, hammer = false, accent = accent, s = s)
        DemoMotionPattern.HAMMER_CURL -> drawCurl(w, h, floorY, phase, hammer = true, accent = accent, s = s)
        DemoMotionPattern.PREACHER_CURL -> drawPreacherCurl(w, h, floorY, phase, accent, s)
        DemoMotionPattern.TRICEP_EXTENSION -> drawTricepExtension(w, h, floorY, phase, accent, s)
        DemoMotionPattern.CABLE_PUSHDOWN -> drawCablePushdown(w, h, floorY, phase, accent, s)
        DemoMotionPattern.SKULLCRUSHER -> drawSkullcrusher(w, h, floorY, phase, accent, s)
        DemoMotionPattern.CARDIO_JUMP -> drawCardioJump(w, h, floorY, phase, accent, s)
        DemoMotionPattern.BURPEE -> drawBurpee(w, h, floorY, phase, accent, s)
        DemoMotionPattern.JUMP_ROPE -> drawJumpRope(w, h, floorY, phase, accent, s)
        DemoMotionPattern.RUNNING_TREADMILL -> drawRunningTreadmill(w, h, floorY, phase, accent, s)
        DemoMotionPattern.CYCLING -> drawCycling(w, h, floorY, phase, accent, s)
        DemoMotionPattern.ROWING_ERG -> drawRowingErg(w, h, floorY, phase, accent, s)
        else -> drawExtraMotionPattern(pattern, w, h, floorY, phase, accent, strokeScale, female)
    }
}

private val BodyLight = Color(0xFFB8C2D1)
private val EquipMetal = Color(0xFF334155)
private val EquipPad = Color(0xFF1E293B)

private fun DrawScope.muscleHalo(center: Offset, accent: Color, phase: Float, radius: Float = 15f, s: Float = 1f) {
    drawCircle(
        color = accent.copy(alpha = 0.14f + 0.18f * phase),
        radius = (radius + phase * 6f) * s,
        center = center
    )
}

private fun DrawScope.limb(color: Color, start: Offset, end: Offset, width: Float, s: Float) {
    drawLine(Color(0xFF0B0E14), start, end, strokeWidth = (width + 2.5f) * s, cap = StrokeCap.Round)
    drawLine(color, start, end, strokeWidth = width * s, cap = StrokeCap.Round)
}

private fun DrawScope.head(center: Offset, s: Float) {
    drawCircle(Color(0xFF0B0E14), radius = 11.2f * s, center = center)
    drawCircle(BodyLight, radius = 9.5f * s, center = center)
}

private fun DrawScope.joint(center: Offset, accent: Color, s: Float) {
    drawCircle(accent, radius = 3.2f * s, center = center)
}

private fun DrawScope.drawWallPushup(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val wallX = w * 0.68f
    drawLine(EquipMetal, Offset(wallX, h * 0.12f), Offset(wallX, floorY), strokeWidth = 7f * s, cap = StrokeCap.Round)
    val foot = Offset(w * 0.42f, floorY)
    val lean = phase * (w * 0.09f)
    val shoulder = Offset(w * 0.50f + lean, floorY - h * 0.44f)
    val hip = Offset((foot.x + shoulder.x) * 0.5f, (foot.y + shoulder.y) * 0.5f)
    val hand = Offset(wallX - 4f * s, shoulder.y + 4f * s)
    val elbow = Offset((shoulder.x + hand.x) * 0.5f - phase * 6f * s, shoulder.y + 10f * s)
    muscleHalo(shoulder, accent, phase, s = s)
    limb(BodyLight, foot, hip, 9f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 6f * s, shoulder.y - 15f * s), s)
    limb(accent, shoulder, elbow, 8f, s)
    limb(BodyLight, elbow, hand, 8f, s)
}

private fun DrawScope.drawPushup(w: Float, h: Float, floorY: Float, phase: Float, kneesDown: Boolean, incline: Boolean, decline: Boolean, accent: Color, s: Float) {
    val handX = w * 0.66f
    val handY = if (incline) floorY - h * 0.18f else floorY
    if (incline) drawRect(EquipPad, Offset(handX - 18f * s, handY), Size(42f * s, floorY - handY))
    val footX = if (kneesDown) w * 0.36f else w * 0.24f
    val footY = if (decline) floorY - h * 0.15f else floorY
    if (decline) drawRect(EquipPad, Offset(footX - 14f * s, footY), Size(40f * s, floorY - footY))
    val shoulderBaseY = if (incline) h * 0.33f else h * 0.43f
    val drop = phase * (h * 0.21f)
    val shoulder = Offset(handX - 8f * s, shoulderBaseY + drop)
    val hip = Offset((footX + shoulder.x) * 0.5f, (footY + shoulder.y) * 0.51f)
    val elbow = Offset(shoulder.x - 16f * s * phase, (shoulder.y + handY) * 0.5f)
    muscleHalo(shoulder, accent, phase, s = s)
    if (kneesDown) limb(BodyLight, Offset(footX - 28f * s, floorY - 5f * s), Offset(footX, floorY), 8f, s)
    limb(BodyLight, Offset(footX, footY), hip, 9f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 17f * s, shoulder.y - 5f * s), s)
    limb(accent, shoulder, elbow, 8f, s)
    limb(BodyLight, elbow, Offset(handX, handY), 8f, s)
    joint(elbow, AmberAccent, s)
}

private fun DrawScope.drawBenchPress(w: Float, h: Float, floorY: Float, phase: Float, incline: Boolean, accent: Color, s: Float) {
    val benchY = floorY - h * 0.17f
    if (incline) {
        drawLine(EquipPad, Offset(w * 0.30f, benchY), Offset(w * 0.46f, benchY), strokeWidth = 9f * s, cap = StrokeCap.Round)
        drawLine(EquipPad, Offset(w * 0.45f, benchY), Offset(w * 0.62f, benchY - h * 0.22f), strokeWidth = 9f * s, cap = StrokeCap.Round)
    } else {
        drawRect(EquipPad, Offset(w * 0.30f, benchY), Size(w * 0.38f, 9f * s))
    }
    drawLine(EquipMetal, Offset(w * 0.35f, benchY), Offset(w * 0.35f, floorY), strokeWidth = 6f * s)
    drawLine(EquipMetal, Offset(w * 0.60f, if (incline) benchY - h * 0.16f else benchY), Offset(w * 0.60f, floorY), strokeWidth = 6f * s)
    val hip = Offset(w * 0.38f, benchY - 6f * s)
    val shoulder = Offset(w * 0.56f, if (incline) benchY - h * 0.20f else benchY - 7f * s)
    muscleHalo(shoulder, accent, phase, s = s)
    limb(BodyLight, Offset(w * 0.28f, floorY), hip, 8f, s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 11f * s, shoulder.y - (if (incline) 12f else 2f) * s), s)
    val pressY = shoulder.y - h * 0.34f + phase * (h * 0.22f)
    val hand = Offset(shoulder.x - 4f * s, pressY)
    limb(accent, shoulder, hand, 8.5f, s)
    drawCircle(AmberAccent, radius = 10f * s, center = hand)
    drawCircle(Color(0xFF141820), radius = 3.5f * s, center = hand)
}

private fun DrawScope.drawChestFly(w: Float, h: Float, floorY: Float, phase: Float, cable: Boolean, accent: Color, s: Float) {
    val cx = w * 0.5f
    val shoulderY = floorY - h * 0.44f
    if (cable) {
        drawLine(EquipMetal, Offset(w * 0.16f, h * 0.12f), Offset(w * 0.16f, floorY), strokeWidth = 5f * s)
        drawLine(EquipMetal, Offset(w * 0.84f, h * 0.12f), Offset(w * 0.84f, floorY), strokeWidth = 5f * s)
    }
    limb(BodyLight, Offset(cx - 8f * s, floorY), Offset(cx, floorY - h * 0.24f), 8.5f, s)
    limb(BodyLight, Offset(cx + 8f * s, floorY), Offset(cx, floorY - h * 0.24f), 8.5f, s)
    limb(BodyLight, Offset(cx, floorY - h * 0.24f), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, shoulderY - 14f * s), s)
    muscleHalo(Offset(cx, shoulderY + 6f * s), accent, phase, s = s)
    val spread = (1f - phase) * (w * 0.20f) + 8f * s
    val armDrop = (1f - phase) * (h * 0.08f)
    val lh = Offset(cx - spread, shoulderY + armDrop)
    val rh = Offset(cx + spread, shoulderY + armDrop)
    if (cable) {
        drawLine(IceBlue.copy(alpha = 0.7f), Offset(w * 0.16f, h * 0.22f), lh, strokeWidth = 2.5f * s)
        drawLine(IceBlue.copy(alpha = 0.7f), Offset(w * 0.84f, h * 0.22f), rh, strokeWidth = 2.5f * s)
    }
    limb(accent, Offset(cx - 8f * s, shoulderY + 3f * s), lh, 7.5f, s)
    limb(accent, Offset(cx + 8f * s, shoulderY + 3f * s), rh, 7.5f, s)
    drawCircle(AmberAccent, radius = 5.5f * s, center = lh)
    drawCircle(AmberAccent, radius = 5.5f * s, center = rh)
}

private fun DrawScope.drawPlank(w: Float, h: Float, floorY: Float, phase: Float, side: Boolean, accent: Color, s: Float) {
    val breathe = phase * 3.5f * s
    val foot = Offset(w * 0.24f, floorY)
    val shoulder = Offset(w * 0.65f, (if (side) h * 0.45f else h * 0.49f) - breathe)
    val hip = Offset(w * 0.45f, (if (side) h * 0.53f else h * 0.56f) - breathe)
    val elbow = Offset(w * 0.64f, floorY - 3f * s)
    val hand = Offset(w * 0.73f, floorY - 3f * s)
    muscleHalo(hip, accent, phase, s = s)
    limb(BodyLight, foot, hip, 9f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 16f * s, shoulder.y - 4f * s), s)
    limb(BodyLight, shoulder, elbow, 8f, s)
    limb(BodyLight, elbow, hand, 8f, s)
}

private fun DrawScope.drawCrunch(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val hip = Offset(w * 0.46f, floorY - 6f * s)
    val knee = Offset(w * 0.62f, floorY - h * 0.17f)
    val foot = Offset(w * 0.72f, floorY)
    val curlAngle = phase * 0.62
    val torsoLen = w * 0.20f
    val shoulder = Offset(hip.x - (cos(curlAngle) * torsoLen).toFloat(), hip.y - (sin(curlAngle) * torsoLen).toFloat())
    muscleHalo(Offset(hip.x - 14f * s, hip.y - 6f * s), accent, phase, s = s)
    limb(BodyLight, foot, knee, 9f, s)
    limb(BodyLight, knee, hip, 10f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x - 9f * s, shoulder.y - 8f * s), s)
}

private fun DrawScope.drawHangingLegRaise(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val barY = h * 0.12f
    drawLine(EquipMetal, Offset(w * 0.30f, barY), Offset(w * 0.70f, barY), strokeWidth = 5f * s, cap = StrokeCap.Round)
    val shoulderY = h * 0.28f
    val hip = Offset(cx, h * 0.48f)
    val angle = -1.45 + phase * 1.55
    val legLen = h * 0.25f
    val foot = Offset(hip.x + (cos(angle) * legLen).toFloat(), hip.y - (sin(angle) * legLen).toFloat())
    muscleHalo(hip, accent, phase, s = s)
    limb(BodyLight, Offset(cx - 12f * s, barY), Offset(cx - 8f * s, shoulderY), 7f, s)
    limb(BodyLight, Offset(cx + 12f * s, barY), Offset(cx + 8f * s, shoulderY), 7f, s)
    head(Offset(cx, shoulderY - 9f * s), s)
    limb(BodyLight, Offset(cx, shoulderY), hip, 11f, s)
    limb(accent, hip, foot, 9.5f, s)
}

private fun DrawScope.drawRussianTwist(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val hip = Offset(w * 0.48f, floorY - 6f * s)
    val shoulder = Offset(w * 0.38f, floorY - h * 0.28f)
    val knee = Offset(w * 0.62f, floorY - h * 0.16f)
    val foot = Offset(w * 0.70f, floorY - 8f * s)
    val swing = (phase - 0.5f) * 2f
    val ball = Offset(w * 0.50f + swing * (w * 0.12f), shoulder.y + h * 0.12f)
    muscleHalo(Offset(w * 0.44f, floorY - h * 0.15f), accent, phase, s = s)
    limb(BodyLight, foot, knee, 8.5f, s)
    limb(BodyLight, knee, hip, 9.5f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x - 5f * s, shoulder.y - 13f * s), s)
    limb(BodyLight, shoulder, ball, 7.5f, s)
    drawCircle(AmberAccent, radius = 7.5f * s, center = ball)
}

private fun DrawScope.drawBicycleCrunch(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val hip = Offset(w * 0.46f, floorY - 6f * s)
    val shoulder = Offset(w * 0.30f, floorY - h * 0.16f - phase * 6f * s)
    val knee1 = Offset(w * 0.52f + phase * 18f * s, floorY - h * 0.20f)
    val knee2 = Offset(w * 0.64f - phase * 18f * s, floorY - h * 0.15f)
    muscleHalo(Offset(w * 0.42f, floorY - h * 0.12f), accent, phase, s = s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x - 10f * s, shoulder.y - 8f * s), s)
    limb(accent, hip, knee1, 8.5f, s)
    limb(BodyLight, knee1, Offset(knee1.x + 18f * s, knee1.y + 4f * s), 8f, s)
    limb(BodyLight, hip, knee2, 8.5f, s)
    limb(BodyLight, knee2, Offset(knee2.x + 18f * s, knee2.y + 8f * s), 8f, s)
}

private fun DrawScope.drawAbWheel(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val knee = Offset(w * 0.28f, floorY)
    val wheelX = w * 0.56f + phase * (w * 0.20f)
    val wheel = Offset(wheelX, floorY - 9f * s)
    val hip = Offset(w * 0.34f + phase * (w * 0.06f), floorY - h * 0.26f + phase * (h * 0.11f))
    val shoulder = Offset(w * 0.50f + phase * (w * 0.14f), floorY - h * 0.30f + phase * (h * 0.16f))
    muscleHalo(hip, accent, phase, s = s)
    limb(BodyLight, knee, hip, 9.5f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 12f * s, shoulder.y - 8f * s), s)
    limb(BodyLight, shoulder, wheel, 8f, s)
    drawCircle(AmberAccent, radius = 9f * s, center = wheel, style = Stroke(width = 3.5f * s))
    drawCircle(BodyLight, radius = 3f * s, center = wheel)
}

private fun DrawScope.drawMountainClimber(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val hand = Offset(w * 0.66f, floorY)
    val shoulder = Offset(w * 0.62f, floorY - h * 0.28f)
    val hip = Offset(w * 0.42f, floorY - h * 0.24f)
    val backFoot = Offset(w * 0.22f, floorY)
    val driveKnee = Offset(w * 0.44f + phase * (w * 0.14f), floorY - h * 0.12f)
    muscleHalo(hip, accent, phase, s = s)
    limb(BodyLight, backFoot, hip, 8.5f, s)
    limb(accent, hip, driveKnee, 9f, s)
    limb(accent, driveKnee, Offset(driveKnee.x - 10f * s, floorY - 3f * s), 8f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 14f * s, shoulder.y - 6f * s), s)
    limb(BodyLight, shoulder, hand, 8f, s)
}

private fun DrawScope.drawPullup(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val barY = h * 0.14f
    val cx = w * 0.5f
    drawLine(EquipMetal, Offset(w * 0.28f, barY), Offset(w * 0.72f, barY), strokeWidth = 5.5f * s, cap = StrokeCap.Round)
    val pullOffset = phase * (h * 0.20f)
    val shoulderY = h * 0.44f - pullOffset
    val hipY = shoulderY + h * 0.20f
    muscleHalo(Offset(cx, shoulderY + 10f * s), accent, phase, s = s)
    val elbowY = (barY + shoulderY) * 0.5f + pullOffset * 0.2f
    limb(accent, Offset(cx - 26f * s, barY), Offset(cx - 20f * s, elbowY), 7.5f, s)
    limb(accent, Offset(cx - 20f * s, elbowY), Offset(cx - 14f * s, shoulderY), 7.5f, s)
    limb(accent, Offset(cx + 26f * s, barY), Offset(cx + 20f * s, elbowY), 7.5f, s)
    limb(accent, Offset(cx + 20f * s, elbowY), Offset(cx + 14f * s, shoulderY), 7.5f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    limb(accent, Offset(cx, shoulderY), Offset(cx, hipY), 12f, s)
    limb(BodyLight, Offset(cx - 7f * s, hipY), Offset(cx - 9f * s, hipY + h * 0.16f), 8.5f, s)
    limb(BodyLight, Offset(cx + 7f * s, hipY), Offset(cx + 9f * s, hipY + h * 0.16f), 8.5f, s)
}

private fun DrawScope.drawLatPulldown(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val seatY = floorY - h * 0.18f
    drawRect(EquipPad, Offset(cx - 22f * s, seatY), Size(44f * s, 8f * s))
    val barY = h * 0.20f + phase * (h * 0.18f)
    drawLine(IceBlue.copy(alpha = 0.7f), Offset(cx, h * 0.08f), Offset(cx, barY), strokeWidth = 2.5f * s)
    val shoulderY = seatY - h * 0.24f
    muscleHalo(Offset(cx, shoulderY + 10f * s), accent, phase, s = s)
    limb(BodyLight, Offset(cx, seatY), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    limb(accent, Offset(cx - 12f * s, shoulderY), Offset(cx - 26f * s, barY), 7.5f, s)
    limb(accent, Offset(cx + 12f * s, shoulderY), Offset(cx + 26f * s, barY), 7.5f, s)
    drawLine(AmberAccent, Offset(cx - 32f * s, barY), Offset(cx + 32f * s, barY), strokeWidth = 5f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawRow(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val foot = Offset(w * 0.40f, floorY)
    val hip = Offset(w * 0.42f, floorY - h * 0.34f)
    val shoulder = Offset(w * 0.58f, hip.y - h * 0.14f)
    val hand = Offset(shoulder.x + 6f * s, shoulder.y + h * 0.24f - phase * (h * 0.14f))
    val elbow = Offset(shoulder.x - 10f * s * phase, (shoulder.y + hand.y) * 0.48f)
    muscleHalo(shoulder, accent, phase, s = s)
    limb(BodyLight, foot, hip, 9f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 11f * s, shoulder.y - 10f * s), s)
    limb(accent, shoulder, elbow, 8f, s)
    limb(BodyLight, elbow, hand, 8f, s)
    drawCircle(AmberAccent, radius = 8f * s, center = hand)
}

private fun DrawScope.drawSeatedCableRow(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val seatY = floorY - h * 0.12f
    drawLine(EquipMetal, Offset(w * 0.78f, h * 0.16f), Offset(w * 0.78f, floorY), strokeWidth = 5f * s)
    val hip = Offset(w * 0.36f, seatY)
    val shoulder = Offset(w * 0.34f - phase * 6f * s, seatY - h * 0.30f)
    val hand = Offset(w * 0.62f - phase * (w * 0.18f), seatY - h * 0.15f)
    val elbow = Offset(shoulder.x - phase * 14f * s, seatY - h * 0.14f)
    muscleHalo(shoulder, accent, phase, s = s)
    drawLine(IceBlue.copy(alpha = 0.75f), Offset(w * 0.78f, seatY - h * 0.15f), hand, strokeWidth = 2.5f * s)
    limb(BodyLight, hip, Offset(w * 0.68f, seatY - 2f * s), 9f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x, shoulder.y - 13f * s), s)
    limb(accent, shoulder, elbow, 7.5f, s)
    limb(BodyLight, elbow, hand, 7.5f, s)
    drawCircle(AmberAccent, radius = 5f * s, center = hand)
}

private fun DrawScope.drawInvertedRow(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val barPos = Offset(w * 0.60f, floorY - h * 0.38f)
    drawLine(EquipMetal, Offset(barPos.x, barPos.y), Offset(barPos.x, floorY), strokeWidth = 5f * s)
    val heel = Offset(w * 0.25f, floorY)
    val lift = phase * (h * 0.18f)
    val shoulder = Offset(w * 0.58f, floorY - h * 0.14f - lift)
    val hip = Offset((heel.x + shoulder.x) * 0.5f, (heel.y + shoulder.y) * 0.52f)
    muscleHalo(shoulder, accent, phase, s = s)
    limb(BodyLight, heel, hip, 9f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 15f * s, shoulder.y - 3f * s), s)
    limb(accent, shoulder, barPos, 8f, s)
    drawCircle(AmberAccent, radius = 6f * s, center = barPos)
}

private fun DrawScope.drawFacePull(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    drawLine(EquipMetal, Offset(w * 0.78f, h * 0.12f), Offset(w * 0.78f, floorY), strokeWidth = 5f * s)
    val cx = w * 0.40f
    val hip = Offset(cx, floorY - h * 0.34f)
    val shoulder = Offset(cx, hip.y - h * 0.24f)
    val hand = Offset(w * 0.62f - phase * (w * 0.18f), shoulder.y - 4f * s)
    muscleHalo(shoulder, accent, phase, s = s)
    drawLine(IceBlue.copy(alpha = 0.75f), Offset(w * 0.78f, shoulder.y - 4f * s), hand, strokeWidth = 2.5f * s)
    limb(BodyLight, Offset(cx - 8f * s, floorY), hip, 9f, s)
    limb(BodyLight, Offset(cx + 8f * s, floorY), hip, 9f, s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(cx, shoulder.y - 13f * s), s)
    limb(accent, shoulder, hand, 8f, s)
    drawCircle(AmberAccent, radius = 5.5f * s, center = hand)
}

private fun DrawScope.drawShrug(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val hipY = floorY - h * 0.34f
    val shrugLift = phase * (h * 0.07f)
    val shoulderY = hipY - h * 0.24f - shrugLift
    muscleHalo(Offset(cx, shoulderY - 4f * s), accent, phase, s = s)
    limb(BodyLight, Offset(cx - 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx + 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx, hipY), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, hipY - h * 0.24f - 14f * s), s)
    val lh = Offset(cx - 18f * s, hipY + 4f * s - shrugLift)
    val rh = Offset(cx + 18f * s, hipY + 4f * s - shrugLift)
    limb(accent, Offset(cx - 12f * s, shoulderY), lh, 7.5f, s)
    limb(accent, Offset(cx + 12f * s, shoulderY), rh, 7.5f, s)
    drawCircle(AmberAccent, radius = 6.5f * s, center = lh)
    drawCircle(AmberAccent, radius = 6.5f * s, center = rh)
}

private fun DrawScope.drawBackExtension(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val foot = Offset(w * 0.28f, floorY)
    val hip = Offset(w * 0.48f, floorY - h * 0.28f)
    drawLine(EquipMetal, Offset(w * 0.48f, hip.y + 4f * s), Offset(w * 0.42f, floorY), strokeWidth = 6f * s)
    val angle = -0.75 + phase * 1.0
    val torsoLen = w * 0.22f
    val shoulder = Offset(hip.x + (cos(angle) * torsoLen).toFloat(), hip.y - (sin(angle) * torsoLen).toFloat())
    muscleHalo(hip, accent, phase, s = s)
    limb(BodyLight, foot, hip, 9.5f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 11f * s, shoulder.y - 6f * s), s)
}

private fun DrawScope.drawSquat(w: Float, h: Float, floorY: Float, phase: Float, sumo: Boolean, accent: Color, s: Float) {
    val ankle = Offset(w * 0.48f, floorY)
    val knee = Offset(w * 0.48f + phase * (w * 0.09f), floorY - h * 0.22f + phase * (h * 0.06f))
    val hip = Offset(w * 0.46f - phase * (w * 0.09f), floorY - h * 0.42f + phase * (h * 0.20f))
    val shoulder = Offset(hip.x + 12f * s + phase * 10f * s, hip.y - h * 0.22f + phase * 5f * s)
    muscleHalo(Offset((knee.x + hip.x) * 0.5f, (knee.y + hip.y) * 0.5f), accent, phase, s = s)
    if (sumo) {
        limb(BodyLight, Offset(ankle.x - 14f * s, floorY), knee, 8f, s)
        limb(accent, Offset(ankle.x + 14f * s, floorY), knee, 9.5f, s)
    } else {
        limb(accent, ankle, knee, 9.5f, s)
    }
    limb(accent, knee, hip, 11f, s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 2f * s, shoulder.y - 14f * s), s)
    drawCircle(AmberAccent, radius = 8f * s, center = Offset(shoulder.x - 4f * s, shoulder.y - 2f * s))
}

private fun DrawScope.drawLunge(w: Float, h: Float, floorY: Float, phase: Float, bulgarian: Boolean, accent: Color, s: Float) {
    val drop = phase * (h * 0.14f)
    val frontFoot = Offset(w * 0.58f, floorY)
    val frontKnee = Offset(w * 0.58f + phase * 8f * s, floorY - h * 0.20f + drop * 0.4f)
    val hip = Offset(w * 0.46f, floorY - h * 0.38f + drop)
    val backKnee = Offset(w * 0.36f, floorY - h * 0.20f + drop * 0.8f)
    val backFoot = Offset(w * 0.30f, if (bulgarian) floorY - h * 0.16f else floorY)
    if (bulgarian) drawRect(EquipPad, Offset(w * 0.22f, backFoot.y), Size(w * 0.14f, floorY - backFoot.y))
    val shoulder = Offset(hip.x, hip.y - h * 0.22f)
    muscleHalo(Offset((frontKnee.x + hip.x) * 0.5f, (frontKnee.y + hip.y) * 0.5f), accent, phase, s = s)
    limb(accent, frontFoot, frontKnee, 9.5f, s)
    limb(accent, frontKnee, hip, 10.5f, s)
    limb(BodyLight, hip, backKnee, 8.5f, s)
    limb(BodyLight, backKnee, backFoot, 8.5f, s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(shoulder.x, shoulder.y - 13f * s), s)
}

private fun DrawScope.drawLegPress(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val hip = Offset(w * 0.36f, floorY - h * 0.14f)
    val shoulder = Offset(w * 0.26f, floorY - h * 0.34f)
    drawLine(EquipPad, shoulder, hip, strokeWidth = 10f * s, cap = StrokeCap.Round)
    val push = phase * (w * 0.16f)
    val foot = Offset(w * 0.56f + push, floorY - h * 0.38f - push * 0.45f)
    val knee = Offset(w * 0.46f + push * 0.45f, floorY - h * 0.34f + (1f - phase) * 8f * s)
    muscleHalo(knee, accent, phase, s = s)
    limb(BodyLight, hip, shoulder, 10.5f, s)
    head(Offset(shoulder.x - 6f * s, shoulder.y - 12f * s), s)
    limb(accent, hip, knee, 10.5f, s)
    limb(accent, knee, foot, 9.5f, s)
    drawLine(AmberAccent, Offset(foot.x - 6f * s, foot.y - 16f * s), Offset(foot.x + 12f * s, foot.y + 12f * s), strokeWidth = 6f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawLegExtension(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val seatY = floorY - h * 0.24f
    drawRect(EquipPad, Offset(w * 0.32f, seatY), Size(w * 0.24f, 8f * s))
    val hip = Offset(w * 0.38f, seatY - 4f * s)
    val shoulder = Offset(w * 0.34f, seatY - h * 0.28f)
    val knee = Offset(w * 0.54f, seatY - 4f * s)
    val angle = -1.4 + phase * 1.35
    val shinLen = h * 0.22f
    val ankle = Offset(knee.x + (cos(angle) * shinLen).toFloat(), knee.y - (sin(angle) * shinLen).toFloat())
    muscleHalo(Offset((hip.x + knee.x) * 0.5f, knee.y - 4f * s), accent, phase, s = s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(shoulder.x, shoulder.y - 13f * s), s)
    limb(accent, hip, knee, 10.5f, s)
    limb(accent, knee, ankle, 9f, s)
    drawCircle(AmberAccent, radius = 6.5f * s, center = ankle)
}

private fun DrawScope.drawLegCurl(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val benchY = floorY - h * 0.18f
    drawRect(EquipPad, Offset(w * 0.24f, benchY), Size(w * 0.42f, 8f * s))
    val shoulder = Offset(w * 0.30f, benchY - 6f * s)
    val hip = Offset(w * 0.48f, benchY - 6f * s)
    val knee = Offset(w * 0.64f, benchY - 6f * s)
    val angle = phase * 1.9
    val shinLen = w * 0.18f
    val ankle = Offset(knee.x + (cos(angle) * shinLen).toFloat(), knee.y - (sin(angle) * shinLen).toFloat())
    muscleHalo(Offset((hip.x + knee.x) * 0.5f, hip.y - 6f * s), accent, phase, s = s)
    head(Offset(shoulder.x - 12f * s, shoulder.y - 6f * s), s)
    limb(BodyLight, shoulder, hip, 10.5f, s)
    limb(accent, hip, knee, 10f, s)
    limb(accent, knee, ankle, 9f, s)
    drawCircle(AmberAccent, radius = 6f * s, center = ankle)
}

private fun DrawScope.drawHipThrust(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val shoulder = Offset(w * 0.34f, floorY - h * 0.18f)
    drawRect(EquipPad, Offset(w * 0.22f, shoulder.y + 2f * s), Size(w * 0.14f, floorY - shoulder.y - 2f * s))
    val hip = Offset(w * 0.50f, floorY - h * 0.08f - phase * (h * 0.16f))
    val knee = Offset(w * 0.64f, floorY - h * 0.20f)
    val foot = Offset(w * 0.72f, floorY)
    muscleHalo(hip, accent, phase, s = s)
    head(Offset(shoulder.x - 12f * s, shoulder.y - 6f * s), s)
    limb(BodyLight, shoulder, hip, 11f, s)
    limb(accent, hip, knee, 11f, s)
    limb(BodyLight, knee, foot, 9.5f, s)
    drawCircle(AmberAccent, radius = 7.5f * s, center = Offset(hip.x, hip.y - 4f * s))
}

private fun DrawScope.drawDeadlift(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val foot = Offset(w * 0.46f, floorY)
    val knee = Offset(w * 0.47f + phase * 10f * s, floorY - h * 0.20f)
    val hip = Offset(w * 0.42f - phase * 16f * s, floorY - h * 0.40f + phase * 12f * s)
    val shoulder = Offset(hip.x + 12f * s + phase * 24f * s, hip.y - h * 0.22f + phase * 16f * s)
    val barPos = Offset(shoulder.x + 8f * s, shoulder.y + h * 0.24f + phase * 10f * s)
    muscleHalo(hip, accent, phase, s = s)
    limb(BodyLight, foot, knee, 9.5f, s)
    limb(accent, knee, hip, 10.5f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 6f * s, shoulder.y - 13f * s), s)
    limb(BodyLight, shoulder, barPos, 7.5f, s)
    drawCircle(AmberAccent, radius = 9.5f * s, center = barPos)
}

private fun DrawScope.drawKettlebellSwing(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val foot = Offset(w * 0.44f, floorY)
    val hip = Offset(w * 0.40f + phase * 10f * s, floorY - h * 0.34f - phase * 6f * s)
    val shoulder = Offset(hip.x + (1f - phase) * 18f * s, hip.y - h * 0.22f)
    val swingAngle = -1.6 + phase * 1.65
    val armLen = w * 0.20f
    val kb = Offset(shoulder.x + (cos(swingAngle) * armLen).toFloat(), shoulder.y - (sin(swingAngle) * armLen).toFloat())
    muscleHalo(hip, accent, phase, s = s)
    limb(BodyLight, foot, hip, 9.5f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 3f * s, shoulder.y - 13f * s), s)
    limb(BodyLight, shoulder, kb, 7.5f, s)
    drawCircle(AmberAccent, radius = 8f * s, center = kb)
}

private fun DrawScope.drawCalfRaise(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val rise = phase * (h * 0.09f)
    val ankle = Offset(cx, floorY - 4f * s - rise)
    val knee = Offset(cx, floorY - h * 0.24f - rise)
    val shoulder = Offset(cx, floorY - h * 0.56f - rise)
    muscleHalo(Offset(cx, (ankle.y + knee.y) * 0.5f), accent, phase, s = s)
    limb(accent, Offset(cx + 12f * s, floorY), ankle, 8f, s)
    limb(accent, ankle, knee, 9.5f, s)
    limb(BodyLight, knee, shoulder, 11f, s)
    head(Offset(cx, shoulder.y - 13f * s), s)
}

private fun DrawScope.drawOverheadPress(w: Float, h: Float, floorY: Float, phase: Float, arnold: Boolean, accent: Color, s: Float) {
    val cx = w * 0.5f
    val hipY = floorY - h * 0.34f
    val shoulderY = hipY - h * 0.24f
    val weightY = shoulderY - 6f * s - phase * (h * 0.24f)
    val spreadX = if (arnold) (10f + phase * 12f) * s else 18f * s
    muscleHalo(Offset(cx, shoulderY), accent, phase, s = s)
    limb(BodyLight, Offset(cx - 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx + 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx, hipY), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    limb(accent, Offset(cx - 12f * s, shoulderY), Offset(cx - spreadX, weightY), 7.5f, s)
    limb(accent, Offset(cx + 12f * s, shoulderY), Offset(cx + spreadX, weightY), 7.5f, s)
    if (arnold) {
        drawCircle(AmberAccent, radius = 6.5f * s, center = Offset(cx - spreadX, weightY))
        drawCircle(AmberAccent, radius = 6.5f * s, center = Offset(cx + spreadX, weightY))
    } else {
        drawLine(AmberAccent, Offset(cx - 28f * s, weightY), Offset(cx + 28f * s, weightY), strokeWidth = 5.5f * s, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawLateralRaise(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val hipY = floorY - h * 0.32f
    val shoulderY = hipY - h * 0.24f
    val angle = phase * 1.45
    val armLen = 34.0 * s
    val dx = (sin(angle) * armLen).toFloat()
    val dy = (cos(angle) * armLen).toFloat()
    muscleHalo(Offset(cx, shoulderY), accent, phase, s = s)
    limb(BodyLight, Offset(cx - 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx + 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx, hipY), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    val lh = Offset(cx - 10f * s - dx, shoulderY + dy)
    val rh = Offset(cx + 10f * s + dx, shoulderY + dy)
    limb(accent, Offset(cx - 10f * s, shoulderY), lh, 7.5f, s)
    limb(accent, Offset(cx + 10f * s, shoulderY), rh, 7.5f, s)
    drawCircle(AmberAccent, radius = 5.5f * s, center = lh)
    drawCircle(AmberAccent, radius = 5.5f * s, center = rh)
}

private fun DrawScope.drawFrontRaise(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.44f
    val hipY = floorY - h * 0.34f
    val shoulder = Offset(cx, hipY - h * 0.24f)
    val angle = -1.45 + phase * 1.55
    val armLen = w * 0.20f
    val hand = Offset(shoulder.x + (cos(angle) * armLen).toFloat(), shoulder.y - (sin(angle) * armLen).toFloat())
    muscleHalo(shoulder, accent, phase, s = s)
    limb(BodyLight, Offset(cx, floorY), Offset(cx, hipY), 9.5f, s)
    limb(BodyLight, Offset(cx, hipY), shoulder, 11f, s)
    head(Offset(cx, shoulder.y - 13f * s), s)
    limb(accent, shoulder, hand, 8f, s)
    drawCircle(AmberAccent, radius = 6.5f * s, center = hand)
}

private fun DrawScope.drawUprightRow(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val hipY = floorY - h * 0.32f
    val shoulderY = hipY - h * 0.24f
    val barY = hipY - phase * (h * 0.22f)
    val elbowY = shoulderY + (1f - phase) * 14f * s - phase * 6f * s
    muscleHalo(Offset(cx, shoulderY), accent, phase, s = s)
    limb(BodyLight, Offset(cx - 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx + 8f * s, floorY), Offset(cx, hipY), 9f, s)
    limb(BodyLight, Offset(cx, hipY), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    limb(accent, Offset(cx - 12f * s, shoulderY), Offset(cx - 24f * s, elbowY), 7.5f, s)
    limb(accent, Offset(cx - 24f * s, elbowY), Offset(cx - 10f * s, barY), 7.5f, s)
    limb(accent, Offset(cx + 12f * s, shoulderY), Offset(cx + 24f * s, elbowY), 7.5f, s)
    limb(accent, Offset(cx + 24f * s, elbowY), Offset(cx + 10f * s, barY), 7.5f, s)
    drawLine(AmberAccent, Offset(cx - 22f * s, barY), Offset(cx + 22f * s, barY), strokeWidth = 5f * s, cap = StrokeCap.Round)
}

private fun DrawScope.drawDip(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val barY = floorY - h * 0.34f
    drawLine(EquipMetal, Offset(cx - 30f * s, barY), Offset(cx - 30f * s, floorY), strokeWidth = 6f * s)
    drawLine(EquipMetal, Offset(cx + 30f * s, barY), Offset(cx + 30f * s, floorY), strokeWidth = 6f * s)
    val shoulderY = barY - h * 0.20f + phase * (h * 0.16f)
    muscleHalo(Offset(cx, shoulderY + 6f * s), accent, phase, s = s)
    limb(accent, Offset(cx - 30f * s, barY), Offset(cx - 15f * s, shoulderY), 7.5f, s)
    limb(accent, Offset(cx + 30f * s, barY), Offset(cx + 15f * s, shoulderY), 7.5f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    limb(BodyLight, Offset(cx, shoulderY), Offset(cx, shoulderY + h * 0.26f), 11f, s)
}

private fun DrawScope.drawCurl(w: Float, h: Float, floorY: Float, phase: Float, hammer: Boolean, accent: Color, s: Float) {
    val cx = w * 0.48f
    val hipY = floorY - h * 0.34f
    val shoulder = Offset(cx, hipY - h * 0.24f)
    val elbow = Offset(cx + 4f * s, shoulder.y + h * 0.16f)
    val angleRad = (-0.3f + phase * 1.95f).toDouble()
    val hand = Offset(elbow.x + (cos(angleRad) * 26.0 * s).toFloat(), elbow.y - (sin(angleRad) * 26.0 * s).toFloat())
    muscleHalo(Offset((shoulder.x + elbow.x) * 0.5f, (shoulder.y + elbow.y) * 0.5f), accent, phase, s = s)
    limb(BodyLight, Offset(cx, floorY), Offset(cx, hipY), 9.5f, s)
    limb(BodyLight, Offset(cx, hipY), shoulder, 11f, s)
    head(Offset(cx, shoulder.y - 13f * s), s)
    limb(accent, shoulder, elbow, 8.5f, s)
    limb(accent, elbow, hand, 7.5f, s)
    if (hammer) {
        drawLine(AmberAccent, Offset(hand.x, hand.y - 7f * s), Offset(hand.x, hand.y + 7f * s), strokeWidth = 6f * s, cap = StrokeCap.Round)
    } else {
        drawCircle(AmberAccent, radius = 6.5f * s, center = hand)
    }
}

private fun DrawScope.drawPreacherCurl(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val padTop = Offset(w * 0.52f, floorY - h * 0.34f)
    val padBot = Offset(w * 0.64f, floorY - h * 0.18f)
    drawLine(EquipPad, padTop, padBot, strokeWidth = 9f * s, cap = StrokeCap.Round)
    drawLine(EquipMetal, padBot, Offset(w * 0.60f, floorY), strokeWidth = 5.5f * s)
    val hip = Offset(w * 0.36f, floorY - h * 0.18f)
    val shoulder = Offset(w * 0.44f, floorY - h * 0.42f)
    val elbow = Offset(w * 0.56f, floorY - h * 0.26f)
    val angle = -0.3 + phase * 1.75
    val hand = Offset(elbow.x + (cos(angle) * 24.0 * s).toFloat(), elbow.y - (sin(angle) * 24.0 * s).toFloat())
    muscleHalo(elbow, accent, phase, s = s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(shoulder.x, shoulder.y - 12f * s), s)
    limb(accent, shoulder, elbow, 8f, s)
    limb(accent, elbow, hand, 7.5f, s)
    drawCircle(AmberAccent, radius = 6.5f * s, center = hand)
}

private fun DrawScope.drawTricepExtension(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.48f
    val hipY = floorY - h * 0.34f
    val shoulder = Offset(cx, hipY - h * 0.24f)
    val elbow = Offset(cx + 6f * s, shoulder.y - 16f * s)
    val angleRad = 0.35 + phase * 1.25
    val hand = Offset(elbow.x - (cos(angleRad) * 23.0 * s).toFloat(), elbow.y - (sin(angleRad) * 23.0 * s).toFloat())
    muscleHalo(Offset((shoulder.x + elbow.x) * 0.5f, (shoulder.y + elbow.y) * 0.5f), accent, phase, s = s)
    limb(BodyLight, Offset(cx, floorY), Offset(cx, hipY), 9.5f, s)
    limb(BodyLight, Offset(cx, hipY), shoulder, 11f, s)
    head(Offset(cx, shoulder.y - 13f * s), s)
    limb(accent, shoulder, elbow, 7.5f, s)
    limb(accent, elbow, hand, 7.5f, s)
    drawCircle(AmberAccent, radius = 6.5f * s, center = hand)
}

private fun DrawScope.drawCablePushdown(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    drawLine(EquipMetal, Offset(w * 0.72f, h * 0.10f), Offset(w * 0.72f, floorY), strokeWidth = 5f * s)
    val cx = w * 0.44f
    val hipY = floorY - h * 0.34f
    val shoulder = Offset(cx, hipY - h * 0.24f)
    val elbow = Offset(cx + 6f * s, shoulder.y + h * 0.14f)
    val angle = 0.65 - phase * 1.75
    val hand = Offset(elbow.x + (cos(angle) * 24.0 * s).toFloat(), elbow.y - (sin(angle) * 24.0 * s).toFloat())
    muscleHalo(Offset(cx + 3f * s, shoulder.y + h * 0.08f), accent, phase, s = s)
    drawLine(IceBlue.copy(alpha = 0.75f), Offset(w * 0.72f, h * 0.14f), hand, strokeWidth = 2.5f * s)
    limb(BodyLight, Offset(cx, floorY), Offset(cx, hipY), 9.5f, s)
    limb(BodyLight, Offset(cx, hipY), shoulder, 11f, s)
    head(Offset(cx, shoulder.y - 13f * s), s)
    limb(accent, shoulder, elbow, 8f, s)
    limb(accent, elbow, hand, 7.5f, s)
    drawCircle(AmberAccent, radius = 5.5f * s, center = hand)
}

private fun DrawScope.drawSkullcrusher(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val benchY = floorY - h * 0.17f
    drawRect(EquipPad, Offset(w * 0.28f, benchY), Size(w * 0.40f, 8f * s))
    val hip = Offset(w * 0.34f, benchY - 6f * s)
    val shoulder = Offset(w * 0.56f, benchY - 6f * s)
    val elbow = Offset(w * 0.58f, benchY - h * 0.24f)
    val angle = 1.55 - phase * 1.5
    val hand = Offset(elbow.x + (cos(angle) * 22.0 * s).toFloat(), elbow.y - (sin(angle) * 22.0 * s).toFloat())
    muscleHalo(elbow, accent, phase, s = s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(w * 0.64f, benchY - 8f * s), s)
    limb(accent, shoulder, elbow, 8f, s)
    limb(accent, elbow, hand, 7.5f, s)
    drawCircle(AmberAccent, radius = 7f * s, center = hand)
}

private fun DrawScope.drawCardioJump(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val hop = phase * (h * 0.14f)
    val hipY = floorY - h * 0.30f - hop
    val shoulderY = hipY - h * 0.22f
    val legSpread = (8f + phase * 18f) * s
    val armAngle = -0.7 + phase * 2.1
    val dx = (cos(armAngle) * 30.0 * s).toFloat()
    val dy = (sin(armAngle) * 30.0 * s).toFloat()
    muscleHalo(Offset(cx, shoulderY + 10f * s), accent, phase, radius = 17f, s = s)
    limb(accent, Offset(cx - legSpread, floorY - hop), Offset(cx, hipY), 8.5f, s)
    limb(accent, Offset(cx + legSpread, floorY - hop), Offset(cx, hipY), 8.5f, s)
    limb(BodyLight, Offset(cx, hipY), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    limb(accent, Offset(cx - 10f * s, shoulderY), Offset(cx - 10f * s - dx, shoulderY - dy), 7.5f, s)
    limb(accent, Offset(cx + 10f * s, shoulderY), Offset(cx + 10f * s + dx, shoulderY - dy), 7.5f, s)
}

private fun DrawScope.drawBurpee(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    // Smooth interpolation from plank (phase=0) to jump-up (phase=1)
    val footX = w * (0.28f + phase * 0.22f)
    val footY = floorY - phase * (h * 0.10f)
    val hipX = w * (0.44f + phase * 0.06f)
    val hipY = floorY - h * (0.18f + phase * 0.24f)
    val shoulderX = w * (0.62f - phase * 0.12f)
    val shoulderY = floorY - h * (0.22f + phase * 0.42f)
    val handX = shoulderX + (1f - phase) * 6f * s
    val handY = if (phase < 0.5f) floorY else shoulderY - (phase - 0.5f) * 2f * (h * 0.16f)
    muscleHalo(Offset(hipX, hipY), accent, phase, s = s)
    limb(BodyLight, Offset(footX, footY), Offset(hipX, hipY), 9f, s)
    limb(accent, Offset(hipX, hipY), Offset(shoulderX, shoulderY), 11f, s)
    head(Offset(shoulderX + (1f - phase) * 12f * s, shoulderY - 11f * s), s)
    limb(accent, Offset(shoulderX, shoulderY), Offset(handX, handY), 7.5f, s)
}

private fun DrawScope.drawJumpRope(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val cx = w * 0.5f
    val hop = sin(phase * PI).toFloat() * (h * 0.11f)
    val hipY = floorY - h * 0.30f - hop
    val shoulderY = hipY - h * 0.22f
    val ropeArcY = floorY - phase * (h * 0.72f)
    val ropePath = Path().apply {
        moveTo(cx - 20f * s, hipY)
        quadraticBezierTo(cx, ropeArcY, cx + 20f * s, hipY)
    }
    drawPath(ropePath, color = AmberAccent.copy(alpha = 0.75f), style = Stroke(width = 2.5f * s))
    muscleHalo(Offset(cx, hipY + h * 0.12f), accent, phase, s = s)
    limb(accent, Offset(cx - 6f * s, floorY - hop), Offset(cx, hipY), 8.5f, s)
    limb(accent, Offset(cx + 6f * s, floorY - hop), Offset(cx, hipY), 8.5f, s)
    limb(BodyLight, Offset(cx, hipY), Offset(cx, shoulderY), 11f, s)
    head(Offset(cx, shoulderY - 13f * s), s)
    limb(BodyLight, Offset(cx - 10f * s, shoulderY), Offset(cx - 20f * s, hipY), 7f, s)
    limb(BodyLight, Offset(cx + 10f * s, shoulderY), Offset(cx + 20f * s, hipY), 7f, s)
}

private fun DrawScope.drawRunningTreadmill(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    drawLine(EquipMetal, Offset(w * 0.22f, floorY - 3f * s), Offset(w * 0.78f, floorY - 3f * s), strokeWidth = 6f * s, cap = StrokeCap.Round)
    drawLine(EquipMetal, Offset(w * 0.72f, floorY - 4f * s), Offset(w * 0.76f, floorY - h * 0.42f), strokeWidth = 5f * s, cap = StrokeCap.Round)
    val cx = w * 0.48f
    val bounce = sin(phase * PI).toFloat() * 5f * s
    val hip = Offset(cx, floorY - h * 0.34f - bounce)
    val shoulder = Offset(cx + 6f * s, hip.y - h * 0.22f)
    val stride = (phase - 0.5f) * 2f
    val f1 = Offset(cx + stride * 26f * s, floorY - 6f * s)
    val f2 = Offset(cx - stride * 26f * s, floorY - 6f * s)
    muscleHalo(Offset(cx, floorY - h * 0.22f), accent, phase, s = s)
    limb(accent, hip, f1, 9f, s)
    limb(BodyLight, hip, f2, 8.5f, s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 4f * s, shoulder.y - 13f * s), s)
    limb(accent, shoulder, Offset(shoulder.x - stride * 18f * s, shoulder.y + 16f * s), 7.5f, s)
}

private fun DrawScope.drawCycling(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    val wheelCenter = Offset(w * 0.62f, floorY - 18f * s)
    drawCircle(EquipMetal, radius = 16f * s, center = wheelCenter, style = Stroke(width = 3.5f * s))
    val crankCenter = Offset(w * 0.46f, floorY - 14f * s)
    val angle = phase * 2.0 * PI
    val pedal = Offset(crankCenter.x + (cos(angle) * 14.0 * s).toFloat(), crankCenter.y + (sin(angle) * 14.0 * s).toFloat())
    val hip = Offset(w * 0.38f, floorY - h * 0.36f)
    val shoulder = Offset(w * 0.52f, floorY - h * 0.52f)
    val handlebar = Offset(w * 0.64f, floorY - h * 0.42f)
    drawLine(EquipMetal, Offset(w * 0.38f, hip.y + 6f * s), crankCenter, strokeWidth = 5f * s)
    drawLine(EquipMetal, crankCenter, handlebar, strokeWidth = 5f * s)
    muscleHalo(crankCenter, accent, phase, s = s)
    limb(accent, hip, pedal, 9f, s)
    limb(BodyLight, hip, shoulder, 11f, s)
    head(Offset(shoulder.x + 8f * s, shoulder.y - 11f * s), s)
    limb(BodyLight, shoulder, handlebar, 7.5f, s)
    drawCircle(AmberAccent, radius = 4.5f * s, center = pedal)
}

private fun DrawScope.drawRowingErg(w: Float, h: Float, floorY: Float, phase: Float, accent: Color, s: Float) {
    drawLine(EquipMetal, Offset(w * 0.22f, floorY - 6f * s), Offset(w * 0.78f, floorY - 6f * s), strokeWidth = 5f * s, cap = StrokeCap.Round)
    val slide = phase * (w * 0.16f)
    val hip = Offset(w * 0.46f - slide, floorY - h * 0.14f)
    val shoulder = Offset(hip.x - phase * 10f * s + (1f - phase) * 12f * s, hip.y - h * 0.26f)
    val foot = Offset(w * 0.68f, floorY - 10f * s)
    val hand = Offset(w * 0.66f - phase * (w * 0.24f), hip.y - h * 0.14f)
    muscleHalo(shoulder, accent, phase, s = s)
    drawLine(IceBlue.copy(alpha = 0.75f), Offset(w * 0.76f, hip.y - h * 0.14f), hand, strokeWidth = 2.5f * s)
    limb(accent, hip, foot, 9f, s)
    limb(accent, hip, shoulder, 11f, s)
    head(Offset(shoulder.x, shoulder.y - 12f * s), s)
    limb(BodyLight, shoulder, hand, 7.5f, s)
    drawCircle(AmberAccent, radius = 5f * s, center = hand)
}
