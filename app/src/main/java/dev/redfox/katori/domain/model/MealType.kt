package dev.redfox.katori.domain.model

import java.time.LocalTime

enum class MealType(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    SNACKS("Snacks"),
    DINNER("Dinner"),
    ;

    companion object {
        fun fromKey(key: String): MealType = entries.firstOrNull { it.name == key } ?: SNACKS

        fun forTime(time: LocalTime = LocalTime.now()): MealType = when {
            time.hour < 11 -> BREAKFAST
            time.hour < 16 -> LUNCH
            time.hour < 19 -> SNACKS
            else -> DINNER
        }
    }
}
