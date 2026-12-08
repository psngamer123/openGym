package com.example.domain

import com.example.data.model.ExerciseItem
import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.min

/**
 * Smart fuzzy exercise search engine inspired by openGym v1.4.0:
 * - Expands common gym shorthands (RDL, OHP, DB, BB, KB, BSS, CGBP, PM, PB, etc.)
 * - Accent-insensitive bilingual matching (English + Spanish localization)
 * - Typo tolerance via bounded Levenshtein distance
 * - Relevance ranking + "Did you mean?" suggestions when zero matches are found
 */
object ExerciseSearchEngine {

    private val SHORTHAND_MAP = mapOf(
        "rdl" to "romanian deadlift",
        "sldl" to "stiff leg deadlift",
        "ohp" to "overhead press",
        "db" to "dumbbell",
        "bb" to "barbell",
        "kb" to "kettlebell",
        "ez" to "ez barbell",
        "bp" to "bench press",
        "ibp" to "incline bench press",
        "cgbp" to "close grip bench press",
        "dl" to "deadlift",
        "bss" to "bulgarian split squat",
        "bw" to "body weight",
        "pullup" to "pull-up",
        "pullups" to "pull-up",
        "pushup" to "push-up",
        "pushups" to "push-up",
        "chinup" to "chin-up",
        "chinups" to "chin-up",
        "tri" to "triceps",
        "bi" to "biceps",
        "quad" to "quads",
        "ham" to "hamstrings",
        "glute" to "glutes",
        "delt" to "delts",
        "lat" to "lats",
        "ab" to "abs",
        "pm" to "deadlift",
        "pb" to "bench press",
        "jalon" to "lat pulldown",
        "dominadas" to "pull-up",
        "dominada" to "pull-up",
        "flexiones" to "push-up",
        "flexion" to "push-up",
        "sentadilla" to "squat",
        "sentadillas" to "squat",
        "estiramiento" to "stretch",
        "estiramientos" to "stretch",
        "movilidad" to "mobility",
        "plancha" to "plank",
        "fondos" to "dip",
        "zancada" to "lunge",
        "zancadas" to "lunge"
    )

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input.lowercase().trim(), Normalizer.Form.NFD)
        return buildString(decomposed.length) {
            for (ch in decomposed) {
                if (Character.getType(ch) != Character.NON_SPACING_MARK.toInt()) {
                    append(if (ch == '-' || ch == '_' || ch == '/') ' ' else ch)
                }
            }
        }.replace(Regex("\\s+"), " ").trim()
    }

    fun expandQuery(rawQuery: String): String {
        val norm = normalize(rawQuery)
        if (norm.isEmpty()) return ""
        return norm.split(" ").joinToString(" ") { token ->
            SHORTHAND_MAP[token] ?: token
        }
    }

    fun search(
        query: String,
        exercises: List<ExerciseItem>,
        isEs: Boolean
    ): List<ExerciseItem> {
        val rawNorm = normalize(query)
        if (rawNorm.isEmpty()) return exercises

        val expanded = expandQuery(query)
        val rawTokens = rawNorm.split(" ").filter { it.isNotBlank() }
        val expandedTokens = expanded.split(" ").filter { it.isNotBlank() }

        val scored = ArrayList<Pair<ExerciseItem, Int>>(exercises.size)
        for (ex in exercises) {
            val score = scoreExercise(ex, rawNorm, expanded, rawTokens, expandedTokens, isEs)
            if (score > 0) {
                scored.add(ex to score)
            }
        }
        scored.sortByDescending { it.second }
        return scored.map { it.first }
    }

    fun suggestClosest(
        query: String,
        exercises: List<ExerciseItem>,
        isEs: Boolean,
        maxSuggestions: Int = 4
    ): List<String> {
        val norm = normalize(query)
        if (norm.length < 2) return emptyList()

        val candidates = ArrayList<Pair<String, Int>>()
        val seen = HashSet<String>()

        for (ex in exercises) {
            val display = ExerciseLocalization.exerciseName(ex, isEs)
            val displayNorm = normalize(display)
            val enNorm = normalize(ex.n)
            if (displayNorm in seen) continue

            val distDisplay = minWordOrWholeDistance(norm, displayNorm)
            val distEn = minWordOrWholeDistance(norm, enNorm)
            val bestDist = min(distDisplay, distEn)
            val threshold = when {
                norm.length <= 3 -> 1
                norm.length <= 6 -> 2
                else -> 3
            }
            if (bestDist <= threshold) {
                seen.add(displayNorm)
                candidates.add(display to bestDist)
            }
        }

        return candidates
            .sortedWith(compareBy<Pair<String, Int>> { it.second }.thenBy { it.first.length })
            .take(maxSuggestions)
            .map { it.first }
    }

    private fun scoreExercise(
        ex: ExerciseItem,
        rawNorm: String,
        expanded: String,
        rawTokens: List<String>,
        expandedTokens: List<String>,
        isEs: Boolean
    ): Int {
        val enName = normalize(ex.n)
        val locName = if (isEs) normalize(ExerciseLocalization.exerciseName(ex, true)) else enName
        val tgEn = normalize(ex.tg)
        val tgLoc = if (isEs) normalize(ExerciseLocalization.targetMuscle(ex.tg, true)) else tgEn
        val bpEn = normalize(ex.bp)
        val bpLoc = if (isEs) normalize(ExerciseLocalization.bodyPart(ex.bp, true)) else bpEn
        val eqEn = normalize(ex.eq)
        val eqLoc = if (isEs) normalize(ExerciseLocalization.equipment(ex.eq, true)) else eqEn
        val cat = normalize(ex.cat.orEmpty())
        val secJoined = ex.sec.joinToString(" ") { normalize(it) }

        // Exact or prefix phrase match gets top priority
        if (locName == rawNorm || enName == rawNorm || enName == expanded) return 1000
        if (locName.startsWith(rawNorm) || enName.startsWith(rawNorm) || enName.startsWith(expanded)) return 850
        if (locName.contains(rawNorm) || enName.contains(rawNorm) || enName.contains(expanded)) return 700

        val nameWords = (locName.split(" ") + enName.split(" ")).distinct()
        val metaBlob = "$tgEn $tgLoc $bpEn $bpLoc $eqEn $eqLoc $cat $secJoined"
        val metaWords = metaBlob.split(" ").filter { it.isNotBlank() }.distinct()

        // Try expanded tokens first, fallback to raw tokens
        val tokenScoreExpanded = scoreTokens(expandedTokens, nameWords, metaWords, metaBlob)
        val tokenScoreRaw = if (expandedTokens != rawTokens) {
            scoreTokens(rawTokens, nameWords, metaWords, metaBlob)
        } else {
            0
        }
        return maxOf(tokenScoreExpanded, tokenScoreRaw)
    }

    private fun scoreTokens(
        tokens: List<String>,
        nameWords: List<String>,
        metaWords: List<String>,
        metaBlob: String
    ): Int {
        if (tokens.isEmpty()) return 0
        var total = 0
        var matchedCount = 0

        for (token in tokens) {
            var bestTokenScore = 0

            for (w in nameWords) {
                when {
                    w == token -> bestTokenScore = maxOf(bestTokenScore, 140)
                    w.startsWith(token) -> bestTokenScore = maxOf(bestTokenScore, 110)
                    w.contains(token) && token.length >= 3 -> bestTokenScore = maxOf(bestTokenScore, 80)
                    else -> {
                        val maxEdits = allowedTypos(token.length)
                        if (maxEdits > 0 && abs(w.length - token.length) <= maxEdits) {
                            val d = levenshtein(token, w, maxEdits)
                            if (d <= maxEdits) {
                                bestTokenScore = maxOf(bestTokenScore, 65 - d * 15)
                            }
                        }
                    }
                }
            }

            if (bestTokenScore == 0) {
                if (metaBlob.contains(token)) {
                    bestTokenScore = 60
                } else {
                    val maxEdits = allowedTypos(token.length)
                    if (maxEdits > 0) {
                        for (mw in metaWords) {
                            if (abs(mw.length - token.length) <= maxEdits) {
                                val d = levenshtein(token, mw, maxEdits)
                                if (d <= maxEdits) {
                                    bestTokenScore = maxOf(bestTokenScore, 40 - d * 10)
                                }
                            }
                        }
                    }
                }
            }

            if (bestTokenScore > 0) {
                matchedCount++
                total += bestTokenScore
            }
        }

        // Require all tokens to match (for 1-2 tokens) or at least n-1 for longer queries
        val required = if (tokens.size <= 2) tokens.size else tokens.size - 1
        return if (matchedCount >= required) total + matchedCount * 20 else 0
    }

    private fun allowedTypos(len: Int): Int = when {
        len >= 6 -> 2
        len >= 4 -> 1
        else -> 0
    }

    private fun minWordOrWholeDistance(query: String, candidate: String): Int {
        var best = levenshtein(query, candidate, 4)
        for (word in candidate.split(" ")) {
            if (word.length < 3) continue
            val d = levenshtein(query, word, 4)
            if (d < best) best = d
        }
        return best
    }

    internal fun levenshtein(a: String, b: String, maxAllowed: Int = Int.MAX_VALUE): Int {
        if (a == b) return 0
        val m = a.length
        val n = b.length
        if (m == 0) return n
        if (n == 0) return m
        if (abs(m - n) > maxAllowed) return maxAllowed + 1

        var prevPrev = IntArray(n + 1)
        var prev = IntArray(n + 1) { it }
        var curr = IntArray(n + 1)
        for (i in 1..m) {
            curr[0] = i
            var rowMin = curr[0]
            val ca = a[i - 1]
            for (j in 1..n) {
                val cost = if (ca == b[j - 1]) 0 else 1
                var v = minOf(
                    prev[j] + 1,
                    curr[j - 1] + 1,
                    prev[j - 1] + cost
                )
                // Adjacent character transposition (e.g. "sqaut" <-> "squat") = 1 edit
                if (i > 1 && j > 1 && ca == b[j - 2] && a[i - 2] == b[j - 1]) {
                    v = minOf(v, prevPrev[j - 2] + 1)
                }
                curr[j] = v
                if (v < rowMin) rowMin = v
            }
            if (rowMin > maxAllowed) return maxAllowed + 1
            val tmp = prevPrev
            prevPrev = prev
            prev = curr
            curr = tmp
        }
        return prev[n]
    }
}
