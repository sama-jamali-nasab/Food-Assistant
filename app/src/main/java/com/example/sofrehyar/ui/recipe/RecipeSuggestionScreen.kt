package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

data class RecipeIngredientUi(
    val name: String,
    val amount: String,
    val inPantry: Boolean = true,
)

data class RecipeNutritionUi(
    val calories: Int,
    val proteinG: Double,
    val fatG: Double,
    val carbsG: Double,
    val fiberG: Double,
)

data class SuggestedRecipe(
    val id: String,
    val serverId: Long? = null,
    val title: String,
    val description: String,
    val preparationMinutes: Int,
    val difficulty: String,
    val emoji: String = "🍽️",
    val servings: Int = 2,
    val ingredients: List<RecipeIngredientUi> = emptyList(),
    val uses: List<String> = emptyList(),
    val missingIngredients: List<String> = emptyList(),
    val steps: List<String> = emptyList(),
    val nutrition: RecipeNutritionUi? = null,
)

sealed interface SuggestionUiState {
    object Loading : SuggestionUiState
    data class Success(val recipes: List<SuggestedRecipe>) : SuggestionUiState
    data class Error(val message: String) : SuggestionUiState
}

enum class SuggestionTab {
    HOME, PANTRY, CHEF, HEALTH, AI
}

@Composable
fun RecipeSuggestionScreen(
    mealType: MealType,
    servings: Int,
    state: SuggestionUiState,
    onRefresh: () -> Unit,
    onRecipeClick: (SuggestedRecipe) -> Unit,
    onTabClick: (SuggestionTab) -> Unit = {},
    onBackClick: () -> Unit = {},
    showBottomBar: Boolean = false,
    onCancelClick: () -> Unit = onBackClick,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding(),
        ) {
            when (state) {
                SuggestionUiState.Loading -> SuggestionLoadingContent(
                    onCancelClick = onCancelClick,
                    modifier = Modifier.fillMaxSize(),
                )

                is SuggestionUiState.Error -> SuggestionErrorContent(
                    onRetry = onRefresh,
                    message = state.message.ifBlank {
                        "کمی طول کشید و جواب نگرفتم. اینترنتت رو چک کن و دوباره امتحان کن."
                    },
                    modifier = Modifier.fillMaxSize(),
                )

                is SuggestionUiState.Success -> {
                    SuggestionContent(
                        mealType = mealType,
                        servings = servings,
                        recipes = state.recipes,
                        onRefresh = onRefresh,
                        onRecipeClick = onRecipeClick,
                        onBackClick = onBackClick,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestionContent(
    mealType: MealType,
    servings: Int,
    recipes: List<SuggestedRecipe>,
    onRefresh: () -> Unit,
    onRecipeClick: (SuggestedRecipe) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = 120.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                        modifier = Modifier
                            .size(36.dp)
                            .shadow(2.dp, CircleShape),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                contentDescription = "بازگشت",
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Text(
                            text = "${mealType.title} • ${servings.toFa()} نفر",
                            style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Muted),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "آماده برای آشپزی",
                        style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
                    )
                    Text(
                        text = "${recipes.size.toFa()} تا پیشنهاد برات دارم",
                        style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    )
                }
            }
        }

        if (recipes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 50.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "برای مواد انتخاب‌شده پیشنهادی پیدا نشد.",
                        style = SofrehText.Body.copy(color = SofrehColors.Muted),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            items(
                items = recipes,
                key = { it.id },
            ) { recipe ->
                SuggestedRecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe) },
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                Surface(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(50),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                    modifier = Modifier.shadow(2.dp, RoundedCornerShape(50)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(text = "↻", fontSize = 16.sp, color = SofrehColors.Rose, fontWeight = FontWeight.Bold)
                        Text(
                            text = "پیشنهاد دیگه‌ای می‌خوای؟",
                            style = SofrehText.Caption.copy(fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestedRecipeCard(
    recipe: SuggestedRecipe,
    onClick: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color(0x143E2E28))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(SofrehColors.RoseSoft),
                contentAlignment = Alignment.Center,
            ) {
                Text(recipe.emoji, fontSize = 32.sp)
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = recipe.title,
                    style = SofrehText.Title.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                Text(
                    text = recipe.description,
                    style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Muted),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )

                Spacer(Modifier.height(2.dp))

                val hasEverything = recipe.missingIngredients.isEmpty()
                val badgeText = if (hasEverything) {
                    "✓ همه‌ی مواد رو داری"
                } else {
                    val count = recipe.missingIngredients.size.toFa()
                    "$count ماده کم داری"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${recipe.preparationMinutes.toFa()} دقیقه  •  ${recipe.difficulty}",
                        style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                    )

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (hasEverything) SofrehColors.SageSoft else SofrehColors.RoseSoft,
                    ) {
                        Text(
                            text = badgeText,
                            style = SofrehText.Caption.copy(
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SofrehColors.Ink,
                            ),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
            }
        }
    }
}