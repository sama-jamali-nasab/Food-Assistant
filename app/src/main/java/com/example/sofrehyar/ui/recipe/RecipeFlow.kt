package com.example.sofrehyar.ui.recipe

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import android.content.Intent
import android.os.Environment
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.sofrehyar.core.network.RecipeDocumentApiService
import com.example.sofrehyar.core.network.ShoppingFromRecipeRequestDto
import com.example.sofrehyar.core.network.ShoppingItemCreateDto
import java.io.File
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.sofrehyar.core.network.RetrofitClient
import com.example.sofrehyar.ui.pantry.PantryUiState
import com.example.sofrehyar.ui.pantry.PantryViewModel
import com.example.sofrehyar.ui.shopping.RecipeShortagesScreen
import com.example.sofrehyar.ui.shopping.ShortageItem

private sealed interface RecipeFlowStep {
    object Selection : RecipeFlowStep
    data class Suggestion(
        val mealType: MealType,
        val servings: Int
    ) : RecipeFlowStep
    data class Overview(
        val recipe: SuggestedRecipe,
        val mealType: MealType,
        val servings: Int
    ) : RecipeFlowStep
    data class Shortages(
        val recipe: SuggestedRecipe,
        val mealType: MealType,
        val servings: Int
    ) : RecipeFlowStep
    data class Detail(
        val recipe: SuggestedRecipe,
        val mealType: MealType,
        val servings: Int
    ) : RecipeFlowStep
}

@Composable
fun RecipeFlow(
    pantryViewModel: PantryViewModel = run {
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
    recipeViewModel: RecipeViewModel = run {
        val context = LocalContext.current
        val apiService = remember(context) { RetrofitClient.getRecipeApiService(context) }
        viewModel(
            factory = object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return RecipeViewModel(apiService) as T
                }
            }
        )
    }
) {
    val context = LocalContext.current
    val documentApi = remember(context) { RetrofitClient.getRecipeDocumentApiService(context) }
    val shoppingApi = remember(context) { RetrofitClient.getShoppingApiService(context) }
    val coroutineScope = rememberCoroutineScope()
    var currentStep by remember { mutableStateOf<RecipeFlowStep>(RecipeFlowStep.Selection) }
    val pantryUiState by pantryViewModel.uiState.collectAsState()
    val suggestionState by recipeViewModel.suggestionState.collectAsState()

    // بارگذاری آخرین لیست انبار هنگام ورود به جریان پیشنهاد پخت
    LaunchedEffect(Unit) {
        pantryViewModel.loadPantry(silent = true)
    }

    val pantryIngredients = remember(pantryUiState) {
        when (val state = pantryUiState) {
            is PantryUiState.Success -> state.items.mapIndexed { index, item ->
                PantryIngredient(
                    id = item.ingredientId ?: (item.id.toInt().takeIf { it != 0 } ?: (index + 1)),
                    name = item.name,
                    isSelected = true
                )
            }
            else -> emptyList()
        }
    }

    when (val step = currentStep) {
        is RecipeFlowStep.Selection -> {
            RecipeSelectionScreen(
                pantryItems = pantryIngredients,
                onSuggestClick = { mealType, servings, _ ->
                    recipeViewModel.fetchSuggestions(mealType, servings, isRefresh = false)
                    currentStep = RecipeFlowStep.Suggestion(mealType, servings)
                }
            )
        }

        is RecipeFlowStep.Suggestion -> {
            BackHandler {
                recipeViewModel.cancelSuggestions()
                currentStep = RecipeFlowStep.Selection
            }
            RecipeSuggestionScreen(
                mealType = step.mealType,
                servings = step.servings,
                state = suggestionState,
                onRefresh = {
                    recipeViewModel.fetchSuggestions(step.mealType, step.servings, isRefresh = true)
                },
                onRecipeClick = { recipe ->
                    currentStep = RecipeFlowStep.Overview(recipe, step.mealType, step.servings)
                },
                onBackClick = {
                    recipeViewModel.cancelSuggestions()
                    currentStep = RecipeFlowStep.Selection
                },
                onCancelClick = {
                    recipeViewModel.cancelSuggestions()
                    currentStep = RecipeFlowStep.Selection
                }
            )
        }

        is RecipeFlowStep.Overview -> {
            BackHandler {
                currentStep = RecipeFlowStep.Suggestion(step.mealType, step.servings)
            }
            RecipeOverviewScreen(
                recipe = step.recipe,
                servings = step.servings,
                onBackClick = {
                    currentStep = RecipeFlowStep.Suggestion(step.mealType, step.servings)
                },
                onStartCooking = {
                    currentStep = RecipeFlowStep.Detail(step.recipe, step.mealType, step.servings)
                },
                onViewShortages = {
                    currentStep = RecipeFlowStep.Shortages(step.recipe, step.mealType, step.servings)
                }
            )
        }

        is RecipeFlowStep.Shortages -> {
            BackHandler {
                currentStep = RecipeFlowStep.Overview(step.recipe, step.mealType, step.servings)
            }
            val shortagesItems = step.recipe.missingIngredients.mapIndexed { index, name ->
                ShortageItem(
                    id = index.toString(),
                    name = name,
                    amount = "مورد نیاز",
                    isSelected = true
                )
            }.ifEmpty {
                listOf(ShortageItem("1", "مواد اولیه", "مورد نیاز", true))
            }
            RecipeShortagesScreen(
                recipeName = step.recipe.title,
                initialItems = shortagesItems,
                onBackClick = {
                    currentStep = RecipeFlowStep.Overview(step.recipe, step.mealType, step.servings)
                },
                onAddToShoppingList = { selectedItems ->
                    coroutineScope.launch {
                        try {
                            val recipeId = step.recipe.serverId
                            val allSelected = selectedItems.size == shortagesItems.size
                            if (recipeId != null && allSelected) {
                                val response = shoppingApi.addFromRecipe(ShoppingFromRecipeRequestDto(recipeId))
                                if (response.isSuccessful) {
                                    Toast.makeText(context, "مواد کمبود به لیست خرید اضافه شدند.", Toast.LENGTH_SHORT).show()
                                } else Toast.makeText(context, "افزودن مواد دستور به لیست خرید ناموفق بود.", Toast.LENGTH_LONG).show()
                            } else {
                                var successCount = 0
                                selectedItems.forEach { selected ->
                                    val response = shoppingApi.addItem(ShoppingItemCreateDto(name = selected.name))
                                    if (response.isSuccessful) successCount++
                                }
                                Toast.makeText(context, "$successCount قلم به لیست خرید اضافه شد.", Toast.LENGTH_SHORT).show()
                            }
                        } catch (_: Exception) {
                            Toast.makeText(context, "ارتباط با سرور برقرار نشد.", Toast.LENGTH_LONG).show()
                        }
                        currentStep = RecipeFlowStep.Overview(step.recipe, step.mealType, step.servings)
                    }
                }
            )
        }

        is RecipeFlowStep.Detail -> {
            BackHandler {
                currentStep = RecipeFlowStep.Overview(step.recipe, step.mealType, step.servings)
            }
            RecipeDetailScreen(
                recipe = step.recipe,
                onBackClick = {
                    currentStep = RecipeFlowStep.Overview(step.recipe, step.mealType, step.servings)
                },
                onShareClick = {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, step.recipe.title)
                        putExtra(Intent.EXTRA_TEXT, "دستور پخت «${step.recipe.title}» در سفره‌یار:\n${step.recipe.description}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, "اشتراک‌گذاری دستور پخت"))
                },
                onDownloadPdf = {
                    val recipeId = step.recipe.serverId
                    if (recipeId == null) {
                        Toast.makeText(context, "شناسه دستور برای دریافت PDF موجود نیست.", Toast.LENGTH_LONG).show()
                    } else coroutineScope.launch {
                        try {
                            val response = documentApi.downloadRecipePdf(recipeId)
                            if (response.isSuccessful && response.body() != null) {
                                val directory = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
                                if (!directory.exists()) directory.mkdirs()
                                val pdfFile = File(directory, "recipe-$recipeId.pdf")
                                response.body()!!.byteStream().use { input -> pdfFile.outputStream().use { output -> input.copyTo(output) } }
                                val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", pdfFile)
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(uri, "application/pdf")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(intent, "باز کردن دستور غذا"))
                                Toast.makeText(context, "فایل PDF ذخیره شد.", Toast.LENGTH_SHORT).show()
                            } else {
                                Toast.makeText(context, "دریافت PDF ناموفق بود (کد ${response.code()}).", Toast.LENGTH_LONG).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(context, "خطا در دریافت یا باز کردن PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            )
        }
    }
}
