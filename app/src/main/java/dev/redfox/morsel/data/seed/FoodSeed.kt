package dev.redfox.morsel.data.seed

import dev.redfox.morsel.domain.model.FoodCategory
import java.util.Locale

/**
 * The shipped food library. Mixed dishes and restaurant plates are estimates, not laboratory
 * measurements; `source` and `isEstimate` travel with every row so the UI never hides that.
 *
 * Basic values use the Indian Food Composition Tables 2017 (NIN) for ingredients, adjusted to a
 * typical cooked portion. Packaged values use the label or Open Food Facts. Restaurant and pub
 * values are portion-based estimates because the same dish varies wildly by kitchen.
 */
data class SeedFood(
    val name: String,
    val localName: String?,
    val category: FoodCategory,
    val servingLabel: String,
    val kcal: Int,
    val source: String,
    val isEstimate: Boolean,
    val aliases: String = "",
    val barcode: String? = null,
) {
    val searchTerms: String
        get() = listOf(name, localName.orEmpty(), aliases, category.label)
            .joinToString(" ")
            .lowercase(Locale.ROOT)
}

object FoodSeed {

    val foods: List<SeedFood> = buildList {
        addAll(basics())
        addAll(bengali())
        addAll(bengaluru())
        addAll(street())
        addAll(pub())
        addAll(packaged())
    }

    private fun basic(
        name: String,
        local: String?,
        serving: String,
        kcal: Int,
        aliases: String = "",
    ) = SeedFood(
        name = name,
        localName = local,
        category = FoodCategory.BASICS,
        servingLabel = serving,
        kcal = kcal,
        source = "IFCT 2017, cooked portion",
        isEstimate = true,
        aliases = aliases,
    )

    private fun basics(): List<SeedFood> = listOf(
        basic("Steamed rice", "Bhaat / anna", "1 katori (150 g)", 195, "chawal rice boiled bhaat anna"),
        basic("Brown rice", "Brown rice", "1 katori (150 g)", 200, "chawal rice"),
        basic("Chapati", "Roti", "1 medium (40 g)", 120, "roti phulka chapathi"),
        basic("Paratha", "Paratha", "1 medium (60 g)", 250, "parantha"),
        basic("Moong dal", "Moong dal", "1 katori (150 g)", 160, "moong daal green gram"),
        basic("Masoor dal", "Masoor dal", "1 katori (150 g)", 170, "masoor daal red lentil"),
        basic("Toor dal", "Arhar dal", "1 katori (150 g)", 170, "toor daal arhar tuvar"),
        basic("Rajma", "Rajma", "1 katori (150 g)", 220, "kidney beans"),
        basic("Chole", "Chana masala", "1 katori (150 g)", 240, "chickpea chana chhole"),
        basic("Curd", "Dahi", "1 katori (150 g)", 110, "yoghurt yogurt dahi doi"),
        basic("Paneer", "Paneer", "100 g", 265, "cottage cheese"),
        basic("Boiled egg", "Dim", "1 large egg", 74, "anda egg"),
        basic("Omelette", "Dim er omelette", "2 eggs", 220, "omelet anda"),
        basic("Grilled chicken breast", "Chicken breast", "100 g cooked", 165, "chicken"),
        basic("Steamed rohu", "Rohu", "100 g cooked", 103, "fish machhli"),
        basic("Ghee", "Ghee", "1 tsp (5 g)", 45, "clarified butter"),
        basic("Mustard oil", "Sarson tel", "1 tsp (5 g)", 45, "oil tel"),
        basic("Sugar", "Chini", "1 tsp (4 g)", 16, "cheeni"),
        basic("Mixed vegetable sabzi", "Sabzi", "1 katori (150 g)", 140, "veg curry"),
        basic("Aloo sabzi", "Aloo ki sabzi", "1 katori (150 g)", 180, "potato curry"),
        basic("Roasted chana", "Bhuna chana", "30 g", 110, "chickpea snack"),
    )

    private fun home(
        name: String,
        local: String?,
        serving: String,
        kcal: Int,
        aliases: String = "",
    ) = SeedFood(
        name = name,
        localName = local,
        category = FoodCategory.BENGALI,
        servingLabel = serving,
        kcal = kcal,
        source = "Recipe estimate, IFCT ingredients",
        isEstimate = true,
        aliases = aliases,
    )

    private fun bengali(): List<SeedFood> = listOf(
        home("Aloo posto", "Aloo posto", "1 katori (150 g)", 220, "potato poppy seed"),
        home("Begun bhaja", "Begun bhaja", "2 pieces", 180, "brinjal eggplant fry"),
        home("Shorshe ilish", "Shorshe ilish", "1 piece with gravy", 300, "hilsa mustard fish"),
        home("Macher jhol", "Macher jhol", "1 bowl (200 g)", 250, "rohu fish curry"),
        home("Katla kalia", "Katla kalia", "1 piece with gravy", 300, "katla fish curry"),
        home("Chingri malai curry", "Chingri malai", "1 bowl (200 g)", 350, "prawn coconut curry"),
        home("Kosha mangsho", "Kosha mangsho", "1 bowl (200 g)", 450, "mutton kosha bengali"),
        home("Bengali chicken curry", "Murgir jhol", "1 bowl (200 g)", 300, "chicken curry"),
        home("Dim bhuna", "Dim bhuna", "2 eggs", 260, "egg curry"),
        home("Luchi", "Luchi", "2 pieces", 220, "poori puri maida"),
        home("Kochuri", "Kochuri", "2 pieces", 280, "koraishutir kachori"),
        home("Luchi with cholar dal", "Luchi-cholar dal", "2 luchi + 1 katori dal", 450, "breakfast bengali"),
        home("Cholar dal", "Cholar dal", "1 katori (150 g)", 220, "chana dal coconut"),
        home("Khichuri", "Khichuri", "1 bowl (250 g)", 350, "khichdi rice dal"),
        home("Panta bhat", "Panta bhat", "1 bowl (250 g)", 230, "fermented rice poita"),
        home("Phulkopir torkari", "Phulkopir torkari", "1 katori (150 g)", 150, "cauliflower curry"),
        home("Dhokar dalna", "Dhokar dalna", "2 pieces", 280, "lentil cake curry"),
        home("Aloo dum", "Aloo dum", "1 katori (150 g)", 240, "potato curry"),
        home("Ghugni", "Ghugni", "1 katori (150 g)", 220, "yellow peas curry"),
        home("Jhalmuri", "Jhalmuri", "1 packet (100 g)", 180, "puffed rice bhel"),
        home("Phuchka", "Phuchka", "6 pieces", 240, "pani puri golgappa"),
        home("Chicken kathi roll", "Chicken roll", "1 roll", 450, "kathi roll wrap"),
        home("Macher chop", "Macher chop", "1 piece", 160, "fish cutlet"),
        home("Mishti doi", "Mishti doi", "1 katori (150 g)", 250, "sweet yoghurt"),
        home("Rosogolla", "Rosogolla", "1 piece", 125, "rasgulla"),
        home("Sandesh", "Sandesh", "1 piece", 90, "bengali sweet"),
        home("Payesh", "Payesh", "1 katori (150 g)", 280, "rice kheer"),
        home("Bengali chicken biryani", "Murgir biryani", "1 plate", 600, "biryani"),
        home("Chai with sugar", "Cha", "1 cup (150 ml)", 90, "tea milk"),
        home("Cutting chai", "Cutting cha", "1 small cup (100 ml)", 60, "tea"),
        home("Sweet lassi", "Lassi", "1 glass (250 ml)", 200, "curd drink"),
        home("Aam panna", "Aam panna", "1 glass (250 ml)", 120, "raw mango drink"),
        home("Chire bhaja", "Chire bhaja", "1 bowl (50 g)", 180, "flattened rice"),
        home("Muri", "Muri", "1 bowl (30 g)", 70, "puffed rice"),
    )

    private fun city(
        name: String,
        local: String?,
        serving: String,
        kcal: Int,
        aliases: String = "",
    ) = SeedFood(
        name = name,
        localName = local,
        category = FoodCategory.BENGALURU,
        servingLabel = serving,
        kcal = kcal,
        source = "Bengaluru restaurant estimate",
        isEstimate = true,
        aliases = aliases,
    )

    private fun bengaluru(): List<SeedFood> = listOf(
        city("Masala dosa", "Masale dose", "1 dosa", 350, "dose dosai potato"),
        city("Plain dosa", "Dose", "1 dosa", 210, "dose dosai"),
        city("Set dosa", "Set dose", "2 pieces", 260, "dose"),
        city("Neer dosa", "Neer dose", "2 pieces", 180, "dose"),
        city("Idli", "Idli", "2 pieces", 140, "idly steamed"),
        city("Ghee podi idli", "Podi idli", "2 pieces", 260, "idly ghee"),
        city("Medu vada", "Vade", "2 pieces", 300, "vadai"),
        city("Rava idli", "Rava idli", "2 pieces", 220, "idly semolina"),
        city("Khara bath", "Khara bath", "1 bowl (200 g)", 280, "upma rava"),
        city("Kesari bath", "Kesari bath", "1 bowl (150 g)", 320, "sweet rava"),
        city("Chow chow bath", "Chow chow bath", "1 plate", 600, "khara kesari combo"),
        city("Bisi bele bath", "Bisi bele bath", "1 bowl (250 g)", 400, "rice lentils"),
        city("Puliyogare", "Puliyogare", "1 bowl (200 g)", 330, "tamarind rice"),
        city("Curd rice", "Mosaranna", "1 bowl (200 g)", 300, "yoghurt rice"),
        city("Lemon rice", "Chitranna", "1 bowl (200 g)", 330, "rice lemon"),
        city("Ghee rice", "Ghee rice", "1 bowl (200 g)", 380, "rice"),
        city("Mysore masala dosa", "Mysore masale dose", "1 dosa", 430, "dose red chutney"),
        city("Mangalore buns", "Mangalore buns", "2 pieces", 320, "banana puri"),
        city("Kori rotti with chicken curry", "Kori rotti", "1 plate", 650, "chicken"),
        city("Thatte idli", "Thatte idli", "1 piece", 140, "idly plate"),
        city("Filter coffee", "Kaapi", "1 cup (150 ml)", 100, "coffee"),
        city("Chicken biryani, Bengaluru", "Chicken biryani", "1 plate", 650, "biryani"),
        city("Mutton biryani", "Mutton biryani", "1 plate", 750, "biryani"),
        city("Veg biryani", "Veg biryani", "1 plate", 500, "biryani"),
        city("Donne biryani, chicken", "Donne biryani", "1 plate", 620, "biryani"),
        city("Ragi mudde", "Ragi mudde", "1 ball", 180, "millet"),
        city("Mysore pak", "Mysore pak", "1 piece", 160, "sweet ghee"),
        city("Dharwad peda", "Dharwad peda", "1 piece", 120, "sweet milk"),
        city("Obbattu", "Obbattu / holige", "1 piece", 260, "sweet poli"),
    )

    private fun street(
        name: String,
        local: String?,
        serving: String,
        kcal: Int,
        aliases: String = "",
    ) = SeedFood(
        name = name,
        localName = local,
        category = FoodCategory.STREET,
        servingLabel = serving,
        kcal = kcal,
        source = "Street-food estimate",
        isEstimate = true,
        aliases = aliases,
    )

    private fun street(): List<SeedFood> = listOf(
        street("Samosa", "Samosa", "1 piece", 160, "aloo samosa"),
        street("Onion pakora", "Peyaji", "4 pieces", 200, "bhaji fritters"),
        street("Bhel puri", "Bhel", "1 plate", 280, "chaat"),
        street("Sev puri", "Sev puri", "6 pieces", 300, "chaat"),
        street("Dahi puri", "Dahi puri", "6 pieces", 320, "chaat curd"),
        street("Aloo tikki", "Aloo tikki", "1 piece", 180, "potato patty"),
        street("Chole bhature", "Chole bhature", "1 plate", 650, "chana puri"),
        street("Pav bhaji", "Pav bhaji", "1 plate", 450, "bread bhaji"),
        street("Vada pav", "Vada pav", "1 piece", 300, "burger"),
        street("Misal pav", "Misal pav", "1 plate", 420, "sprouts curry"),
        street("Steamed momos", "Momo", "6 pieces", 240, "dumpling"),
        street("Fried momos", "Fried momo", "6 pieces", 360, "dumpling"),
        street("Veg chowmein", "Chowmein", "1 plate", 450, "noodles"),
        street("Chicken chowmein", "Chicken chowmein", "1 plate", 550, "noodles"),
        street("Egg roll", "Egg roll", "1 roll", 400, "wrap"),
        street("Paneer roll", "Paneer roll", "1 roll", 450, "wrap"),
        street("Chicken shawarma", "Shawarma", "1 roll", 500, "wrap"),
        street("Veg frankie", "Frankie", "1 roll", 420, "wrap"),
        street("Grilled sandwich", "Grilled sandwich", "1 sandwich", 350, "toast"),
        street("Masala corn", "Masala corn", "1 cup", 180, "corn"),
        street("Fruit chaat", "Fruit chaat", "1 bowl", 150, "fruit"),
        street("Street-style Maggi", "Maggi", "1 plate", 350, "noodles"),
        street("Bombay sandwich", "Bombay sandwich", "1 sandwich", 400, "chutney sandwich"),
    )

    private fun pub(
        name: String,
        serving: String,
        kcal: Int,
        aliases: String = "",
        source: String = "Restaurant & bar estimate",
    ) = SeedFood(
        name = name,
        localName = null,
        category = FoodCategory.PUB,
        servingLabel = serving,
        kcal = kcal,
        source = source,
        isEstimate = true,
        aliases = aliases,
    )

    private fun pub(): List<SeedFood> = listOf(
        pub("Chicken wings", "6 pieces", 480, "wings"),
        pub("Loaded fries", "1 basket", 650, "fries cheese"),
        pub("Nachos with cheese", "1 bowl", 700, "nachos"),
        pub("Paneer tikka", "6 pieces", 480, "paneer"),
        pub("Chicken tikka", "6 pieces", 420, "chicken"),
        pub("Tandoori chicken, half", "Half chicken", 500, "chicken"),
        pub("Gobi manchurian", "1 plate", 380, "cauliflower"),
        pub("Chilli chicken", "1 plate", 480, "chicken"),
        pub("Chicken lollipop", "6 pieces", 450, "chicken"),
        pub("Chilli paneer", "1 plate", 420, "paneer"),
        pub("Honey chilli potato", "1 plate", 450, "potato"),
        pub("Veg fried rice", "1 plate", 450, "rice"),
        pub("Chicken fried rice", "1 plate", 550, "rice"),
        pub("Hakka noodles, veg", "1 plate", 480, "noodles"),
        pub("Butter chicken", "1 bowl", 500, "chicken curry"),
        pub("Paneer butter masala", "1 bowl", 480, "paneer curry"),
        pub("Dal makhani", "1 bowl", 380, "dal"),
        pub("Butter naan", "1 piece", 320, "naan bread"),
        pub("Garlic naan", "1 piece", 350, "naan bread"),
        pub("Tandoori roti", "1 piece", 120, "roti bread"),
        pub("Margherita pizza", "1 slice", 250, "pizza"),
        pub("Farmhouse pizza", "1 slice", 300, "pizza"),
        pub("Cheeseburger", "1 burger", 550, "burger"),
        pub("Veg burger", "1 burger", 400, "burger"),
        pub("French fries", "1 medium", 340, "fries"),
        pub("Potato wedges", "1 bowl", 300, "potato"),
        pub("Hummus with pita", "1 plate", 400, "hummus"),
        pub("Falafel", "4 pieces", 300, "chickpea"),
        pub("Shawarma plate", "1 plate", 600, "shawarma"),
        pub("Fish and chips", "1 plate", 700, "fish"),
        pub("Pasta Alfredo", "1 bowl", 650, "pasta"),
        pub("Chicken steak", "1 plate", 550, "steak"),
        pub("Chocolate brownie", "1 piece", 350, "dessert"),
        pub("Cheesecake", "1 slice", 400, "dessert"),
        pub("Draught beer", "330 ml", 150, "beer", "Bar estimate, 4.5% ABV"),
        pub("Craft IPA", "330 ml", 200, "beer", "Bar estimate, 6% ABV"),
        pub("Lager bottle", "650 ml", 280, "beer", "Bar estimate, 4.5% ABV"),
        pub("Whiskey", "30 ml", 70, "whisky peg", "Calculated from 40% ABV"),
        pub("Rum", "30 ml", 70, "peg", "Calculated from 40% ABV"),
        pub("Vodka", "30 ml", 70, "shot", "Calculated from 40% ABV"),
        pub("Gin", "30 ml", 70, "shot", "Calculated from 40% ABV"),
        pub("Whiskey and coke", "1 glass", 180, "cocktail"),
        pub("Rum and coke", "1 glass", 180, "cocktail"),
        pub("Gin and tonic", "1 glass", 160, "cocktail"),
        pub("Mojito", "1 glass", 200, "cocktail"),
        pub("Long Island iced tea", "1 glass", 350, "cocktail"),
        pub("Red wine", "150 ml", 125, "wine", "Calculated from 13% ABV"),
        pub("White wine", "150 ml", 120, "wine", "Calculated from 12% ABV"),
        pub("House cocktail", "1 glass", 220, "cocktail"),
    )

    private fun packaged(
        name: String,
        local: String?,
        serving: String,
        kcal: Int,
        barcode: String? = null,
        aliases: String = "",
    ) = SeedFood(
        name = name,
        localName = local,
        category = FoodCategory.PACKAGED,
        servingLabel = serving,
        kcal = kcal,
        source = "Packaged label",
        isEstimate = false,
        aliases = aliases,
        barcode = barcode,
    )

    private fun packaged(): List<SeedFood> = listOf(
        packaged("Parle-G biscuits", "Parle", "3 biscuits (15 g)", 67, "8901719134845", "biscuit glucose"),
        packaged("Britannia Good Day cashew", "Britannia", "2 cookies (15 g)", 77, "8901063093522", "biscuit cookies"),
        packaged("Amul butter", "Amul", "1 tsp (10 g)", 72, "8901262010016", "makhan"),
        packaged("Coca-Cola", "Coke", "1 can (330 ml)", 145, "5449000000996", "cold drink soda"),
        packaged("Maggi Masala noodles", "Maggi", "1 pack (70 g)", 269, null, "instant noodles"),
        packaged("Lay's India's Magic Masala", "Lay's", "1 small pack (26 g)", 140, null, "chips crisps"),
        packaged("Kurkure Masala Munch", "Kurkure", "1 pack (30 g)", 164, null, "snack"),
        packaged("Amul Taaza toned milk", "Amul Taaza", "1 glass (200 ml)", 116, null, "milk doodh"),
        packaged("Cadbury 5 Star", "Cadbury", "1 bar (40 g)", 178, null, "5star five star chocolate toffee"),
        packaged("Cadbury 5 Star 3D", "Cadbury", "1 bar (40 g)", 203, null, "5star five star chocolate"),
        packaged("Mineral water", "Water", "500 ml", 0, null, "paani"),
    )
}
