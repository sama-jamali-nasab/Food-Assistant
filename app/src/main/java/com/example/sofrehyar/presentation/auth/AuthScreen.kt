package com.example.sofrehyar.presentation.auth

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.style.TextAlign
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
                .background(Color.White)
                .authBackground()
                .systemBarsPadding()
                .imePadding()
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                BrandLogo()
                Spacer(Modifier.height(16.dp))
                AuthHeader(mode)
                Spacer(Modifier.height(24.dp))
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

                if (mode == AuthMode.SignUp) {
                    Spacer(Modifier.height(32.dp))
                    Text("با ادامه، شرایط استفاده را می‌پذیری.", style = SofrehText.Caption)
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
                if (m == AuthMode.Login) "خوش آمدی!" else "ساخت حساب",
                style = SofrehText.Title,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (m == AuthMode.Login) "آشپزخانه‌ات منتظرته. وارد شو و ببین امشب چی بپزی."
                else "با مواد خانه‌ات غذاهای خوشمزه پیشنهاد بگیر.",
                textAlign = TextAlign.Center,
                style = SofrehText.Body,
            )
        }
    }
}

private fun Modifier.authBackground(): Modifier = drawBehind {
    fun blob(color: Color, center: Offset, radius: Float) = drawCircle(
        brush = Brush.radialGradient(

            0.0f to color.copy(alpha = 0.85f),
            0.5f to color.copy(alpha = 0.50f),
            1.0f to Color.Transparent,
            center = center,
            radius = radius
        ),
        radius = radius,
        center = center,
    )

    blob(SofrehColors.Mint, Offset(size.width, 0f), 550f)
    blob(SofrehColors.Peach, Offset(0f, size.height * .22f), 480f)
    blob(SofrehColors.Mint, Offset(size.width, size.height), 580f)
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