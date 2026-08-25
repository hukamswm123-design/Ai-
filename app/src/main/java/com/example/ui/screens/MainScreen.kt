package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.AppTab
import com.example.ui.FridgeChefViewModel
import com.example.ui.components.RecipeDetailModal
import com.example.ui.theme.BackgroundVibrant
import com.example.ui.theme.BorderVibrant
import com.example.ui.theme.HeartRed
import com.example.ui.theme.PeachActiveBg
import com.example.ui.theme.PeachUploadBg
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMutedNav
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange
import com.example.ui.theme.WarmAccentOrange

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: FridgeChefViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val savedRecipes by viewModel.savedRecipes.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.infoMessage, uiState.errorMessage) {
        val msg = uiState.infoMessage ?: uiState.errorMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(
                message = msg,
                duration = SnackbarDuration.Short
            )
            viewModel.dismissMessage()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BackgroundVibrant,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(PeachUploadBg)
                                .border(1.dp, BorderVibrant, CircleShape)
                                .padding(2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Kitchen,
                                contentDescription = null,
                                tint = VibrantOrange,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "AI Fridge Chef",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = TextDark
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = PeachUploadBg
                                ) {
                                    Text(
                                        text = "AI v3.5",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VibrantOrange,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "Multimodal Recipe Creator",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = BackgroundVibrant
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = SurfaceWhite,
                tonalElevation = 4.dp,
                modifier = Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .border(BorderStroke(1.dp, BorderVibrant))
                    .testTag("main_bottom_nav")
            ) {
                NavigationBarItem(
                    selected = uiState.currentTab == AppTab.CHEF_STUDIO,
                    onClick = { viewModel.setTab(AppTab.CHEF_STUDIO) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = "Chef Studio"
                        )
                    },
                    label = {
                        Text(
                            "Chef Studio",
                            fontWeight = if (uiState.currentTab == AppTab.CHEF_STUDIO) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VibrantOrange,
                        selectedTextColor = VibrantOrange,
                        unselectedIconColor = TextMutedNav,
                        unselectedTextColor = TextMutedNav,
                        indicatorColor = PeachUploadBg
                    ),
                    modifier = Modifier.testTag("nav_tab_studio")
                )

                NavigationBarItem(
                    selected = uiState.currentTab == AppTab.SAVED_RECIPES,
                    onClick = { viewModel.setTab(AppTab.SAVED_RECIPES) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (savedRecipes.isNotEmpty()) {
                                    Badge(
                                        containerColor = VibrantOrange,
                                        contentColor = Color.White
                                    ) {
                                        Text("${savedRecipes.size}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (uiState.currentTab == AppTab.SAVED_RECIPES) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Saved Recipes"
                            )
                        }
                    },
                    label = {
                        Text(
                            "Saved Book",
                            fontWeight = if (uiState.currentTab == AppTab.SAVED_RECIPES) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = VibrantOrange,
                        selectedTextColor = VibrantOrange,
                        unselectedIconColor = TextMutedNav,
                        unselectedTextColor = TextMutedNav,
                        indicatorColor = PeachUploadBg
                    ),
                    modifier = Modifier.testTag("nav_tab_saved")
                )
            }
        },
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(16.dp)
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BackgroundVibrant)
        ) {
            Crossfade(
                targetState = uiState.currentTab,
                label = "TabTransition"
            ) { tab ->
                when (tab) {
                    AppTab.CHEF_STUDIO -> {
                        ScannerScreen(
                            uiState = uiState,
                            savedRecipes = savedRecipes,
                            viewModel = viewModel
                        )
                    }
                    AppTab.SAVED_RECIPES -> {
                        SavedRecipesScreen(
                            uiState = uiState,
                            savedRecipes = savedRecipes,
                            viewModel = viewModel
                        )
                    }
                }
            }

            // Recipe Detail Sheet
            uiState.activeRecipeDetail?.let { activeRecipe ->
                val isSaved = savedRecipes.any { it.title.equals(activeRecipe.title, ignoreCase = true) }
                RecipeDetailModal(
                    recipe = activeRecipe,
                    isSaved = isSaved,
                    isCookMode = uiState.isCookModeActive,
                    cookStepIndex = uiState.cookModeStepIndex,
                    onCookModeToggle = { viewModel.toggleCookMode() },
                    onNextCookStep = { maxSteps -> viewModel.nextCookStep(maxSteps) },
                    onPrevCookStep = { viewModel.prevCookStep() },
                    onSaveToggle = { viewModel.toggleSaveRecipe(activeRecipe, isSaved) },
                    onDismiss = { viewModel.closeRecipeDetail() }
                )
            }
        }
    }
}
