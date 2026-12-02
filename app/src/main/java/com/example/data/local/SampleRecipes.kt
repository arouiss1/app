package com.example.data.local

import com.example.data.model.Recipe
import com.example.data.model.RecipeDifficulty
import com.example.data.model.RecipeStep

object SampleRecipes {
    fun defaults(baseTimestamp: Long = System.currentTimeMillis()): List<Recipe> = listOf(
        Recipe(
            id = "sample_charred_tomato_gnocchi",
            title = "Charred Tomato & Garlic Skillet Gnocchi",
            summary = "Pillow-soft potato gnocchi crisped in golden olive oil with blistered cherry tomatoes, sweet smashed garlic, torn basil, and shaved Parmesan.",
            prepTimeMinutes = 5,
            cookTimeMinutes = 15,
            servings = 2,
            difficulty = RecipeDifficulty.EASY,
            matchedIngredients = listOf(
                "Potato gnocchi",
                "Cherry tomatoes",
                "Garlic cloves",
                "Extra-virgin olive oil",
                "Parmesan cheese"
            ),
            missingIngredients = listOf("Fresh basil leaves"),
            allIngredients = listOf(
                "1 lb (450 g) shelf-stable or refrigerated potato gnocchi",
                "2 cups ripe cherry tomatoes, halved or whole",
                "4 cloves garlic, lightly smashed",
                "3 tbsp extra-virgin olive oil",
                "1 tbsp unsalted butter",
                "1/2 tsp flaky sea salt & cracked black pepper",
                "1/4 tsp crushed red pepper flakes",
                "1/2 cup shaved Parmesan cheese",
                "Handful of fresh basil leaves, torn"
            ),
            steps = listOf(
                RecipeStep(
                    stepNumber = 1,
                    title = "Heat skillet & sear the gnocchi",
                    instruction = "Warm 2 tablespoons of olive oil in a wide cast-iron or heavy skillet over medium-high heat. Add the dry gnocchi in a single layer—do not boil them first—and let them sear undisturbed until deeply golden underneath.",
                    timerSeconds = 180,
                    tip = "Resist stirring for the first 2 minutes so the gnocchi develop a crisp, caramelized crust."
                ),
                RecipeStep(
                    stepNumber = 2,
                    title = "Toss & brown the second side",
                    instruction = "Add the butter, stir the gnocchi to coat, and cook until toasted on multiple sides and tender inside. Transfer the crisp gnocchi briefly to a warm plate.",
                    timerSeconds = 120,
                    tip = "A small knob of butter adds nutty brown-butter flavor without burning."
                ),
                RecipeStep(
                    stepNumber = 3,
                    title = "Blister the cherry tomatoes",
                    instruction = "Add the remaining tablespoon of olive oil to the hot skillet. Drop in the cherry tomatoes with a pinch of salt and let them char and begin to burst their skins.",
                    timerSeconds = 180,
                    tip = "Press a few softened tomatoes gently with the back of a wooden spoon to release a silky pan sauce."
                ),
                RecipeStep(
                    stepNumber = 4,
                    title = "Bloom garlic & chili flakes",
                    instruction = "Lower heat to medium, stir in the smashed garlic cloves and red pepper flakes, and cook just until fragrant and golden around the edges.",
                    timerSeconds = 60,
                    tip = "Keep garlic moving so it turns sweet and mellow rather than bitter."
                ),
                RecipeStep(
                    stepNumber = 5,
                    title = "Fold together & finish with basil",
                    instruction = "Return the golden gnocchi to the skillet with 2 tablespoons of warm water to emulsify the tomato juices. Remove from heat and shower with shaved Parmesan and torn basil.",
                    timerSeconds = 60,
                    tip = "Serve straight from the skillet while the gnocchi are still crisp around the edges."
                )
            ),
            tags = listOf("One-Pan", "Vegetarian", "Under 30m"),
            imageKey = "sample_gnocchi",
            isSample = true,
            createdAt = baseTimestamp + 3_000L
        ),
        Recipe(
            id = "sample_honey_miso_salmon_bowl",
            title = "Honey-Miso Glazed Salmon Bowl",
            summary = "Caramelized white miso and wildflower honey salmon nestled over fluffy jasmine rice with smoky charred broccolini, cool avocado, and toasted sesame.",
            prepTimeMinutes = 10,
            cookTimeMinutes = 18,
            servings = 2,
            difficulty = RecipeDifficulty.MEDIUM,
            matchedIngredients = listOf(
                "Salmon fillets",
                "Jasmine rice",
                "Honey",
                "Soy sauce",
                "Avocado"
            ),
            missingIngredients = listOf("White miso paste", "Broccolini"),
            allIngredients = listOf(
                "2 skin-on salmon fillets (about 6 oz each)",
                "1 cup jasmine rice, rinsed until clear",
                "2 tbsp white miso paste",
                "1.5 tbsp honey",
                "1 tbsp low-sodium soy sauce",
                "1 tsp toasted sesame oil",
                "1 bunch broccolini, ends trimmed",
                "1 ripe avocado, sliced",
                "1 tbsp toasted sesame seeds & sliced scallions"
            ),
            steps = listOf(
                RecipeStep(
                    stepNumber = 1,
                    title = "Simmer the jasmine rice",
                    instruction = "Combine rinsed jasmine rice with 1 1/2 cups water and a pinch of salt in a covered saucepan. Bring to a boil, reduce to the lowest simmer, and cook undisturbed.",
                    timerSeconds = 720,
                    tip = "Keep the lid closed the entire time so steam stays trapped for fluffy grains."
                ),
                RecipeStep(
                    stepNumber = 2,
                    title = "Whisk the honey-miso glaze",
                    instruction = "In a small bowl, whisk white miso paste, honey, soy sauce, sesame oil, and 1 tablespoon warm water until glossy and smooth. Pat salmon fillets very dry and brush half the glaze over the flesh.",
                    timerSeconds = 0,
                    tip = "Warm water helps the miso loosen evenly without clumping."
                ),
                RecipeStep(
                    stepNumber = 3,
                    title = "Sear salmon skin-side down",
                    instruction = "Heat 1 teaspoon neutral oil in a skillet over medium heat. Lay salmon skin-side down, press gently with a spatula for 10 seconds to prevent curling, and sear until crisp.",
                    timerSeconds = 240,
                    tip = "Wait until the opaque color rises two-thirds up the side before flipping."
                ),
                RecipeStep(
                    stepNumber = 4,
                    title = "Flip & caramelize the glaze",
                    instruction = "Flip the salmon gently, spoon the remaining honey-miso glaze over top, and cook until lacquered and flaking easily with a fork.",
                    timerSeconds = 150,
                    tip = "Lower the flame slightly if the honey begins to darken too quickly."
                ),
                RecipeStep(
                    stepNumber = 5,
                    title = "Char the broccolini",
                    instruction = "Rest the salmon on a plate. In the same skillet over medium-high heat, toss broccolini with a splash of water and oil until bright green with crisp charred tips.",
                    timerSeconds = 180,
                    tip = "A splash of water creates quick steam so the stems turn tender-crisp."
                ),
                RecipeStep(
                    stepNumber = 6,
                    title = "Build warm bowls",
                    instruction = "Fluff the rice and divide into two stoneware bowls. Nestle the glazed salmon, charred broccolini, and fanned avocado on top, finishing with sesame seeds and scallions.",
                    timerSeconds = 0,
                    tip = "Drizzle any leftover pan glaze over the rice before serving."
                )
            ),
            tags = listOf("High-Protein", "Under 30m"),
            imageKey = "sample_salmon",
            isSample = true,
            createdAt = baseTimestamp + 2_000L
        ),
        Recipe(
            id = "sample_crispy_chickpea_halloumi_flatbread",
            title = "Crispy Chickpea & Halloumi Flatbread",
            summary = "Blistered warm flatbread piled high with smoky cumin-spiced chickpeas, golden seared halloumi, silky lemon-tahini sauce, jewel-like pomegranate, and mint.",
            prepTimeMinutes = 10,
            cookTimeMinutes = 15,
            servings = 2,
            difficulty = RecipeDifficulty.EASY,
            matchedIngredients = listOf(
                "Canned chickpeas",
                "Flatbread or naan",
                "Lemon",
                "Olive oil",
                "Smoked paprika & cumin"
            ),
            missingIngredients = listOf("Halloumi cheese", "Tahini"),
            allIngredients = listOf(
                "2 artisan flatbreads or naan",
                "1 can (15 oz) chickpeas, drained and patted bone-dry",
                "6 oz halloumi cheese, sliced into 1/4-inch planks",
                "2 tbsp olive oil",
                "1 tsp ground cumin & 1/2 tsp smoked paprika",
                "3 tbsp tahini",
                "1 fresh lemon, juiced",
                "3 tbsp pomegranate seeds",
                "Fresh mint & parsley leaves"
            ),
            steps = listOf(
                RecipeStep(
                    stepNumber = 1,
                    title = "Crisp the spiced chickpeas",
                    instruction = "Toss thoroughly dried chickpeas with olive oil, cumin, smoked paprika, and salt. Pan-roast in a wide skillet over medium-high heat, shaking occasionally, until nutty and crunchy.",
                    timerSeconds = 360,
                    tip = "The drier the chickpeas start, the faster they crunch up instead of steaming."
                ),
                RecipeStep(
                    stepNumber = 2,
                    title = "Whisk lemon-tahini drizzle",
                    instruction = "While chickpeas roast, whisk tahini, fresh lemon juice, a pinch of salt, and 2–3 tablespoons of cold water until pale, silky, and pourable.",
                    timerSeconds = 0,
                    tip = "Tahini thickens at first—keep whisking in a splash of cold water until creamy."
                ),
                RecipeStep(
                    stepNumber = 3,
                    title = "Sear golden halloumi planks",
                    instruction = "Scoop chickpeas into a bowl. Wipe the skillet and sear the halloumi slices dry over medium heat until deeply browned on both sides.",
                    timerSeconds = 180,
                    tip = "Serve halloumi warm right after searing while its interior is soft and squeaky."
                ),
                RecipeStep(
                    stepNumber = 4,
                    title = "Warm & blister the flatbreads",
                    instruction = "Toast the flatbreads in a hot skillet or 425°F oven until lightly puffed, warm, and crisp along the rim.",
                    timerSeconds = 120,
                    tip = "Brush edges lightly with olive oil for extra crunch."
                ),
                RecipeStep(
                    stepNumber = 5,
                    title = "Layer, drizzle & scatter herbs",
                    instruction = "Arrange seared halloumi and spiced chickpeas over the warm flatbreads, ribbon generously with lemon-tahini, and finish with pomegranate seeds and torn mint.",
                    timerSeconds = 0,
                    tip = "Slice into wedges and eat immediately while the contrast of hot cheese and cool sauce shines."
                )
            ),
            tags = listOf("Vegetarian", "Under 30m", "Cozy Comfort"),
            imageKey = "sample_flatbread",
            isSample = true,
            createdAt = baseTimestamp + 1_000L
        )
    )
}
