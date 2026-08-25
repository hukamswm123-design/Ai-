package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DietaryTag
import com.example.data.model.RecipeIdea
import com.example.ui.AppTab
import com.example.ui.FridgeChefUiState
import com.example.ui.FridgeChefViewModel
import com.example.ui.components.RecipeCard
import com.example.ui.theme.BorderVibrant
import com.example.ui.theme.HeartRed
import com.example.ui.theme.PeachUploadBg
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmAccentOrange

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SavedRecipesScreen(
    uiState: FridgeChefUiState,
    savedRecipes: List<RecipeIdea>,
    viewModel: FridgeChefViewModel,
    modifier: Modifier = Modifier
) {
    // Filter recipes by search query and tag
    val filteredRecipes = savedRecipes.filter { recipe ->
        val matchesQuery = uiState.searchQuery.isBlank() ||
                recipe.title.contains(uiState.searchQuery, ignoreCase = true) ||
                recipe.ingredients.any { it.contains(uiState.searchQuery, ignoreCase = true) }

        val matchesTag = uiState.selectedSavedTagFilter == null ||
                recipe.dietaryTags.any { it.equals(uiState.selectedSavedTagFilter, ignoreCase = true) } ||
                recipe.difficulty.equals(uiState.selectedSavedTagFilter, ignoreCase = true)

        matchesQuery && matchesTag
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))

            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("saved_search_input"),
                placeholder = {
                    Text("Search recipes or ingredients in your book...", fontSize = 14.sp, color = TextSecondary)
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = VibrantOrange
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotBlank()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search", tint = TextSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = VibrantOrange,
                    unfocusedBorderColor = BorderVibrant,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite
                )
            )
        }

        // Quick Tag Filters
        item {
            val quickFilters = listOf("Easy", "Vegetarian", "Vegan", "Gluten-Free", "Low-Carb", "Under 20m")
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(quickFilters) { tag ->
                    val isSelected = uiState.selectedSavedTagFilter == tag
                    FilterChip(
                        selected = isSelected,
                        onClick = { viewModel.setSavedTagFilter(tag) },
                        label = { Text(tag, fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                        shape = RoundedCornerShape(14.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = VibrantOrange,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceWhite,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = BorderVibrant,
                            selectedBorderColor = VibrantOrange
                        )
                    )
                }
            }
        }

        if (savedRecipes.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp)
                        .testTag("empty_saved_card"),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = PeachUploadBg
                    ),
                    border = BorderStroke(1.dp, BorderVibrant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(SurfaceWhite, CircleShape)
                                .border(1.dp, BorderVibrant, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Favorite,
                                contentDescription = null,
                                tint = HeartRed,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "No Saved Recipes Yet",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Snap a photo of your fridge ingredients in Chef Studio and tap the heart icon on any recipe to save it here forever in your local database.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary,
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { viewModel.setTab(AppTab.CHEF_STUDIO) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = VibrantOrange
                            ),
                            modifier = Modifier.testTag("go_to_studio_btn")
                        ) {
                            Text("Open Chef Studio", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else if (filteredRecipes.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "No recipes match '${uiState.searchQuery}'",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = {
                            viewModel.setSearchQuery("")
                            viewModel.setSavedTagFilter(null)
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange)
                    ) {
                        Text("Reset Filters")
                    }
                }
            }
        } else {
            items(filteredRecipes) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    isSaved = true,
                    onSaveToggle = { viewModel.deleteSavedRecipe(recipe) },
                    onClick = { viewModel.openRecipeDetail(recipe) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
