package com.example.domain

import com.example.data.model.WeightUnit
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

object UnitFormatter {
    private const val KG_TO_LB = 2.2046226218

    fun toDisplayWeight(kg: Double, unit: WeightUnit): Double {
        return when (unit) {
            WeightUnit.KG -> kg
            WeightUnit.LB -> (kg * KG_TO_LB * 2.0).roundToInt() / 2.0
        }
    }

    fun fromDisplayWeight(value: Double, unit: WeightUnit): Double {
        return when (unit) {
            WeightUnit.KG -> value
            WeightUnit.LB -> value / KG_TO_LB
        }
    }

    fun formatWeightNumber(kg: Double, unit: WeightUnit): String {
        val v = toDisplayWeight(kg, unit)
        val rounded = (v * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            String.format(Locale.US, "%.1f", rounded)
        }
    }

    fun formatWeight(kg: Double, unit: WeightUnit): String {
        return "${formatWeightNumber(kg, unit)} ${unit.label}"
    }

    fun formatVolume(kg: Double, unit: WeightUnit): String {
        val v = toDisplayWeight(kg, unit)
        val nf = NumberFormat.getIntegerInstance(Locale.US)
        return "${nf.format(v.roundToInt())} ${unit.label}"
    }

    fun formatTonnesOrTons(kg: Double, unit: WeightUnit): String {
        return if (unit == WeightUnit.KG) {
            if (kg >= 1000.0) {
                String.format(Locale.US, "%.1f t", kg / 1000.0)
            } else {
                "${kg.roundToInt()} kg"
            }
        } else {
            val lb = kg * KG_TO_LB
            if (lb >= 2000.0) {
                String.format(Locale.US, "%.1f k lb", lb / 1000.0)
            } else {
                "${lb.roundToInt()} lb"
            }
        }
    }

    fun formatTimer(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val m = safe / 60L
        val s = safe % 60L
        return String.format(Locale.US, "%d:%02d", m, s)
    }

    fun formatDurationSummary(seconds: Long): String {
        val totalMin = (seconds / 60L).coerceAtLeast(1L)
        val hours = totalMin / 60L
        val mins = totalMin % 60L
        return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
    }
}
