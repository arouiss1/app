package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.Recipe
import com.example.data.model.RecipeDifficulty
import com.example.data.model.RecipeStep
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "saved_recipes")
data class RecipeEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val difficulty: String,
    val matchedIngredientsJson: String,
    val missingIngredientsJson: String,
    val allIngredientsJson: String,
    val stepsJson: String,
    val tagsJson: String,
    val imageKey: String?,
    val isSample: Boolean,
    val createdAt: Long
)

object RecipeJsonCodec {
    fun encodeStringList(items: List<String>): String {
        val arr = JSONArray()
        items.forEach { arr.put(it) }
        return arr.toString()
    }

    fun decodeStringList(json: String): List<String> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx -> arr.optString(idx) }.filter { it.isNotBlank() }
        }.getOrDefault(emptyList())
    }

    fun encodeSteps(steps: List<RecipeStep>): String {
        val arr = JSONArray()
        steps.forEach { step ->
            arr.put(
                JSONObject().apply {
                    put("stepNumber", step.stepNumber)
                    put("title", step.title)
                    put("instruction", step.instruction)
                    put("timerSeconds", step.timerSeconds)
                    if (!step.tip.isNullOrBlank()) {
                        put("tip", step.tip)
                    }
                }
            )
        }
        return arr.toString()
    }

    fun decodeSteps(json: String): List<RecipeStep> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { idx ->
                val obj = arr.getJSONObject(idx)
                RecipeStep(
                    stepNumber = obj.optInt("stepNumber", idx + 1),
                    title = obj.optString("title", "Step ${idx + 1}"),
                    instruction = obj.optString("instruction", ""),
                    timerSeconds = obj.optInt("timerSeconds", 0).coerceAtLeast(0),
                    tip = obj.optString("tip", "").takeIf { it.isNotBlank() }
                )
            }
        }.getOrDefault(emptyList())
    }
}

fun RecipeEntity.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    summary = summary,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    servings = servings,
    difficulty = RecipeDifficulty.fromRaw(difficulty),
    matchedIngredients = RecipeJsonCodec.decodeStringList(matchedIngredientsJson),
    missingIngredients = RecipeJsonCodec.decodeStringList(missingIngredientsJson),
    allIngredients = RecipeJsonCodec.decodeStringList(allIngredientsJson),
    steps = RecipeJsonCodec.decodeSteps(stepsJson),
    tags = RecipeJsonCodec.decodeStringList(tagsJson),
    imageKey = imageKey,
    isSample = isSample,
    createdAt = createdAt
)

fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
    id = id,
    title = title,
    summary = summary,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    servings = servings,
    difficulty = difficulty.label,
    matchedIngredientsJson = RecipeJsonCodec.encodeStringList(matchedIngredients),
    missingIngredientsJson = RecipeJsonCodec.encodeStringList(missingIngredients),
    allIngredientsJson = RecipeJsonCodec.encodeStringList(allIngredients),
    stepsJson = RecipeJsonCodec.encodeSteps(steps),
    tagsJson = RecipeJsonCodec.encodeStringList(tags),
    imageKey = imageKey,
    isSample = isSample,
    createdAt = createdAt
)

@Suppress("unused")
class EmptyConverters {
    @TypeConverter
    fun noop(value: String): String = value
}
