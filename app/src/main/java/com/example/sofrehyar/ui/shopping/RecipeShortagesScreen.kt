package com.example.sofrehyar.ui.shopping

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.VazirmatnFontFamily

data class ShortageItem(
    val id: String,
    val name: String,
    val amount: String,
    val isSelected: Boolean = false
)

@Composable
fun RecipeShortagesScreen(
    recipeName: String = "املت گوجه‌فرنگی",
    initialItems: List<ShortageItem> = listOf(
        ShortageItem(id = "1", name = "پیاز", amount = "۱ عدد", isSelected = true),
        ShortageItem(id = "2", name = "روغن", amount = "۱۰ میلی‌لیتر", isSelected = true),
        ShortageItem(id = "3", name = "نمک", amount = "۱ گرم", isSelected = false)
    ),
    onBackClick: () -> Unit = {},
    onAddToShoppingList: (List<ShortageItem>) -> Unit = {}
) {
    var items by remember { mutableStateOf(initialItems) }
    val selectedItems = items.filter { it.isSelected }

    val pageBgColor = Color(0xFFFBF8F2)
    val primaryOrange = SofrehColors.Green // 0xFFF05D0E

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = pageBgColor,
            bottomBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = { onAddToShoppingList(selectedItems) },
                        enabled = selectedItems.isNotEmpty(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(
                                elevation = if (selectedItems.isNotEmpty()) 8.dp else 0.dp,
                                shape = RoundedCornerShape(26.dp),
                                spotColor = primaryOrange.copy(alpha = 0.4f)
                            ),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = primaryOrange,
                            disabledContainerColor = primaryOrange.copy(alpha = 0.45f)
                        )
                    ) {
                        Text(
                            text = "افزودن به لیست خرید",
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 20.dp),
                contentPadding = PaddingValues(top = 16.dp, bottom = 20.dp)
            ) {
                // هدر صفحه
                item {
                    ShortagesHeader(
                        recipeName = recipeName,
                        onBackClick = onBackClick
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }

                // کارت‌های کمبود مواد
                items(items, key = { it.id }) { item ->
                    ShortageItemCard(
                        item = item,
                        primaryOrange = primaryOrange,
                        onToggle = { checked ->
                            items = items.map {
                                if (it.id == item.id) it.copy(isSelected = checked) else it
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                // متن راهنمای پایین لیست
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "موارد تیک‌خورده به لیست خرید اضافه می‌شوند",
                        fontFamily = VazirmatnFontFamily,
                        fontSize = 13.sp,
                        color = Color(0xFF7D746B),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun ShortagesHeader(
    recipeName: String,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // عنوان و زیرعنوان (راست در RTL)
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = "کمبودهای دستور",
                fontFamily = VazirmatnFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1F1F1F)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = recipeName,
                fontFamily = VazirmatnFontFamily,
                fontSize = 14.sp,
                color = Color(0xFF7D746B)
            )
        }

        // دکمه بازگشت دایره‌ای (چپ در RTL)
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable(onClick = onBackClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "بازگشت",
                tint = Color(0xFF2B2B2B),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ShortageItemCard(
    item: ShortageItem,
    primaryOrange: Color,
    onToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFF1EEE8), RoundedCornerShape(18.dp))
            .clickable { onToggle(!item.isSelected) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // نام و مقدار (راست در RTL)
        Column(
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = item.name,
                fontFamily = VazirmatnFontFamily,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = if (item.isSelected) Color(0xFF8E857D) else Color(0xFF1E1E1E),
                textDecoration = if (item.isSelected) TextDecoration.LineThrough else TextDecoration.None
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.amount,
                fontFamily = VazirmatnFontFamily,
                fontSize = 13.sp,
                color = Color(0xFF9E968F)
            )
        }

        // چک‌باکس نارنجی گرد (چپ در RTL)
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (item.isSelected) primaryOrange else Color.Transparent)
                .border(
                    width = if (item.isSelected) 0.dp else 1.5.dp,
                    color = if (item.isSelected) Color.Transparent else Color(0xFFBEB7B0),
                    shape = RoundedCornerShape(7.dp)
                )
                .clickable { onToggle(!item.isSelected) },
            contentAlignment = Alignment.Center
        ) {
            if (item.isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
