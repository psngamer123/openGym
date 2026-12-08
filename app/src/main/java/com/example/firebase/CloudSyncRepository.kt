package com.example.firebase

import android.content.Context
import androidx.annotation.Keep
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemePreset
import com.example.data.model.BodyMeasurementEntry
import com.example.data.model.BodyWeightEntry
import com.example.data.model.LoggedExercise
import com.example.data.model.LoggedSet
import com.example.data.model.Routine
import com.example.data.model.RoutineExercise
import com.example.data.model.SeasonalThemeMode
import com.example.data.model.SetType
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.example.data.model.WorkoutLog
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

@Keep
@IgnoreExtraProperties
data class CloudSyncSummary(
    val routinesCount: Int = 0,
    val workoutsCount: Int = 0,
    val bodyWeightsCount: Int = 0,
    val measurementsCount: Int = 0,
    val syncedAtMs: Long = System.currentTimeMillis()
)

data class CloudPulledSnapshot(
    val profileSettingsPatch: ((UserSettings) -> UserSettings)?,
    val routines: List<Routine>,
    val schedule: Map<Int, List<String>>,
    val workouts: List<WorkoutLog>,
    val bodyWeights: List<BodyWeightEntry>,
    val measurements: List<BodyMeasurementEntry>,
    val pulledAtMs: Long = System.currentTimeMillis()
)

class CloudSyncRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before syncing to Firestore.")
    }

    private fun sanitizeDocId(raw: String, fallbackPrefix: String): String {
        val cleaned = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(128)
        return cleaned.ifBlank { "${fallbackPrefix}_${System.currentTimeMillis()}" }
    }

    private suspend fun upsertDocument(
        docRef: DocumentReference,
        userId: String,
        mutableFields: Map<String, Any>
    ) {
        val exists = docRef.get().await().exists()
        if (exists) {
            val updatePayload = LinkedHashMap<String, Any>(mutableFields.size + 1)
            updatePayload.putAll(mutableFields)
            updatePayload["updatedAt"] = FieldValue.serverTimestamp()
            docRef.update(updatePayload).await()
        } else {
            val createPayload = LinkedHashMap<String, Any>(mutableFields.size + 3)
            createPayload["userId"] = userId
            createPayload.putAll(mutableFields)
            createPayload["createdAt"] = FieldValue.serverTimestamp()
            createPayload["updatedAt"] = FieldValue.serverTimestamp()
            docRef.set(createPayload).await()
        }
    }

    /**
     * Pushes openGym profile, routines, weekly schedule, completed workouts, body weight,
     * and body circumference measurements to the authenticated user's Firestore space.
     * Intimate progress photos remain strictly local-only.
     */
    suspend fun pushLocalDataToCloud(
        settings: UserSettings,
        routines: List<Routine>,
        schedule: Map<Int, List<String>>,
        workouts: List<WorkoutLog>,
        bodyWeights: List<BodyWeightEntry>,
        measurements: List<BodyMeasurementEntry>
    ): Result<CloudSyncSummary> {
        var currentPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)

            // 1. Profile & settings
            val profileRef = userDoc.collection("profile").document("settings")
            currentPath = profileRef.path
            val displayName = (auth.currentUser?.displayName ?: "").trim().take(80)
            val weeklyGoal = schedule.values.count { it.isNotEmpty() }.coerceIn(1, 7)
            val profileFields = mapOf<String, Any>(
                "displayName" to displayName,
                "unit" to if (settings.unit == WeightUnit.KG) "kg" else "lbs",
                "language" to settings.language.code.take(12).ifBlank { "AUTO" },
                "theme" to "DARK",
                "accentColor" to settings.themePreset.name.take(30),
                "restTimerSec" to settings.defaultRestSec.coerceIn(0, 600),
                "weeklyGoal" to weeklyGoal,
                "seasonalThemeMode" to settings.seasonalThemeMode.name,
                "adventOpenedDays" to settings.adventOpenedDays.filter { it in 1..24 }.sorted().take(24)
            )
            upsertDocument(profileRef, uid, profileFields)

            // 2. Routines
            routines.take(50).forEachIndexed { idx, routine ->
                val docId = sanitizeDocId(routine.id, "routine")
                val ref = userDoc.collection("routines").document(docId)
                currentPath = ref.path
                val exerciseMaps = routine.exercises.take(40).map { ex ->
                    mapOf<String, Any>(
                        "exerciseId" to ex.exerciseId.take(100),
                        "sets" to ex.sets.coerceIn(1, 30),
                        "mode" to ex.mode.take(20),
                        "reps" to ex.reps.coerceIn(0, 500),
                        "repsMin" to ex.repsMin.coerceIn(0, 500),
                        "repsMax" to ex.repsMax.coerceIn(0, 500),
                        "sec" to ex.sec.coerceIn(0, 3600),
                        "restSec" to (ex.restSec ?: 0).coerceIn(0, 600),
                        "prog" to ex.prog.take(24),
                        "incKg" to ex.incKg.coerceIn(0.0, 100.0),
                        "isBodyweight" to ex.isBodyweight,
                        "isPerSide" to ex.isPerSide,
                        "notes" to ex.note.take(250)
                    )
                }
                val routineFields = mapOf<String, Any>(
                    "name" to routine.name.trim().ifBlank { "Routine" }.take(100),
                    "description" to routine.glyph.take(300),
                    "sortOrder" to routine.sortOrder.coerceIn(0, 500),
                    "exercises" to exerciseMaps
                )
                upsertDocument(ref, uid, routineFields)
            }

            // 3. Weekly schedule (day_0 through day_6 mapped from ISO weekday 1..7)
            for (dayOfWeek in 0..6) {
                val docId = "day_$dayOfWeek"
                val ref = userDoc.collection("schedule").document(docId)
                currentPath = ref.path
                val assigned = schedule[dayOfWeek + 1]?.firstOrNull().orEmpty().take(128)
                val schedFields = mapOf<String, Any>(
                    "dayOfWeek" to dayOfWeek,
                    "routineId" to assigned
                )
                upsertDocument(ref, uid, schedFields)
            }

            // 4. Recent workouts (up to 80 latest sessions)
            val syncedWorkouts = workouts.sortedByDescending { it.startTimeMs }.take(80)
            syncedWorkouts.forEach { workout ->
                val docId = sanitizeDocId(workout.id, "workout")
                val ref = userDoc.collection("workouts").document(docId)
                currentPath = ref.path
                val exerciseMaps = workout.entries.take(40).map { entry ->
                    mapOf<String, Any>(
                        "exerciseId" to entry.exerciseId.take(100),
                        "exerciseName" to entry.exerciseName.take(120),
                        "bodyPart" to entry.bodyPart.take(60),
                        "targetMuscle" to entry.targetMuscle.take(60),
                        "equipment" to entry.equipment.take(60),
                        "mode" to entry.mode.take(20),
                        "isBodyweight" to entry.isBodyweight,
                        "note" to entry.note.take(250),
                        "sets" to entry.sets.take(30).map { set ->
                            mapOf<String, Any>(
                                "weightKg" to set.weightKg.coerceIn(0.0, 2000.0),
                                "reps" to set.reps.coerceIn(0, 1000),
                                "sec" to set.sec.coerceIn(0, 86400),
                                "done" to set.done,
                                "isWarmup" to set.isWarmup,
                                "setType" to set.setType.name
                            )
                        }
                    )
                }
                val workoutFields = mapOf<String, Any>(
                    "routineId" to (workout.routineId ?: "quick").take(128),
                    "routineName" to workout.routineName.trim().ifBlank { "Workout" }.take(120),
                    "dateIso" to workout.dateIso.take(20).ifBlank { "2026-01-01" },
                    "startedAtMs" to workout.startTimeMs.coerceAtLeast(0L),
                    "durationSec" to workout.durationSec.toInt().coerceIn(0, 86400),
                    "totalVolume" to workout.totalVolumeKg.coerceIn(0.0, 5_000_000.0),
                    "completedSets" to workout.totalSets.coerceIn(0, 500),
                    "mood" to 0,
                    "notes" to workout.notes.take(1000),
                    "exercises" to exerciseMaps
                )
                upsertDocument(ref, uid, workoutFields)
            }

            // 5. Body weight entries (up to 90 recent)
            val syncedWeights = bodyWeights.sortedByDescending { it.dateIso }.take(90)
            syncedWeights.forEach { bw ->
                val docId = sanitizeDocId(bw.dateIso, "bw")
                val ref = userDoc.collection("bodyWeights").document(docId)
                currentPath = ref.path
                val bwFields = mapOf<String, Any>(
                    "dateIso" to bw.dateIso.take(20),
                    "weightKg" to bw.weightKg.coerceIn(10.0, 500.0),
                    "note" to bw.note.take(300)
                )
                upsertDocument(ref, uid, bwFields)
            }

            // 6. Body circumference measurements (progress photos stay local-only)
            val syncedMeasurements = measurements.sortedByDescending { it.dateIso }.take(60)
            syncedMeasurements.forEach { meas ->
                val docId = sanitizeDocId(meas.dateIso, "meas")
                val ref = userDoc.collection("measurements").document(docId)
                currentPath = ref.path
                val metricsMap = buildMap<String, Double> {
                    meas.waistCm?.let { put("waistCm", it) }
                    meas.chestCm?.let { put("chestCm", it) }
                    meas.armsCm?.let { put("armsCm", it) }
                    meas.thighsCm?.let { put("thighsCm", it) }
                    meas.neckCm?.let { put("neckCm", it) }
                    meas.shouldersCm?.let { put("shouldersCm", it) }
                    meas.forearmsCm?.let { put("forearmsCm", it) }
                    meas.hipsCm?.let { put("hipsCm", it) }
                    meas.calvesCm?.let { put("calvesCm", it) }
                    meas.bodyFatPct?.let { put("bodyFatPct", it) }
                }
                val measFields = mapOf<String, Any>(
                    "dateIso" to meas.dateIso.take(20),
                    "metrics" to metricsMap,
                    "note" to meas.notes.take(300)
                )
                upsertDocument(ref, uid, measFields)
            }

            Result.success(
                CloudSyncSummary(
                    routinesCount = routines.size.coerceAtMost(50),
                    workoutsCount = syncedWorkouts.size,
                    bodyWeightsCount = syncedWeights.size,
                    measurementsCount = syncedMeasurements.size
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    /**
     * Pulls all user-scoped records from Firestore to restore or merge on this device.
     */
    suspend fun pullCloudData(): Result<CloudPulledSnapshot> {
        var currentPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val userDoc = db.collection("users").document(uid)

            // 1. Profile
            val profileRef = userDoc.collection("profile").document("settings")
            currentPath = profileRef.path
            val profileSnap = profileRef.get().await()
            val profilePatch: ((UserSettings) -> UserSettings)? = if (profileSnap.exists()) {
                val data = profileSnap.data.orEmpty()
                val unitStr = data["unit"] as? String
                val langCode = data["language"] as? String
                val accentStr = data["accentColor"] as? String
                val restSec = (data["restTimerSec"] as? Number)?.toInt()
                val seasonStr = data["seasonalThemeMode"] as? String
                val adventRaw = (data["adventOpenedDays"] as? List<*>)
                    ?.mapNotNull { (it as? Number)?.toInt() }
                    ?.filter { it in 1..24 }
                    ?.toSet()
                val patch: (UserSettings) -> UserSettings = { current ->
                    current.copy(
                        unit = when (unitStr) {
                            "lbs" -> WeightUnit.LB
                            "kg" -> WeightUnit.KG
                            else -> current.unit
                        },
                        language = AppLanguage.entries.firstOrNull { it.code == langCode } ?: current.language,
                        themePreset = AppThemePreset.entries.firstOrNull { it.name == accentStr } ?: current.themePreset,
                        defaultRestSec = restSec?.coerceIn(0, 600) ?: current.defaultRestSec,
                        seasonalThemeMode = SeasonalThemeMode.entries.firstOrNull { it.name == seasonStr }
                            ?: current.seasonalThemeMode,
                        adventOpenedDays = current.adventOpenedDays + (adventRaw ?: emptySet())
                    )
                }
                patch
            } else null

            // 2. Routines
            currentPath = "users/$uid/routines"
            val routineSnaps = userDoc.collection("routines").get().await()
            val routines = routineSnaps.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                val name = (data["name"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val glyph = (data["description"] as? String)?.takeIf { it.isNotBlank() } ?: "barbell"
                val sortOrder = (data["sortOrder"] as? Number)?.toInt() ?: 0
                val rawExercises = data["exercises"] as? List<*> ?: emptyList<Any>()
                val exercises = rawExercises.mapNotNull { item ->
                    val map = item as? Map<*, *> ?: return@mapNotNull null
                    val exId = map["exerciseId"] as? String ?: return@mapNotNull null
                    val restRaw = (map["restSec"] as? Number)?.toInt() ?: 0
                    RoutineExercise(
                        exerciseId = exId,
                        sets = ((map["sets"] as? Number)?.toInt() ?: 3).coerceIn(1, 30),
                        mode = (map["mode"] as? String) ?: "reps",
                        reps = (map["reps"] as? Number)?.toInt() ?: 10,
                        repsMin = (map["repsMin"] as? Number)?.toInt() ?: 8,
                        repsMax = (map["repsMax"] as? Number)?.toInt() ?: 12,
                        sec = (map["sec"] as? Number)?.toInt() ?: 45,
                        restSec = restRaw.takeIf { it > 0 },
                        prog = (map["prog"] as? String) ?: "linear",
                        incKg = (map["incKg"] as? Number)?.toDouble() ?: 2.5,
                        isBodyweight = (map["isBodyweight"] as? Boolean) ?: false,
                        isPerSide = (map["isPerSide"] as? Boolean) ?: false,
                        note = (map["notes"] as? String) ?: ""
                    )
                }
                Routine(
                    id = doc.id,
                    name = name,
                    glyph = glyph,
                    exercises = exercises,
                    sortOrder = sortOrder
                )
            }

            // 3. Schedule
            currentPath = "users/$uid/schedule"
            val schedSnaps = userDoc.collection("schedule").get().await()
            val schedule = buildMap<Int, List<String>> {
                schedSnaps.documents.forEach { doc ->
                    val data = doc.data ?: return@forEach
                    val day = (data["dayOfWeek"] as? Number)?.toInt() ?: return@forEach
                    val routineId = (data["routineId"] as? String).orEmpty()
                    if (day in 0..6) {
                        put(day, if (routineId.isBlank()) emptyList() else listOf(routineId))
                    }
                }
            }

            // 4. Workouts
            currentPath = "users/$uid/workouts"
            val workoutSnaps = userDoc.collection("workouts").get().await()
            val workouts = workoutSnaps.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                val routineName = (data["routineName"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val dateIso = (data["dateIso"] as? String)?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                val startedAtMs = (data["startedAtMs"] as? Number)?.toLong() ?: 0L
                val durationSec = (data["durationSec"] as? Number)?.toLong() ?: 0L
                val totalVolume = (data["totalVolume"] as? Number)?.toDouble() ?: 0.0
                val completedSets = (data["completedSets"] as? Number)?.toInt() ?: 0
                val notes = (data["notes"] as? String) ?: ""
                val routineId = (data["routineId"] as? String)?.takeIf { it.isNotBlank() && it != "quick" }
                val rawEntries = data["exercises"] as? List<*> ?: emptyList<Any>()
                val entries = rawEntries.mapNotNull { item ->
                    val map = item as? Map<*, *> ?: return@mapNotNull null
                    val exId = map["exerciseId"] as? String ?: return@mapNotNull null
                    val rawSets = map["sets"] as? List<*> ?: emptyList<Any>()
                    val sets = rawSets.mapNotNull { setAny ->
                        val sm = setAny as? Map<*, *> ?: return@mapNotNull null
                        val setTypeName = sm["setType"] as? String
                        LoggedSet(
                            weightKg = (sm["weightKg"] as? Number)?.toDouble() ?: 0.0,
                            reps = (sm["reps"] as? Number)?.toInt() ?: 0,
                            sec = (sm["sec"] as? Number)?.toInt() ?: 0,
                            done = (sm["done"] as? Boolean) ?: true,
                            isWarmup = (sm["isWarmup"] as? Boolean) ?: false,
                            setType = SetType.entries.firstOrNull { it.name == setTypeName } ?: SetType.WORKING
                        )
                    }
                    LoggedExercise(
                        exerciseId = exId,
                        exerciseName = (map["exerciseName"] as? String) ?: exId,
                        bodyPart = (map["bodyPart"] as? String) ?: "",
                        targetMuscle = (map["targetMuscle"] as? String) ?: "",
                        equipment = (map["equipment"] as? String) ?: "",
                        mode = (map["mode"] as? String) ?: "reps",
                        isBodyweight = (map["isBodyweight"] as? Boolean) ?: false,
                        sets = sets,
                        note = (map["note"] as? String) ?: ""
                    )
                }
                WorkoutLog(
                    id = doc.id,
                    dateIso = dateIso,
                    startTimeMs = startedAtMs,
                    endTimeMs = startedAtMs + durationSec * 1000L,
                    routineId = routineId,
                    routineName = routineName,
                    entries = entries,
                    totalVolumeKg = totalVolume,
                    totalSets = completedSets,
                    notes = notes
                )
            }

            // 5. Body weights
            currentPath = "users/$uid/bodyWeights"
            val bwSnaps = userDoc.collection("bodyWeights").get().await()
            val bodyWeights = bwSnaps.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                val dateIso = (data["dateIso"] as? String) ?: doc.id
                val weightKg = (data["weightKg"] as? Number)?.toDouble() ?: return@mapNotNull null
                val updatedTs = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                BodyWeightEntry(
                    dateIso = dateIso,
                    weightKg = weightKg,
                    timestampMs = updatedTs?.toDate()?.time ?: System.currentTimeMillis(),
                    note = (data["note"] as? String) ?: ""
                )
            }

            // 6. Body measurements
            currentPath = "users/$uid/measurements"
            val measSnaps = userDoc.collection("measurements").get().await()
            val measurements = measSnaps.documents.mapNotNull { doc ->
                val data = doc.data ?: return@mapNotNull null
                val dateIso = (data["dateIso"] as? String) ?: doc.id
                val metrics = data["metrics"] as? Map<*, *> ?: emptyMap<String, Any>()
                fun metric(key: String): Double? = (metrics[key] as? Number)?.toDouble()
                BodyMeasurementEntry(
                    dateIso = dateIso,
                    waistCm = metric("waistCm"),
                    chestCm = metric("chestCm"),
                    armsCm = metric("armsCm"),
                    thighsCm = metric("thighsCm"),
                    neckCm = metric("neckCm"),
                    shouldersCm = metric("shouldersCm"),
                    forearmsCm = metric("forearmsCm"),
                    hipsCm = metric("hipsCm"),
                    calvesCm = metric("calvesCm"),
                    bodyFatPct = metric("bodyFatPct"),
                    notes = (data["note"] as? String) ?: ""
                )
            }

            Result.success(
                CloudPulledSnapshot(
                    profileSettingsPatch = profilePatch,
                    routines = routines,
                    schedule = schedule,
                    workouts = workouts,
                    bodyWeights = bodyWeights,
                    measurements = measurements
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, currentPath)
            Result.failure(e)
        }
    }
}
