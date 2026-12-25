package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.presentation.auth.components.AuthTextField
import com.example.sofrehyar.presentation.auth.components.GeneralError
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors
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
    var showForgotUsernameSheet by rememberSaveable { mutableStateOf(false) }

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

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(20.dp),
                spotColor = Color(0x143E2E28),
                ambientColor = Color(0x0A3E2E28),
            ),
        shape = RoundedCornerShape(20.dp),
        color = SofrehColors.Paper,
        border = BorderStroke(1.dp, SofrehColors.Hairline),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AuthTextField(
                label = "ایمیل یا نام کاربری",
                value = email,
                onValueChange = { email = it; onClearAuthError() },
                placeholder = "negar@example.com یا negar_kitchen",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next,
                isError = showEmailError || badCredentials,
                errorText = if (showEmailError) emailError else null,
                onBlur = { if (email.isNotEmpty()) emailTouched = true },
            )

            AuthTextField(
                label = "رمز عبور",
                value = password,
                onValueChange = { password = it; onClearAuthError() },
                placeholder = "حداقل ۸ کاراکتر",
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "رمز عبور رو فراموش کردم",
                    style = SofrehText.Link.copy(
                        textDecoration = TextDecoration.Underline,
                    ),
                    modifier = Modifier.clickable { showForgotSheet = true },
                )
                Text(
                    text = "فراموشی نام کاربری",
                    style = SofrehText.Caption.copy(
                        fontWeight = FontWeight.Medium,
                        color = SofrehColors.Muted,
                    ),
                    modifier = Modifier.clickable { showForgotUsernameSheet = true },
                )
            }

            GeneralError(authError)

            GradientButton(
                text = if (isLoading) "در حال ورود..." else "ورود به سفره‌یار",
                icon = Icons.AutoMirrored.Outlined.Login,
                enabled = !isLoading,
                onClick = ::submit,
            )
        }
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

    if (showForgotUsernameSheet) {
        ForgotUsernameSheet(
            initialEmail = email,
            onSubmit = { /* handle forgot username */ },
            onDismiss = { showForgotUsernameSheet = false },
        )
    }
}