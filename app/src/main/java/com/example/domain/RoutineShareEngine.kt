package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.ExerciseItem
import com.example.data.model.GymProfile
import com.example.data.model.ProgressionPolicy
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.TrainingMode
import com.example.data.model.WeightUnit
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Base64
import java.util.UUID
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream

@Serializable
data class CompactSharedExercise(
    val id: String,
    val n: String = "",
    val s: Int = 3,
    val m: String = "reps",
    val r: Int = 10,
    val rMin: Int = 8,
    val rMax: Int = 12,
    val sec: Int = 45,
    val rest: Int? = null,
    val p: String = "linear",
    val inc: Double = 2.5,
    val bw: Boolean = false,
    val ps: Boolean = false,
    val ss: String? = null
)

@Serializable
data class CompactSharedRoutine(
    val name: String,
    val glyph: String = "barbell",
    val ex: List<CompactSharedExercise> = emptyList()
)

@Serializable
data class CompactSharePayload(
    val v: Int = 1,
    val routines: List<CompactSharedRoutine>,
    val schedule: Map<Int, List<Int>>? = null // weekday (1..7) -> routine indices in `routines`
)

data class DecodedRoutineShare(
    val routines: List<Routine>,
    val schedule: Map<Int, List<String>>?
)

data class QrMatrix(
    val size: Int,
    val modules: BooleanArray
) {
    fun get(x: Int, y: Int): Boolean = modules[y * size + x]
}

/**
 * Offline routine sharing & export engine:
 * - Compact `OG1:` GZIP + Base64URL routine/plan codec
 * - Standards-compliant QR matrix/bitmap generator & gallery QR decoder (ZXing)
 * - Printable A4 PDF routine sheets (Android PdfDocument)
 * - RFC 5545 `.ics` calendar generator for Google/Apple/Samsung Calendar
 */
object RoutineShareEngine {

    const val CODE_PREFIX = "OG1:"
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = false }

    fun encodeRoutine(
        routine: Routine,
        exerciseMap: Map<String, ExerciseItem>
    ): String {
        val payload = CompactSharePayload(
            v = 1,
            routines = listOf(toCompactRoutine(routine, exerciseMap)),
            schedule = null
        )
        return encodePayload(payload)
    }

    fun encodePlan(
        routines: List<Routine>,
        schedule: Map<Int, List<String>>,
        exerciseMap: Map<String, ExerciseItem>
    ): String {
        val indexById = routines.mapIndexed { idx, r -> r.id to idx }.toMap()
        val mappedSchedule = (1..7).associateWith { day ->
            (schedule[day] ?: emptyList()).mapNotNull { indexById[it] }
        }.filterValues { it.isNotEmpty() }

        val payload = CompactSharePayload(
            v = 1,
            routines = routines.map { toCompactRoutine(it, exerciseMap) },
            schedule = mappedSchedule.ifEmpty { null }
        )
        return encodePayload(payload)
    }

    fun decode(
        rawCode: String,
        allExercises: List<ExerciseItem>
    ): Result<DecodedRoutineShare> = runCatching {
        val cleaned = rawCode.trim().replace(Regex("\\s+"), "")
        val b64 = when {
            cleaned.startsWith(CODE_PREFIX, ignoreCase = true) -> cleaned.substring(CODE_PREFIX.length)
            else -> cleaned
        }
        require(b64.isNotEmpty()) { "Empty share code" }
        val compressed = Base64.getUrlDecoder().decode(b64)
        val rawJson = GZIPInputStream(ByteArrayInputStream(compressed)).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        val payload = json.decodeFromString<CompactSharePayload>(rawJson)
        require(payload.routines.isNotEmpty()) { "No routines found in code" }

        val byId = allExercises.associateBy { it.id }
        val byName = allExercises.associateBy { it.n.lowercase() }

        val decodedRoutines = payload.routines.mapIndexed { idx, r ->
            val newId = "r_${UUID.randomUUID().toString().take(8)}"
            val exercises = r.ex.map { ce ->
                val resolved = byId[ce.id]
                    ?: byName[ce.n.lowercase()]
                    ?: allExercises.firstOrNull { ce.n.isNotBlank() && it.n.lowercase().contains(ce.n.lowercase()) }
                RoutineExercise(
                    exerciseId = resolved?.id ?: ce.id,
                    sets = ce.s.coerceIn(1, 20),
                    mode = ce.m,
                    reps = ce.r.coerceIn(0, 200),
                    repsMin = ce.rMin.coerceIn(1, 100),
                    repsMax = ce.rMax.coerceIn(1, 150),
                    sec = ce.sec.coerceIn(5, 3600),
                    restSec = ce.rest,
                    prog = ce.p,
                    incKg = ce.inc.coerceIn(0.25, 25.0),
                    isBodyweight = ce.bw,
                    isPerSide = ce.ps,
                    supersetGroup = ce.ss
                )
            }
            Routine(
                id = newId,
                name = r.name.trim().ifBlank { "Shared Routine ${idx + 1}" },
                glyph = r.glyph.ifBlank { "barbell" },
                exercises = exercises,
                sortOrder = idx
            )
        }

        val decodedSchedule = payload.schedule?.let { sched ->
            (1..7).associateWith { day ->
                (sched[day] ?: emptyList()).mapNotNull { rIdx ->
                    decodedRoutines.getOrNull(rIdx)?.id
                }
            }
        }

        DecodedRoutineShare(routines = decodedRoutines, schedule = decodedSchedule)
    }

    private fun toCompactRoutine(
        routine: Routine,
        exerciseMap: Map<String, ExerciseItem>
    ): CompactSharedRoutine {
        return CompactSharedRoutine(
            name = routine.name,
            glyph = routine.glyph,
            ex = routine.exercises.map { ex ->
                CompactSharedExercise(
                    id = ex.exerciseId,
                    n = exerciseMap[ex.exerciseId]?.n.orEmpty(),
                    s = ex.sets,
                    m = ex.mode,
                    r = ex.reps,
                    rMin = ex.repsMin,
                    rMax = ex.repsMax,
                    sec = ex.sec,
                    rest = ex.restSec,
                    p = ex.prog,
                    inc = ex.incKg,
                    bw = ex.isBodyweight,
                    ps = ex.isPerSide,
                    ss = ex.supersetGroup
                )
            }
        )
    }

    private fun encodePayload(payload: CompactSharePayload): String {
        val rawBytes = json.encodeToString(payload).toByteArray(Charsets.UTF_8)
        val baos = ByteArrayOutputStream()
        GZIPOutputStream(baos).use { it.write(rawBytes) }
        val encoded = Base64.getUrlEncoder().withoutPadding().encodeToString(baos.toByteArray())
        return "$CODE_PREFIX$encoded"
    }

    /**
     * Generates a pure boolean QR matrix using ZXing (unit-testable on JVM).
     */
    fun encodeQrMatrix(content: String): QrMatrix {
        val hints = mapOf(
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M,
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 2
        )
        val bitMatrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, 0, 0, hints)
        val size = bitMatrix.width
        val modules = BooleanArray(size * size)
        for (y in 0 until size) {
            for (x in 0 until size) {
                modules[y * size + x] = bitMatrix.get(x, y)
            }
        }
        return QrMatrix(size = size, modules = modules)
    }

    /**
     * Renders a crisp scannable QR code Bitmap with openGym branded card framing.
     */
    fun renderQrBitmap(content: String, sizePx: Int = 680): Bitmap {
        val matrix = encodeQrMatrix(content)
        val bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.WHITE)
        val paint = Paint().apply {
            color = Color.parseColor("#0B0D11")
            isAntiAlias = false
            style = Paint.Style.FILL
        }
        val cell = sizePx.toFloat() / matrix.size.toFloat()
        for (y in 0 until matrix.size) {
            for (x in 0 until matrix.size) {
                if (matrix.get(x, y)) {
                    val left = x * cell
                    val top = y * cell
                    canvas.drawRect(left, top, left + cell + 0.5f, top + cell + 0.5f, paint)
                }
            }
        }
        return bmp
    }

    /**
     * Decodes a QR code string from an Android Bitmap (e.g. chosen from Android Photo Picker).
     */
    fun decodeQrFromBitmap(bitmap: Bitmap): String? {
        return runCatching {
            val scaled = if (bitmap.width > 1200 || bitmap.height > 1200) {
                val ratio = 1200f / maxOf(bitmap.width, bitmap.height)
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * ratio).toInt().coerceAtLeast(1),
                    (bitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else bitmap

            val w = scaled.width
            val h = scaled.height
            val pixels = IntArray(w * h)
            scaled.getPixels(pixels, 0, w, 0, 0, w, h)
            val source = RGBLuminanceSource(w, h, pixels)
            val binaryBitmap = BinaryBitmap(HybridBinarizer(source))
            val hints = mapOf(DecodeHintType.TRY_HARDER to true)
            QRCodeReader().decode(binaryBitmap, hints).text
        }.getOrNull()
    }

    fun shareQrImage(context: Context, title: String, shareCode: String, isEs: Boolean) {
        val qr = renderQrBitmap(shareCode, 760)
        // Wrap in a crisp dark openGym card with title & caption
        val cardW = 920
        val cardH = 1140
        val card = Bitmap.createBitmap(cardW, cardH, Bitmap.Config.ARGB_8888)
        val c = Canvas(card)
        c.drawColor(Color.parseColor("#0B0D11"))

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A3E635")
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9AA3B2")
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }

        c.drawText("openGym", cardW / 2f, 84f, brandPaint)
        c.drawText(title.take(30), cardW / 2f, 148f, titlePaint)
        c.drawBitmap(qr, (cardW - qr.width) / 2f, 196f, null)
        c.drawText(
            if (isEs) "Escanea o importa en Plan → Importar rutina" else "Scan or import in Plan → Import routine",
            cardW / 2f,
            1045f,
            subPaint
        )

        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "opengym_routine_qr.png")
        FileOutputStream(file).use { card.compress(Bitmap.CompressFormat.PNG, 95, it) }
        shareExportFile(context, file, "image/png", title, if (isEs) "Compartir QR de rutina" else "Share routine QR")
    }

    /**
     * Generates a clean, printable A4 PDF routine sheet with exercises, sets/reps, progression,
     * rest timers, barbell plate reference, and checkboxes for pen-and-paper logging.
     */
    fun generateAndShareRoutinePdf(
        context: Context,
        routines: List<Routine>,
        exerciseMap: Map<String, ExerciseItem>,
        gym: GymProfile,
        unit: WeightUnit,
        isEs: Boolean
    ): Boolean {
        if (routines.isEmpty()) return false
        return runCatching {
            val pdf = PdfDocument()
            val pageWidth = 595 // A4 at 72 dpi
            val pageHeight = 842
            val margin = 36f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#111318")
                textSize = 20f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#4D7C0F")
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#111318")
                textSize = 14f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#22262E")
                textSize = 10.5f
            }
            val mutedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#5C6470")
                textSize = 9.5f
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#D5DBE3")
                strokeWidth = 1f
            }
            val boxPaint = Paint().apply {
                color = Color.parseColor("#4A5160")
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }

            var pageNum = 1
            var page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas
            var y = 44f

            fun drawHeader() {
                canvas.drawText("OPENGYM · ${if (isEs) "HOJA DE ENTRENAMIENTO IMPRIMIBLE" else "PRINTABLE WORKOUT SHEET"}", margin, y, brandPaint)
                y += 22f
                val docTitle = if (routines.size == 1) routines.first().name else if (isEs) "Plan Semanal (${routines.size} rutinas)" else "Weekly Plan (${routines.size} routines)"
                canvas.drawText(docTitle, margin, y, titlePaint)
                y += 16f
                val platesStr = gym.ownedPlatesKg.sortedDescending().joinToString(" / ") {
                    UnitFormatter.formatWeightNumber(it, unit)
                }
                val gymInfo = "${gym.name} · ${if (isEs) "Barra" else "Bar"} ${UnitFormatter.formatWeight(gym.barWeightKg, unit)} · ${if (isEs) "Discos" else "Plates"}: $platesStr ${unit.label}"
                canvas.drawText(gymInfo, margin, y, mutedPaint)
                y += 12f
                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 18f
            }

            fun ensureSpace(needed: Float) {
                if (y + needed > pageHeight - 40f) {
                    pdf.finishPage(page)
                    pageNum++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    y = 44f
                }
            }

            drawHeader()

            routines.forEach { routine ->
                ensureSpace(64f)
                canvas.drawText(
                    "${routine.name} (${routine.exercises.size} ${if (isEs) "ejercicios" else "exercises"} · ${routine.exercises.sumOf { it.sets }} ${if (isEs) "series" else "sets"})",
                    margin,
                    y,
                    sectionPaint
                )
                y += 16f
                // Table header
                canvas.drawText(if (isEs) "Ejercicio" else "Exercise", margin, y, mutedPaint)
                canvas.drawText(if (isEs) "Objetivo" else "Target", 255f, y, mutedPaint)
                canvas.drawText(if (isEs) "Progresión" else "Progression", 345f, y, mutedPaint)
                canvas.drawText(if (isEs) "Series [✓]" else "Sets [✓]", 450f, y, mutedPaint)
                y += 6f
                canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
                y += 15f

                routine.exercises.forEachIndexed { idx, ex ->
                    ensureSpace(34f)
                    val item = exerciseMap[ex.exerciseId]
                    val exTitle = item?.let { ExerciseLocalization.exerciseName(it, isEs) } ?: ex.exerciseId
                    val ssPrefix = ex.supersetGroup?.let { "[SS $it] " } ?: ""
                    val targetTxt = when (ex.mode) {
                        "time" -> "${ex.sets} × ${ex.sec}s"
                        "cardio" -> "${ex.sets} × ${(ex.sec / 60).coerceAtLeast(1)} min"
                        else -> if (ex.prog == "double") "${ex.sets} × ${ex.repsMin}-${ex.repsMax}" else "${ex.sets} × ${ex.reps}"
                    }
                    val progLabel = ProgressionPolicy.entries.firstOrNull { it.id == ex.prog }?.displayLabel(isEs) ?: ex.prog
                    val restStr = ex.restSec?.let { " · ${it}s" } ?: ""

                    canvas.drawText("${idx + 1}. $ssPrefix${exTitle.take(34)}", margin, y, bodyPaint)
                    canvas.drawText(targetTxt, 255f, y, bodyPaint)
                    canvas.drawText("${progLabel.take(15)}$restStr", 345f, y, mutedPaint)

                    // Draw pen-and-paper checkboxes
                    val boxCount = ex.sets.coerceAtMost(6)
                    for (b in 0 until boxCount) {
                        val bx = 450f + b * 16f
                        canvas.drawRect(bx, y - 9f, bx + 11f, y + 2f, boxPaint)
                    }
                    y += 13f
                    val muscleTxt = item?.let {
                        "${ExerciseLocalization.targetMuscle(it.tg, isEs)} · ${ExerciseLocalization.equipment(it.eq, isEs)}"
                    } ?: ""
                    if (muscleTxt.isNotBlank()) {
                        canvas.drawText(muscleTxt, margin + 12f, y, mutedPaint)
                        y += 12f
                    }
                    canvas.drawLine(margin, y - 3f, pageWidth - margin, y - 3f, linePaint)
                    y += 10f
                }
                y += 14f
            }

            pdf.finishPage(page)

            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "opengym_routine_sheet.pdf")
            FileOutputStream(file).use { pdf.writeTo(it) }
            pdf.close()

            shareExportFile(
                context = context,
                file = file,
                mimeType = "application/pdf",
                subject = if (isEs) "Hoja de rutina openGym (PDF)" else "openGym Printable Routine Sheet (PDF)",
                chooserTitle = if (isEs) "Compartir o imprimir PDF" else "Share or Print PDF"
            )
            true
        }.getOrDefault(false)
    }

    /**
     * Generates a standards-compliant RFC 5545 iCalendar (`.ics`) document for Google Calendar
     * and standard calendar apps, scheduling recurring training days with exercise descriptions.
     */
    fun generateScheduleIcs(
        routines: List<Routine>,
        schedule: Map<Int, List<String>>,
        trainingMode: TrainingMode,
        exerciseMap: Map<String, ExerciseItem>,
        reminderHour: Int = 18,
        reminderMinute: Int = 0,
        isEs: Boolean = false,
        startDate: LocalDate = LocalDate.now(),
        weeksCount: Int = 8
    ): String {
        val routineById = routines.associateBy { it.id }
        val dtFmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss")
        val stamp = LocalDateTime.now().format(dtFmt)
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//openGym//Android Workout Planner 1.4.6//EN")
        sb.appendLine("CALSCALE:GREGORIAN")
        sb.appendLine("METHOD:PUBLISH")

        fun icsDayCode(weekday: Int): String = when (weekday) {
            1 -> "MO"
            2 -> "TU"
            3 -> "WE"
            4 -> "TH"
            5 -> "FR"
            6 -> "SA"
            else -> "SU"
        }

        fun escapeIcs(text: String): String = text
            .replace("\\", "\\\\")
            .replace(",", "\\,")
            .replace(";", "\\;")
            .replace("\n", "\\n")

        if (trainingMode == TrainingMode.FIXED_WEEK) {
            for (weekday in 1..7) {
                val ids = schedule[weekday].orEmpty()
                val dayRoutines = ids.mapNotNull { routineById[it] }
                if (dayRoutines.isEmpty()) continue

                // Find next occurrence of this weekday starting from startDate
                var firstDate = startDate
                while (firstDate.dayOfWeek.value != weekday) {
                    firstDate = firstDate.plusDays(1)
                }
                val startDt = firstDate.atTime(reminderHour.coerceIn(0, 23), reminderMinute.coerceIn(0, 59))
                val endDt = startDt.plusMinutes(60)
                val summary = dayRoutines.joinToString(" + ") { it.name }
                val desc = dayRoutines.joinToString("\n") { r ->
                    val exList = r.exercises.joinToString(", ") { re ->
                        val name = exerciseMap[re.exerciseId]?.let { ExerciseLocalization.exerciseName(it, isEs) } ?: re.exerciseId
                        "$name (${re.sets}x${if (re.mode == "time") "${re.sec}s" else re.reps})"
                    }
                    "${r.name}: $exList"
                }

                sb.appendLine("BEGIN:VEVENT")
                sb.appendLine("UID:opengym-wk-$weekday-${firstDate}@opengym.local")
                sb.appendLine("DTSTAMP:$stamp")
                sb.appendLine("DTSTART:${startDt.format(dtFmt)}")
                sb.appendLine("DTEND:${endDt.format(dtFmt)}")
                sb.appendLine("RRULE:FREQ=WEEKLY;COUNT=$weeksCount;BYDAY=${icsDayCode(weekday)}")
                sb.appendLine("SUMMARY:${escapeIcs("openGym: $summary")}")
                sb.appendLine("DESCRIPTION:${escapeIcs(desc)}")
                sb.appendLine("BEGIN:VALARM")
                sb.appendLine("TRIGGER:-PT30M")
                sb.appendLine("ACTION:DISPLAY")
                sb.appendLine("DESCRIPTION:${escapeIcs(summary)}")
                sb.appendLine("END:VALARM")
                sb.appendLine("END:VEVENT")
            }
        } else if (routines.isNotEmpty()) {
            // Rotation mode: schedule 3x per week (Mon/Wed/Fri) cycling through routines
            val trainingDays = setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY)
            var cursor = startDate
            var rotIdx = 0
            val totalEvents = (weeksCount * 3).coerceAtMost(24)
            var created = 0
            while (created < totalEvents) {
                if (cursor.dayOfWeek in trainingDays) {
                    val r = routines[rotIdx % routines.size]
                    val startDt = cursor.atTime(reminderHour.coerceIn(0, 23), reminderMinute.coerceIn(0, 59))
                    val endDt = startDt.plusMinutes(60)
                    val desc = r.exercises.joinToString(", ") { re ->
                        val name = exerciseMap[re.exerciseId]?.let { ExerciseLocalization.exerciseName(it, isEs) } ?: re.exerciseId
                        "$name (${re.sets}x${re.reps})"
                    }
                    sb.appendLine("BEGIN:VEVENT")
                    sb.appendLine("UID:opengym-rot-$created-$cursor@opengym.local")
                    sb.appendLine("DTSTAMP:$stamp")
                    sb.appendLine("DTSTART:${startDt.format(dtFmt)}")
                    sb.appendLine("DTEND:${endDt.format(dtFmt)}")
                    sb.appendLine("SUMMARY:${escapeIcs("openGym: ${r.name}")}")
                    sb.appendLine("DESCRIPTION:${escapeIcs(desc)}")
                    sb.appendLine("END:VEVENT")
                    rotIdx++
                    created++
                }
                cursor = cursor.plusDays(1)
            }
        }

        sb.appendLine("END:VCALENDAR")
        return sb.toString()
    }

    fun exportAndShareIcs(
        context: Context,
        routines: List<Routine>,
        schedule: Map<Int, List<String>>,
        trainingMode: TrainingMode,
        exerciseMap: Map<String, ExerciseItem>,
        reminderHour: Int,
        reminderMinute: Int,
        isEs: Boolean
    ): Boolean {
        val ics = generateScheduleIcs(
            routines = routines,
            schedule = schedule,
            trainingMode = trainingMode,
            exerciseMap = exerciseMap,
            reminderHour = reminderHour,
            reminderMinute = reminderMinute,
            isEs = isEs
        )
        return runCatching {
            val dir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(dir, "opengym_schedule.ics")
            file.writeText(ics, Charsets.UTF_8)
            shareExportFile(
                context = context,
                file = file,
                mimeType = "text/calendar",
                subject = if (isEs) "Horario openGym (.ics)" else "openGym Workout Schedule (.ics)",
                chooserTitle = if (isEs) "Exportar a Google Calendar (.ics)" else "Export to Calendar (.ics)"
            )
            true
        }.getOrDefault(false)
    }

    private fun shareExportFile(
        context: Context,
        file: File,
        mimeType: String,
        subject: String,
        chooserTitle: String
    ) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }
}
