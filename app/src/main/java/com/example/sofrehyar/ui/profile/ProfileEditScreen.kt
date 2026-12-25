package com.example.sofrehyar.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun ProfileEditScreen(
    onBackClick: () -> Unit = {},
    onDeleteAccountClick: () -> Unit = {},
) {
    var fullName by remember { mutableStateOf("نگار حسینی") }
    var username by remember { mutableStateOf("negar_cook") }
    var currentPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    fun showToast(msg: String) {
        scope.launch {
            toastMessage = msg
            delay(2400)
            toastMessage = null
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .padding(bottom = 80.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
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
                    Column {
                        Text("تنظیمات حساب", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                        Text("ویرایش پروفایل و رمز عبور", style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                    }
                }

                // Card 1: Name & Username
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.Badge, null, tint = SofrehColors.Rose, modifier = Modifier.size(20.dp))
                            Text("اطلاعات هویتی", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("نام و نام خانوادگی", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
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
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("نام کاربری", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                                Box(
                                    modifier = Modifier
                                        .background(SofrehColors.SageSoft, RoundedCornerShape(50))
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                ) {
                                    Text("در دسترس", style = SofrehText.Caption.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                }
                            }
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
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

                        Surface(
                            onClick = { showToast("نام و نام کاربری با موفقیت به‌روزرسانی شد") },
                            shape = RoundedCornerShape(50),
                            color = SofrehColors.Rose,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(50)),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                Text("ذخیره تغییرات نام و نام کاربری", style = SofrehText.Button.copy(fontSize = 13.sp))
                            }
                        }
                    }
                }

                // Card 2: Change Password
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Outlined.LockReset, null, tint = SofrehColors.Rose, modifier = Modifier.size(20.dp))
                            Text("تغییر رمز عبور", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("رمز عبور فعلی", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                            OutlinedTextField(
                                value = currentPassword,
                                onValueChange = { currentPassword = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                placeholder = { Text("••••••••", style = SofrehText.FieldPlaceholder) },
                                visualTransformation = PasswordVisualTransformation(),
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
                                visualTransformation = PasswordVisualTransformation(),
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
                                visualTransformation = PasswordVisualTransformation(),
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

                        Surface(
                            onClick = { showToast("رمز عبور جدید با موفقیت ثبت شد") },
                            shape = RoundedCornerShape(50),
                            color = SofrehColors.Ink,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(2.dp, RoundedCornerShape(50)),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                                Text("به‌روزرسانی رمز عبور", style = SofrehText.Button.copy(fontSize = 13.sp, color = SofrehColors.Paper))
                            }
                        }
                    }
                }

                // Card 3: Danger Zone
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.RoseSoft,
                    border = BorderStroke(1.dp, SofrehColors.Coral.copy(alpha = 0.3f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("حذف دائمی حساب کاربری", style = SofrehText.Title.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            Text("تمامی اطلاعات و دستورهای ذخیره شده پاک می‌شوند.", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                        }

                        Spacer(Modifier.width(8.dp))

                        Surface(
                            onClick = { showDeleteDialog = true },
                            shape = RoundedCornerShape(50),
                            color = SofrehColors.Paper,
                            border = BorderStroke(1.dp, SofrehColors.Coral),
                        ) {
                            Text(
                                text = "حذف حساب",
                                style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Coral),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            )
                        }
                    }
                }
            }

            // Delete Confirmation Dialog
            if (showDeleteDialog) {
                AlertDialog(
                    onDismissRequest = { showDeleteDialog = false },
                    containerColor = SofrehColors.Paper,
                    shape = RoundedCornerShape(24.dp),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SofrehColors.RoseSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.DeleteForever, null, tint = SofrehColors.Coral, modifier = Modifier.size(22.dp))
                            }
                            Text("حذف حساب کاربری", style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        }
                    },
                    text = {
                        Text("این کار قابل بازگشت نیست و تمامی اطلاعات و حساب کاربری شما به صورت کامل پاک خواهد شد.", style = SofrehText.Body.copy(color = SofrehColors.Muted))
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showDeleteDialog = false
                                onDeleteAccountClick()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SofrehColors.Rose),
                            shape = RoundedCornerShape(50),
                        ) {
                            Text("تأیید و حذف", style = SofrehText.Button.copy(fontSize = 13.sp))
                        }
                    },
                    dismissButton = {
                        OutlinedButton(
                            onClick = { showDeleteDialog = false },
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(1.dp, SofrehColors.Hairline),
                        ) {
                            Text("انصراف", style = SofrehText.Caption.copy(color = SofrehColors.Ink, fontWeight = FontWeight.Medium))
                        }
                    },
                )
            }

            // Success Toast
            if (toastMessage != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                        .shadow(8.dp, RoundedCornerShape(50))
                        .background(SofrehColors.Ink, RoundedCornerShape(50))
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(SofrehColors.Sage, CircleShape),
                        )
                        Text(
                            text = toastMessage!!,
                            style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Paper, fontWeight = FontWeight.Medium),
                        )
                    }
                }
            }
        }
    }
}