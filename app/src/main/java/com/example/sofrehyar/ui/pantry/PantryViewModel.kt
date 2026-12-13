package com.example.sofrehyar.ui.pantry

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sofrehyar.core.network.IngredientDto
import com.example.sofrehyar.core.network.PantryApiService
import com.example.sofrehyar.core.network.PantryPatchRequestDto
import com.example.sofrehyar.core.network.PantryRequestDto
import com.example.sofrehyar.core.network.PantryResponseItemDto
import com.example.sofrehyar.core.util.JalaliDateUtils
import com.example.sofrehyar.ui.shopping.ShoppingItem
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

sealed interface PantryUiState {
    object Loading : PantryUiState
    data class Success(val items: List<PantryItem>) : PantryUiState
    object Empty : PantryUiState
    data class Error(val message: String) : PantryUiState
}

sealed interface SheetOperationState {
    object Idle : SheetOperationState
    object Loading : SheetOperationState
    object Success : SheetOperationState
    data class Error(val message: String) : SheetOperationState
}

class PantryViewModel(private val apiService: PantryApiService) : ViewModel() {

    private val _uiState = MutableStateFlow<PantryUiState>(PantryUiState.Loading)
    val uiState: StateFlow<PantryUiState> = _uiState.asStateFlow()

    private val _sheetOperationState = MutableStateFlow<SheetOperationState>(SheetOperationState.Idle)
    val sheetOperationState: StateFlow<SheetOperationState> = _sheetOperationState.asStateFlow()

    private val _userMessage = MutableSharedFlow<String>()
    val userMessage: SharedFlow<String> = _userMessage.asSharedFlow()

    companion object {
        // واژه‌نامه کمکی انگلیسی به فارسی برای جستجو در دیتابیس فارسی
        private val ENGLISH_TO_PERSIAN_MAP = mapOf(
            "milk" to "شیر",
            "yogurt" to "ماست",
            "cheese" to "پنیر",
            "egg" to "تخم مرغ",
            "eggs" to "تخم مرغ",
            "bread" to "نان",
            "rice" to "برنج",
            "chicken" to "مرغ",
            "meat" to "گوشت",
            "beef" to "گوشت",
            "tomato" to "گوجه فرنگی",
            "tomatoes" to "گوجه فرنگی",
            "potato" to "سیب زمینی",
            "potatoes" to "سیب زمینی",
            "onion" to "پیاز",
            "onions" to "پیاز",
            "garlic" to "سیر",
            "butter" to "کره",
            "cream" to "خامه",
            "oil" to "روغن",
            "sugar" to "شکر",
            "salt" to "نمک",
            "apple" to "سیب",
            "banana" to "موز",
            "cucumber" to "خیار",
            "carrot" to "هویج",
            "tea" to "چای",
            "coffee" to "قهوه",
            "pasta" to "ماکارونی",
            "macaroni" to "ماکارونی",
            "mushroom" to "قارچ",
            "mushrooms" to "قارچ",
            "fish" to "ماهی",
            "pepper" to "فلفل",
            "lemon" to "لیمو",
            "sausage" to "کالباس"
        )
    }

    init {
        loadPantry()
    }

    fun loadPantry(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent || _uiState.value !is PantryUiState.Success) {
                _uiState.value = PantryUiState.Loading
            }
            try {
                val response = apiService.getPantry()
                if (response.isSuccessful && response.body() != null) {
                    val dtoList = response.body()!!
                    Log.d("PANTRY_API", "Loaded ${dtoList.size} items from server.")
                    val uiItems = dtoList.map { it.toUiModel() }
                    _uiState.value = if (uiItems.isEmpty()) {
                        PantryUiState.Empty
                    } else {
                        PantryUiState.Success(uiItems)
                    }
                } else if (!silent || _uiState.value !is PantryUiState.Success) {
                    val errorMsg = when (response.code()) {
                        401 -> "نشست شما منقضی شده است. لطفاً دوباره وارد شوید."
                        else -> "خطا در بارگذاری انبار: کد ${response.code()}"
                    }
                    _uiState.value = PantryUiState.Error(errorMsg)
                }
            } catch (e: Exception) {
                Log.e("PANTRY_API", "Error loading pantry", e)
                if (!silent || _uiState.value !is PantryUiState.Success) {
                    _uiState.value = PantryUiState.Error("عدم برقراری ارتباط با سرور. لطفاً اتصال اینترنت را بررسی کنید.")
                }
            }
        }
    }

    suspend fun searchIngredients(query: String): List<IngredientDto> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()

        try {
            // ۱. ابتدا جستجوی مستقیم عبارت وارد شده
            val response = apiService.searchIngredients(trimmed, limit = 10)
            if (response.isSuccessful && !response.body().isNullOrEmpty()) {
                return response.body()!!
            }

            // ۲. اگر پاسخی نداشت و کاربر انگلیسی تایپ کرده بود، جستجو با معادل فارسی
            val lower = trimmed.lowercase(Locale.ROOT)
            val persianAlias = ENGLISH_TO_PERSIAN_MAP[lower]
            if (!persianAlias.isNullOrBlank()) {
                val aliasResponse = apiService.searchIngredients(persianAlias, limit = 10)
                if (aliasResponse.isSuccessful && !aliasResponse.body().isNullOrEmpty()) {
                    return aliasResponse.body()!!
                }
            }
        } catch (e: Exception) {
            Log.e("PANTRY_API", "Error searching ingredients", e)
        }
        return emptyList()
    }

    fun addItem(ingredientId: Int, quantity: Double, unit: String, expiryDateMillis: Long?) {
        if (ingredientId <= 0) {
            _sheetOperationState.value = SheetOperationState.Error("لطفاً یک ماده غذایی معتبر را انتخاب کنید.")
            return
        }

        viewModelScope.launch {
            _sheetOperationState.value = SheetOperationState.Loading
            try {
                val formattedDate = expiryDateMillis?.let { JalaliDateUtils.formatMillisToIsoDate(it) }

                val request = PantryRequestDto(
                    ingredientId = ingredientId,
                    quantity = quantity,
                    unit = unit,
                    expiryDate = formattedDate
                )

                val response = apiService.addItem(request)
                if (response.isSuccessful) {
                    _sheetOperationState.value = SheetOperationState.Success
                    loadPantry(silent = true)
                } else {
                    val code = response.code()
                    val errorMsg = when (code) {
                        401 -> "نشست شما منقضی شده است. لطفاً دوباره وارد شوید."
                        422 -> "اطلاعات ارسالی نامعتبر است (مقدار باید بیشتر از صفر باشد)."
                        else -> "خطا در افزودن کالا: کد $code"
                    }
                    _sheetOperationState.value = SheetOperationState.Error(errorMsg)
                }
            } catch (e: Exception) {
                Log.e("PANTRY_API", "Exception adding item", e)
                _sheetOperationState.value = SheetOperationState.Error("خطا در برقراری ارتباط با سرور.")
            }
        }
    }

    fun updateItem(itemId: Long, quantity: Double, unit: String, expiryDateMillis: Long?) {
        viewModelScope.launch {
            _sheetOperationState.value = SheetOperationState.Loading
            try {
                val formattedDate = expiryDateMillis?.let { JalaliDateUtils.formatMillisToIsoDate(it) }

                val request = PantryPatchRequestDto(
                    quantity = quantity,
                    unit = unit,
                    expiryDate = formattedDate,
                    includeNullExpiryDate = (formattedDate == null)
                )

                val response = apiService.updateItem(itemId, request)
                if (response.isSuccessful) {
                    _sheetOperationState.value = SheetOperationState.Success
                    loadPantry(silent = true)
                } else {
                    val code = response.code()
                    val errorMsg = when (code) {
                        401 -> "نشست کاربری منقضی شده است."
                        404 -> "کالای مورد نظر در انبار یافت نشد."
                        422 -> "اطلاعات ویرایش نامعتبر است."
                        else -> "خطا در ویرایش کالا: کد $code"
                    }
                    _sheetOperationState.value = SheetOperationState.Error(errorMsg)
                }
            } catch (e: Exception) {
                Log.e("PANTRY_API", "Exception updating item", e)
                _sheetOperationState.value = SheetOperationState.Error("خطا در برقراری ارتباط با سرور.")
            }
        }
    }

    fun deleteItem(itemId: Long) {
        viewModelScope.launch {
            try {
                val response = apiService.deleteItem(itemId)
                if (response.isSuccessful) {
                    loadPantry(silent = true)
                } else {
                    val msg = if (response.code() == 401) {
                        "نشست کاربری منقضی شده است."
                    } else {
                        "خطا در حذف کالا (کد ${response.code()})"
                    }
                    _userMessage.emit(msg)
                }
            } catch (e: Exception) {
                Log.e("PANTRY_API", "Exception deleting item", e)
                _userMessage.emit("عدم برقراری ارتباط با سرور برای حذف کالا.")
            }
        }
    }

    fun resetSheetOperationState() {
        _sheetOperationState.value = SheetOperationState.Idle
    }

    fun transferShoppingItems(items: List<ShoppingItem>) {
        if (items.isEmpty()) return
        viewModelScope.launch {
            for (item in items) {
                val (quantity, unit) = parseShoppingAmount(item.amount) ?: (1.0 to "piece")
                val ingredients = searchIngredients(item.name)
                val ingredientId = ingredients.firstOrNull()?.id
                if (ingredientId != null) {
                    try {
                        val request = PantryRequestDto(
                            ingredientId = ingredientId,
                            quantity = quantity,
                            unit = unit,
                            expiryDate = null
                        )
                        apiService.addItem(request)
                    } catch (e: Exception) {
                        Log.e("PANTRY_API", "Error transferring shopping item ${item.name}", e)
                    }
                }
            }
            loadPantry(silent = true)
        }
    }

    private fun parseShoppingAmount(raw: String): Pair<Double, String>? {
        val normalized = raw.map { ch ->
            when (ch) {
                '۰' -> '0'; '۱' -> '1'; '۲' -> '2'; '۳' -> '3'; '۴' -> '4'
                '۵' -> '5'; '۶' -> '6'; '۷' -> '7'; '۸' -> '8'; '۹' -> '9'
                else -> ch
            }
        }.joinToString("").trim()
        if (normalized.isBlank() || normalized == "بدون مقدار") return null
        val match = Regex("^([0-9]+(?:\\.[0-9]+)?)\\s*(.*)$").find(normalized) ?: return null
        val quantity = match.groupValues[1].toDoubleOrNull() ?: return null
        val unitLabel = match.groupValues[2].trim()
        val unit = when (unitLabel) {
            "گرم" -> "g"
            "کیلو", "کیلوگرم" -> "kg"
            "میلی‌لیتر" -> "ml"
            "لیتر" -> "l"
            "پیمانه" -> "cup"
            "قاشق غذاخوری" -> "tbsp"
            "قاشق چای‌خوری" -> "tsp"
            "عدد", "دانه", "بسته", "" -> "piece"
            else -> if (unitLabel.isNotBlank()) unitLabel else "piece"
        }
        return quantity to unit
    }

    private fun PantryResponseItemDto.toUiModel(): PantryItem {
        val qtyDisplay = "${quantity.toInt().takeIf { quantity % 1.0 == 0.0 } ?: quantity} $unit"
        val resolvedName = this.ingredient?.name ?: this.name ?: "ماده غذایی"

        val calculatedDaysLeft: Int? = this.daysLeft ?: JalaliDateUtils.calculateDaysLeft(this.expiryDate)
        val jalaliDateString: String? = JalaliDateUtils.formatIsoDateToJalali(this.expiryDate)

        return PantryItem(
            id = this.id,
            ingredientId = this.ingredientId ?: this.ingredient?.id,
            name = resolvedName,
            quantity = qtyDisplay,
            expiryLabel = jalaliDateString ?: "بدون انقضا",
            daysLeft = calculatedDaysLeft
        )
    }
}
