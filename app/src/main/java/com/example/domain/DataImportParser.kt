package com.example.domain

import com.example.data.model.BodyWeightEntry
import com.example.data.model.ExerciseItem
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.SetType
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

data class CsvImportResult(
    val workouts: List<WorkoutLog>,
    val bodyWeights: List<BodyWeightEntry> = emptyList(),
    val totalSetsImported: Int,
    val formatDetected: String
)

data class UnmatchedExerciseCandidate(
    val rawName: String,
    val occurrenceCount: Int,
    val suggestions: List<ExerciseItem>
)

data class CsvImportPreview(
    val formatDetected: String,
    val workouts: List<WorkoutLog>,
    val bodyWeights: List<BodyWeightEntry>,
    val totalSets: Int,
    val matchedExerciseCount: Int,
    val unmatchedExercises: List<UnmatchedExerciseCandidate>
)

/**
 * Tolerant multi-dialect CSV importer supporting:
 * - Strong (Duration, Set Order W/D/F, Weight, Reps, RPE, Workout Notes, Notes)
 * - Hevy (title, start_time, end_time, superset_id, set_type warmup/dropset/failure, weight_kg/weight_lbs, rpe)
 * - FitNotes (Date, Exercise, Category, Weight, Weight Unit kgs/lbs, Reps, Distance, Time HH:MM:SS, Comment)
 * - openGym CSV exports
 * - Body Weight CSV logs (Date, Weight / Body Weight / kg / lbs)
 */
object DataImportParser {

    fun previewCsvImport(
        csvText: String,
        allExercises: List<ExerciseItem>,
        assumePoundsIfGeneric: Boolean = false
    ): CsvImportPreview {
        val rawLines = csvText.replace("\r\n", "\n").replace("\r", "\n").lines().filter { it.isNotBlank() }
        if (rawLines.size < 2) {
            return CsvImportPreview("Empty CSV", emptyList(), emptyList(), 0, 0, emptyList())
        }
        val headerLine = rawLines.first().removePrefix("\uFEFF")
        val delimiter = when {
            headerLine.count { it == ';' } > headerLine.count { it == ',' } -> ';'
            headerLine.count { it == '\t' } > headerLine.count { it == ',' } -> '\t'
            else -> ','
        }
        val headers = parseCsvLine(headerLine, delimiter).map { it.trim().lowercase() }

        // Detect Body Weight CSV (has date + weight/bodyweight column, and NO exercise column)
        val hasExerciseCol = headers.any { it in setOf("exercise", "exercise name", "exercise_title", "movement") }
        val hasWeightCol = headers.any { it.contains("weight") || it == "kg" || it == "lbs" || it == "lb" }
        if (!hasExerciseCol && hasWeightCol) {
            val weights = parseBodyWeightCsv(rawLines, headers, delimiter, assumePoundsIfGeneric)
            return CsvImportPreview(
                formatDetected = "Body Weight CSV",
                workouts = emptyList(),
                bodyWeights = weights,
                totalSets = 0,
                matchedExerciseCount = 0,
                unmatchedExercises = emptyList()
            )
        }

        val format = when {
            "set_index" in headers && "weight_kg" in headers && "routine" in headers -> "openGym CSV"
            "title" in headers && "exercise_title" in headers -> "Hevy CSV"
            ("workout name" in headers || "set order" in headers) && "exercise name" in headers -> "Strong CSV"
            "category" in headers && "exercise" in headers && ("weight unit" in headers || "reps" in headers) -> "FitNotes CSV"
            else -> "Generic Workout CSV"
        }

        val byExact = allExercises.associateBy { normalizeName(it.n) }
        val byNormalized = allExercises.associateBy { it.n.lowercase().trim() }

        fun findExercise(rawName: String): ExerciseItem? {
            val qLower = rawName.trim().lowercase()
            byNormalized[qLower]?.let { return it }
            val qNorm = normalizeName(rawName)
            byExact[qNorm]?.let { return it }
            // Strip parenthetical equipment tags like "Bench Press (Barbell)" -> "bench press"
            val stripped = rawName.replace(Regex("\\([^)]*\\)"), "").trim().lowercase()
            byNormalized[stripped]?.let { return it }
            byExact[normalizeName(stripped)]?.let { return it }
            return allExercises.firstOrNull {
                val en = it.n.lowercase()
                en == stripped || (stripped.length >= 5 && (en.contains(stripped) || stripped.contains(en)))
            }
        }

        data class WorkoutKey(val dateIso: String, val routineName: String)
        data class ExerciseBucket(
            val rawName: String,
            val categoryHint: String,
            var supersetGroup: String?,
            var note: String,
            val sets: MutableList<LoggedSet>
        )

        val groupedWorkouts = linkedMapOf<WorkoutKey, LinkedHashMap<String, ExerciseBucket>>()
        val workoutNotesMap = mutableMapOf<WorkoutKey, String>()
        val workoutDurationSecMap = mutableMapOf<WorkoutKey, Long>()
        var totalSets = 0

        for (i in 1 until rawLines.size) {
            val cols = parseCsvLine(rawLines[i], delimiter)
            if (cols.isEmpty()) continue

            fun col(vararg names: String): String {
                for (n in names) {
                    val idx = headers.indexOf(n)
                    if (idx in cols.indices) return cols[idx].trim()
                }
                return ""
            }

            val rawDate = col("date", "start_time", "date_time", "workout date")
            val dateIso = normalizeDate(rawDate) ?: continue
            val routine = col("routine", "workout name", "title", "workout").ifBlank {
                if (format == "FitNotes CSV") "FitNotes Session" else "Imported Workout"
            }
            val exName = col("exercise", "exercise name", "exercise_title", "movement").ifBlank { continue }
            val categoryHint = col("category", "body_part", "muscle")

            // Parse set type (Strong Set Order: W/D/F/R; Hevy set_type: warmup/dropset/failure/normal)
            val setTypeRaw = col("set_type", "set order", "is_warmup").lowercase()
            val setType = when {
                setTypeRaw in setOf("w", "warmup", "warm_up", "true") -> SetType.WARMUP
                setTypeRaw in setOf("d", "drop", "dropset", "drop_set") -> SetType.DROP
                setTypeRaw in setOf("f", "failure", "fail") -> SetType.FAILURE
                setTypeRaw in setOf("rp", "rest_pause", "rest-pause") -> SetType.REST_PAUSE
                else -> SetType.WORKING
            }
            val isWarmup = setType == SetType.WARMUP

            // Parse weight with per-column and per-row unit support (FitNotes "Weight Unit", Hevy weight_kg/weight_lbs)
            val rowUnit = col("weight unit", "unit").lowercase()
            val weightKgCol = col("weight_kg", "weight (kg)", "kg").toDoubleOrNull()
            val weightLbCol = col("weight_lbs", "weight (lbs)", "weight_lb", "lbs", "lb").toDoubleOrNull()
            val genericWeight = col("weight").toDoubleOrNull()

            val weightKg = when {
                weightKgCol != null -> weightKgCol
                weightLbCol != null -> UnitFormatter.fromDisplayWeight(weightLbCol, WeightUnit.LB)
                genericWeight != null -> {
                    val isLb = when {
                        rowUnit.startsWith("lb") -> true
                        rowUnit.startsWith("kg") -> false
                        else -> assumePoundsIfGeneric
                    }
                    if (isLb) UnitFormatter.fromDisplayWeight(genericWeight, WeightUnit.LB) else genericWeight
                }
                else -> 0.0
            }

            val reps = col("reps", "rep").toDoubleOrNull()?.toInt() ?: 0
            val secRaw = col("sec", "seconds", "duration_seconds", "time")
            val sec = parseDurationSeconds(secRaw)
            val distKmRaw = col("distance_km", "distance").toDoubleOrNull() ?: 0.0
            val distUnit = col("distance unit").lowercase()
            val distKm = if (distUnit.contains("mi")) distKmRaw * 1.60934 else distKmRaw
            val effort = col("effort", "rpe", "rir").toDoubleOrNull()

            val supersetRaw = col("superset_id", "superset").takeIf { it.isNotBlank() && it != "-1" }
            val supersetLabel = supersetRaw?.let { raw ->
                val num = raw.toIntOrNull()
                if (num != null && num in 0..25) ('A' + num).toString() else raw.take(2).uppercase()
            }

            val exNote = col("exercise_notes", "notes", "comment")
            val workoutNote = col("workout notes", "description")
            val workoutDurStr = col("duration", "workout duration")
            val workoutDurSec = parseDurationSeconds(workoutDurStr).toLong()

            val key = WorkoutKey(dateIso, routine)
            if (workoutNote.isNotBlank() && key !in workoutNotesMap) {
                workoutNotesMap[key] = workoutNote
            }
            if (workoutDurSec > 0L && key !in workoutDurationSecMap) {
                workoutDurationSecMap[key] = workoutDurSec
            }

            val set = LoggedSet(
                weightKg = weightKg.coerceAtLeast(0.0),
                reps = reps.coerceAtLeast(0),
                sec = sec.coerceAtLeast(0),
                distanceKm = distKm.coerceAtLeast(0.0),
                effort = effort,
                done = true,
                isWarmup = isWarmup,
                setType = setType
            )

            val exMap = groupedWorkouts.getOrPut(key) { linkedMapOf() }
            val bucket = exMap.getOrPut(exName) {
                ExerciseBucket(
                    rawName = exName,
                    categoryHint = categoryHint,
                    supersetGroup = supersetLabel,
                    note = exNote,
                    sets = mutableListOf()
                )
            }
            if (bucket.supersetGroup == null && supersetLabel != null) bucket.supersetGroup = supersetLabel
            if (bucket.note.isBlank() && exNote.isNotBlank()) bucket.note = exNote
            bucket.sets.add(set)
            totalSets++
        }

        val matchedSet = mutableSetOf<String>()
        val unmatchedCounts = linkedMapOf<String, Int>()

        val workouts = groupedWorkouts.entries.map { (key, exBuckets) ->
            val dayMs = runCatching {
                LocalDate.parse(key.dateIso).atTime(18, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }.getOrDefault(System.currentTimeMillis())
            val durMs = (workoutDurationSecMap[key] ?: 2700L).coerceIn(300L, 18_000L) * 1000L

            val entries = exBuckets.values.map { bucket ->
                val matched = findExercise(bucket.rawName)
                if (matched != null) {
                    matchedSet.add(bucket.rawName)
                } else {
                    unmatchedCounts[bucket.rawName] = (unmatchedCounts[bucket.rawName] ?: 0) + 1
                }
                val isTime = bucket.sets.all { it.reps == 0 && it.sec > 0 }
                val isCardio = bucket.sets.any { it.distanceKm > 0.0 }
                val fallbackBp = mapCategoryToBodyPart(bucket.categoryHint)
                LoggedExercise(
                    exerciseId = matched?.id ?: "imported_${normalizeName(bucket.rawName)}",
                    exerciseName = matched?.displayName ?: bucket.rawName,
                    bodyPart = matched?.bp ?: fallbackBp,
                    targetMuscle = matched?.tg ?: fallbackBp,
                    equipment = matched?.eq ?: "other",
                    mode = when {
                        isCardio -> "cardio"
                        isTime -> "time"
                        else -> "reps"
                    },
                    isBodyweight = matched?.eq?.equals("body weight", ignoreCase = true) ?: false,
                    supersetGroup = bucket.supersetGroup,
                    sets = bucket.sets.toList(),
                    note = bucket.note
                )
            }

            val totalVol = entries.sumOf { e -> e.sets.filter { !it.isWarmup }.sumOf { it.weightKg * it.reps } }
            val totalWorkSets = entries.sumOf { e -> e.sets.count { !it.isWarmup } }
            val noteText = workoutNotesMap[key]?.takeIf { it.isNotBlank() } ?: "Imported ($format)"

            WorkoutLog(
                id = "imp_${UUID.randomUUID().toString().take(8)}",
                dateIso = key.dateIso,
                startTimeMs = dayMs,
                endTimeMs = dayMs + durMs,
                routineId = null,
                routineName = key.routineName,
                entries = entries,
                totalVolumeKg = totalVol,
                totalSets = totalWorkSets,
                notes = noteText
            )
        }

        val unmatchedList = unmatchedCounts.entries.map { (rawName, count) ->
            UnmatchedExerciseCandidate(
                rawName = rawName,
                occurrenceCount = count,
                suggestions = findTopSuggestions(rawName, allExercises)
            )
        }

        return CsvImportPreview(
            formatDetected = format,
            workouts = workouts,
            bodyWeights = emptyList(),
            totalSets = totalSets,
            matchedExerciseCount = matchedSet.size,
            unmatchedExercises = unmatchedList
        )
    }

    /**
     * Applies user-selected exercise mappings for previously unmatched CSV exercise names
     * and returns the finalized [CsvImportResult].
     */
    fun applyExerciseMapping(
        preview: CsvImportPreview,
        manualMapping: Map<String, ExerciseItem?>
    ): CsvImportResult {
        if (manualMapping.isEmpty()) {
            return CsvImportResult(
                workouts = preview.workouts,
                bodyWeights = preview.bodyWeights,
                totalSetsImported = preview.totalSets,
                formatDetected = preview.formatDetected
            )
        }
        val remappedWorkouts = preview.workouts.map { w ->
            w.copy(
                entries = w.entries.map { entry ->
                    val mapped = manualMapping[entry.exerciseName]
                    if (mapped != null) {
                        entry.copy(
                            exerciseId = mapped.id,
                            exerciseName = mapped.displayName,
                            bodyPart = mapped.bp,
                            targetMuscle = mapped.tg,
                            equipment = mapped.eq,
                            isBodyweight = mapped.eq.equals("body weight", ignoreCase = true)
                        )
                    } else {
                        entry
                    }
                }
            )
        }
        return CsvImportResult(
            workouts = remappedWorkouts,
            bodyWeights = preview.bodyWeights,
            totalSetsImported = preview.totalSets,
            formatDetected = preview.formatDetected
        )
    }

    fun parseCsvWorkouts(
        csvText: String,
        allExercises: List<ExerciseItem>,
        assumePoundsIfStrongOrHevy: Boolean = false
    ): CsvImportResult {
        val preview = previewCsvImport(csvText, allExercises, assumePoundsIfStrongOrHevy)
        return applyExerciseMapping(preview, emptyMap())
    }

    private fun parseBodyWeightCsv(
        rawLines: List<String>,
        headers: List<String>,
        delimiter: Char,
        assumePounds: Boolean
    ): List<BodyWeightEntry> {
        val entries = mutableListOf<BodyWeightEntry>()
        for (i in 1 until rawLines.size) {
            val cols = parseCsvLine(rawLines[i], delimiter)
            if (cols.isEmpty()) continue
            fun col(vararg names: String): String {
                for (n in names) {
                    val idx = headers.indexOf(n)
                    if (idx in cols.indices) return cols[idx].trim()
                }
                return ""
            }
            val dateIso = normalizeDate(col("date", "day", "timestamp", "recorded_at")) ?: continue
            val kgCol = col("weight_kg", "weight (kg)", "kg", "body_weight_kg").toDoubleOrNull()
            val lbCol = col("weight_lbs", "weight (lbs)", "weight_lb", "lbs", "lb", "body_weight_lbs").toDoubleOrNull()
            val generic = col("weight", "body weight", "bodyweight", "value").toDoubleOrNull()
            val unitCol = col("unit").lowercase()
            val weightKg = when {
                kgCol != null -> kgCol
                lbCol != null -> UnitFormatter.fromDisplayWeight(lbCol, WeightUnit.LB)
                generic != null -> {
                    val isLb = unitCol.startsWith("lb") || (unitCol.isBlank() && assumePounds)
                    if (isLb) UnitFormatter.fromDisplayWeight(generic, WeightUnit.LB) else generic
                }
                else -> continue
            }
            if (weightKg <= 0.0) continue
            val ts = runCatching {
                LocalDate.parse(dateIso).atTime(8, 0).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            }.getOrDefault(System.currentTimeMillis())
            entries.add(BodyWeightEntry(dateIso = dateIso, weightKg = weightKg, timestampMs = ts, note = col("note", "notes")))
        }
        return entries
    }

    private fun findTopSuggestions(rawName: String, allExercises: List<ExerciseItem>): List<ExerciseItem> {
        val tokens = normalizeName(rawName).split("_").filter { it.length >= 3 }.toSet()
        if (tokens.isEmpty()) return allExercises.take(5)
        return allExercises
            .map { ex ->
                val exTokens = normalizeName(ex.n).split("_").filter { it.length >= 3 }.toSet()
                val overlap = tokens.intersect(exTokens).size
                val partial = tokens.count { t -> ex.n.lowercase().contains(t) }
                ex to (overlap * 3 + partial)
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .take(5)
            .map { it.first }
    }

    private fun mapCategoryToBodyPart(category: String): String {
        val c = category.trim().lowercase()
        return when {
            c.contains("chest") || c.contains("pecho") -> "chest"
            c.contains("back") || c.contains("espalda") -> "back"
            c.contains("shoulder") || c.contains("hombro") -> "shoulders"
            c.contains("bicep") || c.contains("tricep") || c.contains("arm") -> "upper arms"
            c.contains("leg") || c.contains("quad") || c.contains("ham") || c.contains("glut") -> "upper legs"
            c.contains("calf") || c.contains("calves") -> "lower legs"
            c.contains("ab") || c.contains("core") || c.contains("waist") -> "waist"
            c.contains("cardio") -> "cardio"
            else -> "full body"
        }
    }

    private fun normalizeName(s: String): String =
        s.trim().lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')

    private fun parseDurationSeconds(raw: String): Int {
        if (raw.isBlank()) return 0
        raw.toDoubleOrNull()?.let { return it.toInt().coerceAtLeast(0) }
        val lower = raw.trim().lowercase()
        // HH:MM:SS or MM:SS (FitNotes Time column)
        if (':' in lower) {
            val parts = lower.split(':').mapNotNull { it.trim().toIntOrNull() }
            return when (parts.size) {
                3 -> parts[0] * 3600 + parts[1] * 60 + parts[2]
                2 -> parts[0] * 60 + parts[1]
                else -> 0
            }
        }
        // Strong duration format: "1h 15m", "45m", "52min", "120s"
        var total = 0
        Regex("(\\d+)\\s*h").find(lower)?.groupValues?.get(1)?.toIntOrNull()?.let { total += it * 3600 }
        Regex("(\\d+)\\s*m").find(lower)?.groupValues?.get(1)?.toIntOrNull()?.let { total += it * 60 }
        Regex("(\\d+)\\s*s").find(lower)?.groupValues?.get(1)?.toIntOrNull()?.let { total += it }
        return total
    }

    private fun normalizeDate(raw: String): String? {
        if (raw.isBlank()) return null
        val cleaned = raw.trim()
        // ISO prefix yyyy-MM-dd
        if (cleaned.length >= 10) {
            runCatching { LocalDate.parse(cleaned.substring(0, 10)) }.getOrNull()?.let { return it.toString() }
        }
        // Hevy human format e.g. "24 Nov 2024, 18:30" or "5 Jan 2025, 09:15"
        val dateOnlyPart = cleaned.substringBefore(",").trim()
        val formatters = listOf(
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("MMM d yyyy", Locale.ENGLISH),
            DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.US),
            DateTimeFormatter.ofPattern("MM/dd/yyyy", Locale.US),
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.UK)
        )
        for (fmt in formatters) {
            runCatching { LocalDate.parse(dateOnlyPart, fmt) }.getOrNull()?.let { return it.toString() }
            runCatching { LocalDate.parse(cleaned.substringBefore(" "), fmt) }.getOrNull()?.let { return it.toString() }
        }
        // Epoch seconds or milliseconds
        cleaned.toLongOrNull()?.let { epoch ->
            val ms = if (epoch < 10_000_000_000L) epoch * 1000L else epoch
            return Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate().toString()
        }
        return null
    }

    private fun parseCsvLine(line: String, delimiter: Char): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            if (ch == '"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                    sb.append('"')
                    i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (ch == delimiter && !inQuotes) {
                result.add(sb.toString())
                sb.clear()
            } else {
                sb.append(ch)
            }
            i++
        }
        result.add(sb.toString())
        return result
    }
}
