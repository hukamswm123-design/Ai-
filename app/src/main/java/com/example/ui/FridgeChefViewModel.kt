package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.RecipeDatabase
import com.example.data.model.DietaryTag
import com.example.data.model.RecipeIdea
import com.example.data.model.SampleData
import com.example.data.model.SampleFridgeSnapshot
import com.example.data.repository.FridgeChefRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab {
    CHEF_STUDIO,
    SAVED_RECIPES
}

data class FridgeChefUiState(
    val currentTab: AppTab = AppTab.CHEF_STUDIO,
    val selectedImage: Bitmap? = null,
    val isAnalyzingImage: Boolean = false,
    val isGeneratingRecipes: Boolean = false,
    val detectedIngredients: List<String> = listOf("Eggs", "Bell Pepper", "Spinach", "Cheddar Cheese", "Garlic"),
    val extraIngredientInput: String = "",
    val extraNotesInput: String = "",
    val selectedDietaryRestrictions: Set<String> = emptySet(),
    val generatedRecipes: List<RecipeIdea> = emptyList(),
    val activeRecipeDetail: RecipeIdea? = null,
    val isCookModeActive: Boolean = false,
    val cookModeStepIndex: Int = 0,
    val searchQuery: String = "",
    val selectedSavedTagFilter: String? = null,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
    val isApiKeyPresent: Boolean = false
)

class FridgeChefViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: FridgeChefRepository by lazy {
        val db = RecipeDatabase.getDatabase(application)
        FridgeChefRepository(db.recipeDao())
    }

    private val _uiState = MutableStateFlow(
        FridgeChefUiState(
            isApiKeyPresent = repository.isApiKeyReady()
        )
    )
    val uiState: StateFlow<FridgeChefUiState> = _uiState.asStateFlow()

    val savedRecipes: StateFlow<List<RecipeIdea>> = repository.savedRecipes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        // Pre-populate with initial generated recipe suggestions so the user lands on a rich screen immediately
        _uiState.update { it.copy(generatedRecipes = SampleData.fallbackRecipes) }
    }

    fun setTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab) }
    }

    fun onImageSelected(bitmap: Bitmap) {
        _uiState.update {
            it.copy(
                selectedImage = bitmap,
                isAnalyzingImage = true,
                errorMessage = null
            )
        }
        viewModelScope.launch {
            val result = repository.detectIngredientsFromImage(bitmap)
            result.onSuccess { ingredients ->
                _uiState.update {
                    val currentList = it.detectedIngredients.toMutableList()
                    ingredients.forEach { item ->
                        if (!currentList.any { cur -> cur.equals(item, ignoreCase = true) }) {
                            currentList.add(item)
                        }
                    }
                    it.copy(
                        detectedIngredients = currentList,
                        isAnalyzingImage = false,
                        infoMessage = "Identified ${ingredients.size} ingredients from your fridge photo!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isAnalyzingImage = false,
                        errorMessage = "Could not analyze photo: ${err.localizedMessage ?: "Unknown error"}. You can still add ingredients manually!"
                    )
                }
            }
        }
    }

    fun onSampleSelected(sample: SampleFridgeSnapshot) {
        _uiState.update {
            it.copy(
                detectedIngredients = sample.detectedIngredients,
                infoMessage = "Loaded preset: ${sample.title}",
                errorMessage = null
            )
        }
    }

    fun onExtraIngredientInputChanged(text: String) {
        _uiState.update { it.copy(extraIngredientInput = text) }
    }

    fun onExtraNotesInputChanged(text: String) {
        _uiState.update { it.copy(extraNotesInput = text) }
    }

    fun addIngredientFromInput() {
        val text = _uiState.value.extraIngredientInput.trim()
        if (text.isNotBlank()) {
            addIngredient(text)
            _uiState.update { it.copy(extraIngredientInput = "") }
        }
    }

    fun addIngredient(name: String) {
        val clean = name.trim()
        if (clean.isBlank()) return
        _uiState.update { state ->
            if (state.detectedIngredients.any { it.equals(clean, ignoreCase = true) }) {
                state
            } else {
                state.copy(detectedIngredients = state.detectedIngredients + clean)
            }
        }
    }

    fun removeIngredient(name: String) {
        _uiState.update { state ->
            state.copy(detectedIngredients = state.detectedIngredients.filterNot { it.equals(name, ignoreCase = true) })
        }
    }

    fun clearAllIngredients() {
        _uiState.update { it.copy(detectedIngredients = emptyList()) }
    }

    fun toggleDietaryTag(tag: String) {
        _uiState.update { state ->
            val set = state.selectedDietaryRestrictions.toMutableSet()
            if (set.contains(tag)) {
                set.remove(tag)
            } else {
                set.add(tag)
            }
            state.copy(selectedDietaryRestrictions = set)
        }
    }

    fun generateRecipes() {
        val ingredients = _uiState.value.detectedIngredients
        if (ingredients.isEmpty()) {
            _uiState.update {
                it.copy(errorMessage = "Please add at least one ingredient to craft recipes!")
            }
            return
        }

        _uiState.update {
            it.copy(
                isGeneratingRecipes = true,
                errorMessage = null
            )
        }

        viewModelScope.launch {
            val restrictions = _uiState.value.selectedDietaryRestrictions.toList()
            val extraNotes = _uiState.value.extraNotesInput
            val result = repository.generateRecipes(ingredients, restrictions, extraNotes)

            result.onSuccess { recipes ->
                _uiState.update {
                    it.copy(
                        generatedRecipes = recipes,
                        isGeneratingRecipes = false,
                        infoMessage = "Chef crafted 3 custom recipes for you!"
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isGeneratingRecipes = false,
                        generatedRecipes = SampleData.fallbackRecipes,
                        errorMessage = "AI generation unavailable (${err.localizedMessage}). Showing chef curated pantry recipes."
                    )
                }
            }
        }
    }

    fun toggleSaveRecipe(recipe: RecipeIdea, currentlySaved: Boolean) {
        viewModelScope.launch {
            if (currentlySaved) {
                repository.removeRecipe(recipe)
                _uiState.update {
                    it.copy(infoMessage = "Removed '${recipe.title}' from Saved Recipes.")
                }
            } else {
                repository.saveRecipe(recipe)
                _uiState.update {
                    it.copy(infoMessage = "Saved '${recipe.title}' to your Recipe Book! ❤️")
                }
            }
        }
    }

    fun deleteSavedRecipe(recipe: RecipeIdea) {
        viewModelScope.launch {
            repository.removeRecipe(recipe)
            if (_uiState.value.activeRecipeDetail?.title == recipe.title) {
                _uiState.update { it.copy(activeRecipeDetail = null, isCookModeActive = false) }
            }
            _uiState.update {
                it.copy(infoMessage = "Deleted '${recipe.title}'")
            }
        }
    }

    fun openRecipeDetail(recipe: RecipeIdea) {
        _uiState.update {
            it.copy(
                activeRecipeDetail = recipe,
                isCookModeActive = false,
                cookModeStepIndex = 0
            )
        }
    }

    fun closeRecipeDetail() {
        _uiState.update {
            it.copy(
                activeRecipeDetail = null,
                isCookModeActive = false
            )
        }
    }

    fun toggleCookMode() {
        _uiState.update {
            it.copy(
                isCookModeActive = !it.isCookModeActive,
                cookModeStepIndex = 0
            )
        }
    }

    fun nextCookStep(maxSteps: Int) {
        _uiState.update {
            if (it.cookModeStepIndex < maxSteps - 1) {
                it.copy(cookModeStepIndex = it.cookModeStepIndex + 1)
            } else {
                it
            }
        }
    }

    fun prevCookStep() {
        _uiState.update {
            if (it.cookModeStepIndex > 0) {
                it.copy(cookModeStepIndex = it.cookModeStepIndex - 1)
            } else {
                it
            }
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun setSavedTagFilter(tag: String?) {
        _uiState.update {
            it.copy(selectedSavedTagFilter = if (it.selectedSavedTagFilter == tag) null else tag)
        }
    }

    fun dismissMessage() {
        _uiState.update { it.copy(infoMessage = null, errorMessage = null) }
    }
}
