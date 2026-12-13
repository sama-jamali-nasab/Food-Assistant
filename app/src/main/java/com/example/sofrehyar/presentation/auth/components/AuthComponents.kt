package com.example.sofrehyar.presentation.auth.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.presentation.auth.AuthError
import com.example.sofrehyar.presentation.auth.AuthMode
import com.example.sofrehyar.ui.theme.BrandGradient
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun BrandLogo(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(64.dp)
            .background(BrandGradient, RoundedCornerShape(20.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Rounded.Eco, contentDescription = "سفره‌یار", tint = Color.White, modifier = Modifier.size(30.dp))
    }
}

@Composable
fun AuthTabs(selected: AuthMode, onSelect: (AuthMode) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .background(SofrehColors.Mint, RoundedCornerShape(20.dp))
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        TabItem("ورود", selected == AuthMode.Login, Modifier.weight(1f)) { onSelect(AuthMode.Login) }
        TabItem("ثبت‌نام", selected == AuthMode.SignUp, Modifier.weight(1f)) { onSelect(AuthMode.SignUp) }
    }
}

@Composable
private fun TabItem(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tabBg by animateColorAsState(if (selected) Color.White else Color.Transparent, label = "tabBg")
    Box(
        modifier
            .height(48.dp)
            .background(tabBg, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = SofrehText.Tab.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SofrehColors.GreenText else SofrehColors.TextMuted,
            ),
        )
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    modifier: Modifier = Modifier,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onToggleVisibility: (() -> Unit)? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onDone: () -> Unit = {},
    isError: Boolean = false,
    errorText: String? = null,
    hint: String? = null,
    onBlur: () -> Unit = {},
) {
    var wasFocused by remember { mutableStateOf(false) }
    val supporting = errorText ?: hint

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .onFocusChanged { focus ->
                if (wasFocused && !focus.isFocused) onBlur()
                wasFocused = focus.isFocused
            },
        singleLine = true,
        isError = isError,
        shape = RoundedCornerShape(18.dp),
        textStyle = SofrehText.FieldInput,
        placeholder = { Text(placeholder, style = SofrehText.FieldPlaceholder) },
        leadingIcon = { Icon(leadingIcon, null) },
        trailingIcon = if (isPassword) {
            {
                IconButton(onClick = { onToggleVisibility?.invoke() }) {
                    Icon(
                        if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                        contentDescription = if (passwordVisible) "پنهان کردن رمز" else "نمایش رمز",
                    )
                }
            }
        } else null,
        supportingText = supporting?.let { text ->
            {
                Text(
                    text,
                    style = SofrehText.Caption.copy(
                        color = if (errorText != null) SofrehColors.Error else SofrehColors.TextMuted,
                    ),
                )
            }
        },
        visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
        keyboardActions = KeyboardActions(onDone = { onDone() }),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SofrehColors.GreenText,
            unfocusedBorderColor = SofrehColors.Border,
            errorBorderColor = SofrehColors.Error,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            errorContainerColor = Color.White,
            cursorColor = SofrehColors.Green,
            errorCursorColor = SofrehColors.Error,
            focusedLeadingIconColor = SofrehColors.GreenText,
            unfocusedLeadingIconColor = SofrehColors.TextMuted,
            errorLeadingIconColor = SofrehColors.Error,
            focusedTrailingIconColor = SofrehColors.TextMuted,
            unfocusedTrailingIconColor = SofrehColors.TextMuted,
            errorTrailingIconColor = SofrehColors.Error,
        ),
    )
}

@Composable
fun GradientButton(
    text: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val alpha = if (enabled) 1f else 0.55f
    Row(
        modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(BrandGradient, RoundedCornerShape(20.dp), alpha = alpha)
            .clickable(enabled = enabled, onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = SofrehText.Button)
        Spacer(Modifier.width(10.dp))
        Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun GeneralError(error: AuthError?, modifier: Modifier = Modifier) {
    if (error is AuthError.General) {
        Text(
            error.message,
            modifier = modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            style = SofrehText.ErrorMessage,
        )
    }
}