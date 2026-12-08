package com.example.domain

import com.example.data.model.ExerciseItem
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID

/**
 * Parses natural "one exercise per line" workout notes into a WorkoutLog.
 * Examples:
 * - "Press banca 80x8, 80x8, 75x10"
 * - "Flexiones de rodillas 3x12"
 * - "Plancha 60s, 45s"
 * - "Barbell Squat 3x5 100kg"
 */
object QuickLogParser {

    private val spanishAliases = mapOf(
        "press banca" to "barbell bench press",
        "press de banca" to "barbell bench press",
        "sentadilla" to "squat",
        "peso muerto" to "deadlift",
        "dominadas" to "pull-up",
        "flexiones de rodillas" to "kneeling push-up",
        "flexiones de rodilla" to "kneeling push-up",
        "flexiones inclinadas" to "incline push-up",
        "flexiones" to "push-up",
        "fondos" to "dip",
        "plancha" to "front plank",
        "press militar" to "shoulder press",
        "remo" to "row",
        "curl" to "curl",
        "zancadas" to "lunge"
    )

    fun parse(
        rawNotes: String,
        dateIso: String,
        routineName: String,
        allExercises: List<ExerciseItem>,
        defaultUnit: WeightUnit
    ): WorkoutLog? {
        val lines = rawNotes.lines().map { it.trim() }.filter { it.isNotBlank() }
        if (lines.isEmpty()) return null

        val entries = mutableListOf<LoggedExercise>()
        for (line in lines) {
            val parsed = parseLine(line, allExercises, defaultUnit) ?: continue
            entries.add(parsed)
        }
        if (entries.isEmpty()) return null

        val dayMs = runCatching {
            LocalDate.parse(dateIso).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrDefault(System.currentTimeMillis())

        val totalVol = entries.sumOf { e -> e.sets.sumOf { it.weightKg * it.reps } }
        val totalSets = entries.sumOf { e -> e.sets.size }

        return WorkoutLog(
            id = "qlog_${UUID.randomUUID().toString().take(8)}",
            dateIso = dateIso,
            startTimeMs = dayMs,
            endTimeMs = dayMs + 2_700_000L,
            routineId = null,
            routineName = routineName.ifBlank { "Quick Log" },
            entries = entries,
            totalVolumeKg = totalVol,
            totalSets = totalSets,
            notes = "Quick Log"
        )
    }

    private fun parseLine(
        line: String,
        allExercises: List<ExerciseItem>,
        defaultUnit: WeightUnit
    ): LoggedExercise? {
        // Split exercise name from trailing set specifiers at first digit token
        val firstDigitIdx = line.indexOfFirst { it.isDigit() }
        val rawName = if (firstDigitIdx > 0) line.substring(0, firstDigitIdx).trim(' ', ':', '-', '@') else line.trim()
        val tail = if (firstDigitIdx >= 0) line.substring(firstDigitIdx).trim() else ""
        if (rawName.isBlank()) return null

        val matched = matchExercise(rawName, allExercises)
        val sets = parseSetsTail(tail, defaultUnit)
        if (sets.isEmpty()) return null
        val isTime = sets.all { it.reps == 0 && it.sec > 0 }

        return LoggedExercise(
            exerciseId = matched?.id ?: "q_${rawName.lowercase().replace(Regex("[^a-z0-9]+"), "_")}",
            exerciseName = matched?.displayName ?: rawName.replaceFirstChar { it.uppercase() },
            bodyPart = matched?.bp ?: "full body",
            targetMuscle = matched?.tg ?: "general",
            equipment = matched?.eq ?: "other",
            mode = if (isTime) "time" else "reps",
            isBodyweight = matched?.eq?.equals("body weight", ignoreCase = true) ?: sets.all { it.weightKg == 0.0 },
            sets = sets
        )
    }

    private fun matchExercise(rawName: String, allExercises: List<ExerciseItem>): ExerciseItem? {
        val lower = rawName.lowercase()
        val alias = spanishAliases.entries.firstOrNull { lower.contains(it.key) }?.value
        val query = alias ?: lower
        return allExercises.firstOrNull { it.n.equals(query, ignoreCase = true) }
            ?: allExercises.firstOrNull { it.n.lowercase().contains(query) }
    }

    private fun parseSetsTail(tail: String, defaultUnit: WeightUnit): List<LoggedSet> {
        if (tail.isBlank()) {
            return List(3) { LoggedSet(weightKg = 0.0, reps = 10, done = true) }
        }
        val lowerTail = tail.lowercase()
        val unitOverride = when {
            "lb" in lowerTail -> WeightUnit.LB
            "kg" in lowerTail -> WeightUnit.KG
            else -> defaultUnit
        }

        // Pattern A: "3x10 60kg" or "3x10 @ 60" or "3x45s"
        val multiSetRegex = Regex("""^(\d+)\s*[x×]\s*(\d+)(s|sec)?(?:\s*[@]?\s*(\d+(?:\.\d+)?)\s*(?:kg|lbs?)?)?$""")
        val clean = lowerTail.replace(",", " ").trim()
        multiSetRegex.matchEntire(clean)?.let { m ->
            val count = m.groupValues[1].toIntOrNull()?.coerceIn(1, 20) ?: 3
            val valNum = m.groupValues[2].toIntOrNull()?.coerceAtLeast(1) ?: 10
            val isSec = m.groupValues[3].isNotEmpty()
            val wDisplay = m.groupValues[4].toDoubleOrNull() ?: 0.0
            val wKg = UnitFormatter.fromDisplayWeight(wDisplay, unitOverride)
            return List(count) {
                if (isSec) LoggedSet(weightKg = wKg, reps = 0, sec = valNum, done = true)
                else LoggedSet(weightKg = wKg, reps = valNum, sec = 0, done = true)
            }
        }

        // Pattern B: comma or space separated tokens: "80x8, 80x8, 75x10" or "60s, 60s" or "15, 12, 10"
        val tokens = lowerTail.split(Regex("[,;]+")).map { it.trim() }.filter { it.isNotBlank() }
        val result = mutableListOf<LoggedSet>()
        val wXr = Regex("""^(\d+(?:\.\d+)?)\s*(?:kg|lbs?)?\s*[x×]\s*(\d+)$""")
        val secOnly = Regex("""^(\d+)\s*(?:s|sec|seg)$""")
        val repsOnly = Regex("""^(\d+)$""")

        for (tok in tokens) {
            wXr.find(tok)?.let { m ->
                val wDisplay = m.groupValues[1].toDoubleOrNull() ?: 0.0
                val reps = m.groupValues[2].toIntOrNull() ?: 0
                result.add(LoggedSet(weightKg = UnitFormatter.fromDisplayWeight(wDisplay, unitOverride), reps = reps, done = true))
                continue
            }
            secOnly.find(tok)?.let { m ->
                val sec = m.groupValues[1].toIntOrNull() ?: 30
                result.add(LoggedSet(weightKg = 0.0, reps = 0, sec = sec, done = true))
                continue
            }
            repsOnly.find(tok)?.let { m ->
                val reps = m.groupValues[1].toIntOrNull() ?: 10
                result.add(LoggedSet(weightKg = 0.0, reps = reps, done = true))
            }
        }
        return if (result.isNotEmpty()) result else List(3) { LoggedSet(weightKg = 0.0, reps = 10, done = true) }
    }
}
