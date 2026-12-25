package com.example.sofrehyar.ui.recipe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun SavedRecipesScreen(
    onBackClick: () -> Unit = {},
    onRecipeClick: (SuggestedRecipe) -> Unit = {},
    onExploreClick: () -> Unit = {},
) {
    var savedRecipes by remember {
        mutableStateOf(
            listOf(
                SuggestedRecipe(
                    id = "1",
                    title = "کاسه آووکادو و مرغ",
                    description = "یک وعده متعادل، خوش‌رنگ و سرشار از پروتئین و فیبر که فقط در ۲۰ دقیقه آماده می‌شه.",
                    preparationMinutes = 20,
                    difficulty = "آسان",
                    emoji = "🥗",
                    servings = 2,
                ),
                SuggestedRecipe(
                    id = "2",
                    title = "ته‌چین مرغ سبک",
                    description = "زعفرانی خوشمزه و مجلسی با مرغ لذیذ.",
                    preparationMinutes = 45,
                    difficulty = "متوسط",
                    emoji = "🍛",
                    servings = 4,
                ),
                SuggestedRecipe(
                    id = "3",
                    title = "پاستا پستو و ریحان",
                    description = "پاستای ریحان و پستو با گوجه گیلاسی.",
                    preparationMinutes = 25,
                    difficulty = "آسان",
                    emoji = "🍝",
                    servings = 2,
                ),
                SuggestedRecipe(
                    id = "4",
                    title = "اوتمیل توت‌فرنگی",
                    description = "سبک و سریع، با جو و ماست و توت‌فرنگی تازه.",
                    preparationMinutes = 10,
                    difficulty = "آسان",
                    emoji = "🥣",
                    servings = 1,
                ),
            ),
        )
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${savedRecipes.size.toFa()} دستور ذخیره شده",
                                style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                            )
                            Text(
                                text = "دستورهای ذخیره شده",
                                style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                        }
                    }
                }

                if (savedRecipes.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 80.dp),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            color = SofrehColors.Paper,
                            border = BorderStroke(1.dp, SofrehColors.Hairline),
                            shadowElevation = 4.dp,
                        ) {
                            Column(
                                modifier = Modifier.padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .background(SofrehColors.RoseSoft, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.BookmarkBorder,
                                        contentDescription = null,
                                        tint = SofrehColors.Rose,
                                        modifier = Modifier.size(32.dp),
                                    )
                                }
                                Text(
                                    text = "هنوز دستوری ذخیره نکردی",
                                    style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                )
                                Text(
                                    text = "هر غذایی که خوشت اومد رو نشان کن تا اینجا همیشه دم دستت باشه.",
                                    style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Muted, textAlign = TextAlign.Center),
                                )
                                Spacer(Modifier.height(4.dp))
                                Surface(
                                    onClick = onExploreClick,
                                    shape = RoundedCornerShape(50),
                                    color = SofrehColors.Rose,
                                    modifier = Modifier.shadow(4.dp, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = "گشت‌وگذار در دستورها",
                                        style = SofrehText.Button.copy(fontSize = 13.sp),
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                                    )
                                }
                            }
                        }
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = 80.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(savedRecipes, key = { it.id }) { recipe ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(4.dp, RoundedCornerShape(16.dp)),
                                shape = RoundedCornerShape(16.dp),
                                color = SofrehColors.Paper,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .clickable { onRecipeClick(recipe) }
                                        .padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SofrehColors.RoseSoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(recipe.emoji, fontSize = 40.sp)
                                        Surface(
                                            onClick = {
                                                savedRecipes = savedRecipes.filter { it.id != recipe.id }
                                            },
                                            shape = CircleShape,
                                            color = SofrehColors.Paper.copy(alpha = 0.9f),
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(8.dp)
                                                .size(32.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Bookmark,
                                                    contentDescription = "حذف از ذخیره‌ها",
                                                    tint = SofrehColors.Rose,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                            }
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.padding(horizontal = 4.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = recipe.title,
                                            style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = "${recipe.preparationMinutes.toFa()} دقیقه  •  ${recipe.difficulty}",
                                            style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}