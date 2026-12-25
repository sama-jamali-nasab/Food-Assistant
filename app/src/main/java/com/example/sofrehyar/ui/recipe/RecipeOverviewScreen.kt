package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

private data class Nutrient(val label: String, val value: String, val highlight: Boolean = false)
private data class IngredientLine(val name: String, val amount: String, val missing: Boolean = false)
private data class RecipeOverview(
    val subtitle: String,
    val nutrition: List<Nutrient>,
    val ingredients: List<IngredientLine>,
    val steps: List<String>,
)

@Composable
fun RecipeOverviewScreen(
    recipe: SuggestedRecipe,
    servings: Int,
    onBackClick: () -> Unit,
    onStartCooking: () -> Unit,
    onViewShortages: () -> Unit = {},
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val overview = remember(recipe) { overviewFor(recipe) }
        var bookmarked by remember { mutableStateOf(false) }

        Scaffold(
            containerColor = SofrehColors.Canvas,
            bottomBar = {
                Surface(color = SofrehColors.Canvas) {
                    Button(
                        onClick = onStartCooking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = SofrehColors.Rose, contentColor = SofrehColors.Ink),
                    ) {
                        Text("شروع آشپزی", style = SofrehText.Button)
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SofrehColors.Ink)
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Top Bar
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("دستور پخت", style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CircleIconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = SofrehColors.Ink)
                        }
                        CircleIconButton(onClick = { bookmarked = !bookmarked }) {
                            Icon(
                                imageVector = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "ذخیره",
                                tint = SofrehColors.Ink,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Emoji Thumbnail
                Surface(
                    modifier = Modifier.size(100.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = SofrehColors.Paper,
                    shadowElevation = 2.dp,
                ) {
                    Box(Modifier.padding(6.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(22.dp))
                                .background(SofrehColors.RoseSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            CenteredEmoji(recipe.emoji, 42.sp)
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                Text(
                    text = recipe.title,
                    style = SofrehText.Title.copy(fontSize = 24.sp, fontWeight = FontWeight.ExtraBold),
                    textAlign = TextAlign.Center,
                    lineHeight = 34.sp,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = overview.subtitle,
                    style = SofrehText.Body.copy(color = SofrehColors.Muted),
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(14.dp))
                InfoChip(
                    minutes = recipe.preparationMinutes,
                    servings = if (recipe.servings > 0) recipe.servings else servings,
                    difficulty = recipe.difficulty,
                )

                Spacer(Modifier.height(12.dp))
                PantryBadge(
                    missingCount = recipe.missingIngredients.size,
                    onClick = if (recipe.missingIngredients.isNotEmpty()) onViewShortages else null,
                )

                if (overview.nutrition.isNotEmpty()) {
                    Spacer(Modifier.height(20.dp))
                    NutritionCard(overview.nutrition)
                }

                if (overview.ingredients.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    SectionHeader("مواد لازم", "${overview.ingredients.size.toFa()} قلم")
                    Spacer(Modifier.height(10.dp))
                    IngredientsCard(overview.ingredients)
                }

                if (overview.steps.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    SectionHeader("مراحل پخت", "${overview.steps.size.toFa()} مرحله")
                    Spacer(Modifier.height(10.dp))
                    StepsCard(overview.steps)
                }
            }
        }
    }
}

@Composable
private fun CircleIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.size(44.dp),
        shape = CircleShape,
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
        shadowElevation = 2.dp,
    ) {
        IconButton(onClick = onClick) { content() }
    }
}

@Composable
private fun InfoChip(minutes: Int, servings: Int, difficulty: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Outlined.Timer, contentDescription = null, tint = SofrehColors.Rose, modifier = Modifier.size(16.dp))
            Text("${minutes.toFa()} دقیقه", style = SofrehText.Caption.copy(fontWeight = FontWeight.Medium, color = SofrehColors.Ink))
            Dot()
            Text("${servings.toFa()} نفر", style = SofrehText.Caption.copy(fontWeight = FontWeight.Medium, color = SofrehColors.Ink))
            Dot()
            Text(difficulty, style = SofrehText.Caption.copy(fontWeight = FontWeight.Medium, color = SofrehColors.Ink))
        }
    }
}

@Composable
private fun Dot() {
    Box(Modifier.size(4.dp).clip(CircleShape).background(SofrehColors.Hairline))
}

@Composable
private fun PantryBadge(missingCount: Int, onClick: (() -> Unit)? = null) {
    val allIn = missingCount == 0
    val bg = if (allIn) SofrehColors.SageSoft else SofrehColors.RoseSoft
    val fg = if (allIn) Color(0xFF1E7E4A) else SofrehColors.Ink
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = if (allIn) "همه‌ی مواد رو در انبارت داری" else "${missingCount.toFa()} ماده رو باید بخری",
                style = SofrehText.Caption.copy(fontWeight = FontWeight.Bold, color = fg),
            )
            Icon(
                imageVector = if (allIn) Icons.Filled.Check else Icons.Outlined.ShoppingCart,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun NutritionCard(items: List<Nutrient>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
        shadowElevation = 2.dp,
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = SofrehColors.Rose, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("ارزش غذایی و ماکروها", style = SofrehText.Title.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                Text("هر پرس", style = SofrehText.Caption)
            }
            Spacer(Modifier.height(14.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SofrehColors.Canvas,
                border = BorderStroke(1.dp, SofrehColors.Hairline),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(vertical = 12.dp),
                ) {
                    items.forEachIndexed { index, n ->
                        if (index > 0) {
                            Box(Modifier.width(1.dp).fillMaxHeight().background(SofrehColors.Hairline))
                        }
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                n.value,
                                style = SofrehText.Title.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (n.highlight) Color(0xFF1E7E4A) else SofrehColors.Ink,
                                ),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(n.label, style = SofrehText.Caption.copy(fontSize = 10.sp), textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, badge: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(50), color = SofrehColors.Paper, border = BorderStroke(1.dp, SofrehColors.Hairline)) {
            Text(
                badge,
                style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun IngredientsCard(items: List<IngredientLine>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
        shadowElevation = 2.dp,
    ) {
        Column {
            items.forEachIndexed { index, item ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(SofrehColors.Hairline))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        Modifier.size(8.dp).clip(CircleShape)
                            .background(if (item.missing) SofrehColors.Rose else Color(0xFF1E7E4A)),
                    )
                    Text(
                        item.name,
                        style = SofrehText.FieldInput.copy(fontWeight = FontWeight.Medium),
                        modifier = Modifier.weight(1f),
                    )
                    Surface(shape = RoundedCornerShape(50), color = SofrehColors.Canvas) {
                        Text(
                            item.amount,
                            style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StepsCard(steps: List<String>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
        shadowElevation = 2.dp,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            steps.forEachIndexed { index, text ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Surface(
                        modifier = Modifier.size(28.dp),
                        shape = CircleShape,
                        color = SofrehColors.RoseSoft,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text((index + 1).toFa(), style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        }
                    }
                    Text(
                        text,
                        style = SofrehText.Body.copy(fontSize = 14.sp, lineHeight = 24.sp),
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private fun overviewFor(recipe: SuggestedRecipe): RecipeOverview {
    val nutritionItems = recipe.nutrition?.let { n ->
        listOf(
            Nutrient("کالری", n.calories.toFa()),
            Nutrient("پروتئین", n.proteinG.toFa(), highlight = true),
            Nutrient("چربی", n.fatG.toFa()),
            Nutrient("کربوهیدرات", n.carbsG.toFa()),
            Nutrient("فیبر", n.fiberG.toFa()),
        )
    } ?: emptyList()

    val ingredientLines = if (recipe.ingredients.isNotEmpty()) {
        recipe.ingredients.map { ing ->
            IngredientLine(
                name = ing.name,
                amount = ing.amount,
                missing = !ing.inPantry,
            )
        }
    } else {
        recipe.uses.map { IngredientLine(name = it, amount = "موجود", missing = false) } +
            recipe.missingIngredients.map { IngredientLine(name = it, amount = "نیاز به تهیه", missing = true) }
    }

    val steps = recipe.steps.ifEmpty {
        listOf(
            "مواد لازم را آماده و خرد کنید.",
            "مواد را به ترتیب در قابلمه یا تابه بپزید.",
            "غذا را در ظرف مناسب بکشید و گرم سرو کنید.",
        )
    }

    return RecipeOverview(
        subtitle = recipe.description,
        nutrition = nutritionItems,
        ingredients = ingredientLines,
        steps = steps,
    )
}