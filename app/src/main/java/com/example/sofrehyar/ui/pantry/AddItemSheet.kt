package com.example.sofrehyar.ui.pantry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DocumentScanner
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.network.IngredientDto
import com.example.sofrehyar.core.util.JalaliDateUtils
import com.example.sofrehyar.core.util.toFa
import kotlinx.coroutines.delay
import java.util.Calendar

private val baseUnits = listOf("عدد", "گرم", "کیلوگرم", "لیتر", "بسته", "پیمانه")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemSheet(
    initialItem: PantryItem? = null,
    sheetOperationState: SheetOperationState = SheetOperationState.Idle,
    initialExpiryMillis: Long? = null,
    canScanExpiry: Boolean = true,
    onSearchIngredients: suspend (String) -> List<IngredientDto>,
    onDismiss: () -> Unit,
    onScanExpiryClick: () -> Unit = {}, // کال‌بک برای باز کردن اسکنر با دوربین
    onAddToShoppingList: ((name: String, quantity: Double, unit: String) -> Unit)? = { _, _, _ -> },
    onSubmit: (ingredientId: Int, quantity: Double, unit: String, expiryDateMillis: Long?) -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

        val parsedQuantity = remember(initialItem) {
            initialItem?.let { parseQuantityAndUnit(it.quantity) }
        }

        val availableUnits = remember(initialItem) {
            val existingUnit = parsedQuantity?.second
            if (!existingUnit.isNullOrBlank() && existingUnit !in baseUnits) {
                baseUnits + existingUnit
            } else {
                baseUnits
            }
        }

        // Ingredient state
        var searchQuery by remember(initialItem) { mutableStateOf(initialItem?.name ?: "") }
        var selectedIngredient by remember(initialItem) {
            mutableStateOf<IngredientDto?>(
                if (initialItem != null && initialItem.ingredientId != null) {
                    IngredientDto(
                        id = initialItem.ingredientId,
                        name = initialItem.name,
                        category = null,
                        defaultUnit = parsedQuantity?.second
                    )
                } else null
            )
        }

        var isSearching by remember { mutableStateOf(false) }
        var searchResults by remember { mutableStateOf<List<IngredientDto>>(emptyList()) }
        var hasSearched by remember { mutableStateOf(false) }

        // Debounced search
        LaunchedEffect(searchQuery, selectedIngredient) {
            if (selectedIngredient != null && searchQuery == selectedIngredient?.name) {
                isSearching = false
                searchResults = emptyList()
                return@LaunchedEffect
            }

            val query = searchQuery.trim()
            if (query.length >= 2) {
                isSearching = true
                delay(300) // Debounce 300ms
                searchResults = onSearchIngredients(query)
                isSearching = false
                hasSearched = true
            } else {
                isSearching = false
                searchResults = emptyList()
                hasSearched = false
            }
        }

        var quantity by remember(initialItem) { mutableStateOf(parsedQuantity?.first ?: "") }
        var unit by remember(initialItem) {
            mutableStateOf(
                parsedQuantity?.second?.takeIf { it in availableUnits }
                    ?: selectedIngredient?.defaultUnit?.takeIf { it in availableUnits }
                    ?: availableUnits.first()
            )
        }
        var expiryMillis by remember(initialItem, initialExpiryMillis) {
            mutableStateOf(
                initialExpiryMillis
                    ?: initialItem?.expiryLabel?.let { JalaliDateUtils.parseJalaliStringToMillis(it) }
            )
        }

        LaunchedEffect(initialExpiryMillis) {
            if (initialExpiryMillis != null) {
                expiryMillis = initialExpiryMillis
            }
        }

        var unitMenuOpen by remember { mutableStateOf(false) }
        var showDatePicker by remember { mutableStateOf(false) }

        val normalizedQtyStr = JalaliDateUtils.convertPersianToEnglishDigits(quantity)
        val qty = normalizedQtyStr.toDoubleOrNull()
        val isEditing = initialItem != null
        val hasValidIngredient = isEditing || (selectedIngredient != null && selectedIngredient!!.id > 0)
        val isBusy = sheetOperationState is SheetOperationState.Loading
        val canSubmit = hasValidIngredient && qty != null && qty > 0 && !isBusy

        // Auto dismiss on success
        LaunchedEffect(sheetOperationState) {
            if (sheetOperationState is SheetOperationState.Success) {
                onDismiss()
            }
        }

        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            shape = MaterialTheme.shapes.extraLarge.copy(
                bottomStart = CornerSize(0.dp),
                bottomEnd = CornerSize(0.dp)
            ),
            containerColor = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
                    .imePadding()
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (isEditing) "ویرایش ماده غذایی" else "افزودن ماده غذایی",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Outlined.Close, contentDescription = "بستن")
                    }
                }
                Text(
                    if (isEditing) "اطلاعات کالا در انبار را ویرایش کنید" else "ماده غذایی مورد نظر را جستجو و انتخاب کنید",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(16.dp))

                // Error message banner if server rejected or connection failed
                if (sheetOperationState is SheetOperationState.Error) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = sheetOperationState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                }

                // Autocomplete Ingredient Search Section
                FieldLabel("نام ماده غذایی")

                if (selectedIngredient != null || isEditing) {
                    // Selected Ingredient Card
                    val displayName = selectedIngredient?.name ?: initialItem?.name.orEmpty()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = displayName,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            selectedIngredient?.category?.let { cat ->
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (!isEditing) {
                            TextButton(
                                onClick = {
                                    selectedIngredient = null
                                    searchQuery = ""
                                    searchResults = emptyList()
                                }
                            ) {
                                Text("تغییر", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else {
                    // Search Input Field
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                        },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("مثلاً شیر، تخم‌مرغ، گوجه یا milk") },
                        leadingIcon = {
                            if (isSearching) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Icon(Icons.Outlined.Search, null)
                            }
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    searchResults = emptyList()
                                    hasSearched = false
                                }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "پاک کردن")
                                }
                            }
                        },
                        shape = MaterialTheme.shapes.medium
                    )

                    // Autocomplete Results List
                    AnimatedVisibility(visible = searchResults.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp,
                            shadowElevation = 6.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                searchResults.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                selectedIngredient = item
                                                searchQuery = item.name
                                                searchResults = emptyList()
                                                item.defaultUnit?.let { defUnit ->
                                                    if (defUnit in availableUnits) {
                                                        unit = defUnit
                                                    }
                                                }
                                            }
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Inventory2,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                fontWeight = FontWeight.Medium,
                                                style = MaterialTheme.typography.bodyLarge
                                            )
                                            item.category?.let { cat ->
                                                Text(
                                                    text = cat,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        item.defaultUnit?.let { defUnit ->
                                            Surface(
                                                color = MaterialTheme.colorScheme.surfaceVariant,
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Text(
                                                    text = defUnit,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                                }
                            }
                        }
                    }

                    // No Results Guidance Message
                    if (hasSearched && !isSearching && searchResults.isEmpty() && searchQuery.isNotBlank()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Info,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "ماده‌ای با نام «${searchQuery.trim()}» یافت نشد. لطفاً نام فارسی ماده را وارد کنید (مثلاً: شیر، برنج، پنیر، گوجه).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else if (selectedIngredient == null) {
                        Text(
                            text = "برای افزودن، ماده مورد نظر را از لیست پیشنهادی انتخاب کنید.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Quantity + Unit
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        FieldLabel("مقدار")
                        OutlinedTextField(
                            value = quantity,
                            onValueChange = { v ->
                                val normalized = JalaliDateUtils.convertPersianToEnglishDigits(v)
                                if (normalized.matches(Regex("^\\d*\\.?\\d*$"))) {
                                    quantity = v
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            placeholder = { Text("مثلاً ۱") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = MaterialTheme.shapes.medium
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        FieldLabel("واحد")
                        ExposedDropdownMenuBox(
                            expanded = unitMenuOpen,
                            onExpandedChange = { unitMenuOpen = it }
                        ) {
                            OutlinedTextField(
                                value = unit,
                                onValueChange = {},
                                readOnly = true,
                                modifier = Modifier
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                    .fillMaxWidth(),
                                trailingIcon = {
                                    Icon(Icons.Filled.KeyboardArrowDown, null)
                                },
                                shape = MaterialTheme.shapes.medium
                            )
                            ExposedDropdownMenu(
                                expanded = unitMenuOpen,
                                onDismissRequest = { unitMenuOpen = false }
                            ) {
                                availableUnits.forEach { u ->
                                    DropdownMenuItem(
                                        text = { Text(u) },
                                        onClick = { unit = u; unitMenuOpen = false }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Expiry Date (2-column: Jalali picker on right + Camera scan button on left)
                FieldLabel("تاریخ انقضا (اختیاری)")

                val dateFieldInteractionSource = remember { MutableInteractionSource() }
                LaunchedEffect(dateFieldInteractionSource) {
                    dateFieldInteractionSource.interactions.collect { interaction ->
                        if (interaction is PressInteraction.Release) {
                            showDatePicker = true
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // فیلد انتخاب تقویم شمسی (راست)
                    OutlinedTextField(
                        value = expiryMillis?.let { JalaliDateUtils.formatDate(it) } ?: "",
                        onValueChange = {},
                        readOnly = true,
                        interactionSource = dateFieldInteractionSource,
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("تقویم شمسی") },
                        leadingIcon = {
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(Icons.Outlined.CalendarMonth, contentDescription = "تقویم شمسی")
                            }
                        },
                        trailingIcon = {
                            if (expiryMillis != null) {
                                IconButton(onClick = { expiryMillis = null }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "پاک کردن تاریخ")
                                }
                            }
                        },
                        shape = MaterialTheme.shapes.medium
                    )

                    // دکمه اسکن تاریخ با دوربین (چپ)
                    OutlinedButton(
                        onClick = onScanExpiryClick,
                        enabled = canScanExpiry,
                        modifier = Modifier.height(56.dp),
                        shape = MaterialTheme.shapes.medium,
                        contentPadding = PaddingValues(horizontal = 14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DocumentScanner,
                            contentDescription = "اسکن تاریخ با دوربین",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "اسکن",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    if (canScanExpiry) "می‌توانید تاریخ را دستی انتخاب کنید یا با دوربین از روی بسته‌بندی بخوانید." else "برای استفاده از اسکنر، ابتدا کالا را به یخچال اضافه کنید و سپس از صفحه ویرایش آن اسکن کنید.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 6.dp)
                )

                Spacer(Modifier.height(24.dp))

                // Submit & Add to Shopping List Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onAddToShoppingList != null) {
                        OutlinedButton(
                            onClick = {
                                val itemName = selectedIngredient?.name ?: searchQuery.trim().ifBlank { initialItem?.name ?: "" }
                                qty?.let { validQty ->
                                    onAddToShoppingList(itemName, validQty, unit)
                                }
                            },
                            enabled = (hasValidIngredient || searchQuery.isNotBlank()) && qty != null && qty > 0 && !isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = MaterialTheme.shapes.extraLarge,
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(
                                "افزودن به لیست خرید",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.Filled.ShoppingCart, contentDescription = "لیست خرید")
                        }
                    }

                    Button(
                        onClick = {
                            val ingredientId = selectedIngredient?.id ?: initialItem?.ingredientId ?: 0
                            qty?.let { validQty ->
                                onSubmit(ingredientId, validQty, unit, expiryMillis)
                            }
                        },
                        enabled = canSubmit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        shape = MaterialTheme.shapes.extraLarge
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                if (isEditing) "ذخیره تغییرات" else "افزودن به انبار",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(if (isEditing) Icons.Filled.Check else Icons.Filled.Add, null)
                        }
                    }
                }
            }
        }

        if (showDatePicker) {
            JalaliDatePickerDialog(
                initialMillis = expiryMillis,
                onDismiss = { showDatePicker = false },
                onDateSelected = { millis ->
                    expiryMillis = millis
                    showDatePicker = false
                }
            )
        }
    }
}

// تابع برای تفکیک مقدار عددی و واحد از رشته قبلی کالا (مثل "۱ لیتر")
private fun parseQuantityAndUnit(raw: String): Pair<String, String> {
    val clean = JalaliDateUtils.convertPersianToEnglishDigits(raw.trim())
    val regex = Regex("""^([\d.]+)\s*(.*)$""")
    val match = regex.find(clean)
    return if (match != null) {
        val qtyPart = match.groupValues[1]
        val unitPart = match.groupValues[2].trim()
        Pair(qtyPart, unitPart)
    } else {
        Pair("", "")
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        textAlign = TextAlign.Start
    )
}

@Composable
private fun JalaliDatePickerDialog(
    initialMillis: Long?,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val initialJalali = initialMillis?.let { millis ->
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        JalaliDateUtils.gregorianToJalali(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
    } ?: run {
        val nowCal = Calendar.getInstance()
        JalaliDateUtils.gregorianToJalali(nowCal.get(Calendar.YEAR), nowCal.get(Calendar.MONTH) + 1, nowCal.get(Calendar.DAY_OF_MONTH))
    }

    var selectedYear by remember { mutableStateOf(initialJalali.year) }
    var selectedMonth by remember { mutableStateOf(initialJalali.month) }
    var selectedDay by remember { mutableStateOf(initialJalali.day) }

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val (gY, gM, gD) = JalaliDateUtils.jalaliToGregorian(selectedYear, selectedMonth, selectedDay)
                val cal = Calendar.getInstance().apply {
                    set(gY, gM - 1, gD, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                onDateSelected(cal.timeInMillis)
            }) {
                Text("تأیید")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("انصراف")
            }
        },
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = {
                    if (selectedMonth > 1) {
                        selectedMonth--
                    } else {
                        selectedMonth = 12
                        selectedYear--
                    }
                    val maxDays = JalaliDateUtils.getDaysInJalaliMonth(selectedYear, selectedMonth)
                    if (selectedDay > maxDays) selectedDay = maxDays
                }) {
                    Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }

                Text(
                    "${JalaliDateUtils.jalaliMonths[selectedMonth - 1]} ${selectedYear.toFa()}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = {
                    if (selectedMonth < 12) {
                        selectedMonth++
                    } else {
                        selectedMonth = 1
                        selectedYear++
                    }
                    val maxDays = JalaliDateUtils.getDaysInJalaliMonth(selectedYear, selectedMonth)
                    if (selectedDay > maxDays) selectedDay = maxDays
                }) {
                    Text("‹", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("ش", "ی", "د", "س", "چ", "پ", "ج").forEach { dayName ->
                        Text(dayName, fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center, color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                val daysInMonth = JalaliDateUtils.getDaysInJalaliMonth(selectedYear, selectedMonth)
                val firstDayOffset = JalaliDateUtils.getJalaliFirstDayOfWeek(selectedYear, selectedMonth)
                val totalCells = daysInMonth + firstDayOffset
                val rows = (totalCells + 6) / 7

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (row in 0 until rows) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            for (col in 0 until 7) {
                                val cellIndex = row * 7 + col
                                val dayNum = cellIndex - firstDayOffset + 1
                                if (dayNum in 1..daysInMonth) {
                                    val isSelected = (dayNum == selectedDay)
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                shape = RoundedCornerShape(50)
                                            )
                                            .clickable { selectedDay = dayNum },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNum.toFa(),
                                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.size(36.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    )
}
