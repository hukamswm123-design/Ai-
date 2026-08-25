package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

data class RecipeIdea(
    val id: Int = 0,
    val title: String,
    val description: String,
    val cookingTime: String,
    val difficulty: String, // Easy, Medium, Hard
    val caloriesEstimate: String = "",
    val servings: String = "2 servings",
    val matchPercentage: Int = 90,
    val ingredients: List<String>,
    val instructions: List<String>,
    val chefTip: String = "",
    val dietaryTags: List<String> = emptyList(),
    val isSaved: Boolean = false,
    val savedAtTimestamp: Long = 0L
)

enum class DietaryTag(val label: String, val emoji: String) {
    VEGAN("Vegan", "🌱"),
    VEGETARIAN("Vegetarian", "🧀"),
    GLUTEN_FREE("Gluten-Free", "🌾"),
    LOW_CARB("Low-Carb", "🥑"),
    KETO("Keto", "🥓"),
    DAIRY_FREE("Dairy-Free", "🥛"),
    NUT_FREE("Nut-Free", "🥜"),
    HIGH_PROTEIN("High Protein", "💪"),
    QUICK("Under 20m", "⚡")
}

data class SampleFridgeSnapshot(
    val title: String,
    val description: String,
    val detectedIngredients: List<String>,
    val iconEmoji: String
)

object SampleData {
    val sampleFridges = listOf(
        SampleFridgeSnapshot(
            title = "Farm Fresh Veggie Stash",
            description = "Eggs, bell peppers, spinach, tomatoes, cheddar cheese, garlic, milk",
            detectedIngredients = listOf("Eggs", "Bell Peppers", "Fresh Spinach", "Cherry Tomatoes", "Cheddar Cheese", "Garlic", "Whole Milk", "Olive Oil"),
            iconEmoji = "🥗"
        ),
        SampleFridgeSnapshot(
            title = "Pantry & Protein Power",
            description = "Chicken breast, broccoli, onion, soy sauce, rice, ginger, carrots",
            detectedIngredients = listOf("Chicken Breast", "Broccoli", "Yellow Onion", "Soy Sauce", "Jasmine Rice", "Fresh Ginger", "Carrots", "Sesame Oil"),
            iconEmoji = "🍗"
        ),
        SampleFridgeSnapshot(
            title = "Cozy Italian Evening",
            description = "Pasta, canned tomatoes, mozzarella, basil, parmesan, mushrooms",
            detectedIngredients = listOf("Rigatoni Pasta", "Canned San Marzano Tomatoes", "Fresh Mozzarella", "Fresh Basil", "Parmesan Cheese", "Cremini Mushrooms", "Garlic"),
            iconEmoji = "🍝"
        ),
        SampleFridgeSnapshot(
            title = "Morning Quick Scramble",
            description = "Eggs, avocado, sourdough, feta, butter, lime, red pepper flakes",
            detectedIngredients = listOf("Eggs", "Ripe Avocado", "Sourdough Bread", "Feta Cheese", "Butter", "Lime", "Red Pepper Flakes"),
            iconEmoji = "🍳"
        )
    )

    val fallbackRecipes = listOf(
        RecipeIdea(
            title = "Rustic Mediterranean Garden Frittata",
            description = "A fluffy, golden skillet frittata packed with sautéed bell peppers, wilted baby spinach, and melted cheddar.",
            cookingTime = "20 mins",
            difficulty = "Easy",
            caloriesEstimate = "~340 kcal",
            servings = "2-3 servings",
            matchPercentage = 98,
            ingredients = listOf(
                "5 large fresh eggs, beaten",
                "1 cup fresh baby spinach, chopped",
                "1 bell pepper (any color), diced",
                "1/2 cup cheddar or mozzarella cheese, shredded",
                "2 cloves garlic, minced",
                "1 tbsp olive oil or butter",
                "Salt & freshly cracked black pepper to taste"
            ),
            instructions = listOf(
                "Heat olive oil in an oven-safe 10-inch skillet over medium heat.",
                "Sauté diced bell peppers and minced garlic for 3-4 minutes until softened and aromatic.",
                "Toss in the spinach and cook for 1 minute until just wilted.",
                "Season whisked eggs with salt and pepper, then pour evenly over the veggies in the skillet.",
                "Let edges set for 2 minutes, sprinkle cheese over top, then cover and cook on low for 6-8 minutes until eggs are fully cooked and cheese is bubbly.",
                "Slide onto a warm cutting board, slice into wedges, and serve with fresh cracked pepper!"
            ),
            chefTip = "Whisk a splash of milk or cold water into the eggs before pouring to create extra steam and maximum fluffiness.",
            dietaryTags = listOf("Vegetarian", "Gluten-Free", "Low-Carb", "High Protein")
        ),
        RecipeIdea(
            title = "Sizzling Garlic Sesame Skillet Stir-Fry",
            description = "Crisp-tender garden vegetables and protein tossed in a savory caramelized garlic soy glaze.",
            cookingTime = "15 mins",
            difficulty = "Easy",
            caloriesEstimate = "~390 kcal",
            servings = "2 servings",
            matchPercentage = 94,
            ingredients = listOf(
                "1 cup protein of choice (chicken, tofu, or scrambled eggs)",
                "2 cups mixed vegetables (broccoli florets, peppers, carrots)",
                "3 cloves garlic, finely grated",
                "1 tsp fresh ginger, minced (optional)",
                "2 tbsp soy sauce or tamari",
                "1 tsp honey or maple syrup",
                "1 tbsp sesame oil or cooking oil",
                "Cooked rice or grains for serving"
            ),
            instructions = listOf(
                "Whisk soy sauce, grated garlic, minced ginger, and honey in a small bowl to make the glaze.",
                "Heat oil in a wok or large skillet over high heat until shimmering.",
                "Add your protein and sear for 3-5 minutes until browned and cooked through. Remove to a side plate.",
                "Toss vegetables into the blazing hot skillet with 1 tbsp of water; stir-fry vigorously for 3 minutes until vibrant and crisp-tender.",
                "Return protein to the pan, pour over the sauce, and toss continuously for 1 minute until sauce thickens and glazes every morsel.",
                "Spoon over warm fluffy rice and garnish with sesame seeds or chili flakes."
            ),
            chefTip = "Keep the heat high and the pan dry before adding sauce so your veggies get smoky char rather than getting soggy.",
            dietaryTags = listOf("High Protein", "Under 20m")
        ),
        RecipeIdea(
            title = "Velvety Tomato Basil Panini Melt",
            description = "Golden toasted artisan bread filled with creamy melted cheese, sweet blistered tomatoes, and fresh aromatic herbs.",
            cookingTime = "12 mins",
            difficulty = "Easy",
            caloriesEstimate = "~420 kcal",
            servings = "1-2 servings",
            matchPercentage = 91,
            ingredients = listOf(
                "4 slices sourdough or rustic bread",
                "1/2 cup cherry tomatoes or tomato slices",
                "1 cup shredded cheese (cheddar, mozzarella, or gouda)",
                "Handful fresh basil leaves (or dried oregano)",
                "1 tbsp butter or olive oil for the pan",
                "A pinch of sea salt & garlic powder"
            ),
            instructions = listOf(
                "Lightly butter the outer side of each slice of bread.",
                "Layer shredded cheese, tomato slices, garlic powder, salt, and fresh basil leaves between the bread slices.",
                "Preheat skillet over medium-low heat. Place sandwich in the skillet.",
                "Cover with a lid or press down gently with a spatula. Cook for 3-4 minutes per side until golden brown and cheese is completely melted.",
                "Cut diagonally and serve hot!"
            ),
            chefTip = "Cooking on medium-low with a pan lid traps the heat, ensuring the cheese melts thoroughly before the crust burns.",
            dietaryTags = listOf("Vegetarian", "Under 20m")
        )
    )
}
