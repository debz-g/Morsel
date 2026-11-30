package dev.redfox.morsel.presentation.search

import dev.redfox.morsel.domain.model.Food
import dev.redfox.morsel.domain.model.FoodCategory
import java.util.Locale

enum class SearchScope(val label: String) {
    ALL("All"),
    DISHES("Dishes"),
    PACKAGED("Packaged"),
    INGREDIENTS("Ingredients"),
    MY_FOODS("My foods"),
    ;

    fun accepts(food: Food): Boolean = when (this) {
        ALL -> !food.isCustom
        DISHES -> food.category in DISH_CATEGORIES
        PACKAGED -> food.category == FoodCategory.PACKAGED
        INGREDIENTS -> food.category == FoodCategory.INGREDIENTS
        MY_FOODS -> food.isCustom
    }
}

enum class SearchSectionKind(val title: String) {
    DISHES("Dishes"),
    PACKAGED("Packaged"),
    INGREDIENTS("Ingredients"),
    MY_FOODS("My foods"),
}

/** A single food or a group of same-family packaged variants. */
sealed interface SearchItem {
    val key: String
    val score: Int

    data class Single(
        val food: Food,
        override val score: Int,
    ) : SearchItem {
        override val key: String = "food:${food.id}"
    }

    data class Group(
        val id: String,
        val title: String,
        val brand: String?,
        val foods: List<Food>,
        override val score: Int,
    ) : SearchItem {
        override val key: String = "group:$id"
        val count: Int get() = foods.size
        val minKcal: Int get() = foods.minOf { it.kcal }
        val maxKcal: Int get() = foods.maxOf { it.kcal }
    }
}

data class SearchSection(
    val kind: SearchSectionKind,
    val items: List<SearchItem>,
) {
    val total: Int get() = items.size
}

data class SearchResults(
    val best: SearchItem? = null,
    val sections: List<SearchSection> = emptyList(),
    val totalMatches: Int = 0,
    val capped: Boolean = false,
) {
    val isEmpty: Boolean get() = totalMatches == 0
}

private val DISH_CATEGORIES = setOf(
    FoodCategory.BENGALI,
    FoodCategory.BENGALURU,
    FoodCategory.DISHES,
    FoodCategory.STREET,
    FoodCategory.PUB,
    FoodCategory.BASICS,
)

private val CURATED_CATEGORIES = DISH_CATEGORIES

/** Editorial boost for the dishes people search for by the plain generic name. */
private val FEATURED_NAMES = setOf(
    "masala dosa",
    "idli",
    "steamed rice",
    "masoor dal",
    "chicken biryani, bengaluru",
    "phuchka",
    "chicken wings",
    "paneer tikka",
    "curd",
    "cadbury 5 star",
    "maggi masala noodles",
    "parle-g biscuits",
    "filter coffee",
)

private val GROUP_STOPWORDS = setOf(
    "the", "and", "with", "of", "for", "pack", "packet", "bar", "bottle", "can", "tin", "jar",
    "pouch", "combo", "family", "value", "size", "piece", "pieces", "serving", "portion",
)

private val QUANTITY = Regex("^\\d+(?:\\.\\d+)?(?:g|kg|ml|l|mg)$")
private val WORD_SEPARATOR = Regex("[^\\p{L}\\p{N}]+")
private const val MAX_MATCHES = 200

/**
 * Search is a scored, offline index over the bundled library. It is intentionally not a SQL query:
 * 11.5k rows fit comfortably in memory, and keeping the ranker pure makes it testable.
 *
 * Ranking order: exact name, name prefix, name phrase, name tokens, brand, aliases. Curated dishes
 * get a small boost over imported rows; ingredients get a penalty so "rice" surfaces cooked rice
 * before raw rice. Packaged rows with the same brand and product family become one [SearchItem.Group].
 */
class FoodSearchIndex private constructor(
    private val entries: List<Entry>,
) {

    private class Entry(
        val food: Food,
        val name: String,
        val brand: String?,
        val nameTokens: Set<String>,
        val brandTokens: Set<String>,
        val termTokens: Set<String>,
    ) {
        val allTokens: Set<String> = nameTokens + brandTokens + termTokens
    }

    private data class Scored(val entry: Entry, val score: Int)

    fun search(query: String, scope: SearchScope): SearchResults {
        val normalized = expandQuery(normalize(query))
        if (normalized.isBlank()) return SearchResults()
        val queryTokens = normalized.split(' ').filter { it.isNotEmpty() }
        if (queryTokens.isEmpty()) return SearchResults()

        val scored = entries.asSequence()
            .filter { scope.accepts(it.food) }
            .mapNotNull { entry -> score(entry, normalized, queryTokens)?.let { Scored(entry, it) } }
            .sortedWith(
                compareByDescending<Scored> { it.score }
                    .thenBy { it.entry.name }
            )
            .toList()
        if (scored.isEmpty()) return SearchResults()

        val top = scored.take(MAX_MATCHES)
        val items = buildItems(top, scope)
        val sections = buildSections(items, scope)
        val best = if (scope == SearchScope.ALL) items.maxByOrNull { it.score } else null
        val sectionsWithoutBest = if (best == null) {
            sections
        } else {
            sections.mapNotNull { section ->
                val remaining = section.items.filterNot { it.key == best.key }
                if (remaining.isEmpty()) null else section.copy(items = remaining)
            }
        }
        return SearchResults(
            best = best,
            sections = sectionsWithoutBest,
            totalMatches = scored.size,
            capped = scored.size > MAX_MATCHES,
        )
    }

    private fun score(entry: Entry, query: String, queryTokens: List<String>): Int? {
        if (!queryTokens.all { it in entry.allTokens }) return null
        var score = 80
        when {
            entry.name == query -> score += 1_600
            entry.name.startsWith(query) -> score += 1_000
            entry.name.contains(query) -> score += 700
        }
        if (queryTokens.all { it in entry.nameTokens }) score += 400
        entry.brand?.let { brand ->
            if (brand == query) score += 600
            if (queryTokens.all { it in entry.brandTokens }) score += 280
        }
        if (queryTokens.all { it in entry.termTokens }) score += 120
        if (entry.nameTokens.any { nameToken -> queryTokens.any { nameToken.startsWith(it) } }) {
            score += 120
        }
        if (entry.food.isCustom) score += 30
        if (entry.food.category in CURATED_CATEGORIES) score += 300
        if (entry.name in FEATURED_NAMES) score += 180
        if (entry.food.category == FoodCategory.INGREDIENTS) score -= 320
        if (entry.food.source == "Open Food Facts") score -= 50
        score -= (entry.name.length - query.length).coerceAtLeast(0) / 12
        return score
    }

    private fun buildItems(scored: List<Scored>, scope: SearchScope): List<SearchItem> {
        val groupPackaged = scope == SearchScope.ALL || scope == SearchScope.PACKAGED
        val groups = linkedMapOf<String, MutableList<Scored>>()
        val singles = mutableListOf<SearchItem>()
        for (item in scored) {
            val key = if (groupPackaged && item.entry.food.category == FoodCategory.PACKAGED) {
                variantKey(item.entry)
            } else {
                null
            }
            if (key == null) {
                singles += SearchItem.Single(item.entry.food, item.score)
            } else {
                groups.getOrPut(key) { mutableListOf() } += item
            }
        }
        val items = singles.toMutableList()
        groups.forEach { (key, group) ->
            val sorted = group.sortedByDescending { it.score }
            if (sorted.size == 1) {
                items += SearchItem.Single(sorted.first().entry.food, sorted.first().score)
            } else {
                val representative = sorted.first().entry
                val core = coreTokens(representative)
                val brand = representative.brand?.let(::displayWords)
                items += SearchItem.Group(
                    id = key,
                    title = groupTitle(brand, core, representative.food.name),
                    brand = brand,
                    foods = sorted.map { it.entry.food }
                        .distinctBy { it.id }
                        .sortedWith(compareBy<Food> { it.kcal }.thenBy { it.name }),
                    score = sorted.first().score,
                )
            }
        }
        return items.sortedWith(
            compareByDescending<SearchItem> { it.score }
                .thenBy { item ->
                    when (item) {
                        is SearchItem.Single -> item.food.name
                        is SearchItem.Group -> item.title
                    }
                }
        )
    }

    private fun buildSections(items: List<SearchItem>, scope: SearchScope): List<SearchSection> {
        val buckets = linkedMapOf<SearchSectionKind, MutableList<SearchItem>>()
        items.forEach { item ->
            sectionFor(item, scope)?.let { kind ->
                buckets.getOrPut(kind) { mutableListOf() } += item
            }
        }
        return listOf(
            SearchSectionKind.DISHES,
            SearchSectionKind.PACKAGED,
            SearchSectionKind.INGREDIENTS,
            SearchSectionKind.MY_FOODS,
        ).mapNotNull { kind ->
            buckets[kind]?.takeIf { it.isNotEmpty() }?.let { SearchSection(kind, it) }
        }
    }

    private fun sectionFor(item: SearchItem, scope: SearchScope): SearchSectionKind? = when (scope) {
        SearchScope.DISHES -> SearchSectionKind.DISHES
        SearchScope.PACKAGED -> SearchSectionKind.PACKAGED
        SearchScope.INGREDIENTS -> SearchSectionKind.INGREDIENTS
        SearchScope.MY_FOODS -> SearchSectionKind.MY_FOODS
        SearchScope.ALL -> when (item) {
            is SearchItem.Group -> SearchSectionKind.PACKAGED
            is SearchItem.Single -> when (item.food.category) {
                FoodCategory.PACKAGED -> SearchSectionKind.PACKAGED
                FoodCategory.INGREDIENTS -> SearchSectionKind.INGREDIENTS
                FoodCategory.CUSTOM -> null
                else -> SearchSectionKind.DISHES
            }
        }
    }

    private fun variantKey(entry: Entry): String? {
        val brand = entry.brandTokens.joinToString(" ").ifEmpty { "unbranded" }
        val core = coreTokens(entry)
        if (core.isEmpty()) return null
        return "$brand|${core.joinToString(" ")}"
    }

    private fun coreTokens(entry: Entry): List<String> = entry.nameTokens
        .asSequence()
        .filterNot { it in entry.brandTokens || it in GROUP_STOPWORDS || QUANTITY.matches(it) }
        .take(2)
        .toList()

    private fun groupTitle(brand: String?, core: List<String>, fallback: String): String {
        val coreTitle = displayWords(core.joinToString(" "))
        return listOfNotNull(brand?.takeIf { it.isNotBlank() }, coreTitle.takeIf { it.isNotBlank() })
            .joinToString(" ")
            .ifBlank { fallback }
    }

    private fun displayWords(value: String): String = value
        .split(' ')
        .filter { it.isNotBlank() }
        .joinToString(" ") { word ->
            word.replaceFirstChar { first -> if (first.isLowerCase()) first.titlecase(Locale.ROOT) else first.toString() }
        }

    companion object {
        fun build(foods: List<Food>): FoodSearchIndex {
            val entries = foods.map { food ->
                val name = normalize(food.name)
                val brand = food.localName?.let(::normalize)?.takeIf { it.isNotBlank() }
                val nameTokens = tokenize(name).toSet()
                val brandTokens = brand?.let { tokenize(it).toSet() } ?: emptySet()
                Entry(
                    food = food,
                    name = name,
                    brand = brand,
                    nameTokens = nameTokens,
                    brandTokens = brandTokens,
                    termTokens = tokenize(food.searchTerms).toSet(),
                )
            }
            return FoodSearchIndex(entries)
        }

        private fun expandQuery(query: String): String = when (query.replace(" ", "")) {
            "5star" -> "5 star"
            "coke" -> "coca cola"
            "thumsup" -> "thums up"
            else -> query
        }

        private fun normalize(value: String): String =
            value.lowercase(Locale.ROOT)
                .replace("&", " and ")
                .replace("'", "")
                .replace("’", "")
                .replace(WORD_SEPARATOR, " ")
                .trim()

        private fun tokenize(value: String): List<String> =
            normalize(value).split(' ').filter { it.isNotEmpty() }
    }
}
