package com.example.sofrehyar.presentation.navigation

sealed class Screen(val route: String) {
    // صفحات احراز هویت
    object Login : Screen("login")
    object Register : Screen("register")

    // ۵ تب اصلی داشبورد
    object Home : Screen("home")
    object Pantry : Screen("pantry")
    object Recipe : Screen("recipe")
    object ShoppingList : Screen("shopping_list")
    object Ai : Screen("ai")
}
