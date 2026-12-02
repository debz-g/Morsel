package dev.redfox.morsel

import dev.redfox.morsel.domain.model.Circuit
import dev.redfox.morsel.domain.model.StepKind
import dev.redfox.morsel.domain.model.planWorkout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutPlanTest {
    private val plan = planWorkout()

    @Test fun circuitHasTheSixRequestedMoves() {
        assertEquals(
            listOf(
                "Chair squats", "Wide-grip incline push-ups", "Reverse lunges",
                "Standing chest squeeze", "Bent-over Y-T-W", "Plank with knee taps",
            ),
            Circuit.map { it.name },
        )
    }

    @Test fun fiftyMinuteBlockIsSixRoundsOf450Seconds() {
        assertEquals(450, plan.roundSeconds)
        assertEquals(6, plan.rounds)
        assertEquals(36, plan.totalSets)
        assertEquals(3000, plan.totalSeconds)
        assertEquals(0, plan.spareSeconds)
        assertEquals(1800, plan.totalWorkSeconds)
        assertEquals(1200, plan.totalRestSeconds)
    }

    @Test fun timelineMatchesTheTotals() {
        assertEquals(plan.totalSeconds, plan.steps.sumOf { it.seconds })
        assertEquals(36, plan.steps.count { it.kind == StepKind.WORK })
        assertEquals(5 * 6, plan.steps.count { it.kind == StepKind.REST })
        assertEquals(5, plan.steps.count { it.kind == StepKind.ROUND_REST })
        assertTrue(plan.steps.filter { it.kind == StepKind.WORK }.all { it.seconds == 50 })
        assertTrue(plan.steps.filter { it.kind == StepKind.REST }.all { it.seconds == 30 })
        assertEquals(StepKind.WORK, plan.steps.last().kind)
    }

    @Test fun neverOverrunsTheBlock() {
        for (minutes in 1..90) {
            val p = planWorkout(blockSeconds = minutes * 60)
            assertTrue(p.totalSeconds <= p.blockSeconds)
            // one more round would not have fit
            assertTrue(p.totalSeconds + p.roundSeconds + p.roundRestSeconds > p.blockSeconds || p.rounds == 0 && p.roundSeconds > p.blockSeconds)
        }
    }

    @Test fun shortBlockFitsNoRounds() {
        val p = planWorkout(blockSeconds = 300)
        assertEquals(0, p.rounds)
        assertEquals(0, p.totalSeconds)
        assertTrue(p.steps.isEmpty())
    }
}
