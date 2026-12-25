package com.example.sofrehyar.presentation.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sofrehyar.core.network.RetrofitClient
import com.example.sofrehyar.ui.home.HomeScreen
import com.example.sofrehyar.ui.notifications.NotificationsScreen
import com.example.sofrehyar.ui.pantry.PantryScreen
import com.example.sofrehyar.ui.pantry.PantryViewModel
import com.example.sofrehyar.ui.profile.NotificationPermissionScreen
import com.example.sofrehyar.ui.profile.ProfileEditScreen
import com.example.sofrehyar.ui.profile.ProfileScreen
import com.example.sofrehyar.ui.recipe.RecipeFlow
import com.example.sofrehyar.ui.recipe.SavedRecipesScreen
import com.example.sofrehyar.ui.shopping.ShoppingListScreen
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.wellness.HealthMealPlansScreen
import com.example.sofrehyar.ui.wellness.HealthProfileScreen
import com.example.sofrehyar.ui.wellness.WellnessScreen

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
        },
    )

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = SofrehColors.Canvas,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = { BubbleNavigationBar(bottomNavController) },
        ) { innerPadding ->
            NavHost(
                navController = bottomNavController,
                startDestination = NavItem.Home.route,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(NavItem.Home.route) {
                    HomeScreen(
                        isPantryEmpty = false,
                        onNavigateToPantry = {
                            bottomNavController.navigate(NavItem.Pantry.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToAi = {
                            bottomNavController.navigate(NavItem.Recipe.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNavigateToWellness = {
                            bottomNavController.navigate("wellness")
                        },
                        onNavigateToProfile = {
                            bottomNavController.navigate(NavItem.Profile.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onRecipeClick = { _ ->
                            bottomNavController.navigate(NavItem.Recipe.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
                composable(NavItem.Pantry.route) {
                    PantryScreen(
                        viewModel = pantryViewModel,
                        onItemClick = { _ -> },
                        onCookWithSelectedClick = { selectedItemNames ->
                            bottomNavController.navigate(NavItem.Recipe.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        onNotificationsClick = { bottomNavController.navigate("notifications") },
                    )
                }
                composable(NavItem.Recipe.route) {
                    RecipeFlow()
                }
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
                        onRecipeClick = { _ ->
                            bottomNavController.navigate(NavItem.Recipe.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
                composable(NavItem.Profile.route) {
                    ProfileScreen(
                        onEditProfileClick = { bottomNavController.navigate("profile_edit") },
                        onSavedRecipesClick = { bottomNavController.navigate("saved_recipes") },
                        onNotificationPermissionClick = { bottomNavController.navigate("notification_permission") },
                        onLogoutOrDelete = {
                            bottomNavController.navigate(NavItem.Home.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) { inclusive = true }
                            }
                        },
                    )
                }
                composable("profile_edit") {
                    ProfileEditScreen(
                        onBackClick = { bottomNavController.popBackStack() },
                        onDeleteAccountClick = {
                            bottomNavController.navigate(NavItem.Home.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) { inclusive = true }
                            }
                        },
                    )
                }
                composable("saved_recipes") {
                    SavedRecipesScreen(
                        onBackClick = { bottomNavController.popBackStack() },
                        onRecipeClick = { _ ->
                            bottomNavController.navigate(NavItem.Recipe.route) {
                                popUpTo(bottomNavController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                    )
                }
                composable("notification_permission") {
                    NotificationPermissionScreen(
                        onBackClick = { bottomNavController.popBackStack() },
                        onAllowClick = { bottomNavController.popBackStack() },
                        onSkipClick = { bottomNavController.popBackStack() },
                    )
                }
                composable("wellness") {
                    WellnessScreen(
                        onBackClick = { bottomNavController.popBackStack() },
                        onHealthProfileClick = { bottomNavController.navigate("health_profile") },
                        onHealthMealPlansClick = { bottomNavController.navigate("health_meal_plans") },
                    )
                }
                composable("health_profile") {
                    HealthProfileScreen(
                        onBackClick = { bottomNavController.popBackStack() },
                        onNavigateToMealPlans = { bottomNavController.navigate("health_meal_plans") },
                    )
                }
                composable("health_meal_plans") {
                    HealthMealPlansScreen(
                        onBackClick = { bottomNavController.popBackStack() },
                        onHealthProfileClick = { bottomNavController.navigate("health_profile") },
                    )
                }
                composable("notifications") {
                    NotificationsScreen(onBackClick = { bottomNavController.popBackStack() })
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
            .background(SofrehColors.Canvas),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "صفحه $name به زودی",
            fontSize = 18.sp,
            color = SofrehColors.Ink,
        )
    }
}