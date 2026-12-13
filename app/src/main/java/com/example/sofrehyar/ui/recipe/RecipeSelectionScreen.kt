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
import androidx.compose.ui.draw.clip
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

// پالت رنگی اختصاصی
val PrimaryOrange = Color(0xFFF05D0E)
val LightOrangeBg = Color(0xFFFFF3EC)
val TextDark = Color(0xFF222222)
val TextMuted = Color(0xFF757575)
val BorderDashedColor = Color(0xFFFFCCAA)
val CardBg = Color(0xFFFFFFFF)
val ScreenBg = Color(0xFFFAFAFA)
val SearchBoxBg = Color(0xFFF3F1EC)

data class PantryIngredient(
    val id: Int,
    val name: String,
    val isSelected: Boolean = false
)

enum class MealType(val title: String, val apiValue: String) {
    BREAKFAST("صبحانه", "breakfast"),
    LUNCH("ناهار", "lunch"),
    DINNER("شام", "dinner"),
    SNACK("میان‌وعده", "snack")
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
    onSuggestClick: (mealType: MealType, servings: Int, ingredients: List<PantryIngredient>) -> Unit = { _, _, _ -> }
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var selectedMeal by remember { mutableStateOf(MealType.LUNCH) }
        var servingsCount by remember { mutableIntStateOf(2) }
        var searchQuery by remember { mutableStateOf("") }

        // مواد از انبار واقعی کاربر می‌آید؛ وضعیت انتخاب اقلام قبلی هنگام به‌روزرسانی حفظ می‌شود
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

        Scaffold(
            containerColor = ScreenBg,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    Button(
                        enabled = selectedCount > 0,
                        onClick = {
                            val selectedList = ingredients.filter { it.isSelected }
                            onSuggestClick(selectedMeal, servingsCount, selectedList)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryOrange),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
                    ) {
                        Text(
                            text = "پیشنهاد غذا با ${selectedCount.toFa()} ماده (${servingsCount.toFa()} نفر)",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "امشب چی بپزیم؟",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextDark
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "مواد اولیه‌ات رو انتخاب کن تا بهترین پیشنهاد پخت را دریافت کنی.",
                    fontSize = 13.sp,
                    color = TextMuted,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // بخش انتخاب وعده
                Text(
                    text = "کدوم وعده؟",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextDark,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MealType.entries.forEach { meal ->
                        val isSelected = (meal == selectedMeal)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (isSelected) PrimaryOrange else Color.White)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) PrimaryOrange else Color(0xFFEEEEEE),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedMeal = meal },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = meal.title,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextDark
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // بخش تعداد نفرات (در RTL: عنوان سمت راست و دکمه‌ها سمت چپ)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(LightOrangeBg),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Outlined.Group, null, tint = PrimaryOrange, modifier = Modifier.size(22.dp))
                            }
                            Column(horizontalAlignment = Alignment.Start) {
                                Text("تعداد نفرات", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                Text("تنظیم مقدار مواد اولیه", fontSize = 11.sp, color = TextMuted)
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(PrimaryOrange)
                                    .clickable { servingsCount++ },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Text(servingsCount.toFa(), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF5F5F5))
                                    .clickable { if (servingsCount > 1) servingsCount-- },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Remove, null, tint = TextDark, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // لیست مواد غذایی
                Card(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = CardBg),
                    border = BorderStroke(1.5.dp, BorderDashedColor)
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        // نوار جستجو
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(SearchBoxBg)
                                .padding(horizontal = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Search, null, tint = Color.Gray, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(modifier = Modifier.weight(1f)) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "جستجو در مواد اولیه...",
                                            fontSize = 13.sp,
                                            color = TextMuted
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = { searchQuery = it },
                                        modifier = Modifier.fillMaxWidth(),
                                        textStyle = TextStyle(fontSize = 13.sp, color = TextDark, textAlign = TextAlign.Start),
                                        cursorBrush = SolidColor(PrimaryOrange),
                                        singleLine = true
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "پاک کردن جستجو",
                                        tint = Color.Gray,
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clickable { searchQuery = "" }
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
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Text(
                                    text = "ماده‌ای با این نام یافت نشد.",
                                    fontSize = 13.sp,
                                    color = TextMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filteredIngredients, key = { it.id }) { item ->
                                    IngredientRow(item = item, onToggle = {
                                        ingredients = ingredients.map {
                                            if (it.id == item.id) it.copy(isSelected = !it.isSelected) else it
                                        }
                                    })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IngredientRow(item: PantryIngredient, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle() }
            .padding(vertical = 6.dp, horizontal = 4.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (item.isSelected) PrimaryOrange else Color.Transparent)
                .border(1.5.dp, if (item.isSelected) PrimaryOrange else Color(0xFFDDDCDD), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            if (item.isSelected) Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = item.name,
            fontSize = 14.sp,
            color = if (item.isSelected) TextDark else TextMuted,
            textAlign = TextAlign.Start,
            modifier = Modifier.weight(1f)
        )
    }
}
