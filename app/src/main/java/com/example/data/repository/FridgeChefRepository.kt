package com.example.data.repository

import android.graphics.Bitmap
import com.example.data.local.RecipeDao
import com.example.data.local.RecipeEntity
import com.example.data.local.toDomainModel
import com.example.data.local.toEntity
import com.example.data.model.RecipeIdea
import com.example.data.remote.GeminiApiClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FridgeChefRepository(private val recipeDao: RecipeDao) {

    val savedRecipes: Flow<List<RecipeIdea>> = recipeDao.getAllSavedRecipes().map { entities ->
        entities.map { it.toDomainModel() }
    }

    fun isRecipeSaved(title: String): Flow<Boolean> = recipeDao.isRecipeSavedFlow(title)

    suspend fun isSaved(title: String): Boolean = recipeDao.isRecipeSaved(title)

    suspend fun saveRecipe(recipe: RecipeIdea): Long {
        return recipeDao.insertRecipe(recipe.toEntity())
    }

    suspend fun removeRecipe(recipe: RecipeIdea) {
        if (recipe.id > 0) {
            recipeDao.deleteRecipeById(recipe.id)
        } else {
            recipeDao.deleteRecipeByTitle(recipe.title)
        }
    }

    suspend fun removeRecipeById(id: Int) {
        recipeDao.deleteRecipeById(id)
    }

    fun searchSavedRecipes(query: String): Flow<List<RecipeIdea>> {
        return recipeDao.searchSavedRecipes(query).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun detectIngredientsFromImage(bitmap: Bitmap): Result<List<String>> {
        return GeminiApiClient.analyzeFridgeImage(bitmap)
    }

    suspend fun generateRecipes(
        ingredients: List<String>,
        dietaryRestrictions: List<String>,
        extraNotes: String = ""
    ): Result<List<RecipeIdea>> {
        return GeminiApiClient.generateRecipes(ingredients, dietaryRestrictions, extraNotes)
    }

    fun isApiKeyReady(): Boolean = GeminiApiClient.isApiKeyConfigured()
}
