package com.example.domain

import com.example.data.model.BodyWeightEntry
import com.example.data.model.FreezePolicy
import com.example.data.model.UserSettings
import com.example.data.model.WorkoutLog
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import kotlin.math.roundToInt

data class WeekStreakInfo(
    val current: Int,
    val best: Int,
    val freezes: Int,
    val maxFreezes: Int,
    val thisWeekDone: Boolean,
    val badges: List<Int>,
    val nextBadge: Int?,
    val toNextFreeze: Int,
    val level: Int,
    val pointsToNextLevel: Int,
    val levelProgress: Float,
    val freezeUsedWeeks: Set<LocalDate> = emptySet(),
    val trainedWeeks: Set<LocalDate> = emptySet(),
    val savedByFreezeThisStreak: Boolean = false
)

data class ChallengeProgress(
    val id: String,
    val title: String,
    val currentLabel: String,
    val targetLabel: String,
    val progress: Float,
    val completed: Boolean
)

data class MuscleSummary(
    val muscle: String,
    val bodyPart: String,
    val sets7d: Int,
    val sets72h: Int,
    val totalSets: Int,
    val totalVolumeKg: Double,
    val daysSinceLast: Int?
)

data class RecoveryInsight(
    val headline: String,
    val subtitle: String,
    val targetBodyPart: String
)

object StreakAndStatsCalculator {
    private val STREAK_BADGES = listOf(4, 12, 26, 52, 104)
    private const val FREEZE_EVERY = 4

    fun weekKeyOf(date: LocalDate, weekStart: Int): LocalDate {
        val startDay = if (weekStart == 7) DayOfWeek.SUNDAY else DayOfWeek.MONDAY
        return date.with(TemporalAdjusters.previousOrSame(startDay))
    }

    fun computeWeekStreak(
        workouts: List<WorkoutLog>,
        today: LocalDate,
        weekStart: Int,
        freezePolicy: FreezePolicy = FreezePolicy.GENEROUS
    ): WeekStreakInfo {
        val maxFreezes = freezePolicy.maxFreezes
        val curWeek = weekKeyOf(today, weekStart)
        val trainedWeeks = workouts.mapNotNull {
            runCatching { LocalDate.parse(it.dateIso) }.getOrNull()
        }.map { weekKeyOf(it, weekStart) }
            .filter { !it.isAfter(curWeek) }
            .toSortedSet()

        val totalWorkouts = workouts.size
        val totalXp = totalWorkouts * 25 + workouts.sumOf { it.totalSets } * 2
        val level = (totalXp / 200) + 1
        val xpInLevel = totalXp % 200
        val pointsToNext = 200 - xpInLevel
        val levelProgress = xpInLevel / 200f

        if (trainedWeeks.isEmpty()) {
            return WeekStreakInfo(
                current = 0,
                best = 0,
                freezes = 0,
                maxFreezes = maxFreezes,
                thisWeekDone = false,
                badges = emptyList(),
                nextBadge = STREAK_BADGES.first(),
                toNextFreeze = if (maxFreezes > 0) FREEZE_EVERY else 0,
                level = level,
                pointsToNextLevel = pointsToNext,
                levelProgress = levelProgress
            )
        }

        var wk = trainedWeeks.first()
        var run = 0
        var best = 0
        var freezes = 0
        var earned = 0
        val freezeWeeks = mutableSetOf<LocalDate>()
        var usedFreezeInCurrentRun = false

        while (!wk.isAfter(curWeek)) {
            if (wk in trainedWeeks) {
                run++
                earned++
                if (maxFreezes > 0 && earned % FREEZE_EVERY == 0 && freezes < maxFreezes) {
                    freezes++
                }
            } else if (wk != curWeek) {
                if (freezes > 0) {
                    freezes--
                    freezeWeeks.add(wk)
                    usedFreezeInCurrentRun = true
                } else {
                    run = 0
                    earned = 0
                    freezes = 0
                    usedFreezeInCurrentRun = false
                }
            }
            if (run > best) best = run
            wk = wk.plusWeeks(1)
        }

        val nextFreeze = if (maxFreezes == 0 || freezes >= maxFreezes) 0 else FREEZE_EVERY - (earned % FREEZE_EVERY)
        return WeekStreakInfo(
            current = run,
            best = best,
            freezes = freezes,
            maxFreezes = maxFreezes,
            thisWeekDone = curWeek in trainedWeeks,
            badges = STREAK_BADGES.filter { best >= it },
            nextBadge = STREAK_BADGES.firstOrNull { best < it },
            toNextFreeze = nextFreeze,
            level = level,
            pointsToNextLevel = pointsToNext,
            levelProgress = levelProgress,
            freezeUsedWeeks = freezeWeeks,
            trainedWeeks = trainedWeeks,
            savedByFreezeThisStreak = usedFreezeInCurrentRun && run > 0
        )
    }

    fun computeMonthlyChallenges(
        workouts: List<WorkoutLog>,
        bodyWeights: List<BodyWeightEntry>,
        settings: UserSettings,
        today: LocalDate,
        isEs: Boolean = false
    ): List<ChallengeProgress> {
        val monthPrefix = today.toString().substring(0, 7)
        val monthWorkouts = workouts.filter { it.dateIso.startsWith(monthPrefix) }
        val monthVolumeKg = monthWorkouts.sumOf { it.totalVolumeKg }
        val monthWeighIns = bodyWeights.count { it.dateIso.startsWith(monthPrefix) }

        val wTarget = settings.monthlyWorkoutTarget.coerceAtLeast(1)
        val vTargetKg = settings.monthlyVolumeTargetKg.coerceAtLeast(1000.0)
        val bTarget = settings.monthlyWeighInTarget.coerceAtLeast(1)
        val vLabel = UnitFormatter.formatTonnesOrTons(vTargetKg, settings.unit)

        return listOf(
            ChallengeProgress(
                id = "workouts",
                title = if (isEs) "$wTarget entrenamientos este mes" else "$wTarget workouts this month",
                currentLabel = "${monthWorkouts.size}",
                targetLabel = "$wTarget",
                progress = (monthWorkouts.size.toFloat() / wTarget).coerceIn(0f, 1f),
                completed = monthWorkouts.size >= wTarget
            ),
            ChallengeProgress(
                id = "volume",
                title = if (isEs) "Levantar $vLabel este mes" else "Lift $vLabel this month",
                currentLabel = UnitFormatter.formatTonnesOrTons(monthVolumeKg, settings.unit),
                targetLabel = vLabel,
                progress = (monthVolumeKg / vTargetKg).toFloat().coerceIn(0f, 1f),
                completed = monthVolumeKg >= vTargetKg
            ),
            ChallengeProgress(
                id = "weighins",
                title = if (isEs) "Registrar tu peso $bTarget días" else "Log your weight on $bTarget days",
                currentLabel = "$monthWeighIns",
                targetLabel = "$bTarget",
                progress = (monthWeighIns.toFloat() / bTarget).coerceIn(0f, 1f),
                completed = monthWeighIns >= bTarget
            )
        )
    }

    fun computeMuscleSummaries(
        workouts: List<WorkoutLog>,
        today: LocalDate
    ): List<MuscleSummary> {
        val statsMap = mutableMapOf<String, MutableMuscleAcc>()
        for (log in workouts) {
            val d = runCatching { LocalDate.parse(log.dateIso) }.getOrNull() ?: continue
            val daysAgo = ChronoUnit.DAYS.between(d, today).toInt().coerceAtLeast(0)
            for (entry in log.entries) {
                val workSets = entry.sets.filter { it.done && !it.isWarmup }
                if (workSets.isEmpty()) continue
                val key = entry.targetMuscle.lowercase().ifBlank { entry.bodyPart.lowercase() }
                val acc = statsMap.getOrPut(key) {
                    MutableMuscleAcc(key, entry.bodyPart.lowercase())
                }
                acc.totalSets += workSets.size
                acc.totalVolumeKg += workSets.sumOf { it.weightKg * it.reps }
                if (daysAgo <= 7) acc.sets7d += workSets.size
                if (daysAgo <= 3) acc.sets72h += workSets.size
                if (acc.minDaysSince == null || daysAgo < acc.minDaysSince!!) {
                    acc.minDaysSince = daysAgo
                }
            }
        }
        return statsMap.values.map {
            MuscleSummary(
                muscle = it.muscle,
                bodyPart = it.bodyPart,
                sets7d = it.sets7d,
                sets72h = it.sets72h,
                totalSets = it.totalSets,
                totalVolumeKg = it.totalVolumeKg,
                daysSinceLast = it.minDaysSince
            )
        }.sortedByDescending { it.sets7d }
    }

    fun computeRecoveryInsight(
        workouts: List<WorkoutLog>,
        today: LocalDate,
        todayRoutineBodyParts: Set<String>,
        isEs: Boolean = false
    ): RecoveryInsight? {
        if (workouts.isEmpty()) return null
        val summaries = computeMuscleSummaries(workouts, today)
        val majorParts = listOf("back", "chest", "upper legs", "shoulders", "upper arms")
        val lastByPart = majorParts.associateWith { part ->
            summaries.filter { it.bodyPart == part }.mapNotNull { it.daysSinceLast }.minOrNull()
        }
        val overdue = lastByPart.entries
            .filter { it.value != null && it.value!! >= 6 }
            .maxByOrNull { it.value!! }
            ?: return null

        val partLabel = if (isEs) {
            when (overdue.key) {
                "back" -> "espalda"
                "chest" -> "pecho"
                "upper legs" -> "piernas"
                "shoulders" -> "hombros"
                "upper arms" -> "brazos"
                else -> overdue.key
            }
        } else {
            when (overdue.key) {
                "upper legs" -> "legs"
                "upper arms" -> "arms"
                else -> overdue.key
            }
        }
        val coveredToday = overdue.key in todayRoutineBodyParts
        return if (isEs) {
            RecoveryInsight(
                headline = "Tu grupo de $partLabel lleva ${overdue.value} días sin trabajar.",
                subtitle = if (coveredToday) "El plan de hoy ya lo cubre." else "Considera entrenarlo en la próxima sesión.",
                targetBodyPart = overdue.key
            )
        } else {
            RecoveryInsight(
                headline = "Your $partLabel hasn't had any work in ${overdue.value} days.",
                subtitle = if (coveredToday) "Today's plan takes care of that." else "Consider hitting $partLabel next session.",
                targetBodyPart = overdue.key
            )
        }
    }

    fun funWeightComparison(totalKg: Double, isEs: Boolean = false): String {
        val us = java.util.Locale.US
        return if (isEs) {
            when {
                totalKg <= 0.0 -> "Registra tu primera serie para empezar a sumar."
                totalKg < 500.0 -> "Aprox. ${(totalKg / 20.0).coerceAtLeast(1.0).roundToInt()}× barras olímpicas."
                totalKg < 2_500.0 -> "Aprox. ${String.format(us, "%.1f", totalKg / 350.0)}× un piano de cola."
                totalKg < 15_000.0 -> "Aprox. ${String.format(us, "%.1f", totalKg / 1500.0)}× un auto compacto."
                totalKg < 100_000.0 -> "Aprox. ${String.format(us, "%.1f", totalKg / 6000.0)}× un elefante africano."
                else -> "Aprox. ${String.format(us, "%.1f", totalKg / 140_000.0)}× una ballena azul."
            }
        } else {
            when {
                totalKg <= 0.0 -> "Log your first set to start counting."
                totalKg < 500.0 -> "About ${(totalKg / 20.0).coerceAtLeast(1.0).roundToInt()}× Olympic barbells."
                totalKg < 2_500.0 -> "About ${String.format(us, "%.1f", totalKg / 350.0)}× a grand piano."
                totalKg < 15_000.0 -> "About ${String.format(us, "%.1f", totalKg / 1500.0)}× a compact car."
                totalKg < 100_000.0 -> "About ${String.format(us, "%.1f", totalKg / 6000.0)}× an African elephant."
                else -> "About ${String.format(us, "%.1f", totalKg / 140_000.0)}× a blue whale."
            }
        }
    }

    private data class MutableMuscleAcc(
        val muscle: String,
        val bodyPart: String,
        var sets7d: Int = 0,
        var sets72h: Int = 0,
        var totalSets: Int = 0,
        var totalVolumeKg: Double = 0.0,
        var minDaysSince: Int? = null
    )
}
