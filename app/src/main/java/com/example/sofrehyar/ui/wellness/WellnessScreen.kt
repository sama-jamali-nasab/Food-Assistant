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
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

@Composable
fun WellnessScreen(
    onBackClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    onRecipeClick: () -> Unit = {},
    onHealthProfileClick: () -> Unit = {},
    onHealthMealPlansClick: () -> Unit = {},
) {
    val days = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
    val dayMeals = listOf(
        "صبحانه اوتمیل توت‌فرنگی",
        "پاستا پستو با گوجه گیلاسی",
        "ته‌چین زعفرانی سبک",
        "سوپ جو و سبزیجات تازه",
        "کاسه آووکادو و مرغ گریل",
        "سالاد کینوا و انار",
        "فیله ماهی با سبزیجات بخارپز",
    )
    var selectedDayIndex by remember { mutableIntStateOf(4) } // Wednesday (چ)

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
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "تغذیه متعادل و بدون استرس",
                            style = SofrehText.Caption.copy(color = SofrehColors.Muted, fontWeight = FontWeight.Medium),
                        )
                        Text(
                            text = "تناسب و حال خوب",
                            style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                        )
                    }

                    Surface(
                        onClick = onProfileClick,
                        shape = CircleShape,
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(2.dp, CircleShape),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Person,
                                contentDescription = "پروفایل",
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }

                // Daily Calorie & Macros Gentle Progress
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("تخمین انرژی امروز", style = SofrehText.Caption.copy(color = SofrehColors.Muted))
                                Text("۱,۳۲۰ از ۱,۸۵۰ کالری", style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            }

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SofrehColors.SageSoft,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(Icons.Outlined.Spa, null, tint = SofrehColors.Ink, modifier = Modifier.size(15.dp))
                                    Text("در مسیر متعادل", style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SofrehColors.Ink))
                                }
                            }
                        }

                        // Progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(CircleShape)
                                .background(SofrehColors.Canvas),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.75f)
                                    .fillMaxHeight()
                                    .clip(CircleShape)
                                    .background(SofrehColors.Rose),
                            )
                        }

                        // Macros
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MacroBox(title = "پروتئین", value = "۶۸ / ۸۵ گرم", bg = SofrehColors.SageSoft, modifier = Modifier.weight(1f))
                            MacroBox(title = "کربوهیدرات", value = "۱۴۵ / ۲۱۰ گرم", bg = SofrehColors.Lavender.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                            MacroBox(title = "چربی مفید", value = "۴۲ / ۶۰ گرم", bg = SofrehColors.Peach.copy(alpha = 0.7f), modifier = Modifier.weight(1f))
                        }
                    }
                }

                // Gentle BMI & Personal Goal Card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Surface(
                        onClick = onHealthProfileClick,
                        modifier = Modifier
                            .weight(1f)
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("شاخص BMI", style = SofrehText.Caption.copy(color = SofrehColors.Muted))
                                Icon(Icons.Outlined.Tune, null, tint = SofrehColors.Muted, modifier = Modifier.size(16.dp))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("۲۱.۴", style = SofrehText.Title.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                Text("محدوده متعادل و سالم", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                            }
                        }
                    }

                    Surface(
                        onClick = onHealthProfileClick,
                        modifier = Modifier
                            .weight(1f)
                            .shadow(4.dp, RoundedCornerShape(16.dp)),
                        shape = RoundedCornerShape(16.dp),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Text("هدف شخصی", style = SofrehText.Caption.copy(color = SofrehColors.Muted))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("تغذیه شاد و سبک", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                Text("افزایش انرژی روزانه", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                            }
                        }
                    }
                }

                // Weekly Meal Planning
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
                            Text("برنامه غذایی هفته", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            Surface(
                                onClick = onHealthMealPlansClick,
                                shape = RoundedCornerShape(50),
                                color = SofrehColors.Paper,
                                border = BorderStroke(1.dp, SofrehColors.Hairline),
                            ) {
                                Text(
                                    "همه برنامه‌ها",
                                    style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SofrehColors.Ink),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                )
                            }
                        }

                        // Days Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            days.forEachIndexed { idx, day ->
                                val isSelected = idx == selectedDayIndex
                                Surface(
                                    onClick = { selectedDayIndex = idx },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelected) SofrehColors.Rose else SofrehColors.Paper,
                                    border = if (isSelected) null else BorderStroke(1.dp, SofrehColors.Hairline),
                                    shadowElevation = if (isSelected) 2.dp else 0.dp,
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = day,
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

                        // Selected Day Meal Card
                        Surface(
                            onClick = onRecipeClick,
                            shape = RoundedCornerShape(14.dp),
                            color = SofrehColors.Canvas,
                            border = BorderStroke(1.dp, SofrehColors.Hairline),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .background(SofrehColors.RoseSoft, RoundedCornerShape(10.dp)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("🥗", fontSize = 24.sp)
                                    }

                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("پیشنهاد ناهار انتخابی", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                        Text(dayMeals[selectedDayIndex], style = SofrehText.Title.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                    }
                                }

                                Surface(
                                    shape = CircleShape,
                                    color = SofrehColors.RoseSoft,
                                    modifier = Modifier.size(32.dp),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Outlined.ChevronLeft, null, tint = SofrehColors.Ink, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // Supportive Disclaimer
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(Icons.Outlined.Info, null, tint = SofrehColors.Muted, modifier = Modifier.size(18.dp))
                        Text(
                            text = "اعداد کالری و درشت‌مغذی‌ها در سفره‌یار تقریبی هستند و صرفاً برای آگاهی و برنامه‌ریزی روزانه ارائه می‌شوند.",
                            style = SofrehText.Body.copy(fontSize = 11.sp, color = SofrehColors.Muted, lineHeight = 18.sp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MacroBox(title: String, value: String, bg: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = bg,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(title, style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Ink))
            Text(value, style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
        }
    }
}