package com.example.data.local

import android.content.Context
import com.example.data.model.Recipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class RecipeRepository(
    context: Context,
    private val recipeDao: RecipeDao
) {
    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    val savedRecipes: Flow<List<Recipe>> = recipeDao.observeAllRecipes()
        .map { entities -> entities.map { it.toDomain() } }

    suspend fun ensureSampleRecipesSeeded() = withContext(Dispatchers.IO) {
        val alreadySeeded = prefs.getBoolean(KEY_SAMPLES_SEEDED, false)
        if (!alreadySeeded && recipeDao.getCount() == 0) {
            recipeDao.upsertAll(SampleRecipes.defaults().map { it.toEntity() })
            prefs.edit().putBoolean(KEY_SAMPLES_SEEDED, true).apply()
        }
    }

    suspend fun restoreSampleRecipes() = withContext(Dispatchers.IO) {
        recipeDao.upsertAll(SampleRecipes.defaults().map { it.toEntity() })
        prefs.edit().putBoolean(KEY_SAMPLES_SEEDED, true).apply()
    }

    suspend fun saveRecipe(recipe: Recipe) = withContext(Dispatchers.IO) {
        recipeDao.upsertRecipe(recipe.copy(createdAt = System.currentTimeMillis()).toEntity())
    }

    suspend fun deleteRecipe(recipeId: String) = withContext(Dispatchers.IO) {
        recipeDao.deleteRecipeById(recipeId)
    }

    suspend fun getRecipeById(recipeId: String): Recipe? = withContext(Dispatchers.IO) {
        recipeDao.getRecipeById(recipeId)?.toDomain()
    }

    fun getDarkThemePreference(): Boolean = prefs.getBoolean(KEY_DARK_THEME, true)

    fun setDarkThemePreference(isDark: Boolean) {
        prefs.edit().putBoolean(KEY_DARK_THEME, isDark).apply()
    }

    companion object {
        private const val PREFS_NAME = "pantry_pulse_prefs"
        private const val KEY_SAMPLES_SEEDED = "samples_seeded_v1"
        private const val KEY_DARK_THEME = "dark_theme_enabled_v1"
    }
}
