package com.example.firebase

import android.util.Log
import com.example.data.model.ExerciseItem
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.UserSettings
import com.example.data.model.WorkoutLog
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val AI_TAG = "AiCoachRepo"
private const val PRIMARY_MODEL_NAME = "gemini-4-hydrogen"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiPlanRequest(
    val goal: String,
    val daysPerWeek: Int,
    val experience: String,
    val equipmentPreset: String,
    val notes: String,
    val isSpanish: Boolean
)

data class AiGeneratedExercise(
    val exerciseId: String,
    val displayName: String,
    val sets: Int,
    val reps: Int,
    val restSec: Int,
    val note: String
)

data class AiGeneratedRoutine(
    val name: String,
    val dayOfWeek: Int,
    val glyph: String,
    val exercises: List<AiGeneratedExercise>
)

data class AiGeneratedPlan(
    val planTitle: String,
    val summary: String,
    val routines: List<AiGeneratedRoutine>
) {
    fun toDomainRoutines(exerciseMap: Map<String, ExerciseItem>): Pair<List<Routine>, Map<Int, List<String>>> {
        val schedule = mutableMapOf<Int, MutableList<String>>()
        val domainRoutines = routines.mapIndexed { idx, gen ->
            val routineId = "ai_${UUID.randomUUID().toString().take(8)}"
            val day = gen.dayOfWeek.coerceIn(0, 6)
            schedule.getOrPut(day) { mutableListOf() }.add(routineId)
            val routineExercises = gen.exercises.map { ex ->
                val catalogItem = exerciseMap[ex.exerciseId]
                RoutineExercise(
                    exerciseId = catalogItem?.id ?: ex.exerciseId,
                    sets = ex.sets.coerceIn(1, 8),
                    mode = catalogItem?.defaultMode ?: "reps",
                    reps = ex.reps.coerceIn(1, 50),
                    repsMin = (ex.reps - 2).coerceAtLeast(4),
                    repsMax = (ex.reps + 2).coerceAtMost(30),
                    sec = if (catalogItem?.defaultMode == "time") 45 else 45,
                    restSec = ex.restSec.coerceIn(30, 300),
                    prog = if (catalogItem?.defaultMode == "time") "time" else "linear",
                    isBodyweight = catalogItem?.eq.equals("body weight", ignoreCase = true),
                    isPerSide = catalogItem?.isPerSide == true,
                    note = ex.note.take(160)
                )
            }
            Routine(
                id = routineId,
                name = gen.name.take(60).ifBlank { "AI Session ${idx + 1}" },
                glyph = gen.glyph.ifBlank { "barbell" },
                exercises = routineExercises,
                sortOrder = idx
            )
        }
        return domainRoutines to schedule.mapValues { it.value.toList() }
    }
}

sealed interface AiCoachUiState {
    data object Idle : AiCoachUiState
    data object Loading : AiCoachUiState
    data class StreamingAnalysis(val text: String) : AiCoachUiState
    data class AnalysisSuccess(val text: String) : AiCoachUiState
    data class PlanSuccess(val plan: AiGeneratedPlan) : AiCoachUiState
    data class Error(val message: String) : AiCoachUiState
}

class AiCoachRepository {
    private val coachSystemInstruction = content {
        text(
            "You are openGym's optional evidence-based strength & hypertrophy coach. " +
                "Provide concise, safe, actionable training guidance respecting user health conditions, " +
                "equipment constraints, and progressive overload principles."
        )
    }

    private val planSchema = Schema.obj(
        properties = mapOf(
            "planTitle" to Schema.string(description = "Short title of the training plan"),
            "summary" to Schema.string(description = "Brief 2-sentence explanation of the split and progression"),
            "routines" to Schema.array(
                description = "List of weekly training sessions",
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Routine name, e.g., Push A or Full Body A"),
                        "dayOfWeek" to Schema.integer(description = "Day index 0 (Monday) through 6 (Sunday)"),
                        "glyph" to Schema.enumeration(
                            values = listOf("barbell", "dumbbell", "bolt", "flame", "heart", "shield"),
                            description = "Routine icon glyph"
                        ),
                        "exercises" to Schema.array(
                            description = "Ordered exercises chosen strictly from the provided catalog IDs",
                            items = Schema.obj(
                                properties = mapOf(
                                    "exerciseId" to Schema.string(description = "Exact ID from the provided catalog"),
                                    "sets" to Schema.integer(description = "Working sets (2-5)"),
                                    "reps" to Schema.integer(description = "Target reps per set (5-20)"),
                                    "restSec" to Schema.integer(description = "Rest interval in seconds (60-180)"),
                                    "note" to Schema.string(description = "Short technique or RIR cue")
                                )
                            )
                        )
                    )
                )
            )
        )
    )

    private fun createTextModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private fun createPlanModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = coachSystemInstruction,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = planSchema
                maxOutputTokens = 8192
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryTextModel by lazy {
        createTextModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }
    private val fallbackTextModel by lazy {
        createTextModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }
    private val primaryPlanModel by lazy {
        createPlanModel(PRIMARY_MODEL_NAME, ThinkingLevel.LOW)
    }
    private val fallbackPlanModel by lazy {
        createPlanModel(FALLBACK_MODEL_NAME, ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(AI_TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(AI_TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    /**
     * Generates a structured weekly workout plan using Gemini structured JSON output + catalog IDs.
     */
    suspend fun generateWeeklyPlan(
        request: AiPlanRequest,
        catalog: List<ExerciseItem>,
        settings: UserSettings
    ): AiGeneratedPlan {
        val candidateExercises = filterCatalogForEquipment(catalog, request.equipmentPreset).take(75)
        val catalogLines = candidateExercises.joinToString("\n") { ex ->
            "${ex.id} | ${ex.displayName} | ${ex.bp} | ${ex.tg} | ${ex.eq}"
        }
        val healthContext = if (settings.healthConditions.isEmpty()) {
            "None reported"
        } else {
            settings.healthConditions.joinToString(", ") { it.labelEn }
        }
        val languageInstruction = if (request.isSpanish) {
            "Respond with planTitle, summary, routine names, and exercise notes in natural Spanish."
        } else {
            "Respond with planTitle, summary, routine names, and exercise notes in clear English."
        }

        val prompt = buildString {
            appendLine("Design a ${request.daysPerWeek}-day weekly gym training plan.")
            appendLine("Goal: ${request.goal}")
            appendLine("Experience: ${request.experience}")
            appendLine("Equipment preset: ${request.equipmentPreset}")
            appendLine("Health conditions to respect: $healthContext")
            settings.ageYears?.let { appendLine("Age: $it years") }
            if (request.notes.isNotBlank()) {
                appendLine("Extra user preferences: ${request.notes.take(250)}")
            }
            appendLine(languageInstruction)
            appendLine("Rules:")
            appendLine("- Create exactly ${request.daysPerWeek.coerceIn(2, 6)} routines distributed sensibly across dayOfWeek 0..6.")
            appendLine("- Include 4 to 6 exercises per routine.")
            appendLine("- Every exerciseId MUST be chosen verbatim from the catalog list below.")
            appendLine("Available exercise catalog (id | name | bodyPart | target | equipment):")
            appendLine(catalogLines)
        }

        val jsonText = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("AI model returned an empty plan response.")
        }

        return parseGeneratedPlanJson(jsonText, catalog)
    }

    /**
     * Streams a live progress & plateau analysis based on recent logged workouts and settings.
     */
    suspend fun streamProgressAnalysis(
        workouts: List<WorkoutLog>,
        settings: UserSettings,
        weekStreak: Int,
        isSpanish: Boolean,
        onChunk: (String) -> Unit
    ): String {
        val recent = workouts.sortedByDescending { it.startTimeMs }.take(14)
        val workoutDigest = if (recent.isEmpty()) {
            "No completed workouts logged yet."
        } else {
            recent.joinToString("\n") { w ->
                val exSummary = w.entries.take(5).joinToString("; ") { ex ->
                    val topSet = ex.sets.filter { it.done && !it.isWarmup }.maxByOrNull { it.weightKg * it.reps }
                    if (topSet != null) {
                        "${ex.exerciseName}: ${topSet.weightKg}kg x ${topSet.reps} (${ex.sets.count { it.done }} sets)"
                    } else {
                        "${ex.exerciseName} (${ex.sets.size} sets)"
                    }
                }
                "- ${w.dateIso} | ${w.routineName} | Vol: ${w.totalVolumeKg.toInt()} kg | Sets: ${w.totalSets} | $exSummary"
            }
        }

        val healthContext = if (settings.healthConditions.isEmpty()) {
            "None"
        } else {
            settings.healthConditions.joinToString(", ") { it.labelEn }
        }

        val prompt = buildString {
            appendLine(
                if (isSpanish) {
                    "Analiza el progreso reciente de entrenamiento en openGym y da recomendaciones prácticas en español (máximo 220 palabras, usa viñetas claras)."
                } else {
                    "Analyze this athlete's recent openGym training log and give practical coaching advice in English (max 220 words, clear bullet points)."
                }
            )
            appendLine("Current weekly streak: $weekStreak weeks")
            appendLine("Deload mode active: ${settings.deloadModeEnabled}")
            appendLine("Health notes: $healthContext")
            appendLine("Recent workouts:")
            appendLine(workoutDigest)
            appendLine("Cover: 1) Consistency & volume trend, 2) Potential plateaus or fatigue signals, 3) 2 concrete next-session adjustments.")
        }

        val fullText = runWithFallback(primaryTextModel, fallbackTextModel) { model ->
            val accumulated = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    onChunk(accumulated.toString())
                }
            }
            accumulated.toString()
        }

        if (fullText.isBlank()) {
            throw IllegalStateException("AI model returned an empty analysis.")
        }
        return fullText
    }

    private fun filterCatalogForEquipment(
        catalog: List<ExerciseItem>,
        equipmentPreset: String
    ): List<ExerciseItem> {
        val lower = equipmentPreset.lowercase()
        val filtered = when {
            "bodyweight" in lower || "peso corporal" in lower -> catalog.filter {
                it.eq.equals("body weight", ignoreCase = true) || it.eq.contains("band", ignoreCase = true)
            }
            "dumbbell" in lower || "mancuerna" in lower || "home" in lower || "casa" in lower -> catalog.filter {
                it.eq.contains("dumbbell", ignoreCase = true) ||
                    it.eq.equals("body weight", ignoreCase = true) ||
                    it.eq.contains("kettlebell", ignoreCase = true) ||
                    it.eq.contains("band", ignoreCase = true)
            }
            else -> catalog
        }
        return if (filtered.size >= 15) filtered else catalog
    }

    companion object {
        fun parseGeneratedPlanJson(jsonString: String, catalog: List<ExerciseItem>): AiGeneratedPlan {
            val catalogById = catalog.associateBy { it.id }
            val fallbackEx = catalog.firstOrNull()
            val root = JSONObject(jsonString)
            val title = root.optString("planTitle", "AI Training Plan").ifBlank { "AI Training Plan" }
            val summary = root.optString("summary", "")
            val routinesArr = root.optJSONArray("routines")
            val routines = mutableListOf<AiGeneratedRoutine>()
            if (routinesArr != null) {
                for (i in 0 until routinesArr.length()) {
                    val rObj = routinesArr.optJSONObject(i) ?: continue
                    val rName = rObj.optString("name", "Day ${i + 1}").ifBlank { "Day ${i + 1}" }
                    val dayOfWeek = rObj.optInt("dayOfWeek", (i * 2) % 7).coerceIn(0, 6)
                    val glyph = rObj.optString("glyph", "barbell").ifBlank { "barbell" }
                    val exArr = rObj.optJSONArray("exercises")
                    val exercises = mutableListOf<AiGeneratedExercise>()
                    if (exArr != null) {
                        for (j in 0 until exArr.length()) {
                            val eObj = exArr.optJSONObject(j) ?: continue
                            val rawId = eObj.optString("exerciseId", "").trim()
                            val matched = catalogById[rawId]
                                ?: catalog.firstOrNull { it.n.equals(rawId, ignoreCase = true) }
                                ?: fallbackEx
                            if (matched != null) {
                                exercises += AiGeneratedExercise(
                                    exerciseId = matched.id,
                                    displayName = matched.displayName,
                                    sets = eObj.optInt("sets", 3).coerceIn(1, 8),
                                    reps = eObj.optInt("reps", 10).coerceIn(1, 50),
                                    restSec = eObj.optInt("restSec", 90).coerceIn(30, 300),
                                    note = eObj.optString("note", "")
                                )
                            }
                        }
                    }
                    if (exercises.isNotEmpty()) {
                        routines += AiGeneratedRoutine(
                            name = rName,
                            dayOfWeek = dayOfWeek,
                            glyph = glyph,
                            exercises = exercises
                        )
                    }
                }
            }
            if (routines.isEmpty()) {
                throw IllegalStateException("AI response contained no valid routines.")
            }
            return AiGeneratedPlan(
                planTitle = title,
                summary = summary,
                routines = routines
            )
        }
    }
}
