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
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import com.example.sofrehyar.core.network.RetrofitClient
import com.example.sofrehyar.core.network.ShoppingItemCreateDto
import com.example.sofrehyar.core.network.ShoppingItemUpdateDto
import kotlinx.coroutines.launch
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.VazirmatnFontFamily

// مدل داده آیتم خرید
data class ShoppingItem(
    val id: String,
    val name: String,
    val amount: String,
    val isChecked: Boolean = false,
    val sourceRecipe: String? = null,
    val sourceRecipeId: Long? = null
)

@Composable
fun ShoppingListScreen(
    onBackClick: () -> Unit = {},
    onTransferToPantry: (List<ShoppingItem>) -> Unit = {},
    onRecipeClick: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val api = remember(context) { RetrofitClient.getShoppingApiService(context) }
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<ShoppingItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }

    fun refreshItems() {
        scope.launch {
            isLoading = true
            try {
                val response = api.getItems(includeChecked = true)
                if (response.isSuccessful) {
                    items = response.body().orEmpty().map { dto ->
                        val amount = if (dto.quantity != null && dto.unit != null) {
                            "${dto.quantity} ${shoppingUnitLabel(dto.unit)}"
                        } else "بدون مقدار"
                        ShoppingItem(
                            id = dto.id.toString(),
                            name = dto.name,
                            amount = amount,
                            isChecked = dto.isChecked,
                            sourceRecipe = dto.sourceRecipeId?.let { "دستور #$it" },
                            sourceRecipeId = dto.sourceRecipeId
                        )
                    }
                    loadError = null
                } else {
                    loadError = "دریافت لیست خرید ناموفق بود (کد ${response.code()})."
                }
            } catch (e: Exception) {
                loadError = "ارتباط با سرور برقرار نشد. اتصال و آدرس بک‌اند را بررسی کنید."
            } finally {
                isLoading = false
            }
        }
    }

    LaunchedEffect(Unit) { refreshItems() }

    var showAddSheet by remember { mutableStateOf(false) }

    val pendingItems = items.filter { !it.isChecked }
    val purchasedItems = items.filter { it.isChecked }
    val remainingCount = pendingItems.size

    val generalPendingItems = pendingItems.filter { it.sourceRecipe == null }
    val recipePendingGroups = pendingItems.filter { it.sourceRecipe != null }.groupBy { it.sourceRecipe!! }

    val pageBgColor = Color(0xFFFBF8F2) // کرم ملایم طبق تصویر
    val primaryOrange = SofrehColors.Green // 0xFFF05D0E

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = pageBgColor,
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showAddSheet = true },
                    containerColor = primaryOrange,
                    contentColor = Color.White,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "افزودن به لیست خرید"
                    )
                }
            },
            bottomBar = {
                // دکمه انتقال به انبار در پایین
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                ) {
                    Button(
                        onClick = {
                            if (purchasedItems.isNotEmpty()) {
                                onTransferToPantry(purchasedItems)
                                items = items.filter { !it.isChecked }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .shadow(
                                elevation = 8.dp,
                                shape = RoundedCornerShape(26.dp),
                                spotColor = primaryOrange.copy(alpha = 0.4f)
                            ),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = primaryOrange)
                    ) {
                        Text(
                            text = "انتقال به انبار",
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
                if (isLoading) item {
                    androidx.compose.material3.CircularProgressIndicator(modifier = Modifier.padding(12.dp))
                }
                loadError?.let { message -> item {
                    Text(message, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 8.dp))
                    Text("تلاش دوباره", color = primaryOrange, modifier = Modifier.clickable { refreshItems() }.padding(bottom = 8.dp))
                } }
                // Header (دکمه بازگشت و عنوان لیست خرید)
                item {
                    ShoppingHeader(
                        remainingCount = remainingCount,
                        onBackClick = onBackClick
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                // بخش ۱: موارد معمولی در انتظار خرید
                if (generalPendingItems.isNotEmpty()) {
                    item {
                        SectionHeader(title = "در انتظار خرید")
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    items(generalPendingItems, key = { it.id }) { item ->
                        ShoppingItemCard(
                            item = item,
                            onToggleCheck = { checked ->
                                val itemId = item.id.toLongOrNull()
                                if (itemId != null) scope.launch {
                                    try {
                                        val response = api.updateItem(itemId, ShoppingItemUpdateDto(isChecked = checked))
                                        if (response.isSuccessful) refreshItems() else loadError = "به‌روزرسانی وضعیت خرید ناموفق بود."
                                    } catch (_: Exception) { loadError = "خطا در ارتباط با سرور." }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // بخش ۲: موارد وابسته به دستور غذا (گروه‌بندی شده بر اساس دستور)
                recipePendingGroups.forEach { (recipeName, recipeItems) ->
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onRecipeClick(recipeName) }
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SectionHeader(title = "از دستور: $recipeName")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "مشاهده پیشنهاد پخت",
                                    fontFamily = VazirmatnFontFamily,
                                    fontSize = 12.sp,
                                    color = primaryOrange,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = primaryOrange,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    items(recipeItems, key = { it.id }) { item ->
                        ShoppingItemCard(
                            item = item,
                            onToggleCheck = { checked ->
                                val itemId = item.id.toLongOrNull()
                                if (itemId != null) scope.launch {
                                    try {
                                        val response = api.updateItem(itemId, ShoppingItemUpdateDto(isChecked = checked))
                                        if (response.isSuccessful) refreshItems() else loadError = "به‌روزرسانی وضعیت خرید ناموفق بود."
                                    } catch (_: Exception) { loadError = "خطا در ارتباط با سرور." }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // بخش ۳: موارد خریداری‌شده
                if (purchasedItems.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(16.dp))
                        SectionHeader(title = "خریداری‌شده")
                        Spacer(modifier = Modifier.height(10.dp))
                    }
                    items(purchasedItems, key = { it.id }) { item ->
                        ShoppingItemCard(
                            item = item,
                            onToggleCheck = { checked ->
                                val itemId = item.id.toLongOrNull()
                                if (itemId != null) scope.launch {
                                    try {
                                        val response = api.updateItem(itemId, ShoppingItemUpdateDto(isChecked = checked))
                                        if (response.isSuccessful) refreshItems() else loadError = "به‌روزرسانی وضعیت خرید ناموفق بود."
                                    } catch (_: Exception) { loadError = "خطا در ارتباط با سرور." }
                                }
                            }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // دکمه متنی پاک کردن خریداری‌شده‌ها
                    item {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "پاک کردن خریداری‌شده‌ها",
                            fontFamily = VazirmatnFontFamily,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryOrange,
                            modifier = Modifier
                                .clickable {
                                    scope.launch {
                                        try {
                                            val response = api.deleteChecked()
                                            if (response.isSuccessful) refreshItems() else loadError = "پاک‌کردن اقلام خریداری‌شده ناموفق بود."
                                        } catch (_: Exception) { loadError = "خطا در ارتباط با سرور." }
                                    }
                                }
                                .padding(vertical = 6.dp)
                        )
                    }
                }
            }

            if (showAddSheet) {
                AddShoppingItemSheet(
                    onDismiss = { showAddSheet = false },
                    onAdd = { newItem ->
                        scope.launch {
                            val amountText = newItem.amount.trim()
                            val parsed = parseShoppingAmount(amountText)
                            if (amountText.isNotEmpty() && parsed == null) {
                                loadError = "واحد انتخاب‌شده با واحدهای پشتیبانی‌شده سرور سازگار نیست. از عدد، گرم، کیلوگرم یا لیتر استفاده کنید."
                                return@launch
                            }
                            try {
                                val response = api.addItem(
                                    ShoppingItemCreateDto(
                                        name = newItem.name,
                                        quantity = parsed?.first,
                                        unit = parsed?.second
                                    )
                                )
                                if (response.isSuccessful) {
                                    showAddSheet = false
                                    loadError = null
                                    refreshItems()
                                } else {
                                    loadError = when (response.code()) {
                                        409 -> "این ماده از قبل در لیست خرید وجود دارد."
                                        422 -> "مقدار یا واحد انتخاب‌شده معتبر نیست."
                                        else -> "افزودن قلم خرید ناموفق بود (کد ${response.code()})."
                                    }
                                }
                            } catch (_: Exception) { loadError = "خطا در ارتباط با سرور." }
                        }
                    }
                )
            }
        }
    }
}

private fun shoppingUnitLabel(unit: String): String = when (unit) {
    "g" -> "گرم"; "kg" -> "کیلوگرم"; "ml" -> "میلی‌لیتر"; "l" -> "لیتر"; "piece" -> "عدد"; else -> unit
}

private fun parseShoppingAmount(raw: String): Pair<Double, String>? {
    val normalized = raw.map { ch -> when (ch) { '۰' -> '0'; '۱' -> '1'; '۲' -> '2'; '۳' -> '3'; '۴' -> '4'; '۵' -> '5'; '۶' -> '6'; '۷' -> '7'; '۸' -> '8'; '۹' -> '9'; else -> ch } }.joinToString("").trim()
    if (normalized.isBlank()) return null
    val match = Regex("^([0-9]+(?:\\.[0-9]+)?)\\s*(.*)$").find(normalized) ?: return null
    val quantity = match.groupValues[1].toDoubleOrNull() ?: return null
    val unitLabel = match.groupValues[2].trim()
    val unit = when (unitLabel) {
        "گرم" -> "g"; "کیلو", "کیلوگرم" -> "kg"; "میلی‌لیتر" -> "ml"; "لیتر" -> "l"; "عدد", "دانه", "" -> "piece"; else -> return null
    }
    return quantity to unit
}

// کامپوننت هدر بالای صفحه
@Composable
private fun ShoppingHeader(
    remainingCount: Int,
    onBackClick: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // دکمه دایره‌ای بازگشت
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "بازگشت",
                tint = Color(0xFF2B2B2B),
                modifier = Modifier.size(20.dp)
            )
        }

        // عنوان صفحه و تعداد مانده
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "لیست خرید",
                fontFamily = VazirmatnFontFamily,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF1F1F1F)
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "$remainingCount قلم مانده",
                fontFamily = VazirmatnFontFamily,
                fontSize = 13.sp,
                color = Color(0xFF8C8C8C)
            )
        }
    }
}



// هدر هر بخش (عنوان گروه)
@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        fontFamily = VazirmatnFontFamily,
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF1E1E1E)
    )
}

// کارت هر قلم خرید
@Composable
private fun ShoppingItemCard(
    item: ShoppingItem,
    onToggleCheck: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .border(1.dp, Color(0xFFF1EEE8), RoundedCornerShape(18.dp))
            .clickable { onToggleCheck(!item.isChecked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // چک‌باکس با استایل مینیمال گرد
        CustomCheckbox(
            checked = item.isChecked,
            activeColor = Color(0xFF1877F2), // طبق تصویر آیتم تخم‌مرغ با تیک آبی فعال است
            onCheckedChange = onToggleCheck
        )

        // مشخصات ماده غذایی
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = item.name,
                    fontFamily = VazirmatnFontFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (item.isChecked) Color(0xFF9E9E9E) else Color(0xFF1E1E1E),
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.amount,
                fontFamily = VazirmatnFontFamily,
                fontSize = 13.sp,
                color = Color(0xFFA5A5A5)
            )
        }
    }
}

// چک‌باکس سفارشی منطبق بر ظاهر تصویر
@Composable
private fun CustomCheckbox(
    checked: Boolean,
    activeColor: Color,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (checked) activeColor else Color.Transparent)
            .border(
                width = if (checked) 0.dp else 1.5.dp,
                color = if (checked) Color.Transparent else Color(0xFFBDBDBD),
                shape = RoundedCornerShape(6.dp)
            )
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center
    ) {
        if (checked) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
