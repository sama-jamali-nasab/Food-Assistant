package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

data class VisualIngredient(
    val id: String,
    val name: String,
    val iconName: String,
    val isSelected: Boolean = false,
)

@Composable
fun CookIngredientsScreen(
    initialIngredients: List<VisualIngredient> = emptyList(),
    onBackClick: () -> Unit = {},
    onApply: (List<VisualIngredient>) -> Unit = {},
) {
    var ingredients by remember {
        mutableStateOf(
            initialIngredients.ifEmpty {
                listOf(
                    VisualIngredient("milk", "شیر", "local_drink", true),
                    VisualIngredient("chicken", "مرغ", "set_meal", true),
                    VisualIngredient("egg", "تخم‌مرغ", "egg", true),
                    VisualIngredient("tomato", "گوجه‌فرنگی", "nutrition", true),
                    VisualIngredient("yogurt", "ماست", "icecream", false),
                    VisualIngredient("rice", "برنج", "rice_bowl", false),
                    VisualIngredient("mushroom", "قارچ", "eco", false),
                    VisualIngredient("spinach", "اسفناج", "spa", false),
                    VisualIngredient("avocado", "آووکادو", "psychiatry", false),
                    VisualIngredient("pasta", "پاستا", "ramen_dining", false),
                    VisualIngredient("potato", "سیب‌زمینی", "bakery_dining", false),
                    VisualIngredient("cheese", "پنیر", "breakfast_dining", false),
                    VisualIngredient("onion", "پیاز", "emoji_nature", false),
                    VisualIngredient("carrot", "هویج", "grass", false),
                    VisualIngredient("fish", "ماهی", "phishing", false),
                    VisualIngredient("bread", "نان", "bakery_dining", false),
                )
            },
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    val selectedItems = ingredients.filter { it.isSelected }

    val filteredIngredients = remember(searchQuery, ingredients) {
        if (searchQuery.isBlank()) ingredients
        else ingredients.filter { it.name.contains(searchQuery.trim(), ignoreCase = true) }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = SofrehColors.Canvas,
            bottomBar = {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp)
                            .navigationBarsPadding(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            onClick = {
                                ingredients = ingredients.map { it.copy(isSelected = false) }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(50),
                            color = SofrehColors.Canvas,
                            border = BorderStroke(1.dp, SofrehColors.Hairline),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "پاک کردن همه",
                                    style = SofrehText.Button.copy(fontSize = 13.sp, color = SofrehColors.Ink, fontWeight = FontWeight.Medium),
                                )
                            }
                        }

                        Surface(
                            onClick = { onApply(ingredients) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .shadow(6.dp, RoundedCornerShape(50), spotColor = SofrehColors.Rose.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(50),
                            color = SofrehColors.Rose,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "تأیید انتخاب (${selectedItems.size.toFa()})",
                                    style = SofrehText.Button.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Spacer(Modifier.height(8.dp))

                // Contextual Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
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
                        Column {
                            Text(
                                text = "انتخاب مواد اولیه",
                                style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                            Text(
                                text = "از بین اقلام انبار و مواد پرکاربرد",
                                style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .background(SofrehColors.RoseSoft, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = "${selectedItems.size.toFa()} مورد",
                            style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                        )
                    }
                }

                // Search Input
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .shadow(4.dp, RoundedCornerShape(50.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(50.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "جستجو",
                            tint = SofrehColors.Muted,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = "جستجو در اقلام انبار...",
                                    style = SofrehText.FieldPlaceholder.copy(fontSize = 12.sp),
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = SofrehText.FieldInput.copy(fontSize = 13.sp),
                                cursorBrush = SolidColor(SofrehColors.Ink),
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }, modifier = Modifier.size(24.dp)) {
                                Icon(Icons.Outlined.Close, contentDescription = null, tint = SofrehColors.Muted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                // Selected Row Card
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "انتخاب‌شده‌ها", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                        ) {
                            if (selectedItems.isEmpty()) {
                                Text(
                                    text = "هنوز ماده‌ای انتخاب نشده است",
                                    style = SofrehText.Caption.copy(color = SofrehColors.Muted),
                                    modifier = Modifier.padding(vertical = 4.dp),
                                )
                            } else {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    selectedItems.forEach { item ->
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                            modifier = Modifier
                                                .width(56.dp)
                                                .clickable {
                                                    ingredients = ingredients.map {
                                                        if (it.id == item.id) it.copy(isSelected = false) else it
                                                    }
                                                },
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .background(SofrehColors.RoseSoft, CircleShape)
                                                    .border(1.dp, SofrehColors.Rose.copy(alpha = 0.4f), CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    tint = SofrehColors.Ink,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                Box(
                                                    modifier = Modifier
                                                        .align(Alignment.TopStart)
                                                        .size(16.dp)
                                                        .background(SofrehColors.Ink, CircleShape),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Close,
                                                        contentDescription = null,
                                                        tint = SofrehColors.Paper,
                                                        modifier = Modifier.size(10.dp),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = item.name,
                                                style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Ink, fontWeight = FontWeight.Medium),
                                                maxLines = 1,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 4-Column Visual Pantry Grid Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "مواد انبار و پرکاربرد", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                        Text(text = "برای انتخاب یا حذف ضربه بزن", style = SofrehText.Caption.copy(fontSize = 10.sp, color = SofrehColors.Muted))
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            items(filteredIngredients, key = { it.id }) { item ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clickable {
                                            ingredients = ingredients.map {
                                                if (it.id == item.id) it.copy(isSelected = !it.isSelected) else it
                                            }
                                        }
                                        .padding(4.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(
                                                color = if (item.isSelected) SofrehColors.RoseSoft else SofrehColors.Canvas,
                                                shape = CircleShape,
                                            )
                                            .border(
                                                border = BorderStroke(
                                                    width = 1.dp,
                                                    color = if (item.isSelected) SofrehColors.Rose else SofrehColors.Hairline,
                                                ),
                                                shape = CircleShape,
                                            ),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = null,
                                            tint = if (item.isSelected) SofrehColors.Ink else SofrehColors.Muted,
                                            modifier = Modifier.size(20.dp),
                                        )
                                        if (item.isSelected) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopStart)
                                                    .size(16.dp)
                                                    .background(SofrehColors.Rose, CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Check,
                                                    contentDescription = null,
                                                    tint = SofrehColors.Ink,
                                                    modifier = Modifier.size(10.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = item.name,
                                        style = SofrehText.Caption.copy(
                                            fontSize = 11.sp,
                                            fontWeight = if (item.isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (item.isSelected) SofrehColors.Ink else SofrehColors.Muted,
                                        ),
                                        maxLines = 1,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}