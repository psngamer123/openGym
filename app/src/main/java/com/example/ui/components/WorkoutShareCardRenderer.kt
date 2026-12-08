package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.example.domain.ExerciseLocalization
import com.example.domain.UnitFormatter
import com.example.domain.WeekStreakInfo
import com.example.domain.WorkoutToolsEngine
import java.io.File
import java.io.FileOutputStream

object WorkoutShareCardRenderer {

    fun shareWorkoutImageCard(
        context: Context,
        workout: WorkoutLog,
        unit: WeightUnit,
        accentArgb: Int,
        weekStreak: WeekStreakInfo?,
        showMotivation: Boolean,
        isEs: Boolean
    ) {
        val result = runCatching {
            val bitmap = renderSummaryBitmap(
                workout = workout,
                unit = unit,
                accentArgb = accentArgb,
                weekStreak = weekStreak,
                showMotivation = showMotivation,
                isEs = isEs
            )
            val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
            val file = File(dir, "opengym_workout_${workout.id.take(8)}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 95, out)
            }
            bitmap.recycle()
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, workout.routineName)
                putExtra(Intent.EXTRA_TEXT, WorkoutToolsEngine.formatShareableSummary(workout, unit, isEs))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, if (isEs) "Compartir tarjeta" else "Share summary card")
            )
        }
        if (result.isFailure) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_SUBJECT, workout.routineName)
                putExtra(Intent.EXTRA_TEXT, WorkoutToolsEngine.formatShareableSummary(workout, unit, isEs))
            }
            context.startActivity(
                Intent.createChooser(fallback, if (isEs) "Compartir entrenamiento" else "Share workout")
            )
        }
    }

    private fun renderSummaryBitmap(
        workout: WorkoutLog,
        unit: WeightUnit,
        accentArgb: Int,
        weekStreak: WeekStreakInfo?,
        showMotivation: Boolean,
        isEs: Boolean
    ): Bitmap {
        val w = 1080
        val h = 1350
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Obsidian gradient backdrop
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                Color.parseColor("#0B0D0C"),
                Color.parseColor("#111714"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Subtle accent radial glow in top-right
        val accentWithAlpha = Color.argb(
            62,
            Color.red(accentArgb),
            Color.green(accentArgb),
            Color.blue(accentArgb)
        )
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.85f, h * 0.12f, 520f,
                accentWithAlpha, Color.TRANSPARENT,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w * 0.85f, h * 0.12f, 520f, glowPaint)

        // Outer border frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 3f
            color = Color.argb(65, Color.red(accentArgb), Color.green(accentArgb), Color.blue(accentArgb))
        }
        canvas.drawRoundRect(RectF(36f, 36f, w - 36f, h - 36f), 44f, 44f, framePaint)

        // Brand badge
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 44f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText("openGym", 84f, 128f, brandPaint)

        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9CA3AF")
            textSize = 32f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(workout.dateIso, w - 84f, 124f, datePaint)

        // Headline & Routine Name
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 64f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val titleText = workout.routineName.take(26)
        canvas.drawText(titleText, 84f, 232f, titlePaint)

        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#A1A8A4")
            textSize = 34f
        }
        val subtitle = if (isEs) "Entrenamiento completado" else "Workout Completed"
        canvas.drawText(subtitle, 84f, 286f, subtitlePaint)

        // Optional Streak Pill
        var cursorY = 330f
        if (showMotivation && weekStreak != null && weekStreak.current > 0) {
            val pillRect = RectF(84f, cursorY, 540f, cursorY + 72f)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(40, Color.red(accentArgb), Color.green(accentArgb), Color.blue(accentArgb))
            }
            canvas.drawRoundRect(pillRect, 36f, 36f, pillBg)
            canvas.drawRoundRect(pillRect, 36f, 36f, framePaint)
            val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentArgb
                textSize = 32f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val streakLabel = if (isEs) {
                "Racha activa: ${weekStreak.current} sem."
            } else {
                "Active streak: ${weekStreak.current} wks"
            }
            canvas.drawText(streakLabel, 118f, cursorY + 48f, streakPaint)
            cursorY += 108f
        } else {
            cursorY += 20f
        }

        // 3 KPI Tiles
        val cardBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#171C19") }
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = Color.parseColor("#2A322E")
        }
        val kpiValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val kpiLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9CA3AF")
            textSize = 28f
            textAlign = Paint.Align.CENTER
        }

        val durationMin = (workout.durationSec / 60).coerceAtLeast(1)
        val kpis = listOf(
            (if (isEs) "Duración" else "Duration") to "${durationMin}m",
            (if (isEs) "Series" else "Sets") to "${workout.totalSets}",
            (if (isEs) "Volumen" else "Volume") to UnitFormatter.formatVolume(workout.totalVolumeKg, unit)
        )
        val tileGap = 24f
        val tileW = (w - 168f - tileGap * 2) / 3f
        kpis.forEachIndexed { idx, (label, value) ->
            val left = 84f + idx * (tileW + tileGap)
            val rect = RectF(left, cursorY, left + tileW, cursorY + 170f)
            canvas.drawRoundRect(rect, 28f, 28f, cardBg)
            canvas.drawRoundRect(rect, 28f, 28f, cardBorder)
            kpiValuePaint.color = if (idx == 2) accentArgb else Color.WHITE
            canvas.drawText(value, left + tileW / 2f, cursorY + 86f, kpiValuePaint)
            canvas.drawText(label, left + tileW / 2f, cursorY + 136f, kpiLabelPaint)
        }
        cursorY += 210f

        // PR Trophy Banner (if any)
        val prNames = workout.entries.mapNotNull { entry ->
            if (entry.sets.any { it.isPrWeight || it.isPrE1rm || it.isPrVolume }) {
                ExerciseLocalization.exerciseNameByIdOrRaw(entry.exerciseId, entry.exerciseName, isEs)
            } else null
        }
        if (prNames.isNotEmpty()) {
            val prBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#2B2210") }
            val prBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
                color = Color.parseColor("#F59E0B")
            }
            val prRect = RectF(84f, cursorY, w - 84f, cursorY + 124f)
            canvas.drawRoundRect(prRect, 26f, 26f, prBg)
            canvas.drawRoundRect(prRect, 26f, 26f, prBorder)
            val prTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor("#FBBF24")
                textSize = 34f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val prSub = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 28f
            }
            canvas.drawText(
                if (isEs) "${prNames.size} Récords personales (PR)" else "${prNames.size} New Personal Records",
                116f,
                cursorY + 52f,
                prTitle
            )
            canvas.drawText(prNames.take(3).joinToString(" · ").take(46), 116f, cursorY + 96f, prSub)
            cursorY += 156f
        }

        // Top Exercises List
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentArgb
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(
            if (isEs) "EJERCICIOS REALIZADOS" else "EXERCISES COMPLETED",
            84f,
            cursorY + 26f,
            sectionPaint
        )
        cursorY += 56f

        val exNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val exDetailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#9CA3AF")
            textSize = 28f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            textAlign = Paint.Align.RIGHT
        }

        workout.entries.take(6).forEach { entry ->
            if (cursorY + 88f > h - 130f) return@forEach
            val rowRect = RectF(84f, cursorY, w - 84f, cursorY + 78f)
            canvas.drawRoundRect(rowRect, 20f, 20f, cardBg)
            val exName = ExerciseLocalization.exerciseNameByIdOrRaw(entry.exerciseId, entry.exerciseName, isEs).take(28)
            val workSets = entry.sets.filter { !it.isWarmup }
            val best = workSets.maxByOrNull { it.weightKg }
            val detail = if (best != null && best.weightKg > 0.0) {
                "${workSets.size}× · ${UnitFormatter.formatWeight(best.weightKg, unit)}"
            } else {
                "${workSets.size} ${if (isEs) "series" else "sets"}"
            }
            canvas.drawText(exName, 114f, cursorY + 50f, exNamePaint)
            canvas.drawText(detail, w - 114f, cursorY + 50f, exDetailPaint)
            cursorY += 92f
        }

        // Footer
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#6B7280")
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
            if (isEs) "Registrado con openGym · Entrena con constancia" else "Logged with openGym · Train consistently",
            w / 2f,
            h - 74f,
            footerPaint
        )

        return bitmap
    }
}
