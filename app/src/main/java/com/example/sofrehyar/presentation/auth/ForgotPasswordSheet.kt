package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.presentation.auth.components.AuthTextField
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotPasswordSheet(
    initialEmail: String,
    state: ForgotPasswordState,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var touched by rememberSaveable { mutableStateOf(false) }
    val emailError = AuthValidator.email(email)
    val loading = state is ForgotPasswordState.Loading
    val showError = touched && emailError != null

    fun submit() {
        touched = true
        if (emailError == null && !loading) onSubmit(email.trim())
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SofrehColors.Paper,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 24.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text("فراموشی رمز عبور", style = SofrehText.SheetTitle)

                if (state is ForgotPasswordState.Sent) {
                    Text(
                        "اگر این ایمیل در سفره‌یار ثبت شده باشد، لینک بازیابی رمز عبور برایت ارسال می‌شود. صندوق ایمیل (و پوشه‌ی اسپم) را چک کن.",
                        style = SofrehText.Body,
                    )
                    GradientButton("متوجه شدم", icon = null, onClick = onDismiss)
                } else {
                    Text("ایمیلت را بنویس تا لینک بازیابی رمز عبور را برایت بفرستیم.", style = SofrehText.Body)
                    AuthTextField(
                        label = "ایمیل",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "negar@example.com",
                        leadingIcon = Icons.Outlined.Email,
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Done,
                        onDone = ::submit,
                        isError = showError || state is ForgotPasswordState.Error,
                        errorText = when {
                            showError -> emailError
                            state is ForgotPasswordState.Error -> state.message
                            else -> null
                        },
                        onBlur = { if (email.isNotEmpty()) touched = true },
                    )
                    GradientButton(
                        text = if (loading) "در حال ارسال…" else "ارسال لینک بازیابی",
                        icon = null,
                        enabled = !loading,
                        onClick = ::submit,
                    )
                }
            }
        }
    }
}