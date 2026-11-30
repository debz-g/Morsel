package dev.redfox.morsel

import dev.redfox.morsel.domain.model.LogEntry
import dev.redfox.morsel.domain.model.MealType
import dev.redfox.morsel.domain.model.UserProfile
import dev.redfox.morsel.presentation.today.TodayUiState
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TodayUiStateTest {
    private val day = LocalDate.of(2026, 11, 30)

    private fun entry(id: Long, meal: MealType, kcal: Int, servings: Double = 1.0) = LogEntry(
        id = id,
        foodId = id,
        foodName = "Food $id",
        localName = null,
        servingLabel = "1 katori",
        meal = meal,
        servings = servings,
        caloriesPerServing = kcal,
        date = day,
        loggedAt = id,
    )

    @Test
    fun totalsAndSectionsAddUp() {
        val state = TodayUiState(
            date = day,
            profile = UserProfile(targetKcal = 2155, onboardingComplete = true),
            logs = listOf(
                entry(1, MealType.LUNCH, 300),
                entry(2, MealType.SNACKS, 500),
                entry(3, MealType.SNACKS, 200, 0.5),
            ),
            isLoading = false,
        )
        assertEquals(900, state.consumedKcal)
        assertEquals(1255, state.remainingKcal)
        assertEquals(0, state.overKcal)
        assertEquals(300, state.sections.first { it.meal == MealType.LUNCH }.totalKcal)
        assertEquals(600, state.sections.first { it.meal == MealType.SNACKS }.totalKcal)
        assertTrue(state.sections.none { it.meal == MealType.BREAKFAST })
    }

    @Test
    fun overTargetIsReportedSeparately() {
        val state = TodayUiState(
            date = day,
            profile = UserProfile(targetKcal = 2155, onboardingComplete = true),
            logs = listOf(entry(1, MealType.DINNER, 2400)),
            isLoading = false,
        )
        assertEquals(245, state.overKcal)
        assertEquals(0, state.remainingKcal)
        assertEquals(1f, state.progress)
    }
}
