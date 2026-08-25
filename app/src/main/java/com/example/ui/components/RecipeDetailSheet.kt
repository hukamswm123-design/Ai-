package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RecipeIdea
import com.example.ui.theme.BackgroundVibrant
import com.example.ui.theme.BorderVibrant
import com.example.ui.theme.HeartRed
import com.example.ui.theme.PeachUploadBg
import com.example.ui.theme.SageGreen
import com.example.ui.theme.SageGreenLight
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmAccentOrange

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecipeDetailModal(
    recipe: RecipeIdea,
    isSaved: Boolean,
    isCookMode: Boolean,
    cookStepIndex: Int,
    onCookModeToggle: () -> Unit,
    onNextCookStep: (Int) -> Unit,
    onPrevCookStep: () -> Unit,
    onSaveToggle: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    val checkedIngredients = remember(recipe) { mutableStateListOf<Int>() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceWhite,
        dragHandle = null,
        modifier = modifier.testTag("recipe_detail_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 24.dp)
        ) {
            // Top App Bar inside Sheet
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_detail_btn")
                ) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextDark)
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Share Recipe Button
                    IconButton(
                        onClick = {
                            val shareText = buildString {
                                appendLine("🍳 ${recipe.title}")
                                appendLine("${recipe.description}\n")
                                appendLine("⏱️ Time: ${recipe.cookingTime} | Difficulty: ${recipe.difficulty}")
                                appendLine("\n📋 INGREDIENTS:")
                                recipe.ingredients.forEach { appendLine("• $it") }
                                appendLine("\n🧑‍🍳 INSTRUCTIONS:")
                                recipe.instructions.forEachIndexed { i, step -> appendLine("${i + 1}. $step") }
                                if (recipe.chefTip.isNotBlank()) {
                                    appendLine("\n💡 Chef Tip: ${recipe.chefTip}")
                                }
                                appendLine("\nCreated with AI Fridge Chef 👩‍🍳")
                            }
                            val sendIntent = Intent().apply {
                                action = Intent.ACTION_SEND
                                putExtra(Intent.EXTRA_TEXT, shareText)
                                type = "text/plain"
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Recipe"))
                        },
                        modifier = Modifier.testTag("share_recipe_btn")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = "Share Recipe", tint = TextSecondary)
                    }

                    // Save / Unsave heart button
                    IconButton(
                        onClick = onSaveToggle,
                        modifier = Modifier.testTag("detail_save_toggle_btn")
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = if (isSaved) "Unsave" else "Save",
                            tint = if (isSaved) HeartRed else TextSecondary
                        )
                    }
                }
            }

            if (isCookMode) {
                // Interactive Step-by-Step Cooking Assistant
                CookModeView(
                    recipe = recipe,
                    stepIndex = cookStepIndex,
                    onNext = { onNextCookStep(recipe.instructions.size) },
                    onPrev = onPrevCookStep,
                    onExit = onCookModeToggle
                )
            } else {
                // Standard Recipe Detail Scrollable View
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                ) {
                    // Match score & Dietary tags
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = SageGreenLight
                        ) {
                            Text(
                                text = "✨ ${recipe.matchPercentage}% MATCH",
                                style = MaterialTheme.typography.labelSmall,
                                color = SageGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }

                        recipe.dietaryTags.forEach { tag ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PeachUploadBg,
                                border = BorderStroke(1.dp, BorderVibrant)
                            ) {
                                Text(
                                    text = tag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VibrantOrange,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = recipe.title,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = recipe.description,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextSecondary
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats bar (Time, Difficulty, Servings, Calories)
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = PeachUploadBg),
                        border = BorderStroke(1.dp, BorderVibrant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "⏱️ TIME", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(text = recipe.cookingTime, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextDark)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🔥 LEVEL", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(text = recipe.difficulty, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextDark)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(text = "🍽️ YIELD", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                                Text(text = recipe.servings, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextDark)
                            }
                            if (recipe.caloriesEstimate.isNotBlank()) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "🥗 CALS", style = MaterialTheme.typography.labelSmall, color = TextSecondary, fontWeight = FontWeight.Bold)
                                    Text(text = recipe.caloriesEstimate, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = VibrantOrange)
                                }
                            }
                        }
                    }

                    // Pro Chef Tip Banner
                    if (recipe.chefTip.isNotBlank()) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
                            border = BorderStroke(1.dp, BorderVibrant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = null,
                                    tint = VibrantOrange,
                                    modifier = Modifier.size(22.dp).padding(top = 2.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Chef's Secret Tip",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = VibrantOrange
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = recipe.chefTip,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextDark
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Ingredients Section with interactive checkmarks
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ingredients Checklist",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "${checkedIngredients.size}/${recipe.ingredients.size} Ready",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (checkedIngredients.size == recipe.ingredients.size) SageGreen else TextSecondary,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        recipe.ingredients.forEachIndexed { index, ingredient ->
                            val isChecked = checkedIngredients.contains(index)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isChecked) SageGreenLight.copy(alpha = 0.5f) else SurfaceWhite,
                                border = BorderStroke(1.dp, if (isChecked) SageGreen.copy(alpha = 0.4f) else BorderVibrant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (isChecked) checkedIngredients.remove(index) else checkedIngredients.add(index)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                        contentDescription = null,
                                        tint = if (isChecked) SageGreen else TextSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = ingredient,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textDecoration = if (isChecked) TextDecoration.LineThrough else TextDecoration.None,
                                        color = if (isChecked) TextSecondary else TextDark,
                                        fontWeight = if (isChecked) FontWeight.Normal else FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Step-by-Step Instructions
                    Text(
                        text = "Cooking Instructions",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        recipe.instructions.forEachIndexed { index, step ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.Top
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .background(VibrantOrange, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${index + 1}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Text(
                                    text = step,
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = TextDark,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Action Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onCookModeToggle,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("start_cook_mode_btn")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Cook Mode 👩‍🍳", fontWeight = FontWeight.Bold)
                        }

                        OutlinedButton(
                            onClick = onSaveToggle,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, BorderVibrant),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("save_recipe_modal_btn")
                        ) {
                            Icon(
                                imageVector = if (isSaved) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = null,
                                tint = if (isSaved) HeartRed else TextDark
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isSaved) "Saved ❤️" else "Save Recipe", color = TextDark, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun CookModeView(
    recipe: RecipeIdea,
    stepIndex: Int,
    onNext: () -> Unit,
    onPrev: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val totalSteps = recipe.instructions.size
    val currentStep = recipe.instructions.getOrElse(stepIndex) { "" }
    val progress = (stepIndex + 1).toFloat() / totalSteps.toFloat()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Progress header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "COOK MODE 👩‍🍳",
                    style = MaterialTheme.typography.labelSmall,
                    color = VibrantOrange,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Step ${stepIndex + 1} of $totalSteps",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
            }

            OutlinedButton(
                onClick = onExit,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderVibrant)
            ) {
                Text("Exit", fontSize = 12.sp, color = TextDark)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = VibrantOrange,
            trackColor = PeachUploadBg
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Large Step Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = PeachUploadBg),
            border = BorderStroke(1.dp, BorderVibrant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(VibrantOrange, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${stepIndex + 1}",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        text = currentStep,
                        style = MaterialTheme.typography.headlineMedium,
                        lineHeight = 32.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                }

                if (recipe.chefTip.isNotBlank() && stepIndex == totalSteps - 1) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceWhite,
                        border = BorderStroke(1.dp, BorderVibrant)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Lightbulb, contentDescription = null, tint = VibrantOrange, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Chef Tip: ${recipe.chefTip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextDark
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Navigation controls
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrev,
                enabled = stepIndex > 0,
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderVibrant)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = null, tint = TextDark)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Previous", color = TextDark)
            }

            Button(
                onClick = {
                    if (stepIndex == totalSteps - 1) {
                        onExit()
                    } else {
                        onNext()
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = VibrantOrange)
            ) {
                Text(if (stepIndex == totalSteps - 1) "Finish 🎉" else "Next Step", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.width(6.dp))
                Icon(if (stepIndex == totalSteps - 1) Icons.Default.Check else Icons.Default.ArrowForward, contentDescription = null)
            }
        }
    }
}
