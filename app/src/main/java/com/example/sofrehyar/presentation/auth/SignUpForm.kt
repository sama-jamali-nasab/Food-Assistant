package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AlternateEmail
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.presentation.auth.components.AuthTextField
import com.example.sofrehyar.presentation.auth.components.GeneralError
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors

@Composable
fun SignUpForm(
    authError: AuthError?,
    onClearAuthError: () -> Unit,
    onSignUp: (name: String, email: String, password: String) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }

    var nameTouched by rememberSaveable { mutableStateOf(false) }
    var usernameTouched by rememberSaveable { mutableStateOf(false) }
    var emailTouched by rememberSaveable { mutableStateOf(false) }
    var passTouched by rememberSaveable { mutableStateOf(false) }
    var submitAttempted by rememberSaveable { mutableStateOf(false) }

    val nameError = AuthValidator.name(name)
    val emailError = AuthValidator.email(email)
    val passError = AuthValidator.newPassword(password)

    val showNameError = (nameTouched || submitAttempted) && nameError != null
    val showEmailError = (emailTouched || submitAttempted) && emailError != null
    val showPassError = (passTouched || submitAttempted) && passError != null
    val emailTaken = authError is AuthError.EmailTaken

    fun submit() {
        submitAttempted = true
        if (nameError == null && emailError == null && passError == null) {
            val displayName = if (name.isNotBlank()) name.trim() else username.trim()
            onSignUp(displayName, email.trim(), password)
        }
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
                label = "نام و نام خانوادگی",
                value = name,
                onValueChange = { name = it; onClearAuthError() },
                placeholder = "مثلاً: نگار حسینی",
                leadingIcon = Icons.Outlined.Person,
                isError = showNameError,
                errorText = if (showNameError) nameError else null,
                onBlur = { nameTouched = true },
            )
            AuthTextField(
                label = "نام کاربری (آیدی)",
                value = username,
                onValueChange = { username = it; onClearAuthError() },
                placeholder = "negar_kitchen",
                leadingIcon = Icons.Outlined.AlternateEmail,
                imeAction = ImeAction.Next,
                onBlur = { usernameTouched = true },
            )
            AuthTextField(
                label = "ایمیل",
                value = email,
                onValueChange = { email = it; onClearAuthError() },
                placeholder = "negar@example.com",
                leadingIcon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                isError = showEmailError || emailTaken,
                errorText = when {
                    showEmailError -> emailError
                    emailTaken -> "با این ایمیل قبلاً حساب ساخته شده"
                    else -> null
                },
                onBlur = { if (email.isNotEmpty()) emailTouched = true },
            )
            AuthTextField(
                label = "رمز عبور",
                value = password,
                onValueChange = { password = it; onClearAuthError() },
                placeholder = "حداقل ۸ کاراکتر شامل حرف و عدد",
                leadingIcon = Icons.Outlined.Lock,
                isPassword = true,
                passwordVisible = showPass,
                onToggleVisibility = { showPass = !showPass },
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                onDone = ::submit,
                isError = showPassError,
                errorText = if (showPassError) passError else null,
                onBlur = { if (password.isNotEmpty()) passTouched = true },
            )

            GeneralError(authError)

            GradientButton(
                text = if (isLoading) "در حال ثبت‌نام..." else "ثبت‌نام و شروع",
                icon = Icons.Outlined.PersonAdd,
                enabled = !isLoading,
                onClick = ::submit,
            )
        }
    }
}