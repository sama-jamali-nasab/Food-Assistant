package com.example.sofrehyar.presentation.auth.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Login
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun BrandLogo(modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(64.dp)
            .background(SofrehColors.RoseSoft, RoundedCornerShape(16.dp))
            .border(1.dp, SofrehColors.Hairline, RoundedCornerShape(16.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Outlined.Restaurant,
            contentDescription = "سفره‌یار",
            tint = SofrehColors.Ink,
            modifier = Modifier.size(32.dp),
        )
    }
}

@Composable
fun AuthTabs(selected: AuthMode, onSelect: (AuthMode) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .background(SofrehColors.SageSoft, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TabItem("ورود", selected == AuthMode.Login, Modifier.weight(1f)) { onSelect(AuthMode.Login) }
        TabItem("ثبت‌نام", selected == AuthMode.SignUp, Modifier.weight(1f)) { onSelect(AuthMode.SignUp) }
    }
}

@Composable
private fun TabItem(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val tabBg by animateColorAsState(if (selected) SofrehColors.Paper else Color.Transparent, label = "tabBg")
    Box(
        modifier
            .height(42.dp)
            .background(tabBg, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            label,
            style = SofrehText.Tab.copy(
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) SofrehColors.Ink else SofrehColors.Muted,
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
    label: String? = null,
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

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label,
                style = SofrehText.FieldLabel,
                modifier = Modifier.padding(bottom = 6.dp),
            )
        }
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .onFocusChanged { focus ->
                    if (wasFocused && !focus.isFocused) onBlur()
                    wasFocused = focus.isFocused
                },
            singleLine = true,
            isError = isError,
            shape = RoundedCornerShape(12.dp),
            textStyle = SofrehText.FieldInput,
            placeholder = { Text(placeholder, style = SofrehText.FieldPlaceholder) },
            leadingIcon = { Icon(leadingIcon, contentDescription = null) },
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
                            color = if (errorText != null) SofrehColors.Coral else SofrehColors.Muted,
                        ),
                    )
                }
            },
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SofrehColors.Rose,
                unfocusedBorderColor = SofrehColors.Hairline,
                errorBorderColor = SofrehColors.Coral,
                focusedContainerColor = SofrehColors.Canvas,
                unfocusedContainerColor = SofrehColors.Canvas,
                errorContainerColor = SofrehColors.Canvas,
                cursorColor = SofrehColors.Ink,
                errorCursorColor = SofrehColors.Coral,
                focusedLeadingIconColor = SofrehColors.Muted,
                unfocusedLeadingIconColor = SofrehColors.Muted,
                errorLeadingIconColor = SofrehColors.Coral,
                focusedTrailingIconColor = SofrehColors.Muted,
                unfocusedTrailingIconColor = SofrehColors.Muted,
                errorTrailingIconColor = SofrehColors.Coral,
            ),
        )
    }
}

@Composable
fun GradientButton(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = Icons.AutoMirrored.Outlined.Login,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val alpha = if (enabled) 1f else 0.55f
    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = SofrehColors.Rose.copy(alpha = 0.55f),
                ambientColor = SofrehColors.Rose.copy(alpha = 0.35f),
            ),
        shape = RoundedCornerShape(16.dp),
        color = SofrehColors.Rose.copy(alpha = alpha),
        contentColor = SofrehColors.Ink,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = SofrehColors.Ink, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = SofrehText.Button)
        }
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