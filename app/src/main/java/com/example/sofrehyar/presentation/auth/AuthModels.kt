package com.example.sofrehyar.presentation.auth

enum class AuthMode { Login, SignUp }

sealed interface AuthError {
    data object InvalidCredentials : AuthError
    data object EmailTaken : AuthError
    data class General(val message: String) : AuthError
}

sealed interface ForgotPasswordState {
    data object Idle : ForgotPasswordState
    data object Loading : ForgotPasswordState
    data object Sent : ForgotPasswordState
    data class Error(val message: String) : ForgotPasswordState
}