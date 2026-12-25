package com.example.sofrehyar.ui.pantry

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.JalaliDateUtils
import com.example.sofrehyar.core.util.toFaDigits
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import java.util.Calendar

@Composable
fun ExpiryConfirmScreen(
    previewBitmap: Bitmap? = null,
    initialJalali: String = "۱۴۰۵/۰۹/۲۵",
    initialGregorian: String = "2026-12-16",
    onBackClick: () -> Unit,
    onConfirm: (jalali: String, gregorian: String) -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var jalaliDate by remember(initialJalali) { mutableStateOf(initialJalali) }
    var gregorianDate by remember(initialGregorian) { mutableStateOf(initialGregorian) }

    fun updateJalali(newJalali: String) {
        jalaliDate = newJalali
        val parsedMillis = JalaliDateUtils.parseJalaliStringToMillis(newJalali)
        if (parsedMillis != null) {
            gregorianDate = JalaliDateUtils.formatMillisToIsoDate(parsedMillis)
        }
    }

    fun updateGregorian(newGregorian: String) {
        gregorianDate = newGregorian
        try {
            val cleanG = JalaliDateUtils.convertPersianToEnglishDigits(newGregorian.trim())
            val parts = cleanG.split("-", "/", ".").mapNotNull { it.toIntOrNull() }
            if (parts.size == 3) {
                val (y, m, d) = if (parts[0] > 1000) Triple(parts[0], parts[1], parts[2]) else Triple(parts[2], parts[1], parts[0])
                val cal = Calendar.getInstance().apply {
                    set(y, m - 1, d, 12, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                jalaliDate = JalaliDateUtils.formatDate(cal.timeInMillis).toFaDigits()
            }
        } catch (_: Exception) {
            // Ignore invalid partial strings while typing
        }
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SofrehColors.Canvas)
                .systemBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 430.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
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
                                contentDescription = "بازگشت به دوربین",
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Text(
                        text = "تایید تاریخ انقضا",
                        style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                    )

                    Spacer(modifier = Modifier.size(36.dp))
                }

                // Main Content
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Detected Status Card
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.SageSoft,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SofrehColors.Paper, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = SofrehColors.Ink,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "تاریخ با موفقیت خوانده شد",
                                    style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                )
                                Text(
                                    text = "اگر نیاز به اصلاح دارد، هر دو تاریخ را به‌صورت دستی ویرایش کن.",
                                    style = SofrehText.Body.copy(fontSize = 12.sp, color = SofrehColors.Ink),
                                )
                            }
                        }
                    }

                    // Editable Jalali & Gregorian Dates Card
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0x143E2E28)),
                        shape = RoundedCornerShape(20.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp),
                        ) {
                            // Jalali Date Field
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(text = "تاریخ انقضا (شمسی)", style = SofrehText.FieldLabel)
                                OutlinedTextField(
                                    value = jalaliDate,
                                    onValueChange = { updateJalali(it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    textStyle = SofrehText.FieldInput.copy(fontWeight = FontWeight.Bold),
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Event, contentDescription = null, tint = SofrehColors.Muted)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SofrehColors.Rose,
                                        unfocusedBorderColor = SofrehColors.Hairline,
                                        focusedContainerColor = SofrehColors.Canvas,
                                        unfocusedContainerColor = SofrehColors.Canvas,
                                    ),
                                )
                            }

                            // Gregorian Date Field
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(text = "تاریخ انقضا (میلادی)", style = SofrehText.FieldLabel)
                                OutlinedTextField(
                                    value = gregorianDate,
                                    onValueChange = { updateGregorian(it) },
                                    modifier = Modifier.fillMaxWidth(),
                                    singleLine = true,
                                    textStyle = SofrehText.FieldInput.copy(fontWeight = FontWeight.Medium),
                                    leadingIcon = {
                                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = SofrehColors.Muted)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = SofrehColors.Rose,
                                        unfocusedBorderColor = SofrehColors.Hairline,
                                        focusedContainerColor = SofrehColors.Canvas,
                                        unfocusedContainerColor = SofrehColors.Canvas,
                                    ),
                                )
                            }
                        }
                    }
                }

                // Actions Footer
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp, bottom = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Surface(
                        onClick = { onConfirm(jalaliDate, gregorianDate) },
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Rose,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = SofrehColors.Rose.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "تایید و ثبت تاریخ",
                                style = SofrehText.Button,
                            )
                        }
                    }

                    Surface(
                        onClick = onRescan,
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "اسکن مجدد برچسب",
                                style = SofrehText.Button.copy(color = SofrehColors.Ink, fontSize = 13.sp),
                            )
                        }
                    }
                }
            }
        }
    }
}