package com.example.domain

import com.example.data.model.ExerciseItem
import com.example.data.model.WorkoutLog

enum class StrengthTier(
    val rankIndex: Int,
    val labelEn: String,
    val labelEs: String
) {
    UNRATED(0, "Unrated", "Sin datos"),
    NOVICE(1, "Novice", "Novato"),
    BEGINNER(2, "Beginner", "Principiante"),
    INTERMEDIATE(3, "Intermediate", "Intermedio"),
    ADVANCED(4, "Advanced", "Avanzado"),
    ELITE(5, "Elite", "Élite");

    fun label(isEs: Boolean): String = if (isEs) labelEs else labelEn
}

data class LiftStandardResult(
    val id: String,
    val nameEn: String,
    val nameEs: String,
    val bestE1rmKg: Double,
    val bwRatio: Double,
    val tier: StrengthTier,
    val nextTierRatio: Double?,
    val progressToNext: Float
)

data class StructuralBalanceCheck(
    val titleEn: String,
    val titleEs: String,
    val ratioLabel: String,
    val isBalanced: Boolean,
    val adviceEn: String,
    val adviceEs: String
)

data class StrengthProfileSummary(
    val bodyWeightKg: Double,
    val overallTier: StrengthTier,
    val lifts: List<LiftStandardResult>,
    val balances: List<StructuralBalanceCheck>
)

/**
 * Evaluates relative strength levels (Novice -> Elite based on bodyweight ratios)
 * and structural balance ratios (Push vs Pull, Squat vs Deadlift) matching openGym's
 * Strength Levels feature.
 */
object StrengthStandardsEngine {

    private data class StandardSpec(
        val id: String,
        val nameEn: String,
        val nameEs: String,
        val keywords: List<String>,
        val exclude: List<String> = emptyList(),
        // Thresholds for Beginner, Intermediate, Advanced, Elite (BW multipliers)
        val thresholds: List<Double>
    )

    private val SPECS = listOf(
        StandardSpec(
            id = "squat",
            nameEn = "Squat",
            nameEs = "Sentadilla",
            keywords = listOf("squat", "sentadilla"),
            exclude = listOf("split", "bulgarian", "pistol", "jump", "bodyweight", "goblet"),
            thresholds = listOf(0.85, 1.25, 1.75, 2.25)
        ),
        StandardSpec(
            id = "bench",
            nameEn = "Bench Press",
            nameEs = "Press de banca",
            keywords = listOf("bench press", "press de banca", "chest press"),
            exclude = listOf("incline", "decline", "close grip"),
            thresholds = listOf(0.65, 1.00, 1.35, 1.75)
        ),
        StandardSpec(
            id = "deadlift",
            nameEn = "Deadlift",
            nameEs = "Peso muerto",
            keywords = listOf("deadlift", "peso muerto"),
            exclude = listOf("romanian", "stiff", "single leg"),
            thresholds = listOf(1.05, 1.50, 2.00, 2.50)
        ),
        StandardSpec(
            id = "ohp",
            nameEn = "Overhead Press",
            nameEs = "Press militar",
            keywords = listOf("overhead press", "military press", "shoulder press", "press militar"),
            exclude = listOf("landmine"),
            thresholds = listOf(0.45, 0.65, 0.90, 1.15)
        ),
        StandardSpec(
            id = "row",
            nameEn = "Barbell Row",
            nameEs = "Remo con barra",
            keywords = listOf("barbell row", "bent over row", "pendlay row", "seated row", "remo con barra", "remo"),
            exclude = listOf("upright", "rowing machine", "ergometer"),
            thresholds = listOf(0.55, 0.85, 1.15, 1.45)
        )
    )

    fun evaluate(
        workouts: List<WorkoutLog>,
        exerciseMap: Map<String, ExerciseItem>,
        bodyWeightKg: Double
    ): StrengthProfileSummary {
        val safeBw = bodyWeightKg.coerceIn(35.0, 220.0)

        val bestBySpec = mutableMapOf<String, Double>()
        for (w in workouts) {
            for (entry in w.entries) {
                val ex = exerciseMap[entry.exerciseId]
                val name = ((ex?.n ?: entry.exerciseName) + " " + entry.exerciseName).lowercase()
                val matchedSpec = SPECS.firstOrNull { spec ->
                    spec.keywords.any { kw -> name.contains(kw) } &&
                        spec.exclude.none { exKw -> name.contains(exKw) }
                } ?: continue

                for (s in entry.sets) {
                    if (!s.done || s.isWarmup || s.weightKg <= 0.0 || s.reps <= 0) continue
                    val e1rm = ProgressionEngine.estimateE1rm(s.weightKg, s.reps)
                    val cur = bestBySpec[matchedSpec.id] ?: 0.0
                    if (e1rm > cur) bestBySpec[matchedSpec.id] = e1rm
                }
            }
        }

        val lifts = SPECS.map { spec ->
            val e1rm = bestBySpec[spec.id] ?: 0.0
            if (e1rm <= 0.0) {
                LiftStandardResult(
                    id = spec.id,
                    nameEn = spec.nameEn,
                    nameEs = spec.nameEs,
                    bestE1rmKg = 0.0,
                    bwRatio = 0.0,
                    tier = StrengthTier.UNRATED,
                    nextTierRatio = spec.thresholds[0],
                    progressToNext = 0f
                )
            } else {
                val ratio = e1rm / safeBw
                val (tier, low, high) = classify(ratio, spec.thresholds)
                val progress = if (high == null) {
                    1f
                } else {
                    ((ratio - low) / (high - low).coerceAtLeast(0.01)).toFloat().coerceIn(0f, 1f)
                }
                LiftStandardResult(
                    id = spec.id,
                    nameEn = spec.nameEn,
                    nameEs = spec.nameEs,
                    bestE1rmKg = e1rm,
                    bwRatio = ratio,
                    tier = tier,
                    nextTierRatio = high,
                    progressToNext = progress
                )
            }
        }

        val rated = lifts.filter { it.tier != StrengthTier.UNRATED }
        val overallTier = if (rated.isEmpty()) {
            StrengthTier.UNRATED
        } else {
            val avgRank = rated.map { it.tier.rankIndex }.average()
            StrengthTier.entries.minByOrNull { kotlin.math.abs(it.rankIndex - avgRank) } ?: StrengthTier.NOVICE
        }

        val balances = mutableListOf<StructuralBalanceCheck>()
        val bench = bestBySpec["bench"] ?: 0.0
        val row = bestBySpec["row"] ?: 0.0
        if (bench > 0.0 && row > 0.0) {
            val ratio = row / bench
            val balanced = ratio in 0.78..1.15
            balances.add(
                StructuralBalanceCheck(
                    titleEn = "Pull : Push Balance",
                    titleEs = "Balance Tirón : Empuje",
                    ratioLabel = String.format(java.util.Locale.US, "%.0f%%", ratio * 100.0),
                    isBalanced = balanced,
                    adviceEn = when {
                        ratio < 0.78 -> "Add more rowing volume to protect shoulders (target ~85–100% of Bench)."
                        ratio > 1.15 -> "Strong upper back! Pushing strength has room to climb."
                        else -> "Healthy upper-body push/pull symmetry."
                    },
                    adviceEs = when {
                        ratio < 0.78 -> "Añade más volumen de remo para cuidar los hombros (meta ~85–100% de Banca)."
                        ratio > 1.15 -> "¡Espalda muy fuerte! Tu empuje tiene margen para subir."
                        else -> "Simetría saludable entre empuje y tirón."
                    }
                )
            )
        }

        val squat = bestBySpec["squat"] ?: 0.0
        val deadlift = bestBySpec["deadlift"] ?: 0.0
        if (squat > 0.0 && deadlift > 0.0) {
            val ratio = squat / deadlift
            val balanced = ratio in 0.70..0.95
            balances.add(
                StructuralBalanceCheck(
                    titleEn = "Squat : Deadlift Ratio",
                    titleEs = "Ratio Sentadilla : Peso Muerto",
                    ratioLabel = String.format(java.util.Locale.US, "%.0f%%", ratio * 100.0),
                    isBalanced = balanced,
                    adviceEn = when {
                        ratio < 0.70 -> "Posterior chain leads; prioritize quad & squat volume."
                        ratio > 0.95 -> "Quads lead; extra hinge/hamstring work will balance your lower body."
                        else -> "Balanced quad-to-posterior-chain strength (ideal ~75–88%)."
                    },
                    adviceEs = when {
                        ratio < 0.70 -> "Cadena posterior dominante; prioriza cuádriceps y sentadilla."
                        ratio > 0.95 -> "Cuádriceps dominantes; añade más bisagra de cadera e isquios."
                        else -> "Buen equilibrio entre cuádriceps y cadena posterior (ideal ~75–88%)."
                    }
                )
            )
        }

        return StrengthProfileSummary(
            bodyWeightKg = safeBw,
            overallTier = overallTier,
            lifts = lifts,
            balances = balances
        )
    }

    private fun classify(ratio: Double, t: List<Double>): Triple<StrengthTier, Double, Double?> = when {
        ratio < t[0] -> Triple(StrengthTier.NOVICE, 0.0, t[0])
        ratio < t[1] -> Triple(StrengthTier.BEGINNER, t[0], t[1])
        ratio < t[2] -> Triple(StrengthTier.INTERMEDIATE, t[1], t[2])
        ratio < t[3] -> Triple(StrengthTier.ADVANCED, t[2], t[3])
        else -> Triple(StrengthTier.ELITE, t[3], null)
    }
}
