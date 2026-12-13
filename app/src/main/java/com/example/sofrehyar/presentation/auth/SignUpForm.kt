package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.presentation.auth.components.AuthTextField
import com.example.sofrehyar.presentation.auth.components.GeneralError
import com.example.sofrehyar.presentation.auth.components.GradientButton

@Composable
fun SignUpForm(
    authError: AuthError?,
    onClearAuthError: () -> Unit,
    onSignUp: (name: String, email: String, password: String) -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }
    var showConfirm by rememberSaveable { mutableStateOf(false) }

    var nameTouched by rememberSaveable { mutableStateOf(false) }
    var emailTouched by rememberSaveable { mutableStateOf(false) }
    var passTouched by rememberSaveable { mutableStateOf(false) }
    var confirmTouched by rememberSaveable { mutableStateOf(false) }
    var submitAttempted by rememberSaveable { mutableStateOf(false) }

    val nameError = AuthValidator.name(name)
    val emailError = AuthValidator.email(email)
    val passError = AuthValidator.newPassword(password)
    val confirmError = AuthValidator.confirmPassword(password, confirm)

    val showNameError = (nameTouched || submitAttempted) && nameError != null
    val showEmailError = (emailTouched || submitAttempted) && emailError != null
    val showPassError = (passTouched || submitAttempted) && passError != null
    val showConfirmError = (confirmTouched || submitAttempted) && confirmError != null
    val emailTaken = authError is AuthError.EmailTaken

    fun submit() {
        submitAttempted = true
        if (listOf(nameError, emailError, passError, confirmError).all { it == null }) {
            onSignUp(name.trim(), email.trim(), password)
        }
    }

    Column(modifier, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        AuthTextField(
            value = name,
            onValueChange = { name = it; onClearAuthError() },
            placeholder = "نام",
            leadingIcon = Icons.Outlined.Person,
            isError = showNameError,
            errorText = if (showNameError) nameError else null,
            onBlur = { nameTouched = true },
        )
        AuthTextField(
            value = email,
            onValueChange = { email = it; onClearAuthError() },
            placeholder = "ایمیل",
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
            value = password,
            onValueChange = { password = it; onClearAuthError() },
            placeholder = "رمز عبور",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            passwordVisible = showPass,
            onToggleVisibility = { showPass = !showPass },
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Next,
            isError = showPassError,
            errorText = if (showPassError) passError else null,
            hint = "حداقل ۸ کاراکتر",
            onBlur = { if (password.isNotEmpty()) passTouched = true },
        )
        AuthTextField(
            value = confirm,
            onValueChange = { confirm = it; onClearAuthError() },
            placeholder = "تکرار رمز عبور",
            leadingIcon = Icons.Outlined.Lock,
            isPassword = true,
            passwordVisible = showConfirm,
            onToggleVisibility = { showConfirm = !showConfirm },
            keyboardType = KeyboardType.Password,
            imeAction = ImeAction.Done,
            onDone = ::submit,
            isError = showConfirmError,
            errorText = if (showConfirmError) confirmError else null,
            onBlur = { if (confirm.isNotEmpty()) confirmTouched = true },
        )

        Spacer(Modifier.height(2.dp))
        GeneralError(authError)
        GradientButton(
            text = if (isLoading) "در حال ثبت‌نام..." else "ساخت حساب",
            enabled = !isLoading,
            onClick = ::submit,
        )
    }
}