package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R
import java.util.Locale

enum class RecipeDifficulty(val label: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    CHEF("Chef");

    companion object {
        fun fromRaw(raw: String): RecipeDifficulty = when (raw.trim().lowercase(Locale.US)) {
            "easy", "beginner", "simple" -> EASY
            "chef", "hard", "advanced" -> CHEF
            else -> MEDIUM
        }
    }
}

enum class MealFilter(val id: String, val promptHint: String) {
    QUICK("quick", "Ready in under 30 minutes"),
    VEGETARIAN("vegetarian", "Vegetarian (no meat or seafood)"),
    HIGH_PROTEIN("high_protein", "High-protein and filling"),
    ONE_PAN("one_pan", "One-pan or minimal cleanup"),
    COMFORT("comfort", "Warm, cozy comfort food")
}

data class RecipeStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val timerSeconds: Int = 0,
    val tip: String? = null
)

data class Recipe(
    val id: String,
    val title: String,
    val summary: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: RecipeDifficulty,
    val matchedIngredients: List<String>,
    val missingIngredients: List<String>,
    val allIngredients: List<String>,
    val steps: List<RecipeStep>,
    val tags: List<String> = emptyList(),
    val imageKey: String? = null,
    val isSample: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val totalTimeMinutes: Int get() = (prepTimeMinutes + cookTimeMinutes).coerceAtLeast(1)
}

data class PantryScanResult(
    val detectedIngredients: List<String>,
    val recipes: List<Recipe>
)

@DrawableRes
fun resolveRecipeImageRes(imageKey: String?): Int? = when (imageKey) {
    "sample_gnocchi" -> R.drawable.img_recipe_gnocchi_1796235349347
    "sample_salmon" -> R.drawable.img_recipe_salmon_1796235351696
    "sample_flatbread" -> R.drawable.img_recipe_flatbread_1796235352100
    else -> null
}

fun formatTimerSeconds(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val hours = safe / 3600
    val minutes = (safe % 3600) / 60
    val seconds = safe % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

fun formatCompactDuration(totalSeconds: Int): String {
    val safe = totalSeconds.coerceAtLeast(0)
    val minutes = safe / 60
    val seconds = safe % 60
    return when {
        minutes > 0 && seconds > 0 -> "${minutes}m ${seconds}s"
        minutes > 0 -> "${minutes}m"
        else -> "${seconds}s"
    }
}
