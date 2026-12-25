package com.example.sofrehyar.ui.wellness

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

private fun String.toFa(): String =
    map { ch -> when (ch) { '0' -> '۰'; '1' -> '۱'; '2' -> '۲'; '3' -> '۳'; '4' -> '۴'; '5' -> '۵'; '6' -> '۶'; '7' -> '۷'; '8' -> '۸'; '9' -> '۹'; else -> ch } }.joinToString("")

@Composable
fun HealthProfileScreen(
    onBackClick: () -> Unit = {},
    onNavigateToMealPlans: () -> Unit = {},
) {
    var heightStr by rememberSaveable { mutableStateOf("168") }
    var weightStr by rememberSaveable { mutableStateOf("60") }
    var ageStr by rememberSaveable { mutableStateOf("28") }
    var gender by rememberSaveable { mutableStateOf("زن") }
    var activityLevel by rememberSaveable { mutableStateOf("متوسط") }
    var healthGoal by rememberSaveable { mutableStateOf("تثبیت وزن") }

    var toastMessage by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    val height = heightStr.toFloatOrNull() ?: 168f
    val weight = weightStr.toFloatOrNull() ?: 60f
    val hMeters = height / 100f
    val bmi = if (hMeters > 0f) weight / (hMeters * hMeters) else 21.4f
    val bmiFormatted = String.format(Locale.US, "%.1f", bmi)

    val bmiStatus = when {
        bmi < 18.5f -> "کمبود وزن"
        bmi < 25f -> "محدوده نرمال"
        bmi < 30f -> "اضافه وزن"
        else -> "نیاز به مراقبت"
    }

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
                        Text("تنظیمات سلامت", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                        Text("پروفایل سلامت و BMI", style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                    }
                }

                // Live BMI Card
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
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("شاخص توده بدنی (BMI)", style = SofrehText.Caption.copy(color = SofrehColors.Muted))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(bmiFormatted.toFa(), style = SofrehText.Title.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                    Box(
                                        modifier = Modifier
                                            .background(SofrehColors.SageSoft, RoundedCornerShape(50))
                                            .padding(horizontal = 10.dp, vertical = 2.dp),
                                    ) {
                                        Text(bmiStatus, style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("انرژی پیشنهادی", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                Text("۱,۸۵۰ کالری", style = SofrehText.Title.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            }
                        }

                        // BMI Spectrum Bar
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(CircleShape),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SofrehColors.Lavender))
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SofrehColors.Sage))
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SofrehColors.Peach))
                                Box(modifier = Modifier.weight(1f).fillMaxHeight().background(SofrehColors.Rose))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("کمبود وزن", style = SofrehText.Caption.copy(fontSize = 10.sp, color = SofrehColors.Muted))
                                Text("نرمال (۱۸.۵–۲۴.۹)", style = SofrehText.Caption.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                Text("اضافه وزن", style = SofrehText.Caption.copy(fontSize = 10.sp, color = SofrehColors.Muted))
                            }
                        }
                    }
                }

                // Health Profile Form Card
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
                        Text("مشخصات بدنی", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("قد (سانتی‌متر)", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                                OutlinedTextField(
                                    value = heightStr,
                                    onValueChange = { heightStr = it },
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

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("وزن (کیلوگرم)", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                                OutlinedTextField(
                                    value = weightStr,
                                    onValueChange = { weightStr = it },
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
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("سن", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                                OutlinedTextField(
                                    value = ageStr,
                                    onValueChange = { ageStr = it },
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

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("جنسیت", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    color = SofrehColors.Canvas,
                                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 13.dp),
                                    ) {
                                        Text(gender, style = SofrehText.FieldInput.copy(fontSize = 13.sp))
                                    }
                                }
                            }
                        }

                        // Activity Level
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("سطح فعالیت روزانه", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf("کم‌تحرک", "متوسط", "پرانرژی").forEach { act ->
                                    val isSelected = activityLevel == act
                                    Surface(
                                        onClick = { activityLevel = act },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) SofrehColors.Rose else SofrehColors.Canvas,
                                        border = if (isSelected) null else BorderStroke(1.dp, SofrehColors.Hairline),
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = act,
                                                style = SofrehText.Caption.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = SofrehColors.Ink,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Health Goal
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("هدف سلامت", style = SofrehText.FieldLabel.copy(fontSize = 12.sp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                listOf("تثبیت وزن", "کاهش ملایم", "تناسب اندام").forEach { goal ->
                                    val isSelected = healthGoal == goal
                                    Surface(
                                        onClick = { healthGoal = goal },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(50),
                                        color = if (isSelected) SofrehColors.Rose else SofrehColors.Canvas,
                                        border = if (isSelected) null else BorderStroke(1.dp, SofrehColors.Hairline),
                                    ) {
                                        Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                                            Text(
                                                text = goal,
                                                style = SofrehText.Caption.copy(
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = SofrehColors.Ink,
                                                ),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Surface(
                            onClick = { showToast("پروفایل سلامت و شاخص BMI به‌روزرسانی شد") },
                            shape = RoundedCornerShape(16.dp),
                            color = SofrehColors.Rose,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(4.dp, RoundedCornerShape(16.dp)),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                                Text("ذخیره پروفایل سلامت", style = SofrehText.Button.copy(fontSize = 14.sp))
                            }
                        }
                    }
                }

                // Link to Meal Plans
                Surface(
                    onClick = onNavigateToMealPlans,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SofrehColors.SageSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.CalendarMonth, null, tint = SofrehColors.Ink, modifier = Modifier.size(20.dp))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("مشاهده و ساخت برنامه غذایی", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                Text("بر اساس قد، وزن و هدف شما", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                            }
                        }
                        Icon(Icons.Outlined.ChevronLeft, null, tint = SofrehColors.Muted, modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Toast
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