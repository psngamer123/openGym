package com.example.domain

import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import kotlin.math.roundToInt

/**
 * Generates clean, human-readable workout summaries for sharing via Android's share sheet,
 * and computes auto warm-up ramps & deload adjustments matching openGym's training tools.
 */
object WorkoutToolsEngine {

    data class WarmupStep(
        val weightKg: Double,
        val reps: Int,
        val percent: Int
    )

    /**
     * Generates a progressive warm-up ramp (e.g., 50% x 5, 70% x 3, 85% x 1) snapped to
     * 2.5 kg increments and floored at the active gym's bar weight.
     */
    fun generateWarmupRamp(
        workingWeightKg: Double,
        barWeightKg: Double = 20.0,
        percents: List<Int> = listOf(50, 70, 85)
    ): List<WarmupStep> {
        if (workingWeightKg <= barWeightKg + 2.5) return emptyList()
        val steps = mutableListOf<WarmupStep>()
        val seenWeights = mutableSetOf<Double>()
        val ordered = percents.filter { it in 30..92 }.sorted()
        val repsTable = listOf(5, 3, 1, 1)
        ordered.forEachIndexed { idx, pct ->
            val raw = (workingWeightKg * (pct / 100.0)).coerceAtLeast(barWeightKg)
            val snapped = ((raw / 2.5).roundToInt() * 2.5).coerceAtMost(workingWeightKg - 2.5).coerceAtLeast(barWeightKg)
            if (snapped < workingWeightKg && snapped !in seenWeights) {
                seenWeights += snapped
                val reps = repsTable.getOrElse(idx) { 2 }
                steps += WarmupStep(weightKg = snapped, reps = reps, percent = pct)
            }
        }
        return steps
    }

    /**
     * Applies deload scaling (e.g., 80% load rounded to 2.5 kg) while keeping bodyweight loads at 0.
     */
    fun applyDeloadWeight(weightKg: Double, deloadPercent: Int): Double {
        if (weightKg <= 0.0) return 0.0
        val factor = deloadPercent.coerceIn(50, 95) / 100.0
        val raw = weightKg * factor
        return ((raw / 2.5).roundToInt() * 2.5).coerceAtLeast(2.5)
    }

    /**
     * Computes drop-set step-down load (~20% lighter, snapped to 2.5 kg).
     */
    fun computeDropSetWeight(previousWeightKg: Double): Double {
        if (previousWeightKg <= 0.0) return 0.0
        val raw = previousWeightKg * 0.80
        return ((raw / 2.5).roundToInt() * 2.5).coerceAtLeast(2.5)
    }

    /**
     * Builds a formatted plain-text workout summary ready for Intent.ACTION_SEND.
     */
    fun formatShareableSummary(
        log: WorkoutLog,
        unit: WeightUnit,
        isEs: Boolean
    ): String {
        val sb = StringBuilder()
        sb.appendLine("🏋️ ${log.routineName} · ${log.dateIso}")
        val dur = UnitFormatter.formatDurationSummary(log.durationSec)
        val vol = UnitFormatter.formatVolume(log.totalVolumeKg, unit)
        val setsWord = if (isEs) "series" else "sets"
        sb.appendLine("⏱ $dur · 💪 ${log.totalSets} $setsWord · 📊 $vol")
        val prCount = log.entries.sumOf { e -> e.sets.count { it.isPrWeight || it.isPrE1rm || it.isPrVolume } }
        if (prCount > 0) {
            sb.appendLine(if (isEs) "🏆 $prCount récord(s) personal(es)" else "🏆 $prCount Personal Record(s)")
        }
        sb.appendLine()
        log.entries.forEach { entry ->
            val name = ExerciseLocalization.exerciseNameByIdOrRaw(entry.exerciseId, entry.exerciseName, isEs)
            val ssTag = entry.supersetGroup?.let { " [SS $it]" } ?: ""
            sb.appendLine("• $name$ssTag")
            entry.sets.forEachIndexed { idx, s ->
                val typeBadge = when {
                    s.isWarmup || s.setType == SetType.WARMUP -> if (isEs) "[C]" else "[W]"
                    s.setType == SetType.DROP -> "[D]"
                    s.setType == SetType.REST_PAUSE -> "[RP]"
                    s.setType == SetType.FAILURE -> "[F]"
                    else -> "${idx + 1}."
                }
                val detail = when (entry.mode) {
                    "time" -> "${s.sec}s"
                    "cardio" -> {
                        val mins = s.sec / 60
                        val rem = s.sec % 60
                        val timeStr = if (mins > 0) "${mins}m${if (rem > 0) " ${rem}s" else ""}" else "${s.sec}s"
                        val spdStr = if (s.speedKmh > 0.0) " · ${String.format(java.util.Locale.US, "%.1f", s.speedKmh)} km/h" else ""
                        val distStr = if (s.distanceKm > 0.0) " (${String.format(java.util.Locale.US, "%.2f", s.distanceKm)} km)" else ""
                        "$timeStr$spdStr$distStr"
                    }
                    else -> {
                        val w = if (s.weightKg > 0.0) UnitFormatter.formatWeight(s.weightKg, unit) else (if (isEs) "PC" else "BW")
                        "$w × ${s.reps}"
                    }
                }
                val prFlag = if (s.isPrWeight || s.isPrE1rm || s.isPrVolume) " 🏆" else ""
                sb.appendLine("   $typeBadge $detail$prFlag")
            }
        }
        if (log.notes.isNotBlank()) {
            sb.appendLine()
            sb.appendLine("${if (isEs) "Notas" else "Notes"}: ${log.notes}")
        }
        return sb.toString().trim()
    }
}
