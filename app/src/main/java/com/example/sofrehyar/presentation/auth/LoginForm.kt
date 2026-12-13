package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.presentation.auth.components.AuthTextField
import com.example.sofrehyar.presentation.auth.components.GeneralError
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun LoginForm(
    authError: AuthError?,
    onClearAuthError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    forgotPasswordState: ForgotPasswordState,
    onForgotPasswordDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }
    var showForgotSheet by rememberSaveable { mutableStateOf(false) }

    var emailTouched by rememberSaveable { mutableStateOf(false) }
    var passTouched by rememberSaveable { mutableStateOf(false) }
    var submitAttempted by rememberSaveable { mutableStateOf(false) }

    val emailError = AuthValidator.email(email)
    val passError = AuthValidator.loginPassword(password)
    val showEmailError = (emailTouched || submitAttempted) && emailError != null
    val showPassError = (passTouched || submitAttempted) && passError != null
    val badCredentials = authError is AuthError.InvalidCredentials

    fun submit() {
        submitAttempted = true
        if (emailError == null && passError == null) onLogin(email.trim(), password)
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AuthTextField(
            value = email,
            onValueChange = { email = it; onClearAuthError() },
            placeholder = "ایمیل",
            leadingIcon = Icons.Outlined.Email,
            keyboardType = KeyboardType.Email,
            imeAction = ImeAction.Next,
            isError = showEmailError || badCredentials,
            errorText = if (showEmailError) emailError else null,
            onBlur = { if (email.isNotEmpty()) emailTouched = true },
        )
        AuthTextField(
            value = password,
            onValueChange = { password = it; onClearAuthError() },
            placeholder = "رمز عبور",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            passwordVisible = showPass,
            onToggleVisibility = { showPass = !showPass },
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            onDone = ::submit,
            isError = showPassError || badCredentials,
            errorText = when {
                showPassError -> passError
                badCredentials -> "ایمیل یا رمز عبور اشتباه است"
                else -> null
            },
            onBlur = { if (password.isNotEmpty()) passTouched = true },
        )

        ForgotPasswordLink(onClick = { showForgotSheet = true })
        GeneralError(authError)
        GradientButton(
            text = if (isLoading) "در حال ورود..." else "ورود",
            enabled = !isLoading,
            onClick = ::submit,
        )
    }

    if (showForgotSheet) {
        ForgotPasswordSheet(
            initialEmail = email,
            state = forgotPasswordState,
            onSubmit = onForgotPassword,
            onDismiss = {
                showForgotSheet = false
                onForgotPasswordDismiss()
            },
        )
    }
}

@Composable
private fun ForgotPasswordLink(onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
        TextButton(
            onClick = onClick,
            contentPadding = PaddingValues(horizontal = 0.dp), // تراز دقیق با لبه‌ی فیلدها
        ) {
            Text("فراموشی رمز عبور؟", style = SofrehText.Link)
        }
    }
}