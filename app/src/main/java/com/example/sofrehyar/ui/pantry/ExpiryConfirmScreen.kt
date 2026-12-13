package com.example.sofrehyar.ui.pantry

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBackIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.JalaliDateUtils
import com.example.sofrehyar.core.util.toFaDigits
import java.util.Calendar

// پالت رنگی منطبق با طرح
private val BgCream = Color(0xFFFBF8F2)
private val PrimaryOrange = Color(0xFFE8590C)
private val DarkPreviewBg = Color(0xFF221C18)
private val DashedBorderColor = Color(0xFFC7A280)
private val TextDark = Color(0xFF1E1E1E)
private val TextGray = Color(0xFF757575)

@Composable
fun ExpiryConfirmScreen(
    previewBitmap: Bitmap? = null,
    initialJalali: String = "۱۴۰۵/۰۹/۲۵",
    initialGregorian: String = "2026-12-16",
    onBackClick: () -> Unit,
    onConfirm: (jalali: String, gregorian: String) -> Unit,
    onRescan: () -> Unit,
    modifier: Modifier = Modifier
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

    // اجبار به جهت راست‌به‌چپ (RTL) برای فارسی
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            containerColor = BgCream,
            modifier = modifier.fillMaxSize()
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                // هدر صفحه شامل دکمه بازگشت و عنوان
                HeaderSection(onBackClick = onBackClick)

                Spacer(modifier = Modifier.height(28.dp))

                // کادر پیش‌نمایش لیبل اسکن‌شده
                LabelPreviewCard(previewBitmap = previewBitmap)

                Spacer(modifier = Modifier.height(24.dp))

                // کادر خط‌چین شامل فیلدهای تاریخ
                DateInputDashedContainer(
                    jalaliDate = jalaliDate,
                    onJalaliChange = { updateJalali(it) },
                    gregorianDate = gregorianDate,
                    onGregorianChange = { updateGregorian(it) }
                )

                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(32.dp))

                // دکمه‌های تأیید و اسکن مجدد
                ActionButtons(
                    onConfirm = { onConfirm(jalaliDate, gregorianDate) },
                    onRescan = onRescan
                )

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun HeaderSection(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {
        // دکمه بازگشت در سمت چپ (با توجه به تصویر)
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White)
                .clickable { onBackClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBackIos,
                contentDescription = "بازگشت",
                tint = TextDark,
                modifier = Modifier
                    .size(16.dp)
                    .offset(x = (-2).dp)
            )
        }

        // عنوان در سمت راست
        Column(
            modifier = Modifier.align(Alignment.CenterEnd),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "تأیید تاریخ",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "شناسایی شد",
                fontSize = 13.sp,
                color = TextGray
            )
        }
    }
}

@Composable
private fun LabelPreviewCard(previewBitmap: Bitmap?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkPreviewBg),
        contentAlignment = Alignment.Center
    ) {
        if (previewBitmap != null) {
            Image(
                bitmap = previewBitmap.asImageBitmap(),
                contentDescription = "تصویر لیبل",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = "پیش‌نمایش لیبل",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun DateInputDashedContainer(
    jalaliDate: String,
    onJalaliChange: (String) -> Unit,
    gregorianDate: String,
    onGregorianChange: (String) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .dashedBorder(
                color = DashedBorderColor.copy(alpha = 0.8f),
                strokeWidth = 1.5.dp,
                dashLength = 6.dp,
                gapLength = 4.dp,
                cornerRadius = 24.dp
            )
            .padding(horizontal = 16.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.End
        ) {
            // فیلد تاریخ شمسی
            Text(
                text = "تاریخ انقضا (شمسی)",
                fontSize = 13.sp,
                color = TextGray,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            InputField(
                value = jalaliDate,
                onValueChange = onJalaliChange
            )

            Spacer(modifier = Modifier.height(16.dp))

            // فیلد تاریخ میلادی
            Text(
                text = "تاریخ انقضا (میلادی)",
                fontSize = 13.sp,
                color = TextGray,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            InputField(
                value = gregorianDate,
                onValueChange = onGregorianChange
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "اگر درست نیست، هر کدام را دستی اصلاح کن.",
                fontSize = 12.sp,
                color = TextGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun InputField(
    value: String,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color.LightGray.copy(alpha = 0.5f),
            unfocusedBorderColor = Color.LightGray.copy(alpha = 0.4f),
            focusedTextColor = TextDark,
            unfocusedTextColor = TextDark
        ),
        textStyle = LocalTextStyle.current.copy(
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        ),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        singleLine = true
    )
}

@Composable
private fun ActionButtons(
    onConfirm: () -> Unit,
    onRescan: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // دکمه تأیید و ذخیره
        Button(
            onClick = onConfirm,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(27.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PrimaryOrange,
                contentColor = Color.White
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Text(
                text = "تأیید و ذخیره",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // دکمه اسکن دوباره
        OutlinedButton(
            onClick = onRescan,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(27.dp),
            border = BorderStroke(1.2.dp, PrimaryOrange),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.Transparent,
                contentColor = PrimaryOrange
            )
        ) {
            Text(
                text = "اسکن دوباره",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

// اکستنشن برای رسم بوردر خط‌چین دور کانتینر
private fun Modifier.dashedBorder(
    color: Color,
    strokeWidth: Dp,
    dashLength: Dp,
    gapLength: Dp,
    cornerRadius: Dp
) = drawBehind {
    val stroke = Stroke(
        width = strokeWidth.toPx(),
        pathEffect = PathEffect.dashPathEffect(
            floatArrayOf(dashLength.toPx(), gapLength.toPx()), 0f
        )
    )
    drawRoundRect(
        color = color,
        style = stroke,
        cornerRadius = CornerRadius(cornerRadius.toPx())
    )
}
