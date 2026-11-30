package dev.redfox.morsel.domain.model

/** The shelves in Morsel's food library. */
enum class FoodCategory(val label: String) {
    BENGALI("Bengali"),
    BENGALURU("Bengaluru"),
    DISHES("Indian dishes"),
    STREET("Street & chaat"),
    PUB("Restaurant & pub"),
    PACKAGED("Packaged"),
    INGREDIENTS("Ingredients"),
    BASICS("Basics"),
    CUSTOM("My foods"),
    ;

    companion object {
        fun fromKey(key: String): FoodCategory = entries.firstOrNull { it.name == key } ?: BASICS
    }
}
