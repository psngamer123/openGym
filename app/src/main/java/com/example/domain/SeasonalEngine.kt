package com.example.domain

import com.example.data.model.ActiveSeason
import com.example.data.model.SeasonalThemeMode
import com.example.data.model.UserSettings
import java.time.LocalDate
import java.time.Month

data class AdventDayItem(
    val day: Int,
    val titleEn: String,
    val titleEs: String,
    val challengeEn: String,
    val challengeEs: String,
    val rewardBadgeEn: String,
    val rewardBadgeEs: String,
    val emoji: String
)

object SeasonalEngine {
    fun resolveSeason(
        settings: UserSettings,
        today: LocalDate = LocalDate.now()
    ): ActiveSeason {
        if (!settings.moduleSeasonal) return ActiveSeason.NONE
        return when (settings.seasonalThemeMode) {
            SeasonalThemeMode.OFF -> ActiveSeason.NONE
            SeasonalThemeMode.CHRISTMAS -> ActiveSeason.CHRISTMAS
            SeasonalThemeMode.HALLOWEEN -> ActiveSeason.HALLOWEEN
            SeasonalThemeMode.SPRING -> ActiveSeason.SPRING
            SeasonalThemeMode.AUTO -> resolveCalendarSeason(today)
        }
    }

    fun resolveCalendarSeason(today: LocalDate): ActiveSeason {
        return when (today.month) {
            Month.DECEMBER -> ActiveSeason.CHRISTMAS
            Month.JANUARY -> if (today.dayOfMonth <= 6) ActiveSeason.CHRISTMAS else ActiveSeason.NONE
            Month.OCTOBER -> if (today.dayOfMonth >= 15) ActiveSeason.HALLOWEEN else ActiveSeason.NONE
            Month.MARCH -> if (today.dayOfMonth >= 20) ActiveSeason.SPRING else ActiveSeason.NONE
            Month.APRIL -> ActiveSeason.SPRING
            Month.MAY -> if (today.dayOfMonth <= 15) ActiveSeason.SPRING else ActiveSeason.NONE
            else -> ActiveSeason.NONE
        }
    }

    fun isAdventDoorUnlockable(
        day: Int,
        settings: UserSettings,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        if (day !in 1..24) return false
        if (settings.seasonalThemeMode == SeasonalThemeMode.CHRISTMAS && today.month != Month.DECEMBER) {
            return true
        }
        return today.month == Month.DECEMBER && day <= today.dayOfMonth
    }

    fun shouldShowAdventCalendar(
        settings: UserSettings,
        today: LocalDate = LocalDate.now()
    ): Boolean {
        if (!settings.moduleSeasonal) return false
        return resolveSeason(settings, today) == ActiveSeason.CHRISTMAS
    }

    val adventDays: List<AdventDayItem> = listOf(
        AdventDayItem(1, "First Spark", "Primera chispa", "Complete 5 minutes of joint mobility before your first set.", "Haz 5 minutos de movilidad articular antes de tu primera serie.", "Frost Warmup", "Calentamiento Glacial", "❄️"),
        AdventDayItem(2, "Slow Eccentric", "Excéntrica lenta", "Use a controlled 3-second lowering tempo on 2 working sets.", "Aplica una bajada controlada de 3 segundos en 2 series efectivas.", "Tempo Master", "Maestro del Tempo", "⏱️"),
        AdventDayItem(3, "Hydration Check", "Hidratación top", "Drink at least 750 ml of water during your training session.", "Bebe al menos 750 ml de agua durante tu entrenamiento.", "Pure Fuel", "Combustible Puro", "💧"),
        AdventDayItem(4, "Core Finisher", "Remate de core", "Add 2 plank or dead-bug sets at the end of today's workout.", "Añade 2 series de plancha o dead-bug al final de la sesión.", "Iron Trunk", "Tronco de Hierro", "🛡️"),
        AdventDayItem(5, "Grip Focus", "Agarre firme", "Finish your session with a 45-second dead hang or farmer carry.", "Cierra la sesión con 45 s de colgado en barra o paseo del granjero.", "Steel Grip", "Agarre de Acero", "✊"),
        AdventDayItem(6, "Perfect Form", "Técnica perfecta", "Log RPE/RIR honestly on every working set today.", "Registra el RPE/RIR con honestidad en cada serie efectiva hoy.", "Form Purist", "Purista Técnico", "🎯"),
        AdventDayItem(7, "Active Recovery", "Recuperación activa", "Take a brisk 20-minute walk to boost recovery between lifts.", "Haz una caminata rápida de 20 minutos para acelerar tu recuperación.", "Snow Walker", "Caminante Invernal", "🥾"),
        AdventDayItem(8, "Unilateral Balance", "Equilibrio unilateral", "Include at least one single-arm or single-leg exercise today.", "Incluye al menos un ejercicio unilateral (un brazo o una pierna).", "Symmetry Star", "Estrella Simétrica", "⚖️"),
        AdventDayItem(9, "No-Phone Rest", "Descanso enfocado", "Use the built-in rest timer without scrolling between sets.", "Usa el temporizador de descanso sin distraerte entre series.", "Laser Focus", "Enfoque Láser", "🔔"),
        AdventDayItem(10, "Back Health", "Espalda fuerte", "Add 2 light sets of face pulls or band pull-aparts.", "Añade 2 series ligeras de face pulls o aperturas con banda.", "Posture Shield", "Escudo Postural", "🎄"),
        AdventDayItem(11, "Micro-Load PR", "Micro-progresión", "Add +1 rep or +1.25 kg on your primary compound lift.", "Suma +1 repetición o +1.25 kg en tu ejercicio compuesto principal.", "PR Hunter", "Cazador de PR", "⚡"),
        AdventDayItem(12, "Halfway Celebration", "Mitad del Adviento", "Review your monthly stats and set one goal for the next 12 days.", "Revisa tus estadísticas mensuales y fija una meta para los próximos 12 días.", "Midwinter Flame", "Llama de Solsticio", "🔥"),
        AdventDayItem(13, "Full Range", "Rango completo", "Pause 1 full second at the bottom of your main compound movement.", "Haz una pausa de 1 segundo abajo en tu movimiento principal.", "Deep Control", "Control Profundo", "🏔️"),
        AdventDayItem(14, "Calves & Ankles", "Gemelos y tobillos", "Add 3 crisp sets of calf raises with a full stretch.", "Suma 3 series estrictas de elevación de talones con estiramiento completo.", "Spring Step", "Paso Elástico", "🦌"),
        AdventDayItem(15, "Protein Target", "Meta de proteína", "Hit your daily protein target and log your body weight.", "Cumple tu objetivo diario de proteína y registra tu peso corporal.", "Builder Badge", "Insignia Constructor", "🍗"),
        AdventDayItem(16, "Superset Spark", "Chispa en superserie", "Link two antagonist isolation exercises in a clean superset.", "Enlaza dos ejercicios antagonistas de aislamiento en superserie.", "Combo Spirit", "Espíritu Combo", "✨"),
        AdventDayItem(17, "Breathing Brace", "Respiración y brace", "Practice diaphragmatic bracing before every heavy rep.", "Practica el bracing diafragmático antes de cada repetición pesada.", "Core Vault", "Bóveda Central", "💨"),
        AdventDayItem(18, "Streak Guardian", "Guardián de racha", "Protect your weekly streak — even a 20-minute express session counts.", "Protege tu racha semanal: incluso una sesión exprés de 20 min cuenta.", "Frost Guardian", "Guardián Glacial", "☃️"),
        AdventDayItem(19, "Stretch & Unwind", "Estira y suelta", "Spend 8 minutes stretching hips, lats, and chest after training.", "Dedica 8 minutos a estirar cadera, dorsales y pecho tras entrenar.", "Zen Athlete", "Atleta Zen", "🧘"),
        AdventDayItem(20, "Posterior Chain", "Cadena posterior", "Give extra attention to hamstrings, glutes, or upper back today.", "Dedica atención extra a isquios, glúteos o espalda alta hoy.", "Power Chain", "Cadena de Potencia", "⛓️"),
        AdventDayItem(21, "Solstice Grind", "Solsticio de hierro", "Beat last week's total sets or volume on one focus exercise.", "Supera las series o el volumen de la semana pasada en un ejercicio clave.", "Solstice Crown", "Corona del Solsticio", "👑"),
        AdventDayItem(22, "Notes & Reflection", "Notas y reflexión", "Write a short cue note on your toughest exercise for next session.", "Escribe una nota técnica en tu ejercicio más exigente para la próxima vez.", "Smart Lifter", "Atleta Inteligente", "📝"),
        AdventDayItem(23, "Festive Pump", "Pump festivo", "Finish with a safe controlled drop set on your favorite isolation lift.", "Termina con un drop set controlado en tu ejercicio de aislamiento favorito.", "Holiday Pump", "Pump Navideño", "🎁"),
        AdventDayItem(24, "openGym Legend", "Leyenda openGym", "You made it to Day 24! Shake your phone for snow and celebrate your consistency.", "¡Llegaste al día 24! Agita el teléfono para ver nieve y celebra tu constancia.", "Winter Legend", "Leyenda Invernal", "🌟")
    )
}
