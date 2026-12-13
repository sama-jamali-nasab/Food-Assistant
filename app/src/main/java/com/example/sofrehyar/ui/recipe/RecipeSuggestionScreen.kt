package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa

data class RecipeIngredientUi(
    val name: String,
    val amount: String,
    val inPantry: Boolean = true
)

data class RecipeNutritionUi(
    val calories: Int,
    val proteinG: Double,
    val fatG: Double,
    val carbsG: Double,
    val fiberG: Double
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
    val nutrition: RecipeNutritionUi? = null
)

sealed interface SuggestionUiState {
    object Loading : SuggestionUiState
    data class Success(val recipes: List<SuggestedRecipe>) : SuggestionUiState
    data class Error(val message: String) : SuggestionUiState
}

enum class SuggestionTab {
    HOME, PANTRY, CHEF, HEALTH, AI
}

private val SuggestionBackground = Color(0xFFFAF7F1)
private val SuggestionBorder = Color(0xFFF0EBE4)
private val SuggestionGreenBackground = Color(0xFFE7F5EE)
private val SuggestionGreenText = Color(0xFF21825B)
private val SuggestionWarningBackground = Color(0xFFFFF0E6)
private val SuggestionWarningText = Color(0xFFB65B23)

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
    onCancelClick: () -> Unit = onBackClick
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = SuggestionBackground
        ) { innerPadding ->
            when (state) {
                SuggestionUiState.Loading -> SuggestionLoadingContent(
                    onCancelClick = onCancelClick,
                    modifier = Modifier.padding(innerPadding)
                )

                is SuggestionUiState.Error -> SuggestionErrorContent(
                    onRetry = onRefresh,
                    message = state.message.ifBlank {
                        "کمی طول کشید و جواب نگرفتم. اینترنتت رو چک کن و دوباره امتحان کن."
                    },
                    modifier = Modifier.padding(innerPadding)
                )

                is SuggestionUiState.Success -> {
                    SuggestionContent(
                        mealType = mealType,
                        servings = servings,
                        recipes = state.recipes,
                        onRefresh = onRefresh,
                        onRecipeClick = onRecipeClick,
                        onBackClick = onBackClick,
                        modifier = Modifier.padding(innerPadding)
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
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 24.dp,
            end = 24.dp,
            top = 28.dp,
            bottom = 32.dp
        ),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF2EFE7),
                        border = BorderStroke(1.dp, Color(0xFFEDE8DC))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("➔", fontSize = 14.sp, color = PrimaryOrange)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "تغییر انتخاب‌ها",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFFF2EFE7),
                        border = BorderStroke(1.dp, Color(0xFFEDE8DC))
                    ) {
                        Text(
                            text = "${mealType.title} • ${servings.toFa()} نفر",
                            modifier = Modifier.padding(
                                horizontal = 16.dp,
                                vertical = 8.dp
                            ),
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = "${recipes.size.toFa()} تا پیشنهاد برات دارم",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start,
                    color = TextDark,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (recipes.isEmpty()) {
            item {
                Text(
                    text = "برای مواد انتخاب‌شده پیشنهادی پیدا نشد.",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 50.dp),
                    textAlign = TextAlign.Center,
                    color = TextMuted
                )
            }
        } else {
            items(
                items = recipes,
                key = { it.id }
            ) { recipe ->
                SuggestedRecipeCard(
                    recipe = recipe,
                    onClick = { onRecipeClick(recipe) }
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                OutlinedButton(
                    onClick = onRefresh,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color(0xFFE7E2DA)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = CardBg,
                        contentColor = TextMuted
                    )
                ) {
                    Text(
                        text = "↻",
                        fontSize = 22.sp,
                        color = PrimaryOrange
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = "پیشنهاد دیگه‌ای می‌خوای؟",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun SuggestedRecipeCard(
    recipe: SuggestedRecipe,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = CardBg),
        border = BorderStroke(1.dp, SuggestionBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(LightOrangeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(recipe.emoji, fontSize = 32.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = recipe.title,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                        color = TextDark,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = recipe.description,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                        color = TextMuted,
                        fontSize = 13.sp,
                        lineHeight = 21.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = "◷  ${recipe.preparationMinutes.toFa()} دقیقه  •  ${recipe.difficulty}",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            val hasEverything = recipe.missingIngredients.isEmpty()

            Surface(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = RoundedCornerShape(50),
                color = if (hasEverything) {
                    SuggestionGreenBackground
                } else {
                    SuggestionWarningBackground
                },
                border = BorderStroke(
                    1.dp,
                    if (hasEverything) Color(0xFFD7EDE1)
                    else Color(0xFFFFDEC9)
                )
            ) {
                val badgeText = if (hasEverything) {
                    "✓  همه‌ی مواد رو داری"
                } else {
                    val count = recipe.missingIngredients.size.toFa()
                    "$count ماده کم داری: ${recipe.missingIngredients.joinToString("، ")}"
                }

                Text(
                    text = badgeText,
                    modifier = Modifier.padding(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    ),
                    color = if (hasEverything) {
                        SuggestionGreenText
                    } else {
                        SuggestionWarningText
                    },
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
