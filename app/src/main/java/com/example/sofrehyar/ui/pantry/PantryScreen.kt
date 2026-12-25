package com.example.sofrehyar.ui.pantry

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Grain
import androidx.compose.material.icons.outlined.Icecream
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SetMeal
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sofrehyar.core.network.RetrofitClient
import com.example.sofrehyar.core.notification.ExpiryNotificationHelper
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import kotlinx.coroutines.launch

data class PantryItem(
    val id: Long,
    val ingredientId: Int? = null,
    val name: String,
    val quantity: String,
    val expiryLabel: String?,
    val daysLeft: Int?,
    val category: String = "general", // "veg", "protein", "pantry", "general"
)

internal enum class ExpiryStatus {
    Expired,
    Urgent,
    Warning,
    Safe,
    None
}

internal fun expiryStatusFor(daysLeft: Int?): ExpiryStatus = when {
    daysLeft == null -> ExpiryStatus.None
    daysLeft < 0 -> ExpiryStatus.Expired
    daysLeft < 7 -> ExpiryStatus.Urgent
    daysLeft <= 14 -> ExpiryStatus.Warning
    else -> ExpiryStatus.Safe
}

private fun PantryItem.status(): ExpiryStatus = expiryStatusFor(daysLeft)

private fun String.normalizeFa(): String =
    this.replace('\u200c', ' ')
        .replace('ي', 'ی')
        .replace('ك', 'ک')
        .trim()
        .replace(Regex("\\s+"), " ")

@Composable
fun PantryScreen(
    viewModel: PantryViewModel = run {
        val context = LocalContext.current
        val apiService = remember(context) { RetrofitClient.getPantryApiService(context) }
        viewModel(
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PantryViewModel(apiService) as T
                }
            },
        )
    },
    onItemClick: (PantryItem) -> Unit = {},
    onCookWithSelectedClick: (List<String>) -> Unit = {},
    onNotificationsClick: () -> Unit = {},
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val context = LocalContext.current
        val uiState by viewModel.uiState.collectAsState()
        val sheetOperationState by viewModel.sheetOperationState.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            viewModel.userMessage.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }

        LaunchedEffect(uiState) {
            if (uiState is PantryUiState.Success) {
                val items = (uiState as PantryUiState.Success).items
                val expiringItems = items.filter { it.daysLeft != null && it.daysLeft <= 3 }
                    .map { it.name to (it.daysLeft ?: 0) }
                if (expiringItems.isNotEmpty()) {
                    ExpiryNotificationHelper.checkAndNotifyExpiringItems(
                        context = context,
                        itemNames = expiringItems
                    )
                }
            }
        }

        var query by remember { mutableStateOf("") }
        var activeCategory by remember { mutableStateOf("all") } // "all", "urgent", "veg", "protein", "pantry"
        var selectedItemIds by remember { mutableStateOf(setOf<Long>()) }

        var showAddSheet by remember { mutableStateOf(false) }
        var showScanner by remember { mutableStateOf(false) }
        var scannedExpiryMillis by remember { mutableStateOf<Long?>(null) }
        var editingItem by remember { mutableStateOf<PantryItem?>(null) }
        var itemToDelete by remember { mutableStateOf<PantryItem?>(null) }

        // Delete Modal
        if (itemToDelete != null) {
            AlertDialog(
                onDismissRequest = { itemToDelete = null },
                containerColor = SofrehColors.Paper,
                shape = RoundedCornerShape(20.dp),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(SofrehColors.Coral.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Outlined.DeleteForever, contentDescription = null, tint = SofrehColors.Coral, modifier = Modifier.size(20.dp))
                        }
                        Text(text = "حذف ماده غذایی", style = SofrehText.Title.copy(fontSize = 16.sp))
                    }
                },
                text = {
                    Text(
                        text = "آیا از حذف «${itemToDelete?.name}» مطمئن هستی؟ این مورد از لیست آشپزخانه حذف می‌شود.",
                        style = SofrehText.Body,
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            itemToDelete?.let {
                                viewModel.deleteItem(it.id)
                                selectedItemIds = selectedItemIds - it.id
                            }
                            itemToDelete = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SofrehColors.Coral, contentColor = SofrehColors.Paper),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Text(text = "حذف ماده", style = SofrehText.Button.copy(color = SofrehColors.Paper))
                    }
                },
                dismissButton = {
                    Surface(
                        onClick = { itemToDelete = null },
                        shape = RoundedCornerShape(12.dp),
                        color = SofrehColors.Canvas,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Text(
                            text = "انصراف",
                            style = SofrehText.Button.copy(color = SofrehColors.Ink),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas),
        ) {
            when (val state = uiState) {
                is PantryUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = SofrehColors.Rose)
                    }
                }

                is PantryUiState.Error -> {
                    ErrorStateScreen(
                        message = state.message,
                        onRetryClick = { viewModel.loadPantry() },
                    )
                }

                is PantryUiState.Empty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding(),
                    ) {
                        PantryHeader(
                            count = 0,
                            onAddClick = {
                                viewModel.resetSheetOperationState()
                                editingItem = null
                                showAddSheet = true
                            },
                        )
                        PantryEmptyState(onAddClick = {
                            viewModel.resetSheetOperationState()
                            editingItem = null
                            showAddSheet = true
                        })
                    }
                }

                is PantryUiState.Success -> {
                    val items = state.items
                    val urgentCount = remember(items) { items.count { it.daysLeft != null && it.daysLeft < 7 } }

                    val filtered = remember(items, query, activeCategory) {
                        items.filter { item ->
                            val catMatch = when (activeCategory) {
                                "all" -> true
                                "urgent" -> item.daysLeft != null && item.daysLeft < 7
                                "veg" -> item.category == "veg" || item.name.contains("اسفناج") || item.name.contains("آووکادو") || item.name.contains("میوه") || item.name.contains("توت")
                                "protein" -> item.category == "protein" || item.name.contains("مرغ") || item.name.contains("ماست") || item.name.contains("گوشت") || item.name.contains("تخم")
                                "pantry" -> item.category == "pantry" || item.name.contains("کینوا") || item.name.contains("برنج") || item.name.contains("روغن")
                                else -> true
                            }
                            val textMatch = query.isBlank() || item.name.normalizeFa().contains(query.normalizeFa(), ignoreCase = true)
                            catMatch && textMatch
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding(),
                    ) {
                        // Header
                        PantryHeader(
                            count = items.size,
                            onAddClick = {
                                viewModel.resetSheetOperationState()
                                editingItem = null
                                showAddSheet = true
                            },
                        )

                        // Search Field Pill
                        SearchField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                        )

                        // Category Chips Row
                        CategoryChipsRow(
                            totalCount = items.size,
                            urgentCount = urgentCount,
                            selectedCategory = activeCategory,
                            onSelectCategory = { activeCategory = it },
                            modifier = Modifier.padding(vertical = 10.dp),
                        )

                        if (filtered.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp, vertical = 48.dp),
                                contentAlignment = Alignment.TopCenter,
                            ) {
                                Text(
                                    text = if (query.isNotBlank()) "ماده‌ای با نام «${query.trim()}» پیدا نشد." else "هیچ موردی در این دسته یافت نشد.",
                                    style = SofrehText.Body.copy(color = SofrehColors.Muted),
                                    textAlign = TextAlign.Center,
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 20.dp,
                                    end = 20.dp,
                                    top = 4.dp,
                                    bottom = if (selectedItemIds.isNotEmpty()) 150.dp else 100.dp,
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                items(filtered, key = { it.id }) { item ->
                                    val isSelected = selectedItemIds.contains(item.id)
                                    PantryItemCard(
                                        item = item,
                                        isSelected = isSelected,
                                        onToggleSelect = {
                                            selectedItemIds = if (isSelected) {
                                                selectedItemIds - item.id
                                            } else {
                                                selectedItemIds + item.id
                                            }
                                        },
                                        onClick = {
                                            onItemClick(item)
                                            viewModel.resetSheetOperationState()
                                            editingItem = item
                                            showAddSheet = true
                                        },
                                        onEdit = {
                                            viewModel.resetSheetOperationState()
                                            editingItem = item
                                            showAddSheet = true
                                        },
                                        onDelete = { itemToDelete = item },
                                    )
                                }
                            }
                        }
                    }

                    // Floating Cook Bar when items are selected
                    if (selectedItemIds.isNotEmpty()) {
                        val selectedNames = remember(selectedItemIds, items) {
                            items.filter { selectedItemIds.contains(it.id) }.map { it.name }
                        }
                        FloatingCookBar(
                            selectedCount = selectedItemIds.size,
                            onCookClick = { onCookWithSelectedClick(selectedNames) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 84.dp, start = 20.dp, end = 20.dp),
                        )
                    }
                }
            }

            if (showAddSheet) {
                AddItemSheet(
                    initialItem = editingItem,
                    sheetOperationState = sheetOperationState,
                    initialExpiryMillis = scannedExpiryMillis,
                    onSearchIngredients = { q -> viewModel.searchIngredients(q) },
                    onDismiss = {
                        showAddSheet = false
                        editingItem = null
                        scannedExpiryMillis = null
                        viewModel.resetSheetOperationState()
                    },
                    onScanExpiryClick = {
                        showAddSheet = false
                        showScanner = true
                    },
                    onAddToShoppingList = { _, _, _ ->
                        showAddSheet = false
                        editingItem = null
                        scannedExpiryMillis = null
                        viewModel.resetSheetOperationState()
                    },
                    onSubmit = { ingredientId, quantity, unit, expiryMillis ->
                        val editTarget = editingItem
                        if (editTarget != null) {
                            viewModel.updateItem(editTarget.id, quantity, unit, expiryMillis)
                        } else {
                            viewModel.addItem(ingredientId, quantity, unit, expiryMillis)
                        }
                    },
                )
            }

            if (showScanner) {
                ExpiryScannerScreen(
                    pantryItemId = editingItem?.id,
                    onBackClick = {
                        showScanner = false
                        showAddSheet = true
                    },
                    onDateScanned = { millis ->
                        scannedExpiryMillis = millis
                    },
                    onContinueClick = { scannedMillis ->
                        if (scannedMillis != null) {
                            scannedExpiryMillis = scannedMillis
                        }
                        showScanner = false
                        showAddSheet = true
                    },
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp),
            )
        }
    }
}

@Composable
private fun PantryHeader(
    count: Int,
    onAddClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(
                text = "${count.toFa()} ماده فعال در خانه",
                style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "آشپزخانه من",
                style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Add button
            Surface(
                onClick = onAddClick,
                shape = CircleShape,
                color = SofrehColors.Rose,
                modifier = Modifier
                    .size(38.dp)
                    .shadow(4.dp, CircleShape),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = "افزودن ماده جدید",
                        tint = SofrehColors.Ink,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .shadow(4.dp, RoundedCornerShape(50.dp), spotColor = Color(0x143E2E28)),
        shape = RoundedCornerShape(50.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = "جستجو",
                tint = SofrehColors.Muted,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f)) {
                if (value.isEmpty()) {
                    Text(
                        text = "جستجو در یخچال و کابینت...",
                        style = SofrehText.FieldPlaceholder,
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = SofrehText.FieldInput,
                    cursorBrush = SolidColor(SofrehColors.Ink),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
private fun CategoryChipsRow(
    totalCount: Int,
    urgentCount: Int,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryChip(
            label = "همه (${totalCount.toFa()})",
            selected = selectedCategory == "all",
            onClick = { onSelectCategory("all") },
        )
        CategoryChip(
            label = "نزدیک انقضا (${urgentCount.toFa()})",
            selected = selectedCategory == "urgent",
            hasDot = true,
            onClick = { onSelectCategory("urgent") },
        )
        CategoryChip(
            label = "سبزیجات و میوه",
            selected = selectedCategory == "veg",
            onClick = { onSelectCategory("veg") },
        )
        CategoryChip(
            label = "پروتئین و لبنیات",
            selected = selectedCategory == "protein",
            onClick = { onSelectCategory("protein") },
        )
        CategoryChip(
            label = "کابینت",
            selected = selectedCategory == "pantry",
            onClick = { onSelectCategory("pantry") },
        )
    }
}

@Composable
private fun CategoryChip(
    label: String,
    selected: Boolean,
    hasDot: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) SofrehColors.Ink else SofrehColors.Paper,
        border = BorderStroke(1.dp, if (selected) Color.Transparent else SofrehColors.Hairline),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            if (hasDot) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(SofrehColors.Coral, CircleShape),
                )
            }
            Text(
                text = label,
                style = SofrehText.Caption.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (selected) SofrehColors.Paper else SofrehColors.Ink,
                ),
            )
        }
    }
}

@Composable
private fun PantryItemCard(
    item: PantryItem,
    isSelected: Boolean,
    onToggleSelect: () -> Unit,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = Color(0x123E2E28),
            ),
        shape = RoundedCornerShape(16.dp),
        color = SofrehColors.Paper,
        border = if (isSelected) BorderStroke(2.dp, SofrehColors.Rose) else BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Checkbox / Select button
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(
                        color = if (isSelected) SofrehColors.Rose else SofrehColors.Paper,
                        shape = CircleShape,
                    )
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) Color.Transparent else SofrehColors.Hairline),
                        shape = CircleShape,
                    )
                    .clickable(onClick = onToggleSelect),
                contentAlignment = Alignment.Center,
            ) {
                if (isSelected) {
                    Icon(
                        imageVector = Icons.Outlined.Check,
                        contentDescription = "انتخاب شده",
                        tint = SofrehColors.Ink,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            // Category Icon / Thumbnail Container
            val (bgColor, iconVector) = when {
                item.name.contains("اسفناج") || item.name.contains("میوه") || item.name.contains("توت") -> Pair(SofrehColors.RoseSoft, Icons.Outlined.Eco)
                item.name.contains("آووکادو") -> Pair(SofrehColors.SageSoft, Icons.Outlined.Eco)
                item.name.contains("مرغ") || item.name.contains("ماهی") || item.name.contains("گوشت") -> Pair(SofrehColors.RoseSoft, Icons.Outlined.SetMeal)
                item.name.contains("ماست") || item.name.contains("شیر") || item.name.contains("پنیر") -> Pair(SofrehColors.LavenderSoft, Icons.Outlined.Icecream)
                item.name.contains("کینوا") || item.name.contains("برنج") || item.name.contains("جو") -> Pair(SofrehColors.Canvas, Icons.Outlined.Grain)
                else -> Pair(SofrehColors.Canvas, Icons.Outlined.Kitchen)
            }

            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(bgColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = iconVector,
                    contentDescription = null,
                    tint = SofrehColors.Ink,
                    modifier = Modifier.size(24.dp),
                )
            }

            // Info (Name, Expiry Chip, Location & Quantity)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = item.name,
                        style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    )

                    ExpiryBadgeChip(item = item)
                }

                Text(
                    text = "یخچال • ${item.quantity}",
                    style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontSize = 12.sp),
                )
            }

            // Actions (Edit + Delete)
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Edit action (Pencil)
                Surface(
                    onClick = onEdit,
                    shape = CircleShape,
                    color = SofrehColors.Canvas,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = "ویرایش ماده",
                            tint = SofrehColors.Muted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                // Delete action
                Surface(
                    onClick = onDelete,
                    shape = CircleShape,
                    color = SofrehColors.Canvas,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                    modifier = Modifier.size(32.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف ماده",
                            tint = SofrehColors.Muted,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpiryBadgeChip(item: PantryItem) {
    val days = item.daysLeft
    val (bgColor, label) = when {
        days == null -> Pair(SofrehColors.Canvas, "بدون تاریخ")
        days < 0 -> Pair(SofrehColors.RoseSoft, "منقضی شده")
        days <= 1 -> Pair(SofrehColors.RoseSoft, "۱ روز مانده")
        days == 2 -> Pair(SofrehColors.Peach, "۲ روز مانده")
        days <= 3 -> Pair(SofrehColors.Canvas, "${days.toFa()} روز مانده")
        days <= 7 -> Pair(SofrehColors.SageSoft, "${days.toFa()} روز مانده")
        else -> Pair(SofrehColors.Canvas, item.expiryLabel ?: "${days.toFa()} روز")
    }

    Box(
        modifier = Modifier
            .background(bgColor, RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(
            text = label,
            style = SofrehText.Caption.copy(
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = SofrehColors.Ink,
            ),
        )
    }
}

@Composable
private fun FloatingCookBar(
    selectedCount: Int,
    onCookClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 390.dp)
            .height(52.dp)
            .shadow(12.dp, RoundedCornerShape(16.dp), spotColor = Color(0x3D3E2E28)),
        shape = RoundedCornerShape(16.dp),
        color = SofrehColors.Ink,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "${selectedCount.toFa()} ماده انتخاب شده",
                style = SofrehText.Caption.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SofrehColors.Paper,
                ),
            )

            Surface(
                onClick = onCookClick,
                shape = RoundedCornerShape(50),
                color = SofrehColors.Rose,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AutoAwesome,
                        contentDescription = null,
                        tint = SofrehColors.Ink,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = "با اینا چی بپزم؟",
                        style = SofrehText.Caption.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SofrehColors.Ink,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun PantryEmptyState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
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
        Spacer(modifier = Modifier.height(20.dp))
        Text(
            text = "آشپزخانه‌ات فعلاً خالیه!",
            style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "مواد داخل یخچال و کابینت را اضافه کن تا تاریخ انقضاها را پیگیری کنیم و ایده‌های خوشمزه پیشنهاد بدهیم.",
            style = SofrehText.Body.copy(textAlign = TextAlign.Center),
        )
        Spacer(modifier = Modifier.height(24.dp))
        Surface(
            onClick = onAddClick,
            shape = RoundedCornerShape(16.dp),
            color = SofrehColors.Rose,
            modifier = Modifier.shadow(8.dp, RoundedCornerShape(16.dp), spotColor = SofrehColors.Rose.copy(alpha = 0.55f)),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Add,
                    contentDescription = null,
                    tint = SofrehColors.Ink,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = "افزودن اولین ماده غذایی",
                    style = SofrehText.Button,
                )
            }
        }
    }
}