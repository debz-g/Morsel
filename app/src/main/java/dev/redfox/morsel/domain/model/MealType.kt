package dev.redfox.morsel.domain.model

import java.time.LocalTime

/**
 * Breakfast stays in the enum only so old rows can be read and migrated. The visible day is
 * lunch, snacks, dinner: lunch around midday, dinner late, and anything in between in snacks.
 */
enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    SNACKS("Snacks"),
    DINNER("Dinner"),
    ;

    companion object {
        /** The only meals the UI offers, in the order they happen. */
        val visible: List<MealType> = listOf(LUNCH, SNACKS, DINNER)

        fun fromKey(key: String): MealType = entries.firstOrNull { it.name == key } ?: SNACKS

        /** Lunch 11:00–15:59, dinner from 21:00, everything else snacks. */
        fun forTime(time: LocalTime = LocalTime.now()): MealType = when (time.hour) {
            in 11..15 -> LUNCH
            in 16..20 -> SNACKS
            in 21..23, in 0..2 -> DINNER
            else -> SNACKS
        }
    }
}
