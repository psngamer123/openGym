package com.example.domain

import com.example.data.model.ExerciseItem

data class ExerciseVariationPath(
    val ladderTitle: String,
    val steps: List<ExerciseItem>,
    val currentIndex: Int,
    val easierOption: ExerciseItem?,
    val harderOption: ExerciseItem?
)

object ExerciseProgressionCatalog {

    private data class LadderDef(
        val title: String,
        val titleEs: String,
        val ids: List<String> // ordered easiest -> hardest
    )

    private val curatedLadders = listOf(
        LadderDef(
            title = "Push-Up Progression",
            titleEs = "Progresión de Flexiones",
            ids = listOf("0493", "3211", "0662", "0279", "0283", "3294")
        ),
        LadderDef(
            title = "Close-Grip / Triceps Push-Up",
            titleEs = "Flexiones Cerradas / Tríceps",
            ids = listOf("0493", "2398", "0259", "1174", "0283")
        ),
        LadderDef(
            title = "Pull-Up Progression",
            titleEs = "Progresión de Dominadas",
            ids = listOf("2300", "0499", "0970", "0017", "1326", "0652")
        ),
        LadderDef(
            title = "Dip Progression",
            titleEs = "Progresión de Fondos",
            ids = listOf("0129", "0019", "3387", "0251")
        ),
        LadderDef(
            title = "Squat Progression",
            titleEs = "Progresión de Sentadilla",
            ids = listOf("1197", "0781", "1760", "3743", "2984", "0043")
        ),
        LadderDef(
            title = "Vertical Push / Pike Progression",
            titleEs = "Progresión de Empuje Vertical",
            ids = listOf("2831", "2921", "0426", "0047")
        ),
        LadderDef(
            title = "Core Leg Raise Progression",
            titleEs = "Progresión de Elevación de Piernas",
            ids = listOf("1163", "0011", "0472")
        ),
        LadderDef(
            title = "Plank Progression",
            titleEs = "Progresión de Plancha",
            ids = listOf("3239", "0463", "0464", "2135")
        ),
        LadderDef(
            title = "Hip Hinge Progression",
            titleEs = "Progresión de Bisagra de Cadera",
            ids = listOf("2471", "0726", "0085", "0032")
        ),
        LadderDef(
            title = "Horizontal Press Progression",
            titleEs = "Progresión de Empuje Horizontal",
            ids = listOf("0493", "3211", "0662", "0025")
        )
    )

    fun getVariationPath(
        exercise: ExerciseItem,
        exerciseMap: Map<String, ExerciseItem>,
        allExercises: List<ExerciseItem>,
        isEs: Boolean = false
    ): ExerciseVariationPath {
        // 1. Custom exercise explicit links
        val customEasier = exercise.easierId?.let { exerciseMap[it] }
        val customHarder = exercise.harderId?.let { exerciseMap[it] }
        if (customEasier != null || customHarder != null) {
            val steps = listOfNotNull(customEasier, exercise, customHarder)
            val idx = steps.indexOfFirst { it.id == exercise.id }.coerceAtLeast(0)
            return ExerciseVariationPath(
                ladderTitle = if (isEs) "Progresión personalizada" else "Custom Progression",
                steps = steps,
                currentIndex = idx,
                easierOption = customEasier,
                harderOption = customHarder
            )
        }

        // 2. Curated ladder lookup
        val curated = curatedLadders.firstOrNull { exercise.id in it.ids }
        if (curated != null) {
            val resolved = curated.ids.mapNotNull { exerciseMap[it] }
            val idx = resolved.indexOfFirst { it.id == exercise.id }
            if (idx >= 0 && resolved.size >= 2) {
                return ExerciseVariationPath(
                    ladderTitle = if (isEs) curated.titleEs else curated.title,
                    steps = resolved,
                    currentIndex = idx,
                    easierOption = resolved.getOrNull(idx - 1),
                    harderOption = resolved.getOrNull(idx + 1)
                )
            }
        }

        // 3. Smart similarity fallback from the 5,632-exercise catalog
        val curScore = difficultyScore(exercise)
        val sameTarget = allExercises.filter {
            it.id != exercise.id &&
                (it.tg.equals(exercise.tg, ignoreCase = true) ||
                    (it.bp.equals(exercise.bp, ignoreCase = true) && sharesMovementRoot(exercise.n, it.n)))
        }

        val easier = sameTarget
            .filter { difficultyScore(it) < curScore }
            .sortedWith(
                compareByDescending<ExerciseItem> { sharesMovementRoot(exercise.n, it.n) }
                    .thenByDescending { it.tg.equals(exercise.tg, ignoreCase = true) }
                    .thenByDescending { difficultyScore(it) }
            )
            .firstOrNull()

        val harder = sameTarget
            .filter { difficultyScore(it) > curScore }
            .sortedWith(
                compareByDescending<ExerciseItem> { sharesMovementRoot(exercise.n, it.n) }
                    .thenByDescending { it.tg.equals(exercise.tg, ignoreCase = true) }
                    .thenBy { difficultyScore(it) }
            )
            .firstOrNull()

        val steps = listOfNotNull(easier, exercise, harder)
        val idx = steps.indexOfFirst { it.id == exercise.id }.coerceAtLeast(0)
        return ExerciseVariationPath(
            ladderTitle = if (isEs) "Alternativas sugeridas" else "Suggested Alternatives",
            steps = steps,
            currentIndex = idx,
            easierOption = easier,
            harderOption = harder
        )
    }

    fun getEasierCandidates(
        exercise: ExerciseItem,
        exerciseMap: Map<String, ExerciseItem>,
        allExercises: List<ExerciseItem>,
        limit: Int = 6
    ): List<ExerciseItem> {
        val path = getVariationPath(exercise, exerciseMap, allExercises)
        val curatedEasier = path.steps.take(path.currentIndex).reversed()
        val curScore = difficultyScore(exercise)
        val smart = allExercises.filter {
            it.id != exercise.id &&
                it.id !in curatedEasier.map { c -> c.id } &&
                (it.tg.equals(exercise.tg, ignoreCase = true) || it.bp.equals(exercise.bp, ignoreCase = true)) &&
                difficultyScore(it) < curScore
        }.sortedWith(
            compareByDescending<ExerciseItem> { sharesMovementRoot(exercise.n, it.n) }
                .thenByDescending { it.tg.equals(exercise.tg, ignoreCase = true) }
                .thenByDescending { difficultyScore(it) }
        )
        return (curatedEasier + smart).distinctBy { it.id }.take(limit)
    }

    fun getHarderCandidates(
        exercise: ExerciseItem,
        exerciseMap: Map<String, ExerciseItem>,
        allExercises: List<ExerciseItem>,
        limit: Int = 6
    ): List<ExerciseItem> {
        val path = getVariationPath(exercise, exerciseMap, allExercises)
        val curatedHarder = if (path.currentIndex + 1 < path.steps.size) {
            path.steps.drop(path.currentIndex + 1)
        } else emptyList()
        val curScore = difficultyScore(exercise)
        val smart = allExercises.filter {
            it.id != exercise.id &&
                it.id !in curatedHarder.map { c -> c.id } &&
                (it.tg.equals(exercise.tg, ignoreCase = true) || it.bp.equals(exercise.bp, ignoreCase = true)) &&
                difficultyScore(it) > curScore
        }.sortedWith(
            compareByDescending<ExerciseItem> { sharesMovementRoot(exercise.n, it.n) }
                .thenByDescending { it.tg.equals(exercise.tg, ignoreCase = true) }
                .thenBy { difficultyScore(it) }
        )
        return (curatedHarder + smart).distinctBy { it.id }.take(limit)
    }

    fun difficultyScore(ex: ExerciseItem): Int {
        val name = ex.n.lowercase()
        val eq = ex.eq.lowercase()
        var score = 50
        if ("wall" in name) score -= 25
        if ("incline" in name && "push" in name) score -= 20
        if ("knee" in name || "kneeling" in name || "on knees" in name || "bent knee" in name) score -= 18
        if ("assisted" in name || eq == "assisted" || eq == "leverage machine") score -= 16
        if ("modified" in name || "chair" in name || "bench dip" in name || "box" in name && "squat" in name) score -= 12
        if ("lying" in name && "leg raise" in name) score -= 12
        if (eq == "band" || "band" in name) score -= 8
        if (eq == "cable" || eq == "smith machine") score -= 4
        if (eq == "dumbbell") score += 4
        if (eq == "kettlebell") score += 6
        if (eq == "barbell" || eq == "olympic barbell") score += 12
        if ("decline" in name) score += 10
        if ("diamond" in name || "bulgarian" in name) score += 14
        if ("weighted" in name || eq == "weighted") score += 16
        if ("archer" in name || "pistol" in name || "one arm" in name || "single leg" in name || "clap" in name || "jump" in name) score += 20
        return score
    }

    private fun sharesMovementRoot(a: String, b: String): Boolean {
        val roots = listOf("push-up", "push up", "pull-up", "chin-up", "row", "squat", "lunge", "press", "curl", "dip", "plank", "deadlift", "raise", "bridge", "fly", "crunch")
        val la = a.lowercase()
        val lb = b.lowercase()
        return roots.any { it in la && it in lb }
    }
}
