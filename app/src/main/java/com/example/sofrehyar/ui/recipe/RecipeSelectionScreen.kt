package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

// پالت رنگی برای سازگاری با سایر فایل‌های بخش دستور پخت
val PrimaryOrange = SofrehColors.Rose
val LightOrangeBg = SofrehColors.RoseSoft
val TextDark = SofrehColors.Ink
val TextMuted = SofrehColors.Muted
val BorderDashedColor = SofrehColors.Peach
val CardBg = SofrehColors.Paper
val ScreenBg = SofrehColors.Canvas
val SearchBoxBg = SofrehColors.Canvas

data class PantryIngredient(
    val id: Int,
    val name: String,
    val isSelected: Boolean = false,
)

enum class MealType(val title: String, val apiValue: String) {
    BREAKFAST("صبحانه", "breakfast"),
    LUNCH("ناهار", "lunch"),
    DINNER("شام", "dinner"),
    SNACK("میان‌وعده", "snack"),
}

private fun String.normalizeFa(): String =
    replace('\u200c', ' ')
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .trim()
        .replace(Regex("\\s+"), " ")

@Composable
fun RecipeSelectionScreen(
    pantryItems: List<PantryIngredient>,
    onSuggestClick: (mealType: MealType, servings: Int, ingredients: List<PantryIngredient>) -> Unit = { _, _, _ -> },
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var selectedMeal by remember { mutableStateOf(MealType.LUNCH) }
        var servingsCount by remember { mutableIntStateOf(2) }
        var searchQuery by remember { mutableStateOf("") }

        var ingredients by remember { mutableStateOf(pantryItems) }
        LaunchedEffect(pantryItems) {
            val previousSelection = ingredients.associate { it.id to it.isSelected }
            ingredients = pantryItems.map { item ->
                item.copy(isSelected = previousSelection[item.id] ?: item.isSelected)
            }
        }

        val selectedCount = ingredients.count { it.isSelected }

        val filteredIngredients = remember(searchQuery, ingredients) {
            if (searchQuery.isBlank()) ingredients
            else {
                val normalizedQuery = searchQuery.normalizeFa()
                ingredients.filter { it.name.normalizeFa().contains(normalizedQuery, ignoreCase = true) }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // Header
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = "پیشنهاد هوشمند پخت",
                        style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
                    )
                    Text(
                        text = "امشب چی بپزم؟",
                        style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    )
                    Text(
                        text = "مواد اولیه‌ات رو انتخاب کن تا بهترین پیشنهاد پخت رو بگیری.",
                        style = SofrehText.Body.copy(color = SofrehColors.Muted),
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Meal Type Selector
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "کدوم وعده؟",
                        style = SofrehText.Caption.copy(fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        MealType.entries.forEach { meal ->
                            val isSelected = (meal == selectedMeal)
                            Surface(
                                onClick = { selectedMeal = meal },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp),
                                shape = RoundedCornerShape(50),
                                color = if (isSelected) SofrehColors.Ink else SofrehColors.Paper,
                                border = if (isSelected) null else BorderStroke(1.dp, SofrehColors.Hairline),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = meal.title,
                                        style = SofrehText.Caption.copy(
                                            fontSize = 12.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) SofrehColors.Paper else SofrehColors.Ink,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Servings Stepper Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SofrehColors.RoseSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.Group, null, tint = SofrehColors.Rose, modifier = Modifier.size(20.dp))
                            }
                            Column {
                                Text("تعداد نفرات", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                Text("تنظیم مقدار مواد اولیه", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                onClick = { servingsCount++ },
                                shape = CircleShape,
                                color = SofrehColors.Rose,
                                modifier = Modifier.size(32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Add, null, tint = SofrehColors.Ink, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(servingsCount.toFa(), style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            Surface(
                                onClick = { if (servingsCount > 1) servingsCount-- },
                                shape = CircleShape,
                                color = SofrehColors.Canvas,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                                modifier = Modifier.size(32.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Remove, null, tint = SofrehColors.Ink, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Ingredients List Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(20.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                    ) {
                        // Search Box
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp),
                            shape = RoundedCornerShape(50),
                            color = SofrehColors.Canvas,
                            border = BorderStroke(1.dp, SofrehColors.Hairline),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Default.Search, null, tint = SofrehColors.Muted, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "جستجو در مواد اولیه...",
                                            style = SofrehText.FieldPlaceholder.copy(fontSize = 12.sp),
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        textStyle = TextStyle(fontSize = 13.sp, color = SofrehColors.Ink, textAlign = TextAlign.Start),
                                        cursorBrush = SolidColor(SofrehColors.Ink),
                                        singleLine = true,
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "پاک کردن جستجو",
                                        tint = SofrehColors.Muted,
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clickable { searchQuery = "" },
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        if (filteredIngredients.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                Text(
                                    text = "ماده‌ای با این نام یافت نشد.",
                                    style = SofrehText.Body.copy(color = SofrehColors.Muted),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                contentPadding = PaddingValues(bottom = 90.dp),
                            ) {
                                items(filteredIngredients, key = { it.id }) { item ->
                                    IngredientRow(
                                        item = item,
                                        onToggle = {
                                            ingredients = ingredients.map {
                                                if (it.id == item.id) it.copy(isSelected = !it.isSelected) else it
                                            }
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Bottom CTA Button
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(SofrehColors.Canvas.copy(alpha = 0.95f))
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .navigationBarsPadding(),
            ) {
                Surface(
                    onClick = {
                        val selectedList = ingredients.filter { it.isSelected }
                        onSuggestClick(selectedMeal, servingsCount, selectedList)
                    },
                    enabled = selectedCount > 0,
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Rose,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = SofrehColors.Rose.copy(alpha = 0.55f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = "پیشنهاد غذا با ${selectedCount.toFa()} ماده (${servingsCount.toFa()} نفر)",
                            style = SofrehText.Button,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IngredientRow(item: PantryIngredient, onToggle: () -> Unit) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(12.dp),
        color = if (item.isSelected) SofrehColors.RoseSoft else Color.Transparent,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        color = if (item.isSelected) SofrehColors.Rose else SofrehColors.Paper,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .border(
                        border = if (item.isSelected) BorderStroke(0.dp, Color.Transparent) else BorderStroke(1.dp, SofrehColors.Hairline),
                        shape = RoundedCornerShape(6.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (item.isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = SofrehColors.Ink,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            Text(
                text = item.name,
                style = SofrehText.FieldInput.copy(
                    fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = SofrehColors.Ink,
                ),
            )
        }
    }
}