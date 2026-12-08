package com.example.domain

import android.content.res.Resources
import com.example.data.model.AppLanguage
import com.example.data.model.BodyWeightEntry
import com.example.data.model.ExerciseItem
import com.example.data.model.HealthCondition
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

enum class AlertSeverity {
    INFO,
    CAUTION,
    AVOID
}

data class MedicalAlert(
    val condition: HealthCondition?,
    val severity: AlertSeverity,
    val title: String,
    val detail: String
)

data class SafeLimitAdvice(
    val hasCompleteProfile: Boolean,
    val profileSummary: String,
    val recommendedMaxLoadKg: Double?,
    val loadGuidance: String,
    val repsAndIntensity: String,
    val recoveryNote: String
)

data class ExerciseGuidance(
    val benefits: String,
    val howToSteps: List<String>,
    val breathingCue: String,
    val safeLimit: SafeLimitAdvice,
    val medicalAlerts: List<MedicalAlert>,
    val highestSeverity: AlertSeverity,
    val safeAlternative: ExerciseItem?
)

object ExerciseSafetyAdvisor {

    fun isSpanishActive(language: AppLanguage): Boolean {
        return when (language) {
            AppLanguage.ES -> true
            AppLanguage.SYSTEM -> {
                val sysLang = runCatching { Resources.getSystem().configuration.locales[0].language }.getOrNull()
                val defLang = Locale.getDefault().language
                sysLang?.startsWith("es", ignoreCase = true) == true || defLang.startsWith("es", ignoreCase = true)
            }
            else -> false
        }
    }

    fun buildGuidance(
        exercise: ExerciseItem,
        settings: UserSettings,
        bodyWeights: List<BodyWeightEntry>,
        exerciseMap: Map<String, ExerciseItem>,
        allExercises: List<ExerciseItem>,
        isEs: Boolean
    ): ExerciseGuidance {
        val effectiveWeightKg = settings.profileWeightKg ?: bodyWeights.firstOrNull()?.weightKg
        val age = settings.ageYears
        val heightCm = settings.heightCm

        val benefits = buildBenefitsText(exercise, isEs)
        val howToSteps = buildHowToSteps(exercise, isEs)
        val breathingCue = buildBreathingCue(exercise, settings, isEs)
        val safeLimit = computeSafeLimit(
            exercise = exercise,
            ageYears = age,
            heightCm = heightCm,
            weightKg = effectiveWeightKg,
            unit = settings.unit,
            isEs = isEs
        )
        val alerts = evaluateMedicalAlerts(
            exercise = exercise,
            ageYears = age,
            conditions = settings.healthConditions,
            isEs = isEs
        )
        val highest = alerts.maxByOrNull { it.severity.ordinal }?.severity ?: AlertSeverity.INFO
        val alternative = if (highest != AlertSeverity.INFO || (age != null && (age < 15 || age >= 65))) {
            findSafeAlternative(exercise, age, settings.healthConditions, exerciseMap, allExercises)
        } else {
            ExerciseProgressionCatalog.getEasierCandidates(exercise, exerciseMap, allExercises).firstOrNull()
        }

        return ExerciseGuidance(
            benefits = benefits,
            howToSteps = howToSteps,
            breathingCue = breathingCue,
            safeLimit = safeLimit,
            medicalAlerts = alerts,
            highestSeverity = highest,
            safeAlternative = alternative
        )
    }

    private fun buildBenefitsText(exercise: ExerciseItem, isEs: Boolean): String {
        val n = exercise.n.lowercase()
        val bp = exercise.bp.lowercase()
        val tg = ExerciseLocalization.targetMuscle(exercise.tg, isEs)

        if (isEs) {
            return when {
                "push" in n || "bench" in n || bp == "chest" ->
                    "Fortalece $tg, hombros y tríceps; mejora la fuerza de empuje, la estabilidad escapular y protege la postura del torso."
                "pull" in n || "row" in n || "pulldown" in n || bp == "back" ->
                    "Desarrolla $tg y la espalda media; corrige hombros caídos, mejora la salud postural y protege la columna al cargar objetos."
                "squat" in n || "lunge" in n || "leg press" in n || bp == "upper legs" ->
                    "Potencia $tg y estabilizadores de rodilla y cadera; aumenta la densidad ósea, el equilibrio al caminar y la fuerza funcional."
                "deadlift" in n || "bridge" in n || "hip thrust" in n ->
                    "Refuerza la cadena posterior ($tg y espalda baja), protege las lumbares en tareas diarias y mejora la potencia de cadera."
                "plank" in n || "crunch" in n || bp == "waist" ->
                    "Estabiliza el núcleo ($tg), protege la zona lumbar contra sobrecargas y transfiere fuerza entre piernas y brazos."
                "shoulder" in n || "overhead" in n || "lateral" in n || bp == "shoulders" ->
                    "Fortalece $tg y el manguito rotador, dando estabilidad al hombro para levantar peso por encima de la cabeza sin lesiones."
                bp == "cardio" ->
                    "Mejora la capacidad cardiopulmonar, la resistencia vascular, la quema calórica y la recuperación entre series."
                else ->
                    "Trabaja principalmente $tg, mejorando el control neuromuscular, la resistencia muscular y la estabilidad articular."
            }
        } else {
            return when {
                "push" in n || "bench" in n || bp == "chest" ->
                    "Builds $tg, shoulders, and triceps; improves pushing strength, scapular stability, and upper-body posture."
                "pull" in n || "row" in n || "pulldown" in n || bp == "back" ->
                    "Strengthens $tg and mid-back; counteracts rounded posture and supports spinal stability in daily lifting."
                "squat" in n || "lunge" in n || "leg press" in n || bp == "upper legs" ->
                    "Strengthens $tg, hip, and knee stabilizers; boosts bone density, balance, and lower-body functional power."
                "deadlift" in n || "bridge" in n || "hip thrust" in n ->
                    "Reinforces the posterior chain ($tg), protects your lower back, and builds hip-hinge strength."
                "plank" in n || "crunch" in n || bp == "waist" ->
                    "Builds core stability ($tg), shields the lower spine, and improves force transfer."
                "shoulder" in n || "overhead" in n || "lateral" in n || bp == "shoulders" ->
                    "Develops $tg and shoulder girdle stability for safer overhead movement."
                bp == "cardio" ->
                    "Improves cardiovascular endurance, lung capacity, metabolic health, and recovery between workouts."
                else ->
                    "Targets $tg to improve neuromuscular control, muscular endurance, and joint stability."
            }
        }
    }

    private fun buildHowToSteps(exercise: ExerciseItem, isEs: Boolean): List<String> {
        if (!isEs && exercise.inst.isNotEmpty()) {
            return exercise.inst.take(4)
        }
        val n = exercise.n.lowercase()
        val bp = exercise.bp.lowercase()

        if (isEs) {
            return when {
                "knee" in n && "push" in n -> listOf(
                    "Apoya las rodillas sobre una colchoneta o superficie cómoda y coloca las manos un poco más anchas que los hombros.",
                    "Alinea cabeza, espalda y cadera formando una línea recta hasta las rodillas, sin hundir la zona lumbar.",
                    "Baja el pecho de forma controlada en 2 segundos manteniendo los codos a ~45° del torso.",
                    "Empuja el suelo con firmeza hasta estirar los brazos sin bloquear bruscamente los codos."
                )
                "push" in n -> listOf(
                    "Coloca las manos debajo de los hombros (o sobre una superficie elevada/pared para hacerlo más suave).",
                    "Activa abdomen y glúteos para que el cuerpo forme una tabla recta de cabeza a talones.",
                    "Desciende con control hasta acercar el pecho al apoyo con los codos a ~45°.",
                    "Empuja de vuelta manteniendo la espalda neutra en todo momento."
                )
                "plank" in n -> listOf(
                    "Apoya antebrazos o manos justo debajo de los hombros.",
                    "Aprieta abdomen y glúteos manteniendo el cuello largo y la vista al suelo.",
                    "Evita que la cadera caiga o suba demasiado; respira de manera continua."
                )
                "squat" in n || "lunge" in n || bp == "upper legs" -> listOf(
                    "Coloca los pies al ancho de los hombros con las puntas ligeramente hacia afuera.",
                    "Inicia llevando la cadera hacia atrás y flexionando rodillas en la dirección de las puntas de los pies.",
                    "Baja hasta una profundidad cómoda sin despegar los talones ni redondear la espalda baja.",
                    "Empuja el suelo con toda la planta del pie para volver arriba de pie."
                )
                "deadlift" in n || "bridge" in n -> listOf(
                    "Mantén la espalda totalmente neutra y el pecho erguido antes de iniciar.",
                    "Empuja la cadera hacia atrás (en peso muerto) o súbela apretando glúteos (en puente), pegando la carga al cuerpo.",
                    "Evita arquear la zona lumbar al final del recorrido; controla siempre la bajada."
                )
                "pull" in n || "row" in n || "pulldown" in n || bp == "back" -> listOf(
                    "Inicia bajando y juntando los omóplatos antes de doblar los codos.",
                    "Tira llevando los codos hacia atrás o hacia las costillas sin encoger los hombros hacia las orejas.",
                    "Haz una pausa breve sintiendo la espalda y regresa despacio."
                )
                "bench" in n || bp == "chest" -> listOf(
                    "Apoya pies firmes en el suelo y junta suavemente los omóplatos contra el banco.",
                    "Baja la carga de forma controlada hacia la mitad baja del pecho con codos a ~45°.",
                    "Empuja de manera pareja sin despegar los glúteos del banco."
                )
                "shoulder" in n || "overhead" in n || "lateral" in n || bp == "shoulders" -> listOf(
                    "Activa el abdomen para evitar arquear la espalda baja al elevar los brazos.",
                    "Sube de forma fluida y controlada sin usar impulso brusco con las piernas.",
                    "Desciende despacio manteniendo la tensión en los hombros."
                )
                else -> listOf(
                    "Colócate en una postura estable con espalda neutra y abdomen ligeramente activo.",
                    "Realiza el esfuerzo principal de forma fluida en 1–2 segundos sin tirones.",
                    "Controla la fase de regreso en 2–3 segundos manteniendo la tensión muscular."
                )
            }
        } else {
            return listOf(
                "Set a stable stance or grip with neutral spine and lightly braced core.",
                "Drive smoothly through the concentric phase without jerking or swinging.",
                "Lower slowly for 2–3 seconds to keep tension on the target muscles."
            )
        }
    }

    private fun buildBreathingCue(exercise: ExerciseItem, settings: UserSettings, isEs: Boolean): String {
        val sensitiveBp = HealthCondition.HEART_CONDITION in settings.healthConditions ||
            HealthCondition.HYPERTENSION in settings.healthConditions ||
            (settings.ageYears != null && settings.ageYears >= 60)

        return if (isEs) {
            if (sensitiveBp) {
                "Respira fluido en todo momento (suelta el aire al hacer el esfuerzo). Nunca contengas la respiración ni hagas apnea."
            } else if (exercise.defaultMode == "time") {
                "Respiración nasal lenta y continua; mantén el abdomen firme sin bloquear el aire."
            } else {
                "Inhala al bajar/preparar y exhala suavemente al empujar o tirar."
            }
        } else {
            if (sensitiveBp) {
                "Breathe continuously—exhale during effort and avoid breath-holding (Valsalva)."
            } else if (exercise.defaultMode == "time") {
                "Steady slow breaths while keeping your core braced."
            } else {
                "Inhale on the lowering phase and exhale smoothly through effort."
            }
        }
    }

    private fun computeSafeLimit(
        exercise: ExerciseItem,
        ageYears: Int?,
        heightCm: Double?,
        weightKg: Double?,
        unit: WeightUnit,
        isEs: Boolean
    ): SafeLimitAdvice {
        val isBodyweightOnly = exercise.eq.equals("body weight", ignoreCase = true)
        val n = exercise.n.lowercase()
        val bp = exercise.bp.lowercase()

        if (ageYears == null || heightCm == null || weightKg == null || weightKg <= 0.0) {
            val missingNote = if (isEs) {
                "Completa tu Edad, Altura y Peso en Configuración → Perfil Físico para calcular tu límite seguro exacto."
            } else {
                "Enter your Age, Height & Weight in Settings → Physical Profile to compute your exact safe limit."
            }
            return SafeLimitAdvice(
                hasCompleteProfile = false,
                profileSummary = if (isEs) "Perfil biométrico incompleto" else "Biometric profile incomplete",
                recommendedMaxLoadKg = null,
                loadGuidance = if (isBodyweightOnly) {
                    if (isEs) "Peso corporal adaptado a tu control técnico (deja 2–4 reps en reserva)."
                    else "Bodyweight only — stop with 2–4 clean reps in reserve."
                } else {
                    if (isEs) "Usa una carga moderada que domines con técnica limpia sin fallar."
                    else "Use a moderate load you control cleanly without failing reps."
                },
                repsAndIntensity = if (isEs) "8–12 reps controladas · RIR 2–3" else "8–12 controlled reps · RIR 2–3",
                recoveryNote = missingNote
            )
        }

        val heightM = (heightCm / 100.0).coerceIn(1.0, 2.3)
        val bmi = weightKg / heightM.pow(2)

        // Base movement ratio (% of bodyweight for upper/lower/isolation)
        val movementFactor = when {
            isBodyweightOnly -> 0.0
            bp == "upper legs" && ("squat" in n || "leg press" in n || "deadlift" in n) -> 0.85
            "deadlift" in n -> 0.90
            "bench" in n || "chest press" in n || "row" in n || "pulldown" in n -> 0.55
            "shoulder" in n || "overhead" in n -> 0.35
            bp == "upper arms" || bp == "lower arms" || "lateral" in n || "curl" in n || "extension" in n -> 0.22
            bp == "cardio" -> 0.0
            else -> 0.40
        }

        // Age safety multiplier protects youth growth plates & senior joints/heart
        val ageMultiplier = when {
            ageYears < 13 -> 0.25 // e.g., 10-year-old: very light external weight / bodyweight technique
            ageYears < 16 -> 0.45
            ageYears < 18 -> 0.68
            ageYears <= 45 -> 1.0
            ageYears <= 60 -> 0.85
            ageYears <= 74 -> 0.65
            else -> 0.50 // 75–80+ yrs: gentle load prioritizing mobility & joint safety
        }

        // Height leverage & high-BMI joint moderation
        val leverageAdj = if (heightCm >= 188.0 && ("squat" in n || "deadlift" in n || "bench" in n)) 0.92 else 1.0
        val jointAdj = if (bmi >= 30.0 && (bp == "upper legs" || bp == "cardio")) 0.85 else 1.0

        val maxLoadKg = if (movementFactor <= 0.0) {
            null
        } else {
            val rawKg = weightKg * movementFactor * ageMultiplier * leverageAdj * jointAdj
            // Round to nearest 2.5kg with safe floor
            val step = 2.5
            ((rawKg / step).roundToInt() * step).coerceAtLeast(2.5)
        }

        val profileSummary = if (isEs) {
            "$ageYears años · ${heightCm.roundToInt()} cm · ${UnitFormatter.formatWeight(weightKg, unit)}"
        } else {
            "$ageYears yrs · ${heightCm.roundToInt()} cm · ${UnitFormatter.formatWeight(weightKg, unit)}"
        }

        val loadText = when {
            ageYears < 15 -> if (isEs) {
                if (maxLoadKg != null) {
                    "Límite sugerido en crecimiento: máx ~${UnitFormatter.formatWeight(maxLoadKg, unit)} (prioriza peso corporal o cargas muy ligeras; evita cargas máximas)."
                } else {
                    "En etapa de crecimiento (<15 años): prioriza técnica con peso corporal sin lastre extra."
                }
            } else {
                if (maxLoadKg != null) {
                    "Youth growth cap: max ~${UnitFormatter.formatWeight(maxLoadKg, unit)} (prioritize bodyweight & light technique over heavy weights)."
                } else {
                    "Under 15: stick to bodyweight control without extra load to protect growth plates."
                }
            }

            ageYears >= 65 -> if (isEs) {
                if (maxLoadKg != null) {
                    "Límite saludable (+65 años): hasta ~${UnitFormatter.formatWeight(maxLoadKg, unit)} sin llegar al fallo; ritmo fluido y controlado."
                } else {
                    "En +65 años: ajusta el rango de movimiento (p. ej. flexiones inclinadas o en pared) sin forzar articulaciones."
                }
            } else {
                if (maxLoadKg != null) {
                    "Senior safe cap (65+): up to ~${UnitFormatter.formatWeight(maxLoadKg, unit)}, steady tempo and no breath-holding."
                } else {
                    "65+: choose supported angles (wall/incline) and stop well before fatigue."
                }
            }

            maxLoadKg != null -> if (isEs) {
                "Tope orientativo de trabajo seguro: ~${UnitFormatter.formatWeight(maxLoadKg, unit)} según tu peso (${UnitFormatter.formatWeight(weightKg, unit)}), estatura (${heightCm.roundToInt()} cm) y edad."
            } else {
                "Suggested safe working cap: ~${UnitFormatter.formatWeight(maxLoadKg, unit)} scaled to your weight, height (${heightCm.roundToInt()} cm) & age."
            }

            else -> if (isEs) {
                "Ejercicio con peso corporal (~${UnitFormatter.formatWeight(weightKg, unit)}): adapta la inclinación si supera tu control actual."
            } else {
                "Bodyweight movement (~${UnitFormatter.formatWeight(weightKg, unit)}): adjust angle if form breaks down."
            }
        }

        val repsIntensity = when {
            ageYears < 15 -> if (isEs) "12–15 reps suaves · RIR 3–4 (sin llegar al fallo)" else "12–15 smooth reps · RIR 3–4 (no failure)"
            ageYears >= 65 -> if (isEs) "10–14 reps fluidas · RIR 3 · Descanso 90–120s" else "10–14 fluid reps · RIR 3 · 90–120s rest"
            ageYears >= 40 -> if (isEs) "8–12 reps controladas · RIR 2–3" else "8–12 controlled reps · RIR 2–3"
            else -> if (isEs) "6–12 reps según plan · RIR 1–2" else "6–12 reps per plan · RIR 1–2"
        }

        val recoveryNote = if (isEs) {
            "Cálculo orientativo de bienestar. Si notas mareo, pinchazo articular o fatiga excesiva, reduce el peso o detente."
        } else {
            "Educational wellness estimate. Reduce load or stop immediately if you feel dizziness or sharp joint pain."
        }

        return SafeLimitAdvice(
            hasCompleteProfile = true,
            profileSummary = profileSummary,
            recommendedMaxLoadKg = maxLoadKg,
            loadGuidance = loadText,
            repsAndIntensity = repsIntensity,
            recoveryNote = recoveryNote
        )
    }

    private fun evaluateMedicalAlerts(
        exercise: ExerciseItem,
        ageYears: Int?,
        conditions: Set<HealthCondition>,
        isEs: Boolean
    ): List<MedicalAlert> {
        val alerts = mutableListOf<MedicalAlert>()
        val n = exercise.n.lowercase()
        val bp = exercise.bp.lowercase()
        val eq = exercise.eq.lowercase()

        // 1. Youth Growth Protection (e.g. 10-year-old)
        if (ageYears != null && ageYears < 15) {
            val isHeavyAxialOrMax = "deadlift" in n || "barbell" in eq || "1rm" in n || "decline" in n || "dip" in n
            alerts += MedicalAlert(
                condition = null,
                severity = if (isHeavyAxialOrMax) AlertSeverity.AVOID else AlertSeverity.CAUTION,
                title = if (isEs) "Protección de crecimiento ($ageYears años)" else "Youth growth protection ($ageYears yrs)",
                detail = if (isEs) {
                    if (isHeavyAxialOrMax) {
                        "Evita cargas pesadas sobre la columna o barra olímpica en etapa de crecimiento; cambia a variantes con peso corporal o bandas ligeras."
                    } else {
                        "En menores de 15 años, entrena la técnica con cargas muy bajas y nunca busques el fallo muscular."
                    }
                } else {
                    if (isHeavyAxialOrMax) {
                        "Avoid heavy axial barbell loads during growth years; switch to bodyweight or light band variations."
                    } else {
                        "Under 15: prioritize movement mastery with light resistance and stop well before failure."
                    }
                }
            )
        }

        // 2. Mature / Senior safety (especially 65-80 yrs)
        if (ageYears != null && ageYears >= 65) {
            val highFallOrStrain = "pistol" in n || "decline" in n || "jump" in n || "deadlift" in n || "barbell squat" in n
            alerts += MedicalAlert(
                condition = null,
                severity = if (highFallOrStrain) AlertSeverity.AVOID else AlertSeverity.CAUTION,
                title = if (isEs) "Cuidado articular y equilibrio ($ageYears años)" else "Joint & balance care ($ageYears yrs)",
                detail = if (isEs) {
                    if (highFallOrStrain) {
                        "Movimiento exigente en equilibrio o presión arterial; te conviene una variante estable o asistida."
                    } else {
                        "Calienta 5–8 minutos antes y prioriza rango cómodo sin movimientos bruscos."
                    }
                } else {
                    if (highFallOrStrain) {
                        "High balance or blood-pressure demand; consider a stable, supported alternative."
                    } else {
                        "Warm up thoroughly and stay within a smooth, pain-free range."
                    }
                }
            )
        }

        // 3. Specific Medical / Pain conditions
        if (HealthCondition.HEART_CONDITION in conditions || HealthCondition.HYPERTENSION in conditions) {
            val heavyPressure = "deadlift" in n || "squat" in n || "leg press" in n || "plank" in n || "cardio" == bp || "overhead" in n || "decline" in n
            val cond = if (HealthCondition.HEART_CONDITION in conditions) HealthCondition.HEART_CONDITION else HealthCondition.HYPERTENSION
            alerts += MedicalAlert(
                condition = cond,
                severity = if (heavyPressure) AlertSeverity.AVOID else AlertSeverity.CAUTION,
                title = if (isEs) "Precaución cardiovascular / presión" else "Cardiovascular / BP caution",
                detail = if (isEs) {
                    if (heavyPressure) {
                        "Evita esfuerzos máximos, picos de pulso o aguantar la respiración (sube bruscamente la tensión). Prefiere variantes suaves, respira continuo y descansa 90–120s."
                    } else {
                        "Controla el pulso, exhala al empujar y detente ante fatiga excesiva, opresión o mareo."
                    }
                } else {
                    if (heavyPressure) {
                        "Avoid maximal straining, isometric breath-holds, or high-spike exertion. Use gentle loads and continuous breathing."
                    } else {
                        "Keep heart rate moderate, exhale on effort, and stop if dizzy or short of breath."
                    }
                }
            )
        }

        if (HealthCondition.KNEE_PAIN in conditions &&
            (bp == "upper legs" || bp == "lower legs" || "squat" in n || "lunge" in n || "leg extension" in n || "jump" in n)
        ) {
            val highKneeShear = "pistol" in n || "bulgarian" in n || "lunge" in n || "leg extension" in n || "deep" in n || "squat" in n
            alerts += MedicalAlert(
                condition = HealthCondition.KNEE_PAIN,
                severity = if (highKneeShear) AlertSeverity.AVOID else AlertSeverity.CAUTION,
                title = if (isEs) "Protección de rodillas" else "Knee joint caution",
                detail = if (isEs) {
                    "Este ejercicio flexiona la rodilla bajo carga. Evita bajar en exceso o cambia a puente de glúteo / ejercicio de cadera sin impacto."
                } else {
                    "Places load through knee flexion. Limit depth or swap to a hip-dominant glute bridge."
                }
            )
        }

        if (HealthCondition.LOWER_BACK_PAIN in conditions &&
            ("deadlift" in n || "bent over" in n || "squat" in n || "crunch" in n || "leg raise" in n || "spine" in exercise.tg.lowercase())
        ) {
            alerts += MedicalAlert(
                condition = HealthCondition.LOWER_BACK_PAIN,
                severity = AlertSeverity.AVOID,
                title = if (isEs) "Cuidado zona lumbar" else "Lower back caution",
                detail = if (isEs) {
                    "Evita flexionar o cargar axialmente la espalda baja. Cambia a remo con pecho apoyado o plancha de rodillas."
                } else {
                    "Avoid lumbar flexion or heavy axial spinal load. Switch to supported rows or knee plank."
                }
            )
        }

        if (HealthCondition.SHOULDER_ARM_PAIN in conditions &&
            (bp == "shoulders" || bp == "chest" || bp == "upper arms" || "dip" in n || "push" in n || "pull" in n || "press" in n || "raise" in n)
        ) {
            val highShoulderStress = "dip" in n || "overhead" in n || "pike" in n || "decline" in n || "upright" in n || ("push-up" in n && "knee" !in n && "incline" !in n && "wall" !in n)
            alerts += MedicalAlert(
                condition = HealthCondition.SHOULDER_ARM_PAIN,
                severity = if (highShoulderStress) AlertSeverity.AVOID else AlertSeverity.CAUTION,
                title = if (isEs) "Dolor de hombro o brazo" else "Shoulder / arm caution",
                detail = if (isEs) {
                    if (highShoulderStress) {
                        "Evita fondos profundos, press por encima de la cabeza o flexiones exigentes mientras tengas dolor en brazo u hombro; usa una variante inclinada o ligera."
                    } else {
                        "Mantén los codos pegados a 45°, reduce peso y evita estiramientos dolorosos al final del rango."
                    }
                } else {
                    if (highShoulderStress) {
                        "Avoid deep dips, heavy overhead work, or steep push-ups while experiencing arm/shoulder pain."
                    } else {
                        "Keep elbows tucked ~45°, lighten weight, and avoid painful end-range stretch."
                    }
                }
            )
        }

        if (HealthCondition.WRIST_ELBOW_PAIN in conditions &&
            ("push" in n || "dip" in n || "curl" in n || "extension" in n || "plank" in n || "barbell" in eq)
        ) {
            alerts += MedicalAlert(
                condition = HealthCondition.WRIST_ELBOW_PAIN,
                severity = AlertSeverity.CAUTION,
                title = if (isEs) "Cuidado de muñeca / codo" else "Wrist / elbow caution",
                detail = if (isEs) {
                    "Evita hiperextender las muñecas en el suelo (usa flexiones en pared, agarre neutro con mancuernas o apoya antebrazos)."
                } else {
                    "Avoid extreme wrist extension (use wall angle, neutral dumbbells, or forearm support)."
                }
            )
        }

        if (HealthCondition.RESPIRATORY_ASTHMA in conditions &&
            (bp == "cardio" || "burpee" in n || "sprint" in n || "jump" in n)
        ) {
            alerts += MedicalAlert(
                condition = HealthCondition.RESPIRATORY_ASTHMA,
                severity = AlertSeverity.CAUTION,
                title = if (isEs) "Ritmo respiratorio" else "Breathing pace",
                detail = if (isEs) {
                    "Calienta progresivamente, prioriza respiración controlada y descansa lo suficiente entre series."
                } else {
                    "Warm up gradually, pace breathing, and allow generous rest between bouts."
                }
            )
        }

        return alerts
    }

    private fun findSafeAlternative(
        exercise: ExerciseItem,
        ageYears: Int?,
        conditions: Set<HealthCondition>,
        exerciseMap: Map<String, ExerciseItem>,
        allExercises: List<ExerciseItem>
    ): ExerciseItem? {
        val easier = ExerciseProgressionCatalog.getEasierCandidates(exercise, exerciseMap, allExercises)
        val saferFromLadder = easier.firstOrNull { cand ->
            evaluateMedicalAlerts(cand, ageYears, conditions, isEs = false).none { it.severity == AlertSeverity.AVOID }
        }
        if (saferFromLadder != null) return saferFromLadder
        if (easier.isNotEmpty()) return easier.first()

        // Fallback: safe low-stress exercise in same body part
        val safeIdsByBp = when (exercise.bp.lowercase()) {
            "chest" -> listOf("0493", "3211", "2960")
            "upper legs" -> listOf("2471", "1197", "0585")
            "back" -> listOf("2300", "1323", "2330")
            "waist" -> listOf("3239", "0463", "0715")
            "shoulders" -> listOf("0334", "2831")
            "upper arms" -> listOf("0313", "0129")
            else -> emptyList()
        }
        for (id in safeIdsByBp) {
            if (id != exercise.id) {
                exerciseMap[id]?.let { cand ->
                    if (evaluateMedicalAlerts(cand, ageYears, conditions, isEs = false).none { it.severity == AlertSeverity.AVOID }) {
                        return cand
                    }
                }
            }
        }
        return allExercises.firstOrNull { cand ->
            cand.id != exercise.id &&
                cand.bp.equals(exercise.bp, ignoreCase = true) &&
                cand.eq.equals("body weight", ignoreCase = true) &&
                evaluateMedicalAlerts(cand, ageYears, conditions, isEs = false).none { it.severity == AlertSeverity.AVOID }
        }
    }
}
