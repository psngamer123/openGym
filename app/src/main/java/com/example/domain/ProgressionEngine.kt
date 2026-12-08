package com.example.domain

import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.RoutineExercise
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import kotlin.math.roundToInt

data class ExerciseHistoryStats(
    val bestWeightKg: Double = 0.0,
    val bestE1rmKg: Double = 0.0,
    val bestSetVolumeKg: Double = 0.0,
    val bestSec: Int = 0,
    val lastEntry: LoggedExercise? = null,
    val lastDateIso: String? = null,
    val consecutiveMisses: Int = 0
)

data class ProgressionSuggestion(
    val targetWeightKg: Double,
    val targetReps: Int,
    val targetSec: Int,
    val targetSets: Int,
    val headline: String,
    val rationale: String
)

data class SetRecordFlags(
    val isHeaviestYet: Boolean = false,
    val isBestE1rm: Boolean = false,
    val isBiggestSet: Boolean = false,
    val isLongestHold: Boolean = false
) {
    val any: Boolean get() = isHeaviestYet || isBestE1rm || isBiggestSet || isLongestHold

    fun labels(isEs: Boolean = false): List<String> = buildList {
        if (isHeaviestYet) add(if (isEs) "Máximo histórico" else "Heaviest yet")
        if (isBestE1rm) add(if (isEs) "Mejor 1RM est." else "Best e1RM")
        if (isBiggestSet) add(if (isEs) "Mayor volumen" else "Biggest set")
        if (isLongestHold) add(if (isEs) "Mayor tiempo" else "Longest hold")
    }
}

object ProgressionEngine {

    fun estimateE1rm(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + reps / 30.0)
    }

    fun historyStatsFor(exerciseId: String, logs: List<WorkoutLog>): ExerciseHistoryStats {
        val sortedLogs = logs.sortedByDescending { it.endTimeMs }
        var bestWeight = 0.0
        var bestE1rm = 0.0
        var bestSetVol = 0.0
        var bestSec = 0
        var lastEntry: LoggedExercise? = null
        var lastDate: String? = null

        for (log in sortedLogs) {
            val matching = log.entries.filter { it.exerciseId == exerciseId }
            for (entry in matching) {
                if (lastEntry == null) {
                    lastEntry = entry
                    lastDate = log.dateIso
                }
                for (s in entry.sets) {
                    if (!s.done || s.isWarmup) continue
                    if (s.weightKg > bestWeight) bestWeight = s.weightKg
                    val e1rm = estimateE1rm(s.weightKg, s.reps)
                    if (e1rm > bestE1rm) bestE1rm = e1rm
                    val setVol = s.weightKg * s.reps
                    if (setVol > bestSetVol) bestSetVol = setVol
                    if (s.sec > bestSec) bestSec = s.sec
                }
            }
        }

        return ExerciseHistoryStats(
            bestWeightKg = bestWeight,
            bestE1rmKg = bestE1rm,
            bestSetVolumeKg = bestSetVol,
            bestSec = bestSec,
            lastEntry = lastEntry,
            lastDateIso = lastDate
        )
    }

    fun evaluateSetRecords(
        set: LoggedSet,
        priorBest: ExerciseHistoryStats,
        sessionPriorSets: List<LoggedSet>
    ): SetRecordFlags {
        if (!set.done || set.isWarmup) return SetRecordFlags()

        // Timed exercise PR check
        if (set.reps <= 0 && set.sec > 0) {
            val prevMaxSec = maxOf(
                priorBest.bestSec,
                sessionPriorSets.filter { it.done && !it.isWarmup }.maxOfOrNull { it.sec } ?: 0
            )
            return if (prevMaxSec > 0 && set.sec > prevMaxSec) {
                SetRecordFlags(isLongestHold = true)
            } else if (priorBest.bestSec == 0 && sessionPriorSets.none { it.done && !it.isWarmup }) {
                SetRecordFlags(isLongestHold = true)
            } else SetRecordFlags()
        }

        if (set.reps <= 0) return SetRecordFlags()
        val hasPriorHistory = priorBest.bestWeightKg > 0.0 || priorBest.bestE1rmKg > 0.0

        val prevMaxWeight = maxOf(
            priorBest.bestWeightKg,
            sessionPriorSets.filter { it.done && !it.isWarmup }.maxOfOrNull { it.weightKg } ?: 0.0
        )
        val prevMaxE1rm = maxOf(
            priorBest.bestE1rmKg,
            sessionPriorSets.filter { it.done && !it.isWarmup }.maxOfOrNull { estimateE1rm(it.weightKg, it.reps) } ?: 0.0
        )
        val prevMaxVol = maxOf(
            priorBest.bestSetVolumeKg,
            sessionPriorSets.filter { it.done && !it.isWarmup }.maxOfOrNull { it.weightKg * it.reps } ?: 0.0
        )

        val curE1rm = estimateE1rm(set.weightKg, set.reps)
        val curVol = set.weightKg * set.reps

        if (!hasPriorHistory && sessionPriorSets.none { it.done && !it.isWarmup }) {
            return if (set.weightKg > 0.0) {
                SetRecordFlags(isHeaviestYet = true, isBestE1rm = true, isBiggestSet = true)
            } else SetRecordFlags()
        }

        return SetRecordFlags(
            isHeaviestYet = set.weightKg > prevMaxWeight + 0.01,
            isBestE1rm = curE1rm > prevMaxE1rm + 0.05,
            isBiggestSet = curVol > prevMaxVol + 0.1
        )
    }

    fun computeSuggestion(
        routineEx: RoutineExercise,
        history: ExerciseHistoryStats,
        unit: WeightUnit,
        isEs: Boolean = false
    ): ProgressionSuggestion {
        val last = history.lastEntry
        val workSets = last?.sets?.filter { it.done && !it.isWarmup } ?: emptyList()

        if (workSets.isEmpty()) {
            return ProgressionSuggestion(
                targetWeightKg = 0.0,
                targetReps = routineEx.reps.coerceAtLeast(1),
                targetSec = routineEx.sec.coerceAtLeast(5),
                targetSets = routineEx.sets.coerceAtLeast(1),
                headline = if (isEs) "Sesión base" else "Baseline session",
                rationale = if (isEs) {
                    "Registra tu peso y repeticiones iniciales; las próximas metas se ajustarán solas."
                } else {
                    "Log your starting weight & reps — future targets will auto-progress from here."
                }
            )
        }

        val lastWeight = workSets.maxOf { it.weightKg }
        val stepKg = routineEx.incKg.coerceAtLeast(0.5)
        val stepLabel = UnitFormatter.formatWeight(stepKg, unit)

        if (routineEx.mode == "time") {
            val targetSec = routineEx.sec.coerceAtLeast(10)
            val allHit = workSets.size >= routineEx.sets && workSets.all { it.sec >= targetSec }
            return if (routineEx.prog == "time" && allHit) {
                val nextSec = targetSec + 5
                ProgressionSuggestion(
                    targetWeightKg = lastWeight,
                    targetReps = 0,
                    targetSec = nextSec,
                    targetSets = routineEx.sets,
                    headline = if (isEs) "Progresión por tiempo" else "Time progression",
                    rationale = if (isEs) {
                        "Completaste todas las series. +5s en el objetivo."
                    } else {
                        "Hit all sets last time. +5s hold target."
                    }
                )
            } else {
                ProgressionSuggestion(
                    targetWeightKg = lastWeight,
                    targetReps = 0,
                    targetSec = targetSec,
                    targetSets = routineEx.sets,
                    headline = if (routineEx.prog == "off") {
                        if (isEs) "Objetivo fijo" else "Fixed target"
                    } else {
                        if (isEs) "Mantener tiempo" else "Hold steady"
                    },
                    rationale = if (isEs) {
                        "Alcanza ${targetSec}s en las ${routineEx.sets} series antes de subir tiempo."
                    } else {
                        "Match ${targetSec}s across all ${routineEx.sets} sets before adding time."
                    }
                )
            }
        }

        val goalReps = routineEx.reps.coerceAtLeast(1)
        val allHitGoal = workSets.size >= routineEx.sets && workSets.all { it.reps >= goalReps }
        val minRepsDone = workSets.minOf { it.reps }

        return when (routineEx.prog) {
            "linear" -> {
                if (routineEx.isBodyweight) {
                    if (allHitGoal) {
                        val nextReps = goalReps + 1
                        ProgressionSuggestion(
                            targetWeightKg = lastWeight,
                            targetReps = nextReps,
                            targetSec = 0,
                            targetSets = routineEx.sets,
                            headline = if (isEs) "Progresión lineal" else "Linear progression",
                            rationale = if (isEs) {
                                "Lograste todas las reps. +1 rep por serie."
                            } else {
                                "Every rep last time. +1 rep per set."
                            }
                        )
                    } else {
                        ProgressionSuggestion(
                            targetWeightKg = lastWeight,
                            targetReps = goalReps,
                            targetSec = 0,
                            targetSets = routineEx.sets,
                            headline = if (isEs) "Progresión lineal" else "Linear progression",
                            rationale = if (isEs) {
                                "Busca $goalReps reps en cada serie antes de subir."
                            } else {
                                "Aim for $goalReps reps on every set before advancing."
                            }
                        )
                    }
                } else if (allHitGoal) {
                    val nextWeight = roundToStep(lastWeight + stepKg, 0.5)
                    ProgressionSuggestion(
                        targetWeightKg = nextWeight,
                        targetReps = goalReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Progresión lineal" else "Linear progression",
                        rationale = if (isEs) {
                            "Lograste todas las reps. Sube $stepLabel."
                        } else {
                            "Every rep last time. $stepLabel more."
                        }
                    )
                } else {
                    ProgressionSuggestion(
                        targetWeightKg = lastWeight,
                        targetReps = goalReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Progresión lineal" else "Linear progression",
                        rationale = if (isEs) {
                            "Faltaron reps la última vez ($minRepsDone/$goalReps). Repite peso."
                        } else {
                            "Missed target reps last time ($minRepsDone/$goalReps). Repeat weight."
                        }
                    )
                }
            }

            "greyskull" -> {
                val lastSetReps = workSets.last().reps
                if (allHitGoal && lastSetReps >= goalReps * 2 && !routineEx.isBodyweight) {
                    val doubleJump = roundToStep(lastWeight + stepKg * 2, 0.5)
                    val jumpLabel = UnitFormatter.formatWeight(stepKg * 2, unit)
                    ProgressionSuggestion(
                        targetWeightKg = doubleJump,
                        targetReps = goalReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = "Greyskull LP",
                        rationale = if (isEs) {
                            "Gran serie final ($lastSetReps reps). Doble subida +$jumpLabel."
                        } else {
                            "Strong AMRAP ($lastSetReps reps). Double jump +$jumpLabel."
                        }
                    )
                } else if (allHitGoal && !routineEx.isBodyweight) {
                    val nextWeight = roundToStep(lastWeight + stepKg, 0.5)
                    ProgressionSuggestion(
                        targetWeightKg = nextWeight,
                        targetReps = goalReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = "Greyskull LP",
                        rationale = if (isEs) {
                            "Todas las series completadas. +$stepLabel."
                        } else {
                            "All sets completed. +$stepLabel."
                        }
                    )
                } else if (!routineEx.isBodyweight && workSets.all { it.reps < goalReps }) {
                    val deload = roundToStep(lastWeight * 0.9, 2.5).coerceAtLeast(0.0)
                    ProgressionSuggestion(
                        targetWeightKg = deload,
                        targetReps = goalReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Descarga Greyskull LP" else "Greyskull LP deload",
                        rationale = if (isEs) {
                            "Faltaron reps en las series. Baja 10% para recuperar técnica."
                        } else {
                            "Missed reps across sets. Reset 10% to rebuild momentum."
                        }
                    )
                } else {
                    val wLabel = UnitFormatter.formatWeight(lastWeight, unit)
                    ProgressionSuggestion(
                        targetWeightKg = lastWeight,
                        targetReps = goalReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = "Greyskull LP",
                        rationale = if (isEs) {
                            "Repite $wLabel y da lo mejor en la serie final."
                        } else {
                            "Repeat $wLabel and push the final AMRAP set."
                        }
                    )
                }
            }

            "double" -> {
                val lo = routineEx.repsMin.coerceAtLeast(1)
                val hi = routineEx.repsMax.coerceAtLeast(lo + 1)
                val avgReps = workSets.map { it.reps }.average().roundToInt()
                if (workSets.size >= routineEx.sets && workSets.all { it.reps >= hi }) {
                    val nextWeight = if (routineEx.isBodyweight) lastWeight else roundToStep(lastWeight + stepKg, 0.5)
                    ProgressionSuggestion(
                        targetWeightKg = nextWeight,
                        targetReps = lo,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Doble progresión" else "Double progression",
                        rationale = if (routineEx.isBodyweight) {
                            if (isEs) "Tope $lo–$hi alcanzado. Añade una rep o lastre." else "Top of $lo–$hi range hit. Add a rep or belt weight."
                        } else {
                            if (isEs) "Lograste $hi reps en todo. +$stepLabel y vuelve a $lo reps." else "Hit $hi reps across all sets. +$stepLabel and reset to $lo reps."
                        }
                    )
                } else {
                    val nextReps = (avgReps + 1).coerceIn(lo, hi)
                    ProgressionSuggestion(
                        targetWeightKg = lastWeight,
                        targetReps = nextReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Doble progresión" else "Double progression",
                        rationale = if (isEs) {
                            "Sube hacia $hi reps (rango $lo–$hi) antes de añadir peso."
                        } else {
                            "Climb toward $hi reps ($lo–$hi range) before adding weight."
                        }
                    )
                }
            }

            "steady" -> {
                val lo = routineEx.repsMin.coerceAtLeast(1)
                val hi = routineEx.repsMax.coerceAtLeast(lo + 1)
                if (workSets.all { it.reps >= hi } && !routineEx.isBodyweight) {
                    ProgressionSuggestion(
                        targetWeightKg = roundToStep(lastWeight + stepKg, 0.5),
                        targetReps = lo,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Progresión estable" else "Steady progression",
                        rationale = if (isEs) {
                            "Todas en $hi. +$stepLabel y baja a $lo reps."
                        } else {
                            "Every set hit $hi. +$stepLabel and drop back to $lo reps."
                        }
                    )
                } else if (allHitGoal) {
                    val nextReps = (minRepsDone + 1).coerceAtMost(hi)
                    ProgressionSuggestion(
                        targetWeightKg = lastWeight,
                        targetReps = nextReps,
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Progresión estable" else "Steady progression",
                        rationale = if (isEs) {
                            "Todas llegaron a $minRepsDone. Sube 1 rep hoy."
                        } else {
                            "All sets hit $minRepsDone. Add 1 rep next."
                        }
                    )
                } else {
                    ProgressionSuggestion(
                        targetWeightKg = lastWeight,
                        targetReps = minRepsDone.coerceAtLeast(lo),
                        targetSec = 0,
                        targetSets = routineEx.sets,
                        headline = if (isEs) "Progresión estable" else "Steady progression",
                        rationale = if (isEs) {
                            "Mantén peso hasta completar $minRepsDone reps en todas las series."
                        } else {
                            "Hold weight until every set hits $minRepsDone reps."
                        }
                    )
                }
            }

            "triple" -> {
                val lo = routineEx.repsMin.coerceAtLeast(1)
                val hi = routineEx.repsMax.coerceAtLeast(lo + 1)
                val maxSets = routineEx.setsMax.coerceAtLeast(routineEx.sets)
                val currentSets = workSets.size.coerceIn(routineEx.sets, maxSets)
                if (workSets.all { it.reps >= hi }) {
                    if (currentSets < maxSets) {
                        ProgressionSuggestion(
                            targetWeightKg = lastWeight,
                            targetReps = lo,
                            targetSec = 0,
                            targetSets = currentSets + 1,
                            headline = if (isEs) "Triple progresión" else "Triple progression",
                            rationale = if (isEs) {
                                "Lograste $hi reps. Añade serie #${currentSets + 1} a $lo reps."
                            } else {
                                "Hit $hi reps. Add set #${currentSets + 1} at $lo reps."
                            }
                        )
                    } else {
                        val nextWeight = if (routineEx.isBodyweight) lastWeight else roundToStep(lastWeight + stepKg, 0.5)
                        ProgressionSuggestion(
                            targetWeightKg = nextWeight,
                            targetReps = lo,
                            targetSec = 0,
                            targetSets = routineEx.sets,
                            headline = if (isEs) "Triple progresión" else "Triple progression",
                            rationale = if (isEs) {
                                "Completado $maxSets×$hi. +$stepLabel y vuelve a ${routineEx.sets}×$lo."
                            } else {
                                "Maxed $maxSets×$hi. +$stepLabel and reset to ${routineEx.sets}×$lo."
                            }
                        )
                    }
                } else {
                    val nextReps = (workSets.minOf { it.reps } + 1).coerceIn(lo, hi)
                    ProgressionSuggestion(
                        targetWeightKg = lastWeight,
                        targetReps = nextReps,
                        targetSec = 0,
                        targetSets = currentSets,
                        headline = if (isEs) "Triple progresión" else "Triple progression",
                        rationale = if (isEs) {
                            "Sube reps ($lo–$hi) antes de añadir series hasta $maxSets."
                        } else {
                            "Climb reps ($lo–$hi) before adding sets up to $maxSets."
                        }
                    )
                }
            }

            else -> ProgressionSuggestion(
                targetWeightKg = lastWeight,
                targetReps = goalReps,
                targetSec = 0,
                targetSets = routineEx.sets,
                headline = if (isEs) "Objetivo fijo" else "Fixed target",
                rationale = if (isEs) "Mismo objetivo que la última sesión." else "Same target as last session."
            )
        }
    }

    private fun roundToStep(value: Double, step: Double): Double {
        return (value / step).roundToInt() * step
    }
}
