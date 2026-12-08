package com.example.domain

import com.example.data.model.Routine
import com.example.data.model.RoutineExercise

data class StarterPlanDefinition(
    val key: String,
    val title: String,
    val titleEs: String,
    val subtitle: String,
    val subtitleEs: String,
    val isAwayPlan: Boolean,
    val daysPerWeek: Int,
    val routines: List<Routine>,
    val schedule: Map<Int, List<String>> // weekday (1=Mon..7=Sun) -> routine IDs
) {
    fun localizedTitle(isEs: Boolean): String = if (isEs) titleEs else title
    fun localizedSubtitle(isEs: Boolean): String = if (isEs) subtitleEs else subtitle

    fun localizedRoutines(isEs: Boolean): List<Routine> {
        if (!isEs) return routines
        return routines.map { r ->
            r.copy(name = routineNameEs[r.id] ?: r.name)
        }
    }

    companion object {
        private val routineNameEs = mapOf(
            "push" to "Día de Empuje",
            "pull" to "Día de Tirón",
            "legs" to "Día de Pierna",
            "upper-a" to "Torso A",
            "lower-a" to "Pierna A",
            "upper-b" to "Torso B",
            "lower-b" to "Pierna B",
            "fb-a" to "Cuerpo Completo A",
            "fb-b" to "Cuerpo Completo B",
            "fb-c" to "Cuerpo Completo C",
            "5x5-a" to "Fuerza 5×5 A",
            "5x5-b" to "Fuerza 5×5 B",
            "5x5-c" to "Fuerza 5×5 C",
            "home-a" to "En casa A",
            "home-b" to "En casa B",
            "db-a" to "Mancuernas A",
            "db-b" to "Mancuernas B",
            "band-a" to "Bandas A",
            "band-b" to "Bandas B",
            "hotel" to "Habitación de hotel"
        )
    }
}

object StarterPlans {
    private fun ex(
        id: String,
        sets: Int,
        reps: Int = 10,
        mode: String = "reps",
        sec: Int = 45,
        prog: String = if (mode == "time") "time" else "linear",
        isBodyweight: Boolean = false
    ) = RoutineExercise(
        exerciseId = id,
        sets = sets,
        mode = mode,
        reps = if (mode == "time") 0 else reps,
        repsMin = (reps - 2).coerceAtLeast(4),
        repsMax = reps + 2,
        sec = if (mode == "time") sec else 45,
        prog = prog,
        incKg = 2.5,
        isBodyweight = isBodyweight
    )

    val all: List<StarterPlanDefinition> = listOf(
        StarterPlanDefinition(
            key = "ppl",
            title = "Push, Pull, Legs",
            titleEs = "Empuje, Tirón, Pierna",
            subtitle = "3 days/wk · Classic hypertrophy & strength split",
            subtitleEs = "3 días/sem · División clásica de hipertrofia y fuerza",
            isAwayPlan = false,
            daysPerWeek = 3,
            routines = listOf(
                Routine(
                    id = "push",
                    name = "Push Day",
                    glyph = "barbell",
                    sortOrder = 0,
                    exercises = listOf(
                        ex("0025", 4, 8),
                        ex("0047", 3, 10),
                        ex("0426", 3, 10),
                        ex("0334", 3, 12),
                        ex("0241", 3, 12),
                        ex("0251", 3, 10, isBodyweight = true)
                    )
                ),
                Routine(
                    id = "pull",
                    name = "Pull Day",
                    glyph = "pullup",
                    sortOrder = 1,
                    exercises = listOf(
                        ex("2330", 4, 10),
                        ex("0027", 4, 8),
                        ex("1323", 3, 10),
                        ex("0031", 3, 10),
                        ex("0313", 3, 12)
                    )
                ),
                Routine(
                    id = "legs",
                    name = "Leg Day",
                    glyph = "legs",
                    sortOrder = 2,
                    exercises = listOf(
                        ex("0043", 4, 8),
                        ex("0085", 3, 10),
                        ex("0739", 3, 12),
                        ex("0585", 3, 12),
                        ex("0586", 3, 12),
                        ex("0605", 4, 15)
                    )
                )
            ),
            schedule = mapOf(
                1 to listOf("push"),
                3 to listOf("pull"),
                5 to listOf("legs")
            )
        ),
        StarterPlanDefinition(
            key = "upper-lower",
            title = "Upper / Lower",
            titleEs = "Torso / Pierna",
            subtitle = "4 days/wk · Balanced strength & volume",
            subtitleEs = "4 días/sem · Equilibrio de fuerza y volumen",
            isAwayPlan = false,
            daysPerWeek = 4,
            routines = listOf(
                Routine(
                    id = "upper-a",
                    name = "Upper A",
                    glyph = "barbell",
                    sortOrder = 0,
                    exercises = listOf(
                        ex("0025", 3, 8),
                        ex("2330", 3, 10),
                        ex("0047", 2, 10),
                        ex("1323", 2, 10),
                        ex("0334", 2, 12),
                        ex("0241", 2, 12),
                        ex("0031", 2, 12)
                    )
                ),
                Routine(
                    id = "lower-a",
                    name = "Lower A",
                    glyph = "legs",
                    sortOrder = 1,
                    exercises = listOf(
                        ex("0043", 3, 8),
                        ex("0085", 3, 8),
                        ex("0739", 2, 10),
                        ex("0586", 2, 12),
                        ex("0605", 3, 15)
                    )
                ),
                Routine(
                    id = "upper-b",
                    name = "Upper B",
                    glyph = "barbell",
                    sortOrder = 2,
                    exercises = listOf(
                        ex("0047", 3, 8),
                        ex("0027", 3, 8),
                        ex("0426", 2, 10),
                        ex("2330", 2, 10),
                        ex("0334", 2, 12),
                        ex("0241", 2, 12),
                        ex("0313", 2, 12)
                    )
                ),
                Routine(
                    id = "lower-b",
                    name = "Lower B",
                    glyph = "legs",
                    sortOrder = 3,
                    exercises = listOf(
                        ex("0739", 3, 10),
                        ex("0085", 2, 10),
                        ex("0585", 2, 12),
                        ex("0586", 3, 12),
                        ex("0605", 3, 15)
                    )
                )
            ),
            schedule = mapOf(
                1 to listOf("upper-a"),
                2 to listOf("lower-a"),
                4 to listOf("upper-b"),
                5 to listOf("lower-b")
            )
        ),
        StarterPlanDefinition(
            key = "full-body",
            title = "Full Body",
            titleEs = "Cuerpo Completo",
            subtitle = "3 days/wk · Compound lifts every session",
            subtitleEs = "3 días/sem · Básicos multiarticulares cada sesión",
            isAwayPlan = false,
            daysPerWeek = 3,
            routines = listOf(
                Routine(
                    id = "fb-a",
                    name = "Full Body A",
                    glyph = "figureStrength",
                    sortOrder = 0,
                    exercises = listOf(
                        ex("0043", 3, 8),
                        ex("0025", 3, 8),
                        ex("2330", 3, 10),
                        ex("0586", 3, 12),
                        ex("0334", 2, 12),
                        ex("0031", 2, 12)
                    )
                ),
                Routine(
                    id = "fb-b",
                    name = "Full Body B",
                    glyph = "figureStrength",
                    sortOrder = 1,
                    exercises = listOf(
                        ex("0085", 3, 8),
                        ex("0047", 3, 10),
                        ex("1323", 3, 10),
                        ex("0585", 3, 12),
                        ex("0334", 2, 12),
                        ex("0241", 2, 12)
                    )
                ),
                Routine(
                    id = "fb-c",
                    name = "Full Body C",
                    glyph = "figureStrength",
                    sortOrder = 2,
                    exercises = listOf(
                        ex("0739", 3, 10),
                        ex("0025", 2, 10),
                        ex("0027", 3, 10),
                        ex("0426", 2, 10),
                        ex("0586", 3, 12),
                        ex("0605", 3, 15)
                    )
                )
            ),
            schedule = mapOf(
                1 to listOf("fb-a"),
                3 to listOf("fb-b"),
                5 to listOf("fb-c")
            )
        ),
        StarterPlanDefinition(
            key = "5x5",
            title = "5×5 Strength",
            titleEs = "Fuerza 5×5",
            subtitle = "3 days/wk · Heavy linear barbell progression",
            subtitleEs = "3 días/sem · Progresión lineal con barra",
            isAwayPlan = false,
            daysPerWeek = 3,
            routines = listOf(
                Routine(
                    id = "5x5-a",
                    name = "5×5 A",
                    glyph = "barbell",
                    sortOrder = 0,
                    exercises = listOf(ex("0043", 5, 5), ex("0025", 5, 5), ex("0027", 5, 5))
                ),
                Routine(
                    id = "5x5-b",
                    name = "5×5 B",
                    glyph = "barbell",
                    sortOrder = 1,
                    exercises = listOf(ex("0085", 5, 5), ex("0426", 5, 5), ex("2330", 5, 5))
                ),
                Routine(
                    id = "5x5-c",
                    name = "5×5 C",
                    glyph = "barbell",
                    sortOrder = 2,
                    exercises = listOf(ex("0739", 5, 5), ex("0047", 5, 5), ex("1323", 5, 5))
                )
            ),
            schedule = mapOf(
                1 to listOf("5x5-a"),
                3 to listOf("5x5-b"),
                5 to listOf("5x5-c")
            )
        ),
        StarterPlanDefinition(
            key = "home-bw",
            title = "Bodyweight at home",
            titleEs = "Peso corporal en casa",
            subtitle = "3 days/wk · Zero equipment calisthenics",
            subtitleEs = "3 días/sem · Calistenia sin equipo",
            isAwayPlan = true,
            daysPerWeek = 3,
            routines = listOf(
                Routine(
                    id = "home-a",
                    name = "Bodyweight A",
                    glyph = "figureStrength",
                    sortOrder = 0,
                    exercises = listOf(
                        ex("0662", 3, 10, isBodyweight = true),
                        ex("1197", 3, 15, isBodyweight = true),
                        ex("3381", 3, 8, isBodyweight = true),
                        ex("2471", 3, 15, isBodyweight = true),
                        ex("0463", 3, mode = "time", sec = 40, isBodyweight = true)
                    )
                ),
                Routine(
                    id = "home-b",
                    name = "Bodyweight B",
                    glyph = "figureStrength",
                    sortOrder = 1,
                    exercises = listOf(
                        ex("2921", 3, 8, isBodyweight = true),
                        ex("0781", 3, 10, isBodyweight = true),
                        ex("0815", 3, 10, isBodyweight = true),
                        ex("0726", 3, 10, isBodyweight = true),
                        ex("0715", 3, mode = "time", sec = 30, isBodyweight = true)
                    )
                )
            ),
            schedule = mapOf(
                1 to listOf("home-a"),
                3 to listOf("home-b"),
                5 to listOf("home-a")
            )
        ),
        StarterPlanDefinition(
            key = "dumbbells",
            title = "Dumbbells only",
            titleEs = "Solo mancuernas",
            subtitle = "3 days/wk · Just a pair of dumbbells",
            subtitleEs = "3 días/sem · Con un par de mancuernas",
            isAwayPlan = true,
            daysPerWeek = 3,
            routines = listOf(
                Routine(
                    id = "db-a",
                    name = "Dumbbells A",
                    glyph = "dumbbell",
                    sortOrder = 0,
                    exercises = listOf(
                        ex("1760", 3, 10),
                        ex("2982", 3, 10),
                        ex("0293", 3, 10),
                        ex("0426", 3, 10),
                        ex("0294", 2, 12)
                    )
                ),
                Routine(
                    id = "db-b",
                    name = "Dumbbells B",
                    glyph = "dumbbell",
                    sortOrder = 1,
                    exercises = listOf(
                        ex("1459", 3, 10),
                        ex("2960", 3, 10),
                        ex("4742", 3, 12),
                        ex("0293", 3, 10),
                        ex("0334", 3, 12),
                        ex("0313", 2, 12)
                    )
                )
            ),
            schedule = mapOf(
                1 to listOf("db-a"),
                3 to listOf("db-b"),
                5 to listOf("db-a")
            )
        ),
        StarterPlanDefinition(
            key = "bands",
            title = "Resistance bands",
            titleEs = "Bandas de resistencia",
            subtitle = "3 days/wk · Bands anywhere",
            subtitleEs = "3 días/sem · Bandas en cualquier lugar",
            isAwayPlan = true,
            daysPerWeek = 3,
            routines = listOf(
                Routine(
                    id = "band-a",
                    name = "Bands A",
                    glyph = "figureStrength",
                    sortOrder = 0,
                    exercises = listOf(
                        ex("1004", 3, 15),
                        ex("0915", 3, 10),
                        ex("3896", 3, 12),
                        ex("0997", 3, 12),
                        ex("4063", 2, 15)
                    )
                ),
                Routine(
                    id = "band-b",
                    name = "Bands B",
                    glyph = "figureStrength",
                    sortOrder = 1,
                    exercises = listOf(
                        ex("4618", 3, 12),
                        ex("0909", 3, 10),
                        ex("0905", 3, 12),
                        ex("1503", 3, 15),
                        ex("4143", 2, 15)
                    )
                )
            ),
            schedule = mapOf(
                1 to listOf("band-a"),
                3 to listOf("band-b"),
                5 to listOf("band-a")
            )
        ),
        StarterPlanDefinition(
            key = "hotel",
            title = "Hotel room",
            titleEs = "En viaje / Hotel",
            subtitle = "2 days/wk · Quick travel maintenance",
            subtitleEs = "2 días/sem · Mantenimiento rápido de viaje",
            isAwayPlan = true,
            daysPerWeek = 2,
            routines = listOf(
                Routine(
                    id = "hotel",
                    name = "Hotel room",
                    glyph = "figureStrength",
                    sortOrder = 0,
                    exercises = listOf(
                        ex("0662", 3, 12, isBodyweight = true),
                        ex("1197", 3, 20, isBodyweight = true),
                        ex("3387", 3, 10, isBodyweight = true),
                        ex("0781", 3, 10, isBodyweight = true),
                        ex("2471", 3, 15, isBodyweight = true),
                        ex("0463", 3, mode = "time", sec = 45, isBodyweight = true)
                    )
                )
            ),
            schedule = mapOf(
                2 to listOf("hotel"),
                4 to listOf("hotel")
            )
        )
    )

    fun byKey(key: String): StarterPlanDefinition = all.firstOrNull { it.key == key } ?: all.first()
}
