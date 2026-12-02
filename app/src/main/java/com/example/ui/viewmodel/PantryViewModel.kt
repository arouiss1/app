package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.GeminiRecipeService
import com.example.data.ai.ImageUtils
import com.example.data.local.RecipeRepository
import com.example.data.model.MealFilter
import com.example.data.model.PantryScanResult
import com.example.data.model.Recipe
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "PantryViewModel"

sealed interface ScanUiState {
    data object Idle : ScanUiState
    data object Analyzing : ScanUiState
    data class Success(val result: PantryScanResult) : ScanUiState
    data class Error(val message: String) : ScanUiState
}

class PantryViewModel(
    private val repository: RecipeRepository,
    private val geminiService: GeminiRecipeService
) : ViewModel() {

    private var generateJob: Job? = null
    private val openedRecipesCache = mutableMapOf<String, Recipe>()

    private val _isDarkTheme = MutableStateFlow(repository.getDarkThemePreference())
    val isDarkTheme: StateFlow<Boolean> = _isDarkTheme.asStateFlow()

    private val _selectedPhoto = MutableStateFlow<Bitmap?>(null)
    val selectedPhoto: StateFlow<Bitmap?> = _selectedPhoto.asStateFlow()

    private val _ingredientInput = MutableStateFlow("")
    val ingredientInput: StateFlow<String> = _ingredientInput.asStateFlow()

    private val _manualIngredients = MutableStateFlow<List<String>>(emptyList())
    val manualIngredients: StateFlow<List<String>> = _manualIngredients.asStateFlow()

    private val _selectedFilters = MutableStateFlow<Set<MealFilter>>(emptySet())
    val selectedFilters: StateFlow<Set<MealFilter>> = _selectedFilters.asStateFlow()

    private val _scanUiState = MutableStateFlow<ScanUiState>(ScanUiState.Idle)
    val scanUiState: StateFlow<ScanUiState> = _scanUiState.asStateFlow()

    private val _savedSearchQuery = MutableStateFlow("")
    val savedSearchQuery: StateFlow<String> = _savedSearchQuery.asStateFlow()

    val savedRecipes: StateFlow<List<Recipe>> = repository.savedRecipes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptyList()
        )

    val savedRecipeIds: StateFlow<Set<String>> = savedRecipes
        .map { list -> list.map { it.id }.toSet() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000L),
            initialValue = emptySet()
        )

    val filteredSavedRecipes: StateFlow<List<Recipe>> = combine(
        savedRecipes,
        _savedSearchQuery
    ) { recipes, query ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            recipes
        } else {
            recipes.filter { recipe ->
                recipe.title.contains(trimmed, ignoreCase = true) ||
                    recipe.summary.contains(trimmed, ignoreCase = true) ||
                    recipe.tags.any { it.contains(trimmed, ignoreCase = true) } ||
                    recipe.allIngredients.any { it.contains(trimmed, ignoreCase = true) }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.ensureSampleRecipesSeeded()
        }
    }

    fun toggleTheme() {
        val next = !_isDarkTheme.value
        _isDarkTheme.value = next
        repository.setDarkThemePreference(next)
    }

    fun onPhotoUriSelected(context: Context, uri: Uri) {
        viewModelScope.launch {
            val bitmap = ImageUtils.decodeDownsampledBitmap(context, uri)
            if (bitmap != null) {
                _selectedPhoto.value = bitmap
                if (_scanUiState.value is ScanUiState.Error) {
                    _scanUiState.value = ScanUiState.Idle
                }
            } else {
                _scanUiState.value = ScanUiState.Error(
                    "Could not read that photo. Please try another image or type ingredients."
                )
            }
        }
    }

    fun clearPhoto() {
        _selectedPhoto.value = null
    }

    fun onIngredientInputChanged(value: String) {
        _ingredientInput.value = value
    }

    fun addIngredientsFromInput() {
        val raw = _ingredientInput.value
        if (raw.isBlank()) return
        val newItems = raw
            .split(",", "\n", ";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        if (newItems.isEmpty()) return

        val existingLower = _manualIngredients.value.map { it.lowercase() }.toMutableSet()
        val updated = _manualIngredients.value.toMutableList()
        newItems.forEach { item ->
            if (existingLower.add(item.lowercase())) {
                updated.add(item)
            }
        }
        _manualIngredients.value = updated
        _ingredientInput.value = ""
        if (_scanUiState.value is ScanUiState.Error) {
            _scanUiState.value = ScanUiState.Idle
        }
    }

    fun addQuickIngredient(item: String) {
        val trimmed = item.trim()
        if (trimmed.isEmpty()) return
        val exists = _manualIngredients.value.any { it.equals(trimmed, ignoreCase = true) }
        if (!exists) {
            _manualIngredients.value = _manualIngredients.value + trimmed
        }
    }

    fun removeManualIngredient(item: String) {
        _manualIngredients.value = _manualIngredients.value.filterNot { it == item }
    }

    fun toggleFilter(filter: MealFilter) {
        val current = _selectedFilters.value
        _selectedFilters.value = if (filter in current) {
            current - filter
        } else {
            current + filter
        }
    }

    fun generateRecipes() {
        // Flush any typed ingredient text not yet submitted
        if (_ingredientInput.value.isNotBlank()) {
            addIngredientsFromInput()
        }

        val photo = _selectedPhoto.value
        val ingredients = _manualIngredients.value
        val filters = _selectedFilters.value

        if (photo == null && ingredients.isEmpty()) {
            _scanUiState.value = ScanUiState.Error(
                "Add a pantry photo or at least one ingredient to generate recipes."
            )
            return
        }

        generateJob?.cancel()
        generateJob = viewModelScope.launch {
            _scanUiState.value = ScanUiState.Analyzing
            try {
                val result = geminiService.generateRecipes(
                    photo = photo,
                    manualIngredients = ingredients,
                    filters = filters
                )
                result.recipes.forEach { openedRecipesCache[it.id] = it }
                _scanUiState.value = ScanUiState.Success(result)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Recipe generation timed out after fallback attempt", e)
                _scanUiState.value = ScanUiState.Error(
                    "Recipe generation timed out. Check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini recipe generation failed", e)
                _scanUiState.value = ScanUiState.Error(
                    e.localizedMessage ?: "Failed to generate recipes. Please try again."
                )
            }
        }
    }

    fun cacheOpenedRecipe(recipe: Recipe) {
        openedRecipesCache[recipe.id] = recipe
    }

    fun toggleSaveRecipe(recipe: Recipe) {
        openedRecipesCache[recipe.id] = recipe
        viewModelScope.launch {
            if (recipe.id in savedRecipeIds.value) {
                repository.deleteRecipe(recipe.id)
            } else {
                repository.saveRecipe(recipe)
            }
        }
    }

    fun deleteSavedRecipe(recipeId: String) {
        viewModelScope.launch {
            repository.deleteRecipe(recipeId)
        }
    }

    fun restoreSampleRecipes() {
        viewModelScope.launch {
            repository.restoreSampleRecipes()
        }
    }

    fun setSavedSearchQuery(query: String) {
        _savedSearchQuery.value = query
    }

    fun findRecipeById(recipeId: String): Recipe? {
        val fromScan = (_scanUiState.value as? ScanUiState.Success)
            ?.result
            ?.recipes
            ?.firstOrNull { it.id == recipeId }
        if (fromScan != null) {
            openedRecipesCache[recipeId] = fromScan
            return fromScan
        }
        val fromSaved = savedRecipes.value.firstOrNull { it.id == recipeId }
        if (fromSaved != null) {
            openedRecipesCache[recipeId] = fromSaved
            return fromSaved
        }
        return openedRecipesCache[recipeId]
    }

    class Factory(
        private val repository: RecipeRepository,
        private val geminiService: GeminiRecipeService
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PantryViewModel(repository, geminiService) as T
        }
    }
}
