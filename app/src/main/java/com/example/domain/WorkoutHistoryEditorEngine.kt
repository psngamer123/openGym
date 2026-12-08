package com.example.domain

import com.example.data.model.EffortScale
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.ModulePreset
import com.example.data.model.SetType
import com.example.data.model.UserSettings
import com.example.data.model.WorkoutLog

enum class EffortSeverity {
    MAX,      // RIR 0 / RPE 10 - Crimson
    VERY_HARD,// RIR 1 / RPE 9  - Coral/Orange
    HARD,     // RIR 2 / RPE 8  - Amber
    SOLID,    // RIR 3 / RPE 7  - Lime
    LIGHT     // RIR 4+ / RPE 6 - Ice Blue / Teal
}

data class EffortOptionInfo(
    val value: Double,
    val badge: String,
    val titleEn: String,
    val titleEs: String,
    val subtitleEn: String,
    val subtitleEs: String,
    val severity: EffortSeverity
) {
    fun title(isEs: Boolean): String = if (isEs) titleEs else titleEn
    fun subtitle(isEs: Boolean): String = if (isEs) subtitleEs else subtitleEn
}

object WorkoutHistoryEditorEngine {

    /**
     * Recomputes totalVolumeKg, totalSets, set warmup flags, and PR flags for an edited
     * [WorkoutLog] relative to all earlier workouts in [allWorkouts].
     */
    fun recalculateEditedWorkout(
        edited: WorkoutLog,
        allWorkouts: List<WorkoutLog>
    ): WorkoutLog {
        // Prior workouts are those strictly before this workout's timestamp (or earlier dateIso)
        val priorWorkouts = allWorkouts.filter { other ->
            other.id != edited.id && (
                other.dateIso < edited.dateIso ||
                    (other.dateIso == edited.dateIso && other.startTimeMs < edited.startTimeMs)
                )
        }

        val cleanedEntries = edited.entries.mapNotNull { entry ->
            if (entry.sets.isEmpty()) return@mapNotNull null
            val historyStats = ProgressionEngine.historyStatsFor(entry.exerciseId, priorWorkouts)
            val evaluatedSets = mutableListOf<LoggedSet>()
            for (rawSet in entry.sets) {
                val normalized = rawSet.copy(
                    weightKg = rawSet.weightKg.coerceAtLeast(0.0),
                    reps = rawSet.reps.coerceAtLeast(0),
                    sec = rawSet.sec.coerceAtLeast(0),
                    isWarmup = rawSet.setType == SetType.WARMUP || rawSet.isWarmup
                )
                val flags = if (normalized.done && !normalized.isWarmup) {
                    ProgressionEngine.evaluateSetRecords(normalized, historyStats, evaluatedSets)
                } else {
                    SetRecordFlags()
                }
                evaluatedSets += normalized.copy(
                    isPrWeight = flags.isHeaviestYet,
                    isPrE1rm = flags.isBestE1rm,
                    isPrVolume = flags.isBiggestSet
                )
            }
            entry.copy(sets = evaluatedSets)
        }

        val totalVolume = cleanedEntries.sumOf { ex ->
            ex.sets.filter { it.done && !it.isWarmup }.sumOf { it.weightKg * it.reps }
        }
        val totalSets = cleanedEntries.sumOf { ex ->
            ex.sets.count { it.done && !it.isWarmup }
        }
        val safeEndMs = edited.endTimeMs.coerceAtLeast(edited.startTimeMs + 60_000L)

        return edited.copy(
            routineName = edited.routineName.trim().ifBlank { "Workout" },
            entries = cleanedEntries,
            totalVolumeKg = totalVolume,
            totalSets = totalSets,
            endTimeMs = safeEndMs
        )
    }

    fun applyModulePreset(settings: UserSettings, preset: ModulePreset): UserSettings {
        return when (preset) {
            ModulePreset.EVERYTHING -> settings.copy(
                moduleBody = true,
                moduleHealth = true,
                moduleMotivation = true,
                moduleGymCheckIn = true,
                hiddenHomeModules = emptySet(),
                hiddenStatsModules = emptySet()
            )
            ModulePreset.TRAINING_AND_BODY -> settings.copy(
                moduleBody = true,
                moduleHealth = true,
                moduleMotivation = false,
                moduleGymCheckIn = false,
                moduleSeasonal = false
            )
            ModulePreset.JUST_TRAINING -> settings.copy(
                moduleBody = false,
                moduleHealth = false,
                moduleMotivation = false,
                moduleGymCheckIn = false,
                moduleSeasonal = false
            )
        }
    }

    fun activePresetFor(settings: UserSettings): ModulePreset? = when {
        settings.moduleBody && settings.moduleHealth && settings.moduleMotivation && settings.moduleGymCheckIn ->
            ModulePreset.EVERYTHING
        settings.moduleBody && settings.moduleHealth && !settings.moduleMotivation && !settings.moduleGymCheckIn && !settings.moduleSeasonal ->
            ModulePreset.TRAINING_AND_BODY
        !settings.moduleBody && !settings.moduleHealth && !settings.moduleMotivation && !settings.moduleGymCheckIn && !settings.moduleSeasonal ->
            ModulePreset.JUST_TRAINING
        else -> null
    }

    fun effortOptionsFor(scale: EffortScale): List<EffortOptionInfo> = when (scale) {
        EffortScale.RIR -> listOf(
            EffortOptionInfo(
                value = 0.0,
                badge = "RIR 0",
                titleEn = "Failure — 0 reps left",
                titleEs = "Al fallo — 0 reps en reserva",
                subtitleEn = "Max effort; couldn't complete another rep with clean form.",
                subtitleEs = "Esfuerzo máximo; imposible sacar una repetición más con buena técnica.",
                severity = EffortSeverity.MAX
            ),
            EffortOptionInfo(
                value = 1.0,
                badge = "RIR 1",
                titleEn = "Very Hard — 1 rep left",
                titleEs = "Muy duro — 1 rep en reserva",
                subtitleEn = "Near maximal; bar speed slows noticeably on the last rep.",
                subtitleEs = "Casi al límite; la velocidad baja claramente en la última rep.",
                severity = EffortSeverity.VERY_HARD
            ),
            EffortOptionInfo(
                value = 2.0,
                badge = "RIR 2",
                titleEn = "Hard — 2 reps left",
                titleEs = "Exigente — 2 reps en reserva",
                subtitleEn = "Sweet spot for hypertrophy and sustainable weekly progression.",
                subtitleEs = "Punto óptimo para hipertrofia y progresión sostenible semana a semana.",
                severity = EffortSeverity.HARD
            ),
            EffortOptionInfo(
                value = 3.0,
                badge = "RIR 3",
                titleEn = "Solid — 3 reps left",
                titleEs = "Sólido — 3 reps en reserva",
                subtitleEn = "Controlled, crisp reps with low joint fatigue.",
                subtitleEs = "Repeticiones controladas y firmes con baja fatiga articular.",
                severity = EffortSeverity.SOLID
            ),
            EffortOptionInfo(
                value = 4.0,
                badge = "RIR 4+",
                titleEn = "Light / Technical — 4+ reps left",
                titleEs = "Ligero / Técnico — 4+ reps en reserva",
                subtitleEn = "Warm-up, deload, or skill practice intensity.",
                subtitleEs = "Ideal para calentamiento, descarga o práctica técnica.",
                severity = EffortSeverity.LIGHT
            )
        )
        EffortScale.RPE -> listOf(
            EffortOptionInfo(
                value = 10.0,
                badge = "RPE 10",
                titleEn = "Max Effort / Failure",
                titleEs = "Esfuerzo máximo / Al fallo",
                subtitleEn = "Absolute limit; 0 reps left in the tank.",
                subtitleEs = "Límite absoluto; 0 repeticiones en reserva.",
                severity = EffortSeverity.MAX
            ),
            EffortOptionInfo(
                value = 9.0,
                badge = "RPE 9",
                titleEn = "Very Hard — 1 rep left",
                titleEs = "Muy duro — 1 rep en reserva",
                subtitleEn = "Heavy grind; could do 1 more rep if pushed.",
                subtitleEs = "Serie muy pesada; podrías sacar 1 repetición extra.",
                severity = EffortSeverity.VERY_HARD
            ),
            EffortOptionInfo(
                value = 8.0,
                badge = "RPE 8",
                titleEn = "Hard — 2 reps left",
                titleEs = "Exigente — 2 reps en reserva",
                subtitleEn = "Productive working set; 2 clean reps left.",
                subtitleEs = "Serie efectiva de hipertrofia; quedan 2 reps limpias.",
                severity = EffortSeverity.HARD
            ),
            EffortOptionInfo(
                value = 7.0,
                badge = "RPE 7",
                titleEn = "Moderate-Hard — 3 reps left",
                titleEs = "Firme — 3 reps en reserva",
                subtitleEn = "Fast bar speed with good control.",
                subtitleEs = "Barra rápida con buen control técnico.",
                severity = EffortSeverity.SOLID
            ),
            EffortOptionInfo(
                value = 6.0,
                badge = "RPE 6",
                titleEn = "Light / Warm-up",
                titleEs = "Ligero / Calentamiento",
                subtitleEn = "Easy movement for activation or deload sessions.",
                subtitleEs = "Movimiento fluido para activación o sesiones de descarga.",
                severity = EffortSeverity.LIGHT
            )
        )
        EffortScale.OFF -> emptyList()
    }

    fun severityForEffort(value: Double?, scale: EffortScale): EffortSeverity {
        if (value == null || scale == EffortScale.OFF) return EffortSeverity.SOLID
        return when (scale) {
            EffortScale.RIR -> when {
                value <= 0.5 -> EffortSeverity.MAX
                value <= 1.5 -> EffortSeverity.VERY_HARD
                value <= 2.5 -> EffortSeverity.HARD
                value <= 3.5 -> EffortSeverity.SOLID
                else -> EffortSeverity.LIGHT
            }
            EffortScale.RPE -> when {
                value >= 9.5 -> EffortSeverity.MAX
                value >= 8.5 -> EffortSeverity.VERY_HARD
                value >= 7.5 -> EffortSeverity.HARD
                value >= 6.5 -> EffortSeverity.SOLID
                else -> EffortSeverity.LIGHT
            }
            EffortScale.OFF -> EffortSeverity.SOLID
        }
    }

    fun reorderList(current: List<String>, fromIndex: Int, toIndex: Int): List<String> {
        if (fromIndex == toIndex || fromIndex !in current.indices || toIndex !in current.indices) {
            return current
        }
        val mutable = current.toMutableList()
        val item = mutable.removeAt(fromIndex)
        mutable.add(toIndex, item)
        return mutable
    }
}
