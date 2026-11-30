package dev.redfox.morsel

import dev.redfox.morsel.domain.model.MealType
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MealWindowTest {
    @Test
    fun theVisibleDayIsLunchSnacksDinner() {
        assertEquals(listOf(MealType.LUNCH, MealType.SNACKS, MealType.DINNER), MealType.visible)
        assertFalse(MealType.visible.contains(MealType.BREAKFAST))
    }

    @Test
    fun lunchAtHalfPastTwelve() {
        assertEquals(MealType.LUNCH, MealType.forTime(LocalTime.of(12, 30)))
    }

    @Test
    fun lateDinnerAtHalfPastNineAndAfterMidnight() {
        assertEquals(MealType.DINNER, MealType.forTime(LocalTime.of(21, 30)))
        assertEquals(MealType.DINNER, MealType.forTime(LocalTime.of(1, 0)))
    }

    @Test
    fun everythingOutsideThoseWindowsIsASnack() {
        assertEquals(MealType.SNACKS, MealType.forTime(LocalTime.of(9, 0)))
        assertEquals(MealType.SNACKS, MealType.forTime(LocalTime.of(17, 0)))
        assertTrue(MealType.forTime(LocalTime.NOON) in MealType.visible)
    }
}
