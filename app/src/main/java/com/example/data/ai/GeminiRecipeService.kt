package com.example.data.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.data.model.MealFilter
import com.example.data.model.PantryScanResult
import com.example.data.model.Recipe
import com.example.data.model.RecipeDifficulty
import com.example.data.model.RecipeStep
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "GeminiRecipeService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded"
)

class GeminiRecipeService {

    private val stepSchema = Schema.obj(
        properties = mapOf(
            "stepNumber" to Schema.integer(description = "1-based step index"),
            "title" to Schema.string(description = "Short 3-6 word headline for this cooking step"),
            "instruction" to Schema.string(description = "Clear, actionable cooking guidance for this step"),
            "timerSeconds" to Schema.integer(
                description = "Recommended countdown timer duration in seconds for this step, or 0 if no timer is needed"
            ),
            "tip" to Schema.string(description = "Short optional chef tip for best results", nullable = true)
        ),
        optionalProperties = listOf("tip")
    )

    private val recipeSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Appetizing, realistic recipe name"),
            "summary" to Schema.string(description = "One or two vivid sentences describing the finished dish"),
            "prepTimeMinutes" to Schema.integer(description = "Active prep time in minutes"),
            "cookTimeMinutes" to Schema.integer(description = "Active cook time in minutes"),
            "servings" to Schema.integer(description = "Number of servings"),
            "difficulty" to Schema.enumeration(
                values = listOf("Easy", "Medium", "Chef"),
                description = "Recipe difficulty level"
            ),
            "matchedIngredients" to Schema.array(
                items = Schema.string(),
                description = "Ingredients from the user's photo or pantry list used in this recipe"
            ),
            "missingIngredients" to Schema.array(
                items = Schema.string(),
                description = "Additional ingredients needed beyond basic salt, pepper, water, and oil"
            ),
            "allIngredients" to Schema.array(
                items = Schema.string(),
                description = "Complete ingredient list with realistic measurements and quantities"
            ),
            "tags" to Schema.array(
                items = Schema.string(),
                description = "1 to 3 short style tags such as One-Pan, Under 30m, Vegetarian, High-Protein"
            ),
            "steps" to Schema.array(
                items = stepSchema,
                description = "4 to 6 sequential, practical cooking steps with timerSeconds for timed cooking actions"
            )
        )
    )

    private val pantryResponseSchema = Schema.obj(
        properties = mapOf(
            "detectedIngredients" to Schema.array(
                items = Schema.string(),
                description = "All edible ingredients identified from the image and/or user list, normalized cleanly"
            ),
            "recipes" to Schema.array(
                items = recipeSchema,
                description = "Exactly 3 distinct, realistic, appetizing recipes tailored to the detected ingredients"
            )
        )
    )

    private val systemPrompt: Content = content {
        text(
            """
            You are PantryPulse, an expert practical home chef and culinary recipe developer.
            Given a photo of pantry/fridge ingredients and/or a text list of ingredients:
            1. Identify every visible edible ingredient accurately and merge with any manually typed ingredients.
            2. Create EXACTLY 3 distinct, realistic, genuinely delicious recipes that heavily prioritize those ingredients.
            3. Keep missingIngredients honest and minimal (assume basic salt, black pepper, water, and neutral cooking oil are available).
            4. Write clear step-by-step instructions designed for Cook Mode, setting realistic timerSeconds (e.g., 180 for 3 min sear, 600 for 10 min simmer, or 0 for quick prep steps) on every cooking step that involves timing.
            5. Never invent bizarre or inedible combinations—every recipe must feel like a dish someone would happily cook tonight.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = pantryResponseSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    suspend fun generateRecipes(
        photo: Bitmap?,
        manualIngredients: List<String>,
        filters: Set<MealFilter>
    ): PantryScanResult {
        val promptText = buildString {
            if (photo != null) {
                appendLine("Analyze the attached photo carefully to identify all visible ingredients.")
            }
            if (manualIngredients.isNotEmpty()) {
                appendLine("Manually provided ingredients on hand: ${manualIngredients.joinToString(", ")}.")
            }
            if (filters.isNotEmpty()) {
                val filterHints = filters.joinToString("; ") { it.promptHint }
                appendLine("Preferred meal style constraints: $filterHints.")
            }
            appendLine("Return the detected ingredients and exactly 3 realistic, varied recipes with step-by-step Cook Mode timers.")
        }

        val requestContent = content {
            if (photo != null) {
                image(photo)
            }
            text(promptText)
        }

        val jsonText = runWithFallback { model ->
            val buffer = StringBuilder()
            model.generateContentStream(requestContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                }
            }
            buffer.toString()
        }

        if (jsonText.isBlank()) {
            throw IllegalStateException("Gemini returned an empty response. Please try again.")
        }

        return parsePantryResponse(jsonText)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient failure; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    private fun parsePantryResponse(rawJson: String): PantryScanResult {
        val root = JSONObject(rawJson)
        val detectedArr = root.optJSONArray("detectedIngredients")
        val detectedIngredients = buildList {
            if (detectedArr != null) {
                for (i in 0 until detectedArr.length()) {
                    val item = detectedArr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        }.distinctBy { it.lowercase() }

        val recipesArr = root.optJSONArray("recipes")
            ?: throw IllegalStateException("No recipes were returned. Please try again.")

        val now = System.currentTimeMillis()
        val recipes = buildList {
            for (i in 0 until recipesArr.length()) {
                val obj = recipesArr.getJSONObject(i)
                val stepsArr = obj.optJSONArray("steps")
                val steps = buildList {
                    if (stepsArr != null) {
                        for (s in 0 until stepsArr.length()) {
                            val stepObj = stepsArr.getJSONObject(s)
                            add(
                                RecipeStep(
                                    stepNumber = stepObj.optInt("stepNumber", s + 1),
                                    title = stepObj.optString("title", "Step ${s + 1}").trim(),
                                    instruction = stepObj.optString("instruction", "").trim(),
                                    timerSeconds = stepObj.optInt("timerSeconds", 0).coerceAtLeast(0),
                                    tip = stepObj.optString("tip", "").trim().takeIf {
                                        it.isNotEmpty() && !it.equals("null", ignoreCase = true)
                                    }
                                )
                            )
                        }
                    }
                }

                add(
                    Recipe(
                        id = "ai_${UUID.randomUUID()}",
                        title = obj.optString("title", "Untitled Recipe").trim(),
                        summary = obj.optString("summary", "").trim(),
                        prepTimeMinutes = obj.optInt("prepTimeMinutes", 10).coerceAtLeast(1),
                        cookTimeMinutes = obj.optInt("cookTimeMinutes", 15).coerceAtLeast(0),
                        servings = obj.optInt("servings", 2).coerceAtLeast(1),
                        difficulty = RecipeDifficulty.fromRaw(obj.optString("difficulty", "Medium")),
                        matchedIngredients = obj.optStringList("matchedIngredients"),
                        missingIngredients = obj.optStringList("missingIngredients"),
                        allIngredients = obj.optStringList("allIngredients"),
                        steps = steps,
                        tags = obj.optStringList("tags").take(3),
                        imageKey = null,
                        isSample = false,
                        createdAt = now - i * 100L
                    )
                )
            }
        }

        if (recipes.isEmpty()) {
            throw IllegalStateException("Could not build recipes from these ingredients. Try adding another item.")
        }

        return PantryScanResult(
            detectedIngredients = detectedIngredients,
            recipes = recipes.take(3)
        )
    }

    private fun JSONObject.optStringList(key: String): List<String> {
        val arr = optJSONArray(key) ?: return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val value = arr.optString(i).trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }
}
