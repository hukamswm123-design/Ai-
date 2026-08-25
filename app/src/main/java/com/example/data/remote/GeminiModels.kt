package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GeminiGenerateRequest(
    val contents: List<GeminiContent>,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null,
    val inlineData: GeminiInlineData? = null
)

@JsonClass(generateAdapter = true)
data class GeminiInlineData(
    val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null,
    val topP: Float? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiGenerateResponse(
    val candidates: List<GeminiCandidate>? = null,
    val error: GeminiErrorDetails? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContentResponse? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContentResponse(
    val parts: List<GeminiPartResponse>? = null
)

@JsonClass(generateAdapter = true)
data class GeminiPartResponse(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiErrorDetails(
    val code: Int? = null,
    val message: String? = null,
    val status: String? = null
)

// DTOs for parsed responses
@JsonClass(generateAdapter = true)
data class DetectedIngredientsResponse(
    val ingredients: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RecipeItemDto(
    val title: String = "",
    val description: String = "",
    val cookingTime: String = "",
    val difficulty: String = "Easy",
    val caloriesEstimate: String = "",
    val servings: String = "2 servings",
    val matchPercentage: Int = 90,
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val chefTip: String = "",
    val dietaryTags: List<String> = emptyList()
)

@JsonClass(generateAdapter = true)
data class RecipesListDto(
    val recipes: List<RecipeItemDto> = emptyList()
)
