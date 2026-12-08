package com.example.domain

import com.example.data.model.BodyWeightEntry
import com.example.data.model.ExerciseItem
import com.example.data.model.SetType
import com.example.data.model.WorkoutLog
import com.example.ui.components.MuscleHeatState
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.roundToInt

enum class MuscleRecoveryState {
    FATIGUED,   // 0..48h since last working set
    RECOVERED,  // 48h..240h (2..10 days) — fresh & ready
    DETRAINED   // >240h (>10 days) or neglected
}

enum class VolumeLandmarkZone {
    BELOW_MEV,
    MEV_TO_MAV,
    MAV_TO_MRV,
    ABOVE_MRV;

    fun label(isEs: Boolean): String = when (this) {
        BELOW_MEV -> if (isEs) "Bajo MEV" else "Below MEV"
        MEV_TO_MAV -> if (isEs) "Óptimo (MAV)" else "Optimal (MAV)"
        MAV_TO_MRV -> if (isEs) "Alto estímulo" else "High stimulus"
        ABOVE_MRV -> if (isEs) "Sobre MRV" else "Above MRV"
    }
}

data class MuscleFatigueStatus(
    val muscleKey: String,
    val bodyPart: String,
    val state: MuscleRecoveryState,
    val hoursSinceLastTrained: Int?,
    val sets7d: Int,
    val totalSets: Int,
    val mevSets: Int,
    val mavSets: Int,
    val mrvSets: Int,
    val zone: VolumeLandmarkZone,
    val readinessPct: Int
)

data class MuscleStrengthSummary(
    val muscleKey: String,
    val bodyPart: String,
    val bestE1rmKg: Double,
    val bestLiftName: String,
    val sets30d: Int,
    val daysSinceTrained: Int?,
    val tier: Int
)

/**
 * Pure domain engine calculating 3-state muscle recovery (Fatigued 0-48h, Recovered 48h-10d,
 * Detrained >10d), hypertrophy volume landmarks (MEV / MAV / MRV), and 7-day moving average
 * body-weight trends.
 */
object MuscleFatigueEngine {

    private data class CanonicalMuscleSpec(
        val key: String,
        val bodyPart: String,
        val mev: Int,
        val mav: Int,
        val mrv: Int
    )

    private val CANONICAL_MUSCLES = listOf(
        CanonicalMuscleSpec("pectorals", "chest", mev = 6, mav = 14, mrv = 20),
        CanonicalMuscleSpec("lats", "back", mev = 6, mav = 14, mrv = 20),
        CanonicalMuscleSpec("upper back", "back", mev = 6, mav = 14, mrv = 20),
        CanonicalMuscleSpec("quads", "upper legs", mev = 6, mav = 14, mrv = 20),
        CanonicalMuscleSpec("hamstrings", "upper legs", mev = 6, mav = 12, mrv = 18),
        CanonicalMuscleSpec("glutes", "upper legs", mev = 4, mav = 12, mrv = 18),
        CanonicalMuscleSpec("delts", "shoulders", mev = 6, mav = 14, mrv = 22),
        CanonicalMuscleSpec("biceps", "upper arms", mev = 6, mav = 12, mrv = 18),
        CanonicalMuscleSpec("triceps", "upper arms", mev = 6, mav = 12, mrv = 18),
        CanonicalMuscleSpec("abs", "waist", mev = 4, mav = 12, mrv = 18),
        CanonicalMuscleSpec("calves", "lower legs", mev = 6, mav = 12, mrv = 18),
        CanonicalMuscleSpec("traps", "back", mev = 4, mav = 10, mrv = 16),
        CanonicalMuscleSpec("forearms", "lower arms", mev = 4, mav = 10, mrv = 16),
        CanonicalMuscleSpec("spine", "back", mev = 4, mav = 10, mrv = 14)
    )

    private val SPEC_BY_KEY = CANONICAL_MUSCLES.associateBy { it.key }

    fun canonicalizeMuscle(rawMuscle: String, rawBodyPart: String = ""): String {
        val m = rawMuscle.trim().lowercase()
        val bp = rawBodyPart.trim().lowercase()
        return when {
            m in SPEC_BY_KEY -> m
            m.contains("pec") || m.contains("chest") || bp == "chest" -> "pectorals"
            m.contains("lat") -> "lats"
            m.contains("trap") -> "traps"
            m.contains("upper back") || m.contains("rhomb") || m.contains("mid back") -> "upper back"
            m.contains("spine") || m.contains("erector") || m.contains("lower back") -> "spine"
            m.contains("quad") -> "quads"
            m.contains("ham") -> "hamstrings"
            m.contains("glut") || m.contains("abduct") || m.contains("adduct") -> "glutes"
            m.contains("calf") || m.contains("calves") || m.contains("soleus") || bp == "lower legs" -> "calves"
            m.contains("delt") || m.contains("shoulder") || bp == "shoulders" -> "delts"
            m.contains("bicep") || m.contains("brachial") -> "biceps"
            m.contains("tricep") -> "triceps"
            m.contains("forearm") || m.contains("wrist") || m.contains("grip") || bp == "lower arms" -> "forearms"
            m.contains("ab") || m.contains("oblique") || m.contains("core") || bp == "waist" -> "abs"
            bp == "back" -> "upper back"
            bp == "upper legs" -> "quads"
            bp == "upper arms" -> "biceps"
            else -> ""
        }
    }

    fun compute(
        workouts: List<WorkoutLog>,
        nowMs: Long = System.currentTimeMillis(),
        exerciseMap: Map<String, ExerciseItem> = emptyMap()
    ): List<MuscleFatigueStatus> {
        val lastTrainedMs = mutableMapOf<String, Long>()
        val sets7d = mutableMapOf<String, Int>()
        val totalSets = mutableMapOf<String, Int>()

        val sevenDaysMs = 7L * 24L * 3_600_000L

        for (workout in workouts) {
            val endMs = resolveWorkoutTimestampMs(workout)
            val ageMs = (nowMs - endMs).coerceAtLeast(0L)
            val inLast7d = ageMs <= sevenDaysMs

            for (entry in workout.entries) {
                val workingSets = entry.sets.count { s ->
                    s.done && !s.isWarmup && s.setType != SetType.WARMUP
                }
                if (workingSets <= 0) continue

                val primaryKey = canonicalizeMuscle(entry.targetMuscle, entry.bodyPart)
                if (primaryKey.isNotEmpty()) {
                    val prev = lastTrainedMs[primaryKey]
                    if (prev == null || endMs > prev) {
                        lastTrainedMs[primaryKey] = endMs
                    }
                    totalSets[primaryKey] = (totalSets[primaryKey] ?: 0) + workingSets
                    if (inLast7d) {
                        sets7d[primaryKey] = (sets7d[primaryKey] ?: 0) + workingSets
                    }
                }

                // Credit secondary muscles with half working-set stimulus (rounded down, min 1 if >= 2 sets)
                val catalogItem = exerciseMap[entry.exerciseId]
                if (catalogItem != null && catalogItem.sec.isNotEmpty()) {
                    val credit = workingSets / 2
                    for (secRaw in catalogItem.sec) {
                        val secKey = canonicalizeMuscle(secRaw)
                        if (secKey.isNotEmpty() && secKey != primaryKey) {
                            if (credit > 0) {
                                val prev = lastTrainedMs[secKey]
                                if (prev == null || endMs > prev) {
                                    lastTrainedMs[secKey] = endMs
                                }
                                totalSets[secKey] = (totalSets[secKey] ?: 0) + credit
                                if (inLast7d) {
                                    sets7d[secKey] = (sets7d[secKey] ?: 0) + credit
                                }
                            }
                        }
                    }
                }
            }
        }

        val hasAnyWorkouts = workouts.isNotEmpty()

        return CANONICAL_MUSCLES.map { spec ->
            val lastMs = lastTrainedMs[spec.key]
            val hours = lastMs?.let { ((nowMs - it).coerceAtLeast(0L) / 3_600_000L).toInt() }
            val state = when {
                hours == null -> MuscleRecoveryState.DETRAINED
                hours < 48 -> MuscleRecoveryState.FATIGUED
                hours <= 240 -> MuscleRecoveryState.RECOVERED
                else -> MuscleRecoveryState.DETRAINED
            }
            val w7 = sets7d[spec.key] ?: 0
            val tot = totalSets[spec.key] ?: 0
            val zone = when {
                w7 < spec.mev -> VolumeLandmarkZone.BELOW_MEV
                w7 <= spec.mav -> VolumeLandmarkZone.MEV_TO_MAV
                w7 <= spec.mrv -> VolumeLandmarkZone.MAV_TO_MRV
                else -> VolumeLandmarkZone.ABOVE_MRV
            }
            val readiness = when {
                hours == null -> if (hasAnyWorkouts) 65 else 100
                hours < 48 -> (20 + (hours / 48.0 * 75.0)).roundToInt().coerceIn(20, 95)
                hours <= 240 -> 100
                else -> (100 - ((hours - 240) / 24.0 * 3.0)).roundToInt().coerceIn(55, 95)
            }
            MuscleFatigueStatus(
                muscleKey = spec.key,
                bodyPart = spec.bodyPart,
                state = state,
                hoursSinceLastTrained = hours,
                sets7d = w7,
                totalSets = tot,
                mevSets = spec.mev,
                mavSets = spec.mav,
                mrvSets = spec.mrv,
                zone = zone,
                readinessPct = readiness
            )
        }.sortedWith(
            compareBy<MuscleFatigueStatus>(
                {
                    when (it.state) {
                        MuscleRecoveryState.FATIGUED -> 0
                        MuscleRecoveryState.RECOVERED -> 1
                        MuscleRecoveryState.DETRAINED -> 2
                    }
                },
                { -it.sets7d },
                { it.hoursSinceLastTrained ?: Int.MAX_VALUE }
            )
        )
    }

    /**
     * Converts muscle fatigue statuses into a map consumable by [com.example.ui.components.BodyMapCanvas].
     * When the user has no workout logs yet, returns an empty map so the silhouette stays calm neutral.
     */
    fun toBodyMapStates(
        statuses: List<MuscleFatigueStatus>,
        hasAnyWorkouts: Boolean
    ): Map<String, MuscleHeatState> {
        if (!hasAnyWorkouts) return emptyMap()
        val map = mutableMapOf<String, MuscleHeatState>()
        for (s in statuses) {
            val heat = when (s.state) {
                MuscleRecoveryState.FATIGUED -> MuscleHeatState.RECOVERING
                MuscleRecoveryState.RECOVERED -> MuscleHeatState.PRIMARY
                MuscleRecoveryState.DETRAINED -> MuscleHeatState.DETRAINED
            }
            map[s.muscleKey] = heat
            // Also populate specific sub-keys used by BodyMapCanvas bellies
            when (s.muscleKey) {
                "pectorals" -> map["chest"] = heat
                "delts" -> map["shoulders"] = heat
                "quads" -> map["quadriceps"] = heat
                "abs" -> map["waist"] = heat
            }
        }
        return map
    }

    /**
     * Converts weekly set volume statuses into a Balance heatmap for BodyMapCanvas:
     * - >= MEV sets in 7d -> PRIMARY (balanced / optimal)
     * - 1..MEV-1 sets in 7d -> UPCOMING (under-dosed)
     * - 0 sets in 7d -> DETRAINED (needs attention)
     */
    fun toBalanceBodyMapStates(
        statuses: List<MuscleFatigueStatus>,
        hasAnyWorkouts: Boolean
    ): Map<String, MuscleHeatState> {
        if (!hasAnyWorkouts) return emptyMap()
        val map = mutableMapOf<String, MuscleHeatState>()
        for (s in statuses) {
            val heat = when {
                s.sets7d >= s.mevSets -> MuscleHeatState.PRIMARY
                s.sets7d > 0 -> MuscleHeatState.UPCOMING
                else -> MuscleHeatState.DETRAINED
            }
            map[s.muscleKey] = heat
            when (s.muscleKey) {
                "pectorals" -> map["chest"] = heat
                "delts" -> map["shoulders"] = heat
                "quads" -> map["quadriceps"] = heat
                "abs" -> map["waist"] = heat
            }
        }
        return map
    }

    /**
     * Returns (pushSets7d, pullSets7d, legsSets7d) for Push/Pull/Legs balance telemetry.
     */
    fun computePushPullLowerSummary(statuses: List<MuscleFatigueStatus>): Triple<Int, Int, Int> {
        val pushKeys = setOf("pectorals", "delts", "triceps")
        val pullKeys = setOf("lats", "upper back", "traps", "biceps", "forearms", "spine")
        val lowerKeys = setOf("quads", "hamstrings", "glutes", "calves")
        val push = statuses.filter { it.muscleKey in pushKeys }.sumOf { it.sets7d }
        val pull = statuses.filter { it.muscleKey in pullKeys }.sumOf { it.sets7d }
        val lower = statuses.filter { it.muscleKey in lowerKeys }.sumOf { it.sets7d }
        return Triple(push, pull, lower)
    }

    /**
     * Computes per-muscle best estimated 1RM (Strength mode), top lift name, 30-day sets,
     * and days since last trained across all logged workouts.
     */
    fun computeMuscleStrength(
        workouts: List<WorkoutLog>,
        nowMs: Long = System.currentTimeMillis()
    ): List<MuscleStrengthSummary> {
        val bestE1rm = mutableMapOf<String, Double>()
        val bestLift = mutableMapOf<String, String>()
        val sets30d = mutableMapOf<String, Int>()
        val lastMsMap = mutableMapOf<String, Long>()
        val thirtyDaysMs = 30L * 24L * 3_600_000L

        for (workout in workouts) {
            val endMs = resolveWorkoutTimestampMs(workout)
            val in30d = (nowMs - endMs).coerceAtLeast(0L) <= thirtyDaysMs
            for (entry in workout.entries) {
                val key = canonicalizeMuscle(entry.targetMuscle, entry.bodyPart)
                if (key.isEmpty()) continue
                val workSets = entry.sets.filter { it.done && !it.isWarmup && it.setType != SetType.WARMUP }
                if (workSets.isEmpty()) continue
                val prevMs = lastMsMap[key]
                if (prevMs == null || endMs > prevMs) lastMsMap[key] = endMs
                if (in30d) sets30d[key] = (sets30d[key] ?: 0) + workSets.size

                for (s in workSets) {
                    if (s.weightKg > 0.0 && s.reps > 0) {
                        val e1rm = ProgressionEngine.estimateE1rm(s.weightKg, s.reps)
                        if (e1rm > (bestE1rm[key] ?: 0.0)) {
                            bestE1rm[key] = e1rm
                            bestLift[key] = entry.exerciseName
                        }
                    }
                }
            }
        }

        val peak = bestE1rm.values.maxOrNull()?.takeIf { it > 0.0 } ?: 1.0
        return CANONICAL_MUSCLES.map { spec ->
            val e1rm = bestE1rm[spec.key] ?: 0.0
            val days = lastMsMap[spec.key]?.let { ((nowMs - it).coerceAtLeast(0L) / (24L * 3_600_000L)).toInt() }
            val tier = when {
                e1rm <= 0.0 -> 0
                e1rm / peak >= 0.65 -> 3
                e1rm / peak >= 0.30 -> 2
                else -> 1
            }
            MuscleStrengthSummary(
                muscleKey = spec.key,
                bodyPart = spec.bodyPart,
                bestE1rmKg = e1rm,
                bestLiftName = bestLift[spec.key] ?: "",
                sets30d = sets30d[spec.key] ?: 0,
                daysSinceTrained = days,
                tier = tier
            )
        }.sortedWith(compareByDescending<MuscleStrengthSummary> { it.bestE1rmKg }.thenByDescending { it.sets30d })
    }

    fun toStrengthBodyMapStates(
        strengths: List<MuscleStrengthSummary>
    ): Map<String, MuscleHeatState> {
        val map = mutableMapOf<String, MuscleHeatState>()
        for (s in strengths) {
            val heat = when (s.tier) {
                3 -> MuscleHeatState.PRIMARY
                2 -> MuscleHeatState.UPCOMING
                1 -> MuscleHeatState.RECOVERING
                else -> continue
            }
            map[s.muscleKey] = heat
            when (s.muscleKey) {
                "pectorals" -> map["chest"] = heat
                "delts" -> map["shoulders"] = heat
                "quads" -> map["quadriceps"] = heat
                "abs" -> map["waist"] = heat
            }
        }
        return map
    }

    /**
     * Computes a 7-day rolling moving average for chronological (oldest -> newest) body-weight entries.
     * For each entry date D, averages all logged weights with dates in [D - 6 days, D].
     */
    fun computeSevenDayMovingAverage(
        chronologicalEntries: List<BodyWeightEntry>
    ): List<Pair<String, Double>> {
        if (chronologicalEntries.isEmpty()) return emptyList()
        val parsed = chronologicalEntries.map { entry ->
            val date = runCatching { LocalDate.parse(entry.dateIso) }.getOrNull()
            Triple(entry.dateIso, date, entry.weightKg)
        }
        return parsed.mapIndexed { idx, (iso, date, _) ->
            val avg = if (date != null) {
                val windowStart = date.minusDays(6)
                val inWindow = parsed.filter { (_, d, _) ->
                    d != null && !d.isBefore(windowStart) && !d.isAfter(date)
                }
                if (inWindow.isNotEmpty()) inWindow.map { it.third }.average() else parsed[idx].third
            } else {
                val startIdx = (idx - 6).coerceAtLeast(0)
                parsed.subList(startIdx, idx + 1).map { it.third }.average()
            }
            iso to avg
        }
    }

    private fun resolveWorkoutTimestampMs(workout: WorkoutLog): Long {
        if (workout.endTimeMs > 0L) return workout.endTimeMs
        if (workout.startTimeMs > 0L) return workout.startTimeMs
        return runCatching {
            LocalDate.parse(workout.dateIso)
                .atTime(12, 0)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.getOrDefault(0L)
    }
}
