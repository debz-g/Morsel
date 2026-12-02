package dev.redfox.morsel.domain.model

import java.time.LocalDate

/** One move in the circuit. [cue] is the single coaching line shown while it runs. */
data class Exercise(val name: String, val cue: String, val target: String)

/** The circuit, in order. Exactly six moves; the planner and the timer both read this list. */
val Circuit: List<Exercise> = listOf(
    Exercise("Chair squats", "Touch the chair and go. Keep your chest up.", "Legs"),
    Exercise("Wide-grip incline push-ups", "Hands wide on the couch or table. Body in one line.", "Chest"),
    Exercise("Reverse lunges", "Step back, drop the knee, keep your chest up.", "Legs"),
    Exercise("Standing chest squeeze", "Palms together at chest height. Press hard and hold.", "Chest"),
    Exercise("Bent-over Y-T-W", "Hinge forward. Sweep Y, T, W and squeeze the upper back.", "Back"),
    Exercise("Plank with knee taps", "Flat back. Tap each knee down without sagging.", "Core"),
)

enum class StepKind { WORK, REST, ROUND_REST }

/** One timed block of a session. [round] and [exercise] are zero-based. */
data class WorkoutStep(
    val kind: StepKind,
    val round: Int,
    val exercise: Int,
    val seconds: Int,
)

/**
 * The whole session as numbers.
 *
 * A round is [Circuit] once through: `exercises * work + (exercises - 1) * rest`. The rest after the
 * last move of a round is not a 30s rest; it is the longer [roundRestSeconds], so rounds never carry
 * both. Rounds are packed greedily: `rounds = floor((block + roundRest) / (round + roundRest))`.
 */
data class WorkoutPlan(
    val exercises: List<Exercise>,
    val workSeconds: Int,
    val restSeconds: Int,
    val roundRestSeconds: Int,
    val blockSeconds: Int,
    val rounds: Int,
) {
    val setsPerRound: Int get() = exercises.size
    val totalSets: Int get() = rounds * setsPerRound
    val roundSeconds: Int get() = exercises.size * workSeconds + (exercises.size - 1) * restSeconds
    val totalWorkSeconds: Int get() = totalSets * workSeconds
    val totalSeconds: Int get() = if (rounds == 0) 0 else rounds * roundSeconds + (rounds - 1) * roundRestSeconds
    val totalRestSeconds: Int get() = totalSeconds - totalWorkSeconds
    val spareSeconds: Int get() = blockSeconds - totalSeconds

    /** Flat timeline the timer walks: work, rest, ..., last work, round rest, next round. */
    val steps: List<WorkoutStep> by lazy {
        buildList {
            for (round in 0 until rounds) {
                for (exercise in exercises.indices) {
                    add(WorkoutStep(StepKind.WORK, round, exercise, workSeconds))
                    val last = exercise == exercises.lastIndex
                    when {
                        !last -> add(WorkoutStep(StepKind.REST, round, exercise, restSeconds))
                        round < rounds - 1 -> add(WorkoutStep(StepKind.ROUND_REST, round, exercise, roundRestSeconds))
                    }
                }
            }
        }
    }
}

/** 50s work, 30s rest, 60s between rounds, in a 50-minute block: six rounds, 36 sets, exactly 50:00. */
fun planWorkout(
    exercises: List<Exercise> = Circuit,
    workSeconds: Int = 50,
    restSeconds: Int = 30,
    roundRestSeconds: Int = 60,
    blockSeconds: Int = 50 * 60,
): WorkoutPlan {
    require(exercises.isNotEmpty() && workSeconds > 0 && restSeconds >= 0 && roundRestSeconds >= 0)
    val round = exercises.size * workSeconds + (exercises.size - 1) * restSeconds
    val rounds = ((blockSeconds + roundRestSeconds) / (round + roundRestSeconds)).coerceAtLeast(0)
    return WorkoutPlan(exercises, workSeconds, restSeconds, roundRestSeconds, blockSeconds, rounds)
}

/** What was done on a day. Rounds can exceed the plan; the user has done up to ten. */
data class WorkoutDay(val date: LocalDate, val rounds: Int, val walkMinutes: Int) {
    val circuitDone: Boolean get() = rounds > 0
    val walkDone: Boolean get() = walkMinutes >= WalkTargetMinutes
}

const val WalkTargetMinutes = 30
