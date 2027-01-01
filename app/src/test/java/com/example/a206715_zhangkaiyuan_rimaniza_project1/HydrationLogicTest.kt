package com.example.a206715_zhangkaiyuan_rimaniza_project1

import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.DrinkType
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.HydrationStatus
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.HydrationUiState
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.UserProfile
import com.example.a206715_zhangkaiyuan_rimaniza_project1.data.WaterEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Plain JUnit tests for the calculation logic that the ViewModel uses.
 * They run on the JVM (`gradlew test`), no emulator required.
 */
class HydrationLogicTest {

    @Test
    fun dailyGoal_usesWeightAndActivity() {
        val profile = UserProfile(name = "Test", weightKg = 62, activityMinutes = 30)
        // 62 * 35 + 350 = 2520 -> rounded to 2500
        assertEquals(2500, profile.dailyGoalMl)
    }

    @Test
    fun coffeeHydratesLessThanWater() {
        val water = WaterEntry(id = 1, amountMl = 500, drink = DrinkType.WATER, timestamp = 0L)
        val coffee = WaterEntry(id = 2, amountMl = 500, drink = DrinkType.COFFEE, timestamp = 0L)
        assertEquals(500, water.effectiveMl)
        assertEquals(400, coffee.effectiveMl)
    }

    @Test
    fun progressAndRemainingAreDerivedFromEntries() {
        val now = System.currentTimeMillis()
        val state = HydrationUiState(
            entries = listOf(
                WaterEntry(id = 1, amountMl = 500, drink = DrinkType.WATER, timestamp = now),
                WaterEntry(id = 2, amountMl = 500, drink = DrinkType.WATER, timestamp = now)
            ),
            profile = UserProfile(weightKg = 62, activityMinutes = 30)
        )
        assertEquals(1000, state.todayEffectiveMl)
        assertEquals(40, state.progressPercent)
        assertEquals(1500, state.remainingMl)
        assertEquals(HydrationStatus.BEHIND, state.status)
    }

    @Test
    fun statusThresholdsAreConsistent() {
        assertEquals(HydrationStatus.EMPTY, HydrationStatus.from(0, hasEntries = false))
        assertEquals(HydrationStatus.DEHYDRATED, HydrationStatus.from(20, hasEntries = true))
        assertEquals(HydrationStatus.ALMOST, HydrationStatus.from(80, hasEntries = true))
        assertEquals(HydrationStatus.COMPLETE, HydrationStatus.from(100, hasEntries = true))
        assertEquals(HydrationStatus.OVER, HydrationStatus.from(140, hasEntries = true))
    }

    @Test
    fun emptyStateHasNoProgress() {
        val state = HydrationUiState()
        assertTrue(state.todayEntries.isEmpty())
        assertEquals(0, state.progressPercent)
        assertEquals(HydrationStatus.EMPTY, state.status)
    }
}
