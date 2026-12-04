package com.example

import com.example.data.model.HomeWorkoutCatalog
import com.example.data.model.HomeWorkoutMode
import com.example.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun homeWorkoutCatalogHasThreeModesAndNoForearmExercises() {
        assertEquals(3, HomeWorkoutMode.entries.size)
        HomeWorkoutMode.entries.forEach { mode ->
            val list = HomeWorkoutCatalog.exercisesForMode(mode)
            assertTrue(list.isNotEmpty())
            assertFalse(list.any { it.targetMuscle.contains("antebraço", ignoreCase = true) })
        }
    }

    @Test
    fun streakCountsConsecutiveDaysIncludingToday() {
        val today = DateUtils.todayEpochDay()
        val streak = DateUtils.calculateStreak(setOf(today - 2, today - 1, today))
        assertEquals(3, streak)
    }
}
