package com.example.sofrehyar.ui.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sofrehyar.core.datastore.NotificationPreferencesManager
import com.example.sofrehyar.core.util.toFa
import com.example.sofrehyar.core.util.toFaDigits
import com.example.sofrehyar.ui.theme.SofrehColors
import com.example.sofrehyar.ui.theme.SofrehText
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun ProfileScreen(
    onEditProfileClick: () -> Unit = {},
    onSavedRecipesClick: () -> Unit = {},
    onNotificationPermissionClick: () -> Unit = {},
    onLogoutOrDelete: () -> Unit = {},
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notifManager = remember(context) { NotificationPreferencesManager(context) }

    var allergies by remember { mutableStateOf(listOf("بادام‌زمینی", "لاکتوز", "گلوتن")) }
    var newAllergy by remember { mutableStateOf("") }
    var expiryNotif by remember { mutableStateOf(true) }
    var daysBeforeExpiry by remember { mutableIntStateOf(2) }
    var notificationTime by remember { mutableStateOf("09:00") }
    var dailyRecipeNotif by remember { mutableStateOf(true) }
    var shoppingNotif by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        notifManager.expiryNotifFlow.collect { expiryNotif = it }
    }
    LaunchedEffect(Unit) {
        notifManager.daysBeforeFlow.collect { daysBeforeExpiry = it }
    }
    LaunchedEffect(Unit) {
        notifManager.notifTimeFlow.collect { notificationTime = it }
    }
    LaunchedEffect(Unit) {
        notifManager.dailyRecipeNotifFlow.collect { dailyRecipeNotif = it }
    }
    LaunchedEffect(Unit) {
        notifManager.shoppingNotifFlow.collect { shoppingNotif = it }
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
                // Profile Identity Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(64.dp)
                                .border(2.dp, SofrehColors.Rose, CircleShape),
                            shape = CircleShape,
                            color = SofrehColors.RoseSoft,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("ن", style = SofrehText.Title.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "نگار حسینی",
                                style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                            )
                            Text(
                                text = "@negar_cook",
                                style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Muted),
                            )
                            Text(
                                text = "عاشق غذاهای رنگارنگ و سریع",
                                style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                            )
                        }
                    }

                    Surface(
                        onClick = onEditProfileClick,
                        shape = CircleShape,
                        color = SofrehColors.Paper,
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                        modifier = Modifier
                            .size(40.dp)
                            .shadow(2.dp, CircleShape),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = "ویرایش",
                                tint = SofrehColors.Ink,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                }

                // Quick Stats & Saved Recipes Link
                Surface(
                    onClick = onSavedRecipesClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp), spotColor = Color(0x143E2E28)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(SofrehColors.RoseSoft, CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Bookmark,
                                    contentDescription = null,
                                    tint = SofrehColors.Rose,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Icon(Icons.Default.ChevronLeft, null, tint = SofrehColors.Muted, modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text("۴ دستور", style = SofrehText.Title.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            Text("دستورهای ذخیره شده", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                        }
                    }
                }

                // Allergies Management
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
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(Icons.Outlined.WarningAmber, null, tint = SofrehColors.Coral, modifier = Modifier.size(20.dp))
                                Text("آلرژی‌ها و حساسیت‌های غذایی", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                            }
                            Text("${allergies.size.toFa()} مورد", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            allergies.forEach { item ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SofrehColors.RoseSoft,
                                    border = BorderStroke(1.dp, SofrehColors.Rose.copy(alpha = 0.4f)),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Text(item, style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Ink))
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "حذف",
                                            tint = SofrehColors.Muted,
                                            modifier = Modifier
                                                .size(14.dp)
                                                .clickable { allergies = allergies - item },
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedTextField(
                                value = newAllergy,
                                onValueChange = { newAllergy = it },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                placeholder = { Text("افزودن حساسیت جدید...", style = SofrehText.FieldPlaceholder) },
                                textStyle = SofrehText.FieldInput.copy(fontSize = 13.sp),
                                shape = RoundedCornerShape(50),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = SofrehColors.Rose,
                                    unfocusedBorderColor = SofrehColors.Hairline,
                                    focusedContainerColor = SofrehColors.Canvas,
                                    unfocusedContainerColor = SofrehColors.Canvas,
                                ),
                            )

                            Surface(
                                onClick = {
                                    val trimmed = newAllergy.trim()
                                    if (trimmed.isNotEmpty() && !allergies.contains(trimmed)) {
                                        allergies = allergies + trimmed
                                        newAllergy = ""
                                    }
                                },
                                shape = RoundedCornerShape(50),
                                color = SofrehColors.Ink,
                                modifier = Modifier.height(42.dp),
                            ) {
                                Box(modifier = Modifier.padding(horizontal = 14.dp), contentAlignment = Alignment.Center) {
                                    Text("افزودن", style = SofrehText.Caption.copy(fontSize = 12.sp, color = SofrehColors.Paper, fontWeight = FontWeight.Bold))
                                }
                            }
                        }
                    }
                }

                // Notification Preferences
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
                            Icon(Icons.Outlined.NotificationsActive, null, tint = SofrehColors.Rose, modifier = Modifier.size(20.dp))
                            Text("تنظیمات اعلان‌ها", style = SofrehText.Title.copy(fontSize = 14.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("هشدار انقضای مواد غذایی", style = SofrehText.Caption.copy(fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                    Text(
                                        text = if (expiryNotif) "اطلاع‌رسانی ${daysBeforeExpiry.toFa()} روز قبل از انقضا در ساعت ${notificationTime.toFaDigits()}" else "غیرفعال",
                                        style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted)
                                    )
                                }
                                Switch(
                                    checked = expiryNotif,
                                    onCheckedChange = { checked ->
                                        expiryNotif = checked
                                        scope.launch { notifManager.saveExpiryNotif(checked) }
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = SofrehColors.Paper, checkedTrackColor = SofrehColors.Rose),
                                )
                            }

                            if (expiryNotif) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(SofrehColors.Canvas, RoundedCornerShape(14.dp))
                                        .border(1.dp, SofrehColors.Hairline, RoundedCornerShape(14.dp))
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    // 1. Days before expiry
                                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(Icons.Outlined.Timer, contentDescription = null, tint = SofrehColors.Rose, modifier = Modifier.size(16.dp))
                                            Text(
                                                text = "چند روز قبل از انقضا یادآوری شود؟",
                                                style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf(1, 2, 3, 5, 7).forEach { days ->
                                                val isSelected = daysBeforeExpiry == days
                                                Surface(
                                                    onClick = {
                                                        daysBeforeExpiry = days
                                                        scope.launch { notifManager.saveDaysBefore(days) }
                                                    },
                                                    shape = RoundedCornerShape(50),
                                                    color = if (isSelected) SofrehColors.Rose else SofrehColors.Paper,
                                                    border = BorderStroke(1.dp, if (isSelected) SofrehColors.Rose else SofrehColors.Hairline),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(vertical = 8.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = "${days.toFa()} روز",
                                                            style = SofrehText.Caption.copy(
                                                                fontSize = 11.5.sp,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                                color = if (isSelected) SofrehColors.Paper else SofrehColors.Ink
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    HorizontalDivider(color = SofrehColors.Hairline)

                                    // 2. Notification hour / time selection
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Icon(Icons.Outlined.Schedule, contentDescription = null, tint = SofrehColors.Rose, modifier = Modifier.size(16.dp))
                                                Text(
                                                    text = "ساعت ارسال یادآوری:",
                                                    style = SofrehText.Caption.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink)
                                                )
                                            }

                                            Surface(
                                                onClick = { showTimePicker = true },
                                                shape = RoundedCornerShape(50),
                                                color = SofrehColors.RoseSoft,
                                                border = BorderStroke(1.dp, SofrehColors.Rose.copy(alpha = 0.4f))
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(Icons.Outlined.EditCalendar, null, tint = SofrehColors.Rose, modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = notificationTime.toFaDigits(),
                                                        style = SofrehText.Caption.copy(fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink)
                                                    )
                                                }
                                            }
                                        }

                                        // Quick time slot pills
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            listOf("08:00", "09:00", "12:00", "18:00", "20:00").forEach { timeSlot ->
                                                val isSelected = notificationTime == timeSlot
                                                Surface(
                                                    onClick = {
                                                        notificationTime = timeSlot
                                                        scope.launch { notifManager.saveNotifTime(timeSlot) }
                                                    },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = if (isSelected) SofrehColors.Ink else SofrehColors.Paper,
                                                    border = BorderStroke(1.dp, if (isSelected) SofrehColors.Ink else SofrehColors.Hairline),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Box(
                                                        modifier = Modifier.padding(vertical = 6.dp),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = timeSlot.toFaDigits(),
                                                            style = SofrehText.Caption.copy(
                                                                fontSize = 11.sp,
                                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                                color = if (isSelected) SofrehColors.Paper else SofrehColors.Muted
                                                            )
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(color = SofrehColors.Hairline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("پیشنهاد روزانه پخت", style = SofrehText.Caption.copy(fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                    Text("ایده ناهار و شام بر اساس یخچال", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                }
                                Switch(
                                    checked = dailyRecipeNotif,
                                    onCheckedChange = { checked ->
                                        dailyRecipeNotif = checked
                                        scope.launch { notifManager.saveDailyRecipeNotif(checked) }
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = SofrehColors.Paper, checkedTrackColor = SofrehColors.Rose),
                                )
                            }

                            HorizontalDivider(color = SofrehColors.Hairline)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column {
                                    Text("یادآوری لیست خرید", style = SofrehText.Caption.copy(fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                                    Text("ارسال خلاصه اقلام باقی‌مانده", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                }
                                Switch(
                                    checked = shoppingNotif,
                                    onCheckedChange = { checked ->
                                        shoppingNotif = checked
                                        scope.launch { notifManager.saveShoppingNotif(checked) }
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = SofrehColors.Paper, checkedTrackColor = SofrehColors.Rose),
                                )
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        Text(
                            text = "مدیریت مجوز اعلان سیستم (اندروید ۱۳+)",
                            style = SofrehText.Link.copy(
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = SofrehColors.Ink,
                                textDecoration = TextDecoration.Underline,
                            ),
                            modifier = Modifier
                                .clickable { onNotificationPermissionClick() }
                                .padding(top = 2.dp),
                        )
                    }
                }

                // Account & Security Links
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    color = SofrehColors.Paper,
                    border = BorderStroke(1.dp, SofrehColors.Hairline),
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        ProfileMenuRow(vectorIcon = Icons.Outlined.ManageAccounts, title = "ویرایش نام، نام کاربری و رمز عبور", subtitle = "به‌روزرسانی اطلاعات حساب و امنیت") {
                            onEditProfileClick()
                        }
                        HorizontalDivider(color = SofrehColors.Hairline)
                        ProfileMenuRow(vectorIcon = Icons.Outlined.Bookmarks, title = "دستورهای ذخیره شده", subtitle = "مشاهده و مدیریت لیست علاقه‌مندی‌ها") {
                            onSavedRecipesClick()
                        }
                        HorizontalDivider(color = SofrehColors.Hairline)
                        ProfileMenuRow(vectorIcon = Icons.Outlined.DeleteForever, title = "حذف حساب کاربری", subtitle = "حذف دائمی اطلاعات و دستورهای ذخیره شده", isDestructive = true) {
                            showDeleteDialog = true
                        }
                    }
                }
            }
        }

        // Custom Time Picker Dialog
        if (showTimePicker) {
            val parts = notificationTime.split(":")
            var selectedHour by remember { mutableStateOf(parts.getOrNull(0)?.toIntOrNull() ?: 9) }
            var selectedMinute by remember { mutableStateOf(parts.getOrNull(1)?.toIntOrNull() ?: 0) }

            AlertDialog(
                onDismissRequest = { showTimePicker = false },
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
                            Icon(Icons.Outlined.Schedule, null, tint = SofrehColors.Rose, modifier = Modifier.size(22.dp))
                        }
                        Text("تنظیم ساعت یادآوری", style = SofrehText.Title.copy(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink))
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            text = "ساعت دقیق ارسال اعلان را مشخص کنید:",
                            style = SofrehText.Body.copy(fontSize = 13.sp, color = SofrehColors.Muted),
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            // Hour Selector
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("ساعت", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { selectedHour = (selectedHour + 1) % 24 }) {
                                        Text("+", style = SofrehText.Title.copy(fontSize = 20.sp, color = SofrehColors.Ink))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SofrehColors.Canvas,
                                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = String.format(Locale.US, "%02d", selectedHour).toFaDigits(),
                                                style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                            )
                                        }
                                    }
                                    IconButton(onClick = { selectedHour = if (selectedHour == 0) 23 else selectedHour - 1 }) {
                                        Text("-", style = SofrehText.Title.copy(fontSize = 20.sp, color = SofrehColors.Ink))
                                    }
                                }
                            }

                            Text(
                                text = ":",
                                style = SofrehText.Title.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                modifier = Modifier.padding(horizontal = 8.dp),
                            )

                            // Minute Selector
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("دقیقه", style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(onClick = { selectedMinute = (selectedMinute + 15) % 60 }) {
                                        Text("+", style = SofrehText.Title.copy(fontSize = 20.sp, color = SofrehColors.Ink))
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = SofrehColors.Canvas,
                                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                                        modifier = Modifier.size(48.dp),
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = String.format(Locale.US, "%02d", selectedMinute).toFaDigits(),
                                                style = SofrehText.Title.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold, color = SofrehColors.Ink),
                                            )
                                        }
                                    }
                                    IconButton(onClick = { selectedMinute = if (selectedMinute < 15) 45 else selectedMinute - 15 }) {
                                        Text("-", style = SofrehText.Title.copy(fontSize = 20.sp, color = SofrehColors.Ink))
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val newTime = String.format(Locale.US, "%02d:%02d", selectedHour, selectedMinute)
                            notificationTime = newTime
                            scope.launch { notifManager.saveNotifTime(newTime) }
                            showTimePicker = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SofrehColors.Rose),
                        shape = RoundedCornerShape(50),
                    ) {
                        Text("ثبت ساعت", style = SofrehText.Button.copy(fontSize = 13.sp))
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showTimePicker = false },
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, SofrehColors.Hairline),
                    ) {
                        Text("انصراف", style = SofrehText.Caption.copy(color = SofrehColors.Ink, fontWeight = FontWeight.Medium))
                    }
                },
            )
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
                    Text("این کار قابل بازگشت نیست و همه داده‌ها و دستورهای ذخیره‌شده پاک می‌شوند.", style = SofrehText.Body.copy(color = SofrehColors.Muted))
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onLogoutOrDelete()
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
    }
}

@Composable
private fun ProfileMenuRow(
    vectorIcon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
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
                Icon(
                    imageVector = vectorIcon,
                    contentDescription = null,
                    tint = if (isDestructive) SofrehColors.Coral else SofrehColors.Ink,
                    modifier = Modifier.size(20.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        style = SofrehText.Title.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDestructive) SofrehColors.Coral else SofrehColors.Ink,
                        ),
                    )
                    Text(
                        text = subtitle,
                        style = SofrehText.Caption.copy(fontSize = 11.sp, color = SofrehColors.Muted),
                    )
                }
            }

            Icon(Icons.Default.ChevronLeft, null, tint = SofrehColors.Muted, modifier = Modifier.size(18.dp))
        }
    }
}