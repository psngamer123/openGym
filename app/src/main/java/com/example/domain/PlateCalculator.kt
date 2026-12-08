package com.example.domain

import com.example.data.model.ExercisePlateLoadingMode
import com.example.data.model.ExercisePreference
import com.example.data.model.WeightUnit
import kotlin.math.abs
import kotlin.math.roundToInt

data class PlateBreakdown(
    val targetTotalKg: Double,
    val actualTotalKg: Double,
    val barWeightKg: Double,
    val platesPerSideKg: List<Double>,
    val isBarOnly: Boolean,
    val remainderKg: Double,
    val mode: ExercisePlateLoadingMode = ExercisePlateLoadingMode.BARBELL,
    val pinNumber: Int? = null
)

object PlateCalculator {
    fun supportsPlateMath(equipment: String): Boolean {
        val eq = equipment.lowercase()
        return eq == "barbell" || eq == "olympic barbell" || eq == "ez barbell" ||
            eq == "trap bar" || eq == "smith machine" || eq == "sled machine"
    }

    fun resolveLoadingMode(
        equipment: String,
        preference: ExercisePreference? = null
    ): ExercisePlateLoadingMode {
        val explicit = preference?.plateLoadingMode ?: ExercisePlateLoadingMode.AUTO
        if (explicit != ExercisePlateLoadingMode.AUTO) return explicit
        val eq = equipment.lowercase()
        return when {
            supportsPlateMath(eq) -> ExercisePlateLoadingMode.BARBELL
            eq == "cable" || eq == "leverage machine" || eq == "assisted" -> ExercisePlateLoadingMode.WEIGHT_STACK
            eq == "dumbbell" || eq == "kettlebell" -> ExercisePlateLoadingMode.DUMBBELL
            else -> ExercisePlateLoadingMode.NONE
        }
    }

    fun defaultBaseWeightKgForEquipment(equipment: String, gymBarWeightKg: Double): Double {
        val eq = equipment.lowercase()
        return when {
            eq == "ez barbell" -> 10.0
            eq == "smith machine" -> 0.0
            eq == "trap bar" -> 25.0
            eq == "sled machine" -> 45.0
            supportsPlateMath(eq) -> gymBarWeightKg
            else -> 0.0
        }
    }

    fun resolveBaseWeightKg(
        equipment: String,
        preference: ExercisePreference? = null,
        gymBarWeightKg: Double = 20.0
    ): Double {
        val override = preference?.baseWeightKg
        if (override != null && override >= 0.0) return override
        return defaultBaseWeightKgForEquipment(equipment, gymBarWeightKg)
    }

    fun calculate(
        targetTotalKg: Double,
        barWeightKg: Double,
        ownedPlatesKg: List<Double>,
        unit: WeightUnit = WeightUnit.KG
    ): PlateBreakdown {
        if (targetTotalKg <= barWeightKg + 0.01) {
            return PlateBreakdown(
                targetTotalKg = targetTotalKg,
                actualTotalKg = barWeightKg,
                barWeightKg = barWeightKg,
                platesPerSideKg = emptyList(),
                isBarOnly = true,
                remainderKg = 0.0,
                mode = ExercisePlateLoadingMode.BARBELL
            )
        }

        val sortedPlates = ownedPlatesKg.filter { it > 0.0 }.sortedDescending()
        var perSideRemaining = (targetTotalKg - barWeightKg) / 2.0
        val perSide = mutableListOf<Double>()

        for (plate in sortedPlates) {
            while (perSideRemaining + 0.001 >= plate) {
                perSide.add(plate)
                perSideRemaining -= plate
            }
        }

        val actualTotal = barWeightKg + perSide.sum() * 2.0
        return PlateBreakdown(
            targetTotalKg = targetTotalKg,
            actualTotalKg = (actualTotal * 100.0).roundToInt() / 100.0,
            barWeightKg = barWeightKg,
            platesPerSideKg = perSide,
            isBarOnly = perSide.isEmpty(),
            remainderKg = abs(perSideRemaining * 2.0),
            mode = ExercisePlateLoadingMode.BARBELL
        )
    }

    fun calculateForExercise(
        targetTotalKg: Double,
        equipment: String,
        preference: ExercisePreference?,
        gymBarWeightKg: Double,
        ownedPlatesKg: List<Double>,
        unit: WeightUnit
    ): PlateBreakdown? {
        val mode = resolveLoadingMode(equipment, preference)
        if (mode == ExercisePlateLoadingMode.NONE || targetTotalKg <= 0.0) return null

        val baseWeight = resolveBaseWeightKg(equipment, preference, gymBarWeightKg)
        return when (mode) {
            ExercisePlateLoadingMode.BARBELL -> calculate(targetTotalKg, baseWeight, ownedPlatesKg, unit)
            ExercisePlateLoadingMode.SINGLE_SIDE -> {
                if (targetTotalKg <= baseWeight + 0.01) {
                    PlateBreakdown(
                        targetTotalKg = targetTotalKg,
                        actualTotalKg = baseWeight,
                        barWeightKg = baseWeight,
                        platesPerSideKg = emptyList(),
                        isBarOnly = true,
                        remainderKg = 0.0,
                        mode = ExercisePlateLoadingMode.SINGLE_SIDE
                    )
                } else {
                    val sortedPlates = ownedPlatesKg.filter { it > 0.0 }.sortedDescending()
                    var remaining = targetTotalKg - baseWeight
                    val plates = mutableListOf<Double>()
                    for (plate in sortedPlates) {
                        while (remaining + 0.001 >= plate) {
                            plates.add(plate)
                            remaining -= plate
                        }
                    }
                    val actual = baseWeight + plates.sum()
                    PlateBreakdown(
                        targetTotalKg = targetTotalKg,
                        actualTotalKg = (actual * 100.0).roundToInt() / 100.0,
                        barWeightKg = baseWeight,
                        platesPerSideKg = plates,
                        isBarOnly = plates.isEmpty(),
                        remainderKg = abs(remaining),
                        mode = ExercisePlateLoadingMode.SINGLE_SIDE
                    )
                }
            }
            ExercisePlateLoadingMode.WEIGHT_STACK -> {
                val step = (preference?.stackStepKg ?: 5.0).coerceAtLeast(1.0)
                val pin = ((targetTotalKg - baseWeight).coerceAtLeast(0.0) / step).roundToInt().coerceAtLeast(1)
                val actual = baseWeight + pin * step
                PlateBreakdown(
                    targetTotalKg = targetTotalKg,
                    actualTotalKg = (actual * 100.0).roundToInt() / 100.0,
                    barWeightKg = baseWeight,
                    platesPerSideKg = emptyList(),
                    isBarOnly = false,
                    remainderKg = abs(targetTotalKg - actual),
                    mode = ExercisePlateLoadingMode.WEIGHT_STACK,
                    pinNumber = pin
                )
            }
            ExercisePlateLoadingMode.DUMBBELL -> PlateBreakdown(
                targetTotalKg = targetTotalKg,
                actualTotalKg = targetTotalKg,
                barWeightKg = 0.0,
                platesPerSideKg = emptyList(),
                isBarOnly = false,
                remainderKg = 0.0,
                mode = ExercisePlateLoadingMode.DUMBBELL
            )
            else -> null
        }
    }

    fun snapDumbbellWeight(
        weightKg: Double,
        dumbbellMaxKg: Double,
        dumbbellStepKg: Double
    ): Double {
        if (weightKg <= 0.0) return 0.0
        val step = dumbbellStepKg.coerceAtLeast(0.5)
        val clamped = weightKg.coerceAtMost(dumbbellMaxKg.coerceAtLeast(step))
        return (clamped / step).roundToInt() * step
    }

    fun formatCompact(breakdown: PlateBreakdown, unit: WeightUnit, isEs: Boolean = false): String {
        when (breakdown.mode) {
            ExercisePlateLoadingMode.WEIGHT_STACK -> {
                val pin = breakdown.pinNumber ?: 1
                val w = UnitFormatter.formatWeight(breakdown.actualTotalKg, unit)
                return if (isEs) "Pila · Pin #$pin ($w)" else "Stack · Pin #$pin ($w)"
            }
            ExercisePlateLoadingMode.DUMBBELL -> {
                val w = UnitFormatter.formatWeight(breakdown.actualTotalKg, unit)
                return if (isEs) "Mancuerna: $w" else "Dumbbell: $w"
            }
            ExercisePlateLoadingMode.SINGLE_SIDE -> {
                if (breakdown.isBarOnly) {
                    val w = UnitFormatter.formatWeight(breakdown.barWeightKg, unit)
                    return if (isEs) "Solo base ($w)" else "Base only ($w)"
                }
                val grouped = breakdown.platesPerSideKg.groupingBy { it }.eachCount()
                val parts = grouped.entries.joinToString(" + ") { (plate, count) ->
                    val label = UnitFormatter.formatWeightNumber(plate, unit)
                    if (count > 1) "${count}×$label" else label
                }
                return if (isEs) "Discos: $parts" else "Plates: $parts"
            }
            else -> {
                if (breakdown.isBarOnly) {
                    val w = UnitFormatter.formatWeight(breakdown.barWeightKg, unit)
                    return if (isEs) "Solo barra ($w)" else "Bar only ($w)"
                }
                val grouped = breakdown.platesPerSideKg.groupingBy { it }.eachCount()
                val parts = grouped.entries.joinToString(" + ") { (plate, count) ->
                    val label = UnitFormatter.formatWeightNumber(plate, unit)
                    if (count > 1) "${count}×$label" else label
                }
                return if (isEs) "Por lado: $parts" else "Per side: $parts"
            }
        }
    }
}
