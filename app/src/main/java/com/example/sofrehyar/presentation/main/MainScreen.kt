package com.example.sofrehyar.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sofrehyar.core.network.RetrofitClient
import com.example.sofrehyar.ui.pantry.PantryScreen // ایمپورت صفحه انبار
import com.example.sofrehyar.ui.pantry.PantryViewModel
import com.example.sofrehyar.ui.recipe.RecipeFlow
import com.example.sofrehyar.ui.shopping.ShoppingListScreen
import com.example.sofrehyar.ui.notifications.NotificationsScreen

@Composable
fun MainScreen() {
    val bottomNavController = rememberNavController()
    val context = LocalContext.current
    val pantryViewModel: PantryViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val apiService = RetrofitClient.getPantryApiService(context)
                return PantryViewModel(apiService) as T
            }
        }
    )

    // پشتیبانی کامل از چینش راست‌به‌چپ (RTL) مخصوص فارسی
    androidx.compose.runtime.CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = Color.White,
            bottomBar = { BubbleNavigationBar(bottomNavController) }
        ) { innerPadding ->
            NavHost(
                navController = bottomNavController,
                startDestination = NavItem.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(NavItem.Home.route) {
                    ComingSoonScreen(NavItem.Home.title)
                }
                // اتصال تب انبار من به PantryScreen واقعی
                composable(NavItem.Pantry.route) {
                    PantryScreen(
                        viewModel = pantryViewModel,
                        onItemClick = { _ ->
                            // کلیک روی اقلام انبار
                        },
                        onNotificationsClick = { bottomNavController.navigate("notifications") }
                    )
                }
                // اتصال تب پیشنهاد پخت به RecipeFlow واقعی
                composable(NavItem.Recipe.route) {
                    RecipeFlow()
                }
                // اتصال تب لیست خرید به ShoppingListScreen
                composable(NavItem.ShoppingList.route) {
                    ShoppingListScreen(
                        onBackClick = {
                            bottomNavController.navigate(NavItem.Home.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onTransferToPantry = { purchasedItems ->
                            if (purchasedItems.isNotEmpty()) {
                                pantryViewModel.transferShoppingItems(purchasedItems)
                            }
                            bottomNavController.navigate(NavItem.Pantry.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onRecipeClick = { recipeName ->
                            bottomNavController.navigate(NavItem.Recipe.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
                composable("notifications") {
                    NotificationsScreen(onBackClick = { bottomNavController.popBackStack() })
                }
                composable(NavItem.Ai.route) {
                    ComingSoonScreen(NavItem.Ai.title)
                }
            }
        }
    }
}


@Composable
fun ComingSoonScreen(name: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "صفحه $name به زودی",
            fontSize = 18.sp,
            color = Color(0xFF2C3E50)
        )
    }
}
