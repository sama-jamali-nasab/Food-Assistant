package com.example.sofrehyar.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.sofrehyar.presentation.auth.components.AuthTabs
import com.example.sofrehyar.presentation.auth.components.BrandLogo
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun AuthScreen(
    onLogin: (email: String, password: String) -> Unit,
    onSignUp: (name: String, email: String, password: String) -> Unit,
    onForgotPassword: (email: String) -> Unit,
    modifier: Modifier = Modifier,
    authError: AuthError? = null,
    onClearAuthError: () -> Unit = {},
    isLoading: Boolean = false,
    forgotPasswordState: ForgotPasswordState = ForgotPasswordState.Idle,
    onForgotPasswordDismiss: () -> Unit = {},
    initialMode: AuthMode = AuthMode.Login,
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        var mode by rememberSaveable { mutableStateOf(initialMode) }

        LaunchedEffect(mode) { onClearAuthError() }

        Box(
            modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (mode == AuthMode.SignUp) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                onClick = { mode = AuthMode.Login },
                                shape = CircleShape,
                                color = SofrehColors.Paper,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                                modifier = Modifier
                                    .size(36.dp)
                                    .shadow(2.dp, CircleShape),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                                        contentDescription = "بازگشت به ورود",
                                        tint = SofrehColors.Ink,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .background(SofrehColors.SageSoft, RoundedCornerShape(50))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(
                                    text = "عضویت رایگان",
                                    style = SofrehText.Caption.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SofrehColors.Ink,
                                    ),
                                )
                            }
                        }
                    } else {
                        Spacer(Modifier.height(8.dp))
                        BrandLogo()
                        Spacer(Modifier.height(14.dp))
                    }

                    AuthHeader(mode)
                    Spacer(Modifier.height(20.dp))
                    AuthTabs(selected = mode, onSelect = { mode = it })
                    Spacer(Modifier.height(20.dp))

                    AnimatedContent(
                        targetState = mode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "form",
                    ) { m ->
                        when (m) {
                            AuthMode.Login -> LoginForm(
                                authError = authError,
                                onClearAuthError = onClearAuthError,
                                onLogin = onLogin,
                                onForgotPassword = onForgotPassword,
                                forgotPasswordState = forgotPasswordState,
                                onForgotPasswordDismiss = onForgotPasswordDismiss,
                                isLoading = isLoading,
                            )
                            AuthMode.SignUp -> SignUpForm(
                                authError = authError,
                                onClearAuthError = onClearAuthError,
                                onSignUp = onSignUp,
                                isLoading = isLoading,
                            )
                        }
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 12.dp),
                ) {
                    Row(
                        modifier = Modifier.clickable {
                            mode = if (mode == AuthMode.Login) AuthMode.SignUp else AuthMode.Login
                        },
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (mode == AuthMode.Login) "هنوز حساب کاربری نداری؟ " else "قبلاً ثبت‌نام کردی؟ ",
                            style = SofrehText.Caption.copy(color = SofrehColors.Muted),
                        )
                        Text(
                            text = if (mode == AuthMode.Login) "ساخت حساب جدید" else "وارد شو",
                            style = SofrehText.Link.copy(
                                color = SofrehColors.Ink,
                                fontWeight = FontWeight.Bold,
                                textDecoration = TextDecoration.Underline,
                            ),
                        )
                    }

                    if (mode == AuthMode.SignUp) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "با ادامه، شرایط استفاده را می‌پذیری.",
                            style = SofrehText.Caption.copy(color = SofrehColors.Muted),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthHeader(mode: AuthMode) {
    AnimatedContent(
        targetState = mode,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "header",
    ) { m ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (m == AuthMode.Login) "خوش برگشتی به سفره‌یار" else "حساب سفره‌یار بساز",
                style = SofrehText.Title,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (m == AuthMode.Login)
                    "وارد حسابت شو تا یخچال، برنامه‌ی غذایی و دستورهای ذخیره‌شده‌ت همیشه همرات باشه."
                else
                    "فقط چند ثانیه طول می‌کشه تا دستیار آشپزخانه‌ی شخصیت آماده بشه.",
                textAlign = TextAlign.Center,
                style = SofrehText.Body,
                modifier = Modifier.widthIn(max = 300.dp),
            )
        }
    }
}

/* ───────── Previews ───────── */

@Preview(showBackground = true, heightDp = 860, widthDp = 390, locale = "fa")
@Composable
private fun LoginPreview() = AuthScreen({ _, _ -> }, { _, _, _ -> }, {})

@Preview(showBackground = true, heightDp = 860, widthDp = 390, locale = "fa")
@Composable
private fun LoginBadCredentialsPreview() =
    AuthScreen({ _, _ -> }, { _, _, _ -> }, {}, authError = AuthError.InvalidCredentials)

@Preview(showBackground = true, heightDp = 860, widthDp = 390, locale = "fa")
@Composable
private fun SignUpPreview() = AuthScreen({ _, _ -> }, { _, _, _ -> }, {}, initialMode = AuthMode.SignUp)