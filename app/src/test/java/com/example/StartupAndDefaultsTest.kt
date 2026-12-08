package com.example

import com.example.data.model.CURRENT_WHATS_NEW_VERSION
import com.example.data.model.DEFAULT_HOME_MODULES
import com.example.data.model.EffortScale
import com.example.data.model.ExerciseItem
import com.example.data.model.ExercisePlateLoadingMode
import com.example.data.model.ExercisePreference
import com.example.data.model.UserSettings
import com.example.data.model.WeightUnit
import com.example.data.repository.ExerciseCatalogRepository
import com.example.domain.ExerciseMediaCatalog
import com.example.domain.PlateCalculator
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class StartupAndDefaultsTest {

    @Test
    fun defaultUserSettings_matchOriginalOpenGymDefaults() {
        val defaults = UserSettings()
        assertEquals("1.4.6", CURRENT_WHATS_NEW_VERSION)
        assertEquals(EffortScale.OFF, defaults.effortScale)
        assertFalse("Gradient cards off by default like original OLED openGym", defaults.gradientCards)
        assertFalse("Optional health coach bar off by default like original openGym", defaults.moduleHealth)
        assertFalse("Optional gym check-in off by default like original openGym", defaults.moduleGymCheckIn)
        assertFalse("Optional AI coach off by default", defaults.moduleAiCoach)
        assertTrue("Form demos on by default", defaults.moduleFormDemos)
        assertTrue("Plate math on by default", defaults.modulePlateMath)
        assertEquals("calendar", DEFAULT_HOME_MODULES[0])
        assertEquals("today", DEFAULT_HOME_MODULES[1])
        assertEquals("streak", DEFAULT_HOME_MODULES[2])
    }

    @Test
    fun bundledExercisesJson_decodesCleanlyAndResolvesRealPersonMediaForAll() {
        val candidates = listOf(
            File("src/main/assets/exercises.json"),
            File("app/src/main/assets/exercises.json")
        )
        val assetFile = candidates.firstOrNull { it.exists() }
        assertTrue("Bundled exercises.json asset must exist", assetFile != null)
        val json = Json { ignoreUnknownKeys = true }
        val items = json.decodeFromString<List<ExerciseItem>>(assetFile!!.readText())
        assertTrue("Exercise catalog should contain hundreds of exercises", items.size > 200)
        assertEquals(items.size, items.map { it.id }.toSet().size)
        assertTrue(ExerciseCatalogRepository.BUILTIN_EXTRA_EXERCISES.isNotEmpty())

        val allItems = items + ExerciseCatalogRepository.BUILTIN_EXTRA_EXERCISES
        allItems.forEach { ex ->
            val media = ExerciseMediaCatalog.resolveMedia(ex)
            assertNotNull("Every exercise must resolve to a real-person studio demo: ${ex.n}", media)
            assertTrue(media!!.frame0Url.endsWith("/0.jpg"))
            assertTrue(media.frame1Url.endsWith("/1.jpg"))
        }

        val ytUrl = ExerciseMediaCatalog.buildYouTubeSearchUrl(allItems.first(), isEs = true)
        assertTrue(ytUrl.startsWith("https://www.youtube.com/results?search_query="))
    }

    @Test
    fun perExercisePlateLoadingModes_calculateBaseWeightSingleSideAndStackAccurately() {
        val plates = listOf(25.0, 20.0, 15.0, 10.0, 5.0, 2.5, 1.25)

        // Smith machine with "No bar" (0 kg base weight) -> 60 kg = 30 kg per side (20 + 10)
        val smithNoBar = PlateCalculator.calculateForExercise(
            targetTotalKg = 60.0,
            equipment = "smith machine",
            preference = ExercisePreference(
                plateLoadingMode = ExercisePlateLoadingMode.BARBELL,
                baseWeightKg = 0.0
            ),
            gymBarWeightKg = 20.0,
            ownedPlatesKg = plates,
            unit = WeightUnit.KG
        )
        assertNotNull(smithNoBar)
        assertEquals(0.0, smithNoBar!!.barWeightKg, 0.01)
        assertEquals(listOf(25.0, 5.0), smithNoBar.platesPerSideKg)

        // Single-side plate-loaded machine with 10 kg carriage -> 35 kg total = 25 kg single plate
        val singleSide = PlateCalculator.calculateForExercise(
            targetTotalKg = 35.0,
            equipment = "leverage machine",
            preference = ExercisePreference(
                plateLoadingMode = ExercisePlateLoadingMode.SINGLE_SIDE,
                baseWeightKg = 10.0
            ),
            gymBarWeightKg = 20.0,
            ownedPlatesKg = plates,
            unit = WeightUnit.KG
        )
        assertNotNull(singleSide)
        assertEquals(listOf(25.0), singleSide!!.platesPerSideKg)

        // Weight stack cable with 5 kg step -> 40 kg = Pin #8
        val stack = PlateCalculator.calculateForExercise(
            targetTotalKg = 40.0,
            equipment = "cable",
            preference = ExercisePreference(
                plateLoadingMode = ExercisePlateLoadingMode.WEIGHT_STACK,
                baseWeightKg = 0.0,
                stackStepKg = 5.0
            ),
            gymBarWeightKg = 20.0,
            ownedPlatesKg = plates,
            unit = WeightUnit.KG
        )
        assertNotNull(stack)
        assertEquals(8, stack!!.pinNumber)

        // Off mode returns null
        val off = PlateCalculator.calculateForExercise(
            targetTotalKg = 60.0,
            equipment = "barbell",
            preference = ExercisePreference(plateLoadingMode = ExercisePlateLoadingMode.NONE),
            gymBarWeightKg = 20.0,
            ownedPlatesKg = plates,
            unit = WeightUnit.KG
        )
        assertNull(off)
    }
}
