package com.example.sofrehyar.ui.pantry

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Kitchen
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import com.example.sofrehyar.core.util.toFa
import kotlinx.coroutines.launch

private val Bg = Color(0xFFFBFBF7)
private val SurfaceColor = Color.White
private val BorderColor = Color(0xFFE6E6DE)
private val BrandOrange = Color(0xFFF05D0E)
private val TextPrimary = Color(0xFF1F2420)
private val TextSecondary = Color(0xFF6B706B)
private val SafeGreenBg = Color(0xFFE6F6EC)
private val SafeGreenText = Color(0xFF1E7E4A)
private val YellowBg = Color(0xFFFEF3C7)
private val YellowText = Color(0xFF92400E)
private val DangerBg = Color(0xFFFAD4D4)
private val DangerText = Color(0xFF9B2226)
private val NeutralBg = Color(0xFFEAEAE4)

data class PantryItem(
    val id: Long,
    val ingredientId: Int? = null,
    val name: String,
    val quantity: String,
    val expiryLabel: String?,
    val daysLeft: Int?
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
            }
        )
    },
    onItemClick: (PantryItem) -> Unit = {},
    onNotificationsClick: () -> Unit = {}
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val uiState by viewModel.uiState.collectAsState()
        val sheetOperationState by viewModel.sheetOperationState.collectAsState()
        val snackbarHostState = remember { SnackbarHostState() }
        val coroutineScope = androidx.compose.runtime.rememberCoroutineScope()

        LaunchedEffect(Unit) {
            viewModel.userMessage.collect { message ->
                snackbarHostState.showSnackbar(message)
            }
        }

        var query by remember { mutableStateOf("") }
        var showAddSheet by remember { mutableStateOf(false) }
        var showScanner by remember { mutableStateOf(false) }
        var scannedExpiryMillis by remember { mutableStateOf<Long?>(null) }
        var editingItem by remember { mutableStateOf<PantryItem?>(null) }
        var itemToDelete by remember { mutableStateOf<PantryItem?>(null) }

        if (itemToDelete != null) {
            AlertDialog(
                onDismissRequest = { itemToDelete = null },
                title = { Text(text = "حذف کالا", fontWeight = FontWeight.Bold) },
                text = { Text(text = "آیا از حذف «${itemToDelete?.name}» از انبار مطمئن هستید؟") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            itemToDelete?.let { viewModel.deleteItem(it.id) }
                            itemToDelete = null
                        }
                    ) {
                        Text(text = "حذف", color = DangerText, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { itemToDelete = null }) {
                        Text(text = "انصراف")
                    }
                }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Bg)
        ) {
            when (val state = uiState) {
                is PantryUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = BrandOrange)
                    }
                }

                is PantryUiState.Error -> {
                    ErrorStateScreen(
                        message = state.message,
                        onRetryClick = { viewModel.loadPantry() }
                    )
                }

                is PantryUiState.Empty -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        PantryHeader(count = 0, onNotificationsClick = onNotificationsClick)
                        PantryEmptyState(onAddClick = {
                            viewModel.resetSheetOperationState()
                            editingItem = null
                            scannedExpiryMillis = null
                            showAddSheet = true
                        })
                    }
                }

                is PantryUiState.Success -> {
                    val items = state.items
                    val filtered = remember(items, query) {
                        if (query.isBlank()) items
                        else {
                            val normalizedQuery = query.normalizeFa()
                            items.filter { it.name.normalizeFa().contains(normalizedQuery, ignoreCase = true) }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                    ) {
                        PantryHeader(count = items.size, onNotificationsClick = onNotificationsClick)

                        SearchField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )

                        if (filtered.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 24.dp, vertical = 48.dp),
                                contentAlignment = Alignment.TopCenter
                            ) {
                                Text(
                                    text = "ماده‌ای با نام «${query.trim()}» در انبار پیدا نشد.",
                                    color = TextSecondary,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = 8.dp,
                                    bottom = 110.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(filtered, key = { it.id }) { item ->
                                    PantryItemCard(
                                        item = item,
                                        onClick = { onItemClick(item) },
                                        onEdit = {
                                            viewModel.resetSheetOperationState()
                                            editingItem = item
                                            scannedExpiryMillis = null
                                            showAddSheet = true
                                        },
                                        onDelete = {
                                            itemToDelete = item
                                        }
                                    )
                                }
                            }
                        }
                    }

                    ExtendedFloatingActionButton(
                        onClick = {
                            viewModel.resetSheetOperationState()
                            editingItem = null
                            scannedExpiryMillis = null
                            showAddSheet = true
                        },
                        containerColor = BrandOrange,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(24.dp),
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = "افزودن ماده جدید",
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        text = {
                            Text(
                                text = "افزودن ماده جدید",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        },
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(bottom = 24.dp, end = 20.dp)
                            .height(56.dp)
                    )
                }
            }

            if (showAddSheet) {
                AddItemSheet(
                    initialItem = editingItem,
                    sheetOperationState = sheetOperationState,
                    initialExpiryMillis = scannedExpiryMillis,
                    canScanExpiry = editingItem != null,
                    onSearchIngredients = { q -> viewModel.searchIngredients(q) },
                    onDismiss = {
                        showAddSheet = false
                        editingItem = null
                        scannedExpiryMillis = null
                        viewModel.resetSheetOperationState()
                    },
                    onScanExpiryClick = {
                        if (editingItem != null) {
                            showAddSheet = false
                            showScanner = true
                        } else {
                            // API بک‌اند به PantryItem.id نیاز دارد؛ ابتدا کالا را ثبت کنید.
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("ابتدا کالا را به یخچال اضافه کنید؛ سپس از ویرایش همان کالا تاریخ را اسکن کنید.")
                            }
                        }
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
                    }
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
                    }
                )
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp)
            )
        }
    }
}

@Composable
private fun PantryHeader(count: Int, onNotificationsClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = "انبار من", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = "${count.toFa()} قلم کالا موجود", fontSize = 13.sp, color = TextSecondary)
        }
        IconButton(onClick = onNotificationsClick) {
            Icon(imageVector = Icons.Outlined.Notifications, contentDescription = "اعلان‌ها", tint = BrandOrange)
        }
    }
}

@Composable
private fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(SurfaceColor, RoundedCornerShape(16.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Outlined.Search,
            contentDescription = "جستجو",
            tint = TextSecondary,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(modifier = Modifier.weight(1f)) {
            if (value.isEmpty()) {
                Text(text = "جستجو در انبار...", color = TextSecondary, fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                textStyle = TextStyle(color = TextPrimary, fontSize = 14.sp, textAlign = TextAlign.Start),
                cursorBrush = SolidColor(BrandOrange),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun PantryItemCard(
    item: PantryItem,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(SurfaceColor, RoundedCornerShape(16.dp))
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = "ویرایش کالا",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.quantity,
                fontSize = 13.sp,
                color = TextSecondary
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ExpiryChip(item = item)
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteOutline,
                    contentDescription = "حذف کالا",
                    tint = DangerText,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun ExpiryChip(item: PantryItem) {
    val days = item.daysLeft ?: 0
    val (background, foreground, label) = when (item.status()) {
        ExpiryStatus.Expired -> Triple(DangerBg, DangerText, "منقضی شده")
        ExpiryStatus.Urgent -> Triple(DangerBg, DangerText, formatRemainingDays(days))
        ExpiryStatus.Warning -> Triple(YellowBg, YellowText, formatRemainingDays(days))
        ExpiryStatus.Safe -> Triple(SafeGreenBg, SafeGreenText, formatRemainingDays(days))
        ExpiryStatus.None -> Triple(NeutralBg, TextSecondary, "بدون تاریخ")
    }

    Column(
        horizontalAlignment = Alignment.End
    ) {
        Box(
            modifier = Modifier
                .background(background, RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text(
                text = label,
                color = foreground,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }

        if (item.expiryLabel != null && item.expiryLabel != "بدون انقضا" && item.expiryLabel != "بدون تاریخ") {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = item.expiryLabel.toFaDigits(),
                color = TextSecondary,
                fontSize = 10.sp
            )
        }
    }
}

private fun String.toFaDigits(): String =
    this.map { if (it in '0'..'9') '۰' + (it - '0') else it }.joinToString("")

private fun formatRemainingDays(days: Int): String {
    if (days < 0) return "منقضی شده"
    if (days == 0) return "امروز انقضا"

    val years = days / 365
    val remainingAfterYears = days % 365
    val months = remainingAfterYears / 30
    val remDays = remainingAfterYears % 30

    val parts = mutableListOf<String>()
    if (years > 0) parts.add("${years.toFa()} سال")
    if (months > 0) parts.add("${months.toFa()} ماه")
    if (remDays > 0 && years == 0) parts.add("${remDays.toFa()} روز")
    else if (years > 0 && months == 0 && remDays > 0) parts.add("${remDays.toFa()} روز")

    if (parts.isEmpty()) return "${days.toFa()} روز مانده"
    return parts.joinToString(" و ") + " مانده"
}

@Composable
private fun PantryEmptyState(onAddClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp)
            .padding(bottom = 80.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Outlined.Kitchen,
            contentDescription = null,
            tint = BrandOrange,
            modifier = Modifier.size(80.dp)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "انبارت خالیه!",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = TextPrimary
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "موادی که در خانه داری را اضافه کن تا بتوانیم برایت غذا پیشنهاد بدهیم.",
            fontSize = 14.sp,
            color = TextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(28.dp))
        Button(
            onClick = onAddClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = BrandOrange,
                contentColor = Color.White
            ),
            shape = RoundedCornerShape(22.dp),
            contentPadding = PaddingValues(horizontal = 36.dp, vertical = 16.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "افزودن اولین ماده",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
