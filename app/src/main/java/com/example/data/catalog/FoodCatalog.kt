package com.example.data.catalog

data class FoodItemInfo(
    val id: String,
    val name: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Double,
    val carbsG: Double,
    val fatG: Double,
    val category: String
)

object FoodCatalog {
    val builtInFoods: List<FoodItemInfo> = listOf(
        FoodItemInfo("chicken_breast", "Grilled Chicken Breast", "150g cooked", 248, 46.5, 0.0, 5.4, "Protein"),
        FoodItemInfo("salmon_fillet", "Atlantic Salmon Fillet", "150g cooked", 312, 34.0, 0.0, 18.5, "Protein"),
        FoodItemInfo("whole_eggs", "Whole Eggs (3 large)", "3 eggs", 215, 18.9, 1.1, 14.3, "Breakfast"),
        FoodItemInfo("egg_whites", "Egg Whites", "200g (6 whites)", 104, 21.8, 1.5, 0.3, "Breakfast"),
        FoodItemInfo("whey_protein", "Whey Protein Isolate Shake", "1 scoop (32g)", 120, 27.0, 1.5, 0.5, "Protein"),
        FoodItemInfo("greek_yogurt", "0% Greek Yogurt", "200g", 118, 20.0, 7.2, 0.4, "Breakfast"),
        FoodItemInfo("lean_beef", "93% Lean Ground Beef", "150g cooked", 268, 38.0, 0.0, 12.0, "Protein"),
        FoodItemInfo("turkey_breast", "Roast Turkey Breast", "150g", 202, 43.0, 0.5, 2.5, "Protein"),
        FoodItemInfo("tofu_firm", "Extra Firm Tofu", "180g", 162, 18.0, 4.0, 9.0, "Protein"),
        FoodItemInfo("oatmeal", "Rolled Oats", "60g dry", 232, 8.2, 40.5, 4.1, "Carbs"),
        FoodItemInfo("white_rice", "Steamed Jasmine Rice", "200g cooked", 260, 5.4, 56.0, 0.6, "Carbs"),
        FoodItemInfo("brown_rice", "Brown Rice", "200g cooked", 246, 5.2, 51.0, 1.8, "Carbs"),
        FoodItemInfo("sweet_potato", "Baked Sweet Potato", "200g", 180, 4.0, 41.4, 0.3, "Carbs"),
        FoodItemInfo("quinoa", "Cooked Quinoa", "185g (1 cup)", 222, 8.1, 39.4, 3.6, "Carbs"),
        FoodItemInfo("banana", "Medium Banana", "118g", 105, 1.3, 27.0, 0.4, "Fruit"),
        FoodItemInfo("blueberries", "Fresh Blueberries", "150g", 85, 1.1, 21.7, 0.5, "Fruit"),
        FoodItemInfo("apple", "Crisp Red Apple", "182g", 95, 0.5, 25.0, 0.3, "Fruit"),
        FoodItemInfo("avocado", "Avocado", "1/2 medium (75g)", 120, 1.5, 6.4, 11.0, "Healthy Fats"),
        FoodItemInfo("almonds", "Raw Almonds", "28g (1 oz)", 164, 6.0, 6.1, 14.2, "Healthy Fats"),
        FoodItemInfo("peanut_butter", "Natural Peanut Butter", "32g (2 tbsp)", 190, 8.0, 7.0, 16.0, "Healthy Fats"),
        FoodItemInfo("olive_oil", "Extra Virgin Olive Oil", "1 tbsp (14g)", 119, 0.0, 0.0, 13.5, "Healthy Fats"),
        FoodItemInfo("broccoli", "Steamed Broccoli", "150g", 52, 3.7, 10.7, 0.6, "Vegetables"),
        FoodItemInfo("spinach_salad", "Mixed Greens & Spinach", "120g", 28, 3.2, 4.3, 0.4, "Vegetables"),
        FoodItemInfo("protein_bar", "Elite Protein Bar", "60g bar", 210, 20.0, 22.0, 6.0, "Snacks"),
        FoodItemInfo("cottage_cheese", "Low-Fat Cottage Cheese", "200g", 164, 24.0, 6.8, 4.4, "Snacks"),
        FoodItemInfo("whole_wheat_toast", "Whole Grain Toast (2 slices)", "70g", 174, 7.4, 30.0, 2.4, "Carbs"),
        FoodItemInfo("tuna_can", "Tuna in Water (Drained)", "140g can", 154, 34.0, 0.0, 1.2, "Protein")
    )
}
