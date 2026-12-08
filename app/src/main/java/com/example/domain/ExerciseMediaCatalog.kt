package com.example.domain

import com.example.data.model.ExerciseItem
import java.net.URLEncoder

data class ExerciseMediaFrames(
    val frame0Url: String,
    val frame1Url: String,
    val isAnimatedGif: Boolean = false
)

/**
 * Maps catalog exercises to verified public-domain (Unlicense) studio demonstration
 * image sequences from yuhonas/free-exercise-db (start frame 0.jpg + peak frame 1.jpg)
 * so every exercise in the list, grid, detail view, and active workout shows real
 * studio people performing the movement instead of stick figures.
 */
object ExerciseMediaCatalog {

    private const val FREE_DB_BASE =
        "https://raw.githubusercontent.com/yuhonas/free-exercise-db/main/exercises"

    private fun slugToFrames(slug: String): ExerciseMediaFrames = ExerciseMediaFrames(
        frame0Url = "$FREE_DB_BASE/$slug/0.jpg",
        frame1Url = "$FREE_DB_BASE/$slug/1.jpg",
        isAnimatedGif = false
    )

    fun buildYouTubeSearchUrl(exercise: ExerciseItem, isEs: Boolean): String {
        val localized = ExerciseLocalization.exerciseName(exercise, isEs).trim()
        val suffix = if (isEs) "como hacer tecnica ejercicio" else "exercise form tutorial"
        val query = "$localized $suffix"
        val encoded = runCatching { URLEncoder.encode(query, "UTF-8") }.getOrElse { query.replace(" ", "+") }
        return "https://www.youtube.com/results?search_query=$encoded"
    }

    // Curated verified folder slugs from yuhonas/free-exercise-db (Public Domain / Unlicense)
    private val EXACT_SLUGS: Map<String, String> = mapOf(
        // Squat & Lower Body
        "barbell full squat" to "Barbell_Full_Squat",
        "barbell squat" to "Barbell_Squat",
        "barbell high bar squat" to "Barbell_Full_Squat",
        "barbell low bar squat" to "Barbell_Squat",
        "barbell front squat" to "Front_Barbell_Squat",
        "barbell front chest squat" to "Front_Barbell_Squat",
        "barbell clean-grip front squat" to "Front_Barbell_Squat",
        "barbell hack squat" to "Barbell_Hack_Squat",
        "barbell box squat" to "Box_Squat",
        "barbell bench squat" to "Box_Squat",
        "bodyweight squat" to "Bodyweight_Squat",
        "air squat" to "Bodyweight_Squat",
        "goblet squat" to "Goblet_Squat",
        "dumbbell goblet squat" to "Goblet_Squat",
        "dumbbell squat" to "Dumbbell_Squat",
        "sumo squat" to "Plie_Dumbbell_Squat",
        "barbell sumo squat" to "Wide_Stance_Barbell_Squat",
        "bulgarian split squat" to "Split_Squats",
        "dumbbell bulgarian split squat" to "Split_Squats",
        "barbell lunge" to "Barbell_Lunge",
        "dumbbell lunge" to "Dumbbell_Lunges",
        "walking lunge" to "Barbell_Walking_Lunge",
        "leg press" to "Leg_Press",
        "sled 45° leg press" to "Leg_Press",
        "leg extension" to "Leg_Extensions",
        "lever leg extension" to "Leg_Extensions",
        "lying leg curl" to "Lying_Leg_Curls",
        "lever lying leg curl" to "Lying_Leg_Curls",
        "seated leg curl" to "Seated_Leg_Curl",
        "barbell deadlift" to "Barbell_Deadlift",
        "romanian deadlift" to "Romanian_Deadlift",
        "barbell romanian deadlift" to "Romanian_Deadlift",
        "dumbbell romanian deadlift" to "Romanian_Deadlift_from_Deficit",
        "stiff leg deadlift" to "Stiff-Legged_Barbell_Deadlift",
        "barbell sumo deadlift" to "Sumo_Deadlift",
        "barbell good morning" to "Good_Morning",
        "barbell hip thrust" to "Barbell_Hip_Thrust",
        "barbell glute bridge" to "Barbell_Glute_Bridge",
        "glute bridge" to "Butt_Lift_Bridge",
        "standing calf raise" to "Standing_Calf_Raises",
        "seated calf raise" to "Seated_Calf_Raise",
        "kettlebell swing" to "One-Arm_Kettlebell_Swings",
        "pistol squat" to "Single_Leg_Squat",
        "box jump" to "Box_Jump_Multiple_Response",
        "step-up" to "Dumbbell_Step_Ups",

        // Chest & Push
        "barbell bench press" to "Barbell_Bench_Press_-_Medium_Grip",
        "barbell incline bench press" to "Barbell_Incline_Bench_Press_-_Medium_Grip",
        "barbell decline bench press" to "Decline_Barbell_Bench_Press",
        "barbell close-grip bench press" to "Close-Grip_Barbell_Bench_Press",
        "dumbbell bench press" to "Dumbbell_Bench_Press",
        "dumbbell incline bench press" to "Incline_Dumbbell_Press",
        "dumbbell decline bench press" to "Decline_Dumbbell_Bench_Press",
        "dumbbell fly" to "Dumbbell_Flyes",
        "dumbbell incline fly" to "Incline_Dumbbell_Flyes",
        "cable crossover" to "Cable_Crossover",
        "pec deck machine fly" to "Butterfly",
        "butterfly" to "Butterfly",
        "push-up" to "Pushups",
        "push up" to "Pushups",
        "incline push-up" to "Incline_Push-Up",
        "decline push-up" to "Decline_Push-Up",
        "diamond push-up" to "Push-Ups_-_Close_Triceps_Position",
        "close-grip push-up" to "Push-Ups_-_Close_Triceps_Position",
        "chest dip" to "Dips_-_Chest_Version",
        "parallel bar dip" to "Dips_-_Chest_Version",
        "triceps dip" to "Dips_-_Triceps_Version",
        "bench dip" to "Bench_Dips",

        // Back & Pull
        "pull-up" to "Pullups",
        "wide-grip pull-up" to "Wide-Grip_Rear_Pull-Up",
        "chin-up" to "Chin-Up",
        "assisted pull-up" to "Band_Assisted_Pull-Up",
        "lat pulldown" to "Wide-Grip_Lat_Pulldown",
        "cable pulldown" to "Wide-Grip_Lat_Pulldown",
        "close-grip front lat pulldown" to "Close-Grip_Front_Lat_Pulldown",
        "barbell bent over row" to "Bent_Over_Barbell_Row",
        "pendlay row" to "Bent_Over_Barbell_Row",
        "dumbbell bent over row" to "One-Arm_Dumbbell_Row",
        "one-arm dumbbell row" to "One-Arm_Dumbbell_Row",
        "seated cable row" to "Seated_Cable_Rows",
        "cable seated row" to "Seated_Cable_Rows",
        "t-bar row" to "Lying_T-Bar_Row",
        "inverted row" to "Inverted_Row",
        "cable face pull" to "Face_Pull",
        "face pull" to "Face_Pull",
        "barbell shrug" to "Barbell_Shrug",
        "dumbbell shrug" to "Dumbbell_Shrug",
        "back extension" to "Hyperextensions_Back_Extensions",
        "hyperextension" to "Hyperextensions_Back_Extensions",
        "barbell pullover" to "Bent-Arm_Barbell_Pullover",
        "dumbbell pullover" to "Straight-Arm_Dumbbell_Pullover",

        // Shoulders
        "barbell overhead press" to "Standing_Military_Press",
        "military press" to "Standing_Military_Press",
        "barbell shoulder press" to "Barbell_Shoulder_Press",
        "seated barbell shoulder press" to "Barbell_Shoulder_Press",
        "dumbbell shoulder press" to "Dumbbell_Shoulder_Press",
        "arnold press" to "Arnold_Dumbbell_Press",
        "dumbbell lateral raise" to "Side_Lateral_Raise",
        "lateral raise" to "Side_Lateral_Raise",
        "cable lateral raise" to "Cable_Seated_Lateral_Raise",
        "dumbbell front raise" to "Front_Dumbbell_Raise",
        "barbell front raise" to "Standing_Front_Barbell_Raise_Over_Head",
        "barbell upright row" to "Upright_Barbell_Row",
        "dumbbell rear delt fly" to "Seated_Bent-Over_Rear_Delt_Raise",
        "reverse fly" to "Reverse_Flyes",
        "landmine press" to "Landmine_Linear_Jammer",

        // Arms (Biceps, Triceps, Forearms)
        "barbell curl" to "Barbell_Curl",
        "ez barbell curl" to "EZ-Bar_Curl",
        "dumbbell curl" to "Dumbbell_Bicep_Curl",
        "dumbbell alternate biceps curl" to "Dumbbell_Alternate_Bicep_Curl",
        "hammer curl" to "Hammer_Curls",
        "dumbbell hammer curl" to "Hammer_Curls",
        "preacher curl" to "Preacher_Curl",
        "concentration curl" to "Concentration_Curls",
        "cable curl" to "Standing_Biceps_Cable_Curl",
        "incline dumbbell curl" to "Incline_Dumbbell_Curl",
        "cable tricep pushdown" to "Triceps_Pushdown",
        "cable pushdown" to "Triceps_Pushdown",
        "rope tricep pushdown" to "Triceps_Pushdown_-_Rope_Attachment",
        "barbell lying extension" to "Lying_Triceps_Press",
        "skullcrusher" to "EZ-Bar_Skullcrusher",
        "overhead triceps extension" to "Standing_Dumbbell_Triceps_Extension",
        "dumbbell kickback" to "Tricep_Dumbbell_Kickback",
        "wrist curl" to "Palms-Up_Barbell_Wrist_Curl_Over_A_Bench",
        "farmer's carry" to "Farmers_Walk",

        // Core & Abs
        "front plank" to "Plank",
        "plank" to "Plank",
        "side plank" to "Side_Bridge",
        "crunch" to "Crunches",
        "sit-up" to "3_4_Sit-Up",
        "3/4 sit-up" to "3_4_Sit-Up",
        "air bike" to "Air_Bike",
        "bicycle crunch" to "Air_Bike",
        "hanging leg raise" to "Hanging_Leg_Raise",
        "hanging knee raise" to "Hanging_Pike",
        "russian twist" to "Russian_Twist",
        "ab wheel rollout" to "Ab_Roller",
        "mountain climber" to "Mountain_Climbers",
        "cable woodchopper" to "Standing_Cable_Wood_Chop",
        "cable crunch" to "Cable_Crunch",
        "dead bug" to "Dead_Bug",
        "flutter kicks" to "Flutter_Kicks",
        "alternate heel touchers" to "Alternate_Heel_Touchers",

        // Olympic, Conditioning & Mobility/Yoga
        "barbell clean and press" to "Clean_and_Press",
        "clean and press" to "Clean_and_Press",
        "turkish get-up" to "Kettlebell_Turkish_Get-Up_Squat_style",
        "battle ropes alternating waves" to "Battling_Ropes",
        "prowler sled push" to "Sled_Push",
        "jump rope" to "Rope_Jumping",
        "stationary bike" to "Bicycling_Stationary",
        "rowing machine ergometer" to "Rowing_Stationary",
        "burpee" to "Burpee",
        "jumping jack" to "Jumping_Jacks",
        "child's pose" to "Childs_Pose",
        "cat-cow stretch" to "Cat_Stretch",
        "cobra stretch" to "Cobra_Stretch",
        "seated hamstring stretch" to "Seated_Floor_Hamstring_Stretch",
        "half-kneeling hip flexor stretch" to "Kneeling_Hip_Flexor",
        "band shoulder dislocates" to "Shoulder_Stretch",
        "foam roll thoracic spine" to "Upper_Back-Foam_Roller",
        "pigeon pose" to "Pigeon_Pose",
        "world's greatest stretch" to "Worlds_Greatest_Stretch"
    )

    // Smart rule-based mapping covering virtually the entire 1,300+ exercise library
    private val KEYWORD_RULES: List<Pair<(String, String) -> Boolean, String>> = listOf(
        Pair({ n, _ -> "front squat" in n }, "Front_Barbell_Squat"),
        Pair({ n, _ -> "goblet" in n && "squat" in n }, "Goblet_Squat"),
        Pair({ n, _ -> "bulgarian" in n || "split squat" in n }, "Split_Squats"),
        Pair({ n, _ -> "hack squat" in n }, "Barbell_Hack_Squat"),
        Pair({ n, _ -> "pistol" in n || "single leg squat" in n }, "Single_Leg_Squat"),
        Pair({ n, _ -> "sumo" in n && "squat" in n }, "Plie_Dumbbell_Squat"),
        Pair({ n, _ -> "box squat" in n || "bench squat" in n }, "Box_Squat"),
        Pair({ n, eq -> "squat" in n && "barbell" in eq }, "Barbell_Full_Squat"),
        Pair({ n, eq -> "squat" in n && "dumbbell" in eq }, "Dumbbell_Squat"),
        Pair({ n, _ -> "squat" in n }, "Bodyweight_Squat"),

        Pair({ n, _ -> "romanian" in n || "stiff" in n }, "Romanian_Deadlift"),
        Pair({ n, _ -> "sumo" in n && "deadlift" in n }, "Sumo_Deadlift"),
        Pair({ n, _ -> "deadlift" in n }, "Barbell_Deadlift"),
        Pair({ n, _ -> "good morning" in n }, "Good_Morning"),
        Pair({ n, _ -> "hip thrust" in n }, "Barbell_Hip_Thrust"),
        Pair({ n, _ -> "glute bridge" in n || "hip lift" in n || "bridge" in n }, "Barbell_Glute_Bridge"),
        Pair({ n, _ -> "leg press" in n }, "Leg_Press"),
        Pair({ n, _ -> "leg extension" in n }, "Leg_Extensions"),
        Pair({ n, _ -> "seated" in n && "leg curl" in n }, "Seated_Leg_Curl"),
        Pair({ n, _ -> "leg curl" in n || "hamstring" in n }, "Lying_Leg_Curls"),
        Pair({ n, _ -> "lunge" in n && "barbell" in n }, "Barbell_Lunge"),
        Pair({ n, _ -> "lunge" in n }, "Dumbbell_Lunges"),
        Pair({ n, _ -> "step-up" in n || "step up" in n }, "Dumbbell_Step_Ups"),
        Pair({ n, _ -> "seated" in n && "calf" in n }, "Seated_Calf_Raise"),
        Pair({ n, _ -> "calf" in n }, "Standing_Calf_Raises"),

        Pair({ n, _ -> "close" in n && "bench press" in n }, "Close-Grip_Barbell_Bench_Press"),
        Pair({ n, eq -> "incline" in n && "press" in n && "dumbbell" in eq }, "Incline_Dumbbell_Press"),
        Pair({ n, _ -> "incline" in n && "bench" in n }, "Barbell_Incline_Bench_Press_-_Medium_Grip"),
        Pair({ n, eq -> "decline" in n && "press" in n && "dumbbell" in eq }, "Decline_Dumbbell_Bench_Press"),
        Pair({ n, _ -> "decline" in n && "bench" in n }, "Decline_Barbell_Bench_Press"),
        Pair({ n, eq -> ("bench press" in n || "chest press" in n) && "dumbbell" in eq }, "Dumbbell_Bench_Press"),
        Pair({ n, _ -> "bench press" in n || "chest press" in n }, "Barbell_Bench_Press_-_Medium_Grip"),
        Pair({ n, _ -> "pec deck" in n || "butterfly" in n }, "Butterfly"),
        Pair({ n, _ -> "crossover" in n || ("cable" in n && "fly" in n) }, "Cable_Crossover"),
        Pair({ n, _ -> "incline" in n && "fly" in n }, "Incline_Dumbbell_Flyes"),
        Pair({ n, _ -> "fly" in n && "reverse" !in n && "rear" !in n }, "Dumbbell_Flyes"),
        Pair({ n, _ -> "incline" in n && "push" in n }, "Incline_Push-Up"),
        Pair({ n, _ -> "decline" in n && "push" in n }, "Decline_Push-Up"),
        Pair({ n, _ -> ("diamond" in n || "close" in n) && "push" in n }, "Push-Ups_-_Close_Triceps_Position"),
        Pair({ n, _ -> "push-up" in n || "push up" in n || "pushup" in n }, "Pushups"),
        Pair({ n, _ -> "bench dip" in n }, "Bench_Dips"),
        Pair({ n, _ -> "tricep" in n && "dip" in n }, "Dips_-_Triceps_Version"),
        Pair({ n, _ -> "dip" in n }, "Dips_-_Chest_Version"),

        Pair({ n, _ -> "chin-up" in n || "chin up" in n }, "Chin-Up"),
        Pair({ n, _ -> "assisted" in n && "pull" in n }, "Band_Assisted_Pull-Up"),
        Pair({ n, _ -> "pull-up" in n || "pull up" in n || "pullup" in n || "muscle-up" in n }, "Pullups"),
        Pair({ n, _ -> "close" in n && "pulldown" in n }, "Close-Grip_Front_Lat_Pulldown"),
        Pair({ n, _ -> "pulldown" in n }, "Wide-Grip_Lat_Pulldown"),
        Pair({ n, _ -> "face pull" in n }, "Face_Pull"),
        Pair({ n, _ -> "inverted row" in n }, "Inverted_Row"),
        Pair({ n, _ -> "t-bar" in n }, "Lying_T-Bar_Row"),
        Pair({ n, _ -> "upright row" in n }, "Upright_Barbell_Row"),
        Pair({ n, _ -> "seated" in n && "row" in n && "cable" in n }, "Seated_Cable_Rows"),
        Pair({ n, eq -> "row" in n && "cable" in eq }, "Seated_Cable_Rows"),
        Pair({ n, eq -> "row" in n && "dumbbell" in eq }, "One-Arm_Dumbbell_Row"),
        Pair({ n, _ -> "row" in n && "rowing" !in n }, "Bent_Over_Barbell_Row"),
        Pair({ n, eq -> "shrug" in n && "dumbbell" in eq }, "Dumbbell_Shrug"),
        Pair({ n, _ -> "shrug" in n }, "Barbell_Shrug"),
        Pair({ n, _ -> "back extension" in n || "hyperextension" in n || "bird dog" in n }, "Hyperextensions_Back_Extensions"),
        Pair({ n, eq -> "pullover" in n && "dumbbell" in eq }, "Straight-Arm_Dumbbell_Pullover"),
        Pair({ n, _ -> "pullover" in n }, "Bent-Arm_Barbell_Pullover"),

        Pair({ n, _ -> "arnold" in n }, "Arnold_Dumbbell_Press"),
        Pair({ n, _ -> "landmine" in n }, "Landmine_Linear_Jammer"),
        Pair({ n, eq -> ("shoulder press" in n || "overhead press" in n) && "dumbbell" in eq }, "Dumbbell_Shoulder_Press"),
        Pair({ n, _ -> "shoulder press" in n || "overhead press" in n || "military press" in n || "handstand" in n }, "Standing_Military_Press"),
        Pair({ n, _ -> "rear delt" in n || "reverse fly" in n }, "Reverse_Flyes"),
        Pair({ n, _ -> "lateral raise" in n }, "Side_Lateral_Raise"),
        Pair({ n, _ -> "front raise" in n || "y-raise" in n }, "Front_Dumbbell_Raise"),

        Pair({ n, _ -> "hammer" in n && "curl" in n }, "Hammer_Curls"),
        Pair({ n, _ -> "preacher" in n && "curl" in n }, "Preacher_Curl"),
        Pair({ n, _ -> "concentration" in n && "curl" in n }, "Concentration_Curls"),
        Pair({ n, _ -> "wrist" in n }, "Palms-Up_Barbell_Wrist_Curl_Over_A_Bench"),
        Pair({ n, eq -> "curl" in n && "ez" in eq }, "EZ-Bar_Curl"),
        Pair({ n, eq -> "curl" in n && "cable" in eq }, "Standing_Biceps_Cable_Curl"),
        Pair({ n, eq -> "curl" in n && "barbell" in eq }, "Barbell_Curl"),
        Pair({ n, _ -> "curl" in n && "leg" !in n && "hamstring" !in n }, "Dumbbell_Bicep_Curl"),

        Pair({ n, _ -> "rope" in n && "pushdown" in n }, "Triceps_Pushdown_-_Rope_Attachment"),
        Pair({ n, _ -> "pushdown" in n }, "Triceps_Pushdown"),
        Pair({ n, _ -> "kickback" in n && "tricep" in n }, "Tricep_Dumbbell_Kickback"),
        Pair({ n, _ -> "skull" in n || ("lying" in n && "tricep" in n) }, "Lying_Triceps_Press"),
        Pair({ n, _ -> "tricep" in n && "extension" in n }, "Standing_Dumbbell_Triceps_Extension"),

        Pair({ n, _ -> "ab wheel" in n || "rollout" in n || "wheel roller" in n }, "Ab_Roller"),
        Pair({ n, _ -> "hanging" in n && ("leg raise" in n || "knee raise" in n) }, "Hanging_Leg_Raise"),
        Pair({ n, _ -> "leg raise" in n || "v-up" in n || "dragon flag" in n || "l-sit" in n || "flutter" in n }, "Flutter_Kicks"),
        Pair({ n, _ -> "russian twist" in n || "twist" in n }, "Russian_Twist"),
        Pair({ n, _ -> "woodchop" in n || "pallof" in n }, "Standing_Cable_Wood_Chop"),
        Pair({ n, _ -> "mountain climber" in n }, "Mountain_Climbers"),
        Pair({ n, _ -> "bicycle" in n || "air bike" in n }, "Air_Bike"),
        Pair({ n, _ -> "side plank" in n || "side bend" in n }, "Side_Bridge"),
        Pair({ n, _ -> "plank" in n || "planche" in n || "hollow" in n }, "Plank"),
        Pair({ n, _ -> "heel touch" in n }, "Alternate_Heel_Touchers"),
        Pair({ n, _ -> "cable" in n && "crunch" in n }, "Cable_Crunch"),
        Pair({ n, _ -> "crunch" in n || "pilates" in n }, "Crunches"),
        Pair({ n, _ -> "sit-up" in n || "sit up" in n }, "3_4_Sit-Up"),
        Pair({ n, _ -> "dead bug" in n }, "Dead_Bug"),

        Pair({ n, _ -> "kettlebell" in n && "swing" in n }, "One-Arm_Kettlebell_Swings"),
        Pair({ n, _ -> "farmer" in n }, "Farmers_Walk"),
        Pair({ n, _ -> "clean" in n || "snatch" in n }, "Clean_and_Press"),
        Pair({ n, _ -> "turkish" in n }, "Kettlebell_Turkish_Get-Up_Squat_style"),
        Pair({ n, _ -> "battle rope" in n }, "Battling_Ropes"),
        Pair({ n, _ -> "sled" in n }, "Sled_Push"),
        Pair({ n, _ -> "jump rope" in n }, "Rope_Jumping"),
        Pair({ n, _ -> "box jump" in n }, "Box_Jump_Multiple_Response"),
        Pair({ n, _ -> "jump" in n || "hop" in n }, "Jumping_Jacks"),
        Pair({ n, _ -> "bike" in n || "cycling" in n }, "Bicycling_Stationary"),
        Pair({ n, _ -> "rowing" in n || "ergometer" in n }, "Rowing_Stationary"),
        Pair({ n, _ -> "burpee" in n }, "Burpee"),
        Pair({ n, _ -> "child" in n && "pose" in n }, "Childs_Pose"),
        Pair({ n, _ -> "cat" in n && "cow" in n }, "Cat_Stretch"),
        Pair({ n, _ -> "cobra" in n }, "Cobra_Stretch"),
        Pair({ n, _ -> "foam roll" in n }, "Upper_Back-Foam_Roller"),
        Pair({ n, _ -> "hip flexor" in n }, "Kneeling_Hip_Flexor"),
        Pair({ n, _ -> "pigeon" in n }, "Pigeon_Pose"),
        Pair({ n, _ -> "stretch" in n && "shoulder" in n }, "Shoulder_Stretch"),
        Pair({ n, _ -> "stretch" in n }, "Seated_Floor_Hamstring_Stretch")
    )

    private fun fallbackSlugFor(exercise: ExerciseItem): String {
        val bp = exercise.bp.lowercase().trim()
        val tg = exercise.tg.lowercase().trim()
        val eq = exercise.eq.lowercase().trim()
        val isBw = eq == "body weight" || eq == "assisted"
        val isDb = "dumbbell" in eq || "kettlebell" in eq
        val isCable = "cable" in eq || "band" in eq

        return when {
            "bicep" in tg -> when {
                isCable -> "Standing_Biceps_Cable_Curl"
                isDb -> "Dumbbell_Bicep_Curl"
                else -> "Barbell_Curl"
            }
            "tricep" in tg -> when {
                isBw -> "Bench_Dips"
                isCable -> "Triceps_Pushdown"
                isDb -> "Standing_Dumbbell_Triceps_Extension"
                else -> "Lying_Triceps_Press"
            }
            bp == "chest" || "pectoral" in tg -> when {
                isBw -> "Pushups"
                isCable -> "Cable_Crossover"
                isDb -> "Dumbbell_Bench_Press"
                "machine" in eq -> "Butterfly"
                else -> "Barbell_Bench_Press_-_Medium_Grip"
            }
            bp == "back" || "lat" in tg || "upper back" in tg || "trap" in tg || "spine" in tg -> when {
                isBw -> "Pullups"
                isCable -> "Wide-Grip_Lat_Pulldown"
                isDb -> "One-Arm_Dumbbell_Row"
                "trap" in tg -> "Barbell_Shrug"
                else -> "Bent_Over_Barbell_Row"
            }
            bp == "shoulders" || "delt" in tg -> when {
                isDb -> "Dumbbell_Shoulder_Press"
                isCable -> "Cable_Seated_Lateral_Raise"
                isBw -> "Incline_Push-Up"
                else -> "Standing_Military_Press"
            }
            bp == "upper arms" -> if (isDb) "Dumbbell_Bicep_Curl" else "Barbell_Curl"
            bp == "lower arms" || "forearm" in tg -> "Palms-Up_Barbell_Wrist_Curl_Over_A_Bench"
            bp == "upper legs" || "quad" in tg || "glute" in tg || "hamstring" in tg || "adductor" in tg || "abductor" in tg -> when {
                "hamstring" in tg -> "Romanian_Deadlift"
                "glute" in tg -> if (isBw) "Butt_Lift_Bridge" else "Barbell_Hip_Thrust"
                isBw -> "Bodyweight_Squat"
                isDb -> "Dumbbell_Squat"
                "machine" in eq -> "Leg_Press"
                else -> "Barbell_Full_Squat"
            }
            bp == "lower legs" || "calv" in tg -> "Standing_Calf_Raises"
            bp == "waist" || "abs" in tg || "oblique" in tg -> when {
                "oblique" in tg -> "Russian_Twist"
                isCable -> "Cable_Crunch"
                else -> "Crunches"
            }
            bp == "neck" -> "Barbell_Shrug"
            bp == "cardio" || "cardio" in tg -> "Jumping_Jacks"
            else -> if (isBw) "Burpee" else "Clean_and_Press"
        }
    }

    fun resolveMedia(
        exercise: ExerciseItem,
        allowBodyPartFallback: Boolean = true
    ): ExerciseMediaFrames? {
        val normName = exercise.n.lowercase().trim()
        val normEq = exercise.eq.lowercase().trim()

        // 1. Exact curated mapping
        EXACT_SLUGS[normName]?.let { return slugToFrames(it) }

        // 2. Smart keyword rules
        for ((predicate, slug) in KEYWORD_RULES) {
            if (predicate(normName, normEq)) {
                return slugToFrames(slug)
            }
        }

        // 3. Verified real-person studio fallback by body part & equipment so NO stick figures appear
        if (allowBodyPartFallback) {
            return slugToFrames(fallbackSlugFor(exercise))
        }
        return null
    }
}
