package com.example.sofrehyar.ui.pantry

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import kotlinx.coroutines.delay
import java.util.Calendar

private val baseUnits = listOf("عدد", "گرم", "کیلوگرم", "لیتر", "بسته", "پیمانه")
private val autocompleteSuggestions = listOf("آووکادو تازه", "اسفناج ارگانیک", "توت‌فرنگی تازه", "سینه مرغ")
private val storageLocations = listOf("یخچال", "فریزر", "کابینت")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemSheet(
    initialItem: PantryItem? = null,
    sheetOperationState: SheetOperationState = SheetOperationState.Idle,
    initialExpiryMillis: Long? = null,
    onSearchIngredients: suspend (String) -> List<IngredientDto>,
    onDismiss: () -> Unit,
    onScanExpiryClick: () -> Unit = {},
    onAddToShoppingList: ((name: String, quantity: Double, unit: String) -> Unit)? = { _, _, _ -> },
    onSubmit: (ingredientId: Int, quantity: Double, unit: String, expiryDateMillis: Long?) -> Unit,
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

        var searchQuery by remember(initialItem) { mutableStateOf(initialItem?.name ?: "") }
        var selectedIngredient by remember(initialItem) {
            mutableStateOf<IngredientDto?>(
                if (initialItem != null && initialItem.ingredientId != null) {
                    IngredientDto(
                        id = initialItem.ingredientId,
                        name = initialItem.name,
                        category = null,
                        defaultUnit = parsedQuantity?.second,
                    )
                } else null,
            )
        }

        var isSearching by remember { mutableStateOf(false) }
        var searchResults by remember { mutableStateOf<List<IngredientDto>>(emptyList()) }
        var hasSearched by remember { mutableStateOf(false) }

        var selectedLocation by remember { mutableStateOf("یخچال") }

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
                delay(300)
                searchResults = onSearchIngredients(query)
                isSearching = false
                hasSearched = true
            } else {
                isSearching = false
                searchResults = emptyList()
                hasSearched = false
            }
        }

        var quantity by remember(initialItem) { mutableStateOf(parsedQuantity?.first ?: "2") }
        var unit by remember(initialItem) {
            mutableStateOf(
                parsedQuantity?.second?.takeIf { it in availableUnits }
                    ?: selectedIngredient?.defaultUnit?.takeIf { it in availableUnits }
                    ?: availableUnits.first(),
            )
        }
        var expiryMillis by remember(initialItem, initialExpiryMillis) {
            mutableStateOf(
                initialExpiryMillis
                    ?: initialItem?.expiryLabel?.let { JalaliDateUtils.parseJalaliStringToMillis(it) },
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
        val hasValidIngredient = isEditing || (selectedIngredient != null && selectedIngredient!!.id > 0) || searchQuery.isNotBlank()
        val isBusy = sheetOperationState is SheetOperationState.Loading
        val canSubmit = hasValidIngredient && qty != null && qty > 0 && !isBusy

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
                bottomEnd = CornerSize(0.dp),
            ),
            containerColor = SofrehColors.Canvas,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Sheet Handle
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(4.dp)
                            .background(SofrehColors.Hairline, CircleShape),
                    )
                }

                // Header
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
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = SofrehColors.Paper,
                            border = BorderStroke(1.dp, SofrehColors.Hairline),
                            modifier = Modifier
                                .size(36.dp)
                                .shadow(2.dp, CircleShape),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "بستن",
                                    tint = SofrehColors.Ink,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "آشپزخانه من",
                                style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = if (isEditing) "ویرایش ماده غذایی" else "افزودن ماده غذایی",
                                style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                        }
                    }
                }

                // Error message banner
                if (sheetOperationState is SheetOperationState.Error) {
                    Surface(
                        color = SofrehColors.Coral.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Outlined.Info,
                                contentDescription = null,
                                tint = SofrehColors.Coral,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = sheetOperationState.message,
                                color = SofrehColors.Ink,
                                style = SofrehText.Body,
                            )
                        }
                    }
                }

                // Quick Scan Option: Expiration OCR
                Surface(
                    onClick = onScanExpiryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(SofrehColors.SageSoft, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.DocumentScanner,
                                contentDescription = null,
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "اسکن تاریخ انقضا با دوربین",
                                style = SofrehText.Title.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                            Text(
                                text = "برای تشخیص خودکار تاریخ انقضای کالا",
                                style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                            )
                        }
                    }
                }

                // Clean Form Card
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(20.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        // Ingredient Name + Autocomplete
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = "نام ماده غذایی", style = SofrehText.FieldLabel)

                            if (selectedIngredient != null || isEditing) {
                                val displayName = selectedIngredient?.name ?: initialItem?.name.orEmpty()
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SofrehColors.RoseSoft, RoundedCornerShape(12.dp))
                                        .border(1.dp, SofrehColors.Rose, RoundedCornerShape(12.dp))
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CheckCircle,
                                        contentDescription = null,
                                        tint = SofrehColors.Rose,
                                        modifier = Modifier.size(20.dp),
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = displayName,
                                        style = SofrehText.FieldInput.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (!isEditing) {
                                        TextButton(
                                            onClick = {
                                                selectedIngredient = null
                                                searchQuery = ""
                                                searchResults = emptyList()
                                            },
                                        ) {
                                            Text("تغییر", style = SofrehText.Link)
                                        }
                                    }
                                }
                            } else {
                                OutlinedTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    placeholder = { Text("جستجوی نام ماده...", style = SofrehText.FieldPlaceholder) },
                                    textStyle = SofrehText.FieldInput,
                                    leadingIcon = {
                                        if (isSearching) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp,
                                                color = SofrehColors.Rose,
                                            )
                                        } else {
                                            Icon(Icons.Outlined.Search, null, tint = SofrehColors.Muted)
                                        }
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SofrehColors.Rose,
                                        unfocusedBorderColor = SofrehColors.Hairline,
                                        focusedContainerColor = SofrehColors.Canvas,
                                        unfocusedContainerColor = SofrehColors.Canvas,
                                    ),
                                )

                                // Autocomplete chips
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    autocompleteSuggestions.forEach { suggestion ->
                                        Surface(
                                            onClick = {
                                                searchQuery = suggestion
                                                selectedIngredient = IngredientDto(id = 999, name = suggestion, category = null, defaultUnit = "عدد")
                                                searchResults = emptyList()
                                            },
                                            shape = RoundedCornerShape(50),
                                            color = SofrehColors.Canvas,
                                            border = BorderStroke(1.dp, SofrehColors.Hairline),
                                        ) {
                                            Text(
                                                text = suggestion,
                                                style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SofrehColors.Ink),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            )
                                        }
                                    }
                                }

                                AnimatedVisibility(visible = searchResults.isNotEmpty()) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = SofrehColors.Paper,
                                        tonalElevation = 2.dp,
                                    ) {
                                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                            searchResults.forEach { item ->
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .clickable {
                                                            selectedIngredient = item
                                                            searchQuery = item.name
                                                            searchResults = emptyList()
                                                        }
                                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                ) {
                                                    Icon(Icons.Outlined.Inventory2, null, tint = SofrehColors.Rose, modifier = Modifier.size(18.dp))
                                                    Spacer(Modifier.width(10.dp))
                                                    Text(text = item.name, style = SofrehText.FieldInput, modifier = Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Quantity & Unit
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(text = "مقدار", style = SofrehText.FieldLabel)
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
                                    textStyle = SofrehText.FieldInput,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SofrehColors.Rose,
                                        unfocusedBorderColor = SofrehColors.Hairline,
                                        focusedContainerColor = SofrehColors.Canvas,
                                        unfocusedContainerColor = SofrehColors.Canvas,
                                    ),
                                )
                            }

                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(text = "واحد", style = SofrehText.FieldLabel)
                                ExposedDropdownMenuBox(
                                    expanded = unitMenuOpen,
                                    onExpandedChange = { unitMenuOpen = it },
                                ) {
                                    OutlinedTextField(
                                        value = unit,
                                        onValueChange = {},
                                        readOnly = true,
                                        textStyle = SofrehText.FieldInput,
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                            .fillMaxWidth(),
                                        trailingIcon = { Icon(Icons.Filled.KeyboardArrowDown, null) },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SofrehColors.Rose,
                                            unfocusedBorderColor = SofrehColors.Hairline,
                                            focusedContainerColor = SofrehColors.Canvas,
                                            unfocusedContainerColor = SofrehColors.Canvas,
                                        ),
                                    )
                                    ExposedDropdownMenu(
                                        expanded = unitMenuOpen,
                                        onDismissRequest = { unitMenuOpen = false },
                                    ) {
                                        availableUnits.forEach { u ->
                                            DropdownMenuItem(
                                                text = { Text(u) },
                                                onClick = { unit = u; unitMenuOpen = false },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Expiry Date
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(text = "تاریخ انقضا", style = SofrehText.FieldLabel)
                            val dateFieldInteractionSource = remember { MutableInteractionSource() }
                            LaunchedEffect(dateFieldInteractionSource) {
                                dateFieldInteractionSource.interactions.collect { interaction ->
                                    if (interaction is PressInteraction.Release) {
                                        showDatePicker = true
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = expiryMillis?.let { JalaliDateUtils.formatDate(it) } ?: "۱۴۰۵/۰۹/۲۹",
                                onValueChange = {},
                                readOnly = true,
                                interactionSource = dateFieldInteractionSource,
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = SofrehText.FieldInput,
                                leadingIcon = {
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(Icons.Outlined.CalendarMonth, contentDescription = "تقویم", tint = SofrehColors.Muted)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SofrehColors.Rose,
                                    unfocusedBorderColor = SofrehColors.Hairline,
                                    focusedContainerColor = SofrehColors.Canvas,
                                    unfocusedContainerColor = SofrehColors.Canvas,
                                ),
                            )
                        }

                        // Storage Location
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(text = "محل نگهداری", style = SofrehText.FieldLabel)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                storageLocations.forEach { loc ->
                                    val isLocSelected = selectedLocation == loc
                                    Surface(
                                        onClick = { selectedLocation = loc },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(50),
                                        color = if (isLocSelected) SofrehColors.Rose else SofrehColors.Canvas,
                                        border = if (isLocSelected) null else BorderStroke(1.dp, SofrehColors.Hairline),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = loc,
                                                style = SofrehText.Caption.copy(
                                                    fontWeight = if (isLocSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isLocSelected) SofrehColors.Ink else SofrehColors.Ink,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        // Submit Button
                        GradientButton(
                            text = if (isEditing) "ذخیره تغییرات ماده" else "ثبت در آشپزخانه من",
                            icon = Icons.Filled.Check,
                            enabled = canSubmit,
                            onClick = {
                                val ingredientId = selectedIngredient?.id ?: initialItem?.ingredientId ?: 1
                                val finalName = selectedIngredient?.name ?: searchQuery.trim().ifBlank { initialItem?.name ?: "" }
                                qty?.let { validQty ->
                                    onSubmit(ingredientId, validQty, unit, expiryMillis)
                                }
                            },
                        )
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
                },
            )
        }
    }
}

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
private fun JalaliDatePickerDialog(
    initialMillis: Long?,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit,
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
                verticalAlignment = Alignment.CenterVertically,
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
                    fontWeight = FontWeight.Bold,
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
                        Text(dayName, fontWeight = FontWeight.Bold, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center, color = SofrehColors.Rose)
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
                                                if (isSelected) SofrehColors.Rose else Color.Transparent,
                                                shape = RoundedCornerShape(50),
                                            )
                                            .clickable { selectedDay = dayNum },
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = dayNum.toFa(),
                                            color = if (isSelected) SofrehColors.Paper else SofrehColors.Ink,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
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
        },
    )
}