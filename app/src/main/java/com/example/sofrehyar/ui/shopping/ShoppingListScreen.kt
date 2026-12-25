package com.example.sofrehyar.ui.shopping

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
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.ShoppingBasket
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.network.RetrofitClient
import com.example.sofrehyar.core.network.ShoppingItemCreateDto
import com.example.sofrehyar.core.network.ShoppingItemUpdateDto
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import kotlinx.coroutines.launch

data class ShoppingItem(
    val id: String,
    val name: String,
    val amount: String,
    val isChecked: Boolean = false,
    val sourceRecipe: String? = null,
    val sourceRecipeId: Long? = null,
)

@Composable
fun ShoppingListScreen(
    onBackClick: () -> Unit = {},
    onTransferToPantry: (List<ShoppingItem>) -> Unit = {},
    onRecipeClick: (String) -> Unit = {},
) {
    val context = LocalContext.current
    val api = remember(context) { RetrofitClient.getShoppingApiService(context) }
    val scope = rememberCoroutineScope()
    var items by remember { mutableStateOf<List<ShoppingItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var quickInputText by remember { mutableStateOf("") }

    fun refreshItems() {
        scope.launch {
            isLoading = true
            try {
                val response = api.getItems(includeChecked = true)
                if (response.isSuccessful) {
                    items = response.body().orEmpty().map { dto ->
                        val amount = if (dto.quantity != null && dto.unit != null) {
                            "${dto.quantity} ${shoppingUnitLabel(dto.unit)}"
                        } else {
                            "۱ عدد"
                        }
                        ShoppingItem(
                            id = dto.id.toString(),
                            name = dto.name,
                            amount = amount,
                            isChecked = dto.isChecked,
                            sourceRecipe = dto.sourceRecipeId?.let { "دستور #$it" },
                            sourceRecipeId = dto.sourceRecipeId,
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

    val pendingItems = items.filter { !it.isChecked }
    val purchasedItems = items.filter { it.isChecked }
    val totalCount = items.size
    val purchasedCount = purchasedItems.size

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
                    .padding(horizontal = 20.dp),
            ) {
                // Editorial Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${totalCount.toFa()} قلم برای خرید • ${purchasedCount.toFa()} قلم خریداری شده",
                            style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
                        )
                        Text(
                            text = "لیست خرید",
                            style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                        )
                    }
                }

                if (isLoading) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SofrehColors.Rose)
                    }
                }

                loadError?.let { message ->
                    Text(message, color = SofrehColors.Coral, modifier = Modifier.padding(vertical = 8.dp))
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Quick Add Pill Section
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .shadow(4.dp, RoundedCornerShape(50.dp), spotColor = Color(0x143E2E28)),
                                shape = RoundedCornerShape(50.dp),
                                color = SofrehColors.Paper,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (quickInputText.isEmpty()) {
                                        Text(
                                            text = "مثلاً: نعناع تازه، نان تست...",
                                            style = SofrehText.FieldPlaceholder,
                                        )
                                    }
                                    BasicTextField(
                                        value = quickInputText,
                                        onValueChange = { quickInputText = it },
                                        singleLine = true,
                                        textStyle = SofrehText.FieldInput,
                                        cursorBrush = SolidColor(SofrehColors.Ink),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }

                            Surface(
                                onClick = {
                                    val text = quickInputText.trim()
                                    if (text.isNotBlank()) {
                                        scope.launch {
                                            try {
                                                val resp = api.addItem(ShoppingItemCreateDto(name = text, quantity = 1.0, unit = "piece"))
                                                if (resp.isSuccessful) {
                                                    quickInputText = ""
                                                    refreshItems()
                                                }
                                            } catch (_: Exception) {}
                                        }
                                    }
                                },
                                shape = CircleShape,
                                color = SofrehColors.Rose,
                                modifier = Modifier
                                    .size(44.dp)
                                    .shadow(4.dp, CircleShape),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "افزودن به لیست",
                                        tint = SofrehColors.Ink,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Pending items list
                    if (pendingItems.isNotEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color(0x143E2E28)),
                                shape = RoundedCornerShape(20.dp),
                                color = SofrehColors.Paper,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    pendingItems.forEachIndexed { index, item ->
                                        ShoppingItemRow(
                                            item = item,
                                            onToggle = { checked ->
                                                val itemId = item.id.toLongOrNull()
                                                if (itemId != null) scope.launch {
                                                    try {
                                                        val response = api.updateItem(itemId, ShoppingItemUpdateDto(isChecked = checked))
                                                        if (response.isSuccessful) refreshItems()
                                                    } catch (_: Exception) {}
                                                }
                                            },
                                        )
                                        if (index < pendingItems.size - 1) {
                                            HorizontalDivider(color = SofrehColors.Hairline)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Purchased items list & Pantry Sync
                    if (purchasedItems.isNotEmpty()) {
                        item {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "خریداری شده‌ها",
                                    style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Muted),
                                    modifier = Modifier.padding(horizontal = 4.dp),
                                )

                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .shadow(4.dp, RoundedCornerShape(20.dp)),
                                    shape = RoundedCornerShape(20.dp),
                                    color = SofrehColors.Paper.copy(alpha = 0.8f),
                                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        purchasedItems.forEachIndexed { index, item ->
                                            ShoppingItemRow(
                                                item = item,
                                                onToggle = { checked ->
                                                    val itemId = item.id.toLongOrNull()
                                                    if (itemId != null) scope.launch {
                                                        try {
                                                            val response = api.updateItem(itemId, ShoppingItemUpdateDto(isChecked = checked))
                                                            if (response.isSuccessful) refreshItems()
                                                        } catch (_: Exception) {}
                                                    }
                                                },
                                            )
                                            if (index < purchasedItems.size - 1) {
                                                HorizontalDivider(color = SofrehColors.Hairline)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Pantry Synchronization Card
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = SofrehColors.SageSoft,
                            border = BorderStroke(1.dp, SofrehColors.Sage.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Text(
                                        text = "همگام‌سازی با آشپزخانه",
                                        style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                    )
                                    Text(
                                        text = "خریدهای تیک‌خورده رو مستقیم به یخچالت اضافه کن.",
                                        style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Ink),
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                Surface(
                                    onClick = {
                                        if (purchasedItems.isNotEmpty()) {
                                            onTransferToPantry(purchasedItems)
                                            scope.launch {
                                                try {
                                                    api.deleteChecked()
                                                    refreshItems()
                                                } catch (_: Exception) {}
                                            }
                                        }
                                    },
                                    shape = RoundedCornerShape(50),
                                    color = SofrehColors.Paper,
                                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                                    modifier = Modifier.shadow(2.dp, RoundedCornerShape(50)),
                                ) {
                                    Text(
                                        text = "انتقال به آشپزخانه",
                                        style = SofrehText.Caption.copy(fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                    )
                                }
                            }
                        }
                    }

                    // Empty State
                    if (items.isEmpty() && !isLoading) {
                        item {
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
                                            imageVector = Icons.Outlined.ShoppingBasket,
                                            contentDescription = null,
                                            tint = SofrehColors.Ink,
                                            modifier = Modifier.size(32.dp),
                                        )
                                    }
                                    Text(
                                        text = "لیست خریدت الان خالیه!",
                                        style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                    )
                                    Text(
                                        text = "از نوار بالا قلم جدید اضافه کن یا از پیشنهادهای پخت، مواد کمبودت رو مستقیم به اینجا بفرست.",
                                        style = SofrehText.Body.copy(textAlign = TextAlign.Center),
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

@Composable
private fun ShoppingItemRow(
    item: ShoppingItem,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggle(!item.isChecked) }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.weight(1f),
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        color = if (item.isChecked) SofrehColors.Rose else SofrehColors.Paper,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .border(
                        border = if (item.isChecked) BorderStroke(0.dp, Color.Transparent) else BorderStroke(1.dp, SofrehColors.Hairline),
                        shape = RoundedCornerShape(6.dp),
                    )
                    .clickable { onToggle(!item.isChecked) },
                contentAlignment = Alignment.Center,
            ) {
                if (item.isChecked) {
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
                    fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Medium,
                    color = if (item.isChecked) SofrehColors.Muted else SofrehColors.Ink,
                    textDecoration = if (item.isChecked) TextDecoration.LineThrough else TextDecoration.None,
                ),
            )
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = SofrehColors.Canvas,
        ) {
            Text(
                text = item.amount,
                style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
        }
    }
}

private fun shoppingUnitLabel(unit: String): String = when (unit) {
    "g" -> "گرم"; "kg" -> "کیلوگرم"; "ml" -> "میلی‌لیتر"; "l" -> "لیتر"; "piece" -> "عدد"; else -> unit
}