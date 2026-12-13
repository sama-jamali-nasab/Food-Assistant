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

private val OvBackground = Color(0xFFF9F7F3)
private val OvText = Color(0xFF1C1917)
private val OvMuted = Color(0xFF78716C)
private val OvBorder = Color(0xFFEFEAE3)
private val OvOrange = Color(0xFFEA580C)
private val OvGreen = Color(0xFF16A34A)
private val OvChipBg = Color(0xFFF1EEE8)

private data class Nutrient(val label: String, val value: String, val highlight: Boolean = false)
private data class IngredientLine(val name: String, val amount: String, val missing: Boolean = false)
private data class RecipeOverview(
    val subtitle: String,
    val nutrition: List<Nutrient>,
    val ingredients: List<IngredientLine>,
    val steps: List<String>
)

/**
 * صفحه‌ی خلاصه‌ی دستور پخت (قبل از شروع آشپزی).
 * onStartCooking → صفحه‌ی «مراحل پخت پیوسته» (RecipeDetailScreen)
 */
@Composable
fun RecipeOverviewScreen(
    recipe: SuggestedRecipe,
    servings: Int,
    onBackClick: () -> Unit,
    onStartCooking: () -> Unit,
    onViewShortages: () -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val overview = remember(recipe) { overviewFor(recipe) }
        var bookmarked by remember { mutableStateOf(false) }

        Scaffold(
            containerColor = OvBackground,
            bottomBar = {
                Surface(color = OvBackground) {
                    Button(
                        onClick = onStartCooking,
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                            .height(60.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OvOrange, contentColor = Color.White)
                    ) {
                        Text("شروع آشپزی", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null)
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp)
                    .padding(top = 12.dp, bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // نوار بالا
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("دستور پخت", color = OvText, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CircleIconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت", tint = OvText)
                        }
                        CircleIconButton(onClick = { bookmarked = !bookmarked }) {
                            Icon(
                                imageVector = if (bookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                contentDescription = "ذخیره",
                                tint = OvText
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // آیکون بزرگ
                Surface(
                    modifier = Modifier.size(116.dp),
                    shape = RoundedCornerShape(34.dp),
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Box(Modifier.padding(8.dp)) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color(0xFFFDEBDD)),
                            contentAlignment = Alignment.Center
                        ) {
                            CenteredEmoji(recipe.emoji, 48.sp)
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = recipe.title,
                    color = OvText,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center,
                    lineHeight = 38.sp
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = overview.subtitle,
                    color = OvMuted,
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )

                Spacer(Modifier.height(16.dp))
                InfoChip(
                    minutes = recipe.preparationMinutes,
                    servings = if (recipe.servings > 0) recipe.servings else servings,
                    difficulty = recipe.difficulty
                )

                Spacer(Modifier.height(12.dp))
                PantryBadge(
                    missingCount = recipe.missingIngredients.size,
                    onClick = if (recipe.missingIngredients.isNotEmpty()) onViewShortages else null
                )

                if (overview.nutrition.isNotEmpty()) {
                    Spacer(Modifier.height(24.dp))
                    NutritionCard(overview.nutrition)
                }

                if (overview.ingredients.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    SectionHeader("مواد لازم", "${overview.ingredients.size.toFa()} قلم")
                    Spacer(Modifier.height(12.dp))
                    IngredientsCard(overview.ingredients)
                }

                if (overview.steps.isNotEmpty()) {
                    Spacer(Modifier.height(28.dp))
                    SectionHeader("مراحل پخت", "${overview.steps.size.toFa()} مرحله")
                    Spacer(Modifier.height(12.dp))
                    StepsCard(overview.steps)
                }
            }
        }
    }
}

@Composable
private fun CircleIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        IconButton(onClick = onClick) { content() }
    }
}

@Composable
private fun InfoChip(minutes: Int, servings: Int, difficulty: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White,
        border = BorderStroke(1.dp, OvBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Outlined.Timer, contentDescription = null, tint = OvOrange, modifier = Modifier.size(18.dp))
            Text("${minutes.toFa()} دقیقه", color = OvText, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
            Dot()
            Text("${servings.toFa()} نفر", color = OvText, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
            Dot()
            Text(difficulty, color = OvText, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, softWrap = false)
        }
    }
}

@Composable
private fun Dot() {
    Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFD6D3D1)))
}

@Composable
private fun PantryBadge(missingCount: Int, onClick: (() -> Unit)? = null) {
    val allIn = missingCount == 0
    val bg = if (allIn) Color(0xFFE6F6EC) else Color(0xFFFFF0E6)
    val fg = if (allIn) OvGreen else Color(0xFFB65B23)
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (allIn) "همه‌ی مواد رو در انبارت داری" else "${missingCount.toFa()} ماده رو باید بخری",
                color = fg,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                softWrap = false
            )
            Icon(
                imageVector = if (allIn) Icons.Filled.Check else Icons.Outlined.ShoppingCart,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun NutritionCard(items: List<Nutrient>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OvBorder),
        shadowElevation = 1.dp
    ) {
        Column(Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.LocalFireDepartment, contentDescription = null, tint = OvOrange, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Text("ارزش غذایی و ماکروها", color = OvText, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("هر پرس", color = OvMuted, fontSize = 12.sp)
            }
            Spacer(Modifier.height(16.dp))
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFFF8F6F2),
                border = BorderStroke(1.dp, OvBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min)
                        .padding(vertical = 14.dp)
                ) {
                    items.forEachIndexed { index, n ->
                        if (index > 0) {
                            Box(Modifier.width(1.dp).fillMaxHeight().background(OvBorder))
                        }
                        Column(
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                n.value,
                                color = if (n.highlight) OvGreen else OvText,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(n.label, color = OvMuted, fontSize = 11.sp, textAlign = TextAlign.Center, lineHeight = 16.sp)
                        }
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                text = "به‌ازای هر نفر • مقادیر تقریبی هستند",
                color = OvMuted,
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun SectionHeader(title: String, badge: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, color = OvText, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Surface(shape = RoundedCornerShape(50), color = OvChipBg) {
            Text(
                badge,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                color = OvMuted,
                fontSize = 12.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun IngredientsCard(items: List<IngredientLine>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OvBorder),
        shadowElevation = 1.dp
    ) {
        Column {
            items.forEachIndexed { index, item ->
                if (index > 0) Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFFF3F0EA)))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        Modifier.size(10.dp).clip(CircleShape)
                            .background(if (item.missing) OvOrange else OvGreen)
                    )
                    Text(
                        item.name,
                        modifier = Modifier.weight(1f),
                        color = OvText,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Surface(shape = RoundedCornerShape(12.dp), color = OvChipBg) {
                        Text(
                            item.amount,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = OvMuted,
                            fontSize = 12.sp,
                            maxLines = 1,
                            softWrap = false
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
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, OvBorder),
        shadowElevation = 1.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            steps.forEachIndexed { index, text ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        modifier = Modifier.size(34.dp),
                        shape = CircleShape,
                        color = Color(0xFFFFE9DD)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text((index + 1).toFa(), color = OvOrange, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Text(
                        text,
                        modifier = Modifier.weight(1f),
                        color = OvText,
                        fontSize = 15.sp,
                        lineHeight = 26.sp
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
            Nutrient("پروتئین (g)", n.proteinG.toFa(), highlight = true),
            Nutrient("چربی (g)", n.fatG.toFa()),
            Nutrient("کربوهیدرات (g)", n.carbsG.toFa()),
            Nutrient("فیبر (g)", n.fiberG.toFa())
        )
    } ?: emptyList()

    val ingredientLines = if (recipe.ingredients.isNotEmpty()) {
        recipe.ingredients.map { ing ->
            IngredientLine(
                name = ing.name,
                amount = ing.amount,
                missing = !ing.inPantry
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
            "غذا را در ظرف مناسب بکشید و گرم سرو کنید."
        )
    }

    return RecipeOverview(
        subtitle = recipe.description,
        nutrition = nutritionItems,
        ingredients = ingredientLines,
        steps = steps
    )
}
