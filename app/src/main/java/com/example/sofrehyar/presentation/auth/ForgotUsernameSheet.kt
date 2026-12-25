package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.presentation.auth.components.AuthTextField
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForgotUsernameSheet(
    initialEmail: String,
    onSubmit: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var touched by rememberSaveable { mutableStateOf(false) }
    var isSent by rememberSaveable { mutableStateOf(false) }
    val emailError = AuthValidator.email(email)
    val showError = touched && emailError != null

    fun submit() {
        touched = true
        if (emailError == null) {
            isSent = true
            onSubmit(email.trim())
        }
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
                    .padding(bottom = 28.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(SofrehColors.RoseSoft, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.Badge, null, tint = SofrehColors.Ink, modifier = Modifier.size(26.dp))
                }

                Text("نام کاربری یادت رفته؟", style = SofrehText.SheetTitle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold))
                Text("ایمیلت رو وارد کن تا نام کاربری (آیدی) حسابت رو برات بفرستیم.", style = SofrehText.Body)

                if (isSent) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.SageSoft,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Outlined.CheckCircle, null, tint = SofrehColors.Ink, modifier = Modifier.size(20.dp))
                                Text("ایمیل ارسال شد", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            }
                            Text(
                                "نام کاربری حسابت به ایمیل $email ارسال شد. می‌تونی دوباره وارد حسابت بشی.",
                                style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Ink),
                            )
                        }
                    }

                    GradientButton("متوجه شدم", icon = null, onClick = onDismiss)
                } else {
                    AuthTextField(
                        label = "ایمیل",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "negar@example.com",
                        leadingIcon = Icons.Outlined.Email,
                        isError = showError,
                        errorText = if (showError) emailError else null,
                        onBlur = { if (email.isNotEmpty()) touched = true },
                    )

                    GradientButton(
                        text = "ارسال نام کاربری به ایمیل",
                        icon = null,
                        onClick = ::submit,
                    )
                }
            }
        }
    }
}