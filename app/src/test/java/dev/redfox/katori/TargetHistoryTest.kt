package dev.redfox.katori

import dev.redfox.katori.domain.model.DailyTarget
import dev.redfox.katori.domain.model.targetOn
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class TargetHistoryTest {
    private val start = LocalDate.of(2026, 11, 1)

    @Test
    fun targetChangesApplyFromTheirDayForward() {
        val history = listOf(
            DailyTarget(start, 2155),
            DailyTarget(start.plusDays(10), 1900),
        )
        assertEquals(2155, targetOn(start.plusDays(9), history, 1800))
        assertEquals(1900, targetOn(start.plusDays(10), history, 1800))
        assertEquals(1900, targetOn(start.plusDays(30), history, 1800))
    }

    @Test
    fun daysBeforeTheFirstRecordedTargetUseTheFallback() {
        val history = listOf(DailyTarget(start, 2155))
        assertEquals(2100, targetOn(start.minusDays(1), history, 2100))
    }
}
