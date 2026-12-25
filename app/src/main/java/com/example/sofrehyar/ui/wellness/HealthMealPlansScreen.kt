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
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText

data class MealPlanItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String?,
    val isActive: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthMealPlansScreen(
    onBackClick: () -> Unit = {},
    onHealthProfileClick: () -> Unit = {},
) {
    var selectedDays by rememberSaveable { mutableStateOf("۷ روزه") }
    var selectedStyle by rememberSaveable { mutableStateOf("متعادل و سبک") }
    var daysMenuOpen by rememberSaveable { mutableStateOf(false) }
    var styleMenuOpen by rememberSaveable { mutableStateOf(false) }

    var plans by remember {
        mutableStateOf(
            listOf(
                MealPlanItem("1", "برنامه متعادل آذرماه", "۷ روزه • ۱,۸۵۰ کالری روزانه • متعادل و سبک", "فعال", true),
                MealPlanItem("2", "برنامه پروتئین بالا", "۷ روزه • ۲,۰۰۰ کالری روزانه • مناسب ورزش", "کامل شده", false),
                MealPlanItem("3", "دیتاکس سبک ۳ روزه", "۳ روزه • ۱,۶۰۰ کالری روزانه • گیاهی", null, false),
            ),
        )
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
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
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
                            Text("مدیریت تغذیه", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                            Text("برنامه‌های غذایی من", style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        }
                    }

                    Surface(
                        onClick = onHealthProfileClick,
                        shape = RoundedCornerShape(50),
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Text(
                            "پروفایل سلامت",
                            style = SofrehText.Caption.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = SofrehColors.Ink),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }
                }

                // Create New Meal Plan Card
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
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(SofrehColors.RoseSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Outlined.AutoAwesome, null, tint = SofrehColors.Rose, modifier = Modifier.size(20.dp))
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("ساخت برنامه غذایی هوشمند", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                Text("بر اساس BMI، کالری هدف و مواد موجود در آشپزخانه", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            // Days Dropdown
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("بازه زمانی", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                ExposedDropdownMenuBox(
                                    expanded = daysMenuOpen,
                                    onExpandedChange = { daysMenuOpen = it },
                                ) {
                                    OutlinedTextField(
                                        value = selectedDays,
                                        onValueChange = {},
                                        readOnly = true,
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                            .fillMaxWidth(),
                                        singleLine = true,
                                        textStyle = SofrehText.FieldInput.copy(fontSize = 12.sp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SofrehColors.Rose,
                                            unfocusedBorderColor = SofrehColors.Hairline,
                                            focusedContainerColor = SofrehColors.Canvas,
                                            unfocusedContainerColor = SofrehColors.Canvas,
                                        ),
                                    )
                                    ExposedDropdownMenu(
                                        expanded = daysMenuOpen,
                                        onDismissRequest = { daysMenuOpen = false },
                                        modifier = Modifier.background(SofrehColors.Paper),
                                    ) {
                                        listOf("۷ روزه", "۳ روزه", "۱۴ روزه").forEach { d ->
                                            DropdownMenuItem(
                                                text = { Text(d, style = SofrehText.FieldInput.copy(fontSize = 13.sp)) },
                                                onClick = { selectedDays = d; daysMenuOpen = false },
                                            )
                                        }
                                    }
                                }
                            }

                            // Style Dropdown
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("سبک تغذیه", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                ExposedDropdownMenuBox(
                                    expanded = styleMenuOpen,
                                    onExpandedChange = { styleMenuOpen = it },
                                ) {
                                    OutlinedTextField(
                                        value = selectedStyle,
                                        onValueChange = {},
                                        readOnly = true,
                                        modifier = Modifier
                                            .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                            .fillMaxWidth(),
                                        singleLine = true,
                                        textStyle = SofrehText.FieldInput.copy(fontSize = 12.sp),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SofrehColors.Rose,
                                            unfocusedBorderColor = SofrehColors.Hairline,
                                            focusedContainerColor = SofrehColors.Canvas,
                                            unfocusedContainerColor = SofrehColors.Canvas,
                                        ),
                                    )
                                    ExposedDropdownMenu(
                                        expanded = styleMenuOpen,
                                        onDismissRequest = { styleMenuOpen = false },
                                        modifier = Modifier.background(SofrehColors.Paper),
                                    ) {
                                        listOf("متعادل و سبک", "پروتئین بالا", "گیاهی").forEach { s ->
                                            DropdownMenuItem(
                                                text = { Text(s, style = SofrehText.FieldInput.copy(fontSize = 13.sp)) },
                                                onClick = { selectedStyle = s; styleMenuOpen = false },
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Surface(
                            onClick = {
                                val newPlan = MealPlanItem(
                                    id = System.currentTimeMillis().toString(),
                                    title = "برنامه جدید ($selectedStyle)",
                                    subtitle = "$selectedDays • ۱,۸۵۰ کالری روزانه • $selectedStyle",
                                    badge = "تازه",
                                    isActive = false,
                                )
                                plans = listOf(newPlan) + plans
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = SofrehColors.Rose,
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(4.dp, RoundedCornerShape(16.dp)),
                        ) {
                            Box(modifier = Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                                Text("ایجاد برنامه غذایی جدید", style = SofrehText.Button.copy(fontSize = 14.sp))
                            }
                        }
                    }
                }

                // Saved Meal Plans List
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("برنامه‌های ذخیره شده", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        Text("${plans.size.toFa()} برنامه", style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Muted))
                    }

                    plans.forEach { plan ->
                        Surface(
                            onClick = {
                                plans = plans.map { it.copy(isActive = (it.id == plan.id)) }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = SofrehColors.Paper,
                            border = if (plan.isActive) BorderStroke(2.dp, SofrehColors.Rose) else BorderStroke(1.dp, SofrehColors.Hairline),
                            shadowElevation = 2.dp,
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(plan.title, style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                        if (plan.badge != null) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = if (plan.isActive) SofrehColors.RoseSoft else SofrehColors.SageSoft,
                                            ) {
                                                Text(
                                                    plan.badge,
                                                    style = SofrehText.Caption.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                )
                                            }
                                        }
                                    }
                                    Text(plan.subtitle, style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Muted))
                                }

                                Icon(Icons.Outlined.ChevronLeft, null, tint = SofrehColors.Muted, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "این برنامه پزشکی نیست و با پزشک یا متخصص تغذیه مشورت کنید.",
                    style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted, textAlign = TextAlign.Center),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}