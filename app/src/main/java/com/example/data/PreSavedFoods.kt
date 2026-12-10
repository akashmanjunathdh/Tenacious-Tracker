package com.example.data

import androidx.compose.runtime.Immutable

enum class FoodCategory(val label: String) {
    ALL("All"),
    PROTEIN("Protein"),
    DAIRY_EGGS("Dairy & Eggs"),
    CARBS("Carbs & Grains"),
    LEGUMES("Dal & Legumes"),
    SUPPLEMENTS("Supplements"),
    FRUITS_VEG("Fruits & Veg"),
    NUTS_FATS("Nuts & Fats")
}

@Immutable
data class MealSlot(
    val id: String,
    val name: String
) {
    val shortLabel: String
        get() = name.substringBefore(" /").trim().ifEmpty { name }
}

object MealDefaults {
    const val BREAKFAST_ID = "BREAKFAST"
    const val LUNCH_ID = "LUNCH"
    const val SNACK_ID = "SNACK"
    const val DINNER_ID = "DINNER"

    val defaultSlots: List<MealSlot> = listOf(
        MealSlot(id = BREAKFAST_ID, name = "Breakfast"),
        MealSlot(id = LUNCH_ID, name = "Lunch"),
        MealSlot(id = SNACK_ID, name = "Snack / Workout"),
        MealSlot(id = DINNER_ID, name = "Dinner")
    )

    private val defaultNamesById: Map<String, String> = defaultSlots.associate { it.id to it.name }

    fun resolveLabel(
        mealId: String,
        activeMeals: List<MealSlot>,
        knownNames: Map<String, String> = emptyMap()
    ): String {
        activeMeals.firstOrNull { it.id == mealId }?.let { return it.name }
        knownNames[mealId]?.let { return it }
        defaultNamesById[mealId]?.let { return it }
        return mealId.replace('_', ' ')
            .lowercase()
            .replaceFirstChar { it.uppercase() }
    }

    fun resolveShortLabel(
        mealId: String,
        activeMeals: List<MealSlot>,
        knownNames: Map<String, String> = emptyMap()
    ): String {
        return resolveLabel(mealId, activeMeals, knownNames)
            .substringBefore(" /")
            .trim()
    }
}

@Immutable
data class CalculatedMacros(
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val calories: Float
)

@Immutable
data class FoodCatalogItem(
    val id: String,
    val name: String,
    val aliases: String,
    val category: FoodCategory,
    val unitLabel: String,
    val baseAmount: Float,
    val defaultQuantity: Float,
    val quickSteps: List<Float>,
    val proteinPerBase: Float,
    val carbsPerBase: Float,
    val fatPerBase: Float,
    val caloriesPerBase: Float
) {
    fun calculateMacros(quantity: Float): CalculatedMacros {
        val safeQty = quantity.coerceAtLeast(0f)
        val factor = if (baseAmount > 0f) safeQty / baseAmount else 0f
        return CalculatedMacros(
            protein = proteinPerBase * factor,
            carbs = carbsPerBase * factor,
            fat = fatPerBase * factor,
            calories = caloriesPerBase * factor
        )
    }

    fun formatBaseLabel(): String {
        val baseStr = if (baseAmount == baseAmount.toInt().toFloat()) {
            baseAmount.toInt().toString()
        } else {
            baseAmount.toString()
        }
        return "$baseStr $unitLabel"
    }
}

/**
 * 100% Offline Pre-Saved Basic Food Catalog (107 everyday gym & Indian/global staple foods).
 * Values are based on standard USDA / NIN nutritional composition per base serving.
 */
object PreSavedFoods {

    val items: List<FoodCatalogItem> = listOf(
        // ==================== PROTEIN & MEATS (18) ====================
        FoodCatalogItem(
            id = "soya_chunks_dry",
            name = "Soya Chunks (Dry)",
            aliases = "siya soya soy nuggets meal maker nutrela",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 50f,
            quickSteps = listOf(30f, 50f, 75f, 100f),
            proteinPerBase = 52.0f,
            carbsPerBase = 33.0f,
            fatPerBase = 0.5f,
            caloriesPerBase = 345f
        ),
        FoodCatalogItem(
            id = "soya_chunks_boiled",
            name = "Soya Chunks (Boiled)",
            aliases = "siya soya soy nuggets cooked meal maker",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 17.0f,
            carbsPerBase = 10.5f,
            fatPerBase = 0.2f,
            caloriesPerBase = 112f
        ),
        FoodCatalogItem(
            id = "soya_granules_dry",
            name = "Soya Granules (Dry)",
            aliases = "siya soy keema nutrela granules",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 50f,
            quickSteps = listOf(30f, 50f, 75f, 100f),
            proteinPerBase = 52.0f,
            carbsPerBase = 33.0f,
            fatPerBase = 0.5f,
            caloriesPerBase = 345f
        ),
        FoodCatalogItem(
            id = "tofu_firm",
            name = "Tofu (Firm)",
            aliases = "soya paneer siya bean curd",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 12.0f,
            carbsPerBase = 2.0f,
            fatPerBase = 6.0f,
            caloriesPerBase = 110f
        ),
        FoodCatalogItem(
            id = "chicken_breast_cooked",
            name = "Chicken Breast (Cooked)",
            aliases = "grilled boiled chicken murga lean protein",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 31.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 3.6f,
            caloriesPerBase = 165f
        ),
        FoodCatalogItem(
            id = "chicken_breast_raw",
            name = "Chicken Breast (Raw)",
            aliases = "uncooked chicken breast",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 23.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 1.2f,
            caloriesPerBase = 110f
        ),
        FoodCatalogItem(
            id = "chicken_thigh_cooked",
            name = "Chicken Thigh (Cooked)",
            aliases = "chicken leg drumstick skinless",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 25.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 8.2f,
            caloriesPerBase = 179f
        ),
        FoodCatalogItem(
            id = "chicken_curry",
            name = "Chicken Curry (Home Style)",
            aliases = "indian chicken gravy",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 18.0f,
            carbsPerBase = 4.5f,
            fatPerBase = 9.5f,
            caloriesPerBase = 178f
        ),
        FoodCatalogItem(
            id = "chicken_tandoori",
            name = "Tandoori / Tikka Chicken",
            aliases = "roasted chicken kebab",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 26.0f,
            carbsPerBase = 3.0f,
            fatPerBase = 5.5f,
            caloriesPerBase = 168f
        ),
        FoodCatalogItem(
            id = "fish_rohu_tilapia",
            name = "Fish Fillet (Rohu / Tilapia)",
            aliases = "machli white fish grilled fish",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 21.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 3.2f,
            caloriesPerBase = 114f
        ),
        FoodCatalogItem(
            id = "salmon_cooked",
            name = "Salmon Fillet (Cooked)",
            aliases = "omega fish grilled salmon",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 25.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 13.0f,
            caloriesPerBase = 208f
        ),
        FoodCatalogItem(
            id = "tuna_water",
            name = "Tuna (In Water)",
            aliases = "canned tuna fish lean",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 26.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 1.0f,
            caloriesPerBase = 116f
        ),
        FoodCatalogItem(
            id = "prawns_cooked",
            name = "Prawns / Shrimp (Cooked)",
            aliases = "jhinga seafood",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 24.0f,
            carbsPerBase = 0.2f,
            fatPerBase = 0.3f,
            caloriesPerBase = 99f
        ),
        FoodCatalogItem(
            id = "lean_mutton",
            name = "Lean Mutton / Goat (Cooked)",
            aliases = "lamb red meat gosht",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 27.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 5.0f,
            caloriesPerBase = 155f
        ),
        FoodCatalogItem(
            id = "lean_beef",
            name = "Lean Beef / Steak (Cooked)",
            aliases = "red meat sirloin mince",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 28.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 8.0f,
            caloriesPerBase = 185f
        ),
        FoodCatalogItem(
            id = "turkey_breast",
            name = "Turkey Breast (Cooked)",
            aliases = "lean poultry",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 29.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 1.5f,
            caloriesPerBase = 135f
        ),
        FoodCatalogItem(
            id = "tempeh",
            name = "Tempeh",
            aliases = "fermented soy siya vegan protein",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 19.0f,
            carbsPerBase = 9.0f,
            fatPerBase = 11.0f,
            caloriesPerBase = 193f
        ),
        FoodCatalogItem(
            id = "edamame",
            name = "Edamame (Boiled)",
            aliases = "soybeans green soy siya",
            category = FoodCategory.PROTEIN,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 11.0f,
            carbsPerBase = 9.0f,
            fatPerBase = 5.0f,
            caloriesPerBase = 122f
        ),

        // ==================== DAIRY & EGGS (16) ====================
        FoodCatalogItem(
            id = "whole_egg",
            name = "Whole Boiled Egg",
            aliases = "egg eggs anda boiled egg",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "egg",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f, 4f, 6f),
            proteinPerBase = 6.3f,
            carbsPerBase = 0.6f,
            fatPerBase = 5.3f,
            caloriesPerBase = 78f
        ),
        FoodCatalogItem(
            id = "egg_white",
            name = "Egg White",
            aliases = "egg whites anda safedi lean egg",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "white",
            baseAmount = 1f,
            defaultQuantity = 4f,
            quickSteps = listOf(2f, 4f, 6f, 8f),
            proteinPerBase = 3.6f,
            carbsPerBase = 0.2f,
            fatPerBase = 0.1f,
            caloriesPerBase = 17f
        ),
        FoodCatalogItem(
            id = "egg_omelette",
            name = "Egg Omelette (2 Eggs)",
            aliases = "omelet anda fried egg",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "omelette",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 1.5f, 2f),
            proteinPerBase = 12.5f,
            carbsPerBase = 1.5f,
            fatPerBase = 12.5f,
            caloriesPerBase = 170f
        ),
        FoodCatalogItem(
            id = "egg_bhurji",
            name = "Scrambled Eggs / Egg Bhurji",
            aliases = "anda bhurji scrambled egg",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 11.0f,
            carbsPerBase = 2.0f,
            fatPerBase = 11.0f,
            caloriesPerBase = 152f
        ),
        FoodCatalogItem(
            id = "whole_milk",
            name = "Whole Milk (Full Cream)",
            aliases = "milk doodh cow milk buffalo milk",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "ml",
            baseAmount = 100f,
            defaultQuantity = 250f,
            quickSteps = listOf(150f, 250f, 300f, 500f),
            proteinPerBase = 3.2f,
            carbsPerBase = 4.8f,
            fatPerBase = 3.5f,
            caloriesPerBase = 64f
        ),
        FoodCatalogItem(
            id = "toned_milk",
            name = "Toned Milk (Low Fat)",
            aliases = "milk doodh low fat milk",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "ml",
            baseAmount = 100f,
            defaultQuantity = 250f,
            quickSteps = listOf(150f, 250f, 300f, 500f),
            proteinPerBase = 3.1f,
            carbsPerBase = 4.9f,
            fatPerBase = 1.5f,
            caloriesPerBase = 46f
        ),
        FoodCatalogItem(
            id = "skim_milk",
            name = "Skim Milk (Fat Free)",
            aliases = "milk doodh fat free double toned",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "ml",
            baseAmount = 100f,
            defaultQuantity = 250f,
            quickSteps = listOf(150f, 250f, 300f, 500f),
            proteinPerBase = 3.4f,
            carbsPerBase = 5.0f,
            fatPerBase = 0.1f,
            caloriesPerBase = 35f
        ),
        FoodCatalogItem(
            id = "soy_milk",
            name = "Soy Milk (Unsweetened)",
            aliases = "siya milk soya milk vegan milk",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "ml",
            baseAmount = 100f,
            defaultQuantity = 250f,
            quickSteps = listOf(150f, 250f, 300f, 500f),
            proteinPerBase = 3.3f,
            carbsPerBase = 1.8f,
            fatPerBase = 1.8f,
            caloriesPerBase = 36f
        ),
        FoodCatalogItem(
            id = "almond_milk",
            name = "Almond Milk (Unsweetened)",
            aliases = "badam milk nut milk",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "ml",
            baseAmount = 100f,
            defaultQuantity = 250f,
            quickSteps = listOf(150f, 250f, 300f, 500f),
            proteinPerBase = 0.6f,
            carbsPerBase = 0.6f,
            fatPerBase = 1.2f,
            caloriesPerBase = 15f
        ),
        FoodCatalogItem(
            id = "paneer_regular",
            name = "Paneer (Regular)",
            aliases = "cottage cheese malai paneer",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 18.0f,
            carbsPerBase = 3.5f,
            fatPerBase = 20.0f,
            caloriesPerBase = 265f
        ),
        FoodCatalogItem(
            id = "paneer_low_fat",
            name = "Low-Fat Paneer",
            aliases = "high protein cottage cheese lean paneer",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 21.0f,
            carbsPerBase = 4.0f,
            fatPerBase = 7.0f,
            caloriesPerBase = 165f
        ),
        FoodCatalogItem(
            id = "curd_dahi",
            name = "Curd / Dahi (Plain)",
            aliases = "yogurt dahi homemade curd",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 3.5f,
            carbsPerBase = 4.7f,
            fatPerBase = 3.3f,
            caloriesPerBase = 62f
        ),
        FoodCatalogItem(
            id = "greek_yogurt",
            name = "Greek Yogurt (Plain)",
            aliases = "hung curd high protein yogurt",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 10.0f,
            carbsPerBase = 4.0f,
            fatPerBase = 1.5f,
            caloriesPerBase = 70f
        ),
        FoodCatalogItem(
            id = "buttermilk_chaas",
            name = "Buttermilk / Chaas",
            aliases = "lassi mattha salted buttermilk",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "ml",
            baseAmount = 100f,
            defaultQuantity = 250f,
            quickSteps = listOf(150f, 250f, 350f, 500f),
            proteinPerBase = 1.1f,
            carbsPerBase = 2.0f,
            fatPerBase = 0.5f,
            caloriesPerBase = 17f
        ),
        FoodCatalogItem(
            id = "cheese_slice",
            name = "Cheese Slice / Cube",
            aliases = "cheddar processed cheese amul",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "slice",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 4.5f,
            carbsPerBase = 0.5f,
            fatPerBase = 6.5f,
            caloriesPerBase = 78f
        ),
        FoodCatalogItem(
            id = "mozzarella_cheese",
            name = "Mozzarella Cheese",
            aliases = "shredded pizza cheese",
            category = FoodCategory.DAIRY_EGGS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 30f,
            quickSteps = listOf(20f, 30f, 50f, 100f),
            proteinPerBase = 22.0f,
            carbsPerBase = 2.2f,
            fatPerBase = 22.0f,
            caloriesPerBase = 295f
        ),

        // ==================== CARBS & GRAINS (22) ====================
        FoodCatalogItem(
            id = "white_rice_cooked",
            name = "White Rice (Cooked)",
            aliases = "rice chawal steamed rice bhat",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 300f),
            proteinPerBase = 2.7f,
            carbsPerBase = 28.0f,
            fatPerBase = 0.3f,
            caloriesPerBase = 130f
        ),
        FoodCatalogItem(
            id = "white_rice_raw",
            name = "White Rice (Raw / Dry)",
            aliases = "uncooked rice chawal",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 75f,
            quickSteps = listOf(50f, 75f, 100f, 150f),
            proteinPerBase = 7.1f,
            carbsPerBase = 79.0f,
            fatPerBase = 0.7f,
            caloriesPerBase = 360f
        ),
        FoodCatalogItem(
            id = "brown_rice_cooked",
            name = "Brown Rice (Cooked)",
            aliases = "whole grain rice chawal",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 300f),
            proteinPerBase = 2.6f,
            carbsPerBase = 23.0f,
            fatPerBase = 0.9f,
            caloriesPerBase = 112f
        ),
        FoodCatalogItem(
            id = "basmati_rice_cooked",
            name = "Basmati Rice (Cooked)",
            aliases = "long grain rice jeera rice chawal",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 300f),
            proteinPerBase = 3.0f,
            carbsPerBase = 25.0f,
            fatPerBase = 0.4f,
            caloriesPerBase = 121f
        ),
        FoodCatalogItem(
            id = "roti_chapati",
            name = "Whole Wheat Roti / Chapati",
            aliases = "phulka chapati atta roti",
            category = FoodCategory.CARBS,
            unitLabel = "roti",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f, 4f),
            proteinPerBase = 3.5f,
            carbsPerBase = 18.0f,
            fatPerBase = 1.0f,
            caloriesPerBase = 95f
        ),
        FoodCatalogItem(
            id = "plain_paratha",
            name = "Plain Paratha",
            aliases = "wheat paratha tawa paratha",
            category = FoodCategory.CARBS,
            unitLabel = "paratha",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 4.5f,
            carbsPerBase = 26.0f,
            fatPerBase = 6.5f,
            caloriesPerBase = 180f
        ),
        FoodCatalogItem(
            id = "aloo_paratha",
            name = "Aloo Paratha",
            aliases = "stuffed potato paratha",
            category = FoodCategory.CARBS,
            unitLabel = "paratha",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 5.5f,
            carbsPerBase = 38.0f,
            fatPerBase = 9.0f,
            caloriesPerBase = 255f
        ),
        FoodCatalogItem(
            id = "rolled_oats_dry",
            name = "Rolled Oats (Dry)",
            aliases = "oatmeal quaker oats porridge",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 60f,
            quickSteps = listOf(40f, 60f, 80f, 100f),
            proteinPerBase = 13.5f,
            carbsPerBase = 66.0f,
            fatPerBase = 7.0f,
            caloriesPerBase = 380f
        ),
        FoodCatalogItem(
            id = "masala_oats_dry",
            name = "Masala Oats (Dry)",
            aliases = "saffola oats savory oats",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 40f,
            quickSteps = listOf(30f, 40f, 60f, 80f),
            proteinPerBase = 10.5f,
            carbsPerBase = 65.0f,
            fatPerBase = 6.5f,
            caloriesPerBase = 360f
        ),
        FoodCatalogItem(
            id = "quinoa_cooked",
            name = "Quinoa (Cooked)",
            aliases = "super grain quinoa",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 4.4f,
            carbsPerBase = 21.0f,
            fatPerBase = 1.9f,
            caloriesPerBase = 120f
        ),
        FoodCatalogItem(
            id = "whole_wheat_bread",
            name = "Whole Wheat / Brown Bread",
            aliases = "brown bread atta toast slice",
            category = FoodCategory.CARBS,
            unitLabel = "slice",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f, 4f),
            proteinPerBase = 3.6f,
            carbsPerBase = 13.5f,
            fatPerBase = 1.1f,
            caloriesPerBase = 78f
        ),
        FoodCatalogItem(
            id = "white_bread",
            name = "White Bread",
            aliases = "sandwich bread toast slice",
            category = FoodCategory.CARBS,
            unitLabel = "slice",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f, 4f),
            proteinPerBase = 2.5f,
            carbsPerBase = 14.0f,
            fatPerBase = 0.9f,
            caloriesPerBase = 75f
        ),
        FoodCatalogItem(
            id = "poha_cooked",
            name = "Poha (Cooked)",
            aliases = "kanda poha flattened rice",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 2.5f,
            carbsPerBase = 24.0f,
            fatPerBase = 2.5f,
            caloriesPerBase = 130f
        ),
        FoodCatalogItem(
            id = "upma_cooked",
            name = "Upma (Cooked)",
            aliases = "rava suji semolina upma",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 3.5f,
            carbsPerBase = 22.0f,
            fatPerBase = 4.0f,
            caloriesPerBase = 138f
        ),
        FoodCatalogItem(
            id = "idli",
            name = "Steamed Idli",
            aliases = "south indian rice cake idly",
            category = FoodCategory.CARBS,
            unitLabel = "idli",
            baseAmount = 1f,
            defaultQuantity = 3f,
            quickSteps = listOf(2f, 3f, 4f, 5f),
            proteinPerBase = 2.0f,
            carbsPerBase = 12.0f,
            fatPerBase = 0.3f,
            caloriesPerBase = 58f
        ),
        FoodCatalogItem(
            id = "plain_dosa",
            name = "Plain Dosa",
            aliases = "south indian dosa crepe",
            category = FoodCategory.CARBS,
            unitLabel = "dosa",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 3.8f,
            carbsPerBase = 28.0f,
            fatPerBase = 3.5f,
            caloriesPerBase = 158f
        ),
        FoodCatalogItem(
            id = "boiled_potato",
            name = "Potato (Boiled)",
            aliases = "aloo boiled potato",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 2.0f,
            carbsPerBase = 20.0f,
            fatPerBase = 0.1f,
            caloriesPerBase = 87f
        ),
        FoodCatalogItem(
            id = "sweet_potato",
            name = "Sweet Potato (Boiled / Roasted)",
            aliases = "shakarkandi complex carbs",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 1.6f,
            carbsPerBase = 20.0f,
            fatPerBase = 0.1f,
            caloriesPerBase = 86f
        ),
        FoodCatalogItem(
            id = "pasta_cooked",
            name = "Pasta (Cooked)",
            aliases = "penne spaghetti macaroni wheat pasta",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 5.2f,
            carbsPerBase = 28.0f,
            fatPerBase = 0.9f,
            caloriesPerBase = 142f
        ),
        FoodCatalogItem(
            id = "dalia_cooked",
            name = "Dalia / Broken Wheat (Cooked)",
            aliases = "lapsi cracked wheat porridge",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 3.2f,
            carbsPerBase = 18.0f,
            fatPerBase = 0.6f,
            caloriesPerBase = 90f
        ),
        FoodCatalogItem(
            id = "cornflakes",
            name = "Cornflakes (Plain)",
            aliases = "cereal kelloggs breakfast",
            category = FoodCategory.CARBS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 40f,
            quickSteps = listOf(30f, 40f, 60f, 80f),
            proteinPerBase = 7.5f,
            carbsPerBase = 84.0f,
            fatPerBase = 0.8f,
            caloriesPerBase = 372f
        ),
        FoodCatalogItem(
            id = "rice_cake",
            name = "Puffed Rice Cake",
            aliases = "pre workout rice cake crisp",
            category = FoodCategory.CARBS,
            unitLabel = "cake",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f, 4f),
            proteinPerBase = 0.7f,
            carbsPerBase = 7.3f,
            fatPerBase = 0.3f,
            caloriesPerBase = 35f
        ),

        // ==================== DAL & LEGUMES (13) ====================
        FoodCatalogItem(
            id = "moong_dal_cooked",
            name = "Moong Dal (Cooked)",
            aliases = "yellow dal green gram lentils",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 7.0f,
            carbsPerBase = 19.0f,
            fatPerBase = 0.4f,
            caloriesPerBase = 105f
        ),
        FoodCatalogItem(
            id = "toor_dal_cooked",
            name = "Toor / Arhar Dal (Cooked)",
            aliases = "sambar dal pigeon pea dal",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 6.8f,
            carbsPerBase = 20.0f,
            fatPerBase = 0.8f,
            caloriesPerBase = 114f
        ),
        FoodCatalogItem(
            id = "masoor_dal_cooked",
            name = "Masoor Dal (Cooked)",
            aliases = "red lentils dal",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 7.5f,
            carbsPerBase = 18.0f,
            fatPerBase = 0.4f,
            caloriesPerBase = 108f
        ),
        FoodCatalogItem(
            id = "chana_dal_cooked",
            name = "Chana Dal (Cooked)",
            aliases = "bengal gram split chickpeas",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 7.8f,
            carbsPerBase = 21.0f,
            fatPerBase = 1.5f,
            caloriesPerBase = 128f
        ),
        FoodCatalogItem(
            id = "rajma_cooked",
            name = "Rajma / Kidney Beans (Cooked)",
            aliases = "red kidney beans rajma chawal",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 8.7f,
            carbsPerBase = 22.8f,
            fatPerBase = 0.5f,
            caloriesPerBase = 127f
        ),
        FoodCatalogItem(
            id = "chickpeas_cooked",
            name = "Kabuli Chana / Chickpeas (Cooked)",
            aliases = "chole white chana garbanzo",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 8.9f,
            carbsPerBase = 27.0f,
            fatPerBase = 2.6f,
            caloriesPerBase = 164f
        ),
        FoodCatalogItem(
            id = "kala_chana_boiled",
            name = "Kala Chana (Boiled)",
            aliases = "black chickpeas desi chana",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 9.0f,
            carbsPerBase = 24.0f,
            fatPerBase = 2.2f,
            caloriesPerBase = 152f
        ),
        FoodCatalogItem(
            id = "sprouted_moong",
            name = "Sprouted Moong",
            aliases = "sprouts green gram chaat",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 7.2f,
            carbsPerBase = 14.0f,
            fatPerBase = 0.5f,
            caloriesPerBase = 88f
        ),
        FoodCatalogItem(
            id = "roasted_chana",
            name = "Roasted Chana / Bhuna Chana",
            aliases = "bhuna chana crunchy snack gram",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 50f,
            quickSteps = listOf(30f, 50f, 75f, 100f),
            proteinPerBase = 19.0f,
            carbsPerBase = 58.0f,
            fatPerBase = 5.5f,
            caloriesPerBase = 360f
        ),
        FoodCatalogItem(
            id = "besan_flour",
            name = "Besan / Chickpea Flour (Raw)",
            aliases = "gram flour kadhi chilla",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 50f,
            quickSteps = listOf(30f, 50f, 75f, 100f),
            proteinPerBase = 22.0f,
            carbsPerBase = 58.0f,
            fatPerBase = 6.5f,
            caloriesPerBase = 387f
        ),
        FoodCatalogItem(
            id = "besan_chilla",
            name = "Besan Chilla",
            aliases = "gram flour pancake savoury",
            category = FoodCategory.LEGUMES,
            unitLabel = "chilla",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 6.5f,
            carbsPerBase = 17.0f,
            fatPerBase = 3.5f,
            caloriesPerBase = 126f
        ),
        FoodCatalogItem(
            id = "moong_dal_chilla",
            name = "Moong Dal Chilla",
            aliases = "pesarattu high protein dosa chilla",
            category = FoodCategory.LEGUMES,
            unitLabel = "chilla",
            baseAmount = 1f,
            defaultQuantity = 2f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 7.2f,
            carbsPerBase = 15.0f,
            fatPerBase = 2.8f,
            caloriesPerBase = 115f
        ),
        FoodCatalogItem(
            id = "sattu_powder",
            name = "Sattu (Roasted Gram Flour)",
            aliases = "chana sattu protein drink desi",
            category = FoodCategory.LEGUMES,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 40f,
            quickSteps = listOf(30f, 40f, 60f, 80f),
            proteinPerBase = 21.0f,
            carbsPerBase = 60.0f,
            fatPerBase = 5.0f,
            caloriesPerBase = 370f
        ),

        // ==================== SUPPLEMENTS & GYM SNACKS (12) ====================
        FoodCatalogItem(
            id = "whey_concentrate",
            name = "Whey Protein Concentrate",
            aliases = "whey scoop protein powder shake gym",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "scoop",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 1.5f, 2f),
            proteinPerBase = 24.0f,
            carbsPerBase = 3.0f,
            fatPerBase = 1.8f,
            caloriesPerBase = 124f
        ),
        FoodCatalogItem(
            id = "whey_isolate",
            name = "Whey Protein Isolate",
            aliases = "whey scoop iso zero carb protein",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "scoop",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 1.5f, 2f),
            proteinPerBase = 27.0f,
            carbsPerBase = 1.0f,
            fatPerBase = 0.5f,
            caloriesPerBase = 117f
        ),
        FoodCatalogItem(
            id = "casein_protein",
            name = "Casein Protein",
            aliases = "slow digesting night protein scoop",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "scoop",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 1.5f, 2f),
            proteinPerBase = 24.0f,
            carbsPerBase = 3.5f,
            fatPerBase = 1.0f,
            caloriesPerBase = 120f
        ),
        FoodCatalogItem(
            id = "plant_protein",
            name = "Plant / Pea Protein",
            aliases = "vegan protein scoop brown rice pea",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "scoop",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 1.5f, 2f),
            proteinPerBase = 22.0f,
            carbsPerBase = 4.0f,
            fatPerBase = 2.0f,
            caloriesPerBase = 122f
        ),
        FoodCatalogItem(
            id = "mass_gainer",
            name = "Mass Gainer",
            aliases = "bulking shake weight gainer scoop",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "scoop",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 1.5f, 2f),
            proteinPerBase = 15.0f,
            carbsPerBase = 75.0f,
            fatPerBase = 3.0f,
            caloriesPerBase = 387f
        ),
        FoodCatalogItem(
            id = "protein_bar",
            name = "Protein Bar",
            aliases = "gym snack energy bar",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "bar",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 2f),
            proteinPerBase = 20.0f,
            carbsPerBase = 22.0f,
            fatPerBase = 7.0f,
            caloriesPerBase = 225f
        ),
        FoodCatalogItem(
            id = "roasted_makhana",
            name = "Roasted Makhana / Fox Nuts",
            aliases = "lotus seeds light snack",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 30f,
            quickSteps = listOf(20f, 30f, 50f, 75f),
            proteinPerBase = 9.7f,
            carbsPerBase = 76.0f,
            fatPerBase = 0.5f,
            caloriesPerBase = 347f
        ),
        FoodCatalogItem(
            id = "pb_sandwich",
            name = "Peanut Butter Sandwich (2 Slices)",
            aliases = "pb bread pre workout snack",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "sandwich",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f),
            proteinPerBase = 11.2f,
            carbsPerBase = 30.0f,
            fatPerBase = 10.2f,
            caloriesPerBase = 250f
        ),
        FoodCatalogItem(
            id = "banana_whey_shake",
            name = "Banana Whey Shake (1 Scoop + Milk)",
            aliases = "post workout protein smoothie",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "shake",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f),
            proteinPerBase = 33.0f,
            carbsPerBase = 42.0f,
            fatPerBase = 6.0f,
            caloriesPerBase = 354f
        ),
        FoodCatalogItem(
            id = "dark_chocolate",
            name = "Dark Chocolate (70%+)",
            aliases = "cocoa square antioxidant snack",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 20f,
            quickSteps = listOf(10f, 20f, 30f, 50f),
            proteinPerBase = 7.8f,
            carbsPerBase = 46.0f,
            fatPerBase = 42.0f,
            caloriesPerBase = 598f
        ),
        FoodCatalogItem(
            id = "honey",
            name = "Honey",
            aliases = "shahad natural sweetener",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "tbsp",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 2f),
            proteinPerBase = 0.1f,
            carbsPerBase = 17.0f,
            fatPerBase = 0.0f,
            caloriesPerBase = 64f
        ),
        FoodCatalogItem(
            id = "black_coffee",
            name = "Black Coffee / Green Tea",
            aliases = "pre workout espresso caffeine tea",
            category = FoodCategory.SUPPLEMENTS,
            unitLabel = "cup",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 0.3f,
            carbsPerBase = 0.0f,
            fatPerBase = 0.0f,
            caloriesPerBase = 2f
        ),

        // ==================== FRUITS & VEGETABLES (15) ====================
        FoodCatalogItem(
            id = "banana",
            name = "Banana (Medium)",
            aliases = "kela pre workout fruit",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "piece",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 1.3f,
            carbsPerBase = 27.0f,
            fatPerBase = 0.4f,
            caloriesPerBase = 105f
        ),
        FoodCatalogItem(
            id = "apple",
            name = "Apple (Medium)",
            aliases = "seb fruit snack",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "piece",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f),
            proteinPerBase = 0.5f,
            carbsPerBase = 25.0f,
            fatPerBase = 0.3f,
            caloriesPerBase = 95f
        ),
        FoodCatalogItem(
            id = "orange",
            name = "Orange (Medium)",
            aliases = "santra citrus vitamin c",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "piece",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 1.2f,
            carbsPerBase = 15.0f,
            fatPerBase = 0.2f,
            caloriesPerBase = 62f
        ),
        FoodCatalogItem(
            id = "papaya",
            name = "Papaya",
            aliases = "papita digestion fruit",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 0.5f,
            carbsPerBase = 11.0f,
            fatPerBase = 0.3f,
            caloriesPerBase = 43f
        ),
        FoodCatalogItem(
            id = "watermelon",
            name = "Watermelon",
            aliases = "tarbooz hydrating fruit",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 200f,
            quickSteps = listOf(100f, 200f, 300f, 400f),
            proteinPerBase = 0.6f,
            carbsPerBase = 7.6f,
            fatPerBase = 0.2f,
            caloriesPerBase = 30f
        ),
        FoodCatalogItem(
            id = "mango",
            name = "Mango",
            aliases = "aam summer fruit",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 250f),
            proteinPerBase = 0.8f,
            carbsPerBase = 15.0f,
            fatPerBase = 0.4f,
            caloriesPerBase = 60f
        ),
        FoodCatalogItem(
            id = "pomegranate",
            name = "Pomegranate Seeds",
            aliases = "anar fruit",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 1.7f,
            carbsPerBase = 19.0f,
            fatPerBase = 1.2f,
            caloriesPerBase = 83f
        ),
        FoodCatalogItem(
            id = "dates",
            name = "Dates / Khajoor",
            aliases = "khajur natural energy fruit",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "piece",
            baseAmount = 1f,
            defaultQuantity = 3f,
            quickSteps = listOf(2f, 3f, 4f, 6f),
            proteinPerBase = 0.2f,
            carbsPerBase = 6.0f,
            fatPerBase = 0.0f,
            caloriesPerBase = 23f
        ),
        FoodCatalogItem(
            id = "raisins",
            name = "Raisins / Kishmish",
            aliases = "dry grapes kishmish",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 25f,
            quickSteps = listOf(15f, 25f, 40f, 50f),
            proteinPerBase = 3.1f,
            carbsPerBase = 79.0f,
            fatPerBase = 0.5f,
            caloriesPerBase = 299f
        ),
        FoodCatalogItem(
            id = "guava",
            name = "Guava (Medium)",
            aliases = "amrood fiber fruit",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "piece",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f),
            proteinPerBase = 2.6f,
            carbsPerBase = 14.0f,
            fatPerBase = 1.0f,
            caloriesPerBase = 68f
        ),
        FoodCatalogItem(
            id = "broccoli",
            name = "Broccoli (Steamed)",
            aliases = "greens veggie cruciferous",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 2.8f,
            carbsPerBase = 7.0f,
            fatPerBase = 0.4f,
            caloriesPerBase = 34f
        ),
        FoodCatalogItem(
            id = "spinach",
            name = "Spinach / Palak",
            aliases = "palak leafy greens iron",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 2.9f,
            carbsPerBase = 3.6f,
            fatPerBase = 0.4f,
            caloriesPerBase = 23f
        ),
        FoodCatalogItem(
            id = "green_peas",
            name = "Green Peas (Boiled)",
            aliases = "matar veggie protein",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 5.4f,
            carbsPerBase = 14.5f,
            fatPerBase = 0.4f,
            caloriesPerBase = 81f
        ),
        FoodCatalogItem(
            id = "sweet_corn",
            name = "Sweet Corn (Boiled)",
            aliases = "bhutta makka corn",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 100f,
            quickSteps = listOf(50f, 100f, 150f, 200f),
            proteinPerBase = 3.4f,
            carbsPerBase = 21.0f,
            fatPerBase = 1.5f,
            caloriesPerBase = 96f
        ),
        FoodCatalogItem(
            id = "mixed_salad",
            name = "Mixed Green Salad",
            aliases = "cucumber tomato carrot onion kheera",
            category = FoodCategory.FRUITS_VEG,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 150f,
            quickSteps = listOf(100f, 150f, 200f, 300f),
            proteinPerBase = 1.1f,
            carbsPerBase = 5.2f,
            fatPerBase = 0.2f,
            caloriesPerBase = 26f
        ),

        // ==================== NUTS, SEEDS & HEALTHY FATS (11) ====================
        FoodCatalogItem(
            id = "peanut_butter",
            name = "Peanut Butter (Unsweetened)",
            aliases = "pb spread pintola muscleblaze",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "tbsp",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 1.5f, 2f),
            proteinPerBase = 4.0f,
            carbsPerBase = 3.2f,
            fatPerBase = 8.0f,
            caloriesPerBase = 94f
        ),
        FoodCatalogItem(
            id = "roasted_peanuts",
            name = "Roasted Peanuts",
            aliases = "moongfali singdana groundnut",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 30f,
            quickSteps = listOf(20f, 30f, 50f, 75f),
            proteinPerBase = 25.8f,
            carbsPerBase = 16.0f,
            fatPerBase = 49.0f,
            caloriesPerBase = 585f
        ),
        FoodCatalogItem(
            id = "almonds",
            name = "Almonds / Badam",
            aliases = "badam nuts dry fruits",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 20f,
            quickSteps = listOf(10f, 20f, 30f, 50f),
            proteinPerBase = 21.0f,
            carbsPerBase = 22.0f,
            fatPerBase = 50.0f,
            caloriesPerBase = 579f
        ),
        FoodCatalogItem(
            id = "walnuts",
            name = "Walnuts / Akhrot",
            aliases = "akhrot omega nuts",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 20f,
            quickSteps = listOf(10f, 20f, 30f, 50f),
            proteinPerBase = 15.0f,
            carbsPerBase = 14.0f,
            fatPerBase = 65.0f,
            caloriesPerBase = 654f
        ),
        FoodCatalogItem(
            id = "cashews",
            name = "Cashews / Kaju",
            aliases = "kaju nuts dry fruits",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 20f,
            quickSteps = listOf(10f, 20f, 30f, 50f),
            proteinPerBase = 18.0f,
            carbsPerBase = 30.0f,
            fatPerBase = 44.0f,
            caloriesPerBase = 553f
        ),
        FoodCatalogItem(
            id = "chia_seeds",
            name = "Chia Seeds",
            aliases = "sabja omega fiber seeds",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "tbsp",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 2.0f,
            carbsPerBase = 5.0f,
            fatPerBase = 3.7f,
            caloriesPerBase = 58f
        ),
        FoodCatalogItem(
            id = "flax_seeds",
            name = "Flax Seeds / Alsi",
            aliases = "alsi omega seeds",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "tbsp",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 1.8f,
            carbsPerBase = 2.9f,
            fatPerBase = 4.2f,
            caloriesPerBase = 53f
        ),
        FoodCatalogItem(
            id = "pumpkin_seeds",
            name = "Pumpkin Seeds",
            aliases = "pepitas zinc seeds",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 20f,
            quickSteps = listOf(15f, 20f, 30f, 50f),
            proteinPerBase = 30.0f,
            carbsPerBase = 11.0f,
            fatPerBase = 49.0f,
            caloriesPerBase = 559f
        ),
        FoodCatalogItem(
            id = "avocado",
            name = "Avocado",
            aliases = "butter fruit healthy fats",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "g",
            baseAmount = 100f,
            defaultQuantity = 75f,
            quickSteps = listOf(50f, 75f, 100f, 150f),
            proteinPerBase = 2.0f,
            carbsPerBase = 8.5f,
            fatPerBase = 15.0f,
            caloriesPerBase = 160f
        ),
        FoodCatalogItem(
            id = "desi_ghee",
            name = "Desi Ghee",
            aliases = "clarified butter cow ghee",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "tsp",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(1f, 2f, 3f),
            proteinPerBase = 0.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 5.0f,
            caloriesPerBase = 45f
        ),
        FoodCatalogItem(
            id = "olive_oil",
            name = "Olive / Cooking Oil",
            aliases = "extra virgin oil mustard coconut oil",
            category = FoodCategory.NUTS_FATS,
            unitLabel = "tbsp",
            baseAmount = 1f,
            defaultQuantity = 1f,
            quickSteps = listOf(0.5f, 1f, 2f),
            proteinPerBase = 0.0f,
            carbsPerBase = 0.0f,
            fatPerBase = 14.0f,
            caloriesPerBase = 120f
        )
    )

    val quickStarterIds: List<String> = listOf(
        "soya_chunks_dry",
        "whole_egg",
        "whey_concentrate",
        "white_rice_cooked",
        "toned_milk",
        "chicken_breast_cooked"
    )

    private val byId: Map<String, FoodCatalogItem> = items.associateBy { it.id }

    fun findById(id: String): FoodCatalogItem? = byId[id]

    fun search(query: String, category: FoodCategory): List<FoodCatalogItem> {
        val trimmed = query.trim().lowercase()
        val pool = if (category == FoodCategory.ALL) items else items.filter { it.category == category }
        if (trimmed.isEmpty()) return pool
        val tokens = trimmed.split(Regex("\\s+")).filter { it.isNotEmpty() }
        return pool
            .filter { item ->
                val haystack = "${item.name} ${item.aliases} ${item.category.label}".lowercase()
                tokens.all { token -> haystack.contains(token) }
            }
            .sortedByDescending { item ->
                val nameLower = item.name.lowercase()
                when {
                    nameLower == trimmed -> 3
                    nameLower.startsWith(trimmed) -> 2
                    nameLower.contains(trimmed) -> 1
                    else -> 0
                }
            }
    }
}
