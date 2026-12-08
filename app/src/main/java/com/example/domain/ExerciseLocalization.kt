package com.example.domain

import com.example.data.model.ExerciseItem

object ExerciseLocalization {

    private val bodyPartEs = mapOf(
        "back" to "Espalda",
        "cardio" to "Cardio",
        "chest" to "Pecho",
        "full body" to "Cuerpo completo",
        "lower arms" to "Antebrazos",
        "lower legs" to "Pantorrillas",
        "neck" to "Cuello",
        "shoulders" to "Hombros",
        "upper arms" to "Brazos",
        "upper legs" to "Piernas",
        "waist" to "Abdomen"
    )

    private val targetMuscleEs = mapOf(
        "abductors" to "Abductores",
        "abs" to "Abdominales",
        "adductors" to "Aductores",
        "biceps" to "Bíceps",
        "calves" to "Gemelos",
        "cardiovascular system" to "Sistema cardiovascular",
        "delts" to "Deltoides",
        "forearms" to "Antebrazos",
        "front delts" to "Deltoides frontal",
        "glutes" to "Glúteos",
        "hamstrings" to "Isquiotibiales",
        "lats" to "Dorsales",
        "levator scapulae" to "Elevador de la escápula",
        "pectorals" to "Pectorales",
        "quads" to "Cuádriceps",
        "rear delts" to "Deltoides posterior",
        "serratus anterior" to "Serrato anterior",
        "side delts" to "Deltoides lateral",
        "spine" to "Zona lumbar / Espina",
        "traps" to "Trapecios",
        "triceps" to "Tríceps",
        "upper back" to "Espalda alta"
    )

    private val equipmentEs = mapOf(
        "assisted" to "Asistido",
        "band" to "Banda elástica",
        "barbell" to "Barra",
        "body weight" to "Peso corporal",
        "bosu ball" to "Bosu",
        "cable" to "Polea",
        "dumbbell" to "Mancuernas",
        "elliptical machine" to "Elíptica",
        "ez barbell" to "Barra Z",
        "hammer" to "Máquina Hammer",
        "kettlebell" to "Pesa rusa",
        "leverage machine" to "Máquina de palanca",
        "medicine ball" to "Balón medicinal",
        "olympic barbell" to "Barra olímpica",
        "other" to "Otro",
        "resistance band" to "Banda de resistencia",
        "roller" to "Rodillo",
        "rope" to "Cuerda",
        "skierg machine" to "SkiErg",
        "sled machine" to "Prensa / Trineo",
        "smith machine" to "Máquina Smith",
        "stability ball" to "Fitball",
        "stationary bike" to "Bicicleta estática",
        "stepmill machine" to "Escaladora",
        "tire" to "Neumático",
        "trap bar" to "Barra hexagonal",
        "upper body ergometer" to "Ergómetro brazos",
        "weighted" to "Lastrado",
        "wheel roller" to "Rueda abdominal"
    )

    private val commonNameEsById = mapOf(
        "0025" to "Press de banca con barra",
        "0027" to "Remo inclinado con barra",
        "0031" to "Curl de bíceps con barra",
        "0032" to "Peso muerto con barra",
        "0043" to "Sentadilla profunda con barra",
        "0047" to "Press inclinado con barra",
        "0085" to "Peso muerto rumano con barra",
        "0241" to "Extensión de tríceps en polea",
        "0251" to "Fondos en paralelas (pecho)",
        "0279" to "Flexiones declinadas",
        "0283" to "Flexiones diamante",
        "0293" to "Remo con mancuernas",
        "0294" to "Curl con mancuernas",
        "0313" to "Curl martillo con mancuernas",
        "0334" to "Elevaciones laterales con mancuernas",
        "0426" to "Press militar sentado con mancuernas",
        "0463" to "Plancha frontal",
        "0464" to "Plancha con giro",
        "0472" to "Elevación de piernas colgado",
        "0493" to "Flexiones inclinadas (apoyo elevado)",
        "0499" to "Remo invertido",
        "0585" to "Curl femoral tumbado en máquina",
        "0586" to "Extensión de cuádriceps en máquina",
        "0605" to "Elevación de gemelos de pie",
        "0652" to "Dominadas",
        "0662" to "Flexiones clásicas",
        "0715" to "Plancha lateral",
        "0726" to "Puente de glúteo a una pierna",
        "0739" to "Prensa de piernas en máquina",
        "0781" to "Zancada estática (Split Squat)",
        "0815" to "Sentadilla sumo",
        "0970" to "Dominadas asistidas con banda",
        "1163" to "Elevación de piernas tumbado",
        "1174" to "Flexiones diamante de rodillas",
        "1197" to "Sentadilla con peso corporal",
        "1323" to "Remo sentado en polea",
        "1326" to "Dominadas supinas (Chin-Up)",
        "1459" to "Zancada con mancuernas",
        "1760" to "Sentadilla Goblet con mancuerna",
        "2300" to "Remo invertido con rodillas flexionadas",
        "2330" to "Jalón al pecho en polea",
        "2398" to "Flexiones agarre cerrado de rodillas",
        "2471" to "Puente de glúteo a dos piernas",
        "2831" to "Flexiones pica en banco",
        "2921" to "Flexiones en pica",
        "2960" to "Press de pecho con mancuernas",
        "2982" to "Peso muerto rumano con mancuernas",
        "2984" to "Sentadilla pistol a cajón",
        "3211" to "Flexiones de rodillas",
        "3239" to "Plancha de rodillas tocando hombros",
        "3294" to "Flexiones arquero",
        "3381" to "Fondos en silla",
        "3387" to "Fondos entre sillas",
        "3743" to "Sentadilla búlgara",
        "0011" to "Elevación de rodillas asistida",
        "0017" to "Dominadas asistidas",
        "0019" to "Fondos asistidos de tríceps",
        "0129" to "Fondos en banco (rodillas flexionadas)",
        "0259" to "Flexiones agarre cerrado",
        "2135" to "Plancha frontal lastrada",
        // Built-in expansion pack (Yoga, Mobility, Conditioning, Muay Thai, Calisthenics, Pilates)
        "og_child_pose" to "Postura del niño",
        "og_cat_cow" to "Estiramiento gato-vaca",
        "og_downward_dog" to "Perro boca abajo",
        "og_cobra_stretch" to "Estiramiento de cobra",
        "og_hamstring_stretch" to "Estiramiento de isquiotibiales sentado",
        "og_hip_flexor_stretch" to "Estiramiento de flexor de cadera",
        "og_shoulder_dislocate" to "Dislocaciones de hombro con banda",
        "og_foam_roll_thoracic" to "Rodillo de espuma dorsal",
        "og_landmine_press" to "Press Landmine",
        "og_turkish_getup" to "Levantamiento turco",
        "og_clean_and_press" to "Cargada y press con barra",
        "og_kettlebell_swing" to "Balanceo con pesa rusa (Kettlebell Swing)",
        "og_farmer_carry" to "Paseo del granjero",
        "og_battle_ropes" to "Cuerdas de batalla alternas",
        "og_pistol_squat" to "Sentadilla pistol a una pierna",
        "og_box_jump" to "Salto al cajón",
        "og_sled_push" to "Empuje de trineo",
        "og_pec_deck_fly" to "Aperturas en máquina Peck Deck",
        "og_cable_woodchopper" to "Leñador en polea",
        "og_ab_wheel" to "Rueda abdominal",
        "og_stationary_bike" to "Bicicleta estática",
        "og_rowing_ergometer" to "Remo en ergómetro",
        "og_jump_rope" to "Salto a la comba",
        "og_muay_thai_roundhouse" to "Patada circular de Muay Thai",
        "og_muay_thai_teep" to "Patada frontal Teep de Muay Thai",
        "og_muay_thai_clinch_knee" to "Rodillazos en clinch de Muay Thai",
        "og_muay_thai_elbows" to "Codazos de Muay Thai",
        "og_shadowboxing" to "Boxeo de sombra (combinaciones)",
        "og_heavy_bag_combos" to "Combinaciones en saco de boxeo",
        "og_bar_muscle_up" to "Muscle-up en barra",
        "og_wall_handstand_pushup" to "Flexiones haciendo el pino en pared",
        "og_parallettes_l_sit" to "L-Sit en paralelas",
        "og_dragon_flag" to "Bandera del dragón (Dragon Flag)",
        "og_hollow_body_hold" to "Posición hueca (Hollow Body)",
        "og_planche_lean" to "Inclinación de planche",
        "og_pilates_hundred" to "El cien de Pilates",
        "og_bird_dog" to "Perro-pájaro (Bird Dog)",
        "og_dead_bug" to "Bicho muerto (Dead Bug)",
        "og_clamshell" to "Almeja de cadera (Clamshell)",
        "og_90_90_hip_switch" to "Movilidad de cadera 90/90",
        "og_pigeon_pose" to "Postura de la paloma",
        "og_worlds_greatest_stretch" to "El mejor estiramiento del mundo"
    )

    fun bodyPart(bp: String, isEs: Boolean): String {
        val clean = bp.trim().lowercase()
        if (!isEs) return bp.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        return bodyPartEs[clean] ?: bp.replaceFirstChar { it.uppercase() }
    }

    fun targetMuscle(tg: String, isEs: Boolean): String {
        val clean = tg.trim().lowercase()
        if (!isEs) return tg.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        return targetMuscleEs[clean] ?: tg.replaceFirstChar { it.uppercase() }
    }

    fun equipment(eq: String, isEs: Boolean): String {
        val clean = eq.trim().lowercase()
        if (!isEs) return eq.split(" ").joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
        return equipmentEs[clean] ?: eq.replaceFirstChar { it.uppercase() }
    }

    fun exerciseName(item: ExerciseItem, isEs: Boolean): String {
        if (!isEs || item.isCustom) return item.displayName
        commonNameEsById[item.id]?.let { return it }
        return translateExerciseTitleHeuristic(item.n)
    }

    fun exerciseNameByIdOrRaw(id: String, rawEnglishName: String, isEs: Boolean): String {
        if (!isEs) {
            return rawEnglishName.split(" ").joinToString(" ") { w ->
                if (w.isEmpty()) w else w.replaceFirstChar { it.uppercase() }
            }
        }
        commonNameEsById[id]?.let { return it }
        return translateExerciseTitleHeuristic(rawEnglishName)
    }

    private fun translateExerciseTitleHeuristic(raw: String): String {
        val lower = raw.trim().lowercase()
        if (lower.isEmpty()) return raw
        var out = lower
        val replacements = listOf(
            "barbell bench press" to "Press de banca con barra",
            "incline bench press" to "Press inclinado",
            "decline bench press" to "Press declinado",
            "overhead press" to "Press militar",
            "shoulder press" to "Press de hombros",
            "chest press" to "Press de pecho",
            "leg press" to "Prensa de piernas",
            "knee push-up" to "Flexiones de rodillas",
            "kneeling push-up" to "Flexiones de rodillas",
            "incline push-up" to "Flexiones inclinadas",
            "decline push-up" to "Flexiones declinadas",
            "wall push-up" to "Flexiones en pared",
            "push-up" to "Flexiones",
            "push up" to "Flexiones",
            "pull-up" to "Dominadas",
            "chin-up" to "Dominadas supinas",
            "lat pulldown" to "Jalón al pecho",
            "pulldown" to "Jalón en polea",
            "romanian deadlift" to "Peso muerto rumano",
            "deadlift" to "Peso muerto",
            "bulgarian split squat" to "Sentadilla búlgara",
            "goblet squat" to "Sentadilla goblet",
            "split squat" to "Sentadilla dividida",
            "front squat" to "Sentadilla frontal",
            "squat" to "Sentadilla",
            "lunge" to "Zancada",
            "glute bridge" to "Puente de glúteo",
            "hip thrust" to "Empuje de cadera",
            "calf raise" to "Elevación de gemelos",
            "lateral raise" to "Elevación lateral",
            "front raise" to "Elevación frontal",
            "bent over row" to "Remo inclinado",
            "seated row" to "Remo sentado",
            "inverted row" to "Remo invertido",
            "row" to "Remo",
            "bicep curl" to "Curl de bíceps",
            "hammer curl" to "Curl martillo",
            "curl" to "Curl",
            "triceps extension" to "Extensión de tríceps",
            "leg extension" to "Extensión de cuádriceps",
            "leg curl" to "Curl femoral",
            "tricep dip" to "Fondos de tríceps",
            "chest dip" to "Fondos de pecho",
            "bench dip" to "Fondos en banco",
            "dip" to "Fondos",
            "front plank" to "Plancha frontal",
            "side plank" to "Plancha lateral",
            "plank" to "Plancha",
            "crunch" to "Encogimiento abdominal",
            "leg raise" to "Elevación de piernas",
            "barbell" to "con barra",
            "dumbbell" to "con mancuernas",
            "kettlebell" to "con pesa rusa",
            "cable" to "en polea",
            "band" to "con banda",
            "smith" to "en Smith",
            "machine" to "en máquina",
            "seated" to "sentado",
            "standing" to "de pie",
            "lying" to "tumbado",
            "single leg" to "a una pierna",
            "single arm" to "a un brazo",
            "one arm" to "a un brazo",
            "assisted" to "asistido",
            "roundhouse kick" to "patada circular",
            "shadowboxing" to "boxeo de sombra",
            "handstand push-up" to "flexiones en pino",
            "clamshell" to "almeja de cadera",
            "bird dog" to "perro-pájaro",
            "dead bug" to "bicho muerto"
        )
        for ((k, v) in replacements) {
            if (k in out) {
                out = out.replace(k, v)
            }
        }
        return out.replace(Regex("\\s+"), " ").trim().replaceFirstChar { it.uppercase() }
    }
}
