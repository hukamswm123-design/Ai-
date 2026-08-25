package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.RecipeIdea
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types

@Entity(tableName = "saved_recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val description: String,
    val cookingTime: String,
    val difficulty: String,
    val caloriesEstimate: String,
    val servings: String,
    val matchPercentage: Int,
    val ingredients: List<String>,
    val instructions: List<String>,
    val chefTip: String,
    val dietaryTags: List<String>,
    val savedAtTimestamp: Long = System.currentTimeMillis()
)

fun RecipeEntity.toDomainModel(): RecipeIdea {
    return RecipeIdea(
        id = id,
        title = title,
        description = description,
        cookingTime = cookingTime,
        difficulty = difficulty,
        caloriesEstimate = caloriesEstimate,
        servings = servings,
        matchPercentage = matchPercentage,
        ingredients = ingredients,
        instructions = instructions,
        chefTip = chefTip,
        dietaryTags = dietaryTags,
        isSaved = true,
        savedAtTimestamp = savedAtTimestamp
    )
}

fun RecipeIdea.toEntity(): RecipeEntity {
    return RecipeEntity(
        id = id,
        title = title,
        description = description,
        cookingTime = cookingTime,
        difficulty = difficulty,
        caloriesEstimate = caloriesEstimate,
        servings = servings,
        matchPercentage = matchPercentage,
        ingredients = ingredients,
        instructions = instructions,
        chefTip = chefTip,
        dietaryTags = dietaryTags,
        savedAtTimestamp = if (savedAtTimestamp > 0) savedAtTimestamp else System.currentTimeMillis()
    )
}

class RecipeTypeConverters {
    private val moshi = Moshi.Builder().build()
    private val listType = Types.newParameterizedType(List::class.java, String::class.java)
    private val adapter = moshi.adapter<List<String>>(listType)

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return value?.let { adapter.toJson(it) } ?: "[]"
    }

    @TypeConverter
    fun toStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        return try {
            adapter.fromJson(value) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
}
