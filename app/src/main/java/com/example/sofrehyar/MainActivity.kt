package com.example.sofrehyar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.sofrehyar.core.datastore.TokenManager
import com.example.sofrehyar.core.network.SessionManager
import com.example.sofrehyar.core.notification.ExpiryNotificationHelper
import com.example.sofrehyar.presentation.auth.AuthError
import com.example.sofrehyar.presentation.auth.AuthScreen
import com.example.sofrehyar.presentation.auth.AuthUiState
import com.example.sofrehyar.presentation.auth.AuthViewModel
import com.example.sofrehyar.presentation.auth.WelcomeScreen
import com.example.sofrehyar.presentation.main.MainScreen
import com.example.sofrehyar.presentation.navigation.Screen
import com.example.sofrehyar.ui.recipe.PrimaryOrange
import com.example.sofrehyar.ui.theme.SofrehyarTheme
import kotlinx.coroutines.flow.firstOrNull

// پرچم توسعه‌دهنده: اگر true باشد، برنامه مستقیماً بدون نیاز به لاگین روی صفحه انبار و اصلی باز می‌شود
private const val DEV_BYPASS_LOGIN = false


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ExpiryNotificationHelper.createNotificationChannel(this)
        setContent {
            SofrehyarTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SofrehyarApp()
                }
            }
        }
    }
}

@Composable
fun SofrehyarApp() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val tokenManager = remember { TokenManager(context) }

    var startDestination by remember { mutableStateOf<String?>(null) }

    // بررسی توکن/پرچم توسعه: اگر DEV_BYPASS_LOGIN فعال باشد یا کاربر توکن داشته باشد مستقیم صفحه انبار باز می‌شود
    LaunchedEffect(Unit) {
        val token = tokenManager.tokenFlow.firstOrNull()
        startDestination = if (DEV_BYPASS_LOGIN || !token.isNullOrBlank()) {
            Screen.Home.route
        } else {
            Screen.Welcome.route
        }
    }

    // هدایت خودکار به صفحه ورود تنها زمانی که نشست فعال با ۴۰۱ منقضی شود
    LaunchedEffect(startDestination) {
        if (startDestination != null) {
            SessionManager.sessionExpired.collect {
                if (navController.currentDestination?.route != Screen.Login.route) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    if (startDestination == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator(color = PrimaryOrange)
        }
    } else {
        NavHost(
            navController = navController,
            startDestination = startDestination!!,
            modifier = Modifier.fillMaxSize(),
        ) {
            composable(Screen.Welcome.route) {
                WelcomeScreen(
                    onStart = {
                        navController.navigate(Screen.Login.route)
                    },
                    onSkip = {
                        navController.navigate(Screen.Login.route)
                    },
                )
            }

            composable(Screen.Login.route) {
                val authViewModel: AuthViewModel = viewModel()
                val uiState by authViewModel.uiState.collectAsState()
                val forgotPasswordState by authViewModel.forgotPasswordState.collectAsState()

                LaunchedEffect(uiState) {
                    if (uiState is AuthUiState.Success) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Welcome.route) { inclusive = true }
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                        authViewModel.resetState()
                    }
                }

                AuthScreen(
                    onLogin = { email, pass -> authViewModel.login(email, pass) },
                    onSignUp = { name, email, pass -> authViewModel.register(name, email, pass) },
                    onForgotPassword = { email -> authViewModel.forgotPassword(email) },
                    authError = when (val state = uiState) {
                        is AuthUiState.Error -> AuthError.General(state.message)
                        else -> null
                    },
                    onClearAuthError = { authViewModel.resetState() },
                    isLoading = uiState is AuthUiState.Loading,
                    forgotPasswordState = forgotPasswordState,
                    onForgotPasswordDismiss = { authViewModel.resetForgotPasswordState() },
                )
            }

            composable(Screen.Home.route) {
                MainScreen()
            }
        }
    }
}