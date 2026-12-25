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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun ProfileStatesScreen(
    onBackClick: () -> Unit = {},
    onAddAllergyClick: () -> Unit = {},
    onDeleteConfirmClick: () -> Unit = {},
) {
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
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp),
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
                        Text("مرجع وضعیت‌های UI", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                        Text("حالت‌های مختلف پروفایل", style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                    }
                }

                // State 1: Loading Skeleton
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("۱. حالت بارگذاری (Loading)", style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Muted))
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
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(SofrehColors.Hairline),
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .width(110.dp)
                                            .height(14.dp)
                                            .clip(CircleShape)
                                            .background(SofrehColors.Hairline),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .width(80.dp)
                                            .height(10.dp)
                                            .clip(CircleShape)
                                            .background(SofrehColors.Canvas),
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.width(80.dp).height(28.dp).clip(RoundedCornerShape(50)).background(SofrehColors.Canvas))
                                Box(modifier = Modifier.width(60.dp).height(28.dp).clip(RoundedCornerShape(50)).background(SofrehColors.Canvas))
                                Box(modifier = Modifier.width(90.dp).height(28.dp).clip(RoundedCornerShape(50)).background(SofrehColors.Canvas))
                            }
                        }
                    }
                }

                // State 2: Empty Allergies State
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("۲. حالت خالی حساسیت‌های غذایی", style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Muted))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(SofrehColors.SageSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = SofrehColors.Ink,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Text(
                                text = "حساسیتی ثبت نشده است",
                                style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                            Text(
                                text = "اگر به ماده خاصی حساسیت داری اضافه کن تا در پیشنهاد غذاها لحاظ بشه.",
                                style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Muted, textAlign = TextAlign.Center),
                            )
                            Spacer(Modifier.height(2.dp))
                            Surface(
                                onClick = onAddAllergyClick,
                                shape = RoundedCornerShape(50),
                                color = SofrehColors.Canvas,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                            ) {
                                Text(
                                    text = "افزودن حساسیت",
                                    style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                )
                            }
                        }
                    }
                }

                // State 3: Validation Error
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("۳. حالت خطای اعتبارسنجی فرم", style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Muted))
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
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("نام کاربری", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                                OutlinedTextField(
                                    value = "negar",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SofrehColors.Coral,
                                        unfocusedBorderColor = SofrehColors.Coral,
                                        focusedContainerColor = SofrehColors.RoseSoft.copy(alpha = 0.5f),
                                        unfocusedContainerColor = SofrehColors.RoseSoft.copy(alpha = 0.5f),
                                    ),
                                    textStyle = SofrehText.FieldInput.copy(fontSize = 13.sp),
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Outlined.Error, null, tint = SofrehColors.Coral, modifier = Modifier.size(14.dp))
                                    Text("این نام کاربری قبلاً انتخاب شده است.", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Coral, fontWeight = FontWeight.Bold))
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("رمز عبور فعلی", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                                OutlinedTextField(
                                    value = "123456",
                                    onValueChange = {},
                                    readOnly = true,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SofrehColors.Coral,
                                        unfocusedBorderColor = SofrehColors.Coral,
                                        focusedContainerColor = SofrehColors.RoseSoft.copy(alpha = 0.5f),
                                        unfocusedContainerColor = SofrehColors.RoseSoft.copy(alpha = 0.5f),
                                    ),
                                    textStyle = SofrehText.FieldInput.copy(fontSize = 13.sp),
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(Icons.Outlined.Error, null, tint = SofrehColors.Coral, modifier = Modifier.size(14.dp))
                                    Text("رمز عبور فعلی اشتباه است.", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Coral, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }

                // State 4: Delete Account Confirmation
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("۴. تأیید حذف حساب کاربری", style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Muted))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Coral.copy(alpha = 0.4f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .background(SofrehColors.RoseSoft, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DeleteForever,
                                        contentDescription = null,
                                        tint = SofrehColors.Coral,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("از حذف حساب مطمئنی؟", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                    Text("با حذف حساب، پروفایل، حساسیت‌ها و دستورهای ذخیره شده برای همیشه پاک می‌شوند.", style = SofrehText.Body.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Surface(
                                    onClick = onBackClick,
                                    shape = RoundedCornerShape(50),
                                    color = SofrehColors.Canvas,
                                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                        Text("انصراف", style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Ink, fontWeight = FontWeight.Medium))
                                    }
                                }

                                Surface(
                                    onClick = onDeleteConfirmClick,
                                    shape = RoundedCornerShape(50),
                                    color = SofrehColors.RoseSoft,
                                    border = BorderStroke(1.dp, SofrehColors.Coral),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                        Text("تأیید و حذف دائمی", style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Ink, fontWeight = FontWeight.Bold))
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(40.dp))
            }
        }
    }
}