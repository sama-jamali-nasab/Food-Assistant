package com.example.sofrehyar.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.presentation.auth.components.GradientButton
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun ResetPasswordScreen(
    onBackClick: () -> Unit = {},
    onResetSuccess: () -> Unit = {},
) {
    var token by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var showNewPass by rememberSaveable { mutableStateOf(false) }
    var showConfirmPass by rememberSaveable { mutableStateOf(false) }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding()
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        onClick = onBackClick,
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
                                contentDescription = "بازگشت",
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    Text("تنظیم رمز جدید", style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                    Spacer(Modifier.width(36.dp))
                }

                Spacer(Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(SofrehColors.RoseSoft, RoundedCornerShape(16.dp))
                        .border(1.dp, SofrehColors.Hairline, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Outlined.VpnKey, null, tint = SofrehColors.Ink, modifier = Modifier.size(28.dp))
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("رمز جدید رو انتخاب کن", style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                    Text("توکن ارسال‌شده به ایمیل و رمز عبور جدیدت رو وارد کن.", style = SofrehText.Body.copy(color = SofrehColors.Muted))
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(20.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(20.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("کد یا توکن ایمیل", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                            OutlinedTextField(
                                value = token,
                                onValueChange = { token = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("مثلاً: SFR-482910", style = SofrehText.FieldPlaceholder) },
                                textStyle = SofrehText.FieldInput.copy(fontSize = 13.sp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SofrehColors.Rose,
                                    unfocusedBorderColor = SofrehColors.Hairline,
                                    focusedContainerColor = SofrehColors.Canvas,
                                    unfocusedContainerColor = SofrehColors.Canvas,
                                ),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("رمز عبور جدید", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                            OutlinedTextField(
                                value = newPassword,
                                onValueChange = { newPassword = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("حداقل ۸ کاراکتر", style = SofrehText.FieldPlaceholder) },
                                visualTransformation = if (showNewPass) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showNewPass = !showNewPass }) {
                                        Icon(
                                            imageVector = if (showNewPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = null,
                                            tint = SofrehColors.Muted,
                                        )
                                    }
                                },
                                textStyle = SofrehText.FieldInput.copy(fontSize = 13.sp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SofrehColors.Rose,
                                    unfocusedBorderColor = SofrehColors.Hairline,
                                    focusedContainerColor = SofrehColors.Canvas,
                                    unfocusedContainerColor = SofrehColors.Canvas,
                                ),
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("تکرار رمز عبور جدید", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("تکرار رمز جدید", style = SofrehText.FieldPlaceholder) },
                                visualTransformation = if (showConfirmPass) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    IconButton(onClick = { showConfirmPass = !showConfirmPass }) {
                                        Icon(
                                            imageVector = if (showConfirmPass) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = null,
                                            tint = SofrehColors.Muted,
                                        )
                                    }
                                },
                                textStyle = SofrehText.FieldInput.copy(fontSize = 13.sp),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SofrehColors.Rose,
                                    unfocusedBorderColor = SofrehColors.Hairline,
                                    focusedContainerColor = SofrehColors.Canvas,
                                    unfocusedContainerColor = SofrehColors.Canvas,
                                ),
                            )
                        }

                        Spacer(Modifier.height(4.dp))

                        GradientButton(
                            text = "ذخیره‌ی رمز جدید و ورود",
                            icon = Icons.Outlined.Check,
                            onClick = onResetSuccess,
                        )
                    }
                }
            }
        }
    }
}