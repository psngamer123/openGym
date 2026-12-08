package com.example

import android.app.Application
import com.example.data.local.OpenGymDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.ExerciseCatalogRepository
import com.example.data.repository.GymRepository

class OpenGymApplication : Application() {
    val database: OpenGymDatabase by lazy { OpenGymDatabase.getInstance(this) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }
    val catalogRepository: ExerciseCatalogRepository by lazy {
        ExerciseCatalogRepository(this, database.customExerciseDao())
    }
    val gymRepository: GymRepository by lazy {
        GymRepository(
            routineDao = database.routineDao(),
            scheduleDao = database.scheduleDao(),
            workoutLogDao = database.workoutLogDao(),
            bodyWeightDao = database.bodyWeightDao(),
            bodyMeasurementDao = database.bodyMeasurementDao(),
            customExerciseDao = database.customExerciseDao(),
            progressPhotoDao = database.progressPhotoDao(),
            settingsDataStore = settingsDataStore
        )
    }
}
