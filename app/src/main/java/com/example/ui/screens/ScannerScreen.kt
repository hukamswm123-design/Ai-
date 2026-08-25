package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RecipeIdea
import com.example.ui.FridgeChefUiState
import com.example.ui.FridgeChefViewModel
import com.example.ui.components.DietaryRestrictionsSection
import com.example.ui.components.HeroHeader
import com.example.ui.components.IngredientsSection
import com.example.ui.components.PhotoUploadSection
import com.example.ui.components.RecipeCard
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmAccentOrange

@Composable
fun ScannerScreen(
    uiState: FridgeChefUiState,
    savedRecipes: List<RecipeIdea>,
    viewModel: FridgeChefViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Photo pickers
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val bitmap = if (Build.VERSION.SDK_INT < 28) {
                    @Suppress("DEPRECATION")
                    MediaStore.Images.Media.getBitmap(context.contentResolver, it)
                } else {
                    val source = ImageDecoder.createSource(context.contentResolver, it)
                    ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                        decoder.isMutableRequired = true
                    }
                }
                viewModel.onImageSelected(bitmap)
            } catch (e: Exception) {
                // Ignore or handle
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap: Bitmap? ->
        bitmap?.let { viewModel.onImageSelected(it) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(4.dp))
            HeroHeader(
                onSampleSelect = { viewModel.onSampleSelected(it) }
            )
        }

        // Photo Upload Card
        item {
            PhotoUploadSection(
                selectedImage = uiState.selectedImage,
                isAnalyzing = uiState.isAnalyzingImage,
                onCameraClick = { cameraLauncher.launch(null) },
                onGalleryClick = { galleryLauncher.launch("image/*") }
            )
        }

        // Ingredients section
        item {
            IngredientsSection(
                ingredients = uiState.detectedIngredients,
                extraInput = uiState.extraIngredientInput,
                onExtraInputChange = { viewModel.onExtraIngredientInputChanged(it) },
                onAddIngredient = { viewModel.addIngredientFromInput() },
                onRemoveIngredient = { viewModel.removeIngredient(it) },
                onClearAll = { viewModel.clearAllIngredients() }
            )
        }

        // Dietary Restrictions & Notes
        item {
            DietaryRestrictionsSection(
                selectedTags = uiState.selectedDietaryRestrictions,
                onTagToggle = { viewModel.toggleDietaryTag(it) },
                extraNotes = uiState.extraNotesInput,
                onExtraNotesChange = { viewModel.onExtraNotesInputChanged(it) }
            )
        }

        // Generate Recipes Action CTA Button
        item {
            Button(
                onClick = { viewModel.generateRecipes() },
                enabled = !uiState.isGeneratingRecipes && uiState.detectedIngredients.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("generate_recipes_cta_btn"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = VibrantOrange,
                    disabledContainerColor = VibrantOrange.copy(alpha = 0.45f)
                )
            ) {
                if (uiState.isGeneratingRecipes) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Chef is Creating 3 Recipes...",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Craft 3 Gourmet Recipes",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        // Generated Recipes Header
        if (uiState.generatedRecipes.isNotEmpty()) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "AI Chef's Recommendations",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "3 distinct recipes tailored to your ingredients",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            items(uiState.generatedRecipes) { recipe ->
                val isSaved = savedRecipes.any { it.title.equals(recipe.title, ignoreCase = true) }
                RecipeCard(
                    recipe = recipe,
                    isSaved = isSaved,
                    onSaveToggle = { viewModel.toggleSaveRecipe(recipe, isSaved) },
                    onClick = { viewModel.openRecipeDetail(recipe) }
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}
