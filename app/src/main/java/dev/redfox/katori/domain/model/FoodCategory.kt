package dev.redfox.katori.domain.model

/** The shelves in Katori's food library. */
enum class FoodCategory(val label: String) {
    BENGALI("Bengali"),
    BENGALURU("Bengaluru"),
    STREET("Street & chaat"),
    PUB("Restaurant & pub"),
    PACKAGED("Packaged"),
    BASICS("Basics"),
    CUSTOM("My foods"),
    ;

    companion object {
        fun fromKey(key: String): FoodCategory = entries.firstOrNull { it.name == key } ?: BASICS
    }
}
