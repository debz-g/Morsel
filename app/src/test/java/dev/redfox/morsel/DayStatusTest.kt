package dev.redfox.morsel

import dev.redfox.morsel.domain.model.DayStatus
import dev.redfox.morsel.domain.model.dayStatus
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class DayStatusTest {
    private val today = LocalDate.of(2026, 11, 30)
    private val start = today.minusDays(10).toEpochDay()

    @Test
    fun loggedUnderOrAtTargetIsGreen() {
        assertEquals(DayStatus.ON_TARGET, dayStatus(today.minusDays(1), today, start, 2155.0, 2155))
        assertEquals(DayStatus.ON_TARGET, dayStatus(today.minusDays(2), today, start, 1700.0, 2155))
    }

    @Test
    fun loggedOverTargetIsAmber() {
        assertEquals(DayStatus.OVER, dayStatus(today.minusDays(1), today, start, 2156.0, 2155))
    }

    @Test
    fun aPastDayWithoutFoodIsRed() {
        assertEquals(DayStatus.MISSED, dayStatus(today.minusDays(1), today, start, null, 2155))
    }

    @Test
    fun todayWithoutFoodIsOpenNotMissed() {
        assertEquals(DayStatus.TODAY_OPEN, dayStatus(today, today, start, null, 2155))
    }

    @Test
    fun futureAndPreStartDaysStayNeutral() {
        assertEquals(DayStatus.FUTURE, dayStatus(today.plusDays(1), today, start, null, 2155))
        assertEquals(DayStatus.BEFORE_START, dayStatus(today.minusDays(11), today, start, null, 2155))
    }

    @Test
    fun noStartDateMeansNothingIsJudged() {
        assertEquals(DayStatus.BEFORE_START, dayStatus(today.minusDays(1), today, null, null, 2155))
    }
}
