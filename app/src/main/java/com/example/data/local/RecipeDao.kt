package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM saved_recipes ORDER BY savedAtTimestamp DESC")
    fun getAllSavedRecipes(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM saved_recipes WHERE id = :id LIMIT 1")
    suspend fun getRecipeById(id: Int): RecipeEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM saved_recipes WHERE title = :title LIMIT 1)")
    fun isRecipeSavedFlow(title: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_recipes WHERE title = :title LIMIT 1)")
    suspend fun isRecipeSaved(title: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Delete
    suspend fun deleteRecipe(recipe: RecipeEntity)

    @Query("DELETE FROM saved_recipes WHERE id = :id")
    suspend fun deleteRecipeById(id: Int)

    @Query("DELETE FROM saved_recipes WHERE title = :title")
    suspend fun deleteRecipeByTitle(title: String)

    @Query("SELECT * FROM saved_recipes WHERE title LIKE '%' || :query || '%' OR ingredients LIKE '%' || :query || '%' ORDER BY savedAtTimestamp DESC")
    fun searchSavedRecipes(query: String): Flow<List<RecipeEntity>>
}
