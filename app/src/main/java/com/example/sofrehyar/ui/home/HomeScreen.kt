package com.example.sofrehyar.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

data class HomeRecipeItem(
    val id: String,
    val title: String,
    val timeCalories: String,
    val imageUrl: String,
    val tags: List<String> = emptyList(),
)

@Composable
fun HomeScreen(
    isPantryEmpty: Boolean = false,
    onNavigateToPantry: () -> Unit = {},
    onNavigateToAi: () -> Unit = {},
    onNavigateToWellness: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onRecipeClick: (String) -> Unit = {},
) {
    var showExpiryToast by remember { mutableStateOf(true) }
    var selectedFilter by remember { mutableStateOf("all") }

    val recipes = remember {
        listOf(
            HomeRecipeItem("1", "کاسه آووکادو و مرغ", "۲۰ دقیقه • ۴۱۰ کالری", "", listOf("light", "protein", "quick")),
            HomeRecipeItem("2", "ته‌چین زعفرانی سبک", "۴۰ دقیقه • ۴۶۰ کالری", "", listOf("protein")),
            HomeRecipeItem("3", "اوتمیل توت‌فرنگی", "۱۰ دقیقه • ۲۹۰ کالری", "", listOf("light", "quick", "vegan")),
            HomeRecipeItem("4", "پاستا پستو با گوجه", "۱۵ دقیقه • ۳۸۵ کالری", "", listOf("light", "quick", "vegan")),
        )
    }

    val filteredRecipes = remember(selectedFilter, recipes) {
        if (selectedFilter == "all") recipes
        else recipes.filter { it.tags.contains(selectedFilter) }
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Editorial Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "مجله آشپزی امروز",
                            style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
                        )
                        Text(
                            text = "سلام سارا! امروز چی هوس کردی؟",
                            style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box {
                            Surface(
                                onClick = { showExpiryToast = !showExpiryToast },
                                shape = CircleShape,
                                color = SofrehColors.Paper,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                                modifier = Modifier
                                    .size(40.dp)
                                    .shadow(2.dp, CircleShape),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Notifications,
                                        contentDescription = "اعلان‌ها",
                                        tint = SofrehColors.Ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            if (!showExpiryToast) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(10.dp)
                                        .background(SofrehColors.Coral, CircleShape)
                                        .border(2.dp, SofrehColors.Paper, CircleShape),
                                )
                            }
                        }

                        Surface(
                            onClick = onNavigateToProfile,
                            shape = CircleShape,
                            color = SofrehColors.Paper,
                            border = BorderStroke(2.dp, SofrehColors.Paper),
                            modifier = Modifier
                                .size(42.dp)
                                .shadow(2.dp, CircleShape),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "س",
                                    style = SofrehText.Title.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                )
                            }
                        }
                    }
                }

                // Consolidated In-App Expiry Notification Banner
                if (showExpiryToast) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = Color(0x143E2E28)),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Coral.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(SofrehColors.RoseSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.NotificationsActive,
                                    contentDescription = null,
                                    tint = SofrehColors.Ink,
                                    modifier = Modifier.size(18.dp),
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "یادآور مصرف به‌موقع (۳ ماده نزدیک به انقضا)",
                                    style = SofrehText.Title.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                )
                                Text(
                                    text = "اسفناج (۱ روز)، آووکادو (۲ روز) و توت‌فرنگی (۵ روز) رو زودتر مصرف کن!",
                                    style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Muted),
                                )
                                Text(
                                    text = "مشاهده در آشپزخانه",
                                    style = SofrehText.Link.copy(
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = SofrehColors.Ink,
                                        textDecoration = TextDecoration.Underline,
                                    ),
                                    modifier = Modifier
                                        .clickable { onNavigateToPantry() }
                                        .padding(top = 2.dp),
                                )
                            }

                            IconButton(
                                onClick = { showExpiryToast = false },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "بستن",
                                    tint = SofrehColors.Muted,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    }
                }

                // Floating Search & AI Prompt Pill
                Surface(
                    onClick = onNavigateToAi,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(50.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(50.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = null,
                                tint = SofrehColors.Rose,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "امروز چی بپزم؟ از سفره‌یار بپرس...",
                                style = SofrehText.FieldPlaceholder.copy(fontSize = 13.sp, color = SofrehColors.Ink),
                            )
                        }

                        Box(
                            modifier = Modifier
                                .background(SofrehColors.Rose, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                        ) {
                            Text(
                                text = "ایده بده",
                                style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                        }
                    }
                }

                // Wellness Quick Access Card
                Surface(
                    onClick = onNavigateToWellness,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.SageSoft,
                    border = BorderStroke(1.dp, SofrehColors.Sage.copy(alpha = 0.4f)),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SofrehColors.Paper, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.SelfImprovement,
                                    contentDescription = null,
                                    tint = SofrehColors.Ink,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("تناسب و حال خوب", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                Text("پیگیری کالری، تغذیه سالم و نجات از اسراف", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                            }
                        }
                        Icon(Icons.Default.ChevronLeft, null, tint = SofrehColors.Muted, modifier = Modifier.size(18.dp))
                    }
                }

                // Minimal Filter Tabs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip("همه ایده‌ها", selected = selectedFilter == "all") { selectedFilter = "all" }
                    FilterChip("سالم و سبک", selected = selectedFilter == "light") { selectedFilter = "light" }
                    FilterChip("زیر ۲۰ دقیقه", selected = selectedFilter == "quick") { selectedFilter = "quick" }
                    FilterChip("پروتئینی", selected = selectedFilter == "protein") { selectedFilter = "protein" }
                    FilterChip("گیاهی و تازه", selected = selectedFilter == "vegan") { selectedFilter = "vegan" }
                }

                // Empty Pantry State OR Recipe Masonry Grid
                if (isPantryEmpty) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(SofrehColors.RoseSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Kitchen,
                                    contentDescription = null,
                                    tint = SofrehColors.Ink,
                                    modifier = Modifier.size(32.dp),
                                )
                            }
                            Text(
                                text = "انبار آشپزخونه‌ات هنوز خالیه!",
                                style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                            Text(
                                text = "اولین ماده غذایی رو اضافه کن تا بر اساس موجودی یخچالت پیشنهادهای خوشمزه بچینیم.",
                                style = SofrehText.Body.copy(textAlign = TextAlign.Center),
                            )
                            Spacer(Modifier.height(4.dp))
                            Surface(
                                onClick = onNavigateToPantry,
                                shape = RoundedCornerShape(16.dp),
                                color = SofrehColors.Rose,
                                modifier = Modifier.shadow(8.dp, RoundedCornerShape(16.dp)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Default.Add, null, tint = SofrehColors.Ink, modifier = Modifier.size(18.dp))
                                    Text("افزودن اولین ماده غذایی", style = SofrehText.Button)
                                }
                            }
                        }
                    }
                } else {
                    // 2-Column Masonry Grid
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 90.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        val col1 = filteredRecipes.filterIndexed { index, _ -> index % 2 == 0 }
                        val col2 = filteredRecipes.filterIndexed { index, _ -> index % 2 != 0 }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            col1.forEach { recipe ->
                                HomeRecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                            }
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            col2.forEach { recipe ->
                                HomeRecipeCard(recipe = recipe, onClick = { onRecipeClick(recipe.id) })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) SofrehColors.Ink else SofrehColors.Paper,
        border = if (selected) null else BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Text(
            text = label,
            style = SofrehText.Caption.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (selected) SofrehColors.Paper else SofrehColors.Ink,
            ),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

@Composable
private fun HomeRecipeCard(recipe: HomeRecipeItem, onClick: () -> Unit) {
    var isBookmarked by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color(0x143E2E28))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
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
                Text("🍲", fontSize = 36.sp)
                Surface(
                    onClick = { isBookmarked = !isBookmarked },
                    shape = CircleShape,
                    color = SofrehColors.Paper.copy(alpha = 0.9f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "نشانی",
                            tint = if (isBookmarked) SofrehColors.Rose else SofrehColors.Ink,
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
                    text = recipe.timeCalories,
                    style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                )
            }
        }
    }
}